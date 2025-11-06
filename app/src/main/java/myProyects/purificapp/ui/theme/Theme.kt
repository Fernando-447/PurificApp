/**
 * ui/theme/Theme.kt
 * Define el tema visual completo de la aplicación
 * Configura colores para tema claro y oscuro
 *
 * Material Design 3 usa un sistema de "esquemas de color" donde
 * cada color tiene un propósito específico en la interfaz
 */

package myProyects.purificapp.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

/**
 * DarkColorScheme - Esquema de colores para tema oscuro
 * Se usa cuando el usuario tiene activado el modo oscuro en su dispositivo
 * Los colores son más claros para contrastar con el fondo oscuro
 */
private val DarkColorScheme = darkColorScheme(
    primary = PrimaryBlue,        // Color principal (botones, íconos importantes)
    secondary = SecondaryPurple,  // Color secundario (acentos)
    tertiary = Pink80             // Color terciario (detalles adicionales)
)

/**
 * LightColorScheme - Esquema de colores para tema claro
 * Se usa en modo normal/diurno
 * Los colores son más oscuros para contrastar con el fondo claro
 */
private val LightColorScheme = lightColorScheme(
    primary = PrimaryBlue,        // Color principal
    secondary = SecondaryPurple,  // Color secundario
    tertiary = Pink40             // Color terciario (más oscuro que en tema oscuro)

    /**
     * Otros colores que puedes configurar:
     *
     * background = Color.White,              // Fondo general de la app
     * surface = Color.White,                 // Fondo de tarjetas y componentes
     * onPrimary = Color.White,              // Color de texto sobre primary
     * onSecondary = Color.White,            // Color de texto sobre secondary
     * onBackground = Color.Black,           // Color de texto sobre background
     * onSurface = Color.Black,              // Color de texto sobre surface
     */
)

/**
 * PurificAppTheme - Función principal del tema
 * Envuelve toda la aplicación y aplica los colores y estilos
 *
 * @param darkTheme: Si es true, usa tema oscuro. Por defecto detecta la preferencia del sistema
 * @param dynamicColor: Si es true, usa colores dinámicos de Android 12+ (Material You)
 * @param content: El contenido de la app que recibirá el tema
 */
@Composable
fun PurificAppTheme(
    darkTheme: Boolean = isSystemInDarkTheme(), // Detecta preferencia del usuario
    dynamicColor: Boolean = true,  // Habilita Material You en Android 12+
    content: @Composable () -> Unit  // Lambda con el contenido de la app
) {
    /**
     * Selección del esquema de color:
     * 1. Si el dispositivo tiene Android 12+ (S) y dynamicColor está habilitado:
     *    - Usa colores dinámicos basados en el wallpaper del usuario
     * 2. Si no:
     *    - Usa DarkColorScheme o LightColorScheme según darkTheme
     */
    val colorScheme = when {
        // Android 12+ con colores dinámicos
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context)
            else dynamicLightColorScheme(context)
        }
        // Tema oscuro manual
        darkTheme -> DarkColorScheme
        // Tema claro manual
        else -> LightColorScheme
    }

    // Obtiene la vista actual
    val view = LocalView.current

    // Configura la barra de estado del sistema
    if (!view.isInEditMode) {  // No aplica en preview de Android Studio
        SideEffect {
            val window = (view.context as Activity).window
            // Cambia el color de la barra de estado al color primario
            window.statusBarColor = colorScheme.primary.toArgb()
            // Ajusta los iconos de la barra según el tema (oscuros o claros)
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = darkTheme
        }
    }

    /**
     * MaterialTheme aplica el tema completo a todo el contenido
     * Incluye:
     * - colorScheme: Los colores definidos arriba
     * - typography: Estilos de texto (definidos en Type.kt)
     * - shapes: Formas de componentes (bordes redondeados, etc.)
     */
    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,  // Importado de Type.kt
        content = content  // El contenido de la app
    )
}

/**
 * CÓMO USAR EL TEMA EN TU APP:
 *
 * En MainActivity.kt:
 * setContent {
 *     PurificAppTheme {
 *         // Tu contenido aquí
 *     }
 * }
 *
 * CÓMO ACCEDER A LOS COLORES:
 * MaterialTheme.colorScheme.primary
 * MaterialTheme.colorScheme.secondary
 * MaterialTheme.colorScheme.surface
 * etc.
 */