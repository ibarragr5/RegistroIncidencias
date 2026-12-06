# Mis Gastos — Control Financiero Personal

Aplicación Android nativa desarrollada en **Kotlin** y **Jetpack Compose** para el control de gastos personales (proyecto académico **ETPS1 — UTEC**, paquete `sv.edu.utec.etps1.registroincidencias`), diseñada bajo una estética moderna **Fintech Glass** con arquitectura limpia (MVVM + Room + StateFlow).

## Características principales

- **Splash Screen animado e ícono vectorial propio:** Adaptive Icon en vectores (billetera + tendencia financiera) integrado con `androidx.core:core-splashscreen` y pantalla de entrada animada.
- **Modo Oscuro y Modo Claro con transición fluida:** interpolación animada de toda la paleta de colores (`MaterialTheme.colorScheme`), ícono Sol/Luna con rotación y onda radial al alternar tema.
- **Dashboard financiero interactivo:** saldo total, meta mensual con barra de progreso animada, gráfico circular (donut) por categoría y actividad reciente.
- **Historial inteligente:** búsqueda en tiempo real, filtros por categoría, método de pago y rango de fechas, ordenamiento, deslizar para eliminar con opción **Deshacer** y compartir resumen.
- **Personalización completa del usuario:**
  - Pantalla de perfil con nombre, alias, ocupación, objetivo financiero y selector de avatar con degradados.
  - Categorías, métodos de pago y **gastos rápidos** 100% personalizables y persistentes.
  - Gasto rápido por gesto de agitar el dispositivo (acelerómetro).
  - Control de datos con opciones protegidas por confirmación para borrar gastos o restablecer el usuario completo.
- **Validación estricta en tiempo real:** validación numérica segura con alertas inline justo debajo de cada campo y límites de caracteres con contadores visibles.

## Stack tecnológico

- **Lenguaje:** Kotlin
- **UI:** Jetpack Compose + Material 3 + Edge-to-Edge
- **Arquitectura:** MVVM (`ViewModel`, `StateFlow`, `Repository`)
- **Persistencia local:** Room (SQLite con migración v1 → v2) y `SharedPreferences`
- **Pruebas unitarias:** JUnit 4 (`app:testDebugUnitTest`)

## Cómo ejecutar el proyecto

1. Clona este repositorio y ábrelo en **Android Studio**:
   ```bash
   git clone https://github.com/ibarragr5/RegistroIncidencias.git
   ```
2. Sincroniza Gradle (`Sync Project with Gradle Files`).
3. Ejecuta la configuración `app` en un emulador o dispositivo físico con **Android 7.0 (API 24) o superior**.
4. Para ejecutar las pruebas unitarias:
   ```bash
   ./gradlew :app:testDebugUnitTest
   ```
