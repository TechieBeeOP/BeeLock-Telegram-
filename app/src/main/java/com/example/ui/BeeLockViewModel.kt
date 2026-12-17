package com.example.ui

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.cloud.LiveTdLibClientAdapter
import com.example.data.cloud.PersonalTelegramCredentials
import com.example.data.cloud.PersonalTelegramCredentialsManager
import com.example.data.cloud.TdLibReadyCloudRepository
import com.example.data.cloud.TelegramCloudRepository
import com.example.data.cloud.TelegramSessionState
import com.example.data.crypto.BiometricHelper
import com.example.data.crypto.KeystoreCryptoManager
import com.example.data.db.BeeLockDatabase
import com.example.data.db.CloudFileEntity
import com.example.data.db.CloudFolderEntity
import com.example.data.db.RecycleBinEntity
import com.example.data.db.ShareLinkEntity
import com.example.data.db.StarredDeviceFileEntity
import com.example.data.db.VaultEntryEntity
import com.example.data.preferences.UserPreferences
import com.example.data.preferences.UserPreferencesRepository
import com.example.data.storage.DeviceFileItem
import com.example.data.storage.DeviceStorageManager
import com.example.data.storage.DuplicateGroup
import com.example.data.storage.FileSortOrder
import com.example.data.storage.PeopleCluster
import com.example.data.storage.StorageOverview
import com.example.data.storage.ZipArchiver
import com.example.ui.components.FileCategory
import com.example.ui.theme.BeeLockPalette
import com.example.ui.theme.SurfaceStyle
import com.example.ui.theme.ThemeMode
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.io.File

class BeeLockViewModel(application: Application) : AndroidViewModel(application) {

    private val context = application.applicationContext
    private val db = BeeLockDatabase.getInstance(context)
    private val prefsRepo = UserPreferencesRepository(context)
    private val crypto = KeystoreCryptoManager()
    private val credentialsManager = PersonalTelegramCredentialsManager(prefsRepo, crypto)
    private val tdLibAdapter = LiveTdLibClientAdapter(context)
    private val cloudRepo: TelegramCloudRepository = TdLibReadyCloudRepository(
        context = context,
        db = db,
        tdLibAdapter = tdLibAdapter
    )
    private val storageManager = DeviceStorageManager(context, db, crypto)

    val preferences: StateFlow<UserPreferences> = prefsRepo.preferencesFlow
        .stateIn(viewModelScope, SharingStarted.Eagerly, UserPreferences())

    val telegramCredentials: StateFlow<PersonalTelegramCredentials> = preferences
        .map { credentialsManager.decryptCredentials(it) }
        .stateIn(viewModelScope, SharingStarted.Eagerly, PersonalTelegramCredentials())

    val cloudFolders: StateFlow<List<CloudFolderEntity>> = cloudRepo.folders
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val cloudFiles: StateFlow<List<CloudFileEntity>> = cloudRepo.files
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val vaultEntries: StateFlow<List<VaultEntryEntity>> = db.vaultEntryDao().observeVaultEntries()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val recycleBinEntries: StateFlow<List<RecycleBinEntity>> = db.recycleBinDao().observeTrash()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val shareLinks: StateFlow<List<ShareLinkEntity>> = cloudRepo.shareLinks
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val starredDeviceFiles: StateFlow<List<StarredDeviceFileEntity>> = db.starredDeviceFileDao().observeStarred()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _storageOverview = MutableStateFlow(StorageOverview())
    val storageOverview: StateFlow<StorageOverview> = _storageOverview.asStateFlow()

    private val _hasAllFilesAccess = MutableStateFlow(storageManager.hasAllFilesAccess())
    val hasAllFilesAccess: StateFlow<Boolean> = _hasAllFilesAccess.asStateFlow()

    private val _currentBrowsePath = MutableStateFlow(storageManager.resolveBrowseRoot().absolutePath)
    val currentBrowsePath: StateFlow<String> = _currentBrowsePath.asStateFlow()

