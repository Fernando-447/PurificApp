// screens/PerfilScreen.kt
package myProyects.purificapp.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import myProyects.purificapp.data.MockData

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PerfilScreen(navController: NavController) {
    val usuario = MockData.usuarioActual
    var isEditing by remember { mutableStateOf(false) }

    var nombre by remember { mutableStateOf(usuario?.nombre ?: "") }
    var telefono by remember { mutableStateOf(usuario?.telefono ?: "") }
    var passwordActual by remember { mutableStateOf("") }
    var passwordNuevo by remember { mutableStateOf("") }
    var passwordConfirmar by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf("") }
    var successMessage by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }
    var showPasswordDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Mi Perfil") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Regresar")
                    }
                },
                actions = {
                    if (!isEditing) {
                        IconButton(onClick = { isEditing = true }) {
                            Icon(Icons.Default.Edit, "Editar")
                        }
                    }
                }
            )
        }
    ) { padding ->
        if (usuario == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        Icons.Default.Error,
                        null,
                        modifier = Modifier.size(64.dp),
                        tint = MaterialTheme.colorScheme.error
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("No hay sesion activa", fontSize = 18.sp)
                }
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(24.dp)
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Avatar
                Surface(
                    modifier = Modifier.size(100.dp),
                    shape = MaterialTheme.shapes.extraLarge,
                    color = MaterialTheme.colorScheme.primaryContainer
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = when(usuario.tipoUsuario) {
                                "cliente" -> Icons.Default.Person
                                "proveedor" -> Icons.Default.Store
                                "repartidor" -> Icons.Default.DirectionsCar
                                else -> Icons.Default.Person
                            },
                            contentDescription = null,
                            modifier = Modifier.size(50.dp),
                            tint = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    usuario.nombre,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    usuario.tipoUsuario.replaceFirstChar { it.uppercase() },
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                )

                Spacer(modifier = Modifier.height(24.dp))

                // Informacion del usuario
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            "Informacion Personal",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(16.dp))

                        if (isEditing) {
                            OutlinedTextField(
                                value = nombre,
                                onValueChange = {
                                    nombre = it
                                    errorMessage = ""
                                },
                                label = { Text("Nombre") },
                                modifier = Modifier.fillMaxWidth(),
                                leadingIcon = { Icon(Icons.Default.Person, null) },
                                enabled = !isLoading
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
                                label = { Text("Telefono") },
                                modifier = Modifier.fillMaxWidth(),
                                leadingIcon = { Icon(Icons.Default.Phone, null) },
                                enabled = !isLoading
                            )
                        } else {
                            InfoRow("Nombre", usuario.nombre)
                            Spacer(modifier = Modifier.height(8.dp))
                            InfoRow("Email", usuario.email)
                            Spacer(modifier = Modifier.height(8.dp))
                            InfoRow("Telefono", usuario.telefono)
                            Spacer(modifier = Modifier.height(8.dp))
                            InfoRow("Tipo de cuenta", usuario.tipoUsuario.replaceFirstChar { it.uppercase() })
                            Spacer(modifier = Modifier.height(8.dp))
                            InfoRow("Fecha de registro", usuario.fechaRegistro)
                        }
                    }
                }

                if (successMessage.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.primaryContainer
                        )
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.CheckCircle, null, tint = MaterialTheme.colorScheme.primary)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(successMessage, color = MaterialTheme.colorScheme.onPrimaryContainer)
                        }
                    }
                }

                if (errorMessage.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.errorContainer
                        )
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.Warning, null, tint = MaterialTheme.colorScheme.error)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(errorMessage, color = MaterialTheme.colorScheme.onErrorContainer)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                if (isEditing) {
                    Button(
                        onClick = {
                            when {
                                nombre.isEmpty() -> errorMessage = "Ingresa tu nombre"
                                telefono.isEmpty() -> errorMessage = "Ingresa tu telefono"
                                telefono.length != 10 -> errorMessage = "El telefono debe tener 10 digitos"
                                else -> {
                                    isLoading = true

                                    val usuarioActualizado = usuario.copy(
                                        nombre = nombre,
                                        telefono = telefono
                                    )

                                    MockData.actualizarUsuario(usuarioActualizado)
                                    successMessage = "Perfil actualizado correctamente"
                                    errorMessage = ""
                                    isEditing = false
                                    isLoading = false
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
                            Icon(Icons.Default.Save, null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Guardar Cambios", fontSize = 18.sp)
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedButton(
                        onClick = {
                            isEditing = false
                            nombre = usuario.nombre
                            telefono = usuario.telefono
                            errorMessage = ""
                            successMessage = ""
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp)
                    ) {
                        Text("Cancelar", fontSize = 18.sp)
                    }
                } else {
                    OutlinedButton(
                        onClick = { showPasswordDialog = true },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp)
                    ) {
                        Icon(Icons.Default.Lock, null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Cambiar Contraseña", fontSize = 18.sp)
                    }
                }
            }
        }
    }

    // Dialogo para cambiar contrasena
    if (showPasswordDialog) {
        AlertDialog(
            onDismissRequest = {
                showPasswordDialog = false
                passwordActual = ""
                passwordNuevo = ""
                passwordConfirmar = ""
                errorMessage = ""
            },
            icon = {
                Icon(Icons.Default.Lock, null, modifier = Modifier.size(48.dp))
            },
            title = { Text("Cambiar Contraseña") },
            text = {
                Column {
                    OutlinedTextField(
                        value = passwordActual,
                        onValueChange = { passwordActual = it },
                        label = { Text("Contraseña actual") },
                        visualTransformation = PasswordVisualTransformation(),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = passwordNuevo,
                        onValueChange = { passwordNuevo = it },
                        label = { Text("Nueva contraseña") },
                        visualTransformation = PasswordVisualTransformation(),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = passwordConfirmar,
                        onValueChange = { passwordConfirmar = it },
                        label = { Text("Confirmar contraseña") },
                        visualTransformation = PasswordVisualTransformation(),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        when {
                            passwordActual != usuario?.password ->
                                errorMessage = "Contraseña actual incorrecta"
                            passwordNuevo.length < 6 ->
                                errorMessage = "La contraseña debe tener al menos 6 caracteres"
                            passwordNuevo != passwordConfirmar ->
                                errorMessage = "Las contraseñas no coinciden"
                            else -> {
                                val usuarioActualizado = usuario!!.copy(password = passwordNuevo)
                                MockData.actualizarUsuario(usuarioActualizado)
                                successMessage = "Contraseña actualizada correctamente"
                                showPasswordDialog = false
                                passwordActual = ""
                                passwordNuevo = ""
                                passwordConfirmar = ""
                                errorMessage = ""
                            }
                        }
                    }
                ) {
                    Text("Cambiar")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showPasswordDialog = false
                        passwordActual = ""
                        passwordNuevo = ""
                        passwordConfirmar = ""
                        errorMessage = ""
                    }
                ) {
                    Text("Cancelar")
                }
            }
        )
    }
}