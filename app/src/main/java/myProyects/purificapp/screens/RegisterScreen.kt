// screens/RegisterScreen.kt
package myProyects.purificapp.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import myProyects.purificapp.data.MockData
import myProyects.purificapp.models.Usuario

@Preview
@Composable
fun RegisterScreenPreview() {
    val navController = androidx.navigation.compose.rememberNavController()
    RegisterScreen(navController)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegisterScreen(navController: NavController) {
    var nombre by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var telefono by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var tipoUsuario by remember { mutableStateOf("cliente") } // ✨ NUEVO
    var expanded by remember { mutableStateOf(false) } // ✨ NUEVO para dropdown
    var errorMessage by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }

    // ✨ NUEVO: Opciones de tipo de usuario
    val tiposUsuario = listOf(
        "cliente" to "Cliente",
        "proveedor" to "Proveedor",
        "repartidor" to "Repartidor"
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Registro") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Regresar")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(24.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // ✨ NUEVO: Selector de tipo de usuario
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = when(tipoUsuario) {
                            "cliente" -> Icons.Default.Person
                            "proveedor" -> Icons.Default.Store
                            "repartidor" -> Icons.Default.DirectionsCar
                            else -> Icons.Default.Person
                        },
                        contentDescription = null,
                        modifier = Modifier.size(48.dp),
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "¿Qué tipo de cuenta deseas?",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // ✨ NUEVO: Dropdown para tipo de usuario
            ExposedDropdownMenuBox(
                expanded = expanded,
                onExpandedChange = { expanded = !expanded }
            ) {
                OutlinedTextField(
                    value = tiposUsuario.find { it.first == tipoUsuario }?.second ?: "Cliente",
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Tipo de cuenta") },
                    trailingIcon = {
                        Icon(
                            imageVector = if (expanded) Icons.Default.ArrowDropUp else Icons.Default.ArrowDropDown,
                            contentDescription = null
                        )
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .menuAnchor(),
                    colors = OutlinedTextFieldDefaults.colors(
                        disabledTextColor = MaterialTheme.colorScheme.onSurface,
                        disabledBorderColor = MaterialTheme.colorScheme.outline,
                        disabledLeadingIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        disabledTrailingIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        disabledLabelColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                )
                ExposedDropdownMenu(
                    expanded = expanded,
                    onDismissRequest = { expanded = false }
                ) {
                    tiposUsuario.forEach { (value, label) ->
                        DropdownMenuItem(
                            text = {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = when(value) {
                                            "cliente" -> Icons.Default.Person
                                            "proveedor" -> Icons.Default.Store
                                            "repartidor" -> Icons.Default.DirectionsCar
                                            else -> Icons.Default.Person
                                        },
                                        contentDescription = null
                                    )
                                    Text(label)
                                }
                            },
                            onClick = {
                                tipoUsuario = value
                                expanded = false
                                errorMessage = ""
                            }
                        )
                    }
                }
            }

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.5f)
                )
            ) {
                Text(
                    text = when(tipoUsuario) {
                        "cliente" -> "Como cliente podrás realizar pedidos de agua purificada."
                        "proveedor" -> "Como proveedor podrás gestionar productos y asignar entregas."
                        "repartidor" -> "Como repartidor podrás ver y completar entregas."
                        else -> ""
                    },
                    modifier = Modifier.padding(12.dp),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSecondaryContainer
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = nombre,
                onValueChange = {
                    nombre = it
                    errorMessage = ""
                },
                label = { Text("Nombre completo") },
                modifier = Modifier.fillMaxWidth(),
                enabled = !isLoading,
                leadingIcon = { Icon(Icons.Default.Person, null) }
            )

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = email,
                onValueChange = {
                    email = it
                    errorMessage = ""
                },
                label = { Text("Correo electrónico") },
                modifier = Modifier.fillMaxWidth(),
                enabled = !isLoading,
                leadingIcon = { Icon(Icons.Default.Email, null) }
            )

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = telefono,
                onValueChange = {
                    if (it.length <= 10 && it.all { char -> char.isDigit() }) {
                        telefono = it
                        errorMessage = ""
                    }
                },
                label = { Text("Teléfono") },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("10 dígitos") },
                enabled = !isLoading,
                leadingIcon = { Icon(Icons.Default.Phone, null) }
            )

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = password,
                onValueChange = {
                    password = it
                    errorMessage = ""
                },
                label = { Text("Contraseña") },
                modifier = Modifier.fillMaxWidth(),
                visualTransformation = PasswordVisualTransformation(),
                enabled = !isLoading,
                leadingIcon = { Icon(Icons.Default.Lock, null) }
            )

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = confirmPassword,
                onValueChange = {
                    confirmPassword = it
                    errorMessage = ""
                },
                label = { Text("Confirmar contraseña") },
                modifier = Modifier.fillMaxWidth(),
                visualTransformation = PasswordVisualTransformation(),
                enabled = !isLoading,
                leadingIcon = { Icon(Icons.Default.Lock, null) }
            )

            if (errorMessage.isNotEmpty()) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = errorMessage,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = {
                    when {
                        nombre.isEmpty() || email.isEmpty() || telefono.isEmpty() ||
                                password.isEmpty() || confirmPassword.isEmpty() -> {
                            errorMessage = "Por favor completa todos los campos"
                        }
                        telefono.length != 10 -> {
                            errorMessage = "El teléfono debe tener 10 dígitos"
                        }
                        password.length < 6 -> {
                            errorMessage = "La contraseña debe tener al menos 6 caracteres"
                        }
                        password != confirmPassword -> {
                            errorMessage = "Las contraseñas no coinciden"
                        }
                        !android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches() -> {
                            errorMessage = "Correo electrónico inválido"
                        }
                        else -> {
                            isLoading = true

                            val nuevoUsuario = Usuario(
                                nombre = nombre,
                                email = email,
                                telefono = telefono,
                                password = password,
                                tipoUsuario = tipoUsuario, // ✨ Usar el tipo seleccionado
                                fechaRegistro = java.text.SimpleDateFormat("yyyy-MM-dd")
                                    .format(java.util.Date())
                            )

                            val registroExitoso = MockData.registrarUsuario(nuevoUsuario)

                            if (registroExitoso) {
                                MockData.usuarioActual = MockData.usuarios.last()

                                // ✨ Navegar según el tipo de usuario
                                when (tipoUsuario) {
                                    "cliente" -> navController.navigate("catalogo") {
                                        popUpTo("welcome") { inclusive = true }
                                    }
                                    "proveedor" -> navController.navigate("proveedor") {
                                        popUpTo("welcome") { inclusive = true }
                                    }
                                    "repartidor" -> navController.navigate("repartidor") {
                                        popUpTo("welcome") { inclusive = true }
                                    }
                                }
                            } else {
                                errorMessage = "El correo ya está registrado"
                                isLoading = false
                            }
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                enabled = !isLoading
            ) {
                if (isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(24.dp),
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                } else {
                    Icon(Icons.Default.CheckCircle, null, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Registrarse", fontSize = 18.sp)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            TextButton(onClick = { navController.navigate("login") }) {
                Text("¿Ya tienes cuenta? Inicia sesión")
            }
        }
    }
}