    private val _filesSortOrder = MutableStateFlow(FileSortOrder.NAME_ASC)
    val filesSortOrder: StateFlow<FileSortOrder> = _filesSortOrder.asStateFlow()

    private val _filesGridMode = MutableStateFlow(false)
    val filesGridMode: StateFlow<Boolean> = _filesGridMode.asStateFlow()

    private val _currentFolderItems = MutableStateFlow<List<DeviceFileItem>>(emptyList())
    val currentFolderItems: StateFlow<List<DeviceFileItem>> = _currentFolderItems.asStateFlow()

    private val _cloudSortOrder = MutableStateFlow(FileSortOrder.DATE_DESC)
    val cloudSortOrder: StateFlow<FileSortOrder> = _cloudSortOrder.asStateFlow()

    private val _cloudGridMode = MutableStateFlow(true)
    val cloudGridMode: StateFlow<Boolean> = _cloudGridMode.asStateFlow()

    private val _cloudFilterCategory = MutableStateFlow<FileCategory?>(null)
    val cloudFilterCategory: StateFlow<FileCategory?> = _cloudFilterCategory.asStateFlow()

    private val _currentCloudFolderId = MutableStateFlow<Long?>(null)
    val currentCloudFolderId: StateFlow<Long?> = _currentCloudFolderId.asStateFlow()

    private val _indexedFiles = MutableStateFlow<List<DeviceFileItem>>(emptyList())
    val indexedFiles: StateFlow<List<DeviceFileItem>> = _indexedFiles.asStateFlow()

    private val _largeFiles = MutableStateFlow<List<DeviceFileItem>>(emptyList())
    val largeFiles: StateFlow<List<DeviceFileItem>> = _largeFiles.asStateFlow()

    private val _largeFilesThresholdMb = MutableStateFlow(50)
    val largeFilesThresholdMb: StateFlow<Int> = _largeFilesThresholdMb.asStateFlow()

    private val _duplicateGroups = MutableStateFlow<List<DuplicateGroup>>(emptyList())
    val duplicateGroups: StateFlow<List<DuplicateGroup>> = _duplicateGroups.asStateFlow()

    private val _hiddenFiles = MutableStateFlow<List<DeviceFileItem>>(emptyList())
    val hiddenFiles: StateFlow<List<DeviceFileItem>> = _hiddenFiles.asStateFlow()

    private val _mediaImages = MutableStateFlow<List<DeviceFileItem>>(emptyList())
    val mediaImages: StateFlow<List<DeviceFileItem>> = _mediaImages.asStateFlow()

    private val _mediaVideos = MutableStateFlow<List<DeviceFileItem>>(emptyList())
    val mediaVideos: StateFlow<List<DeviceFileItem>> = _mediaVideos.asStateFlow()

    private val _mediaAudio = MutableStateFlow<List<DeviceFileItem>>(emptyList())
    val mediaAudio: StateFlow<List<DeviceFileItem>> = _mediaAudio.asStateFlow()

    private val _peopleClusters = MutableStateFlow<List<PeopleCluster>>(emptyList())
    val peopleClusters: StateFlow<List<PeopleCluster>> = _peopleClusters.asStateFlow()

    private val _downloadCacheBytes = MutableStateFlow(0L)
    val downloadCacheBytes: StateFlow<Long> = _downloadCacheBytes.asStateFlow()

    private val _isSyncing = MutableStateFlow(false)
    val isSyncing: StateFlow<Boolean> = _isSyncing.asStateFlow()

    private val _isIndexing = MutableStateFlow(false)
    val isIndexing: StateFlow<Boolean> = _isIndexing.asStateFlow()

    private val _isScanningTools = MutableStateFlow(false)
    val isScanningTools: StateFlow<Boolean> = _isScanningTools.asStateFlow()

