package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import com.example.ui.theme.*
import com.example.viewmodel.WillayViewModel
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PerfilScreen(
    viewModel: WillayViewModel
) {
    val activePlan by viewModel.userPlan.collectAsState()
    val dbReportes by viewModel.dbReportes.collectAsState(initial = emptyList())
    val reportsCount by viewModel.reportesCount.collectAsState(initial = 0)
    
    val tampuSalesTotal by viewModel.tampuSalesTotal.collectAsState()
    val plansSalesTotal by viewModel.plansSalesTotal.collectAsState()
    val fakeReportsCount by viewModel.fakeReportsCount.collectAsState()
    val usersCount by viewModel.usersRegisteredCount.collectAsState()

    // Sub-sections: 0 -> Mi Cuenta, 1 -> Panel Administrador
    var selectedSection by remember { mutableIntStateOf(0) }
    
    // Config toggles
    var notifSismos by remember { mutableStateOf(true) }
    var notifAlertasSos by remember { mutableStateOf(true) }
    var notifTampuInfo by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BgLight)
            .testTag("perfil_pantalla")
    ) {
        // Header
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White)
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Default.ManageAccounts, contentDescription = null, tint = BrandBlue, modifier = Modifier.size(28.dp))
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = "Ajustes y Gestión",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold, color = TextDark)
                )
            }
        }

        // Sub-tabs: Mi Perfil vs Panel Administrador
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White)
                .padding(bottom = 4.dp),
            horizontalArrangement = Arrangement.SpaceAround
        ) {
            listOf("Mi Cuenta", "Panel Administrador").forEachIndexed { index, title ->
                val isSelected = selectedSection == index
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clickable { selectedSection = index }
                        .padding(vertical = 12.dp)
                        .testTag("perfil_tab_$index"),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            color = if (isSelected) BrandBlue else TextSecondary
                        )
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Box(
                        modifier = Modifier
                            .height(3.dp)
                            .width(50.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(if (isSelected) BrandBlue else Color.Transparent)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Main Switch Content
        if (selectedSection == 0) {
            // VIEW: USER PROFILE & SETTINGS
            LazyColumn(
                modifier = Modifier.fillMaxSize().testTag("perfil_usuario_scroll"),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // User Details Card
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White)
                    ) {
                        Row(
                            modifier = Modifier.padding(20.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(56.dp)
                                    .clip(CircleShape)
                                    .background(BrandBlue),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "Y",
                                    style = MaterialTheme.typography.titleLarge.copy(
                                        fontWeight = FontWeight.Black,
                                        color = Color.White
                                    )
                                )
                            }
                            
                            Spacer(modifier = Modifier.width(16.dp))
                            
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Yisrael (Usuario)",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = TextDark)
                                )
                                Text(
                                    text = "yisraelzzz27@gmail.com",
                                    style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary)
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    // Plan badge
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(BrandBlue.copy(alpha = 0.1f))
                                            .padding(horizontal = 8.dp, vertical = 2.dp)
                                    ) {
                                        Text(
                                            text = "PLAN: $activePlan",
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontWeight = FontWeight.Bold,
                                                color = BrandBlue
                                            )
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Database Reports count
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White)
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(CircleShape)
                                        .background(AlertOrange.copy(alpha = 0.1f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Default.Campaign, contentDescription = null, tint = AlertOrange)
                                }
                                Spacer(modifier = Modifier.width(14.dp))
                                Column {
                                    Text("Reportes Enviados", style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold, color = TextDark))
                                    Text("Sismos alertados por ti localmente", style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary))
                                }
                            }
                            
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(BgLight),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = reportsCount.toString(),
                                    style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Black, color = BrandBlue)
                                )
                            }
                        }
                    }
                }

                // Notification Configuration Settings Group
                item {
                    Text(
                        text = "Configuración de Notificaciones",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = TextDark)
                    )
                }

                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            // Row 1: Alertas Sísmicas
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("Alertas Sísmicas Críticas", style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold, color = TextDark))
                                    Text("Recibir avisos instantáneos de sismos de magnitud > 4.5", style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary))
                                }
                                Switch(
                                    checked = notifSismos,
                                    onCheckedChange = { notifSismos = it },
                                    colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = BrandBlue),
                                    modifier = Modifier.testTag("toggle_notif_sismos")
                                )
                            }
                            
                            Spacer(modifier = Modifier.height(14.dp))
                            Divider(color = BgLight, thickness = 1.dp)
                            Spacer(modifier = Modifier.height(14.dp))

                            // Row 2: Alertas SOS
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("Avisos SOS y Contactos", style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold, color = TextDark))
                                    Text("Notificar a mis contactos cuando use el SOS", style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary))
                                }
                                Switch(
                                    checked = notifAlertasSos,
                                    onCheckedChange = { notifAlertasSos = it },
                                    colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = BrandBlue),
                                    modifier = Modifier.testTag("toggle_notif_sos")
                                )
                            }
                            
                            Spacer(modifier = Modifier.height(14.dp))
                            Divider(color = BgLight, thickness = 1.dp)
                            Spacer(modifier = Modifier.height(14.dp))

                            // Row 3: Tampu Info
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("Consejos de Abastecimiento Tampu", style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold, color = TextDark))
                                    Text("Recibir boletines semanales de defensa civil y supervivencia", style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary))
                                }
                                Switch(
                                    checked = notifTampuInfo,
                                    onCheckedChange = { notifTampuInfo = it },
                                    colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = BrandBlue),
                                    modifier = Modifier.testTag("toggle_notif_tampu")
                                )
                            }
                        }
                    }
                }

                // Language footer representing Spanish Peru
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 16.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Language, contentDescription = null, tint = TextSecondary, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Idioma: Español (Perú) • Región IGP",
                            style = MaterialTheme.typography.labelMedium.copy(color = TextSecondary, fontWeight = FontWeight.Bold)
                        )
                    }
                }
                
                item {
                    Spacer(modifier = Modifier.height(40.dp))
                }
            }
        } else {
            // VIEW: SIMULATED ADMIN PANEL
            LazyColumn(
                modifier = Modifier.fillMaxSize().testTag("perfil_admin_scroll"),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Header Card for Admin console
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = TextDark)
                    ) {
                        Column(modifier = Modifier.padding(20.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .background(BrandBlueLight.copy(alpha = 0.2f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Default.AdminPanelSettings, contentDescription = null, tint = BrandBlueLight)
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Text("Panel de Control Willay", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = Color.White))
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Text("Simulación administrativa en tiempo real. Audita los reportes guardados en Room y visualiza ingresos recaudados.", style = MaterialTheme.typography.bodySmall.copy(color = Color.White.copy(alpha = 0.7f)))
                        }
                    }
                }

                // Grid of 4 administrative cards (simulating KPIs)
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            // Users Registered
                            Card(
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(14.dp),
                                colors = CardDefaults.cardColors(containerColor = Color.White)
                            ) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Text("Usuarios", style = MaterialTheme.typography.labelSmall.copy(color = TextSecondary))
                                    Text(usersCount.toString(), style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Black, color = TextDark))
                                    Text("Registrados local", style = MaterialTheme.typography.bodySmall.copy(fontSize = 10.sp, color = Color(0xFF10B981)))
                                }
                            }
                            
                            // Confirmed earthquakes count
                            Card(
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(14.dp),
                                colors = CardDefaults.cardColors(containerColor = Color.White)
                            ) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Text("Sismos Confirmados", style = MaterialTheme.typography.labelSmall.copy(color = TextSecondary))
                                    Text("7", style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Black, color = TextDark))
                                    Text("Red sismológica IGP", style = MaterialTheme.typography.bodySmall.copy(fontSize = 10.sp, color = BrandBlue))
                                }
                            }
                        }

                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            // Plan revenue Sales
                            Card(
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(14.dp),
                                colors = CardDefaults.cardColors(containerColor = Color.White)
                            ) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Text("Ingreso Planes", style = MaterialTheme.typography.labelSmall.copy(color = TextSecondary))
                                    Text(String.format(Locale.US, "S/ %.2f", plansSalesTotal), style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black, color = BrandBlueDark))
                                    Text("Actualiza dinámico", style = MaterialTheme.typography.bodySmall.copy(fontSize = 10.sp, color = Color(0xFF10B981)))
                                }
                            }
                            
                            // Tampu Store revenue Sales
                            Card(
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(14.dp),
                                colors = CardDefaults.cardColors(containerColor = Color.White)
                            ) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Text("Venta Tampu", style = MaterialTheme.typography.labelSmall.copy(color = TextSecondary))
                                    Text(String.format(Locale.US, "S/ %.2f", tampuSalesTotal), style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black, color = BrandBlue))
                                    Text("Carrito de compras", style = MaterialTheme.typography.bodySmall.copy(fontSize = 10.sp, color = Color(0xFF10B981)))
                                }
                            }
                        }
                    }
                }

                // Fake Reports control card
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White)
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Auditoría de Reportes Falsos", style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold, color = TextDark))
                                Text("Reportes marcados como SPAM o falsos", style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary))
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .background(AlertRed.copy(alpha = 0.1f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(fakeReportsCount.toString(), style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Black, color = AlertRed))
                                }
                                
                                Button(
                                    onClick = { viewModel.markReportAsFake() },
                                    colors = ButtonDefaults.buttonColors(containerColor = AlertRed),
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                    shape = RoundedCornerShape(6.dp),
                                    modifier = Modifier.testTag("increment_fake_reports")
                                ) {
                                    Text("Marcar SPAM", style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp))
                                }
                            }
                        }
                    }
                }

                // Citizen reports currently stored in Room database
                item {
                    Text(
                        text = "Reportes Ciudadanos Recibidos (Room)",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = TextDark)
                    )
                }

                if (dbReportes.isEmpty()) {
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White)
                        ) {
                            Box(
                                modifier = Modifier.fillMaxWidth().padding(24.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Icon(Icons.Default.HourglassEmpty, contentDescription = null, tint = TextSecondary.copy(alpha = 0.4f))
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text("No hay reportes de usuarios", style = MaterialTheme.typography.bodyMedium.copy(color = TextSecondary))
                                    Text("Usa el botón flotante para reportar un sismo.", style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary))
                                }
                            }
                        }
                    }
                } else {
                    items(dbReportes, key = { it.id }) { report ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("admin_report_row_${report.id}"),
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White)
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Box(
                                            modifier = Modifier
                                                .size(8.dp)
                                                .clip(CircleShape)
                                                .background(
                                                    when (report.intensidad) {
                                                        "Leve" -> AlertYellow
                                                        "Moderado" -> AlertOrange
                                                        else -> AlertRed
                                                    }
                                                )
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = "Intensidad: ${report.intensidad}",
                                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold, color = TextDark)
                                        )
                                    }
                                    
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(BrandBlue.copy(alpha = 0.08f))
                                            .padding(horizontal = 6.dp, vertical = 2.dp)
                                    ) {
                                        Text("ID: #${report.id}", style = MaterialTheme.typography.labelSmall.copy(color = BrandBlue, fontWeight = FontWeight.Bold))
                                    }
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text("Ubicación: ${report.ubicacion}", style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary))
                                if (report.comentario.isNotEmpty()) {
                                    Text("Comentario: \"${report.comentario}\"", style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary, fontStyle = androidx.compose.ui.text.font.FontStyle.Italic))
                                }
                                if (report.tieneAudio) {
                                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 4.dp)) {
                                        Icon(Icons.Default.Mic, contentDescription = null, tint = BrandBlue, modifier = Modifier.size(14.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Audio de reporte simulado adjunto ✓", style = MaterialTheme.typography.bodySmall.copy(color = BrandBlue, fontSize = 11.sp))
                                    }
                                }
                            }
                        }
                    }
                }
                
                item {
                    Spacer(modifier = Modifier.height(40.dp))
                }
            }
        }
    }
}
