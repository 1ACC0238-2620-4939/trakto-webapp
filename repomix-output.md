This file is a merged representation of a subset of the codebase, containing specifically included files, combined into a single document by Repomix.

# File Summary

## Purpose
This file contains a packed representation of a subset of the repository's contents that is considered the most important context.
It is designed to be easily consumable by AI systems for analysis, code review,
or other automated processes.

## File Format
The content is organized as follows:
1. This summary section
2. Repository information
3. Directory structure
4. Repository files (if enabled)
5. Multiple file entries, each consisting of:
  a. A header with the file path (## File: path/to/file)
  b. The full contents of the file in a code block

## Usage Guidelines
- This file should be treated as read-only. Any changes should be made to the
  original repository files, not this packed version.
- When processing this file, use the file path to distinguish
  between different files in the repository.
- Be aware that this file may contain sensitive information. Handle it with
  the same level of security as you would the original repository.

## Notes
- Some files may have been excluded based on .gitignore rules and Repomix's configuration
- Binary files are not included in this packed representation. Please refer to the Repository Structure section for a complete list of file paths, including binary files
- Only files matching these patterns are included: app/src/main/java/pe/trako/traktoroute/**
- Files matching patterns in .gitignore are excluded
- Files matching default ignore patterns are excluded
- Files are sorted by Git change count (files with more changes are at the bottom)

# Directory Structure
```
app/
  src/
    main/
      java/
        pe/
          trako/
            traktoroute/
              core/
                di/
                  NetworkModule.kt
                network/
                  ErrorMessage.kt
                  ErrorResponseDto.kt
                  SafeCall.kt
                presentation/
                  components/
                    buttons/
                      ButtonPrimaryComponent.kt
                      FloatingActionButtonComponent.kt
                    cards/
                      CardComponent.kt
                      SwipeableItemComponent.kt
                    chips/
                      FilterChipsRowComponent.kt
                    dropdown/
                      DropdownFieldComponent.kt
                    layout/
                      TopBarComponent.kt
                    spacer/
                      VerticalSpaceComponent.kt
                    state/
                      ErrorComponent.kt
                      LoadingComponent.kt
                    text/
                      OutlinedTextFieldComponent.kt
                  navigation/
                    AppNavigation.kt
                    HomeRoute.kt
                    HomeView.kt
                  ui/
                    theme/
                      Color.kt
                      ExtendedColors.kt
                      Theme.kt
                      Type.kt
              fleet/
                data/
                  mappers/
                    DriverMapper.kt
                    VehicleMapper.kt
                  remote/
                    dto/
                      driver/
                        ChangeDriverLicenseNumberRequestDto.kt
                        CreateDriverRequestDto.kt
                        DriverResponseDto.kt
                      vehicle/
                        ChangeVehicleCapacityRequestDto.kt
                        ChangeVehiclePlateNumberRequestDto.kt
                        CreateVehicleRequestDto.kt
                        VehicleResponseDto.kt
                    DriverApi.kt
                    VehicleApi.kt
                  repositories/
                    DriverRepositoryImpl.kt
                    VehicleRepositoryImpl.kt
                di/
                  FleetModule.kt
                domain/
                  model/
                    Driver.kt
                    DriverStatus.kt
                    Vehicle.kt
                    VehicleStatus.kt
                  repositories/
                    DriverRepository.kt
                    VehicleRepository.kt
                presentation/
                  labels/
                    FleetStatusLabels.kt
                  navigation/
                    FleetEntries.kt
                    FleetRoutes.kt
                  state/
                    VehicleDetailUiState.kt
                    VehicleFormUiState.kt
                    VehicleListUiState.kt
                  viewmodels/
                    VehicleDetailViewModel.kt
                    VehicleFormViewModel.kt
                    VehicleListViewModel.kt
                  views/
                    VehicleDetailView.kt
                    VehicleFormView.kt
                    VehicleListView.kt
              profiles/
                data/
                  mapper/
                    ProfileMapper.kt
                  remote/
                    dto/
                      response/
                        ProfileResponseDto.kt
                    ProfileApi.kt
                  repositories/
                    ProfileRepositoryImpl.kt
                di/
                  ProfileModule.kt
                domain/
                  model/
                    Profile.kt
                  repositories/
                    ProfileRepository.kt
              tracking/
                presentation/
                  navigation/
                    TrackingRoutes.kt
              trip/
                presentation/
                  navigation/
                    TripRoutes.kt
              MainActivity.kt
              MainApplication.kt
```

# Files

## File: app/src/main/java/pe/trako/traktoroute/core/network/SafeCall.kt
```kotlin
package pe.trako.traktoroute.core.network

import kotlin.coroutines.cancellation.CancellationException

inline fun <T> safeCall(block: () -> T): Result<T> =
    try {
        Result.success(block())
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(e)
    }
```

## File: app/src/main/java/pe/trako/traktoroute/core/presentation/components/buttons/ButtonPrimaryComponent.kt
```kotlin
package pe.trako.traktoroute.core.presentation.components.buttons

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector


@Composable
fun ButtonPrimaryComponent(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    containerColor: Color = MaterialTheme.colorScheme.primary,
    contentColor: Color = MaterialTheme.colorScheme.onPrimary,
    enabled: Boolean = true,
    icon: ImageVector? = null,
    iconDescription: String? = null,
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        colors = ButtonDefaults.buttonColors(
            containerColor = containerColor,
            contentColor = contentColor
        ),
        modifier = modifier
    ){
        if(icon != null){
            Icon(
                imageVector = icon,
                contentDescription = iconDescription,
                modifier = Modifier.size(ButtonDefaults.IconSize)
            )
            Spacer(modifier = Modifier.width(ButtonDefaults.IconSpacing))
        }
        Text(text = text)
    }
}
```

## File: app/src/main/java/pe/trako/traktoroute/core/presentation/components/buttons/FloatingActionButtonComponent.kt
```kotlin
package pe.trako.traktoroute.core.presentation.components.buttons


import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.vectorResource
import pe.trako.traktoroute.R

@Composable
fun FloatingActionButtonComponent(
    onClick: () -> Unit,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    icon: ImageVector = ImageVector.vectorResource(R.drawable.ic_add),
    containerColor: Color = MaterialTheme.colorScheme.primary,
    contentColor: Color = MaterialTheme.colorScheme.onPrimary,

) {
    FloatingActionButton(
        onClick = onClick,
        modifier = modifier,
        containerColor = containerColor,
        contentColor = contentColor,
    ) {
        Icon(
            imageVector  = icon,
            contentDescription = contentDescription
        )
    }
}
```

## File: app/src/main/java/pe/trako/traktoroute/core/presentation/components/cards/CardComponent.kt
```kotlin
package pe.trako.traktoroute.core.presentation.components.cards

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Composable
fun CardComponent(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    shape: Shape = RoundedCornerShape(12.dp),
    containerColor: Color = MaterialTheme.colorScheme.surface,
    elevation: Dp = 2.dp,
    contentPadding: Dp = 16.dp,
    content: @Composable () -> Unit
) {
    if (onClick != null) {
        Card(
            onClick = onClick,
            modifier = modifier,
            shape = shape,
            colors = CardDefaults.cardColors(containerColor = containerColor),
            elevation = CardDefaults.cardElevation(defaultElevation = elevation)
        ) {
            Column(modifier = Modifier.padding(contentPadding)) {
                content()
            }
        }
    } else {
        Card(
            modifier = modifier,
            shape = shape,
            colors = CardDefaults.cardColors(containerColor = containerColor),
            elevation = CardDefaults.cardElevation(defaultElevation = elevation)
        ) {
            Column(modifier = Modifier.padding(contentPadding)) {
                content()
            }
        }
    }
}
```

## File: app/src/main/java/pe/trako/traktoroute/core/presentation/components/cards/SwipeableItemComponent.kt
```kotlin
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
```

## File: app/src/main/java/pe/trako/traktoroute/core/presentation/components/chips/FilterChipsRowComponent.kt
```kotlin
package pe.trako.traktoroute.core.presentation.components.chips

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

// "Todos" + una opción por valor. selected = null significa "Todos".
@Composable
fun <T> FilterChipsRowComponent(
    options: List<T>,
    selected: T?,
    label: (T) -> String,
    onSelected: (T?) -> Unit,
    modifier: Modifier = Modifier,
    allLabel: String = "Todos",
) {
    val colors = FilterChipDefaults.filterChipColors(
        selectedContainerColor = MaterialTheme.colorScheme.primary,
        selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
        labelColor = MaterialTheme.colorScheme.onSurface,
    )

    LazyRow(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item {
            FilterChip(
                selected = selected == null,
                onClick = { onSelected(null) },
                label = { Text(allLabel) },
                colors = colors
            )
        }
        items(options) { option ->
            FilterChip(
                selected = option == selected,
                onClick = { onSelected(option) },
                label = { Text(label(option)) },
                colors = colors
            )
        }
    }
}
```

## File: app/src/main/java/pe/trako/traktoroute/core/presentation/components/dropdown/DropdownFieldComponent.kt
```kotlin
package pe.trako.traktoroute.core.presentation.components.dropdown

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import pe.trako.traktoroute.core.presentation.components.text.OutlinedTextFieldComponent

@Composable
fun <T> DropdownFieldComponent(
    label: String,
    options: List<T>,
    selected: T?,
    optionLabel: (T) -> String,
    onSelected: (T) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    supportingText: String? = null,
) {
    var expanded by remember { mutableStateOf(false) }

    Box(modifier = modifier) {
        OutlinedTextFieldComponent(
            value = selected?.let(optionLabel) ?: "",
            onValueChange = {},
            label = label,
            enabled = enabled,
            supportingText = supportingText,
            modifier = Modifier.fillMaxWidth()
        )

        // Capa transparente: abre el menú y evita que salga el teclado
        Box(
            modifier = Modifier
                .matchParentSize() //ocupa el mismo tamaño q su padre
                .clickable(enabled = enabled) { expanded = true }
        )

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            containerColor = MaterialTheme.colorScheme.surface,
        ) {
            options.forEach { option ->
                DropdownMenuItem(
                    text = { Text(optionLabel(option)) },
                    onClick = {
                        onSelected(option)
                        expanded = false
                    }
                )
            }
        }
    }
}
```

## File: app/src/main/java/pe/trako/traktoroute/core/presentation/components/layout/TopBarComponent.kt
```kotlin
package pe.trako.traktoroute.core.presentation.components.layout

import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.vectorResource
import pe.trako.traktoroute.R


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TopBarComponent(
    title: String,
    modifier: Modifier = Modifier,
    onNavigationClick : (() -> Unit)? = null,
    navigationIcon: ImageVector = ImageVector.vectorResource(R.drawable.ic_arrow_back),
    navigationIconDescription: String = "Back",
) {
    TopAppBar(
        title = {
            Text(text = title)
        },
        modifier = modifier,
        navigationIcon = {
            if(onNavigationClick != null){
                IconButton(onClick = onNavigationClick) {
                    Icon(
                        imageVector = navigationIcon,
                        contentDescription = navigationIconDescription
                    )
                }
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.background,
            titleContentColor = MaterialTheme.colorScheme.onBackground
        )
    )
}
```

## File: app/src/main/java/pe/trako/traktoroute/core/presentation/components/spacer/VerticalSpaceComponent.kt
```kotlin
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
```

## File: app/src/main/java/pe/trako/traktoroute/core/presentation/components/state/ErrorComponent.kt
```kotlin
package pe.trako.traktoroute.core.presentation.components.state

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import pe.trako.traktoroute.core.presentation.components.buttons.ButtonPrimaryComponent
import pe.trako.traktoroute.core.presentation.components.spacer.VerticalSpaceComponent

@Composable
fun ErrorComponent(
    message: String,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = message,
            color = MaterialTheme.colorScheme.error,
            textAlign = TextAlign.Center
        )
        VerticalSpaceComponent()
        ButtonPrimaryComponent(text = "Reintentar", onClick = onRetry)
    }
}
```

## File: app/src/main/java/pe/trako/traktoroute/core/presentation/components/state/LoadingComponent.kt
```kotlin
package pe.trako.traktoroute.core.presentation.components.state

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier

@Composable
fun LoadingComponent(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
    }
}
```

## File: app/src/main/java/pe/trako/traktoroute/core/presentation/components/text/OutlinedTextFieldComponent.kt
```kotlin
package pe.trako.traktoroute.core.presentation.components.text

import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color

@Composable
fun OutlinedTextFieldComponent(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    isError: Boolean = false,
    supportingText: String? = null,
    singleLine: Boolean = true,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    containerColor: Color = MaterialTheme.colorScheme.surface,
    contentColor: Color = MaterialTheme.colorScheme.onSurface,
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = {
            Text(text = label)
        },
        modifier = modifier,
        enabled = enabled,
        isError = isError,
        supportingText = supportingText?.let { {Text(it)} },
        singleLine = singleLine,
        keyboardOptions = keyboardOptions,
        keyboardActions = keyboardActions,
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = containerColor,
            unfocusedContainerColor = containerColor,
            focusedTextColor = contentColor,
            unfocusedTextColor = contentColor,
            focusedBorderColor = MaterialTheme.colorScheme.primary,
            unfocusedBorderColor = MaterialTheme.colorScheme.outline
        )
    )
}
```

## File: app/src/main/java/pe/trako/traktoroute/core/presentation/navigation/HomeView.kt
```kotlin
package pe.trako.traktoroute.core.presentation.navigation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import pe.trako.traktoroute.core.presentation.components.buttons.ButtonPrimaryComponent
import pe.trako.traktoroute.core.presentation.components.layout.TopBarComponent

@Composable
fun HomeView(
    onDriversClick: () -> Unit,
    onVehiclesClick: () -> Unit,
) {
    Scaffold(
        topBar = { TopBarComponent(title = "TraktoRoute") }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            ButtonPrimaryComponent(
                text = "Conductores",
                onClick = onDriversClick,
                modifier = Modifier.fillMaxWidth()
            )
            ButtonPrimaryComponent(
                text = "Vehículos",
                onClick = onVehiclesClick,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
```

## File: app/src/main/java/pe/trako/traktoroute/core/presentation/ui/theme/ExtendedColors.kt
```kotlin
package pe.trako.traktoroute.core.presentation.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

@Immutable
data class ExtendedColors(
    val success: Color,
    val onSuccess: Color,
    val warning: Color,
    val onWarning: Color,
)

internal val LightExtendedColors = ExtendedColors(
    success = LightTokens.success, onSuccess = LightTokens.onError,
    warning = LightTokens.warning, onWarning = LightTokens.onError,
)

internal val DarkExtendedColors = ExtendedColors(
    success = DarkTokens.success, onSuccess = DarkTokens.onError,
    warning = DarkTokens.warning, onWarning = DarkTokens.onError,
)

internal val LocalExtendedColors = staticCompositionLocalOf { LightExtendedColors }

// Permite escribir MaterialTheme.extendedColors.success en cualquier composable
val MaterialTheme.extendedColors: ExtendedColors
    @Composable @ReadOnlyComposable
    get() = LocalExtendedColors.current
```

## File: app/src/main/java/pe/trako/traktoroute/fleet/presentation/labels/FleetStatusLabels.kt
```kotlin
package pe.trako.traktoroute.fleet.presentation.labels

import pe.trako.traktoroute.fleet.domain.model.DriverStatus
import pe.trako.traktoroute.fleet.domain.model.VehicleStatus

val DriverStatus.label: String
    get() = when (this) {
        DriverStatus.ACTIVE -> "Activo"
        DriverStatus.INACTIVE -> "Inactivo"
    }

val VehicleStatus.label: String
    get() = when (this) {
        VehicleStatus.ACTIVE -> "Activo"
        VehicleStatus.INACTIVE -> "Inactivo"
        VehicleStatus.MAINTENANCE -> "En mantenimiento"
    }
```

## File: app/src/main/java/pe/trako/traktoroute/fleet/presentation/state/VehicleDetailUiState.kt
```kotlin
package pe.trako.traktoroute.fleet.presentation.state

import pe.trako.traktoroute.fleet.domain.model.Vehicle

data class VehicleDetailUiState(
    val isLoading: Boolean = false,
    val vehicle: Vehicle? = null,
    val plateInput: String = "",
    val capacityInput: String = "",
    val isUpdating: Boolean = false,
    val error: String? = null,        // error al cargar
    val actionError: String? = null,  // error al cambiar placa, capacidad o estado
) {
    val capacityValue: Double?
        get() = capacityInput.replace(',', '.').toDoubleOrNull()
}
```

## File: app/src/main/java/pe/trako/traktoroute/fleet/presentation/state/VehicleFormUiState.kt
```kotlin
package pe.trako.traktoroute.fleet.presentation.state

data class VehicleFormUiState(
    val plateNumber: String = "",
    val capacity: String = "",      // texto del campo; se convierte a Double al guardar
    val isSaving: Boolean = false,
    val error: String? = null,
    val saved: Boolean = false,
) {
    // Acepta "1500.50" y "1500,50"
    val capacityValue: Double?
        get() = capacity.replace(',', '.').toDoubleOrNull()

    val canSave: Boolean
        get() = plateNumber.isNotBlank() && capacityValue != null && !isSaving
}
```

## File: app/src/main/java/pe/trako/traktoroute/fleet/presentation/state/VehicleListUiState.kt
```kotlin
package pe.trako.traktoroute.fleet.presentation.state

import pe.trako.traktoroute.fleet.domain.model.Vehicle

data class VehicleListUiState(
    val isLoading: Boolean = false,
    val vehicles: List<Vehicle> = emptyList(),
    val error: String? = null,
)
```

## File: app/src/main/java/pe/trako/traktoroute/fleet/presentation/viewmodels/VehicleDetailViewModel.kt
```kotlin
package pe.trako.traktoroute.fleet.presentation.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.serialization.json.Json
import pe.trako.traktoroute.core.network.safeCall
import pe.trako.traktoroute.core.network.toUserMessage
import pe.trako.traktoroute.fleet.domain.model.Vehicle
import pe.trako.traktoroute.fleet.domain.repositories.VehicleRepository
import pe.trako.traktoroute.fleet.presentation.state.VehicleDetailUiState
import javax.inject.Inject

@HiltViewModel
class VehicleDetailViewModel @Inject constructor(
    private val vehicleRepository: VehicleRepository,
    private val json: Json,
) : ViewModel() {

    private val _state = MutableStateFlow(VehicleDetailUiState())
    val state: StateFlow<VehicleDetailUiState> = _state.asStateFlow()

    fun load(vehicleId: String) {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }

            safeCall { vehicleRepository.getById(vehicleId) }
                .onSuccess { vehicle -> showVehicle(vehicle) }
                .onFailure { e ->
                    _state.update { it.copy(isLoading = false, error = e.toUserMessage(json)) }
                }
        }
    }

    fun onPlateChange(value: String) {
        _state.update { it.copy(plateInput = value.uppercase(), actionError = null) }
    }

    fun onCapacityChange(value: String) {
        _state.update { it.copy(capacityInput = value, actionError = null) }
    }

    fun savePlate() {
        val vehicle = _state.value.vehicle ?: return
        val plate = _state.value.plateInput.trim()
        runAction { vehicleRepository.changePlateNumber(vehicle.vehicleId, plate) }
    }

    fun saveCapacity() {
        val vehicle = _state.value.vehicle ?: return
        val capacity = _state.value.capacityValue ?: return
        runAction { vehicleRepository.changeCapacity(vehicle.vehicleId, capacity) }
    }

    fun toggleStatus() {
        val vehicle = _state.value.vehicle ?: return
        runAction {
            if (vehicle.isActive) vehicleRepository.deactivate(vehicle.vehicleId)
            else vehicleRepository.activate(vehicle.vehicleId)
        }
    }

    // El backend devuelve el vehicle actualizado en cada acción: lo usamos directo
    private fun runAction(action: suspend () -> Vehicle) {
        viewModelScope.launch {
            _state.update { it.copy(isUpdating = true, actionError = null) }

            safeCall { action() }
                .onSuccess { vehicle -> showVehicle(vehicle) }
                .onFailure { e ->
                    _state.update { it.copy(isUpdating = false, actionError = e.toUserMessage(json)) }
                }
        }
    }

    // Pone el vehicle en pantalla y rellena los campos con sus valores actuales
    private fun showVehicle(vehicle: Vehicle) {
        _state.update {
            it.copy(
                isLoading = false,
                isUpdating = false,
                vehicle = vehicle,
                plateInput = vehicle.plateNumber,
                capacityInput = vehicle.capacity.toString()
            )
        }
    }
}
```

## File: app/src/main/java/pe/trako/traktoroute/fleet/presentation/viewmodels/VehicleFormViewModel.kt
```kotlin
package pe.trako.traktoroute.fleet.presentation.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.serialization.json.Json
import pe.trako.traktoroute.core.network.safeCall
import pe.trako.traktoroute.core.network.toUserMessage
import pe.trako.traktoroute.fleet.domain.repositories.VehicleRepository
import pe.trako.traktoroute.fleet.presentation.state.VehicleFormUiState
import javax.inject.Inject

@HiltViewModel
class VehicleFormViewModel @Inject constructor(
    private val vehicleRepository: VehicleRepository,
    private val json: Json,
) : ViewModel() {

    private val _state = MutableStateFlow(VehicleFormUiState())
    val state: StateFlow<VehicleFormUiState> = _state.asStateFlow()

    fun onPlateChange(value: String) {
        _state.update { it.copy(plateNumber = value.uppercase(), error = null) }
    }

    fun onCapacityChange(value: String) {
        _state.update { it.copy(capacity = value, error = null) }
    }

    fun save() {
        val current = _state.value
        val capacity = current.capacityValue
        if (!current.canSave || capacity == null) return

        viewModelScope.launch {
            _state.update { it.copy(isSaving = true, error = null) }

            // El formato de la placa (ABC-123) y la capacidad > 0 las valida el backend
            safeCall { vehicleRepository.create(current.plateNumber.trim(), capacity) }
                .onSuccess { _state.update { it.copy(isSaving = false, saved = true) } }
                .onFailure { e ->
                    _state.update { it.copy(isSaving = false, error = e.toUserMessage(json)) }
                }
        }
    }
}
```

## File: app/src/main/java/pe/trako/traktoroute/fleet/presentation/viewmodels/VehicleListViewModel.kt
```kotlin
package pe.trako.traktoroute.fleet.presentation.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.serialization.json.Json
import pe.trako.traktoroute.core.network.safeCall
import pe.trako.traktoroute.core.network.toUserMessage
import pe.trako.traktoroute.fleet.domain.repositories.VehicleRepository
import pe.trako.traktoroute.fleet.presentation.state.VehicleListUiState
import javax.inject.Inject

@HiltViewModel
class VehicleListViewModel @Inject constructor(
    private val vehicleRepository: VehicleRepository,
    private val json: Json,
) : ViewModel() {

    private val _state = MutableStateFlow(VehicleListUiState())
    val state: StateFlow<VehicleListUiState> = _state.asStateFlow()

    fun load() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }

            safeCall { vehicleRepository.getAll() }
                .onSuccess { vehicles ->
                    _state.update { it.copy(isLoading = false, vehicles = vehicles) }
                }
                .onFailure { e ->
                    _state.update { it.copy(isLoading = false, error = e.toUserMessage(json)) }
                }
        }
    }
}
```

## File: app/src/main/java/pe/trako/traktoroute/fleet/presentation/views/VehicleDetailView.kt
```kotlin
package pe.trako.traktoroute.fleet.presentation.views

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import pe.trako.traktoroute.core.presentation.components.buttons.ButtonPrimaryComponent
import pe.trako.traktoroute.core.presentation.components.cards.CardComponent
import pe.trako.traktoroute.core.presentation.components.layout.TopBarComponent
import pe.trako.traktoroute.core.presentation.components.spacer.VerticalSpaceComponent
import pe.trako.traktoroute.core.presentation.components.state.ErrorComponent
import pe.trako.traktoroute.core.presentation.components.state.LoadingComponent
import pe.trako.traktoroute.core.presentation.components.text.OutlinedTextFieldComponent
import pe.trako.traktoroute.core.presentation.ui.theme.extendedColors
import pe.trako.traktoroute.fleet.domain.model.Vehicle
import pe.trako.traktoroute.fleet.presentation.labels.label
import pe.trako.traktoroute.fleet.presentation.state.VehicleDetailUiState
import pe.trako.traktoroute.fleet.presentation.viewmodels.VehicleDetailViewModel

@Composable
fun VehicleDetailView(
    vehicleId: String,
    onBack: () -> Unit,
    viewModel: VehicleDetailViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(vehicleId) { viewModel.load(vehicleId) }

    VehicleDetailContent(
        state = state,
        onRetry = { viewModel.load(vehicleId) },
        onPlateChange = viewModel::onPlateChange,
        onSavePlate = viewModel::savePlate,
        onCapacityChange = viewModel::onCapacityChange,
        onSaveCapacity = viewModel::saveCapacity,
        onToggleStatus = viewModel::toggleStatus,
        onBack = onBack
    )
}

@Composable
private fun VehicleDetailContent(
    state: VehicleDetailUiState,
    onRetry: () -> Unit,
    onPlateChange: (String) -> Unit,
    onSavePlate: () -> Unit,
    onCapacityChange: (String) -> Unit,
    onSaveCapacity: () -> Unit,
    onToggleStatus: () -> Unit,
    onBack: () -> Unit,
) {
    Scaffold(
        topBar = { TopBarComponent(title = "Vehículo", onNavigationClick = onBack) }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            val vehicle = state.vehicle
            when {
                state.isLoading && vehicle == null -> LoadingComponent()
                state.error != null -> ErrorComponent(message = state.error, onRetry = onRetry)
                vehicle != null -> VehicleDetailBody(
                    vehicle = vehicle,
                    state = state,
                    onPlateChange = onPlateChange,
                    onSavePlate = onSavePlate,
                    onCapacityChange = onCapacityChange,
                    onSaveCapacity = onSaveCapacity,
                    onToggleStatus = onToggleStatus
                )
            }
        }
    }
}

@Composable
private fun VehicleDetailBody(
    vehicle: Vehicle,
    state: VehicleDetailUiState,
    onPlateChange: (String) -> Unit,
    onSavePlate: () -> Unit,
    onCapacityChange: (String) -> Unit,
    onSaveCapacity: () -> Unit,
    onToggleStatus: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        CardComponent(modifier = Modifier.fillMaxWidth()) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = vehicle.plateNumber,
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = vehicle.status.label,
                    style = MaterialTheme.typography.labelLarge,
                    color = if (vehicle.isActive) MaterialTheme.extendedColors.success
                    else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            VerticalSpaceComponent(height = 4.dp)
            Text(
                text = "Capacidad: ${vehicle.capacity}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        // ---- Cambiar placa ----
        VerticalSpaceComponent(height = 24.dp)
        Text(text = "Cambiar placa", style = MaterialTheme.typography.titleMedium)
        VerticalSpaceComponent()
        OutlinedTextFieldComponent(
            value = state.plateInput,
            onValueChange = onPlateChange,
            label = "Placa",
            supportingText = "Formato: ABC-123",
            keyboardOptions = KeyboardOptions(
                capitalization = KeyboardCapitalization.Characters,
                imeAction = ImeAction.Done
            ),
            modifier = Modifier.fillMaxWidth()
        )
        VerticalSpaceComponent()
        ButtonPrimaryComponent(
            text = "Guardar placa",
            onClick = onSavePlate,
            // El backend guarda la placa sin guion (ABC123), así que comparamos igual
            enabled = !state.isUpdating &&
                    state.plateInput.trim().replace("-", "") != vehicle.plateNumber,
            modifier = Modifier.fillMaxWidth()
        )

        // ---- Cambiar capacidad ----
        VerticalSpaceComponent(height = 24.dp)
        Text(text = "Cambiar capacidad", style = MaterialTheme.typography.titleMedium)
        VerticalSpaceComponent()
        OutlinedTextFieldComponent(
            value = state.capacityInput,
            onValueChange = onCapacityChange,
            label = "Capacidad",
            supportingText = "Mayor que 0",
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Decimal,
                imeAction = ImeAction.Done
            ),
            modifier = Modifier.fillMaxWidth()
        )
        VerticalSpaceComponent()
        ButtonPrimaryComponent(
            text = "Guardar capacidad",
            onClick = onSaveCapacity,
            enabled = !state.isUpdating &&
                    state.capacityValue != null &&
                    state.capacityValue != vehicle.capacity,
            modifier = Modifier.fillMaxWidth()
        )

        // ---- Activar / desactivar ----
        VerticalSpaceComponent(height = 24.dp)
        if (vehicle.isActive) {
            ButtonPrimaryComponent(
                text = "Desactivar vehículo",
                onClick = onToggleStatus,
                enabled = !state.isUpdating,
                containerColor = MaterialTheme.colorScheme.error,
                contentColor = MaterialTheme.colorScheme.onError,
                modifier = Modifier.fillMaxWidth()
            )
        } else {
            ButtonPrimaryComponent(
                text = "Activar vehículo",
                onClick = onToggleStatus,
                enabled = !state.isUpdating,
                containerColor = MaterialTheme.extendedColors.success,
                contentColor = MaterialTheme.extendedColors.onSuccess,
                modifier = Modifier.fillMaxWidth()
            )
        }

        state.actionError?.let { message ->
            VerticalSpaceComponent()
            Text(text = message, color = MaterialTheme.colorScheme.error)
        }
    }
}
```

## File: app/src/main/java/pe/trako/traktoroute/fleet/presentation/views/VehicleFormView.kt
```kotlin
package pe.trako.traktoroute.fleet.presentation.views

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import pe.trako.traktoroute.core.presentation.components.buttons.ButtonPrimaryComponent
import pe.trako.traktoroute.core.presentation.components.layout.TopBarComponent
import pe.trako.traktoroute.core.presentation.components.spacer.VerticalSpaceComponent
import pe.trako.traktoroute.core.presentation.components.text.OutlinedTextFieldComponent
import pe.trako.traktoroute.fleet.presentation.state.VehicleFormUiState
import pe.trako.traktoroute.fleet.presentation.viewmodels.VehicleFormViewModel

@Composable
fun VehicleFormView(
    onSaved: () -> Unit,
    onBack: () -> Unit,
    viewModel: VehicleFormViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    // Cuando se guarda, regresamos a la lista
    LaunchedEffect(state.saved) {
        if (state.saved) onSaved()
    }

    VehicleFormContent(
        state = state,
        onPlateChange = viewModel::onPlateChange,
        onCapacityChange = viewModel::onCapacityChange,
        onSave = viewModel::save,
        onBack = onBack
    )
}

@Composable
private fun VehicleFormContent(
    state: VehicleFormUiState,
    onPlateChange: (String) -> Unit,
    onCapacityChange: (String) -> Unit,
    onSave: () -> Unit,
    onBack: () -> Unit,
) {
    Scaffold(
        topBar = { TopBarComponent(title = "Nuevo vehículo", onNavigationClick = onBack) }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
        ) {
            OutlinedTextFieldComponent(
                value = state.plateNumber,
                onValueChange = onPlateChange,
                label = "Placa",
                supportingText = "Formato: ABC-123",
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Characters,
                    imeAction = ImeAction.Next
                ),
                modifier = Modifier.fillMaxWidth()
            )

            VerticalSpaceComponent()

            OutlinedTextFieldComponent(
                value = state.capacity,
                onValueChange = onCapacityChange,
                label = "Capacidad",
                supportingText = "Mayor que 0, ej: 1500.00",
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Decimal,
                    imeAction = ImeAction.Done
                ),
                modifier = Modifier.fillMaxWidth()
            )

            state.error?.let { message ->
                VerticalSpaceComponent()
                Text(text = message, color = MaterialTheme.colorScheme.error)
            }

            VerticalSpaceComponent(height = 24.dp)

            ButtonPrimaryComponent(
                text = if (state.isSaving) "Guardando..." else "Crear vehículo",
                onClick = onSave,
                enabled = state.canSave,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
```

## File: app/src/main/java/pe/trako/traktoroute/fleet/presentation/views/VehicleListView.kt
```kotlin
package pe.trako.traktoroute.fleet.presentation.views

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import pe.trako.traktoroute.core.presentation.components.buttons.FloatingActionButtonComponent
import pe.trako.traktoroute.core.presentation.components.cards.CardComponent
import pe.trako.traktoroute.core.presentation.components.layout.TopBarComponent
import pe.trako.traktoroute.core.presentation.components.state.ErrorComponent
import pe.trako.traktoroute.core.presentation.components.state.LoadingComponent
import pe.trako.traktoroute.fleet.domain.model.Vehicle
import pe.trako.traktoroute.fleet.presentation.labels.label
import pe.trako.traktoroute.fleet.presentation.state.VehicleListUiState
import pe.trako.traktoroute.fleet.presentation.viewmodels.VehicleListViewModel

@Composable
fun VehicleListView(
    onVehicleClick: (String) -> Unit,
    onAddClick: () -> Unit,
    onBack: () -> Unit,
    viewModel: VehicleListViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    // Se ejecuta cada vez que la pantalla vuelve a mostrarse (por ejemplo, al regresar del formulario)
    LaunchedEffect(Unit) { viewModel.load() }

    VehicleListContent(
        state = state,
        onRetry = viewModel::load,
        onVehicleClick = onVehicleClick,
        onAddClick = onAddClick,
        onBack = onBack
    )
}

@Composable
private fun VehicleListContent(
    state: VehicleListUiState,
    onRetry: () -> Unit,
    onVehicleClick: (String) -> Unit,
    onAddClick: () -> Unit,
    onBack: () -> Unit,
) {
    Scaffold(
        topBar = { TopBarComponent(title = "Vehículos", onNavigationClick = onBack) },
        floatingActionButton = {
            FloatingActionButtonComponent(
                onClick = onAddClick,
                contentDescription = "Nuevo vehículo"
            )
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp)
        ) {
            when {
                state.isLoading -> LoadingComponent()
                state.error != null -> ErrorComponent(message = state.error, onRetry = onRetry)
                state.vehicles.isEmpty() -> Text(
                    text = "No hay vehículos registrados",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.align(Alignment.Center)
                )
                else -> LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(top = 8.dp, bottom = 88.dp) // espacio para el FAB
                ) {
                    items(state.vehicles, key = { it.vehicleId }) { vehicle ->
                        VehicleItem(
                            vehicle = vehicle,
                            onClick = { onVehicleClick(vehicle.vehicleId) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun VehicleItem(
    vehicle: Vehicle,
    onClick: () -> Unit,
) {
    CardComponent(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text(text = vehicle.plateNumber, style = MaterialTheme.typography.titleMedium)
                Text(
                    text = "Capacidad: ${vehicle.capacity}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Text(
                text = vehicle.status.label,
                style = MaterialTheme.typography.labelLarge,
                color = if (vehicle.isActive) MaterialTheme.colorScheme.onPrimary // sucess
                else MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
```

## File: app/src/main/java/pe/trako/traktoroute/core/di/NetworkModule.kt
```kotlin
package pe.trako.traktoroute.core.di

import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {
    private const val BASE_URL = "http://10.0.2.2:8080/"

    @Provides // cuando alguien necesite este tipo de retorno, Hilt llama a esta función
    @Singleton // Hilt crea el objeto una sola vez y reutiliza siempre la misma instancia
    fun provideJson(): Json = Json {
        ignoreUnknownKeys = true // si el backend agrega campos, no se rompe
        explicitNulls = false // los campos null no pueden venir en el JSON
    }

    @Provides
    @Singleton
    fun provideRetrofit(json: Json): Retrofit = Retrofit.Builder()
        .baseUrl(BASE_URL)
        .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
        .build()
}
```

## File: app/src/main/java/pe/trako/traktoroute/core/network/ErrorMessage.kt
```kotlin
package pe.trako.traktoroute.core.network

import kotlinx.serialization.json.Json
import retrofit2.HttpException
import java.io.IOException

fun Throwable.toUserMessage(json: Json): String = when (this) {
    is HttpException -> response()?.errorBody()?.string()
        ?.let { body -> runCatching { json.decodeFromString<ErrorResponseDto>(body) }.getOrNull() }
        ?.readableMessage
        ?: "Error ${code()}"
    is IOException -> "No se pudo conectar con el servidor"
    else -> message ?: "Error desconocido"
}
```

## File: app/src/main/java/pe/trako/traktoroute/core/presentation/navigation/AppNavigation.kt
```kotlin
package pe.trako.traktoroute.core.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.entryProvider

import androidx.navigation3.ui.NavDisplay
import pe.trako.traktoroute.fleet.presentation.navigation.DriverList
import pe.trako.traktoroute.fleet.presentation.navigation.VehicleList
import pe.trako.traktoroute.fleet.presentation.navigation.fleetEntries

@Composable
fun AppNavigation() {
    val backStack = rememberNavBackStack(Home)

    val onNavigate: (NavKey) -> Unit = { backStack.add(it) }
    val onBack: () -> Unit = { backStack.removeLastOrNull() }

    NavDisplay(
        backStack = backStack,
        onBack = { backStack.removeLastOrNull() },
        entryDecorators = listOf(
            rememberSaveableStateHolderNavEntryDecorator(),
            rememberViewModelStoreNavEntryDecorator()
        ),
        entryProvider = entryProvider {
            entry<Home> {
                HomeView(
                    onDriversClick = { onNavigate(DriverList) },
                    onVehiclesClick = { onNavigate(VehicleList) }
                )
            }
            fleetEntries(onNavigate = onNavigate, onBack = onBack)
        }
    )
}
```

## File: app/src/main/java/pe/trako/traktoroute/core/presentation/navigation/HomeRoute.kt
```kotlin
package pe.trako.traktoroute.core.presentation.navigation

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

@Serializable
data object Home : NavKey
```

## File: app/src/main/java/pe/trako/traktoroute/core/presentation/ui/theme/Color.kt
```kotlin
package pe.trako.traktoroute.core.presentation.ui.theme

import androidx.compose.ui.graphics.Color


internal object LightTokens {

    // Marca
    val primary = Color(0xFF0073CE)
    val secondary = Color(0xFF00265F)

    // Fondos
    val background = Color(0xFFFAFAFA)
    val surface = Color.White

    // Textos
    val textPrimary = Color(0xFF212121)
    val textSecondary = Color(0xFF757575)

    // Contenido sobre colores
    val onPrimary = Color.White
    val onSecondary = Color.White
    val onError = Color.White

    // Bordes
    val border = Color(0xFFBDBDBD)

    // Estados
    val success = Color(0xFF2E7D32)
    val warning = Color(0xFFE65100)
    val error = Color(0xFFB3261E)
}

internal object DarkTokens {

    // Marca
    val primary = Color(0xFF64B5F6)
    val secondary = Color(0xFF90CAF9)

    // Fondos
    val background = Color(0xFF121212)
    val surface = Color(0xFF1E1E1E)

    // Textos
    val textPrimary = Color.White
    val textSecondary = Color(0xFFB0B0B0)

    // Contenido sobre colores
    val onPrimary = Color(0xFF121212)
    val onSecondary = Color(0xFF121212)
    val onError = Color(0xFF121212)

    // Bordes
    val border = Color(0xFF616161)

    // Estados
    val success = Color(0xFF81C784)
    val warning = Color(0xFFFFB74D)
    val error = Color(0xFFFFB4AB)
}
```

## File: app/src/main/java/pe/trako/traktoroute/core/presentation/ui/theme/Theme.kt
```kotlin
package pe.trako.traktoroute.core.presentation.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalContext

private val LightColorScheme = lightColorScheme(
    primary = LightTokens.primary,
    secondary = LightTokens.secondary,

    background = LightTokens.background,
    surface = LightTokens.surface,

    onBackground = LightTokens.textPrimary,
    onSurface = LightTokens.textPrimary,
    onSurfaceVariant = LightTokens.textSecondary,

    onPrimary = LightTokens.onPrimary,
    onSecondary = LightTokens.onSecondary,
    onError = LightTokens.onError,

    outline = LightTokens.border,
    error = LightTokens.error
)

private val DarkColorScheme = darkColorScheme(
    primary = DarkTokens.primary,
    secondary = DarkTokens.secondary,

    background = DarkTokens.background,
    surface = DarkTokens.surface,

    onBackground = DarkTokens.textPrimary,
    onSurface = DarkTokens.textPrimary,
    onSurfaceVariant = DarkTokens.textSecondary,

    onPrimary = DarkTokens.onPrimary,
    onSecondary = DarkTokens.onSecondary,
    onError = DarkTokens.onError,

    outline = DarkTokens.border,
    error = DarkTokens.error
)

@Composable
fun TraktoRouteTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Dynamic color is available on Android 12+
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }

        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    val extendedColors = if (darkTheme) DarkExtendedColors else LightExtendedColors

    CompositionLocalProvider(LocalExtendedColors provides extendedColors) {          // ← nuevo
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            content = content
        )
    }
    /*
    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
     */
}
```

## File: app/src/main/java/pe/trako/traktoroute/core/presentation/ui/theme/Type.kt
```kotlin
package pe.trako.traktoroute.core.presentation.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

