package zed.rainxch.core.presentation.personality.classic

import androidx.compose.runtime.Composable
import zed.rainxch.core.presentation.personality.fonts.KomiFontFamily
import zed.rainxch.core.presentation.personality.fonts.KomiScript
import zed.rainxch.core.presentation.personality.fonts.standardFontFamily
import zed.rainxch.core.presentation.personality.model.PersonalityType

@Composable
fun PersonalityType.withClassicFonts(script: KomiScript): PersonalityType {
    val family = standardFontFamily(script)
    return withFamilies(
        display = family,
        body = family,
        mono = KomiFontFamily.geistMono(),
    )
}
