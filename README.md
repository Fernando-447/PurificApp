# PurificApp - Aplicación Móvil

Aplicación móvil nativa Android para la venta y distribución de agua purificada. Permite a los usuarios realizar pedidos, rastrear repartidores y gestionar sus direcciones, mientras ofrece a los administradores y repartidores herramientas para gestionar el negocio.

## 📱 Características

*   **Login y Registro:** Acceso seguro para clientes y personal.
*   **Catálogo de Productos:** Visualización de garrafones y accesorios disponibles.
*   **Carrito de Compras:** Gestión de pedidos simple e intuitiva.
*   **Rastreo de Pedidos:** Estado del pedido en tiempo real.
*   **Gestión de Direcciones:** Guardado de múltiples direcciones de entrega.
*   **Perfil de Usuario:** Administración de datos personales.

## 🛠️ Tecnologías

*   **Lenguaje:** Kotlin
*   **UI Toolkit:** Jetpack Compose
*   **Arquitectura:** MVVM (Model-View-ViewModel)
*   **Networking:** Retrofit
*   **Inyección de Dependencias:** Hilt (si aplica) / Manual
*   **Mapas:** Google Maps SDK (si aplica)

## 📸 Capturas de Pantalla
| Login | Home | Pedidos |
|:---:|:---:|:---:|
| ![Login](docs/screenshots/login.png) | ![Home](docs/screenshots/home.png) | ![Pedidos](docs/screenshots/pedidos.png) |

Las capturas de pantalla del funcionamiento de la App se encuentran en la carpeta docs/screenshots.

## 🚀 Cómo Ejecutar

1.  **Clonar el repositorio:**
    ```bash
    git clone https://github.com/tu-usuario/PurificApp.git
    ```
2.  **Abrir en Android Studio:**
    Selecciona la carpeta raíz del proyecto.
3.  **Configurar API URL:**
    Si usas un dispositivo físico, asegúrate de que la URL base de Retrofit apunte a tu servidor local (IP) o a tu túnel de **Ngrok** (ej. `https://tu-url.ngrok-free.app`).
4.  **Sincronizar Gradle:**
    Espera a que se descarguen las dependencias.
4.  **Ejecutar:**
    Conecta un dispositivo físico o inicia un emulador y presiona "Run".

## 📄 Licencia

Este proyecto es para fines educativos de la asignatura Desarrollo de Aplicaciones Móviles.