val Typography = Typography(
    bodyLarge = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        lineHeight = 24.sp,
        letterSpacing = 0.5.sp
    )

)
```

## File: app/src/main/java/pe/trako/traktoroute/fleet/data/mappers/DriverMapper.kt
```kotlin
package pe.trako.traktoroute.fleet.data.mappers

import pe.trako.traktoroute.fleet.data.remote.dto.driver.DriverResponseDto
import pe.trako.traktoroute.fleet.domain.model.Driver
import pe.trako.traktoroute.fleet.domain.model.DriverStatus

fun DriverResponseDto.toDomain(): Driver = Driver(
    driverId = driverId,
    profileId = profileId,
    licenseNumber = licenseNumber,
    status = DriverStatus.valueOf(status)
)
```

## File: app/src/main/java/pe/trako/traktoroute/fleet/data/mappers/VehicleMapper.kt
```kotlin
package pe.trako.traktoroute.fleet.data.mappers

import pe.trako.traktoroute.fleet.data.remote.dto.vehicle.VehicleResponseDto
import pe.trako.traktoroute.fleet.domain.model.Vehicle
import pe.trako.traktoroute.fleet.domain.model.VehicleStatus

fun VehicleResponseDto.toDomain(): Vehicle = Vehicle(
    vehicleId = vehicleId,
    plateNumber = plateNumber,
    capacity = capacity,
    status = VehicleStatus.valueOf(status)
)
```

## File: app/src/main/java/pe/trako/traktoroute/fleet/data/remote/dto/driver/ChangeDriverLicenseNumberRequestDto.kt
```kotlin
package pe.trako.traktoroute.fleet.data.remote.dto.driver

