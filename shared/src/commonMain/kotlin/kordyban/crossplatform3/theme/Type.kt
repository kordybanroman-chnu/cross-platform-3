package kordyban.crossplatform3.theme

import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import cross_platform3.shared.generated.resources.Res
import cross_platform3.shared.generated.resources.jetbrains_mono_italic
import cross_platform3.shared.generated.resources.jetbrains_mono_regular
import org.jetbrains.compose.resources.Font

@Composable
fun getJetBrainsMonoFontFamily() = FontFamily(
  Font(
    resource = Res.font.jetbrains_mono_regular,
    weight = FontWeight.Normal,
    style = FontStyle.Normal
  ),
  Font(
    resource = Res.font.jetbrains_mono_italic,
    weight = FontWeight.Normal,
    style = FontStyle.Italic
  )
)

@Composable
fun AppTypography(): Typography {
  val fontFamily = getJetBrainsMonoFontFamily()
  val baseline = Typography()
  return Typography(
    displayLarge = baseline.displayLarge.copy(fontFamily = fontFamily),
    displayMedium = baseline.displayMedium.copy(fontFamily = fontFamily),
    displaySmall = baseline.displaySmall.copy(fontFamily = fontFamily),
    headlineLarge = baseline.headlineLarge.copy(fontFamily = fontFamily),
    headlineMedium = baseline.headlineMedium.copy(fontFamily = fontFamily),
    headlineSmall = baseline.headlineSmall.copy(fontFamily = fontFamily),
    titleLarge = baseline.titleLarge.copy(fontFamily = fontFamily),
    titleMedium = baseline.titleMedium.copy(fontFamily = fontFamily),
    titleSmall = baseline.titleSmall.copy(fontFamily = fontFamily),
    bodyLarge = baseline.bodyLarge.copy(fontFamily = fontFamily),
    bodyMedium = baseline.bodyMedium.copy(fontFamily = fontFamily),
    bodySmall = baseline.bodySmall.copy(fontFamily = fontFamily),
    labelLarge = baseline.labelLarge.copy(fontFamily = fontFamily),
    labelMedium = baseline.labelMedium.copy(fontFamily = fontFamily),
    labelSmall = baseline.labelSmall.copy(fontFamily = fontFamily),
  )
}