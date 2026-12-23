package zed.rainxch.core.data.services

import co.touchlab.kermit.Logger
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import zed.rainxch.core.domain.model.account.github.GithubAsset
import zed.rainxch.core.domain.model.system.Platform
import zed.rainxch.core.domain.model.system.SystemArchitecture
import zed.rainxch.core.domain.system.InstallOutcome
import zed.rainxch.core.domain.system.Installer
import zed.rainxch.core.domain.system.InstallerInfoExtractor
import zed.rainxch.core.domain.utils.AssetArchitectureMatcher
import zed.rainxch.core.domain.utils.AssetSelector
import java.awt.Desktop
import java.io.File
import java.io.IOException
import kotlin.getValue

class DesktopInstaller(
    private val platform: Platform,
    private val installerInfoExtractor: InstallerInfoExtractor,
) : Installer {
    private val systemArchitecture: SystemArchitecture by lazy {
        determineSystemArchitecture()
    }

    override fun getApkInfoExtractor(): InstallerInfoExtractor = installerInfoExtractor

    override fun detectSystemArchitecture(): SystemArchitecture = systemArchitecture

    override fun isObtainiumInstalled(): Boolean = false

    override fun openInObtainium(
        repoOwner: String,
        repoName: String,
        onOpenInstaller: () -> Unit,
    ) {
    }

    override fun isAppManagerInstalled(): Boolean = false

    override fun openInAppManager(
        filePath: String,
        onOpenInstaller: () -> Unit,
    ) {
    }

    override fun openApp(packageName: String): Boolean {
        Logger.d { "Open app not supported on desktop for: $packageName" }
        return false
    }

    override fun openWithExternalInstaller(filePath: String) {
    }

    override fun isAssetInstallable(assetName: String): Boolean {
        val name = assetName.lowercase()

        val hasValidExtension =
            when (platform) {
                Platform.ANDROID -> {
                    name.endsWith(".apk")
                }

                Platform.WINDOWS -> {
                    name.endsWith(".msi") || name.endsWith(".exe")
                }
            }

        if (!hasValidExtension) return false

        return isArchitectureCompatible(name, systemArchitecture)
    }

    override fun choosePrimaryAsset(assets: List<GithubAsset>): GithubAsset? {
        if (assets.isEmpty()) return null

        val priority =
            when (platform) {
                Platform.ANDROID -> {
                    listOf(".apk")
                }

                Platform.WINDOWS -> {
                    listOf(".msi", ".exe")
                }
            }

        val compatibleAssets =
            assets.filter { asset ->
                isArchitectureCompatible(asset.name.lowercase(), systemArchitecture)
            }

        val assetsToConsider = compatibleAssets.ifEmpty { assets }

        return AssetSelector.choose(
            assets = assetsToConsider,
            deviceArch = systemArchitecture,
            extensionPriority = priority,
        )
    }

    private fun determineSystemArchitecture(): SystemArchitecture {
        val osArch = System.getProperty("os.arch") ?: return SystemArchitecture.UNKNOWN
        return SystemArchitecture.fromString(osArch)
    }

    private fun isArchitectureCompatible(
        assetName: String,
        systemArch: SystemArchitecture,
    ): Boolean {
        val name = assetName.lowercase()

        return AssetArchitectureMatcher.isCompatible(name, systemArch)
    }

    override suspend fun isSupported(extOrMime: String): Boolean {
        val ext = extOrMime.lowercase().removePrefix(".")
        return when (platform) {
            Platform.WINDOWS -> ext in listOf("msi", "exe")
            else -> false
        }
    }

    override suspend fun ensurePermissionsOrThrow(extOrMime: String) =
        withContext(Dispatchers.IO) {
            Unit
        }

    override fun uninstall(packageName: String) {
        Logger.d { "Uninstall not supported on desktop for: $packageName" }
    }

    override suspend fun install(
        filePath: String,
        extOrMime: String,
    ): InstallOutcome =
        withContext(Dispatchers.IO) {
            val file = File(filePath)
            if (!file.exists()) {
                throw IllegalStateException("File not found: $filePath")
            }

            val ext = extOrMime.lowercase().removePrefix(".")

            when (platform) {
                Platform.WINDOWS -> installWindows(file, ext)
                else -> throw UnsupportedOperationException("Installation not supported on $platform")
            }

            InstallOutcome.DELEGATED_TO_SYSTEM
        }

    private fun installWindows(
        file: File,
        ext: String,
    ) {
        when (ext) {
            "msi" -> {
                val pb = ProcessBuilder("msiexec", "/i", file.absolutePath)
                pb.start()
            }

            "exe" -> {
                try {
                    ProcessBuilder("cmd", "/c", "start", "", file.absolutePath).start()
                } catch (e: IOException) {
                    Logger.w { "Failed to launch installer via cmd start: ${e.message}, falling back to Desktop.open" }
                    if (Desktop.isDesktopSupported()) {
                        Desktop.getDesktop().open(file)
                    } else {
                        ProcessBuilder(file.absolutePath).start()
                    }
                }
            }

            else -> {
                throw IllegalArgumentException("Unsupported Windows installer: .$ext")
            }
        }
    }
}