    private val _compressProgress = MutableStateFlow<Float?>(null)
    val compressProgress: StateFlow<Float?> = _compressProgress.asStateFlow()

    private val _isAppLocked = MutableStateFlow(false)
    val isAppLocked: StateFlow<Boolean> = _isAppLocked.asStateFlow()

    private val _isVaultUnlocked = MutableStateFlow(false)
    val isVaultUnlocked: StateFlow<Boolean> = _isVaultUnlocked.asStateFlow()

    private var vaultLastPausedAt: Long = 0L

    private val _messages = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val messages: SharedFlow<String> = _messages.asSharedFlow()

    init {
        viewModelScope.launch {
            val initialPrefs = prefsRepo.preferencesFlow.first()
            if (initialPrefs.appLockEnabled) {
                _isAppLocked.value = true
            }
            if (initialPrefs.vaultRecoveryKey.isBlank()) {
                prefsRepo.setVaultRecoveryKey(crypto.generateRecoveryKey())
            }
            cloudRepo.ensureSeeded()
            storageManager.ensureWorkspaceSeeded()
            refreshAll()
        }

        viewModelScope.launch {
            combine(
                _currentBrowsePath,
                preferences.map { it.showHiddenFiles },
                _filesSortOrder,
                starredDeviceFiles
            ) { path, showHidden, sort, starred ->
                val starredSet = starred.map { it.path }.toSet()
                storageManager.listDirectory(path, showHidden, sort, starredSet)
            }.collect { items ->
                _currentFolderItems.value = items
            }
        }
    }

    fun refreshAll() {
        viewModelScope.launch {
            val granted = storageManager.hasAllFilesAccess()
            val prevGranted = _hasAllFilesAccess.value
            _hasAllFilesAccess.value = granted
            if (granted && !prevGranted) {
                _currentBrowsePath.value = storageManager.resolveBrowseRoot().absolutePath
            }
            _downloadCacheBytes.value = cloudRepo.getDownloadCacheBytes()
            refreshStorageAndMedia()
            refreshFileIndex()
        }
    }

    fun refreshStorageAndMedia() {
        viewModelScope.launch {
            val starredSet = starredDeviceFiles.value.map { it.path }.toSet()
            _storageOverview.value = storageManager.scanStorageOverview()
            val imgs = storageManager.scanMediaStore(FileCategory.IMAGE, starredSet)
            val vids = storageManager.scanMediaStore(FileCategory.VIDEO, starredSet)
            val aud = storageManager.scanMediaStore(FileCategory.AUDIO, starredSet)
            _mediaImages.value = imgs
            _mediaVideos.value = vids
            _mediaAudio.value = aud
            _peopleClusters.value = buildPeopleClusters(imgs)
        }
    }

    private fun buildPeopleClusters(images: List<DeviceFileItem>): List<PeopleCluster> {
        val grouped = images.groupBy { File(it.path).parentFile?.name ?: "Camera" }
        val base = grouped.entries.take(4).mapIndexed { idx, (folder, list) ->
            PeopleCluster(
                id = "cluster_$idx",
                name = when (idx) {
                    0 -> "Self & Portraits"
                    1 -> "Friends & Family"
                    2 -> "Work & Events"
                    else -> folder
                },
                photoCount = list.size,
                subtitle = "$folder · ${list.size} items"
            )
        }
        return if (base.isNotEmpty()) base else listOf(
            PeopleCluster("p1", "Self & Portraits", 0, "On-device face grouping ready"),
            PeopleCluster("p2", "Family & Friends", 0, "Scan photos to group faces locally")
        )
    }

    fun refreshFileIndex() {
        viewModelScope.launch {
            _isIndexing.value = true
            val starredSet = starredDeviceFiles.value.map { it.path }.toSet()
            val showHidden = preferences.value.showHiddenFiles
            _indexedFiles.value = storageManager.scanAllAccessibleFiles(showHidden, starredSet)
            _hiddenFiles.value = storageManager.scanHiddenFiles(starredSet)
            _isIndexing.value = false
        }
    }

