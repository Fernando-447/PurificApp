/**
 * ui/theme/Color.kt
 * Define todos los colores usados en la aplicación
 *
 * En Material Design 3, los colores se dividen en:
 * - Primary: Color principal de la marca
 * - Secondary: Color secundario complementario
 * - Tertiary: Color terciario para acentos
 * - Surface: Color de fondo de componentes
 * - Error: Color para errores y advertencias
 *
 * Los números (40, 80) representan la luminosidad:
 * - 80 = Colores claros (para tema oscuro)
 * - 40 = Colores oscuros (para tema claro)
 */

package myProyects.purificapp.ui.theme

import androidx.compose.ui.graphics.Color

// ============================================
// Colores predeterminados de Material Design
// ============================================

// Colores para tema oscuro (Dark Theme)
val Purple80 = Color(0xFFD0BCFF)  // Púrpura claro
val PurpleGrey80 = Color(0xFFCCC2DC)  // Gris-púrpura claro
val Pink80 = Color(0xFFEFB8C8)  // Rosa claro

// Colores para tema claro (Light Theme)
val Purple40 = Color(0xFF6650a4)  // Púrpura oscuro
val PurpleGrey40 = Color(0xFF625b71)  // Gris-púrpura oscuro
val Pink40 = Color(0xFF7D5260)  // Rosa oscuro

// ============================================
// Colores personalizados de PurificApp
// ============================================

/**
 * PrimaryBlue - Color principal de la aplicación
 * Representa el agua y la pureza
 * Se usa en: botones principales, iconos importantes, textos destacados
 */
val PrimaryBlue = Color(0xFF667eea)  // Azul-púrpura

/**
 * SecondaryPurple - Color secundario
 * Complementa al color principal
 * Se usa en: degradados, acentos secundarios
 */
val SecondaryPurple = Color(0xFF764ba2)  // Púrpura

/**
 * NOTA: Formato de colores
 * Color(0xFFRRGGBB)
 * - FF = Alpha (transparencia, FF = 100% opaco)
 * - RR = Red (Rojo)
 * - GG = Green (Verde)
 * - BB = Blue (Azul)
 *
 * Ejemplo: 0xFF667eea
 * - FF = Opaco
 * - 66 = Rojo
 * - 7e = Verde
 * - ea = Azul
 * Resultado: Azul-púrpura
 */

/**
 * Colores adicionales que podrías necesitar:
 *
 * val SuccessGreen = Color(0xFF4CAF50)  // Verde para éxitos
 * val WarningOrange = Color(0xFFFF9800)  // Naranja para advertencias
 * val ErrorRed = Color(0xFFF44336)  // Rojo para errores
 * val InfoBlue = Color(0xFF2196F3)  // Azul para información
 *
 * val LightBackground = Color(0xFFFAFAFA)  // Fondo claro
 * val DarkBackground = Color(0xFF121212)  // Fondo oscuro
 */