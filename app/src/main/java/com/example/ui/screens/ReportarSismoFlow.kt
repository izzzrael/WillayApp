package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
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
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.ui.theme.*
import com.example.viewmodel.WillayViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReportarSismoFlow(
    viewModel: WillayViewModel,
    onDismiss: () -> Unit,
    onSuccessReport: () -> Unit
) {
    var step by remember { mutableIntStateOf(1) } // 1: Modal 1, 2: Modal 2, 3: Formulario, 4: Exito
    
    // Form States
    var intensidad by remember { mutableStateOf("Leve") }
    var ubicacion by remember { mutableStateOf("Lima") }
    var comentario by remember { mutableStateOf("") }
    var isRecording by remember { mutableStateOf(false) }
    var audioRecorded by remember { mutableStateOf(false) }
    var recordingTimer by remember { mutableIntStateOf(0) }
    
    val scope = rememberCoroutineScope()
    
    val departamentos = listOf(
        "Lima", "Ica", "Arequipa", "Ancash", "Tacna", "Moquegua", "Piura", 
        "Cusco", "Loreto", "San Martín", "Cajamarca", "La Libertad", 
        "Lambayeque", "Junín", "Ayacucho", "Puno", "Ucayali"
    )
    
    var dropdownExpanded by remember { mutableStateOf(false) }

    when (step) {
        1 -> {
            // Primer Toque: ¿Sentiste un sismo?
            Dialog(onDismissRequest = onDismiss) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                        .testTag("reporte_confirmacion_1"),
                    shape = RoundedCornerShape(28.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(
                        modifier = Modifier
                            .padding(24.dp)
                            .fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .size(64.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(AlertOrange.copy(alpha = 0.1f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Warning,
                                contentDescription = "Advertencia",
                                tint = AlertOrange,
                                modifier = Modifier.size(36.dp)
                            )
                        }
                        
                        Spacer(modifier = Modifier.height(16.dp))
                        
                        Text(
                            text = "¿Sentiste un sismo?",
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.Bold,
                                color = TextDark
                            )
                        )
                        
                        Spacer(modifier = Modifier.height(12.dp))
                        
                        Text(
                            text = "Por favor, repórtalo para alertar a otros ciudadanos. Evita generar reportes falsos.",
                            style = MaterialTheme.typography.bodyMedium.copy(
                                color = TextSecondary
                            ),
                            modifier = Modifier.align(Alignment.CenterHorizontally),
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                        )
                        
                        Spacer(modifier = Modifier.height(24.dp))
                        
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            OutlinedButton(
                                onClick = onDismiss,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("reporte_cancelar_1"),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text("Cancelar", color = TextSecondary)
                            }
                            
                            Button(
                                onClick = { step = 2 },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("reporte_continuar_1"),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = BrandBlue)
                            ) {
                                Text("Continuar", color = Color.White)
                            }
                        }
                    }
                }
            }
        }
        2 -> {
            // Segundo Toque: Modal de Doble Confirmación
            Dialog(onDismissRequest = onDismiss) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                        .testTag("reporte_confirmacion_2"),
                    shape = RoundedCornerShape(28.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(
                        modifier = Modifier
                            .padding(24.dp)
                            .fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .size(64.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(AlertRed.copy(alpha = 0.1f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Report,
                                contentDescription = "Alerta Crítica",
                                tint = AlertRed,
                                modifier = Modifier.size(36.dp)
                            )
                        }
                        
                        Spacer(modifier = Modifier.height(16.dp))
                        
                        Text(
                            text = "¿Confirmas el sismo?",
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.Bold,
                                color = TextDark
                            )
                        )
                        
                        Spacer(modifier = Modifier.height(12.dp))
                        
                        Text(
                            text = "Confirma solo si realmente sentiste un sismo o necesitas ayuda inmediata en tu zona.",
                            style = MaterialTheme.typography.bodyMedium.copy(
                                color = TextSecondary
                            ),
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                        )
                        
                        Spacer(modifier = Modifier.height(24.dp))
                        
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            OutlinedButton(
                                onClick = onDismiss,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("reporte_cancelar_2"),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text("Cancelar", color = TextSecondary)
                            }
                            
                            Button(
                                onClick = { step = 3 },
                                modifier = Modifier
                                    .weight(1.2f)
                                    .height(48.dp)
                                    .testTag("reporte_confirmar_2"),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = AlertRed)
                            ) {
                                Text("Sí, confirmar", color = Color.White)
                            }
                        }
                    }
                }
            }
        }
        3 -> {
            // Formulario de Reporte
            Dialog(onDismissRequest = onDismiss) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp)
                        .testTag("reporte_formulario"),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(
                        modifier = Modifier
                            .padding(20.dp)
                            .fillMaxWidth()
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(
                                imageVector = Icons.Default.Campaign,
                                contentDescription = "Formulario",
                                tint = BrandBlue,
                                modifier = Modifier.size(28.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Reporte Ciudadano",
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = TextDark
                                )
                            )
                        }
                        
                        Spacer(modifier = Modifier.height(16.dp))
                        
                        // Intensidad
                        Text(
                            text = "Intensidad percibida",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold, color = TextDark)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf("Leve", "Moderado", "Fuerte").forEach { option ->
                                val isSelected = intensidad == option
                                val color = when (option) {
                                    "Leve" -> AlertYellow
                                    "Moderado" -> AlertOrange
                                    else -> AlertRed
                                }
                                
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(if (isSelected) color else color.copy(alpha = 0.08f))
                                        .clickable { intensidad = option }
                                        .padding(vertical = 10.dp)
                                        .testTag("intensidad_$option"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = option,
                                        style = MaterialTheme.typography.bodyMedium.copy(
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                            color = if (isSelected) Color.White else color
                                        )
                                    )
                                }
                            }
                        }
                        
                        Spacer(modifier = Modifier.height(16.dp))
                        
                        // Ubicación
                        Text(
                            text = "Departamento (Ubicación aprox.)",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold, color = TextDark)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        
                        ExposedDropdownMenuBox(
                            expanded = dropdownExpanded,
                            onExpandedChange = { dropdownExpanded = !dropdownExpanded }
                        ) {
                            OutlinedTextField(
                                value = ubicacion,
                                onValueChange = {},
                                readOnly = true,
                                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = dropdownExpanded) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .menuAnchor()
                                    .testTag("ubicacion_dropdown"),
                                shape = RoundedCornerShape(12.dp),
                                colors = TextFieldDefaults.colors(
                                    focusedContainerColor = Color.Transparent,
                                    unfocusedContainerColor = Color.Transparent
                                )
                            )
                            
                            ExposedDropdownMenu(
                                expanded = dropdownExpanded,
                                onDismissRequest = { dropdownExpanded = false }
                            ) {
                                departamentos.forEach { dept ->
                                    DropdownMenuItem(
                                        text = { Text(dept) },
                                        onClick = {
                                            ubicacion = dept
                                            dropdownExpanded = false
                                        },
                                        modifier = Modifier.testTag("departamento_$dept")
                                    )
                                }
                            }
                        }
                        
                        Spacer(modifier = Modifier.height(16.dp))
                        
                        // Comentario Opcional
                        Text(
                            text = "Comentario opcional",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold, color = TextDark)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedTextField(
                            value = comentario,
                            onValueChange = { comentario = it },
                            placeholder = { Text("Ej. El movimiento duró unos 10 segundos...", color = TextSecondary.copy(alpha = 0.6f)) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(80.dp)
                                .testTag("comentario_input"),
                            shape = RoundedCornerShape(12.dp),
                            keyboardOptions = KeyboardOptions.Default.copy(imeAction = ImeAction.Done),
                            colors = TextFieldDefaults.colors(
                                focusedContainerColor = Color.Transparent,
                                unfocusedContainerColor = Color.Transparent
                            )
                        )
                        
                        Spacer(modifier = Modifier.height(16.dp))
                        
                        // Enviar audio simulado
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(MaterialTheme.colorScheme.background)
                                .padding(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = if (audioRecorded) "Audio grabado ✓" else "Grabar reporte de voz",
                                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold, color = TextDark)
                                    )
                                    Text(
                                        text = if (isRecording) "Grabando... $recordingTimer s" else if (audioRecorded) "Audio de reporte simulado adjunto" else "Simula un reporte de voz explicativo",
                                        style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary)
                                    )
                                }
                                
                                IconButton(
                                    onClick = {
                                        if (!isRecording && !audioRecorded) {
                                            isRecording = true
                                            scope.launch {
                                                for (i in 1..3) {
                                                    delay(1000)
                                                    recordingTimer = i
                                                }
                                                isRecording = false
                                                audioRecorded = true
                                            }
                                        } else if (audioRecorded) {
                                            audioRecorded = false
                                            recordingTimer = 0
                                        }
                                    },
                                    colors = IconButtonDefaults.iconButtonColors(
                                        containerColor = if (isRecording) AlertRed else if (audioRecorded) BrandBlueLight else BrandBlue
                                    ),
                                    modifier = Modifier
                                        .size(44.dp)
                                        .testTag("audio_simulador_btn")
                                ) {
                                    Icon(
                                        imageVector = if (isRecording) Icons.Default.MicOff else if (audioRecorded) Icons.Default.Delete else Icons.Default.Mic,
                                        contentDescription = "Simular Audio",
                                        tint = Color.White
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
                                onClick = onDismiss,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("form_cancelar"),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text("Cancelar", color = TextSecondary)
                            }
                            
                            Button(
                                onClick = {
                                    viewModel.addCustomReport(intensidad, ubicacion, comentario, audioRecorded)
                                    step = 4
                                },
                                modifier = Modifier
                                    .weight(1.5f)
                                    .height(48.dp)
                                    .testTag("form_enviar"),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = BrandBlue)
                            ) {
                                Icon(Icons.Default.Send, contentDescription = null, tint = Color.White)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Enviar reporte", color = Color.White)
                            }
                        }
                    }
                }
            }
        }
        4 -> {
            // Exito
            Dialog(onDismissRequest = {
                onDismiss()
                onSuccessReport()
            }) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                        .testTag("reporte_exito"),
                    shape = RoundedCornerShape(28.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(
                        modifier = Modifier
                            .padding(24.dp)
                            .fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .size(64.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(Color(0xFF10B981).copy(alpha = 0.1f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = "Éxito",
                                tint = Color(0xFF10B981),
                                modifier = Modifier.size(36.dp)
                            )
                        }
                        
                        Spacer(modifier = Modifier.height(16.dp))
                        
                        Text(
                            text = "Reporte Enviado",
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.Bold,
                                color = TextDark
                            )
                        )
                        
                        Spacer(modifier = Modifier.height(12.dp))
                        
                        Text(
                            text = "Gracias por reportar. Tu reporte ha sido registrado de forma local en tu base de datos Room y se ha agregado al listado de alertas y al mapa interactivo.",
                            style = MaterialTheme.typography.bodyMedium.copy(
                                color = TextSecondary
                            ),
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                        )
                        
                        Spacer(modifier = Modifier.height(24.dp))
                        
                        Button(
                            onClick = {
                                onDismiss()
                                onSuccessReport()
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("exito_entendido_btn"),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = BrandBlue)
                        ) {
                            Text("Entendido", color = Color.White)
                        }
                    }
                }
            }
        }
    }
}