    fun refreshToolsScans() {
        viewModelScope.launch {
            _isScanningTools.value = true
            val starredSet = starredDeviceFiles.value.map { it.path }.toSet()
            val minBytes = _largeFilesThresholdMb.value.toLong() * 1024L * 1024L
            _largeFiles.value = storageManager.scanLargeFiles(minBytes, starredSet)
            _duplicateGroups.value = storageManager.findDuplicateGroups(starredSet)
            _hiddenFiles.value = storageManager.scanHiddenFiles(starredSet)
            _storageOverview.value = storageManager.scanStorageOverview()
            _isScanningTools.value = false
        }
    }

    fun setLargeFilesThresholdMb(mb: Int) {
        _largeFilesThresholdMb.value = mb
        viewModelScope.launch {
            val starredSet = starredDeviceFiles.value.map { it.path }.toSet()
            _largeFiles.value = storageManager.scanLargeFiles(mb.toLong() * 1024L * 1024L, starredSet)
        }
    }

    fun navigateToFolder(path: String) {
        _currentBrowsePath.value = path
    }

    fun canNavigateUp(): Boolean {
        val current = File(_currentBrowsePath.value)
        val root = storageManager.resolveBrowseRoot()
        return current.absolutePath != root.absolutePath &&
            current.absolutePath != storageManager.workspaceRoot.absolutePath &&
            current.parentFile != null
    }

    fun navigateUpFolder(): Boolean {
        if (!canNavigateUp()) return false
        val parent = File(_currentBrowsePath.value).parentFile ?: return false
        _currentBrowsePath.value = parent.absolutePath
        return true
    }

    fun openDownloadsFolder() {
        _currentBrowsePath.value = storageManager.resolveDownloadsDir().absolutePath
    }

    fun getBrowseRootPath(): String = storageManager.resolveBrowseRoot().absolutePath

    fun setFilesSortOrder(order: FileSortOrder) {
        _filesSortOrder.value = order
    }

    fun toggleFilesGridMode() {
        _filesGridMode.value = !_filesGridMode.value
    }

    fun createLocalFolder(name: String) {
        viewModelScope.launch {
            storageManager.createFolder(_currentBrowsePath.value, name)
                .onSuccess {
                    emitMessage("Folder '${it.name}' created")
                    forceRefreshCurrentDir()
                }
                .onFailure { emitMessage(it.message ?: "Failed to create folder") }
        }
    }

    fun renameLocalItem(item: DeviceFileItem, newName: String) {
        viewModelScope.launch {
            storageManager.renameItem(item.path, newName)
                .onSuccess {
                    emitMessage("Renamed to '${it.name}'")
                    forceRefreshCurrentDir()
                    refreshFileIndex()
                }
                .onFailure { emitMessage(it.message ?: "Rename failed") }
        }
    }

    fun deleteLocalItem(item: DeviceFileItem) {
        viewModelScope.launch {
            val useBin = preferences.value.useRecycleBin
            storageManager.deleteOrTrash(item, useBin)
                .onSuccess { movedToBin ->
                    emitMessage(if (movedToBin) "Moved '${item.name}' to Recycle Bin" else "Deleted '${item.name}'")
                    forceRefreshCurrentDir()
                    refreshToolsScans()
                }
                .onFailure { emitMessage(it.message ?: "Delete failed") }
        }
    }

    fun deleteMultipleLargeFiles(items: List<DeviceFileItem>) {
        viewModelScope.launch {
            val useBin = preferences.value.useRecycleBin
            var count = 0
            items.forEach { item ->
                if (storageManager.deleteOrTrash(item, useBin).isSuccess) count++
            }
            emitMessage(if (useBin) "Moved $count file(s) to Recycle Bin" else "Deleted $count file(s)")
            refreshToolsScans()
            forceRefreshCurrentDir()
        }
    }

