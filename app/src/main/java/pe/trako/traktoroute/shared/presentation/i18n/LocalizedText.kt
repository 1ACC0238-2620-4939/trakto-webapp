package pe.trako.traktoroute.shared.presentation.i18n

import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.Text as MaterialText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight

@Composable
internal fun LocalizedText(text: String, modifier: Modifier = Modifier, color: Color = Color.Unspecified,
    fontWeight: FontWeight? = null, style: TextStyle = LocalTextStyle.current, maxLines: Int = Int.MAX_VALUE) {
    MaterialText(text = ui(text), modifier = modifier, color = color, fontWeight = fontWeight, style = style, maxLines = maxLines)
}
