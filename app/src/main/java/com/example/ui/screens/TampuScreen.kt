package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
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
import com.example.ui.theme.*
import com.example.viewmodel.TampuProduct
import com.example.viewmodel.WillayViewModel
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TampuScreen(
    viewModel: WillayViewModel
) {
    val cart by viewModel.cartItems.collectAsState()
    val activePlan by viewModel.userPlan.collectAsState()
    
    // Sub-tab: 0 -> Tienda Tampu, 1 -> Planes de Suscripción
    var selectedSection by remember { mutableIntStateOf(0) }
    
    // Dialog states
    var showCartDialog by remember { mutableStateOf(false) }
    var showCheckoutSuccess by remember { mutableStateOf(false) }
    var showPlanUpgradeSuccess by remember { mutableStateOf<String?>(null) } // Plan name

    // Helper to calculate total cart items
    val cartCount = cart.values.sum()
    
    // Calculate total price of cart
    val cartTotal = cart.entries.sumOf { (productId, qty) ->
        val product = viewModel.products.find { it.id == productId }
        (product?.precio ?: 0.0) * qty
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BgLight)
            .testTag("tampu_pantalla")
    ) {
        // Tampu Top Bar
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White)
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Tampu",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold,
                            color = BrandBlue
                        )
                    )
                    Text(
                        text = "Abastecimiento sismológico de emergencia",
                        style = MaterialTheme.typography.labelSmall.copy(color = TextSecondary)
                    )
                }
                
                // Cart Icon with badge
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(BrandBlue.copy(alpha = 0.08f))
                        .clickable { showCartDialog = true }
                        .testTag("open_cart_btn"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.ShoppingCart, contentDescription = "Carrito", tint = BrandBlue)
                    if (cartCount > 0) {
                        Box(
                            modifier = Modifier
                                .size(18.dp)
                                .align(Alignment.TopEnd)
                                .clip(CircleShape)
                                .background(AlertRed),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = cartCount.toString(),
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            )
                        }
                    }
                }
            }
        }

        // Section Selectors: Tienda vs Planes
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White)
                .padding(bottom = 4.dp),
            horizontalArrangement = Arrangement.SpaceAround
        ) {
            listOf("Suministros Tampu", "Planes de Alerta").forEachIndexed { index, title ->
                val isSelected = selectedSection == index
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clickable { selectedSection = index }
                        .padding(vertical = 12.dp)
                        .testTag("tampu_tab_$index"),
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

        // Screen Content
        Box(modifier = Modifier.weight(1f)) {
            if (selectedSection == 0) {
                // TIENDA TAMPU: LazyColumn listing items
                LazyColumn(
                    modifier = Modifier.fillMaxSize().testTag("tampu_tienda_scroll"),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = BrandBlue.copy(alpha = 0.05f))
                        ) {
                            Row(
                                modifier = Modifier.padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Default.Storefront, contentDescription = null, tint = BrandBlue, modifier = Modifier.size(36.dp))
                                Spacer(modifier = Modifier.width(16.dp))
                                Column {
                                    Text("Tienda de Supervivencia", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold, color = TextDark))
                                    Text("Prepara tu mochila salvavidas para sismos mayores de 7 grados en el Perú.", style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary))
                                }
                            }
                        }
                    }

                    items(viewModel.products) { product ->
                        val qtyInCart = cart[product.id] ?: 0
                        Card(
                            modifier = Modifier.fillMaxWidth().testTag("product_card_${product.id}"),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White)
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                // Product Icon graphic Representation
                                Box(
                                    modifier = Modifier
                                        .size(60.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(BgLight),
                                    contentAlignment = Alignment.Center
                                ) {
                                    val (icon, color) = getProductIconAndColor(product.iconKey)
                                    Icon(
                                        imageVector = icon,
                                        contentDescription = product.nombre,
                                        tint = color,
                                        modifier = Modifier.size(32.dp)
                                    )
                                }

                                Spacer(modifier = Modifier.width(16.dp))

                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = product.nombre,
                                        style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold, color = TextDark)
                                    )
                                    Text(
                                        text = product.descripcion,
                                        style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary),
                                        maxLines = 2
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = String.format(Locale.US, "S/ %.2f", product.precio),
                                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Black, color = BrandBlue)
                                    )
                                }

                                Spacer(modifier = Modifier.width(8.dp))

                                // Add/Quantity actions
                                if (qtyInCart == 0) {
                                    Button(
                                        onClick = { viewModel.addProductToCart(product.id) },
                                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = BrandBlue),
                                        shape = RoundedCornerShape(8.dp),
                                        modifier = Modifier.testTag("add_product_${product.id}")
                                    ) {
                                        Text("Agregar", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = Color.White)
                                    }
                                } else {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        IconButton(
                                            onClick = { viewModel.removeProductFromCart(product.id) },
                                            colors = IconButtonDefaults.iconButtonColors(containerColor = BgLight),
                                            modifier = Modifier.size(28.dp).testTag("sub_product_${product.id}")
                                        ) {
                                            Icon(Icons.Default.Remove, contentDescription = null, tint = TextDark, modifier = Modifier.size(14.dp))
                                        }
                                        
                                        Text(qtyInCart.toString(), style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold, color = TextDark))
                                        
                                        IconButton(
                                            onClick = { viewModel.addProductToCart(product.id) },
                                            colors = IconButtonDefaults.iconButtonColors(containerColor = BrandBlue),
                                            modifier = Modifier.size(28.dp).testTag("plus_product_${product.id}")
                                        ) {
                                            Icon(Icons.Default.Add, contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp))
                                        }
                                    }
                                }
                            }
                        }
                    }
                    
                    item {
                        Spacer(modifier = Modifier.height(50.dp))
                    }
                }
            } else {
                // PLANES DE SUSCRIPCIÓN: 3 Plans
                LazyColumn(
                    modifier = Modifier.fillMaxSize().testTag("tampu_planes_scroll"),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Plan 1: BÁSICO
                    item {
                        PlanCard(
                            title = "Plan Básico",
                            price = "Gratis",
                            description = "Ideal para prevención y ciudadanos en general.",
                            features = listOf(
                                "Alertas sísmicas inmediatas de tu zona",
                                "Recomendaciones básicas de evacuación",
                                "Registro de 1 contacto de emergencia"
                            ),
                            isActive = activePlan == "Básico",
                            onSelect = {
                                viewModel.selectPlan("Básico", 0.0)
                                showPlanUpgradeSuccess = "Básico"
                            },
                            badgeText = "Vigente",
                            accentColor = TextSecondary,
                            testTag = "plan_basico_card"
                        )
                    }

                    // Plan 2: PREMIUM
                    item {
                        PlanCard(
                            title = "Plan Premium",
                            price = "S/ 9.90 / mes",
                            description = "Alertas hiperdetalladas e historial avanzado.",
                            features = listOf(
                                "Alertas sísmicas inmediatas priorizadas con sonido especial",
                                "Historial completo de sismos con filtros avanzados",
                                "15% de descuento en todos los productos Tampu",
                                "Contactos ilimitados y SOS satelital simulado",
                                "Acceso prioritario a stock de emergencia en almacén Tampu"
                            ),
                            isActive = activePlan == "Premium",
                            onSelect = {
                                viewModel.selectPlan("Premium", 9.90)
                                showPlanUpgradeSuccess = "Premium"
                            },
                            badgeText = "Recomendado",
                            accentColor = BrandBlue,
                            testTag = "plan_premium_card"
                        )
                    }

                    // Plan 3: ULTRA PREMIUM
                    item {
                        PlanCard(
                            title = "Plan Ultra Premium",
                            price = "S/ 29.90 / mes",
                            description = "Para constructoras, empresas y seguridad comercial.",
                            features = listOf(
                                "Alertas de sismos con análisis técnicos instantáneos",
                                "Mapas de calor de zonas afectadas descargables",
                                "Recomendaciones especializadas para obras civiles",
                                "Soporte de comunicación técnica directa",
                                "30% de descuento en compras corporativas Tampu"
                            ),
                            isActive = activePlan == "Ultra Premium",
                            onSelect = {
                                viewModel.selectPlan("Ultra Premium", 29.90)
                                showPlanUpgradeSuccess = "Ultra Premium"
                            },
                            badgeText = "Corporativo",
                            accentColor = AlertOrange,
                            testTag = "plan_ultra_card"
                        )
                    }
                    
                    item {
                        Spacer(modifier = Modifier.height(40.dp))
                    }
                }
            }
        }
    }

    // Cart Details Dialog
    if (showCartDialog) {
        Dialog(onDismissRequest = { showCartDialog = false }) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp)
                    .testTag("cart_dialog_content"),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Carrito Tampu", style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold, color = TextDark))
                        IconButton(onClick = { showCartDialog = false }) {
                            Icon(Icons.Default.Close, contentDescription = "Cerrar", tint = TextSecondary)
                        }
                    }
                    
                    Spacer(modifier = Modifier.height(12.dp))

                    if (cart.isEmpty()) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 32.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(Icons.Default.RemoveShoppingCart, contentDescription = null, tint = TextSecondary.copy(alpha = 0.4f), modifier = Modifier.size(48.dp))
                            Spacer(modifier = Modifier.height(12.dp))
                            Text("Tu carrito está vacío", style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold, color = TextSecondary))
                        }
                    } else {
                        // List items in cart
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(max = 240.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(cart.entries.toList(), key = { it.key }) { (pid, qty) ->
                                val product = viewModel.products.find { it.id == pid }
                                if (product != null) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(BgLight)
                                            .padding(8.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(product.nombre, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold, color = TextDark))
                                            Text(
                                                text = String.format(Locale.US, "%d x S/ %.2f", qty, product.precio),
                                                style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary)
                                            )
                                        }
                                        
                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                            IconButton(
                                                onClick = { viewModel.removeProductFromCart(pid) },
                                                colors = IconButtonDefaults.iconButtonColors(containerColor = Color.White),
                                                modifier = Modifier.size(24.dp)
                                            ) {
                                                Icon(Icons.Default.Remove, contentDescription = null, modifier = Modifier.size(12.dp))
                                            }
                                            Text(qty.toString(), style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold, color = TextDark))
                                            IconButton(
                                                onClick = { viewModel.addProductToCart(pid) },
                                                colors = IconButtonDefaults.iconButtonColors(containerColor = BrandBlue),
                                                modifier = Modifier.size(24.dp)
                                            ) {
                                                Icon(Icons.Default.Add, contentDescription = null, tint = Color.White, modifier = Modifier.size(12.dp))
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))
                        
                        Divider(color = BgLight, thickness = 1.dp)
                        
                        Spacer(modifier = Modifier.height(12.dp))
                        
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Total:", style = MaterialTheme.typography.bodyLarge.copy(color = TextSecondary))
                            Text(
                                text = String.format(Locale.US, "S/ %.2f", cartTotal),
                                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Black, color = BrandBlue)
                            )
                        }
                        
                        Spacer(modifier = Modifier.height(20.dp))
                        
                        Button(
                            onClick = {
                                viewModel.checkoutCart()
                                showCartDialog = false
                                showCheckoutSuccess = true
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("checkout_confirm_btn"),
                            colors = ButtonDefaults.buttonColors(containerColor = BrandBlue),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("Confirmar Compra", color = Color.White)
                        }
                    }
                }
            }
        }
    }

    // Checkout Success Dialogue
    if (showCheckoutSuccess) {
        Dialog(onDismissRequest = { showCheckoutSuccess = false }) {
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                modifier = Modifier.testTag("checkout_success_dialog")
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
                        text = "¡Compra Exitosa!",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold, color = TextDark)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Tus suministros de emergencia Tampu han sido reservados con éxito. \nSe ha emitido una boleta electrónica y se ha coordinado la entrega de auxilio. Esta venta se ha registrado en el Panel de Administración local.",
                        style = MaterialTheme.typography.bodyMedium.copy(color = TextSecondary),
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(20.dp))
                    Button(
                        onClick = { showCheckoutSuccess = false },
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

    // Plan Upgrade Success dialog
    showPlanUpgradeSuccess?.let { planName ->
        Dialog(onDismissRequest = { showPlanUpgradeSuccess = null }) {
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                modifier = Modifier.testTag("upgrade_success_dialog")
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
                            .background(BrandBlue.copy(alpha = 0.12f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.Verified, contentDescription = null, tint = BrandBlue, modifier = Modifier.size(32.dp))
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "¡Plan Actualizado!",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold, color = TextDark)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Ahora tu plan activo es: $planName.\nSe han habilitado tus beneficios en la tienda Tampu y las configuraciones de alertas avanzadas. Se incrementaron los ingresos en el Panel de Administración.",
                        style = MaterialTheme.typography.bodyMedium.copy(color = TextSecondary),
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(20.dp))
                    Button(
                        onClick = { showPlanUpgradeSuccess = null },
                        colors = ButtonDefaults.buttonColors(containerColor = BrandBlue),
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Excelente", color = Color.White)
                    }
                }
            }
        }
    }
}

