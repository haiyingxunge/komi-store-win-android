package zed.rainxch.core.domain

import zed.rainxch.core.domain.model.system.Platform
import java.util.Locale

actual fun getPlatform(): Platform = Platform.WINDOWS

actual fun getOsVersion(): String = System.getProperty("os.version") ?: "unknown"

actual fun getSystemLocaleTag(): String = Locale.getDefault().toLanguageTag().takeIf { it.isNotBlank() } ?: "und"
