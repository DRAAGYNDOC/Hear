package com.example

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Equalizer
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.Hearing
import androidx.compose.material.icons.filled.Subtitles
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.ui.AppNavTab
import com.example.ui.HearingAidViewModel
import com.example.ui.screens.AudiometricTestScreen
import com.example.ui.screens.DevicesScreen
import com.example.ui.screens.EqualizerScreen
import com.example.ui.screens.LiveHearingScreen
import com.example.ui.screens.TranscriptionScreen
import com.example.ui.theme.CyanPrimary
import com.example.ui.theme.DarkSurface
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

class MainActivity : ComponentActivity() {

    private val viewModel: HearingAidViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                HearingAidApp(viewModel)
            }
        }
    }
}

@Composable
fun HearingAidApp(viewModel: HearingAidViewModel) {
    val context = LocalContext.current
    val currentTab by viewModel.currentTab.collectAsState()

    // Request necessary permissions at runtime
    val permissionsLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) {
        viewModel.deviceManager.refreshDevices()
    }

    LaunchedEffect(Unit) {
        val permissions = mutableListOf(Manifest.permission.RECORD_AUDIO)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            permissions.add(Manifest.permission.BLUETOOTH_CONNECT)
            permissions.add(Manifest.permission.BLUETOOTH_SCAN)
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            permissions.add(Manifest.permission.POST_NOTIFICATIONS)
        }

        val needed = permissions.filter {
            ContextCompat.checkSelfPermission(context, it) != PackageManager.PERMISSION_GRANTED
        }
        if (needed.isNotEmpty()) {
            permissionsLauncher.launch(needed.toTypedArray())
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        bottomBar = {
            NavigationBar(
                containerColor = DarkSurface,
                tonalElevation = 8.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                // Tab 1: Live Hearing
                NavigationBarItem(
                    selected = currentTab == AppNavTab.LIVE_HEARING,
                    onClick = { viewModel.selectTab(AppNavTab.LIVE_HEARING) },
                    icon = { Icon(Icons.Default.Hearing, contentDescription = "Hearing Aid") },
                    label = { Text("Hearing", fontSize = 10.sp, fontWeight = FontWeight.SemiBold) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = Color.Black,
                        selectedTextColor = CyanPrimary,
                        indicatorColor = CyanPrimary,
                        unselectedIconColor = TextSecondary,
                        unselectedTextColor = TextSecondary
                    ),
                    modifier = Modifier.testTag("nav_tab_hearing")
                )

                // Tab 2: Voice Subtitles & Translate
                NavigationBarItem(
                    selected = currentTab == AppNavTab.TRANSCRIPTION,
                    onClick = { viewModel.selectTab(AppNavTab.TRANSCRIPTION) },
                    icon = { Icon(Icons.Default.Subtitles, contentDescription = "Subtitles & Translate") },
                    label = { Text("Subtitles", fontSize = 10.sp, fontWeight = FontWeight.SemiBold) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = Color.Black,
                        selectedTextColor = CyanPrimary,
                        indicatorColor = CyanPrimary,
                        unselectedIconColor = TextSecondary,
                        unselectedTextColor = TextSecondary
                    ),
                    modifier = Modifier.testTag("nav_tab_subtitles")
                )

                // Tab 3: Equalizer
                NavigationBarItem(
                    selected = currentTab == AppNavTab.EQUALIZER,
                    onClick = { viewModel.selectTab(AppNavTab.EQUALIZER) },
                    icon = { Icon(Icons.Default.Equalizer, contentDescription = "Equalizer") },
                    label = { Text("Equalizer", fontSize = 10.sp, fontWeight = FontWeight.SemiBold) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = Color.Black,
                        selectedTextColor = CyanPrimary,
                        indicatorColor = CyanPrimary,
                        unselectedIconColor = TextSecondary,
                        unselectedTextColor = TextSecondary
                    ),
                    modifier = Modifier.testTag("nav_tab_equalizer")
                )

                // Tab 4: Audiometric Test
                NavigationBarItem(
                    selected = currentTab == AppNavTab.AUDIOMETRIC_TEST,
                    onClick = { viewModel.selectTab(AppNavTab.AUDIOMETRIC_TEST) },
                    icon = { Icon(Icons.Default.Tune, contentDescription = "Audiometric Test") },
                    label = { Text("Test", fontSize = 10.sp, fontWeight = FontWeight.SemiBold) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = Color.Black,
                        selectedTextColor = CyanPrimary,
                        indicatorColor = CyanPrimary,
                        unselectedIconColor = TextSecondary,
                        unselectedTextColor = TextSecondary
                    ),
                    modifier = Modifier.testTag("nav_tab_test")
                )

                // Tab 5: Devices & Battery
                NavigationBarItem(
                    selected = currentTab == AppNavTab.DEVICES,
                    onClick = { viewModel.selectTab(AppNavTab.DEVICES) },
                    icon = { Icon(Icons.Default.Headphones, contentDescription = "Devices") },
                    label = { Text("Devices", fontSize = 10.sp, fontWeight = FontWeight.SemiBold) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = Color.Black,
                        selectedTextColor = CyanPrimary,
                        indicatorColor = CyanPrimary,
                        unselectedIconColor = TextSecondary,
                        unselectedTextColor = TextSecondary
                    ),
                    modifier = Modifier.testTag("nav_tab_devices")
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (currentTab) {
                AppNavTab.LIVE_HEARING -> LiveHearingScreen(viewModel = viewModel)
                AppNavTab.TRANSCRIPTION -> TranscriptionScreen(viewModel = viewModel)
                AppNavTab.EQUALIZER -> EqualizerScreen(viewModel = viewModel)
                AppNavTab.AUDIOMETRIC_TEST -> AudiometricTestScreen(viewModel = viewModel)
                AppNavTab.DEVICES -> DevicesScreen(viewModel = viewModel)
            }
        }
    }
}