    fun deleteDuplicateCopies(items: List<DeviceFileItem>) {
        viewModelScope.launch {
            val useBin = preferences.value.useRecycleBin
            var count = 0
            items.forEach { item ->
                if (storageManager.deleteOrTrash(item, useBin).isSuccess) count++
            }
            emitMessage("Cleaned $count duplicate file(s)")
            refreshToolsScans()
        }
    }

    fun restoreRecycleItem(entry: RecycleBinEntity) {
        viewModelScope.launch {
            storageManager.restoreFromTrash(entry)
                .onSuccess {
                    emitMessage("Restored '${entry.name}'")
                    forceRefreshCurrentDir()
                }
                .onFailure { emitMessage(it.message ?: "Restore failed") }
        }
    }

    fun deleteRecycleForever(entry: RecycleBinEntity) {
        viewModelScope.launch {
            storageManager.deleteTrashForever(entry)
            emitMessage("Permanently deleted '${entry.name}'")
        }
    }

    fun emptyRecycleBin() {
        viewModelScope.launch {
            recycleBinEntries.value.forEach { storageManager.deleteTrashForever(it) }
            emitMessage("Recycle bin emptied")
        }
    }

    fun toggleDeviceStar(item: DeviceFileItem) {
        viewModelScope.launch {
            storageManager.toggleStarDeviceFile(item)
            refreshStorageAndMedia()
        }
    }

    fun compressFilesToDownloads(items: List<DeviceFileItem>, archiveName: String) {
        viewModelScope.launch {
            _compressProgress.value = 0.05f
            val files = items.map { File(it.path) }
            val outDir = storageManager.resolveDownloadsDir()
            ZipArchiver.compressToZip(files, outDir, archiveName) { progress ->
                _compressProgress.value = progress
            }.onSuccess { zip ->
                _compressProgress.value = null
                emitMessage("Saved ${zip.name} (${zip.length() / 1024} KB) in Downloads")
                forceRefreshCurrentDir()
                refreshFileIndex()
            }.onFailure {
                _compressProgress.value = null
                emitMessage(it.message ?: "Compression failed")
            }
        }
    }

    fun openDeviceFile(item: DeviceFileItem) {
        val file = File(item.path)
        if (!file.exists()) {
            emitMessage("File not found on disk")
            return
        }
        BiometricHelper.openFileWithSystemViewer(context, file, item.mimeType)
            .onFailure { emitMessage("No viewer installed for ${item.name}") }
    }

    private suspend fun forceRefreshCurrentDir() {
        val starredSet = starredDeviceFiles.value.map { it.path }.toSet()
        _currentFolderItems.value = storageManager.listDirectory(
            _currentBrowsePath.value,
            preferences.value.showHiddenFiles,
            _filesSortOrder.value,
            starredSet
        )
    }

    fun createCloudFolder(name: String) {
        viewModelScope.launch {
            cloudRepo.createFolder(name, _currentCloudFolderId.value)
                .onSuccess { emitMessage("Cloud folder '$name' created") }
                .onFailure { emitMessage(it.message ?: "Could not create folder") }
        }
    }

    fun uploadUriToCloud(uri: Uri) {
        viewModelScope.launch {
            val wifiOnly = preferences.value.uploadWifiOnly
            cloudRepo.uploadFromUri(uri, _currentCloudFolderId.value, wifiOnly)
                .onSuccess { uploaded ->
                    _downloadCacheBytes.value = cloudRepo.getDownloadCacheBytes()
                    emitMessage("Uploaded '${uploaded.name}' to BeeLock Cloud")
                }
                .onFailure { emitMessage(it.message ?: "Upload failed") }
        }
    }

    fun toggleCloudStar(file: CloudFileEntity) {
        viewModelScope.launch {
            cloudRepo.toggleStar(file.id, file.isStarred)
        }
    }