@Composable
fun PlanCard(
    title: String,
    price: String,
    description: String,
    features: List<String>,
    isActive: Boolean,
    onSelect: () -> Unit,
    badgeText: String,
    accentColor: Color,
    testTag: String
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag(testTag),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = if (isActive) androidx.compose.foundation.BorderStroke(2.dp, accentColor) else null,
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold, color = TextDark)
                )
                
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(accentColor.copy(alpha = 0.1f))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = badgeText,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, color = accentColor)
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = price,
                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Black, color = accentColor)
            )

            Text(
                text = description,
                style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary),
                modifier = Modifier.padding(vertical = 4.dp)
            )

            Spacer(modifier = Modifier.height(14.dp))
            
            Divider(color = BgLight, thickness = 1.dp)
            
            Spacer(modifier = Modifier.height(12.dp))

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                features.forEach { feature ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = null,
                            tint = Color(0xFF10B981),
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = feature,
                            style = MaterialTheme.typography.bodyMedium.copy(color = TextSecondary)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            Button(
                onClick = onSelect,
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isActive) Color(0xFF10B981) else BrandBlue,
                    disabledContainerColor = Color(0xFF10B981)
                ),
                enabled = !isActive,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            ) {
                if (isActive) {
                    Icon(Icons.Default.Done, contentDescription = null, tint = Color.White)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Plan Activo", color = Color.White, fontWeight = FontWeight.Bold)
                } else {
                    Text("Adquirir Plan", color = Color.White, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

private fun getProductIconAndColor(key: String): Pair<androidx.compose.ui.graphics.vector.ImageVector, Color> {
    return when (key) {
        "mochila" -> Pair(Icons.Default.BusinessCenter, BrandBlue)
        "botiquin" -> Pair(Icons.Default.MedicalServices, AlertRed)
        "linterna" -> Pair(Icons.Default.FlashlightOn, AlertYellow)
        "radio" -> Pair(Icons.Default.Radio, AlertOrange)
        "agua" -> Pair(Icons.Default.LocalDrink, BrandBlueLight)
        "comida" -> Pair(Icons.Default.Fastfood, AlertYellow)
        "bateria" -> Pair(Icons.Default.BatteryChargingFull, Color(0xFF10B981))
        "silbato" -> Pair(Icons.Default.Campaign, AlertRed)
        else -> Pair(Icons.Default.Storefront, BrandBlue)
    }
}
