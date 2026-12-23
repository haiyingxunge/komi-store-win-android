package zed.rainxch.core.data.services

import zed.rainxch.core.domain.model.system.Platform
import java.io.File

class DesktopFileLocationsProvider(
    private val platform: Platform,
) : FileLocationsProvider {
    override fun appDownloadsDir(): String {
        val baseDir =
            when (platform) {
                Platform.WINDOWS -> {
                    val appData =
                        System.getenv("LOCALAPPDATA")
                            ?: (System.getProperty("user.home") + "\\AppData\\Local")
                    File(appData, "GithubStore\\Downloads")
                }

                else -> {
                    File(System.getProperty("user.home"), ".githubstore/downloads")
                }
            }

        if (!baseDir.exists()) {
            baseDir.mkdirs()
        }

        return baseDir.absolutePath
    }

    override fun setExecutableIfNeeded(path: String) = Unit

    override fun userDownloadsDir(): String {
        val appSubdirName = "Komi Store Downloads"
        val downloadsDir =
            when (platform) {
                Platform.WINDOWS -> {
                    val userProfile =
                        System.getenv("USERPROFILE")
                            ?: System.getProperty("user.home")
                    File(userProfile, "Downloads").resolve(appSubdirName)
                }

                else -> {
                    File(System.getProperty("user.home"), "Downloads").resolve(appSubdirName)
                }
            }

        if (!downloadsDir.exists()) {
            downloadsDir.mkdirs()
        }

        return downloadsDir.absolutePath
    }

    override fun getCacheSizeBytes(): Long {
        val appDir = File(appDownloadsDir())
        val userDir = File(userDownloadsDir())
        return calculateDirSize(appDir) + calculateDirSize(userDir)
    }

    override fun clearCacheFiles(): Boolean {
        val appDir = File(appDownloadsDir())
        val userDir = File(userDownloadsDir())
        val appCleared = deleteDirectoryContents(appDir)
        val userCleared = deleteDirectoryContents(userDir)
        return appCleared && userCleared
    }

    private fun calculateDirSize(dir: File): Long {
        if (!dir.exists()) return 0L
        var size = 0L
        dir.listFiles()?.forEach { file ->
            size += if (file.isDirectory) calculateDirSize(file) else file.length()
        }
        return size
    }

    private fun deleteDirectoryContents(dir: File): Boolean {
        if (!dir.exists()) return true
        var allDeleted = true
        dir.listFiles()?.forEach { file ->
            if (file.isDirectory) {
                if (!deleteDirectoryContents(file)) allDeleted = false
                if (!file.delete()) allDeleted = false
            } else {
                if (!file.delete()) allDeleted = false
            }
        }
        return allDeleted
    }
}