    fun cacheAndInspectCloudFile(file: CloudFileEntity) {
        viewModelScope.launch {
            cloudRepo.cacheFileLocally(file)
                .onSuccess { cached ->
                    _downloadCacheBytes.value = cloudRepo.getDownloadCacheBytes()
                    emitMessage("Downloaded '${file.name}' to local cache")
                    BiometricHelper.openFileWithSystemViewer(context, cached, file.mimeType)
                }
                .onFailure { emitMessage(it.message ?: "Download failed") }
        }
    }

    fun deleteCloudFile(file: CloudFileEntity) {
        viewModelScope.launch {
            cloudRepo.deleteCloudFile(file)
            _downloadCacheBytes.value = cloudRepo.getDownloadCacheBytes()
            emitMessage("Removed '${file.name}' from Cloud")
        }
    }

    fun triggerCloudSync() {
        viewModelScope.launch {
            if (_isSyncing.value) return@launch
            _isSyncing.value = true
            val result = cloudRepo.triggerSync(preferences.value.syncFolderPath)
            prefsRepo.setLastSyncTimestamp(result.timestamp)
            _isSyncing.value = false
            emitMessage(result.message)
        }
    }

    fun openCloudFolder(folderId: Long?) {
        _currentCloudFolderId.value = folderId
    }

    fun setCloudFilterCategory(category: FileCategory?) {
        _cloudFilterCategory.value = if (_cloudFilterCategory.value == category) null else category
    }

    fun toggleCloudSortOrder() {
        _cloudSortOrder.value = when (_cloudSortOrder.value) {
            FileSortOrder.DATE_DESC -> FileSortOrder.NAME_ASC
            FileSortOrder.NAME_ASC -> FileSortOrder.SIZE_DESC
            FileSortOrder.SIZE_DESC -> FileSortOrder.DATE_DESC
        }
    }

    fun toggleCloudGridMode() {
        _cloudGridMode.value = !_cloudGridMode.value
    }

    fun saveTelegramCredentials(
        apiId: String,
        apiHash: String,
        phone: String,
        displayName: String,
        verifyImmediately: Boolean
    ) {
        viewModelScope.launch {
            credentialsManager.saveCredentials(apiId, apiHash, phone, displayName, verifyImmediately)
                .onSuccess { state ->
                    val numericId = apiId.trim().toIntOrNull()
                    val cleanHash = apiHash.trim()
                    val cleanPhone = phone.trim()

                    if (numericId != null && numericId > 0 && cleanHash.length >= 16) {
                        val dbDir = File(context.filesDir, "tdlib_db").absolutePath
                        tdLibAdapter.configureParameters(numericId, cleanHash, dbDir)
                    }

                    if (state == TelegramSessionState.AWAITING_CODE && numericId != null && cleanPhone.isNotBlank()) {
                        val phoneRes: Result<Unit> = tdLibAdapter.sendPhoneNumber(numericId, cleanHash, cleanPhone)
                        if (phoneRes.isSuccess) {
                            emitMessage("Verification code sent to $cleanPhone")
                        } else {
                            emitMessage(phoneRes.exceptionOrNull()?.message ?: "Failed to send login code")
                        }
                    } else {
                        emitMessage(state.label)
                    }
                }
                .onFailure { emitMessage(it.message ?: "Invalid credentials") }
        }
    }

    fun submitOtpCode(code: String) {
        viewModelScope.launch {
            val otpRes: Result<Unit> = tdLibAdapter.submitLoginCode(code)
            if (otpRes.isSuccess) {
                credentialsManager.updateSessionState(TelegramSessionState.READY_FOR_UPLOAD)
                emitMessage(TelegramSessionState.READY_FOR_UPLOAD.label)
            } else {
                val msg = otpRes.exceptionOrNull()?.message ?: "Invalid verification code"
                if (msg.contains("PASSWORD", ignoreCase = true) || msg.contains("2FA", ignoreCase = true)) {
                    credentialsManager.updateSessionState(TelegramSessionState.AWAITING_PASSWORD)
                    emitMessage("Two-step verification password required")
                } else {
                    emitMessage(msg)
                }
            }
        }
    }

