package zed.rainxch.core.data.utils

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import zed.rainxch.core.domain.helpers.AppLauncher
import zed.rainxch.core.domain.logging.KomiStoreLogger
import zed.rainxch.core.domain.model.installation.InstalledApp
import zed.rainxch.core.domain.model.system.Platform
import java.io.File

class DesktopAppLauncher(
    private val logger: KomiStoreLogger,
    private val platform: Platform,
) : AppLauncher {
    override suspend fun launchApp(installedApp: InstalledApp): Result<Unit> =
        withContext(Dispatchers.IO) {
            runCatching {
                when (platform) {
                    Platform.WINDOWS -> launchWindowsApp(installedApp)
                    else -> throw Exception("Unsupported platform: $platform")
                }
            }.onFailure { error ->
                logger.error("Failed to launch app ${installedApp.appName}: ${error.message}")
            }
        }

    override suspend fun canLaunchApp(installedApp: InstalledApp): Boolean =
        withContext(Dispatchers.IO) {
            when (platform) {
                Platform.WINDOWS -> canLaunchWindowsApp(installedApp)
                else -> false
            }
        }

    private fun launchWindowsApp(installedApp: InstalledApp) {
        val programFiles =
            listOfNotNull(
                System.getenv("ProgramFiles"),
                System.getenv("ProgramFiles(x86)"),
                System.getenv("LOCALAPPDATA"),
            )

        var launched = false

        for (basePath in programFiles) {
            val possiblePaths =
                listOf(
                    File(basePath, installedApp.appName),
                    File(basePath, installedApp.repoName),
                    File(basePath, installedApp.packageName.substringAfterLast(".")),
                )

            for (appDir in possiblePaths) {
                if (appDir.exists() && appDir.isDirectory) {
                    val exeFiles =
                        appDir
                            .walkTopDown()
                            .maxDepth(3)
                            .filter { it.extension.equals("exe", ignoreCase = true) }
                            .filter { !it.name.contains("uninstall", ignoreCase = true) }
                            .toList()

                    val mainExe =
                        exeFiles.find {
                            it.nameWithoutExtension.equals(installedApp.appName, ignoreCase = true) ||
                                it.nameWithoutExtension.equals(
                                    installedApp.repoName,
                                    ignoreCase = true,
                                )
                        } ?: exeFiles.firstOrNull()

                    if (mainExe != null) {
                        ProcessBuilder("cmd", "/c", "start", "", mainExe.absolutePath)
                            .start()
                        launched = true
                        logger.debug("Launched Windows app from: ${mainExe.absolutePath}")
                        break
                    }
                }
            }
            if (launched) break
        }

        if (!launched) {
            val appNameVariations =
                listOf(
                    installedApp.appName,
                    installedApp.repoName,
                    installedApp.appName.replace(" ", ""),
                )

            for (name in appNameVariations) {
                try {
                    ProcessBuilder("cmd", "/c", "start", "", name)
                        .start()
                    launched = true
                    logger.debug("Launched Windows app using shell: $name")
                    break
                } catch (e: Exception) {
                }
            }
        }

        if (!launched) {
            val displayName = findWindowsDisplayName(installedApp)
            if (displayName != null) {
                val installLocation = getWindowsInstallLocation(displayName)
                if (installLocation != null) {
                    val installDir = File(installLocation)
                    val exeFiles =
                        installDir.listFiles { file ->
                            file.extension.equals("exe", ignoreCase = true) &&
                                !file.name.contains("uninstall", ignoreCase = true)
                        }

                    val mainExe = exeFiles?.firstOrNull()
                    if (mainExe != null) {
                        ProcessBuilder("cmd", "/c", "start", "", mainExe.absolutePath)
                            .start()
                        launched = true
                        logger.debug("Launched Windows app from registry location: ${mainExe.absolutePath}")
                    }
                }
            }
        }

        if (!launched) {
            throw Exception("Could not find executable for ${installedApp.appName}")
        }
    }

    private fun canLaunchWindowsApp(installedApp: InstalledApp): Boolean {
        val programFiles =
            listOfNotNull(
                System.getenv("ProgramFiles"),
                System.getenv("ProgramFiles(x86)"),
            )

        for (basePath in programFiles) {
            val appDir = File(basePath, installedApp.appName)
            if (appDir.exists() && appDir.isDirectory) {
                val hasExe =
                    appDir
                        .walkTopDown()
                        .maxDepth(3)
                        .any { it.extension.equals("exe", ignoreCase = true) }
                if (hasExe) return true
            }
        }

        return false
    }

    private fun findWindowsDisplayName(installedApp: InstalledApp): String? {
        val searchName = installedApp.appName
        val result =
            executeCommand(
                "powershell",
                "-Command",
                "Get-ItemProperty HKLM:\\Software\\Microsoft\\Windows\\CurrentVersion\\Uninstall\\* | Where-Object { \$_.DisplayName -like '*$searchName*' } | Select-Object -First 1 -ExpandProperty DisplayName",
            )
        return result.trim().takeIf { it.isNotBlank() }
    }

    private fun getWindowsInstallLocation(displayName: String): String? {
        val result =
            executeCommand(
                "powershell",
                "-Command",
                "Get-ItemProperty HKLM:\\Software\\Microsoft\\Windows\\CurrentVersion\\Uninstall\\* | Where-Object { \$_.DisplayName -eq '$displayName' } | Select-Object -First 1 -ExpandProperty InstallLocation",
            )
        return result.trim().takeIf { it.isNotBlank() }
    }

    private fun executeCommand(vararg command: String): String =
        try {
            val process =
                ProcessBuilder(*command)
                    .redirectErrorStream(true)
                    .start()

            val output = process.inputStream.bufferedReader().readText()
            process.waitFor()
            output
        } catch (e: Exception) {
            ""
        }
}
