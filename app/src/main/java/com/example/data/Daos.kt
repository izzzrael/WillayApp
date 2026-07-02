package com.example.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface ReporteDao {
    @Query("SELECT * FROM reportes_sismo ORDER BY timestamp DESC")
    fun getAllReportesFlow(): Flow<List<ReporteSismo>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReporte(reporte: ReporteSismo)

    @Query("SELECT COUNT(*) FROM reportes_sismo")
    fun getCountFlow(): Flow<Int>
}

@Dao
interface ContactoDao {
    @Query("SELECT * FROM contactos_emergencia ORDER BY id ASC")
    fun getAllContactosFlow(): Flow<List<ContactoEmergencia>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertContacto(contacto: ContactoEmergencia)

    @Delete
    suspend fun deleteContacto(contacto: ContactoEmergencia)
}
