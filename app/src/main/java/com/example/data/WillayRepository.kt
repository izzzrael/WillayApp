package com.example.data

import kotlinx.coroutines.flow.Flow

class WillayRepository(
    private val reporteDao: ReporteDao,
    private val contactoDao: ContactoDao
) {
    val allReportes: Flow<List<ReporteSismo>> = reporteDao.getAllReportesFlow()
    val allContactos: Flow<List<ContactoEmergencia>> = contactoDao.getAllContactosFlow()
    val reportesCount: Flow<Int> = reporteDao.getCountFlow()

    suspend fun insertReporte(reporte: ReporteSismo) {
        reporteDao.insertReporte(reporte)
    }

    suspend fun insertContacto(contacto: ContactoEmergencia) {
        contactoDao.insertContacto(contacto)
    }

    suspend fun deleteContacto(contacto: ContactoEmergencia) {
        contactoDao.deleteContacto(contacto)
    }
}
