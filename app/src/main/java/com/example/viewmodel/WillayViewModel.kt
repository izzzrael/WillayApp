package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.AppDatabase
import com.example.data.ContactoEmergencia
import com.example.data.ReporteSismo
import com.example.data.WillayRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// Data Class to represent both confirmed and citizen alerts
data class AlertaSismo(
    val id: String,
    val magnitud: Double,
    val hora: String,
    val fecha: String,
    val profundidadKm: Int,
    val ubicacion: String,
    val estado: String, // "Confirmado", "En revisión", "Reporte ciudadano"
    val esReporteCiudadano: Boolean = false,
    val comentario: String = "",
    val latitud: Float,  // For simulated map rendering (-18 to -3 in Peru)
    val longitud: Float // For simulated map rendering (-81 to -68 in Peru)
)

data class TampuProduct(
    val id: String,
    val nombre: String,
    val precio: Double,
    val iconKey: String, // "mochila", "botiquin", "linterna", "radio", "agua", "comida", "bateria", "silbato"
    val descripcion: String
)

class WillayViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: WillayRepository

    // Base flows from database
    val dbReportes: Flow<List<ReporteSismo>>
    val dbContactos: Flow<List<ContactoEmergencia>>
    val reportesCount: Flow<Int>

    init {
        val database = AppDatabase.getDatabase(application)
        repository = WillayRepository(database.reporteDao(), database.contactoDao())
        dbReportes = repository.allReportes
        dbContactos = repository.allContactos
        reportesCount = repository.reportesCount

        // Preload default emergency contacts if none exist
        viewModelScope.launch {
            dbContactos.first().let { currentList ->
                if (currentList.isEmpty()) {
                    repository.insertContacto(ContactoEmergencia(nombre = "Central de Bomberos", numero = "116", relacion = "Emergencia Nacional"))
                    repository.insertContacto(ContactoEmergencia(nombre = "Policía Nacional del Perú", numero = "105", relacion = "Seguridad Ciudadana"))
                    repository.insertContacto(ContactoEmergencia(nombre = "Ambulancia (SAMU)", numero = "106", relacion = "Salud"))
                    repository.insertContacto(ContactoEmergencia(nombre = "Defensa Civil (INDECI)", numero = "115", relacion = "Emergencia Nacional"))
                    repository.insertContacto(ContactoEmergencia(nombre = "Contacto Familiar de Prueba", numero = "987654321", relacion = "Familia"))
                }
            }
        }
    }

    // Interactive Preloaded Alerts (Static reference alerts for Peru)
    private val _preloadedAlerts = MutableStateFlow<List<AlertaSismo>>(
        listOf(
            AlertaSismo(
                id = "alert_1",
                magnitud = 6.2,
                hora = "04:32:10",
                fecha = "02 Jul 2026",
                profundidadKm = 45,
                ubicacion = "Ica, Perú",
                estado = "Confirmado",
                latitud = -14.07f,
                longitud = -75.73f
            ),
            AlertaSismo(
                id = "alert_2",
                magnitud = 4.8,
                hora = "23:15:44",
                fecha = "01 Jul 2026",
                profundidadKm = 30,
                ubicacion = "Ancón, Lima",
                estado = "Confirmado",
                latitud = -11.77f,
                longitud = -77.17f
            ),
            AlertaSismo(
                id = "alert_3",
                magnitud = 5.5,
                hora = "18:40:12",
                fecha = "30 Jun 2026",
                profundidadKm = 60,
                ubicacion = "Arequipa, Perú",
                estado = "Confirmado",
                latitud = -16.40f,
                longitud = -71.53f
            ),
            AlertaSismo(
                id = "alert_4",
                magnitud = 3.9,
                hora = "12:05:03",
                fecha = "29 Jun 2026",
                profundidadKm = 15,
                ubicacion = "Chala, Arequipa",
                estado = "En revisión",
                latitud = -15.86f,
                longitud = -74.24f
            ),
            AlertaSismo(
                id = "alert_5",
                magnitud = 6.8,
                hora = "01:22:15",
                fecha = "25 Jun 2026",
                profundidadKm = 28,
                ubicacion = "Yauca, Arequipa",
                estado = "Confirmado",
                latitud = -15.53f,
                longitud = -74.52f
            ),
            AlertaSismo(
                id = "alert_6",
                magnitud = 4.2,
                hora = "10:14:50",
                fecha = "22 Jun 2026",
                profundidadKm = 50,
                ubicacion = "Callao, Lima",
                estado = "Confirmado",
                latitud = -12.05f,
                longitud = -77.19f
            ),
            AlertaSismo(
                id = "alert_7",
                magnitud = 5.1,
                hora = "08:55:00",
                fecha = "18 Jun 2026",
                profundidadKm = 120,
                ubicacion = "Pucallpa, Ucayali",
                estado = "Confirmado",
                latitud = -8.38f,
                longitud = -74.55f
            )
        )
    )

    // Merge Room reports with preloaded alerts
    val combinedAlertsFlow: Flow<List<AlertaSismo>> = combine(
        _preloadedAlerts,
        dbReportes
    ) { preloaded, databaseReports ->
        // Convert databaseReports to AlertaSismo
        val mappedDbReports = databaseReports.map { dbReport ->
            val mappedMag = when (dbReport.intensidad) {
                "Leve" -> 3.6
                "Moderado" -> 5.1
                else -> 6.5
            }
            // Generate some plausible Peru coordinates based on department for rendering
            val coords = getCoordinatesForDepartment(dbReport.ubicacion)
            
            val sdfTime = SimpleDateFormat("HH:mm:ss", Locale.getDefault())
            val sdfDate = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
            val timeStr = sdfTime.format(Date(dbReport.timestamp))
            val dateStr = sdfDate.format(Date(dbReport.timestamp))

            AlertaSismo(
                id = "report_${dbReport.id}",
                magnitud = mappedMag,
                hora = timeStr,
                fecha = dateStr,
                profundidadKm = 20, // Default shallow for citizen reports
                ubicacion = dbReport.ubicacion + " (Reporte Ciudadano)",
                estado = "Reporte ciudadano",
                esReporteCiudadano = true,
                comentario = dbReport.comentario,
                latitud = coords.first,
                longitud = coords.second
            )
        }
        // Combined list
        mappedDbReports + preloaded
    }

    // Cart and purchasing state (for Tampu)
    private val _cartItems = MutableStateFlow<Map<String, Int>>(emptyMap()) // ProductID -> Quantity
    val cartItems: StateFlow<Map<String, Int>> = _cartItems.asStateFlow()

    // Products Catalog
    val products = listOf(
        TampuProduct("p1", "Mochila de emergencia", 120.00, "mochila", "Completa con agua, alimentos y botiquín."),
        TampuProduct("p2", "Botiquín de primeros auxilios", 45.00, "botiquin", "Vendas, alcohol, gasas y tijeras."),
        TampuProduct("p3", "Linterna recargable LED", 25.00, "linterna", "Batería solar y dinamo de mano."),
        TampuProduct("p4", "Radio solar & dinamo", 35.00, "radio", "Sintoniza AM/FM para alertas de defensa civil."),
        TampuProduct("p5", "Agua embotellada 2.5L", 5.00, "agua", "Agua purificada sellada de larga duración."),
        TampuProduct("p6", "Alimentos no perecibles pack", 15.00, "comida", "Galletas de avena, conservas de atún."),
        TampuProduct("p7", "Batería externa (Power bank)", 80.00, "bateria", "10,000 mAh de alta duración."),
        TampuProduct("p8", "Silbato de emergencia", 10.00, "silbato", "De alta frecuencia audible a 100m.")
    )

    // User subscription plan
    private val _userPlan = MutableStateFlow("Básico")
    val userPlan: StateFlow<String> = _userPlan.asStateFlow()

    // Simulated sales and metrics for admin panel
    private val _tampuSalesTotal = MutableStateFlow(1245.00)
    val tampuSalesTotal: StateFlow<Double> = _tampuSalesTotal.asStateFlow()

    private val _plansSalesTotal = MutableStateFlow(840.00)
    val plansSalesTotal: StateFlow<Double> = _plansSalesTotal.asStateFlow()

    private val _fakeReportsCount = MutableStateFlow(3)
    val fakeReportsCount: StateFlow<Int> = _fakeReportsCount.asStateFlow()

    private val _usersRegisteredCount = MutableStateFlow(428)
    val usersRegisteredCount: StateFlow<Int> = _usersRegisteredCount.asStateFlow()

    // Interactive operations
    fun addProductToCart(productId: String) {
        val current = _cartItems.value.toMutableMap()
        current[productId] = (current[productId] ?: 0) + 1
        _cartItems.value = current
    }

    fun removeProductFromCart(productId: String) {
        val current = _cartItems.value.toMutableMap()
        val count = current[productId] ?: 0
        if (count <= 1) {
            current.remove(productId)
        } else {
            current[productId] = count - 1
        }
        _cartItems.value = current
    }

    fun clearCart() {
        _cartItems.value = emptyMap()
    }

    fun checkoutCart() {
        // Calculate total
        var total = 0.0
        _cartItems.value.forEach { (pid, qty) ->
            val product = products.find { it.id == pid }
            if (product != null) {
                total += product.precio * qty
            }
        }
        if (total > 0.0) {
            _tampuSalesTotal.value += total
            clearCart()
        }
    }

    fun selectPlan(planName: String, price: Double) {
        _userPlan.value = planName
        if (price > 0.0) {
            _plansSalesTotal.value += price
        }
    }

    fun addCustomReport(intensidad: String, ubicacion: String, comentario: String, tieneAudio: Boolean) {
        viewModelScope.launch {
            val report = ReporteSismo(
                intensidad = intensidad,
                ubicacion = ubicacion,
                comentario = comentario,
                tieneAudio = tieneAudio
            )
            repository.insertReporte(report)
        }
    }

    fun markReportAsFake() {
        _fakeReportsCount.value += 1
    }

    fun addEmergencyContact(nombre: String, numero: String, relacion: String) {
        viewModelScope.launch {
            repository.insertContacto(ContactoEmergencia(nombre = nombre, numero = numero, relacion = relacion))
        }
    }

    fun deleteEmergencyContact(contacto: ContactoEmergencia) {
        viewModelScope.launch {
            repository.deleteContacto(contacto)
        }
    }

    private fun getCoordinatesForDepartment(dept: String): Pair<Float, Float> {
        return when (dept) {
            "Lima" -> Pair(-12.04f, -77.03f)
            "Ica" -> Pair(-14.06f, -75.72f)
            "Arequipa" -> Pair(-16.40f, -71.53f)
            "Cusco" -> Pair(-13.53f, -71.96f)
            "Loreto" -> Pair(-3.74f, -73.25f)
            "Piura" -> Pair(-5.19f, -80.63f)
            "La Libertad" -> Pair(-8.11f, -79.02f)
            "Ancash" -> Pair(-9.52f, -77.52f)
            "Tacna" -> Pair(-18.01f, -70.25f)
            "Puno" -> Pair(-15.84f, -70.02f)
            "Junín" -> Pair(-12.06f, -75.21f)
            "San Martín" -> Pair(-6.48f, -76.36f)
            else -> Pair(-9.19f, -75.01f) // Central Peru default
        }
    }
}

class WillayViewModelFactory(private val application: Application) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(WillayViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return WillayViewModel(application) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