import kotlinx.serialization.Serializable

@Serializable
data class ChangeDriverLicenseNumberRequestDto(
    val licenseNumber: String
)
```

## File: app/src/main/java/pe/trako/traktoroute/fleet/data/remote/dto/driver/CreateDriverRequestDto.kt
```kotlin
package pe.trako.traktoroute.fleet.data.remote.dto.driver

import kotlinx.serialization.Serializable

@Serializable
data class CreateDriverRequestDto(
    val profileId: String,
    val licenseNumber: String
)
```

## File: app/src/main/java/pe/trako/traktoroute/fleet/data/remote/dto/driver/DriverResponseDto.kt
```kotlin
package pe.trako.traktoroute.fleet.data.remote.dto.driver

import kotlinx.serialization.Serializable

@Serializable
data class DriverResponseDto(
    val driverId: String,
    val profileId: String,
    val licenseNumber: String,
    val status: String
)
```

## File: app/src/main/java/pe/trako/traktoroute/fleet/data/remote/dto/vehicle/ChangeVehicleCapacityRequestDto.kt
```kotlin
package pe.trako.traktoroute.fleet.data.remote.dto.vehicle

import kotlinx.serialization.Serializable

@Serializable
data class ChangeVehicleCapacityRequestDto(
    val capacity: Double
)
```

## File: app/src/main/java/pe/trako/traktoroute/fleet/data/remote/dto/vehicle/ChangeVehiclePlateNumberRequestDto.kt
```kotlin
package pe.trako.traktoroute.fleet.data.remote.dto.vehicle

