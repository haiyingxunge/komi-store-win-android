package zed.rainxch.core.presentation.personality.fonts

import androidx.compose.runtime.Composable
import androidx.compose.ui.text.font.FontFamily

enum class KomiScript {
    Latin,
    Cyrillic,
    Arabic,
    Devanagari,
    Bengali,
    HanSimplified,
    Japanese,
    Korean,
}

fun komiScriptForLanguageTag(tag: String?): KomiScript {
    val language =
        tag
            ?.trim()
            ?.replace('_', '-')
            ?.substringBefore('-')
            ?.lowercase()
    return when (language) {
        "ru" -> KomiScript.Cyrillic
        "ar" -> KomiScript.Arabic
        "hi" -> KomiScript.Devanagari
        "bn" -> KomiScript.Bengali
        "zh" -> KomiScript.HanSimplified
        "ja" -> KomiScript.Japanese
        "ko" -> KomiScript.Korean
        else -> KomiScript.Latin
    }
}

@Composable
fun standardFontFamily(script: KomiScript): FontFamily =
    if (usesSystemFonts()) {
        FontFamily.Default
    } else {
        when (script) {
            KomiScript.Latin, KomiScript.Cyrillic -> KomiFontFamily.notoSans()
            KomiScript.Arabic -> KomiFontFamily.notoSansArabic()
            KomiScript.Devanagari -> KomiFontFamily.notoSansDevanagari()
            KomiScript.Bengali -> KomiFontFamily.notoSansBengali()
            KomiScript.HanSimplified -> KomiFontFamily.notoSansSc()
            KomiScript.Japanese -> KomiFontFamily.notoSansJp()
            KomiScript.Korean -> KomiFontFamily.notoSansKr()
        }
    }