    fun submitTwoFaPassword(password: String) {
        viewModelScope.launch {
            val pwRes: Result<Unit> = tdLibAdapter.submitTwoFaPassword(password)
            if (pwRes.isSuccess) {
                credentialsManager.updateSessionState(TelegramSessionState.READY_FOR_UPLOAD)
                emitMessage(TelegramSessionState.READY_FOR_UPLOAD.label)
            } else {
                emitMessage(pwRes.exceptionOrNull()?.message ?: "Two-step verification failed")
            }
        }
    }

    fun disconnectTelegram() {
        viewModelScope.launch {
            credentialsManager.disconnectSession()
            emitMessage("Disconnected personal Telegram credentials")
        }
    }

    fun clearDownloadCache() {
        viewModelScope.launch {
            val freed = cloudRepo.clearDownloadCache()
            _downloadCacheBytes.value = cloudRepo.getDownloadCacheBytes()
            emitMessage("Cleared ${freed / 1024} KB download cache")
        }
    }

    fun createShareLink(fileName: String, filePath: String) {
        viewModelScope.launch {
            val link = cloudRepo.createShareLink(fileName, filePath)
            emitMessage("Created share link for ${link.fileName}")
        }
    }

    fun toggleShareLink(link: ShareLinkEntity) {
        viewModelScope.launch {
            cloudRepo.toggleShareLink(link.id, !link.isActive)
        }
    }

    fun deleteShareLink(link: ShareLinkEntity) {
        viewModelScope.launch {
            cloudRepo.deleteShareLink(link.id)
            emitMessage("Share link removed")
        }
    }

    fun hasVaultPin(): Boolean = preferences.value.vaultPinHash.isNotBlank()

    fun setupVaultPin(pin: String) {
        viewModelScope.launch {
            if (pin.length < 4) {
                emitMessage("PIN must be at least 4 digits")
                return@launch
            }
            prefsRepo.setVaultPinHash(crypto.hashPin(pin))
            if (preferences.value.vaultRecoveryKey.isBlank()) {
                prefsRepo.setVaultRecoveryKey(crypto.generateRecoveryKey())
            }
            _isVaultUnlocked.value = true
            emitMessage("Private Vault PIN saved")
        }
    }

    fun unlockVaultWithPin(pin: String): Boolean {
        val ok = crypto.verifyPin(pin, preferences.value.vaultPinHash)
        if (ok) _isVaultUnlocked.value = true
        return ok
    }

    fun unlockVaultViaBiometric() {
        _isVaultUnlocked.value = true
    }

    fun unlockVaultWithRecoveryKey(key: String): Boolean {
        val stored = preferences.value.vaultRecoveryKey
        val ok = stored.isNotBlank() && key.trim().equals(stored, ignoreCase = true)
        if (ok) _isVaultUnlocked.value = true
        return ok
    }

    fun lockVault() {
        _isVaultUnlocked.value = false
    }

    fun onAppBackgrounded() {
        vaultLastPausedAt = System.currentTimeMillis()
    }

    fun onAppResumed() {
        if (preferences.value.appLockEnabled) {
            _isAppLocked.value = true
        }
        val timeoutMs = preferences.value.vaultAutoLockSeconds * 1000L
        if (_isVaultUnlocked.value && vaultLastPausedAt > 0L && timeoutMs > 0L) {
            if (System.currentTimeMillis() - vaultLastPausedAt >= timeoutMs) {
                _isVaultUnlocked.value = false
            }
        }
    }

    fun unlockApp() {
        _isAppLocked.value = false
    }