import kotlinx.serialization.Serializable

@Serializable
data class ChangeVehiclePlateNumberRequestDto(
    val plateNumber: String
)
```

## File: app/src/main/java/pe/trako/traktoroute/fleet/data/remote/dto/vehicle/CreateVehicleRequestDto.kt
```kotlin
package pe.trako.traktoroute.fleet.data.remote.dto.vehicle

import kotlinx.serialization.Serializable

@Serializable
data class CreateVehicleRequestDto(
    val plateNumber: String,
    val capacity: Double
)
```

## File: app/src/main/java/pe/trako/traktoroute/fleet/data/remote/dto/vehicle/VehicleResponseDto.kt
```kotlin
package pe.trako.traktoroute.fleet.data.remote.dto.vehicle

import kotlinx.serialization.Serializable

@Serializable
data class VehicleResponseDto(
    val vehicleId: String,
    val plateNumber: String,
    val capacity: Double,
    val status: String
)
```

## File: app/src/main/java/pe/trako/traktoroute/fleet/data/remote/DriverApi.kt
```kotlin
package pe.trako.traktoroute.fleet.data.remote

import pe.trako.traktoroute.fleet.data.remote.dto.driver.ChangeDriverLicenseNumberRequestDto
import pe.trako.traktoroute.fleet.data.remote.dto.driver.CreateDriverRequestDto
import pe.trako.traktoroute.fleet.data.remote.dto.driver.DriverResponseDto
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Path

