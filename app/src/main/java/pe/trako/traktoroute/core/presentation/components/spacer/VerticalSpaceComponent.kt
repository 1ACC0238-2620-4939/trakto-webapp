package pe.trako.traktoroute.core.presentation.components.spacer

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Composable
fun VerticalSpaceComponent(
    modifier: Modifier = Modifier,
    height: Dp = 10.dp
)
{
    Spacer(modifier = modifier.height(height))
}