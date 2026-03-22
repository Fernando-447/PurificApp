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
| Login | Home Cliente | Pedidos |
|:---:|:---:|:---:|
|<img width="263" height="579" alt="image" src="https://github.com/user-attachments/assets/129efc9b-3c8e-403a-a57f-e0b6e0d21e7a" />|<img width="261" height="574" alt="image" src="https://github.com/user-attachments/assets/5d4a1005-6f6a-4048-a13d-d0e2845985bd" />|<img width="260" height="576" alt="image" src="https://github.com/user-attachments/assets/bdffd5d0-30cd-4ebf-81ba-1268f7d201c7" />|

Las capturas de pantalla del funcionamiento de la App se encuentran en la carpeta docs/screenshots.

 
## Resultado de Pruebas con usuarios:
Se observa una alta satisfacción por parte de los usuarios.

<img width="600" height="200" alt="Captura de pantalla 2025-12-05 153446" src="https://github.com/user-attachments/assets/550f8c36-edd2-47fd-a60e-aef00e319376" />
<img width="600" height="200" alt="Captura de pantalla 2025-12-05 153402" src="https://github.com/user-attachments/assets/f61eb9f5-8e59-4dd4-9248-e2bf8ebb262f" />
<img width="600" height="200" alt="Captura de pantalla 2025-12-05 153346" src="https://github.com/user-attachments/assets/d4e29d4a-e12a-4c29-9890-9637b9314320" />
<img width="600" height="200" alt="Captura de pantalla 2025-12-05 153252" src="https://github.com/user-attachments/assets/0f7e8bd0-8b7c-4e59-ad65-869763d73c28" />
<img width="600" height="200" alt="Captura de pantalla 2025-12-05 153229" src="https://github.com/user-attachments/assets/34cbf752-bc11-481c-bcfa-1b46d0d82e57" />
<img width="600" height="200" alt="Captura de pantalla 2025-12-05 153514" src="https://github.com/user-attachments/assets/dc466b13-0437-4dd7-8729-89a84463c023" />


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

© 2025 Vega Negrete Fernando. Todos los derechos reservados.

Este proyecto fue desarrollado como parte del curso de Desarrollo de Aplicaciones Móviles en la UTNG.
El código fuente es privado y no se permite su uso, distribución o modificación sin autorización del autor.