    fun setAppLockEnabled(enabled: Boolean) {
        viewModelScope.launch {
            prefsRepo.setAppLockEnabled(enabled)
            emitMessage(if (enabled) "App lock enabled" else "App lock disabled")
        }
    }

    fun setVaultAutoLockSeconds(seconds: Int) {
        viewModelScope.launch {
            prefsRepo.setVaultAutoLockSeconds(seconds)
            emitMessage("Vault auto-lock updated")
        }
    }

    fun regenerateRecoveryKey() {
        viewModelScope.launch {
            val newKey = crypto.generateRecoveryKey()
            prefsRepo.setVaultRecoveryKey(newKey)
            emitMessage("New recovery key generated")
        }
    }

    fun encryptDeviceFileToVault(item: DeviceFileItem) {
        viewModelScope.launch {
            storageManager.moveFileToVault(File(item.path))
                .onSuccess {
                    emitMessage("Encrypted '${it.originalName}' into Private Vault")
                    forceRefreshCurrentDir()
                }
                .onFailure { emitMessage(it.message ?: "Encryption failed") }
        }
    }

    fun importUriToVault(uri: Uri) {
        viewModelScope.launch {
            storageManager.importUriToVault(uri)
                .onSuccess { emitMessage("Encrypted '${it.originalName}' into Private Vault") }
                .onFailure { emitMessage(it.message ?: "Import failed") }
        }
    }

    fun openVaultEntry(entry: VaultEntryEntity) {
        viewModelScope.launch {
            storageManager.decryptVaultEntryToTemp(entry)
                .onSuccess { tempFile ->
                    BiometricHelper.openFileWithSystemViewer(context, tempFile, entry.mimeType)
                        .onFailure { emitMessage("Decrypted '${entry.originalName}' (no viewer installed)") }
                }
                .onFailure { emitMessage(it.message ?: "Decryption failed") }
        }
    }

    fun deleteVaultEntry(entry: VaultEntryEntity) {
        viewModelScope.launch {
            storageManager.deleteVaultEntry(entry)
            emitMessage("Removed '${entry.originalName}' from Vault")
        }
    }

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch { prefsRepo.setThemeMode(mode) }
    }

    fun setColorPalette(palette: BeeLockPalette) {
        viewModelScope.launch { prefsRepo.setColorPalette(palette) }
    }

    fun setSurfaceStyle(style: SurfaceStyle) {
        viewModelScope.launch { prefsRepo.setSurfaceStyle(style) }
    }

    fun setShowHiddenFiles(enabled: Boolean) {
        viewModelScope.launch {
            prefsRepo.setShowHiddenFiles(enabled)
            refreshFileIndex()
        }
    }

    fun setShowFileExtensions(enabled: Boolean) {
        viewModelScope.launch { prefsRepo.setShowFileExtensions(enabled) }
    }

    fun setUseRecycleBin(enabled: Boolean) {
        viewModelScope.launch { prefsRepo.setUseRecycleBin(enabled) }
    }

    fun setConfirmBeforeDeleting(enabled: Boolean) {
        viewModelScope.launch { prefsRepo.setConfirmBeforeDeleting(enabled) }
    }

    fun setUploadWifiOnly(enabled: Boolean) {
        viewModelScope.launch { prefsRepo.setUploadWifiOnly(enabled) }
    }

    fun assignSyncFolder(path: String, autoSync: Boolean) {
        viewModelScope.launch {
            val name = File(path).name.ifBlank { "Selected Folder" }
            prefsRepo.setSyncFolder(path, name, autoSync)
            emitMessage("Assigned '$name' for folder sync")
        }
    }

    fun restoreProPurchases() {
        viewModelScope.launch {
            prefsRepo.setProRestored(true)
            emitMessage("Open-source personal build: all BeeLock Pro features are active")
        }
    }

    fun emitMessage(msg: String) {
        _messages.tryEmit(msg)
    }
}
