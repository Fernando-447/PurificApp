// screens/WelcomeScreen.kt
// Pantalla de bienvenida - Primera pantalla que ve el usuario
package myProyects.purificapp.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.ui.tooling.preview.Preview
import androidx.navigation.NavController

/**
 * WelcomeScreen - Pantalla de bienvenida
 * navController: Controlador para navegar entre pantallas
 *
 * Esta pantalla muestra:
 * - Logo de la aplicación
 * - Nombre de la app
 * - Botones para iniciar sesión o registrarse
 */

// Usuario: Todos

// Preview
@Preview(showBackground = true)
@Composable
fun WelcomeScreePreview() {
    val navController = androidx.navigation.compose.rememberNavController()
    WelcomeScreen(navController)
}

@Composable
fun WelcomeScreen(navController: NavController) {
    // Column organiza los elementos verticalmente (uno debajo del otro)
    Column(
        modifier = Modifier
            .fillMaxSize() // Ocupa toda la pantalla
            .padding(32.dp), // Espacio interno de 32dp en todos los lados
        horizontalAlignment = Alignment.CenterHorizontally, // Centra horizontalmente
        verticalArrangement = Arrangement.Center // Centra verticalmente
    ) {
        // Icon - Icono de gota de agua como logo
        Icon(
            imageVector = Icons.Default.WaterDrop, // Icono predeterminado de Material
            contentDescription = "Logo", // Descripción para accesibilidad
            modifier = Modifier.size(120.dp), // Tamaño del icono
            tint = MaterialTheme.colorScheme.primary // Color del tema
        )

        // Spacer crea un espacio vertical de 24dp
        Spacer(modifier = Modifier.height(24.dp))

        // Text - Título de la aplicación
        Text(
            text = "PurificApp",
            fontSize = 36.sp, // sp = scale-independent pixels (para texto)
            fontWeight = FontWeight.Bold, // Texto en negrita
            color = MaterialTheme.colorScheme.primary // Color primario del tema
        )

        // Text - Subtítulo/eslogan
        Text(
            text = "Agua purificada a tu puerta",
            fontSize = 16.sp,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f) // 60% de opacidad
        )

        Spacer(modifier = Modifier.height(48.dp))

        // Button - Botón principal para iniciar sesión
        Button(
            onClick = {
                // navController.navigate() cambia a otra pantalla
                navController.navigate("login")
            },
            modifier = Modifier
                .fillMaxWidth() // Ocupa todo el ancho disponible
                .height(56.dp) // Altura fija
        ) {
            Text("Iniciar Sesión", fontSize = 18.sp)
        }

        Spacer(modifier = Modifier.height(16.dp))

        // OutlinedButton - Botón con solo borde (menos énfasis)
        OutlinedButton(
            onClick = { navController.navigate("register") },
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
        ) {
            Text("Registrarse", fontSize = 18.sp)
        }
    }
}