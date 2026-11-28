package pe.trako.traktoroute

import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.LaunchedEffect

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
                val permissionLauncher = rememberLauncherForActivityResult(
                    ActivityResultContracts.RequestPermission()
                ) { /* granted -> nada extra */ }

                LaunchedEffect(Unit) {
                    if (Build.VERSION.SDK_INT >= 37) {
                        permissionLauncher.launch("android.permission.ACCESS_LOCAL_NETWORK")
                    }
                }

                AppNavigation()
            }
        }


        /*
        setContent {
            TraktoRouteTheme {
                AppNavigation()
            }
        }

         */
    }
}

