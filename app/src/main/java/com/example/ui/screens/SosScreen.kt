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
import androidx.compose.ui.window.Dialog
import com.example.data.ContactoEmergencia
import com.example.ui.theme.*
import com.example.viewmodel.WillayViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SosScreen(
    viewModel: WillayViewModel
) {
    val contactos by viewModel.dbContactos.collectAsState(initial = emptyList())
    
    val scope = rememberCoroutineScope()
    
    // UI Local State
    var showAddContactDialog by remember { mutableStateOf(false) }
    var isSharingLocation by remember { mutableStateOf(false) }
    var showLocationSuccessAlert by remember { mutableStateOf(false) }
    var isSendingAudioMsg by remember { mutableStateOf(false) }
    var audioSecondsLeft by remember { mutableIntStateOf(5) }
    
    // Call simulation state
    var showCallDialogFor by remember { mutableStateOf<Pair<String, String>?>(null) } // Name, Number

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(BgLight)
            .testTag("sos_pantalla"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // SOS Top Header Card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = AlertRed)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.2f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.HealthAndSafety,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(36.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "SOS de Emergencia",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Acciones inmediatas y números de rescate en el Perú.",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            color = Color.White.copy(alpha = 0.9f)
                        ),
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )
                }
            }
        }

        // Direct Actions Grid
        item {
            Text(
                text = "Acciones Rápidas",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = TextDark)
            )
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Share Location Button
                Card(
                    modifier = Modifier
                        .weight(1f)
                        .clickable {
                            if (!isSharingLocation) {
                                isSharingLocation = true
                                scope.launch {
                                    delay(2000)
                                    isSharingLocation = false
                                    showLocationSuccessAlert = true
                                }
                            }
                        }
                        .testTag("action_compartir_ubicacion"),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White)
                ) {
                    Column(
                        modifier = Modifier
                            .padding(16.dp)
                            .fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(BrandBlue.copy(alpha = 0.1f)),
                            contentAlignment = Alignment.Center
                        ) {
                            if (isSharingLocation) {
                                CircularProgressIndicator(modifier = Modifier.size(24.dp), strokeWidth = 2.dp, color = BrandBlue)
                            } else {
                                Icon(Icons.Default.ShareLocation, contentDescription = null, tint = BrandBlue)
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Compartir ubicación",
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold, color = TextDark),
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                        )
                        Text(
                            text = if (isSharingLocation) "Obteniendo GPS..." else "Enviar coordenadas",
                            style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary),
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                        )
                    }
                }

                // Send emergency voice message
                Card(
                    modifier = Modifier
                        .weight(1f)
                        .clickable {
                            if (!isSendingAudioMsg) {
                                isSendingAudioMsg = true
                                audioSecondsLeft = 5
                                scope.launch {
                                    for (i in 5 downTo 1) {
                                        delay(1000)
                                        audioSecondsLeft = i - 1
                                    }
                                    isSendingAudioMsg = false
                                }
                            }
                        }
                        .testTag("action_enviar_audio"),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White)
                ) {
                    Column(
                        modifier = Modifier
                            .padding(16.dp)
                            .fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(AlertOrange.copy(alpha = 0.1f)),
                            contentAlignment = Alignment.Center
                        ) {
                            if (isSendingAudioMsg) {
                                Icon(Icons.Default.Mic, contentDescription = null, tint = AlertRed, modifier = Modifier.size(24.dp))
                            } else {
                                Icon(Icons.Default.RecordVoiceOver, contentDescription = null, tint = AlertOrange)
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Enviar audio SOS",
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold, color = TextDark),
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                        )
                        Text(
                            text = if (isSendingAudioMsg) "Grabando... ${audioSecondsLeft}s" else "Transmitir SOS",
                            style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary),
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                        )
                    }
                }
            }
        }

        // Direct emergency speed dials
        item {
            Text(
                text = "Líneas de Rescate Nacional",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = TextDark)
            )
        }

        // Bomberos, PNP, Ambulancia as row cards
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                listOf(
                    Triple("Bomberos Voluntarios", "116", Icons.Default.FireTruck),
                    Triple("Policía Nacional (PNP)", "105", Icons.Default.LocalPolice),
                    Triple("Servicio Ambulancia (SAMU)", "106", Icons.Default.MedicalServices)
                ).forEach { (name, num, icon) ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { showCallDialogFor = Pair(name, num) }
                            .testTag("sos_dial_$num"),
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White)
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(AlertRed.copy(alpha = 0.1f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(icon, contentDescription = null, tint = AlertRed)
                            }
                            Spacer(modifier = Modifier.width(16.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(name, style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold, color = TextDark))
                                Text("Llamar de forma gratuita al $num", style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary))
                            }
                            Icon(Icons.Default.Call, contentDescription = "Llamar", tint = Color(0xFF10B981))
                        }
                    }
                }
            }
        }

        // Custom emergency contacts section
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Contactos de Emergencia",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = TextDark)
                )
                
                IconButton(
                    onClick = { showAddContactDialog = true },
                    colors = IconButtonDefaults.iconButtonColors(containerColor = BrandBlue, contentColor = Color.White),
                    modifier = Modifier
                        .size(36.dp)
                        .testTag("add_contact_btn")
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Añadir contacto", modifier = Modifier.size(18.dp))
                }
            }
        }

        // Custom contacts list
        if (contactos.isEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White)
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(Icons.Default.PeopleOutline, contentDescription = null, tint = TextSecondary.copy(alpha = 0.4f), modifier = Modifier.size(40.dp))
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("No tienes contactos personalizados", style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold, color = TextSecondary))
                        Text("Añade contactos de confianza para alertarlos rápido.", style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary), textAlign = androidx.compose.ui.text.style.TextAlign.Center)
                    }
                }
            }
        } else {
            items(contactos, key = { it.id }) { contacto ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("contact_card_${contacto.id}"),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White)
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(BrandBlue.copy(alpha = 0.08f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = contacto.nombre.take(1).uppercase(),
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = BrandBlue)
                            )
                        }
                        
                        Spacer(modifier = Modifier.width(16.dp))
                        
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(contacto.nombre, style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold, color = TextDark))
                                Spacer(modifier = Modifier.width(8.dp))
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(BrandBlue.copy(alpha = 0.1f))
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                ) {
                                    Text(contacto.relacion, style = MaterialTheme.typography.labelSmall.copy(color = BrandBlue, fontWeight = FontWeight.Bold))
                                }
                            }
                            Text("Celular: ${contacto.numero}", style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary))
                        }
                        
                        Row {
                            IconButton(onClick = { showCallDialogFor = Pair(contacto.nombre, contacto.numero) }) {
                                Icon(Icons.Default.Call, contentDescription = "Llamar", tint = Color(0xFF10B981))
                            }
                            
                            IconButton(
                                onClick = { viewModel.deleteEmergencyContact(contacto) },
                                modifier = Modifier.testTag("delete_contact_${contacto.id}")
                            ) {
                                Icon(Icons.Default.DeleteOutline, contentDescription = "Eliminar", tint = AlertRed)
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

    // Call Confirmation dialogue simulation
    showCallDialogFor?.let { (name, number) ->
        var dialing by remember { mutableStateOf(false) }
        
        Dialog(onDismissRequest = { showCallDialogFor = null }) {
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Column(
                    modifier = Modifier
                        .padding(24.dp)
                        .fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    if (!dialing) {
                        Box(
                            modifier = Modifier
                                .size(64.dp)
                                .clip(CircleShape)
                                .background(BrandBlue.copy(alpha = 0.1f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Phone,
                                contentDescription = null,
                                tint = BrandBlue,
                                modifier = Modifier.size(32.dp)
                            )
                        }
                        
                        Spacer(modifier = Modifier.height(16.dp))
                        
                        Text(
                            text = "¿Llamar a $name?",
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.Bold,
                                color = TextDark
                            )
                        )
                        
                        Text(
                            text = "Se iniciará una simulación de llamada al número de emergencia: $number",
                            style = MaterialTheme.typography.bodyMedium.copy(
                                color = TextSecondary
                            ),
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                            modifier = Modifier.padding(vertical = 8.dp)
                        )
                        
                        Spacer(modifier = Modifier.height(16.dp))
                        
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            OutlinedButton(
                                onClick = { showCallDialogFor = null },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text("Cancelar", color = TextSecondary)
                            }
                            Button(
                                onClick = { dialing = true },
                                modifier = Modifier.weight(1.2f),
                                colors = ButtonDefaults.buttonColors(containerColor = BrandBlue),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text("Llamar", color = Color.White)
                            }
                        }
                    } else {
                        // Dialing Animation Simulation
                        Box(
                            modifier = Modifier.height(150.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(72.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFF10B981)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Call,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(36.dp)
                                )
                            }
                        }
                        
                        Text(
                            text = "Llamando a $name...",
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold, color = TextDark)
                        )
                        Text(
                            text = number,
                            style = MaterialTheme.typography.bodyLarge.copy(color = TextSecondary, fontWeight = FontWeight.SemiBold)
                        )
                        
                        Spacer(modifier = Modifier.height(24.dp))
                        
                        Button(
                            onClick = { showCallDialogFor = null },
                            colors = ButtonDefaults.buttonColors(containerColor = AlertRed),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("Colgar", color = Color.White)
                        }
                    }
                }
            }
        }
    }

    // Add Contact Dialog
    if (showAddContactDialog) {
        var nombreInput by remember { mutableStateOf("") }
        var numeroInput by remember { mutableStateOf("") }
        var relacionInput by remember { mutableStateOf("Familia") }
        
        Dialog(onDismissRequest = { showAddContactDialog = false }) {
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                modifier = Modifier.testTag("add_contact_dialog")
            ) {
                Column(
                    modifier = Modifier
                        .padding(20.dp)
                        .fillMaxWidth()
                ) {
                    Text(
                        text = "Agregar Contacto",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold, color = TextDark)
                    )
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    // Name
                    OutlinedTextField(
                        value = nombreInput,
                        onValueChange = { nombreInput = it },
                        label = { Text("Nombre Completo") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("input_contact_nombre"),
                        shape = RoundedCornerShape(12.dp)
                    )
                    
                    Spacer(modifier = Modifier.height(12.dp))
                    
                    // Phone Number
                    OutlinedTextField(
                        value = numeroInput,
                        onValueChange = { numeroInput = it },
                        label = { Text("Número de Celular") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("input_contact_numero"),
                        shape = RoundedCornerShape(12.dp)
                    )
                    
                    Spacer(modifier = Modifier.height(12.dp))
                    
                    // Relation selector
                    Text("Relación / Tipo:", style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold, color = TextDark))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf("Familia", "Trabajo", "Vecino", "Amigo").forEach { type ->
                            val isSelected = relacionInput == type
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (isSelected) BrandBlue else BgLight)
                                    .clickable { relacionInput = type }
                                    .padding(vertical = 8.dp)
                                    .testTag("contact_relacion_$type"),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = type,
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                        color = if (isSelected) Color.White else TextSecondary
                                    )
                                )
                            }
                        }
                    }
                    
                    Spacer(modifier = Modifier.height(20.dp))
                    
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        OutlinedButton(
                            onClick = { showAddContactDialog = false },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("Cancelar", color = TextSecondary)
                        }
                        
                        Button(
                            onClick = {
                                if (nombreInput.isNotBlank() && numeroInput.isNotBlank()) {
                                    viewModel.addEmergencyContact(nombreInput, numeroInput, relacionInput)
                                    showAddContactDialog = false
                                }
                            },
                            modifier = Modifier
                                .weight(1.2f)
                                .testTag("save_contact_btn"),
                            colors = ButtonDefaults.buttonColors(containerColor = BrandBlue),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("Guardar", color = Color.White)
                        }
                    }
                }
            }
        }
    }

    // Location Sharing Success dialogue alert
    if (showLocationSuccessAlert) {
        Dialog(onDismissRequest = { showLocationSuccessAlert = false }) {
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                modifier = Modifier.testTag("location_success_dialog")
            ) {
                Column(
                    modifier = Modifier
                        .padding(24.dp)
                        .fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(60.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF10B981).copy(alpha = 0.12f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.Check, contentDescription = null, tint = Color(0xFF10B981), modifier = Modifier.size(32.dp))
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "Ubicación Compartida",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold, color = TextDark)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Coordenadas GPS obtenidas: \nLat: -12.0464, Lng: -77.0302 (Lima Centro)\n\nSe ha enviado un mensaje simulado con tu mapa satelital de emergencia a tus contactos agregados y a Defensa Civil.",
                        style = MaterialTheme.typography.bodyMedium.copy(color = TextSecondary),
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(20.dp))
                    Button(
                        onClick = { showLocationSuccessAlert = false },
                        colors = ButtonDefaults.buttonColors(containerColor = BrandBlue),
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Entendido", color = Color.White)
                    }
                }
            }
        }
    }
}
