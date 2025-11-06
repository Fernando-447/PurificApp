/**
 * ui/theme/Type.kt
 * Define la tipografía (estilos de texto) de la aplicación
 *
 * Material Design 3 proporciona un sistema de tipografía con
 * roles específicos para diferentes tipos de texto:
 * - Display: Textos muy grandes (títulos de pantalla)
 * - Headline: Encabezados
 * - Title: Títulos
 * - Body: Texto del cuerpo/contenido
 * - Label: Etiquetas y botones
 */

package myProyects.purificapp.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

/**
 * Typography - Configuración de estilos de texto
 * Define cómo se verá el texto en diferentes contextos
 */
val Typography = Typography(
    /**
     * bodyLarge - Texto del cuerpo principal (grande)
     * Uso: Párrafos principales, contenido importante
     * Ejemplo: Descripciones de productos, texto de cards
     */
    bodyLarge = TextStyle(
        fontFamily = FontFamily.Default,  // Fuente del sistema
        fontWeight = FontWeight.Normal,   // Peso normal (no negrita)
        fontSize = 16.sp,                 // Tamaño: 16 scale-independent pixels
        lineHeight = 24.sp,               // Altura de línea (espacio entre líneas)
        letterSpacing = 0.5.sp            // Espacio entre letras
    ),

    /**
     * titleLarge - Título grande
     * Uso: Títulos principales de pantallas y secciones
     * Ejemplo: "Catálogo de Productos", "Mis Entregas"
     */
    titleLarge = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Bold,     // Negrita
        fontSize = 22.sp,                 // Más grande que body
        lineHeight = 28.sp,
        letterSpacing = 0.sp              // Sin espacio extra entre letras
    ),

    /**
     * labelSmall - Etiqueta pequeña
     * Uso: Etiquetas, chips, texto secundario
     * Ejemplo: "Hace 5 minutos", "Pendiente", badges
     */
    labelSmall = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Medium,   // Peso medio (entre normal y bold)
        fontSize = 11.sp,                 // Texto pequeño
        lineHeight = 16.sp,
        letterSpacing = 0.5.sp
    )

    /**
     * Otros estilos disponibles que puedes configurar:
     *
     * displayLarge = TextStyle(...)     // Texto muy grande (héroes)
     * displayMedium = TextStyle(...)    // Display mediano
     * displaySmall = TextStyle(...)     // Display pequeño
     *
     * headlineLarge = TextStyle(...)    // Encabezado grande
     * headlineMedium = TextStyle(...)   // Encabezado mediano
     * headlineSmall = TextStyle(...)    // Encabezado pequeño
     *
     * titleMedium = TextStyle(...)      // Título mediano
     * titleSmall = TextStyle(...)       // Título pequeño
     *
     * bodyMedium = TextStyle(...)       // Cuerpo mediano
     * bodySmall = TextStyle(...)        // Cuerpo pequeño
     *
     * labelMedium = TextStyle(...)      // Etiqueta mediana
     * labelLarge = TextStyle(...)       // Etiqueta grande
     */
)

/**
 * CÓMO USAR LA TIPOGRAFÍA:
 *
 * Text(
 *     text = "Hola Mundo",
 *     style = MaterialTheme.typography.bodyLarge
 * )
 *
 * Text(
 *     text = "Título Principal",
 *     style = MaterialTheme.typography.titleLarge
 * )
 */

/**
 * FUENTES PERSONALIZADAS:
 * Si quieres usar una fuente custom (como Montserrat, Roboto, etc.):
 *
 * 1. Agrega los archivos .ttf en res/font/
 * 2. Define la fuente:
 *
 * val MiFuentePersonalizada = FontFamily(
 *     Font(R.font.mi_fuente_regular, FontWeight.Normal),
 *     Font(R.font.mi_fuente_bold, FontWeight.Bold)
 * )
 *
 * 3. Úsala en Typography:
 *
 * val Typography = Typography(
 *     bodyLarge = TextStyle(
 *         fontFamily = MiFuentePersonalizada,
 *         ...
 *     )
 * )
 */