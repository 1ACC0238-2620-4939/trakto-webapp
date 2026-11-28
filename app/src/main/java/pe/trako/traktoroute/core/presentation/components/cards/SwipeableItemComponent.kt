package pe.trako.traktoroute.core.presentation.components.cards

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.unit.dp
import pe.trako.traktoroute.R


@Composable
fun SwipeableItemComponent(
    modifier: Modifier = Modifier,
    iconRight: ImageVector? = ImageVector.vectorResource(R.drawable.ic_delete),
    iconLeft: ImageVector? = ImageVector.vectorResource(R.drawable.ic_edit),
    iconRightDescription: String? = "Delete",
    iconLeftDescription: String? = "Edit",
    onSwipeToEnd: () -> Unit = {},
    onSwipeToStart: () -> Unit = {},
    content: @Composable () -> Unit,
) {
    val state = rememberSwipeToDismissBoxState()

    val currentOnSwipeToEnd by rememberUpdatedState(onSwipeToEnd)
    val currentOnSwipeToStart by rememberUpdatedState(onSwipeToStart)

    LaunchedEffect(state.currentValue) {
        when (state.currentValue) {
            SwipeToDismissBoxValue.StartToEnd -> {
                currentOnSwipeToEnd()
                state.reset()
            }
            SwipeToDismissBoxValue.EndToStart -> {
                currentOnSwipeToStart()
            }
            SwipeToDismissBoxValue.Settled -> Unit
        }
    }

    SwipeToDismissBox(
        state = state,
        modifier = modifier,
        backgroundContent = {
            val color = when (state.dismissDirection) {
                SwipeToDismissBoxValue.StartToEnd -> MaterialTheme.colorScheme.onSecondaryContainer // verde
                SwipeToDismissBoxValue.EndToStart -> MaterialTheme.colorScheme.error
                SwipeToDismissBoxValue.Settled    -> Color.Transparent
            }
            val alignment = when (state.dismissDirection) {
                SwipeToDismissBoxValue.StartToEnd -> Alignment.CenterStart
                SwipeToDismissBoxValue.EndToStart -> Alignment.CenterEnd
                SwipeToDismissBoxValue.Settled    -> Alignment.CenterEnd
            }
            val icon: ImageVector? = when (state.dismissDirection) {
                SwipeToDismissBoxValue.StartToEnd -> iconLeft
                SwipeToDismissBoxValue.EndToStart -> iconRight
                SwipeToDismissBoxValue.Settled    -> iconRight
            }
            val description: String? = when (state.dismissDirection) {
                SwipeToDismissBoxValue.StartToEnd -> iconLeftDescription
                SwipeToDismissBoxValue.EndToStart -> iconRightDescription
                SwipeToDismissBoxValue.Settled ->iconRightDescription
            }

            Box(
                modifier = modifier
                    .fillMaxSize()
                    .background(color)
                    .padding(horizontal = 12.dp),
                contentAlignment = alignment
            ) {
                icon?.let {
                    Icon(
                        imageVector = it,
                        contentDescription = description,
                        tint = Color.White
                    )
                }
            }
        }
    ) {
        content()
    }
}
/*
@Composable
fun SwipeableItemComponent(
    modifier: Modifier = Modifier
) {
    val state = rememberSwipeToDismissBoxState()

    SwipeToDismissBox(
        state = state,
        backgroundContent = {
            // Lo que se ve DETRÁS al deslizar
            Box(
                modifier = modifier
                    .fillMaxSize()
                    .background(Color.Red),
                contentAlignment = Alignment.CenterEnd
            ) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = "Eliminar",
                    tint = Color.White,
                    modifier = Modifier.padding(end = 16.dp)
                )
            }
        }
    ) {
        // El contenido que se desliza
        ListItem(headlineContent = { Text("Desliza para descartar") })
    }
}
 */