interface DriverApi {

    @GET("api/v1/drivers")
    suspend fun getAll(): List<DriverResponseDto>

    @GET("api/v1/drivers/{driverId}")
    suspend fun getById(@Path("driverId") driverId: String): DriverResponseDto

    @GET("api/v1/drivers/profile/{profileId}")
    suspend fun getByProfileId(@Path("profileId") profileId: String): DriverResponseDto

    @GET("api/v1/drivers/status/{status}")
    suspend fun getByStatus(@Path("status") status: String): List<DriverResponseDto>

    @POST("api/v1/drivers")
    suspend fun create(@Body body: CreateDriverRequestDto): DriverResponseDto

    @PATCH("api/v1/drivers/{driverId}/license-number")
    suspend fun changeLicenseNumber(@Path("driverId") driverId: String,
                                    @Body body: ChangeDriverLicenseNumberRequestDto): DriverResponseDto

    @PATCH("api/v1/drivers/{driverId}/activate")
    suspend fun activate(@Path("driverId") driverId: String): DriverResponseDto

    @PATCH("api/v1/drivers/{driverId}/deactivate")
    suspend fun deactivate(@Path("driverId") driverId: String): DriverResponseDto
}
```

## File: app/src/main/java/pe/trako/traktoroute/fleet/data/remote/VehicleApi.kt
```kotlin
package pe.trako.traktoroute.fleet.data.remote

