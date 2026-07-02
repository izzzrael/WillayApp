package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.*
import com.example.viewmodel.AlertaSismo
import com.example.viewmodel.WillayViewModel
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AlertasScreen(
    viewModel: WillayViewModel,
    onTriggerReportSismo: () -> Unit
) {
    val alerts by viewModel.combinedAlertsFlow.collectAsState(initial = emptyList())
    
    // Sub-tab state: 0 -> Alertas, 1 -> Mapa, 2 -> Historial
    var selectedTab by remember { mutableIntStateOf(0) }
    
    // Filters for Historial
    var filterFecha by remember { mutableStateOf("Todos") } // Todos, Hoy, Esta Semana, Este Mes
    var filterMagnitud by remember { mutableStateOf("Todos") } // Todos, > 4.5, > 6.0
    var filterDept by remember { mutableStateOf("Todos") } // Todos, Lima, Ica, Arequipa, etc.
    var filterEstado by remember { mutableStateOf("Todos") } // Todos, Confirmado, En revisión, Reporte ciudadano
    
    var deptDropdownExpanded by remember { mutableStateOf(false) }
    
    val deptsForFilter = listOf(
        "Todos", "Lima", "Ica", "Arequipa", "Ancash", "Tacna", "Moquegua", "Piura", 
        "Cusco", "Loreto", "San Martín", "La Libertad", "Junín", "Puno", "Ucayali"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BgLight)
            .testTag("alertas_pantalla")
    ) {
        // Applet Top Header
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White)
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            Text(
                text = "Centro Sismológico",
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.Bold,
                    color = TextDark
                )
            )
        }

        // Tab Row selectors
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White)
                .padding(bottom = 8.dp),
            horizontalArrangement = Arrangement.SpaceAround
        ) {
            listOf("Alertas", "Mapa Sismológico", "Historial").forEachIndexed { index, title ->
                val isSelected = selectedTab == index
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clickable { selectedTab = index }
                        .padding(vertical = 12.dp)
                        .testTag("subtab_$index"),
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
                            .width(40.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(if (isSelected) BrandBlue else Color.Transparent)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Content switching based on Selected Tab
        Box(modifier = Modifier.weight(1f)) {
            when (selectedTab) {
                0 -> {
                    // TAB 0: ALERTS LIST
                    AlertsListView(alerts = alerts)
                }
                1 -> {
                    // TAB 1: INTERACTIVE MAP
                    SimulatedMapView(alerts = alerts)
                }
                2 -> {
                    // TAB 2: HISTORY WITH FILTERS
                    var filteredAlerts = alerts
                    
                    // Apply filters
                    if (filterMagnitud == "> 4.5") {
                        filteredAlerts = filteredAlerts.filter { it.magnitud > 4.5 }
                    } else if (filterMagnitud == "> 6.0") {
                        filteredAlerts = filteredAlerts.filter { it.magnitud > 6.0 }
                    }
                    
                    if (filterDept != "Todos") {
                        filteredAlerts = filteredAlerts.filter { it.ubicacion.contains(filterDept, ignoreCase = true) }
                    }
                    
                    if (filterEstado != "Todos") {
                        filteredAlerts = filteredAlerts.filter { it.estado.equals(filterEstado, ignoreCase = true) }
                    }
                    
                    if (filterFecha != "Todos") {
                        filteredAlerts = when (filterFecha) {
                            "Hoy" -> filteredAlerts.filter { it.fecha.contains("02 Jul") }
                            "Esta semana" -> filteredAlerts.filter { it.fecha.contains("Jul") || it.fecha.contains("30 Jun") || it.fecha.contains("29 Jun") }
                            else -> filteredAlerts // Month or general
                        }
                    }

                    Column(modifier = Modifier.fillMaxSize()) {
                        // Filters Section
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 8.dp),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White)
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(
                                    text = "Filtros de búsqueda",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold, color = TextDark)
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                
                                // Magnitude Chips Filter
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    listOf("Todos", "> 4.5", "> 6.0").forEach { magFilter ->
                                        FilterChip(
                                            selected = filterMagnitud == magFilter,
                                            onClick = { filterMagnitud = magFilter },
                                            label = { Text("Mag: $magFilter") },
                                            modifier = Modifier.testTag("filter_mag_$magFilter")
                                        )
                                    }
                                }
                                
                                Spacer(modifier = Modifier.height(4.dp))
                                
                                // Estado Chips Filter
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    listOf("Todos", "Confirmado", "En revisión", "Reporte ciudadano").forEach { estFilter ->
                                        FilterChip(
                                            selected = filterEstado == estFilter,
                                            onClick = { filterEstado = estFilter },
                                            label = { Text(estFilter) },
                                            modifier = Modifier.testTag("filter_est_$estFilter")
                                        )
                                    }
                                }
                                
                                Spacer(modifier = Modifier.height(8.dp))
                                
                                // Department Selector Dropdown
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = "Departamento:",
                                        style = MaterialTheme.typography.bodyMedium.copy(color = TextSecondary)
                                    )
                                    
                                    Box {
                                        Button(
                                            onClick = { deptDropdownExpanded = true },
                                            colors = ButtonDefaults.buttonColors(containerColor = BgLight),
                                            shape = RoundedCornerShape(8.dp),
                                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                                            modifier = Modifier.testTag("filter_dept_btn")
                                        ) {
                                            Text(filterDept, color = BrandBlue, fontWeight = FontWeight.Bold)
                                            Icon(Icons.Default.ArrowDropDown, contentDescription = null, tint = BrandBlue)
                                        }
                                        
                                        DropdownMenu(
                                            expanded = deptDropdownExpanded,
                                            onDismissRequest = { deptDropdownExpanded = false }
                                        ) {
                                            deptsForFilter.forEach { dept ->
                                                DropdownMenuItem(
                                                    text = { Text(dept) },
                                                    onClick = {
                                                        filterDept = dept
                                                        deptDropdownExpanded = false
                                                    },
                                                    modifier = Modifier.testTag("dept_filter_$dept")
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                        
                        // Filtered Results List
                        if (filteredAlerts.isEmpty()) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(32.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Icon(
                                        imageVector = Icons.Default.SearchOff,
                                        contentDescription = null,
                                        tint = TextSecondary.copy(alpha = 0.4f),
                                        modifier = Modifier.size(64.dp)
                                    )
                                    Spacer(modifier = Modifier.height(12.dp))
                                    Text(
                                        text = "No se encontraron sismos",
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = TextSecondary)
                                    )
                                    Text(
                                        text = "Prueba cambiando los criterios de los filtros.",
                                        style = MaterialTheme.typography.bodyMedium.copy(color = TextSecondary),
                                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                                    )
                                }
                            }
                        } else {
                            AlertsListView(alerts = filteredAlerts)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AlertsListView(alerts: List<AlertaSismo>) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("lista_sismos_scroll"),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        items(alerts, key = { it.id }) { alert ->
            val magColor = when {
                alert.magnitud < 4.5 -> AlertYellow
                alert.magnitud in 4.5..6.0 -> AlertOrange
                else -> AlertRed
            }

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("alert_card_${alert.id}"),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.5.dp)
            ) {
                Row(
                    modifier = Modifier
                        .padding(14.dp)
                        .fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Magnitude circle indicator
                    Box(
                        modifier = Modifier
                            .size(54.dp)
                            .clip(CircleShape)
                            .background(magColor.copy(alpha = 0.1f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = String.format(Locale.US, "%.1f", alert.magnitud),
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = magColor
                            )
                        )
                    }

                    Spacer(modifier = Modifier.width(16.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = alert.ubicacion,
                                style = MaterialTheme.typography.bodyLarge.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = TextDark
                                )
                            )
                        }
                        
                        Spacer(modifier = Modifier.height(4.dp))
                        
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.AccessTime,
                                contentDescription = null,
                                tint = TextSecondary,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "${alert.fecha} a las ${alert.hora}",
                                style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary)
                            )
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Landscape,
                                contentDescription = null,
                                tint = TextSecondary,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Prof: ${alert.profundidadKm} km",
                                style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary)
                            )
                        }

                        if (alert.esReporteCiudadano && alert.comentario.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Comentario: \"${alert.comentario}\"",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    color = BrandBlueDark,
                                    fontStyle = androidx.compose.ui.text.font.FontStyle.Italic
                                )
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    // Small status badge
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(
                                when (alert.estado) {
                                    "Confirmado" -> Color(0xFF10B981).copy(alpha = 0.1f)
                                    "En revisión" -> AlertOrange.copy(alpha = 0.1f)
                                    else -> BrandBlue.copy(alpha = 0.1f)
                                }
                            )
                            .padding(horizontal = 6.dp, vertical = 3.dp)
                    ) {
                        Text(
                            text = if (alert.estado == "Reporte ciudadano") "Ciudadano" else alert.estado,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                color = when (alert.estado) {
                                    "Confirmado" -> Color(0xFF10B981)
                                    "En revisión" -> AlertOrange
                                    else -> BrandBlue
                                }
                            )
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun SimulatedMapView(alerts: List<AlertaSismo>) {
    var selectedAlertByClick by remember { mutableStateOf<AlertaSismo?>(alerts.firstOrNull()) }
    
    // Wave animation for the selected epicenter
    val infiniteTransition = rememberInfiniteTransition(label = "map_ripple")
    val waveScale1 by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = LinearOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "w1"
    )
    val waveAlpha1 by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = LinearOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "a1"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .testTag("mapa_interactivo_seccion")
    ) {
        // Draw simulated Peru outline map and markers on a beautiful canvas
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFFE2E8F0)) // Soft ocean/slate light gray
                .clickable { /* Map click to clear or general */ }
        ) {
            val width = size.width
            val height = size.height

            // 1. Draw a stylized polygon outline representing Peru
            // Peru boundaries: Lat: -18 to -0, Lng: -81 to -68. Map coordinates mapping:
            // Let's draw some nice decorative vectors representing the Andes range
            val mountainPath = androidx.compose.ui.graphics.Path().apply {
                moveTo(width * 0.2f, height * 0.1f)
                lineTo(width * 0.4f, height * 0.4f)
                lineTo(width * 0.6f, height * 0.6f)
                lineTo(width * 0.8f, height * 0.9f)
            }
            drawPath(
                path = mountainPath,
                color = Color.White.copy(alpha = 0.5f),
                style = Stroke(width = 8f)
            )

            // Let's draw Peru land representation
            val peruLandPath = androidx.compose.ui.graphics.Path().apply {
                moveTo(width * 0.25f, height * 0.05f) // North-West Piura
                quadraticTo(width * 0.45f, height * 0.1f, width * 0.5f, height * 0.15f) // Loreto
                lineTo(width * 0.7f, height * 0.35f) // Ucayali
                lineTo(width * 0.75f, height * 0.55f) // Madre de Dios
                lineTo(width * 0.7f, height * 0.75f) // Puno / Lake Titicaca
                lineTo(width * 0.62f, height * 0.85f) // Tacna
                quadraticTo(width * 0.45f, height * 0.6f, width * 0.35f, height * 0.45f) // Ica/Lima Coast
                quadraticTo(width * 0.22f, height * 0.2f, width * 0.25f, height * 0.05f) // back to Piura
            }
            
            // Draw land background
            drawPath(
                path = peruLandPath,
                color = Color(0xFFF1F5F9) // Clean startup land color
            )
            // Land stroke outline
            drawPath(
                path = peruLandPath,
                color = BrandBlue.copy(alpha = 0.2f),
                style = Stroke(width = 4f)
            )

            // 2. Plot seismic pins & waves
            alerts.forEach { alert ->
                // Map coordinates from Peru Lat/Lng to local Canvas width/height
                // Lat: -3 (North) to -18 (South). Lng: -81 (West) to -68 (East).
                val normX = (alert.longitud - (-81f)) / (-68f - (-81f))
                val normY = (alert.latitud - (-3f)) / (-18f - (-3f))

                val markerX = width * (0.15f + normX * 0.7f)
                val markerY = height * (0.05f + normY * 0.8f)

                val isSelected = selectedAlertByClick?.id == alert.id
                val color = when {
                    alert.magnitud < 4.5 -> AlertYellow
                    alert.magnitud in 4.5..6.0 -> AlertOrange
                    else -> AlertRed
                }

                // If selected, draw animated concentric waves spreading out
                if (isSelected) {
                    drawCircle(
                        color = color.copy(alpha = waveAlpha1),
                        radius = 80.dp.toPx() * waveScale1,
                        center = Offset(markerX, markerY),
                        style = Stroke(width = 3.dp.toPx())
                    )
                    drawCircle(
                        color = color.copy(alpha = waveAlpha1 * 0.5f),
                        radius = 140.dp.toPx() * waveScale1,
                        center = Offset(markerX, markerY),
                        style = Stroke(width = 1.5.dp.toPx())
                    )
                }

                // Draw outer glow
                drawCircle(
                    color = if (isSelected) color.copy(alpha = 0.3f) else color.copy(alpha = 0.15f),
                    radius = if (isSelected) 24.dp.toPx() else 14.dp.toPx(),
                    center = Offset(markerX, markerY)
                )

                // Draw solid center dot
                drawCircle(
                    color = color,
                    radius = if (isSelected) 8.dp.toPx() else 5.dp.toPx(),
                    center = Offset(markerX, markerY)
                )
            }
        }

        // Invisible overlays mapping touch zones to sismos
        val density = androidx.compose.ui.platform.LocalDensity.current
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val width = constraints.maxWidth.toFloat()
            val height = constraints.maxHeight.toFloat()
            
            alerts.forEach { alert ->
                val normX = (alert.longitud - (-81f)) / (-68f - (-81f))
                val normY = (alert.latitud - (-3f)) / (-18f - (-3f))

                val markerX = width * (0.15f + normX * 0.7f)
                val markerY = height * (0.05f + normY * 0.8f)

                val xDp = with(density) { markerX.toDp() - 24.dp }
                val yDp = with(density) { markerY.toDp() - 24.dp }

                // Hover box for tapping
                Box(
                    modifier = Modifier
                        .offset(x = xDp, y = yDp)
                        .size(48.dp)
                        .clip(CircleShape)
                        .clickable { selectedAlertByClick = alert }
                        .testTag("map_marker_${alert.id}")
                )
            }
        }

        // Top notification text on Map
        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(16.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(Color.White.copy(alpha = 0.9f))
                .padding(horizontal = 14.dp, vertical = 8.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Place, contentDescription = null, tint = AlertRed, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Mapa de Sismos en Perú (Interactiva)",
                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold, color = TextDark)
                )
            }
        }

        // Floating selected alert details card at the bottom
        selectedAlertByClick?.let { alert ->
            val magColor = when {
                alert.magnitud < 4.5 -> AlertYellow
                alert.magnitud in 4.5..6.0 -> AlertOrange
                else -> AlertRed
            }

            Card(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(16.dp)
                    .fillMaxWidth()
                    .shadow(8.dp, RoundedCornerShape(20.dp))
                    .testTag("map_detail_card"),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Magnitude bubble
                        Box(
                            modifier = Modifier
                                .size(50.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(magColor),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = String.format(Locale.US, "%.1f", alert.magnitud),
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            )
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = alert.ubicacion,
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = TextDark
                                )
                            )
                            Text(
                                text = "${alert.fecha} • ${alert.hora} • Prof: ${alert.profundidadKm}km",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    color = TextSecondary
                                )
                            )
                        }

                        // Close button
                        IconButton(onClick = { selectedAlertByClick = null }) {
                            Icon(Icons.Default.Close, contentDescription = "Cerrar", tint = TextSecondary)
                        }
                    }
                    
                    if (alert.estado == "Reporte ciudadano" && alert.comentario.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(BrandBlue.copy(alpha = 0.05f))
                                .padding(8.dp)
                        ) {
                            Text(
                                text = "Reporte ciudadano: \"${alert.comentario}\"",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    color = TextDark,
                                    fontStyle = androidx.compose.ui.text.font.FontStyle.Italic
                                )
                            )
                        }
                    }
                }
            }
        }
    }
}
