package com.example.ui.navigation

import kotlinx.serialization.Serializable

@Serializable
object HomeRoute

@Serializable
object FilesRoute

@Serializable
object CloudRoute

@Serializable
data class SearchRoute(val initialCategory: String? = null)

@Serializable
object ToolsRoute

@Serializable
object SettingsRoute

@Serializable
object VaultRoute

@Serializable
data class LibraryFilterRoute(val filterType: String)

@Serializable
object StorageAnalyzerRoute

@Serializable
object LargeFilesRoute

@Serializable
object DuplicatesRoute

@Serializable
object RecycleBinRoute

@Serializable
object HiddenFilesRoute

@Serializable
object TelegramCredentialsRoute