import pe.trako.traktoroute.fleet.data.remote.dto.vehicle.ChangeVehicleCapacityRequestDto
import pe.trako.traktoroute.fleet.data.remote.dto.vehicle.ChangeVehiclePlateNumberRequestDto
import pe.trako.traktoroute.fleet.data.remote.dto.vehicle.CreateVehicleRequestDto
import pe.trako.traktoroute.fleet.data.remote.dto.vehicle.VehicleResponseDto
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Path

interface VehicleApi {

    @GET("api/v1/vehicles")
    suspend fun getAll(): List<VehicleResponseDto>

    @GET("api/v1/vehicles/{vehicleId}")
    suspend fun getById(@Path("vehicleId") vehicleId: String): VehicleResponseDto

    @GET("api/v1/vehicles/status/{status}")
    suspend fun getByStatus(@Path("status") status: String): List<VehicleResponseDto>

    @POST("api/v1/vehicles")
    suspend fun create(@Body body: CreateVehicleRequestDto): VehicleResponseDto

    @PATCH("api/v1/vehicles/{vehicleId}/plate-number")
    suspend fun changePlateNumber(@Path("vehicleId") vehicleId: String,
                                  @Body body: ChangeVehiclePlateNumberRequestDto): VehicleResponseDto

    @PATCH("api/v1/vehicles/{vehicleId}/capacity")
    suspend fun changeCapacity(@Path("vehicleId") vehicleId: String,
                               @Body body: ChangeVehicleCapacityRequestDto): VehicleResponseDto

    @PATCH("api/v1/vehicles/{vehicleId}/activate")
    suspend fun activate(@Path("vehicleId") vehicleId: String): VehicleResponseDto

    @PATCH("api/v1/vehicles/{vehicleId}/deactivate")
    suspend fun deactivate(@Path("vehicleId") vehicleId: String): VehicleResponseDto
}
```

## File: app/src/main/java/pe/trako/traktoroute/fleet/data/repositories/DriverRepositoryImpl.kt
```kotlin
package pe.trako.traktoroute.fleet.data.repositories

