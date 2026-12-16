package com.example.ui

import android.Manifest
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.example.data.crypto.BiometricHelper
import com.example.data.storage.DeviceFileItem
import com.example.data.storage.FileSortOrder
import com.example.ui.components.AppLockOverlay
import com.example.ui.components.BeeLockNavigationRail
import com.example.ui.components.BeeLockTab
import com.example.ui.components.FloatingBottomNavBar
import com.example.ui.navigation.CloudRoute
import com.example.ui.navigation.DuplicatesRoute
import com.example.ui.navigation.FilesRoute
import com.example.ui.navigation.HiddenFilesRoute
import com.example.ui.navigation.HomeRoute
import com.example.ui.navigation.LargeFilesRoute
import com.example.ui.navigation.LibraryFilterRoute
import com.example.ui.navigation.RecycleBinRoute
import com.example.ui.navigation.SearchRoute
import com.example.ui.navigation.SettingsRoute
import com.example.ui.navigation.StorageAnalyzerRoute
import com.example.ui.navigation.TelegramCredentialsRoute
import com.example.ui.navigation.ToolsRoute
import com.example.ui.navigation.VaultRoute
import com.example.ui.screens.CloudScreen
import com.example.ui.screens.DuplicatesScreen
import com.example.ui.screens.FilesScreen
import com.example.ui.screens.HiddenFilesScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LargeFilesScreen
import com.example.ui.screens.LibraryFilterScreen
import com.example.ui.screens.RecycleBinScreen
import com.example.ui.screens.SearchScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.StorageAnalyzerScreen
import com.example.ui.screens.TelegramCredentialsScreen
import com.example.ui.screens.ToolsScreen
import com.example.ui.screens.VaultScreen
import com.example.ui.theme.BeeLockTheme
import kotlinx.coroutines.flow.collectLatest

