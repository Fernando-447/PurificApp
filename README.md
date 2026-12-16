# 💧 PurificApp — Water Delivery App for Android

Native Android app for ordering and delivering purified water. Customers order from the water company they prefer, providers manage their products and delivery drivers, and drivers complete deliveries — all from one app with a dedicated experience for each role.

![Kotlin](https://img.shields.io/badge/Kotlin-2.0-7F52FF?logo=kotlin&logoColor=white)
![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-Material%203-4285F4?logo=jetpackcompose&logoColor=white)
![Android](https://img.shields.io/badge/Android-SDK%2036-3DDC84?logo=android&logoColor=white)
![Architecture](https://img.shields.io/badge/Architecture-MVVM-blue)

> Backend: this app consumes the [PurificApp REST API](https://github.com/Fernando-447/PurificApp-API) (Kotlin + Ktor + MySQL).

---

## ✨ Features by role

### 👤 Customer
- Sign up / log in
- Choose a water company (rating, opening hours, coverage area)
- Browse the product catalog with prices and stock
- Place orders with a saved delivery address and delivery notes
- Track order status (*Pending → In progress → Delivered*) and view order history
- Manage multiple delivery addresses (set a primary one)
- Edit profile and change password

### 🏪 Provider (water company)
- Dashboard with pending orders and available drivers
- Assign orders to delivery drivers
- Product management: create, edit, hide/show and delete products, with stock control
- Driver management: create driver accounts, assign delivery zones, edit and remove drivers
- Statistics: total sales, delivered orders, unique customers, average ticket, order status breakdown, best-selling products and driver performance

### 🚚 Delivery driver
- Delivery queue with assigned orders
- Order detail with customer info, address and references
- Confirm deliveries in one tap

---

## 📸 Screenshots

### Customer
| Welcome | Choose company | Catalog | New order |
|:---:|:---:|:---:|:---:|
| <img src="docs/screenshots/customer/01-welcome.png" width="190"> | <img src="docs/screenshots/customer/03-select-company.png" width="190"> | <img src="docs/screenshots/customer/04-catalog.png" width="190"> | <img src="docs/screenshots/customer/05-new-order.png" width="190"> |

| Order confirmed | Order history | Addresses | Order detail |
|:---:|:---:|:---:|:---:|
| <img src="docs/screenshots/customer/06-order-confirmed.png" width="190"> | <img src="docs/screenshots/customer/07-order-history.png" width="190"> | <img src="docs/screenshots/customer/11-addresses.png" width="190"> | <img src="docs/screenshots/customer/12-order-detail.png" width="190"> |

### Provider
| Dashboard | Products | Statistics | Drivers |
|:---:|:---:|:---:|:---:|
| <img src="docs/screenshots/provider/01-dashboard.png" width="190"> | <img src="docs/screenshots/provider/02-products.png" width="190"> | <img src="docs/screenshots/provider/05-statistics.png" width="190"> | <img src="docs/screenshots/provider/06-drivers.png" width="190"> |

### Delivery driver
| Deliveries | Order detail | Confirm delivery |
|:---:|:---:|:---:|
| <img src="docs/screenshots/driver/01-deliveries.png" width="190"> | <img src="docs/screenshots/driver/02-order-detail.png" width="190"> | <img src="docs/screenshots/driver/03-confirm-delivery.png" width="190"> |

More screenshots in [`docs/screenshots`](docs/screenshots).

---

## 🛠️ Tech stack

| Area | Technology |
|---|---|
| Language | Kotlin 2.0 |
| UI | Jetpack Compose, Material 3, Material Icons Extended |
| Architecture | MVVM (Screens → ViewModels → Repositories → API) |
| Navigation | Navigation Compose with role-based navigation guards |
| Networking | Retrofit 2, Gson, OkHttp logging interceptor |
| Async | Kotlin Coroutines, StateFlow |
| UX | Loading skeletons (shimmer), form validation, confirmation dialogs |
| Build | Gradle (Kotlin DSL), version catalog |

## 🏗️ Architecture

```
app/src/main/java/myProyects/purificapp/
├── data/
│   ├── models/          # Data classes (Order, Product, Address, Driver, User...)
│   ├── remote/          # Retrofit client + ApiService (40 endpoints)
│   └── repository/      # 8 repositories: single source of data for each feature
├── presentation/
│   ├── screens/         # 22 Compose screens
│   ├── viewmodels/      # 18 ViewModels exposing UI state
│   ├── navigation/      # Role guards: customer / provider / driver
│   └── components/      # Reusable UI (shimmer loaders)
└── ui/theme/            # Colors, typography, Material 3 theme
```

Each role only reaches its own screens: navigation guards check the logged-in user and redirect to the correct panel.

---

## 🧪 User testing

The app was tested with real users. Survey results showed high satisfaction:

<img width="600" alt="User testing results 1" src="https://github.com/user-attachments/assets/550f8c36-edd2-47fd-a60e-aef00e319376" />
<img width="600" alt="User testing results 2" src="https://github.com/user-attachments/assets/f61eb9f5-8e59-4dd4-9248-e2bf8ebb262f" />
<img width="600" alt="User testing results 3" src="https://github.com/user-attachments/assets/d4e29d4a-e12a-4c29-9890-9637b9314320" />
<img width="600" alt="User testing results 4" src="https://github.com/user-attachments/assets/0f7e8bd0-8b7c-4e59-ad65-869763d73c28" />
<img width="600" alt="User testing results 5" src="https://github.com/user-attachments/assets/34cbf752-bc11-481c-bcfa-1b46d0d82e57" />
<img width="600" alt="User testing results 6" src="https://github.com/user-attachments/assets/dc466b13-0437-4dd7-8729-89a84463c023" />

---

## 🚀 Getting started

1. **Run the backend** — follow the setup in [PurificApp-API](https://github.com/Fernando-447/PurificApp-API).
2. **Clone this repository** and open it in Android Studio:
   ```bash
   git clone https://github.com/Fernando-447/PurificApp.git
   ```
3. **Set the API URL** in `data/remote/RetrofitClient.kt` (`BASE_URL`):
   - Emulator: `http://10.0.2.2:8080/api/`
   - Physical device: your computer's local IP, or a tunnel such as ngrok (`https://your-url.ngrok-free.app/api/`)
4. **Sync Gradle** and press **Run**.

---

## 👨‍💻 Author

**Fernando Vega Negrete** — sole developer (UI, architecture and API integration).
Developed for the Mobile App Development course at Universidad Tecnológica del Norte de Guanajuato (UTNG).

[GitHub](https://github.com/Fernando-447) · [LinkedIn](https://www.linkedin.com/in/fernando-vega-negrete)

## 📄 License

© 2025 Fernando Vega Negrete. All rights reserved. The source code is published for portfolio purposes only; see [LICENSE](LICENSE).
