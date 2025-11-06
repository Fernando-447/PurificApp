//package myProyects.purificapp
//
///*
//DESCRIPCIÓN:
//Aplicación móvil para entrega de garrafones de agua purificada
//con 10 pantallas funcionales, navegación completa y manejo de estado.
//*/
//
//import android.os.Bundle
//import androidx.activity.ComponentActivity
//import androidx.activity.compose.setContent
//import androidx.compose.foundation.layout.*
//import androidx.compose.foundation.lazy.LazyColumn
//import androidx.compose.foundation.lazy.items
//import androidx.compose.material3.*
//import androidx.compose.runtime.*
//import androidx.compose.ui.Alignment
//import androidx.compose.ui.Modifier
//import androidx.compose.ui.graphics.Color
//import androidx.compose.ui.text.TextStyle
//import androidx.compose.ui.text.font.FontFamily
//import androidx.compose.ui.text.font.FontWeight
//import androidx.compose.ui.text.input.PasswordVisualTransformation
//import androidx.compose.ui.unit.dp
//import androidx.compose.ui.unit.sp
//import androidx.navigation.NavController
//import androidx.navigation.compose.NavHost
//import androidx.navigation.compose.composable
//import androidx.navigation.compose.rememberNavController
//import androidx.compose.material.icons.Icons
//import androidx.compose.material.icons.filled.*
//import androidx.compose.material.icons.automirrored.filled.*
//import androidx.compose.foundation.isSystemInDarkTheme
//import android.app.Activity
//import android.os.Build
//import androidx.compose.runtime.SideEffect
//import androidx.compose.ui.graphics.toArgb
//import androidx.compose.ui.platform.LocalContext
//import androidx.compose.ui.platform.LocalView
//import androidx.compose.ui.tooling.preview.Preview
//import androidx.core.view.WindowCompat
//
//// MODELOS DE DATOS
//
///**
// * Data Classes - Clases para almacenar datos de la aplicación
// *
// * CONCEPTO: Clases optimizadas de Kotlin para representar datos
// * Generan automáticamente: equals(), hashCode(), toString(), copy()
// */
//
//// Modelo: Producto del catálogo
//data class Producto(
//    val id: Int,
//    val nombre: String,
//    val descripcion: String,
//    val precio: Double
//)
//
//// Modelo: Pedido (vista del proveedor)
//data class Pedido(
//    val id: String,
//    val cliente: String,
//    val cantidad: Int,
//    val total: Double,
//    val tiempo: String,
//    val estado: String
//)
//
//// Modelo: Pedido para entrega (vista del repartidor)
//data class PedidoEntrega(
//    val id: String,
//    val cliente: String,
//    val direccion: String,
//    val colonia: String,
//    val cantidad: Int
//)
//
//// Modelo: Pedido en historial (vista del cliente)
//data class PedidoHistorial(
//    val id: String,
//    val fecha: String,
//    val cantidad: Int,
//    val total: Double,
//    val estado: String
//)
//
//// TEMA Y COLORES
//
//
///**
// * Colores personalizados de PurificApp
// * Representan el agua y la pureza
// */
//
//private val PrimaryBlue = Color(0xFF667eea)
//private val SecondaryPurple = Color(0xFF764ba2)
//private val Purple80 = Color(0xFFD0BCFF)
//private val Pink80 = Color(0xFFEFB8C8)
//private val Pink40 = Color(0xFF7D5260)
//
//// Esquema de colores para tema oscuro
//private val DarkColorScheme = darkColorScheme(
//    primary = PrimaryBlue,
//    secondary = SecondaryPurple,
//    tertiary = Pink80
//)
//
//// Esquema de colores para tema claro
//private val LightColorScheme = lightColorScheme(
//    primary = PrimaryBlue,
//    secondary = SecondaryPurple,
//    tertiary = Pink40
//)
//
//// Tipografía de la aplicación
//private val AppTypography = Typography(
//    bodyLarge = TextStyle(
//        fontFamily = FontFamily.Default,
//        fontWeight = FontWeight.Normal,
//        fontSize = 16.sp,
//        lineHeight = 24.sp,
//        letterSpacing = 0.5.sp
//    ),
//    titleLarge = TextStyle(
//        fontFamily = FontFamily.Default,
//        fontWeight = FontWeight.Bold,
//        fontSize = 22.sp,
//        lineHeight = 28.sp,
//        letterSpacing = 0.sp
//    )
//)
//
///**
// * PurificAppTheme - Tema principal de la aplicación
// * Aplica colores, tipografía y estilos a toda la app
// */
//
//@Composable
//private fun PurificAppTheme(
//    darkTheme: Boolean = isSystemInDarkTheme(),
//    dynamicColor: Boolean = true,
//    content: @Composable () -> Unit
//) {
//    val colorScheme = when {
//        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
//            val context = LocalContext.current
//            if (darkTheme) dynamicDarkColorScheme(context)
//            else dynamicLightColorScheme(context)
//        }
//        darkTheme -> DarkColorScheme
//        else -> LightColorScheme
//    }
//
//    val view = LocalView.current
//    if (!view.isInEditMode) {
//        SideEffect {
//            val window = (view.context as Activity).window
//            window.statusBarColor = colorScheme.primary.toArgb()
//            WindowCompat.getInsetsController(window, view)
//                .isAppearanceLightStatusBars = darkTheme
//        }
//    }
//
//    MaterialTheme(
//        colorScheme = colorScheme,
//        typography = AppTypography,
//        content = content
//    )
//}
//
//// ACTIVITY PRINCIPAL
//
///**
// * MainActivity - Punto de entrada de la aplicación
// *
// * FUNCIÓN: Inicializa la app y configura el tema y navegación
// */
//
//class x : ComponentActivity() {
//    override fun onCreate(savedInstanceState: Bundle?) {
//        super.onCreate(savedInstanceState)
//        setContent {
//            PurificAppTheme {
//                // Superficie principal con color de fondo del tema
//                Surface(
//                    modifier = Modifier.fillMaxSize(),
//                    color = MaterialTheme.colorScheme.background
//                ) {
//                    PPurificAppNavigation()
//                }
//            }
//        }
//    }
//}
//
//// SISTEMA DE NAVEGACIÓN
//
///**
// * PurificAppNavigation - Configuración de navegación entre pantallas
// *
// * COMPONENTES:
// * - NavController: Controla el historial y transiciones
// * - NavHost: Contenedor que muestra la pantalla actual
// * - composable(): Define cada ruta
// *
// * NAVEGACIÓN:
// * - navController.navigate("ruta") -> Ir a pantalla
// * - navController.popBackStack() -> Regresar
// */
//
//@Preview
//@Composable
//private fun PPurificAppNavigation() {
//    // rememberNavController crea y mantiene el controlador de navegación
//    val navController = rememberNavController()
//
//    // NavHost define todas las rutas disponibles
//    NavHost(navController = navController, startDestination = "welcome") {
//        // Pantallas generales
//        composable("welcome") { WelcomeScreen(navController) }
//        composable("login") { LoginScreen(navController) }
//        composable("register") { RegisterScreen(navController) }
//
//        // Pantallas de cliente
//        composable("catalogo") { CatalogoScreen(navController) }
//        composable("pedido") { PedidoScreen(navController) }
//        composable("confirmacion") { ConfirmacionScreen(navController) }
//        composable("historial") { HistorialScreen(navController) }
//
//        // Pantallas de proveedor
//        composable("proveedor") { ProveedorScreen(navController) }
//        composable("gestion_productos") { GestionProductosScreen(navController) }
//
//        // Pantallas de repartidor
//        composable("repartidor") { RepartidorScreen(navController) }
//    }
//}
//
//// PANTALLA 1: WelcomeScreen - Pantalla de bienvenida
//
///**
// * WelcomeScreen - Primera pantalla de la aplicación
// *
// * ROL: Todos los usuarios
// * FUNCIÓN: Mostrar logo y opciones de ingreso
// *
// * COMPONENTES UI:
// * - Column: Organiza elementos verticalmente
// * - Icon: Logo de la app (gota de agua)
// * - Text: Título y subtítulo
// * - Button: Botón principal
// * - OutlinedButton: Botón secundario
// * - Spacer: Espacios entre elementos
// *
// * NAVEGACIÓN:
// * -> LoginScreen o RegisterScreen
// */
//
//@Composable
//private fun WelcomeScreen(navController: NavController) {
//    Column(
//        modifier = Modifier
//            .fillMaxSize()
//            .padding(32.dp),
//        horizontalAlignment = Alignment.CenterHorizontally,
//        verticalArrangement = Arrangement.Center
//    ) {
//        // Logo
//        Icon(
//            imageVector = Icons.Default.WaterDrop,
//            contentDescription = "Logo",
//            modifier = Modifier.size(120.dp),
//            tint = MaterialTheme.colorScheme.primary
//        )
//
//        Spacer(modifier = Modifier.height(24.dp))
//
//        // Título
//        Text(
//            text = "PurificApp",
//            fontSize = 36.sp,
//            fontWeight = FontWeight.Bold,
//            color = MaterialTheme.colorScheme.primary
//        )
//
//        // Subtítulo
//        Text(
//            text = "Agua purificada a tu puerta",
//            fontSize = 16.sp,
//            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
//        )
//
//        Spacer(modifier = Modifier.height(48.dp))
//
//        // Botón: Iniciar Sesión
//        // GESTIÓN DE EVENTOS: onClick ejecuta navegación
//        Button(
//            onClick = { navController.navigate("login") },
//            modifier = Modifier.fillMaxWidth().height(56.dp)
//        ) {
//            Text("Iniciar Sesión", fontSize = 18.sp)
//        }
//
//        Spacer(modifier = Modifier.height(16.dp))
//
//        // Botón: Registrarse
//        OutlinedButton(
//            onClick = { navController.navigate("register") },
//            modifier = Modifier.fillMaxWidth().height(56.dp)
//        ) {
//            Text("Registrarse", fontSize = 18.sp)
//        }
//    }
//}
//
//// PANTALLA 2: LoginScreen - Inicio de sesión
//
///**
// * LoginScreen - Pantalla de inicio de sesión
// *
// * ROL: Todos los usuarios
// * FUNCIÓN: Autenticar usuario con email y contraseña
// *
// * MANEJO DE ESTADO:
// * - var email by remember { mutableStateOf("") }
// *   * remember: Mantiene el valor entre recomposiciones
// *   * mutableStateOf: Crea estado observable
// *   * by: Delegado para acceso directo
// *
// * GESTIÓN DE EVENTOS:
// * - onValueChange: Se ejecuta al escribir
// * - onClick: Se ejecuta al tocar botón
// */
//
//@OptIn(ExperimentalMaterial3Api::class)
//@Composable
//private fun LoginScreen(navController: NavController) {
//    // MANEJO DE ESTADO: Estados reactivos para los campos
//    var email by remember { mutableStateOf("") }
//    var password by remember { mutableStateOf("") }
//
//    Scaffold(
//        topBar = {
//            TopAppBar(
//                title = { Text("Iniciar Sesión") },
//                navigationIcon = {
//                    IconButton(onClick = { navController.popBackStack() }) {
//                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Regresar")
//                    }
//                }
//            )
//        }
//    ) { padding ->
//        Column(
//            modifier = Modifier
//                .fillMaxSize()
//                .padding(padding)
//                .padding(24.dp),
//            horizontalAlignment = Alignment.CenterHorizontally,
//            verticalArrangement = Arrangement.Center
//        ) {
//            // Campo: Email
//            // GESTIÓN DE EVENTOS: onValueChange actualiza el estado
//            OutlinedTextField(
//                value = email,
//                onValueChange = { email = it },
//                label = { Text("Correo electrónico") },
//                modifier = Modifier.fillMaxWidth(),
//                singleLine = true
//            )
//
//            Spacer(modifier = Modifier.height(16.dp))
//
//            // Campo: Contraseña
//            OutlinedTextField(
//                value = password,
//                onValueChange = { password = it },
//                label = { Text("Contraseña") },
//                modifier = Modifier.fillMaxWidth(),
//                singleLine = true,
//                visualTransformation = PasswordVisualTransformation()
//            )
//
//            Spacer(modifier = Modifier.height(24.dp))
//
//            // Botón: Entrar
//            Button(
//                onClick = { navController.navigate("catalogo") },
//                modifier = Modifier.fillMaxWidth().height(56.dp)
//            ) {
//                Text("Entrar", fontSize = 18.sp)
//            }
//
//            Spacer(modifier = Modifier.height(16.dp))
//
//            // Link: Registro
//            TextButton(onClick = { navController.navigate("register") }) {
//                Text("¿No tienes cuenta? Regístrate")
//            }
//        }
//    }
//}
//
//// PANTALLA 3: RegisterScreen - Registro de usuario
//
///**
// * RegisterScreen - Registro de nuevos usuarios
// *
// * ROL: Cliente nuevo
// * FUNCIÓN: Capturar datos para crear cuenta
// *
// * MANEJO DE ESTADO:
// * Cada campo tiene su propio estado mutable
// */
//
//@OptIn(ExperimentalMaterial3Api::class)
//@Composable
//private fun RegisterScreen(navController: NavController) {
//    // Estados para cada campo del formulario
//    var nombre by remember { mutableStateOf("") }
//    var email by remember { mutableStateOf("") }
//    var telefono by remember { mutableStateOf("") }
//    var password by remember { mutableStateOf("") }
//    var confirmPassword by remember { mutableStateOf("") }
//
//    Scaffold(
//        topBar = {
//            TopAppBar(
//                title = { Text("Registro") },
//                navigationIcon = {
//                    IconButton(onClick = { navController.popBackStack() }) {
//                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Regresar")
//                    }
//                }
//            )
//        }
//    ) { padding ->
//        Column(
//            modifier = Modifier
//                .fillMaxSize()
//                .padding(padding)
//                .padding(24.dp),
//            horizontalAlignment = Alignment.CenterHorizontally
//        ) {
//            OutlinedTextField(
//                value = nombre,
//                onValueChange = { nombre = it },
//                label = { Text("Nombre completo") },
//                modifier = Modifier.fillMaxWidth()
//            )
//
//            Spacer(modifier = Modifier.height(12.dp))
//
//            OutlinedTextField(
//                value = email,
//                onValueChange = { email = it },
//                label = { Text("Correo electrónico") },
//                modifier = Modifier.fillMaxWidth()
//            )
//
//            Spacer(modifier = Modifier.height(12.dp))
//
//            OutlinedTextField(
//                value = telefono,
//                onValueChange = { telefono = it },
//                label = { Text("Teléfono") },
//                modifier = Modifier.fillMaxWidth()
//            )
//
//            Spacer(modifier = Modifier.height(12.dp))
//
//            OutlinedTextField(
//                value = password,
//                onValueChange = { password = it },
//                label = { Text("Contraseña") },
//                modifier = Modifier.fillMaxWidth(),
//                visualTransformation = PasswordVisualTransformation()
//            )
//
//            Spacer(modifier = Modifier.height(12.dp))
//
//            OutlinedTextField(
//                value = confirmPassword,
//                onValueChange = { confirmPassword = it },
//                label = { Text("Confirmar contraseña") },
//                modifier = Modifier.fillMaxWidth(),
//                visualTransformation = PasswordVisualTransformation()
//            )
//
//            Spacer(modifier = Modifier.height(24.dp))
//
//            Button(
//                onClick = { navController.navigate("catalogo") },
//                modifier = Modifier.fillMaxWidth().height(56.dp)
//            ) {
//                Text("Registrarse", fontSize = 18.sp)
//            }
//        }
//    }
//}
//
//// PANTALLA 4: CatalogoScreen - Catálogo de productos
//
//
///**
// * CatalogoScreen - Lista de productos disponibles
// *
// * ROL: Cliente
// * FUNCIÓN: Mostrar productos que se pueden solicitar
// *
// * COMPONENTES UI:
// * - LazyColumn: Lista eficiente (solo renderiza visibles)
// * - Card: Tarjeta para cada producto
// * - Icon: Iconos decorativos y funcionales
// *
// * MANEJO DE ESTADO:
// * - val productos = listOf(...): Lista inmutable
// */
//
//@OptIn(ExperimentalMaterial3Api::class)
//@Composable
//private fun CatalogoScreen(navController: NavController) {
//    // Datos temporales de productos
//    val productos = listOf(
//        Producto(1, "Garrafón 20L", "Agua purificada de calidad", 25.0),
//        Producto(2, "Paquete 2 Garrafones", "Ahorra con el paquete", 48.0),
//        Producto(3, "Paquete 4 Garrafones", "Mejor precio por unidad", 92.0),
//        Producto(4, "Garrafón + Botellón 10L", "Combo especial", 40.0)
//    )
//
//    Scaffold(
//        topBar = {
//            TopAppBar(
//                title = { Text("Catálogo de Productos") },
//                actions = {
//                    IconButton(onClick = { navController.navigate("historial") }) {
//                        Icon(Icons.Default.History, "Historial")
//                    }
//                    IconButton(onClick = { navController.navigate("welcome") }) {
//                        Icon(Icons.AutoMirrored.Filled.Logout, "Cerrar sesión")
//                    }
//                }
//            )
//        }
//    ) { padding ->
//        // LazyColumn: Lista vertical eficiente
//        LazyColumn(
//            modifier = Modifier
//                .fillMaxSize()
//                .padding(padding)
//                .padding(16.dp),
//            verticalArrangement = Arrangement.spacedBy(16.dp)
//        ) {
//            items(productos) { producto ->
//                ProductoCard(producto, navController)
//            }
//        }
//    }
//}
//
///**
// * ProductoCard - Componente reutilizable para mostrar producto
// *
// * CONCEPTO: Componente que encapsula lógica de presentación
// * Se puede usar en múltiples lugares
// */
//@Composable
//private fun ProductoCard(producto: Producto, navController: NavController) {
//    Card(
//        modifier = Modifier.fillMaxWidth(),
//        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
//    ) {
//        Column(modifier = Modifier.padding(16.dp)) {
//            Row(
//                modifier = Modifier.fillMaxWidth(),
//                horizontalArrangement = Arrangement.SpaceBetween,
//                verticalAlignment = Alignment.CenterVertically
//            ) {
//                Icon(
//                    imageVector = Icons.Default.WaterDrop,
//                    contentDescription = null,
//                    modifier = Modifier.size(48.dp),
//                    tint = MaterialTheme.colorScheme.primary
//                )
//
//                Column(modifier = Modifier.weight(1f).padding(horizontal = 16.dp)) {
//                    Text(
//                        text = producto.nombre,
//                        fontSize = 18.sp,
//                        fontWeight = FontWeight.Bold
//                    )
//                    Text(
//                        text = producto.descripcion,
//                        fontSize = 14.sp,
//                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
//                    )
//                }
//
//                Text(
//                    text = "$${producto.precio}",
//                    fontSize = 24.sp,
//                    fontWeight = FontWeight.Bold,
//                    color = MaterialTheme.colorScheme.primary
//                )
//            }
//
//            Spacer(modifier = Modifier.height(12.dp))
//
//            Button(
//                onClick = { navController.navigate("pedido") },
//                modifier = Modifier.fillMaxWidth()
//            ) {
//                Text("Hacer Pedido")
//            }
//        }
//    }
//}
//
//// PANTALLA 5: PedidoScreen - Formulario de pedido
//
///**
// * PedidoScreen - Formulario para crear pedido
// *
// * ROL: Cliente
// * FUNCIÓN: Capturar datos de entrega
// *
// * MANEJO DE ESTADO:
// * Cada campo del formulario mantiene su propio estado
// */
//@OptIn(ExperimentalMaterial3Api::class)
//@Composable
//private fun PedidoScreen(navController: NavController) {
//    var direccion by remember { mutableStateOf("") }
//    var colonia by remember { mutableStateOf("") }
//    var cantidad by remember { mutableStateOf("1") }
//    var referencias by remember { mutableStateOf("") }
//
//    Scaffold(
//        topBar = {
//            TopAppBar(
//                title = { Text("Nuevo Pedido") },
//                navigationIcon = {
//                    IconButton(onClick = { navController.popBackStack() }) {
//                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Regresar")
//                    }
//                }
//            )
//        }
//    ) { padding ->
//        Column(
//            modifier = Modifier
//                .fillMaxSize()
//                .padding(padding)
//                .padding(24.dp)
//        ) {
//            OutlinedTextField(
//                value = direccion,
//                onValueChange = { direccion = it },
//                label = { Text("Dirección de entrega") },
//                modifier = Modifier.fillMaxWidth(),
//                placeholder = { Text("Calle y número") }
//            )
//
//            Spacer(modifier = Modifier.height(16.dp))
//
//            OutlinedTextField(
//                value = colonia,
//                onValueChange = { colonia = it },
//                label = { Text("Colonia") },
//                modifier = Modifier.fillMaxWidth()
//            )
//
//            Spacer(modifier = Modifier.height(16.dp))
//
//            OutlinedTextField(
//                value = cantidad,
//                onValueChange = { cantidad = it },
//                label = { Text("Cantidad de garrafones") },
//                modifier = Modifier.fillMaxWidth()
//            )
//
//            Spacer(modifier = Modifier.height(16.dp))
//
//            OutlinedTextField(
//                value = referencias,
//                onValueChange = { referencias = it },
//                label = { Text("Referencias adicionales") },
//                modifier = Modifier.fillMaxWidth(),
//                minLines = 3,
//                placeholder = { Text("Color de casa, entre qué calles, etc.") }
//            )
//
//            Spacer(modifier = Modifier.height(24.dp))
//
//            Button(
//                onClick = { navController.navigate("confirmacion") },
//                modifier = Modifier.fillMaxWidth().height(56.dp)
//            ) {
//                Text("Confirmar Pedido", fontSize = 18.sp)
//            }
//        }
//    }
//}
//
//// PANTALLA 6: ConfirmacionScreen - Confirmación de pedido
//
//@OptIn(ExperimentalMaterial3Api::class)
//@Composable
//private fun ConfirmacionScreen(navController: NavController) {
//    Scaffold(
//        topBar = {
//            TopAppBar(title = { Text("Pedido Confirmado") })
//        }
//    ) { padding ->
//        Column(
//            modifier = Modifier
//                .fillMaxSize()
//                .padding(padding)
//                .padding(24.dp),
//            horizontalAlignment = Alignment.CenterHorizontally,
//            verticalArrangement = Arrangement.Center
//        ) {
//            Icon(
//                imageVector = Icons.Default.CheckCircle,
//                contentDescription = "Confirmado",
//                modifier = Modifier.size(100.dp),
//                tint = MaterialTheme.colorScheme.primary
//            )
//
//            Spacer(modifier = Modifier.height(24.dp))
//
//            Text(
//                text = "¡Pedido Confirmado!",
//                fontSize = 28.sp,
//                fontWeight = FontWeight.Bold
//            )
//
//            Spacer(modifier = Modifier.height(32.dp))
//
//            Card(
//                modifier = Modifier.fillMaxWidth(),
//                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
//            ) {
//                Column(modifier = Modifier.padding(20.dp)) {
//                    InfoRow("Pedido #", "12345")
//                    HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
//                    InfoRow("Cantidad", "2 garrafones")
//                    HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
//                    InfoRow("Dirección", "Av. Principal #123")
//                    HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
//                    InfoRow("Estado", "En proceso")
//                    HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
//
//                    Text(
//                        text = "Tiempo estimado: 30-45 min",
//                        fontSize = 16.sp,
//                        color = MaterialTheme.colorScheme.primary,
//                        fontWeight = FontWeight.Bold
//                    )
//                }
//            }
//
//            Spacer(modifier = Modifier.height(24.dp))
//
//            Button(
//                onClick = { navController.navigate("historial") },
//                modifier = Modifier.fillMaxWidth().height(56.dp)
//            ) {
//                Text("Ver mis pedidos", fontSize = 18.sp)
//            }
//
//            Spacer(modifier = Modifier.height(12.dp))
//
//            OutlinedButton(
//                onClick = { navController.navigate("catalogo") },
//                modifier = Modifier.fillMaxWidth().height(56.dp)
//            ) {
//                Text("Volver al catálogo", fontSize = 18.sp)
//            }
//        }
//    }
//}
//
//@Composable
//private fun InfoRow(label: String, value: String) {
//    Row(
//        modifier = Modifier.fillMaxWidth(),
//        horizontalArrangement = Arrangement.SpaceBetween
//    ) {
//        Text(text = label, fontWeight = FontWeight.Bold)
//        Text(text = value)
//    }
//}
//
//// PANTALLA 7: HistorialScreen - Historial de pedidos
//
//@OptIn(ExperimentalMaterial3Api::class)
//@Composable
//private fun HistorialScreen(navController: NavController) {
//    val historial = listOf(
//        PedidoHistorial("12343", "05/10/2025", 2, 50.0, "Entregado"),
//        PedidoHistorial("12342", "03/10/2025", 1, 25.0, "Entregado"),
//        PedidoHistorial("12341", "01/10/2025", 3, 75.0, "Entregado")
//    )
//
//    Scaffold(
//        topBar = {
//            TopAppBar(
//                title = { Text("Historial de Pedidos") },
//                navigationIcon = {
//                    IconButton(onClick = { navController.popBackStack() }) {
//                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Regresar")
//                    }
//                }
//            )
//        }
//    ) { padding ->
//        LazyColumn(
//            modifier = Modifier
//                .fillMaxSize()
//                .padding(padding)
//                .padding(16.dp),
//            verticalArrangement = Arrangement.spacedBy(12.dp)
//        ) {
//            item {
//                Card(
//                    modifier = Modifier.fillMaxWidth(),
//                    colors = CardDefaults.cardColors(
//                        containerColor = MaterialTheme.colorScheme.secondaryContainer
//                    )
//                ) {
//                    Column(modifier = Modifier.padding(16.dp)) {
//                        Text(
//                            text = "Total de pedidos",
//                            fontSize = 14.sp
//                        )
//                        Text(
//                            text = "${historial.size}",
//                            fontSize = 32.sp,
//                            fontWeight = FontWeight.Bold
//                        )
//                    }
//                }
//            }
//
//            items(historial) { pedido ->
//                HistorialCard(pedido)
//            }
//
//            item {
//                Button(
//                    onClick = { navController.navigate("catalogo") },
//                    modifier = Modifier.fillMaxWidth().height(56.dp)
//                ) {
//                    Icon(Icons.Default.Add, null)
//                    Spacer(modifier = Modifier.width(8.dp))
//                    Text("Hacer nuevo pedido")
//                }
//            }
//        }
//    }
//}
//
//@Composable
//private fun HistorialCard(pedido: PedidoHistorial) {
//    Card(
//        modifier = Modifier.fillMaxWidth(),
//        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
//    ) {
//        Row(
//            modifier = Modifier.fillMaxWidth().padding(16.dp),
//            horizontalArrangement = Arrangement.SpaceBetween
//        ) {
//            Column(modifier = Modifier.weight(1f)) {
//                Text(
//                    text = "Pedido #${pedido.id}",
//                    fontWeight = FontWeight.Bold,
//                    fontSize = 16.sp
//                )
//                Text(
//                    text = "Fecha: ${pedido.fecha}",
//                    fontSize = 14.sp
//                )
//                Text(
//                    text = "${pedido.cantidad} garrafones - ${pedido.total}",
//                    fontSize = 14.sp
//                )
//                Spacer(modifier = Modifier.height(8.dp))
//                Row(verticalAlignment = Alignment.CenterVertically) {
//                    Icon(
//                        imageVector = Icons.Default.CheckCircle,
//                        contentDescription = null,
//                        tint = MaterialTheme.colorScheme.primary,
//                        modifier = Modifier.size(16.dp)
//                    )
//                    Spacer(modifier = Modifier.width(4.dp))
//                    Text(
//                        text = pedido.estado,
//                        color = MaterialTheme.colorScheme.primary,
//                        fontWeight = FontWeight.Medium
//                    )
//                }
//            }
//
//            IconButton(onClick = { }) {
//                Icon(Icons.Default.MoreVert, "Más opciones")
//            }
//        }
//    }
//}
//
//// PANTALLA 8: ProveedorScreen - Panel del proveedor
//
///**
// * ProveedorScreen - Panel de gestión para proveedor
// *
// * ROL: Proveedor
// * FUNCIÓN: Ver y gestionar pedidos entrantes
// */
//
//@OptIn(ExperimentalMaterial3Api::class)
//@Composable
//private fun ProveedorScreen(navController: NavController) {
//    val pedidos = listOf(
//        Pedido("12345", "Juan Pérez", 2, 50.0, "Hace 5 minutos", "Pendiente"),
//        Pedido("12344", "María López", 1, 25.0, "Hace 15 minutos", "Pendiente"),
//        Pedido("12343", "Carlos Ruiz", 3, 75.0, "Hace 30 minutos", "Pendiente"),
//        Pedido("12342", "Ana García", 1, 25.0, "Hace 1 hora", "En proceso")
//    )
//
//    Scaffold(
//        topBar = {
//            TopAppBar(
//                title = { Text("Panel del Proveedor") },
//                actions = {
//                    IconButton(onClick = { navController.navigate("gestion_productos") }) {
//                        Icon(Icons.Default.Inventory, "Productos")
//                    }
//                    IconButton(onClick = { navController.navigate("welcome") }) {
//                        Icon(Icons.AutoMirrored.Filled.Logout, "Salir")
//                    }
//                }
//            )
//        }
//    ) { padding ->
//        LazyColumn(
//            modifier = Modifier
//                .fillMaxSize()
//                .padding(padding)
//                .padding(16.dp),
//            verticalArrangement = Arrangement.spacedBy(12.dp)
//        ) {
//            items(pedidos) { pedido ->
//                PedidoCard(pedido)
//            }
//        }
//    }
//}
//
//@Composable
//private fun PedidoCard(pedido: Pedido) {
//    Card(
//        modifier = Modifier.fillMaxWidth(),
//        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
//    ) {
//        Column(modifier = Modifier.padding(16.dp)) {
//            Row(
//                modifier = Modifier.fillMaxWidth(),
//                horizontalArrangement = Arrangement.SpaceBetween
//            ) {
//                Text(
//                    text = "Pedido #${pedido.id}",
//                    fontWeight = FontWeight.Bold,
//                    fontSize = 16.sp
//                )
//                Chip(text = pedido.estado)
//            }
//
//            Spacer(modifier = Modifier.height(8.dp))
//
//            Text("Cliente: ${pedido.cliente}")
//            Text("${pedido.cantidad} garrafones - ${pedido.total}")
//            Text(
//                text = pedido.tiempo,
//                fontSize = 12.sp,
//                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
//            )
//
//            Spacer(modifier = Modifier.height(12.dp))
//
//            Row(
//                modifier = Modifier.fillMaxWidth(),
//                horizontalArrangement = Arrangement.spacedBy(8.dp)
//            ) {
//                Button(
//                    onClick = { },
//                    modifier = Modifier.weight(1f)
//                ) {
//                    Text("Asignar")
//                }
//                OutlinedButton(
//                    onClick = { },
//                    modifier = Modifier.weight(1f)
//                ) {
//                    Text("Detalles")
//                }
//            }
//        }
//    }
//}
//
//@Composable
//private fun Chip(text: String) {
//    Surface(
//        color = MaterialTheme.colorScheme.primaryContainer,
//        shape = MaterialTheme.shapes.small
//    ) {
//        Text(
//            text = text,
//            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
//            fontSize = 12.sp,
//            color = MaterialTheme.colorScheme.onPrimaryContainer
//        )
//    }
//}
//
//// PANTALLA 9: GestionProductosScreen - Gestión de productos
//
///**
// * GestionProductosScreen - CRUD de productos
// *
// * ROL: Proveedor
// * FUNCIÓN: Administrar catálogo de productos
// */
//
//@OptIn(ExperimentalMaterial3Api::class)
//@Composable
//private fun GestionProductosScreen(navController: NavController) {
//    val productos = listOf(
//        Producto(1, "Garrafón 20L", "Agua purificada", 25.0),
//        Producto(2, "Paquete 2 Garrafones", "Ahorra", 48.0),
//        Producto(3, "Paquete 4 Garrafones", "Mejor precio", 92.0)
//    )
//
//    Scaffold(
//        topBar = {
//            TopAppBar(
//                title = { Text("Gestión de Productos") },
//                navigationIcon = {
//                    IconButton(onClick = { navController.popBackStack() }) {
//                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Regresar")
//                    }
//                }
//            )
//        },
//        floatingActionButton = {
//            FloatingActionButton(onClick = { }) {
//                Icon(Icons.Default.Add, "Agregar producto")
//            }
//        }
//    ) { padding ->
//        LazyColumn(
//            modifier = Modifier
//                .fillMaxSize()
//                .padding(padding)
//                .padding(16.dp),
//            verticalArrangement = Arrangement.spacedBy(12.dp)
//        ) {
//            items(productos) { producto ->
//                ProductoGestionCard(producto)
//            }
//        }
//    }
//}
//
//@Composable
//private fun ProductoGestionCard(producto: Producto) {
//    Card(
//        modifier = Modifier.fillMaxWidth(),
//        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
//    ) {
//        Column(modifier = Modifier.padding(16.dp)) {
//            Text(
//                text = producto.nombre,
//                fontWeight = FontWeight.Bold,
//                fontSize = 18.sp
//            )
//            Text(
//                text = producto.descripcion,
//                fontSize = 14.sp,
//                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
//            )
//            Spacer(modifier = Modifier.height(8.dp))
//            Text(
//                text = "${producto.precio}",
//                fontSize = 20.sp,
//                fontWeight = FontWeight.Bold,
//                color = MaterialTheme.colorScheme.primary
//            )
//            Text(
//                text = "Stock: 50 unidades",
//                fontSize = 12.sp,
//                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
//            )
//
//            Spacer(modifier = Modifier.height(12.dp))
//
//            Row(
//                modifier = Modifier.fillMaxWidth(),
//                horizontalArrangement = Arrangement.spacedBy(8.dp)
//            ) {
//                OutlinedButton(
//                    onClick = { },
//                    modifier = Modifier.weight(1f)
//                ) {
//                    Icon(Icons.Default.Edit, null, modifier = Modifier.size(18.dp))
//                    Spacer(modifier = Modifier.width(4.dp))
//                    Text("Editar")
//                }
//                OutlinedButton(
//                    onClick = { },
//                    modifier = Modifier.weight(1f),
//                    colors = ButtonDefaults.outlinedButtonColors(
//                        contentColor = MaterialTheme.colorScheme.error
//                    )
//                ) {
//                    Icon(Icons.Default.Delete, null, modifier = Modifier.size(18.dp))
//                    Spacer(modifier = Modifier.width(4.dp))
//                    Text("Eliminar")
//                }
//            }
//        }
//    }
//}
//
//// PANTALLA 10: RepartidorScreen - Panel del repartidor
//
///**
// * RepartidorScreen - Panel de entregas
// *
// * ROL: Repartidor
// * FUNCIÓN: Ver pedidos asignados y marcar como entregados
// */
//@OptIn(ExperimentalMaterial3Api::class)
//@Composable
//private fun RepartidorScreen(navController: NavController) {
//    val pedidos = listOf(
//        PedidoEntrega("12345", "Juan Pérez", "Av. Principal #123", "Centro", 2),
//        PedidoEntrega("12346", "Ana García", "Calle Juárez #45", "Norte", 1),
//        PedidoEntrega("12347", "Luis Martínez", "Boulevard Azteca #789", "Sur", 3)
//    )
//
//    Scaffold(
//        topBar = {
//            TopAppBar(
//                title = { Text("Mis Entregas") },
//                actions = {
//                    IconButton(onClick = { navController.navigate("welcome") }) {
//                        Icon(Icons.AutoMirrored.Filled.Logout, "Salir")
//                    }
//                }
//            )
//        }
//    ) { padding ->
//        LazyColumn(
//            modifier = Modifier
//                .fillMaxSize()
//                .padding(padding)
//                .padding(16.dp),
//            verticalArrangement = Arrangement.spacedBy(12.dp)
//        ) {
//            item {
//                Card(
//                    modifier = Modifier.fillMaxWidth(),
//                    colors = CardDefaults.cardColors(
//                        containerColor = MaterialTheme.colorScheme.primaryContainer
//                    )
//                ) {
//                    Row(
//                        modifier = Modifier
//                            .fillMaxWidth()
//                            .padding(16.dp),
//                        horizontalArrangement = Arrangement.SpaceBetween
//                    ) {
//                        Column {
//                            Text(
//                                text = "Entregas de hoy",
//                                fontWeight = FontWeight.Bold,
//                                fontSize = 18.sp
//                            )
//                            Text("${pedidos.size} pedidos pendientes")
//                        }
//                        Icon(
//                            imageVector = Icons.Default.LocalShipping,
//                            contentDescription = null,
//                            modifier = Modifier.size(40.dp)
//                        )
//                    }
//                }
//            }
//
//            items(pedidos) { pedido ->
//                PedidoEntregaCard(pedido)
//            }
//        }
//    }
//}
//
//@Composable
//private fun PedidoEntregaCard(pedido: PedidoEntrega) {
//    Card(
//        modifier = Modifier.fillMaxWidth(),
//        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
//    ) {
//        Column(modifier = Modifier.padding(16.dp)) {
//            Text(
//                text = "Pedido #${pedido.id}",
//                fontWeight = FontWeight.Bold,
//                fontSize = 16.sp
//            )
//
//            Spacer(modifier = Modifier.height(12.dp))
//
//            Row(verticalAlignment = Alignment.CenterVertically) {
//                Icon(
//                    imageVector = Icons.Default.LocationOn,
//                    contentDescription = null,
//                    tint = MaterialTheme.colorScheme.primary,
//                    modifier = Modifier.size(20.dp)
//                )
//                Spacer(modifier = Modifier.width(8.dp))
//                Column {
//                    Text(pedido.direccion)
//                    Text(
//                        text = "Col. ${pedido.colonia}",
//                        fontSize = 14.sp,
//                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
//                    )
//                }
//            }
//
//            Spacer(modifier = Modifier.height(8.dp))
//
//            Row(verticalAlignment = Alignment.CenterVertically) {
//                Icon(
//                    imageVector = Icons.Default.WaterDrop,
//                    contentDescription = null,
//                    tint = MaterialTheme.colorScheme.primary,
//                    modifier = Modifier.size(20.dp)
//                )
//                Spacer(modifier = Modifier.width(8.dp))
//                Text("${pedido.cantidad} garrafones")
//            }
//
//            Spacer(modifier = Modifier.height(8.dp))
//
//            Text(
//                text = "Cliente: ${pedido.cliente}",
//                color = MaterialTheme.colorScheme.primary,
//                fontWeight = FontWeight.Medium
//            )
//
//            Spacer(modifier = Modifier.height(12.dp))
//
//            Button(
//                onClick = { },
//                modifier = Modifier.fillMaxWidth()
//            ) {
//                Icon(Icons.Default.CheckCircle, null, modifier = Modifier.size(18.dp))
//                Spacer(modifier = Modifier.width(8.dp))
//                Text("Marcar como entregado")
//            }
//        }
//    }
//}