import pe.trako.traktoroute.fleet.data.mappers.toDomain
import pe.trako.traktoroute.fleet.data.remote.DriverApi
import pe.trako.traktoroute.fleet.data.remote.dto.driver.ChangeDriverLicenseNumberRequestDto
import pe.trako.traktoroute.fleet.data.remote.dto.driver.CreateDriverRequestDto
import pe.trako.traktoroute.fleet.domain.model.Driver
import pe.trako.traktoroute.fleet.domain.model.DriverStatus
import pe.trako.traktoroute.fleet.domain.repositories.DriverRepository
import javax.inject.Inject

class DriverRepositoryImpl
@Inject constructor(private val driverApi: DriverApi) : DriverRepository {

    override suspend fun getAll(): List<Driver> =
        driverApi.getAll().map { it.toDomain() }

    override suspend fun getById(driverId: String): Driver =
        driverApi.getById(driverId).toDomain()

    override suspend fun getByProfileId(profileId: String): Driver =
        driverApi.getByProfileId(profileId).toDomain()

    override suspend fun getByStatus(status: DriverStatus): List<Driver> =
        driverApi.getByStatus(status.name).map { it.toDomain() }

    override suspend fun create(profileId: String, licenseNumber: String): Driver =
        driverApi.create(CreateDriverRequestDto(profileId, licenseNumber)).toDomain()

    override suspend fun changeLicenseNumber(driverId: String, licenseNumber: String): Driver =
        driverApi.changeLicenseNumber(driverId, ChangeDriverLicenseNumberRequestDto(licenseNumber)).toDomain()

    override suspend fun activate(driverId: String): Driver =
        driverApi.activate(driverId).toDomain()

    override suspend fun deactivate(driverId: String): Driver =
        driverApi.deactivate(driverId).toDomain()
}
```

## File: app/src/main/java/pe/trako/traktoroute/fleet/data/repositories/VehicleRepositoryImpl.kt
```kotlin
package pe.trako.traktoroute.fleet.data.repositories

import pe.trako.traktoroute.fleet.data.mappers.toDomain
import pe.trako.traktoroute.fleet.data.remote.VehicleApi
import pe.trako.traktoroute.fleet.data.remote.dto.vehicle.ChangeVehicleCapacityRequestDto
import pe.trako.traktoroute.fleet.data.remote.dto.vehicle.ChangeVehiclePlateNumberRequestDto
import pe.trako.traktoroute.fleet.data.remote.dto.vehicle.CreateVehicleRequestDto
import pe.trako.traktoroute.fleet.domain.model.Vehicle
import pe.trako.traktoroute.fleet.domain.model.VehicleStatus
import pe.trako.traktoroute.fleet.domain.repositories.VehicleRepository
import javax.inject.Inject

class VehicleRepositoryImpl
@Inject constructor(private val vehicleApi: VehicleApi) : VehicleRepository {

    override suspend fun getAll(): List<Vehicle> =
        vehicleApi.getAll().map { it.toDomain() }

    override suspend fun getById(vehicleId: String): Vehicle =
        vehicleApi.getById(vehicleId).toDomain()

    override suspend fun getByStatus(status: VehicleStatus): List<Vehicle> =
        vehicleApi.getByStatus(status.name).map { it.toDomain() }

    override suspend fun create(plateNumber: String, capacity: Double): Vehicle =
        vehicleApi.create(CreateVehicleRequestDto(plateNumber, capacity)).toDomain()

    override suspend fun changePlateNumber(vehicleId: String, plateNumber: String): Vehicle =
        vehicleApi.changePlateNumber(vehicleId, ChangeVehiclePlateNumberRequestDto(plateNumber)).toDomain()

    override suspend fun changeCapacity(vehicleId: String, capacity: Double): Vehicle =
        vehicleApi.changeCapacity(vehicleId, ChangeVehicleCapacityRequestDto(capacity)).toDomain()

    override suspend fun activate(vehicleId: String): Vehicle =
        vehicleApi.activate(vehicleId).toDomain()

    override suspend fun deactivate(vehicleId: String): Vehicle =
        vehicleApi.deactivate(vehicleId).toDomain()
}
```

## File: app/src/main/java/pe/trako/traktoroute/fleet/di/FleetModule.kt
```kotlin
package pe.trako.traktoroute.fleet.di

import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import pe.trako.traktoroute.fleet.data.remote.DriverApi
import pe.trako.traktoroute.fleet.data.remote.VehicleApi
import pe.trako.traktoroute.fleet.data.repositories.DriverRepositoryImpl
import pe.trako.traktoroute.fleet.data.repositories.VehicleRepositoryImpl
import pe.trako.traktoroute.fleet.domain.repositories.DriverRepository
import pe.trako.traktoroute.fleet.domain.repositories.VehicleRepository
import retrofit2.Retrofit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class FleetModule {

    companion object {
        @Provides
        @Singleton
        fun provideVehicleApi(retrofit: Retrofit): VehicleApi =
            retrofit.create(VehicleApi::class.java)

        @Provides
        @Singleton
        fun provideDriverApi(retrofit: Retrofit): DriverApi =
            retrofit.create(DriverApi::class.java)
    }

    @Binds
    @Singleton
    abstract fun bindVehicleRepository(impl: VehicleRepositoryImpl): VehicleRepository

    @Binds
    @Singleton
    abstract fun bindDriverRepository(impl: DriverRepositoryImpl): DriverRepository
}
```

## File: app/src/main/java/pe/trako/traktoroute/fleet/domain/model/Driver.kt
```kotlin
package pe.trako.traktoroute.fleet.domain.model

data class Driver(
    val driverId: String,
    val profileId: String,
    val licenseNumber: String,
    val status: DriverStatus
) {
    val isActive: Boolean
        get() = status == DriverStatus.ACTIVE
}
```

## File: app/src/main/java/pe/trako/traktoroute/fleet/domain/model/DriverStatus.kt
```kotlin
package pe.trako.traktoroute.fleet.domain.model

enum class DriverStatus {
    ACTIVE,
    INACTIVE
}
```

## File: app/src/main/java/pe/trako/traktoroute/fleet/domain/model/Vehicle.kt
```kotlin
package pe.trako.traktoroute.fleet.domain.model

data class Vehicle(
    val vehicleId: String,
    val plateNumber: String,
    val capacity: Double,
    val status: VehicleStatus
) {
    val isActive: Boolean
        get() = status == VehicleStatus.ACTIVE
}
```

## File: app/src/main/java/pe/trako/traktoroute/fleet/domain/model/VehicleStatus.kt
```kotlin
package pe.trako.traktoroute.fleet.domain.model

enum class VehicleStatus {
    ACTIVE,
    INACTIVE,
    MAINTENANCE
}
```

## File: app/src/main/java/pe/trako/traktoroute/fleet/domain/repositories/DriverRepository.kt
```kotlin
package pe.trako.traktoroute.fleet.domain.repositories

import pe.trako.traktoroute.fleet.domain.model.Driver
import pe.trako.traktoroute.fleet.domain.model.DriverStatus

interface DriverRepository {

    // Query
    suspend fun getAll(): List<Driver>
    suspend fun getById(driverId: String): Driver
    suspend fun getByProfileId(profileId: String): Driver
    suspend fun getByStatus(status: DriverStatus): List<Driver>

    // Commands
    suspend fun create(profileId: String, licenseNumber: String): Driver
    suspend fun changeLicenseNumber(driverId: String, licenseNumber: String): Driver
    suspend fun activate(driverId: String): Driver
    suspend fun deactivate(driverId: String): Driver
}
```

## File: app/src/main/java/pe/trako/traktoroute/fleet/domain/repositories/VehicleRepository.kt
```kotlin
package pe.trako.traktoroute.fleet.domain.repositories

import pe.trako.traktoroute.fleet.domain.model.Vehicle
import pe.trako.traktoroute.fleet.domain.model.VehicleStatus

interface VehicleRepository {

    // Querys
    suspend fun getAll(): List<Vehicle>
    suspend fun getById(vehicleId: String): Vehicle
    suspend fun getByStatus(status: VehicleStatus): List<Vehicle>