@Composable
fun BeeLockApp(
    viewModel: BeeLockViewModel,
    activity: FragmentActivity
) {
    val prefs by viewModel.preferences.collectAsStateWithLifecycle()
    val credentials by viewModel.telegramCredentials.collectAsStateWithLifecycle()
    val cloudFolders by viewModel.cloudFolders.collectAsStateWithLifecycle()
    val cloudFiles by viewModel.cloudFiles.collectAsStateWithLifecycle()
    val vaultEntries by viewModel.vaultEntries.collectAsStateWithLifecycle()
    val recycleBinEntries by viewModel.recycleBinEntries.collectAsStateWithLifecycle()
    val shareLinks by viewModel.shareLinks.collectAsStateWithLifecycle()
    val starredDeviceEntities by viewModel.starredDeviceFiles.collectAsStateWithLifecycle()
    val storageOverview by viewModel.storageOverview.collectAsStateWithLifecycle()
    val hasAllFilesAccess by viewModel.hasAllFilesAccess.collectAsStateWithLifecycle()
    val currentBrowsePath by viewModel.currentBrowsePath.collectAsStateWithLifecycle()
    val currentFolderItems by viewModel.currentFolderItems.collectAsStateWithLifecycle()
    val filesSortOrder by viewModel.filesSortOrder.collectAsStateWithLifecycle()
    val filesGridMode by viewModel.filesGridMode.collectAsStateWithLifecycle()
    val cloudSortOrder by viewModel.cloudSortOrder.collectAsStateWithLifecycle()
    val cloudGridMode by viewModel.cloudGridMode.collectAsStateWithLifecycle()
    val cloudFilterCategory by viewModel.cloudFilterCategory.collectAsStateWithLifecycle()
    val currentCloudFolderId by viewModel.currentCloudFolderId.collectAsStateWithLifecycle()
    val indexedFiles by viewModel.indexedFiles.collectAsStateWithLifecycle()
    val largeFiles by viewModel.largeFiles.collectAsStateWithLifecycle()
    val largeFilesThresholdMb by viewModel.largeFilesThresholdMb.collectAsStateWithLifecycle()
    val duplicateGroups by viewModel.duplicateGroups.collectAsStateWithLifecycle()
    val hiddenFiles by viewModel.hiddenFiles.collectAsStateWithLifecycle()
    val mediaImages by viewModel.mediaImages.collectAsStateWithLifecycle()
    val mediaVideos by viewModel.mediaVideos.collectAsStateWithLifecycle()
    val mediaAudio by viewModel.mediaAudio.collectAsStateWithLifecycle()
    val peopleClusters by viewModel.peopleClusters.collectAsStateWithLifecycle()
    val downloadCacheBytes by viewModel.downloadCacheBytes.collectAsStateWithLifecycle()
    val isSyncing by viewModel.isSyncing.collectAsStateWithLifecycle()
    val isIndexing by viewModel.isIndexing.collectAsStateWithLifecycle()
    val isScanningTools by viewModel.isScanningTools.collectAsStateWithLifecycle()
    val compressProgress by viewModel.compressProgress.collectAsStateWithLifecycle()
    val isAppLocked by viewModel.isAppLocked.collectAsStateWithLifecycle()
    val isVaultUnlocked by viewModel.isVaultUnlocked.collectAsStateWithLifecycle()

    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        viewModel.messages.collectLatest { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    // Request media permissions cleanly on launch for MediaStore counts
    val mediaPermsLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) {
        viewModel.refreshStorageAndMedia()
    }
    LaunchedEffect(Unit) {
        val perms = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            arrayOf(
                Manifest.permission.READ_MEDIA_IMAGES,
                Manifest.permission.READ_MEDIA_VIDEO,
                Manifest.permission.READ_MEDIA_AUDIO
            )
        } else {
            arrayOf(Manifest.permission.READ_EXTERNAL_STORAGE)
        }
        mediaPermsLauncher.launch(perms)
    }

    val cloudUploadPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        uri?.let { viewModel.uploadUriToCloud(it) }
    }

    val vaultImportPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        uri?.let { viewModel.importUriToVault(it) }
    }

    val allFilesAccessLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) {
        viewModel.refreshAll()
    }

    val launchAllFilesSettings: () -> Unit = {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            val intent = Intent(Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION).apply {
                data = Uri.parse("package:${context.packageName}")
            }
            runCatching { allFilesAccessLauncher.launch(intent) }
                .onFailure {
                    allFilesAccessLauncher.launch(Intent(Settings.ACTION_MANAGE_ALL_FILES_ACCESS_PERMISSION))
                }
        }
    }

    BeeLockTheme(
        themeMode = prefs.themeMode,
        palette = prefs.colorPalette,
        surfaceStyle = prefs.surfaceStyle
    ) {
        val backgroundBrush = Brush.verticalGradient(
            colors = listOf(
                MaterialTheme.colorScheme.background,
                MaterialTheme.colorScheme.surfaceContainerLowest
            )
        )

        if (isAppLocked) {
            AppLockOverlay(
                hasPin = viewModel.hasVaultPin(),
                canUseBiometric = BiometricHelper.canAuthenticate(context),
                onTriggerBiometric = {
                    BiometricHelper.authenticate(
                        activity = activity,
                        title = "Unlock BeeLock",
                        subtitle = "Verify your identity to access files and vault",
                        onSuccess = { viewModel.unlockApp() },
                        onError = { viewModel.emitMessage(it) }
                    )
                },
                onUnlockWithPin = { pin ->
                    val ok = viewModel.unlockVaultWithPin(pin)
                    if (ok) viewModel.unlockApp()
                    ok
                },
                onUnlockFallback = { viewModel.unlockApp() }
            )
            return@BeeLockTheme
        }

        val navController = rememberNavController()
        val backStackEntry by navController.currentBackStackEntryAsState()
        val currentDest = backStackEntry?.destination

        val selectedTab: BeeLockTab? = when {
            currentDest?.hasRoute<HomeRoute>() == true -> BeeLockTab.HOME
            currentDest?.hasRoute<FilesRoute>() == true -> BeeLockTab.FILES
            currentDest?.hasRoute<CloudRoute>() == true -> BeeLockTab.CLOUD
            currentDest?.hasRoute<SearchRoute>() == true -> BeeLockTab.SEARCH
            currentDest?.hasRoute<ToolsRoute>() == true -> BeeLockTab.TOOLS
            else -> null
        }

        val navigateToTab: (BeeLockTab) -> Unit = { tab ->
            val route: Any = when (tab) {
                BeeLockTab.HOME -> HomeRoute
                BeeLockTab.FILES -> FilesRoute
                BeeLockTab.CLOUD -> CloudRoute
                BeeLockTab.SEARCH -> SearchRoute(null)
                BeeLockTab.TOOLS -> ToolsRoute
            }
            navController.navigate(route) {
                popUpTo(navController.graph.findStartDestination().id) {
                    saveState = true
                }
                launchSingleTop = true
                restoreState = true
            }
        }

        val starredDeviceItems = remember(starredDeviceEntities) {
            starredDeviceEntities.map {
                DeviceFileItem(
                    path = it.path,
                    name = it.name,
                    isDirectory = it.isDirectory,
                    sizeBytes = it.sizeBytes,
                    lastModified = it.starredAt,
                    mimeType = it.mimeType,
                    category = com.example.ui.components.inferCategory(it.name),
                    isStarred = true
                )
            }
        }

        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .background(backgroundBrush)
        ) {
            val useRail = maxWidth >= 700.dp

            Row(modifier = Modifier.fillMaxSize()) {
                if (useRail && selectedTab != null) {
                    BeeLockNavigationRail(
                        selectedTab = selectedTab,
                        onSelectTab = navigateToTab
                    )
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxSize()
                        .windowInsetsPadding(WindowInsets.statusBars),
                    contentAlignment = Alignment.TopCenter
                ) {
                    NavHost(
                        navController = navController,
                        startDestination = HomeRoute,
                        enterTransition = { fadeIn(animationSpec = tween(180)) },
                        exitTransition = { fadeOut(animationSpec = tween(180)) },
                        popEnterTransition = { EnterTransition.None },
                        popExitTransition = {
                            scaleOut(
                                targetScale = 0.92f,
                                transformOrigin = TransformOrigin(0.5f, 0.5f)
                            ) + fadeOut(animationSpec = tween(180))
                        },
                        modifier = Modifier
                            .widthIn(max = 880.dp)
                            .fillMaxSize()
                    ) {
                        composable<HomeRoute> {
                            HomeScreen(
                                credentials = credentials,
                                cloudFolders = cloudFolders,
                                cloudFiles = cloudFiles,
                                storageOverview = storageOverview,
                                isSyncing = isSyncing,
                                showFileExtensions = prefs.showFileExtensions,
                                starredCount = cloudFiles.count { it.isStarred } + starredDeviceItems.size,
                                onOpenSearch = { navigateToTab(BeeLockTab.SEARCH) },
                                onOpenCloud = {
                                    viewModel.openCloudFolder(null)
                                    navigateToTab(BeeLockTab.CLOUD)
                                },
                                onOpenCloudFolder = { folderId ->
                                    viewModel.openCloudFolder(folderId)
                                    navigateToTab(BeeLockTab.CLOUD)
                                },
                                onUploadClick = { cloudUploadPicker.launch(arrayOf("*/*")) },
                                onCreateCloudFolder = viewModel::createCloudFolder,
                                onSyncClick = viewModel::triggerCloudSync,
                                onOpenVault = { navController.navigate(VaultRoute) },
                                onOpenLibraryFilter = { filter -> navController.navigate(LibraryFilterRoute(filter)) },
                                onOpenStorageAnalyzer = { navController.navigate(StorageAnalyzerRoute) },
                                onOpenSettings = { navController.navigate(SettingsRoute) },
                                onInspectCloudFile = viewModel::cacheAndInspectCloudFile,
                                onToggleCloudStar = viewModel::toggleCloudStar
                            )
                        }

                        composable<FilesRoute> {
                            FilesScreen(
                                currentPath = currentBrowsePath,
                                rootPath = viewModel.getBrowseRootPath(),
                                items = currentFolderItems,
                                hasAllFilesAccess = hasAllFilesAccess,
                                sortOrder = filesSortOrder,
                                isGridMode = filesGridMode,
                                showFileExtensions = prefs.showFileExtensions,
                                useRecycleBin = prefs.useRecycleBin,
                                confirmBeforeDeleting = prefs.confirmBeforeDeleting,
                                canNavigateUp = viewModel.canNavigateUp(),
                                onRequestAllFilesAccess = launchAllFilesSettings,
                                onNavigateToFolder = viewModel::navigateToFolder,
                                onNavigateUp = { viewModel.navigateUpFolder() },
                                onOpenSearch = { navigateToTab(BeeLockTab.SEARCH) },
                                onCycleSortOrder = {
                                    val next = when (filesSortOrder) {
                                        FileSortOrder.NAME_ASC -> FileSortOrder.DATE_DESC
                                        FileSortOrder.DATE_DESC -> FileSortOrder.SIZE_DESC
                                        FileSortOrder.SIZE_DESC -> FileSortOrder.NAME_ASC
                                    }
                                    viewModel.setFilesSortOrder(next)
                                },
                                onToggleGridMode = viewModel::toggleFilesGridMode,
                                onCreateFolder = viewModel::createLocalFolder,
                                onRenameItem = viewModel::renameLocalItem,
                                onDeleteItem = viewModel::deleteLocalItem,
                                onToggleStar = viewModel::toggleDeviceStar,
                                onMoveToVault = viewModel::encryptDeviceFileToVault,
                                onCompressItem = { item ->
                                    viewModel.compressFilesToDownloads(listOf(item), "${item.name.substringBeforeLast('.')}.zip")
                                },
                                onShareItem = { item -> viewModel.createShareLink(item.name, item.path) },
                                onOpenFile = viewModel::openDeviceFile
                            )
                        }

                        composable<CloudRoute> {
                            CloudScreen(
                                credentials = credentials,
                                folders = cloudFolders,
                                files = cloudFiles,
                                currentFolderId = currentCloudFolderId,
                                filterCategory = cloudFilterCategory,
                                sortOrder = cloudSortOrder,
                                isGridMode = cloudGridMode,
                                showFileExtensions = prefs.showFileExtensions,
                                onOpenSearch = { navigateToTab(BeeLockTab.SEARCH) },
                                onToggleFilterCategory = viewModel::setCloudFilterCategory,
                                onToggleSortOrder = viewModel::toggleCloudSortOrder,
                                onToggleGridMode = viewModel::toggleCloudGridMode,
                                onOpenTelegramCredentials = { navController.navigate(TelegramCredentialsRoute) },
                                onUploadClick = { cloudUploadPicker.launch(arrayOf("*/*")) },
                                onCreateFolder = viewModel::createCloudFolder,
                                onOpenFolder = viewModel::openCloudFolder,
                                onToggleStar = viewModel::toggleCloudStar,
                                onDownloadAndOpen = viewModel::cacheAndInspectCloudFile,
                                onShareCloudFile = { file ->
                                    viewModel.createShareLink(file.name, file.localStoragePath ?: file.name)
                                },
                                onDeleteCloudFile = viewModel::deleteCloudFile,
                                onSyncNow = viewModel::triggerCloudSync
                            )
                        }

                        composable<SearchRoute> { backEntry ->
                            val args = backEntry.toRoute<SearchRoute>()
                            SearchScreen(
                                initialCategory = args.initialCategory,
                                deviceFiles = indexedFiles,
                                cloudFiles = cloudFiles,
                                showFileExtensions = prefs.showFileExtensions,
                                onBack = { navigateToTab(BeeLockTab.HOME) },
                                onOpenDeviceFile = viewModel::openDeviceFile,
                                onOpenDeviceFolder = { path ->
                                    viewModel.navigateToFolder(path)
                                    navigateToTab(BeeLockTab.FILES)
                                },
                                onToggleDeviceStar = viewModel::toggleDeviceStar,
                                onInspectCloudFile = viewModel::cacheAndInspectCloudFile,
                                onToggleCloudStar = viewModel::toggleCloudStar
                            )
                        }

                        composable<ToolsRoute> {
                            ToolsScreen(
                                storageOverview = storageOverview,
                                recycleBinCount = recycleBinEntries.size,
                                compressProgress = compressProgress,
                                availableFilesForCompress = indexedFiles,
                                onOpenStorageAnalyzer = { navController.navigate(StorageAnalyzerRoute) },
                                onOpenLargeFiles = { navController.navigate(LargeFilesRoute) },
                                onOpenDuplicates = { navController.navigate(DuplicatesRoute) },
                                onOpenRecycleBin = { navController.navigate(RecycleBinRoute) },
                                onOpenDownloads = {
                                    viewModel.openDownloadsFolder()
                                    navigateToTab(BeeLockTab.FILES)
                                },
                                onOpenHiddenFiles = { navController.navigate(HiddenFilesRoute) },
                                onCompressSelected = viewModel::compressFilesToDownloads
                            )
                        }

                        composable<SettingsRoute> {
                            SettingsScreen(
                                prefs = prefs,
                                credentials = credentials,
                                downloadCacheBytes = downloadCacheBytes,
                                shareLinks = shareLinks,
                                browseRootPath = viewModel.getBrowseRootPath(),
                                isIndexing = isIndexing,
                                onBack = { navController.popBackStack() },
                                onThemeModeChange = viewModel::setThemeMode,
                                onPaletteChange = viewModel::setColorPalette,
                                onSurfaceStyleChange = viewModel::setSurfaceStyle,
                                onShowHiddenChange = viewModel::setShowHiddenFiles,
                                onShowExtensionsChange = viewModel::setShowFileExtensions,
                                onUseRecycleBinChange = viewModel::setUseRecycleBin,
                                onConfirmDeleteChange = viewModel::setConfirmBeforeDeleting,
                                onAppLockChange = viewModel::setAppLockEnabled,
                                onSetupVaultPin = viewModel::setupVaultPin,
                                onAutoLockChange = viewModel::setVaultAutoLockSeconds,
                                onRegenerateRecoveryKey = viewModel::regenerateRecoveryKey,
                                onToggleShareLink = viewModel::toggleShareLink,
                                onDeleteShareLink = viewModel::deleteShareLink,
                                onUploadWifiOnlyChange = viewModel::setUploadWifiOnly,
                                onAssignSyncFolder = viewModel::assignSyncFolder,
                                onClearDownloadCache = viewModel::clearDownloadCache,
                                onRebuildIndex = viewModel::refreshFileIndex,
                                onRestorePro = viewModel::restoreProPurchases,
                                onOpenTelegramCredentials = { navController.navigate(TelegramCredentialsRoute) },
                                onShowMessage = viewModel::emitMessage
                            )
                        }

                        composable<VaultRoute> {
                            VaultScreen(
                                hasPin = viewModel.hasVaultPin(),
                                isUnlocked = isVaultUnlocked,
                                canUseBiometric = BiometricHelper.canAuthenticate(context),
                                entries = vaultEntries,
                                autoLockSeconds = prefs.vaultAutoLockSeconds,
                                onBack = { navController.popBackStack() },
                                onSetupPin = viewModel::setupVaultPin,
                                onUnlockWithPin = viewModel::unlockVaultWithPin,
                                onUnlockWithRecoveryKey = viewModel::unlockVaultWithRecoveryKey,
                                onTriggerBiometric = {
                                    BiometricHelper.authenticate(
                                        activity = activity,
                                        title = "Unlock Private Vault",
                                        subtitle = "Authenticate to decrypt AES-256-GCM files",
                                        onSuccess = { viewModel.unlockVaultViaBiometric() },
                                        onError = { viewModel.emitMessage(it) }
                                    )
                                },
                                onLockVault = viewModel::lockVault,
                                onImportFileToVault = { vaultImportPicker.launch(arrayOf("*/*")) },
                                onOpenVaultEntry = viewModel::openVaultEntry,
                                onDeleteVaultEntry = viewModel::deleteVaultEntry
                            )
                        }

                        composable<LibraryFilterRoute> { backEntry ->
                            val args = backEntry.toRoute<LibraryFilterRoute>()
                            LibraryFilterScreen(
                                filterType = args.filterType,
                                images = mediaImages,
                                videos = mediaVideos,
                                audio = mediaAudio,
                                peopleClusters = peopleClusters,
                                cloudFiles = cloudFiles,
                                starredDeviceFiles = starredDeviceItems,
                                showFileExtensions = prefs.showFileExtensions,
                                onBack = { navController.popBackStack() },
                                onOpenDeviceFile = viewModel::openDeviceFile,
                                onToggleDeviceStar = viewModel::toggleDeviceStar,
                                onInspectCloudFile = viewModel::cacheAndInspectCloudFile,
                                onToggleCloudStar = viewModel::toggleCloudStar
                            )
                        }

                        composable<StorageAnalyzerRoute> {
                            StorageAnalyzerScreen(
                                overview = storageOverview,
                                onBack = { navController.popBackStack() },
                                onOpenLargeFiles = { navController.navigate(LargeFilesRoute) },
                                onOpenDuplicates = { navController.navigate(DuplicatesRoute) }
                            )
                        }

                        composable<LargeFilesRoute> {
                            LargeFilesScreen(
                                largeFiles = largeFiles,
                                thresholdMb = largeFilesThresholdMb,
                                isScanning = isScanningTools,
                                onBack = { navController.popBackStack() },
                                onRefresh = viewModel::refreshToolsScans,
                                onChangeThresholdMb = viewModel::setLargeFilesThresholdMb,
                                onDeleteSelected = viewModel::deleteMultipleLargeFiles,
                                onOpenFile = viewModel::openDeviceFile
                            )
                        }

                        composable<DuplicatesRoute> {
                            DuplicatesScreen(
                                groups = duplicateGroups,
                                isScanning = isScanningTools,
                                onBack = { navController.popBackStack() },
                                onRefresh = viewModel::refreshToolsScans,
                                onCleanExtras = viewModel::deleteDuplicateCopies
                            )
                        }

                        composable<RecycleBinRoute> {
                            RecycleBinScreen(
                                entries = recycleBinEntries,
                                onBack = { navController.popBackStack() },
                                onRestore = viewModel::restoreRecycleItem,
                                onDeleteForever = viewModel::deleteRecycleForever,
                                onEmptyAll = viewModel::emptyRecycleBin
                            )
                        }

                        composable<HiddenFilesRoute> {
                            HiddenFilesScreen(
                                hiddenFiles = hiddenFiles,
                                onBack = { navController.popBackStack() },
                                onRefresh = viewModel::refreshToolsScans,
                                onOpenFile = viewModel::openDeviceFile,
                                onDeleteItem = viewModel::deleteLocalItem
                            )
                        }

                        composable<TelegramCredentialsRoute> {
                            TelegramCredentialsScreen(
                                credentials = credentials,
                                onBack = { navController.popBackStack() },
                                onSaveCredentials = viewModel::saveTelegramCredentials,
                                onDisconnect = viewModel::disconnectTelegram
                            )
                        }
                    }

                    if (!useRail && selectedTab != null) {
                        FloatingBottomNavBar(
                            selectedTab = selectedTab,
                            onSelectTab = navigateToTab,
                            modifier = Modifier.align(Alignment.BottomCenter)
                        )
                    }

                    SnackbarHost(
                        hostState = snackbarHostState,
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .windowInsetsPadding(WindowInsets.safeDrawing)
                            .padding(bottom = if (!useRail && selectedTab != null) 84.dp else 16.dp)
                    )
                }
            }
        }
    }
}
