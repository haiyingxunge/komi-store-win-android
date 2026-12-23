package zed.rainxch.core.presentation.personality.fonts

import androidx.compose.runtime.Composable
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import org.jetbrains.compose.resources.Font
import org.jetbrains.compose.resources.FontResource
import zed.rainxch.githubstore.core.presentation.res.Res
import zed.rainxch.githubstore.core.presentation.res.geist_mono
import zed.rainxch.githubstore.core.presentation.res.jetbrains_mono
import zed.rainxch.githubstore.core.presentation.res.noto_sans
import zed.rainxch.githubstore.core.presentation.res.noto_sans_arabic
import zed.rainxch.githubstore.core.presentation.res.noto_sans_bengali
import zed.rainxch.githubstore.core.presentation.res.noto_sans_devanagari
import zed.rainxch.githubstore.core.presentation.res.noto_sans_jp
import zed.rainxch.githubstore.core.presentation.res.noto_sans_kr
import zed.rainxch.githubstore.core.presentation.res.noto_sans_sc

object KomiFontFamily {
    @Composable
    fun jetBrainsMono(): FontFamily =
        if (usesSystemFonts()) FontFamily.Monospace else FontFamily(Font(Res.font.jetbrains_mono, FontWeight.Normal))

    @Composable
    fun geistMono(): FontFamily =
        if (usesSystemFonts()) {
            FontFamily.Monospace
        } else {
            FontFamily(
                Font(Res.font.geist_mono, FontWeight.Normal),
                Font(Res.font.geist_mono, FontWeight.Medium),
            )
        }

    @Composable
    fun notoSans(): FontFamily = text(Res.font.noto_sans)

    @Composable
    fun notoSansArabic(): FontFamily = text(Res.font.noto_sans_arabic)

    @Composable
    fun notoSansBengali(): FontFamily = text(Res.font.noto_sans_bengali)

    @Composable
    fun notoSansDevanagari(): FontFamily = text(Res.font.noto_sans_devanagari)

    @Composable
    fun notoSansSc(): FontFamily = text(Res.font.noto_sans_sc)

    @Composable
    fun notoSansJp(): FontFamily = text(Res.font.noto_sans_jp)

    @Composable
    fun notoSansKr(): FontFamily = text(Res.font.noto_sans_kr)

    @Composable
    private fun text(resource: FontResource): FontFamily =
        FontFamily(
            Font(resource, FontWeight.Normal),
            Font(resource, FontWeight.Medium),
            Font(resource, FontWeight.SemiBold),
            Font(resource, FontWeight.Bold),
        )
}