    // Commands
    suspend fun create(plateNumber: String, capacity: Double): Vehicle
    suspend fun changePlateNumber(vehicleId: String, plateNumber: String): Vehicle
    suspend fun changeCapacity(vehicleId: String, capacity: Double): Vehicle
    suspend fun activate(vehicleId: String): Vehicle
    suspend fun deactivate(vehicleId: String): Vehicle
}
```

## File: app/src/main/java/pe/trako/traktoroute/fleet/presentation/navigation/FleetEntries.kt
```kotlin
package pe.trako.traktoroute.fleet.presentation.navigation

import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import pe.trako.traktoroute.fleet.presentation.views.VehicleDetailView
import pe.trako.traktoroute.fleet.presentation.views.VehicleFormView
import pe.trako.traktoroute.fleet.presentation.views.VehicleListView

// Si tu Navigation 3 es una versión alpha, cambia EntryProviderScope por EntryProviderBuilder.
fun EntryProviderScope<NavKey>.fleetEntries(
    onNavigate: (NavKey) -> Unit,
    onBack: () -> Unit,
) {
    /*
    // ---- Drivers ----
    entry<DriverList> {
        DriverListView(
            onDriverClick = { driverId -> onNavigate(DriverDetail(driverId)) },
            onAddClick = { onNavigate(DriverForm) },
            onBack = onBack
        )
    }
    entry<DriverForm> {
        DriverFormView(onSaved = onBack, onBack = onBack)
    }
    entry<DriverDetail> { key ->
        DriverDetailView(driverId = key.driverId, onBack = onBack)
    }
    */
    // ---- Vehicles ----
    entry<VehicleList> {
        VehicleListView(
            onVehicleClick = { vehicleId -> onNavigate(VehicleDetail(vehicleId)) },
            onAddClick = { onNavigate(VehicleForm) },
            onBack = onBack
        )
    }
    entry<VehicleForm> {
        VehicleFormView(onSaved = onBack, onBack = onBack)
    }
    entry<VehicleDetail> { key ->
        VehicleDetailView(vehicleId = key.vehicleId, onBack = onBack)
    }
}
```

## File: app/src/main/java/pe/trako/traktoroute/fleet/presentation/navigation/FleetRoutes.kt
```kotlin
package pe.trako.traktoroute.fleet.presentation.navigation
import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

@Serializable
data object DriverList : NavKey

@Serializable
data object DriverForm : NavKey

@Serializable
data class DriverDetail(val driverId: String) : NavKey


@Serializable
data object VehicleList : NavKey

@Serializable
data object VehicleForm : NavKey

@Serializable
data class VehicleDetail(val vehicleId: String) : NavKey
```

## File: app/src/main/java/pe/trako/traktoroute/profiles/data/mapper/ProfileMapper.kt
```kotlin
package pe.trako.traktoroute.profiles.data.mapper

import pe.trako.traktoroute.profiles.data.remote.dto.response.ProfileResponseDto
import pe.trako.traktoroute.profiles.domain.model.Profile

fun ProfileResponseDto.toDomain(): Profile = Profile(
    profileId = profileId,
    givenNames = givenNames,
    paternalSurname = paternalSurname,
    maternalSurname = maternalSurname
)
```

## File: app/src/main/java/pe/trako/traktoroute/profiles/data/remote/dto/response/ProfileResponseDto.kt
```kotlin
package pe.trako.traktoroute.profiles.data.remote.dto.response

import kotlinx.serialization.Serializable

@Serializable
data class ProfileResponseDto(
    val profileId: String,
    val userReferenceId: String,
    val givenNames: String,
    val paternalSurname: String,
    val maternalSurname: String
)
```

## File: app/src/main/java/pe/trako/traktoroute/profiles/data/remote/ProfileApi.kt
```kotlin
package pe.trako.traktoroute.profiles.data.remote

import pe.trako.traktoroute.profiles.data.remote.dto.response.ProfileResponseDto
import retrofit2.http.GET
import retrofit2.http.Path

interface ProfileApi {

    @GET("api/v1/profiles")
    suspend fun getAll(): List<ProfileResponseDto>

    @GET("api/v1/profiles/{profileId}")
    suspend fun getById(@Path("profileId") profileId: String): ProfileResponseDto
}
```

## File: app/src/main/java/pe/trako/traktoroute/profiles/data/repositories/ProfileRepositoryImpl.kt
```kotlin
package pe.trako.traktoroute.profiles.data.repositories

import pe.trako.traktoroute.profiles.data.mapper.toDomain
import pe.trako.traktoroute.profiles.data.remote.ProfileApi
import pe.trako.traktoroute.profiles.domain.model.Profile
import pe.trako.traktoroute.profiles.domain.repositories.ProfileRepository
import javax.inject.Inject

class ProfileRepositoryImpl @Inject constructor(
    private val profileApi: ProfileApi
) : ProfileRepository {

    override suspend fun getAll(): List<Profile> =
        profileApi.getAll().map { it.toDomain() }

    override suspend fun getById(profileId: String): Profile =
        profileApi.getById(profileId).toDomain()
}
```

## File: app/src/main/java/pe/trako/traktoroute/profiles/di/ProfileModule.kt
```kotlin
package pe.trako.traktoroute.profiles.di

import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import pe.trako.traktoroute.profiles.data.remote.ProfileApi
import pe.trako.traktoroute.profiles.data.repositories.ProfileRepositoryImpl
import pe.trako.traktoroute.profiles.domain.repositories.ProfileRepository
import retrofit2.Retrofit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class ProfileModule {

    companion object {
        @Provides
        @Singleton
        fun provideProfileApi(retrofit: Retrofit): ProfileApi =
            retrofit.create(ProfileApi::class.java)
    }

    @Binds
    @Singleton
    abstract fun bindProfileRepository(impl: ProfileRepositoryImpl): ProfileRepository

}
```

## File: app/src/main/java/pe/trako/traktoroute/profiles/domain/model/Profile.kt
```kotlin
package pe.trako.traktoroute.profiles.domain.model

data class Profile(
    val profileId: String,
    val givenNames: String,
    val paternalSurname: String,
    val maternalSurname: String
) {
    val fullName: String
        get() = "$givenNames $paternalSurname $maternalSurname"
}
```

## File: app/src/main/java/pe/trako/traktoroute/profiles/domain/repositories/ProfileRepository.kt
```kotlin
package pe.trako.traktoroute.profiles.domain.repositories

import pe.trako.traktoroute.profiles.domain.model.Profile

interface ProfileRepository {
    suspend fun getAll(): List<Profile>
    suspend fun getById(profileId: String): Profile
}
```

## File: app/src/main/java/pe/trako/traktoroute/tracking/presentation/navigation/TrackingRoutes.kt
```kotlin
package pe.trako.traktoroute.tracking.presentation.navigation

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

@Serializable
data class TrackingDetail(val tripId: String) : NavKey
```

## File: app/src/main/java/pe/trako/traktoroute/trip/presentation/navigation/TripRoutes.kt
```kotlin
package pe.trako.traktoroute.trip.presentation.navigation
import kotlinx.serialization.Serializable
import androidx.navigation3.runtime.NavKey

@Serializable
data object TripList : NavKey

@Serializable
data object TripForm : NavKey

@Serializable
data class TripDetail(val tripId: String) : NavKey
```

## File: app/src/main/java/pe/trako/traktoroute/MainApplication.kt
```kotlin
package pe.trako.traktoroute

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class MainApplication: Application()
```

## File: app/src/main/java/pe/trako/traktoroute/core/network/ErrorResponseDto.kt
```kotlin
package pe.trako.traktoroute.core.network

import kotlinx.serialization.Serializable

@Serializable
data class ErrorResponseDto(
    val code: String? = null,
    val message: String? = null,
    val details: String? = null,
    val error: String? = null,
){
    val readableMessage: String
        get() = details ?: message ?: error ?: "Error desconocido"
}
```

## File: app/src/main/java/pe/trako/traktoroute/MainActivity.kt
```kotlin
package pe.trako.traktoroute

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge

import dagger.hilt.android.AndroidEntryPoint
import pe.trako.traktoroute.core.presentation.navigation.AppNavigation
import pe.trako.traktoroute.core.presentation.ui.theme.TraktoRouteTheme

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            TraktoRouteTheme {
                AppNavigation()
            }
        }
    }
}
```
