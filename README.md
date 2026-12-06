# Mis Gastos — RegistroIncidencias (ETPS1 · UTEC)

Aplicación Android nativa desarrollada en **Kotlin** y **Jetpack Compose** para el control de gastos personales (proyecto integrador de la asignatura **Técnicas de Producción Industrial de Software I — Ciclo 02-2026**, paquete `sv.edu.utec.etps1.registroincidencias`), diseñada bajo una estética moderna **Fintech Glass** con arquitectura limpia (**MVVM + Room + StateFlow**).

## Propósito

Brindar a estudiantes y usuarios cotidianos una herramienta rápida, local y sin conexión obligatoria para registrar gastos diarios, validar montos con precisión, clasificar movimientos por categoría y método de pago, controlar una meta de presupuesto mensual y consultar su historial persistente entre sesiones sin pérdida de datos.

## Funcionalidades principales

- **Registro, edición y eliminación de gastos con persistencia Room (SQLite):** los registros se almacenan en base de datos local (`registro_incidencias_db`, `JournalMode.TRUNCATE`) y sobreviven al cierre completo y reapertura de la aplicación.
- **Validación estricta en tiempo real:** validación numérica segura (rechaza dobles puntos como `100..1`, valores negativos, ceros y más de 2 decimales) con alertas *inline* debajo de cada campo y límites de caracteres con contadores visibles.
- **Dashboard financiero interactivo:** saldo total acumulado, meta de presupuesto mensual con barra de progreso animada, gráfico circular (*donut*) por categoría y actividad reciente.
- **Historial inteligente:** búsqueda en tiempo real, filtros por categoría, método de pago y rango de fechas, ordenamiento, vista de detalle, deslizar para eliminar con opción **Deshacer** y compartir resumen en texto.
- **Gasto rápido y sensor acelerómetro:** registro rápido desde atajos personalizables o mediante gesto de agitar el dispositivo.
- **Personalización y experiencia de usuario:**
  - Pantalla de perfil con nombre, alias, ocupación, objetivo financiero y selector de avatar.
  - Categorías, métodos de pago y gastos rápidos personalizables y persistentes en `SharedPreferences`.
  - Modo Oscuro y Modo Claro con transición animada, más *Splash Screen* vectorial (`androidx.core:core-splashscreen`).

## Arquitectura y estructura del proyecto

```text
app/src/main/java/sv/edu/utec/etps1/registroincidencias/
├── MainActivity.kt                      # Punto de entrada, navegación, tema y sensor acelerómetro
├── data/
│   ├── local/
│   │   ├── Incidencia.kt                # Entidad Room (@Entity)
│   │   ├── IncidenciaDao.kt             # Consultas SQL y Flow reactivo (@Dao)
│   │   └── AppDatabase.kt               # Singleton RoomDatabase con migración v1 → v2
│   ├── preferences/
│   │   └── PreferenciasManager.kt       # Persistencia de perfil, tema, meta y catálogos
│   └── repository/
│       └── GastoRepository.kt           # Capa repositorio y generación de resúmenes/CSV
├── viewmodel/
│   └── RegistroIncidenciasViewModel.kt  # Manejo de estado (StateFlow/Compose State) y validaciones
└── ui/
    ├── screens/                         # DashboardScreen, HistoryScreen, ProfileScreen
    ├── components/                      # Formularios, hojas de detalle, tarjetas y SplashScreen
    └── theme/                           # Paleta Material 3, tipografía y modo claro/oscuro
```

## Stack tecnológico

- **Lenguaje:** Kotlin
- **UI:** Jetpack Compose + Material 3 + Edge-to-Edge
- **Arquitectura:** MVVM (`ViewModel`, `StateFlow`, `Repository`)
- **Persistencia local:** Room 2.x + KSP (SQLite con migración v1 → v2) y `SharedPreferences`
- **Pruebas unitarias:** JUnit 4 (`:app:testDebugUnitTest`)

## Cómo ejecutar el proyecto

1. Clona este repositorio y ábrelo en **Android Studio**:
   ```bash
   git clone https://github.com/ibarragr5/RegistroIncidencias.git
   ```
2. Sincroniza Gradle (**File → Sync Project with Gradle Files**).
3. Ejecuta el módulo `app` en un emulador o dispositivo físico con **Android 7.0 (API 24) o superior**.
4. Para verificar compilación y pruebas unitarias desde terminal:
   ```bash
   ./gradlew :app:assembleDebug :app:testDebugUnitTest
   ```
