package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.screens.*
import com.example.ui.theme.*
import com.example.viewmodel.WillayViewModel
import com.example.viewmodel.WillayViewModelFactory

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        
        setContent {
            MyApplicationTheme {
                // Initialize ViewModel with our Room Database Factory
                val viewModel: WillayViewModel by viewModels {
                    WillayViewModelFactory(application)
                }
                
                WillayAppContainer(viewModel = viewModel)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WillayAppContainer(viewModel: WillayViewModel) {
    // Current Active Tab State: 0 -> Inicio, 1 -> Alertas, 2 -> SOS, 3 -> Tampu, 4 -> Perfil
    var currentTab by remember { mutableIntStateOf(0) }
    
    // Control for "Reportar Sismo" double-confirmation flow modal
    var showReportSismoFlow by remember { mutableStateOf(false) }

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .testTag("willay_scaffold"),
        bottomBar = {
            NavigationBar(
                modifier = Modifier
                    .fillMaxWidth()
                    .windowInsetsPadding(WindowInsets.navigationBars)
                    .testTag("navigation_bar_principal"),
                containerColor = Color.White,
                tonalElevation = 8.dp
            ) {
                // Tab 0: Inicio
                NavigationBarItem(
                    selected = currentTab == 0,
                    onClick = { currentTab = 0 },
                    icon = { Icon(Icons.Default.Home, contentDescription = "Inicio") },
                    label = { Text("Inicio", style = MaterialTheme.typography.labelSmall) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = BrandBlue,
                        selectedTextColor = BrandBlue,
                        unselectedIconColor = TextSecondary,
                        unselectedTextColor = TextSecondary,
                        indicatorColor = BrandBlue.copy(alpha = 0.1f)
                    ),
                    modifier = Modifier.testTag("tab_inicio")
                )

                // Tab 1: Alertas
                NavigationBarItem(
                    selected = currentTab == 1,
                    onClick = { currentTab = 1 },
                    icon = { Icon(Icons.Default.Warning, contentDescription = "Alertas") },
                    label = { Text("Alertas", style = MaterialTheme.typography.labelSmall) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = BrandBlue,
                        selectedTextColor = BrandBlue,
                        unselectedIconColor = TextSecondary,
                        unselectedTextColor = TextSecondary,
                        indicatorColor = BrandBlue.copy(alpha = 0.1f)
                    ),
                    modifier = Modifier.testTag("tab_alertas")
                )

                // Tab 2: SOS
                NavigationBarItem(
                    selected = currentTab == 2,
                    onClick = { currentTab = 2 },
                    icon = { Icon(Icons.Default.HealthAndSafety, contentDescription = "SOS") },
                    label = { Text("SOS", style = MaterialTheme.typography.labelSmall) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = AlertRed,
                        selectedTextColor = AlertRed,
                        unselectedIconColor = TextSecondary,
                        unselectedTextColor = TextSecondary,
                        indicatorColor = AlertRed.copy(alpha = 0.1f)
                    ),
                    modifier = Modifier.testTag("tab_sos")
                )

                // Tab 3: Tampu
                NavigationBarItem(
                    selected = currentTab == 3,
                    onClick = { currentTab = 3 },
                    icon = { Icon(Icons.Default.Storefront, contentDescription = "Tampu") },
                    label = { Text("Tampu", style = MaterialTheme.typography.labelSmall) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = BrandBlue,
                        selectedTextColor = BrandBlue,
                        unselectedIconColor = TextSecondary,
                        unselectedTextColor = TextSecondary,
                        indicatorColor = BrandBlue.copy(alpha = 0.1f)
                    ),
                    modifier = Modifier.testTag("tab_tampu")
                )

                // Tab 4: Perfil
                NavigationBarItem(
                    selected = currentTab == 4,
                    onClick = { currentTab = 4 },
                    icon = { Icon(Icons.Default.Person, contentDescription = "Perfil") },
                    label = { Text("Perfil", style = MaterialTheme.typography.labelSmall) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = BrandBlue,
                        selectedTextColor = BrandBlue,
                        unselectedIconColor = TextSecondary,
                        unselectedTextColor = TextSecondary,
                        indicatorColor = BrandBlue.copy(alpha = 0.1f)
                    ),
                    modifier = Modifier.testTag("tab_perfil")
                )
            }
        },
        floatingActionButton = {
            // "Reportar sismo" is always visible and always accessible floating right above the navigation bar
            ExtendedFloatingActionButton(
                onClick = { showReportSismoFlow = true },
                containerColor = AlertRed,
                contentColor = Color.White,
                shape = RoundedCornerShape(16.dp),
                elevation = FloatingActionButtonDefaults.elevation(8.dp),
                modifier = Modifier
                    .padding(bottom = 12.dp)
                    .testTag("floating_reportar_sismo_btn")
            ) {
                Icon(
                    imageVector = Icons.Default.Campaign,
                    contentDescription = "Reportar Sismo 🚨",
                    modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Reportar Sismo 🚨",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.5.sp
                    )
                )
            }
        },
        floatingActionButtonPosition = FabPosition.End
    ) { innerPadding ->
        // Render screens with proper content paddings
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = innerPadding.calculateBottomPadding())
        ) {
            when (currentTab) {
                0 -> {
                    InicioScreen(
                        viewModel = viewModel,
                        onNavigateToAlertas = { currentTab = 1 },
                        onNavigateToSos = { currentTab = 2 },
                        onTriggerReportSismo = { showReportSismoFlow = true }
                    )
                }
                1 -> {
                    AlertasScreen(
                        viewModel = viewModel,
                        onTriggerReportSismo = { showReportSismoFlow = true }
                    )
                }
                2 -> {
                    SosScreen(viewModel = viewModel)
                }
                3 -> {
                    TampuScreen(viewModel = viewModel)
                }
                4 -> {
                    PerfilScreen(viewModel = viewModel)
                }
            }
        }
    }

    // Modal Double Confirmation Report flow
    if (showReportSismoFlow) {
        ReportarSismoFlow(
            viewModel = viewModel,
            onDismiss = { showReportSismoFlow = false },
            onSuccessReport = {
                // Navigate to Alertas screen to view the newly added citizen report!
                currentTab = 1
            }
        )
    }
}
