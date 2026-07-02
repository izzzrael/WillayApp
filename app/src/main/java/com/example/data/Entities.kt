package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "reportes_sismo")
data class ReporteSismo(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val intensidad: String, // Leve, Moderado, Fuerte
    val ubicacion: String,   // Departamento en el Perú
    val comentario: String,  // Detalle adicional
    val tieneAudio: Boolean = false,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "contactos_emergencia")
data class ContactoEmergencia(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val nombre: String,
    val numero: String,
    val relacion: String // Familia, Amigo, etc.
)
