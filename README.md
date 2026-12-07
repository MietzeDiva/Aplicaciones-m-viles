# WIM 100 - Sistema Digital de Postulación y Evaluación de Candidatas

Aplicación móvil Android nativa desarrollada en **Kotlin**, **Jetpack Compose** y **Material 3** bajo arquitectura **MVVM**, con persistencia local (**Room**), integración a microservicios en **Spring Boot (Java 21)** con **MariaDB** en **Docker**, y consumo de API externa mediante **Retrofit**.

## Integrantes
* **Diego Saavedra** (`diegosaavedrar`)
* **Antonia Ávila** (`MietzeDiva`)

## Evidencia de Trabajo Colaborativo
* **Tablero de Trello:** [Aplicaciones Móviles App - WIM 100](https://trello.com/invite/b/6addfd06df4df2956ad843d9/ATTI440fff6b350245b9ef18b2edb5a0d6263742063F/aplicaciones-moviles-app)
* **Control de versiones:** Commits y Pull Requests colaborativos de ambos integrantes en la rama `main`.

---

## Funcionalidades Principales
* **Autenticación Biométrica:** Acceso protegido mediante `BiometricPrompt` del dispositivo.
* **Gestión de Candidatas (CRUD):** Registro con validaciones en tiempo real (`CandidataValidator`), listado, búsqueda por ID, edición y eliminación sincronizada con microservicio.
* **Evaluaciones y Ranking WIM:** Registro de evaluaciones ponderadas por candidata y consulta de ranking consolidado.
* **Historial y Trazabilidad:** Registro y consulta remota de acciones realizadas dentro de la aplicación.
* **Clima en Tiempo Real:** Tarjeta independiente en la pantalla de candidatas con temperatura y velocidad del viento en Santiago (Open-Meteo).

---

## Arquitectura Técnica
* **App Móvil:** Android nativo (`minSdk 24`, `targetSdk 36`), Kotlin, Jetpack Compose, Material 3, MVVM, Room y Retrofit.
* **Backend:** Microservicios Spring Boot (Java 21) desplegados en Docker:
    * `candidatas-service` (Puerto `8081`)
    * `evaluaciones-service` (Puerto `8082`)
* **Base de Datos:** MariaDB en Docker con esquemas independientes (`wim100` y `wim100_evaluaciones`).

---

## Endpoints Utilizados

### 1. Microservicios Propios (Spring Boot)
Configurados en `app/src/main/java/com/example/appsemestral/data/remote/RetrofitClient.kt`.

**`candidatas-service` (`http://<HOST>:8081/`)**
* `GET /api/candidatas` — Lista todas las candidatas.
* `GET /api/candidatas/{id}` — Obtiene una candidata por su ID.
* `POST /api/candidatas` — Registra una nueva candidata.
* `PUT /api/candidatas/{id}` — Actualiza los datos de una candidata.
* `DELETE /api/candidatas/{id}` — Elimina una candidata por ID.

**`evaluaciones-service` (`http://<HOST>:8082/`)**
* `GET /api/evaluaciones/ranking` — Obtiene el ranking de evaluaciones.
* `GET /api/evaluaciones/candidata/{id}` — Consulta la evaluación asociada a una candidata (controla respuesta `404` cuando aún no tiene evaluación).
* `POST /api/evaluaciones` — Registra una nueva evaluación.
* `GET /api/historial` — Lista el historial de acciones.
* `POST /api/historial` — Registra una nueva acción en el historial.

### 2. API Externa (Open-Meteo)
Integrada mediante Retrofit (pública, sin API Key):
* **Base URL:** `https://api.open-meteo.com/`
* **Endpoint:** `GET /v1/forecast`
* **Parámetros (Santiago):** `latitude=-33.4489`, `longitude=-70.6693`, `current=temperature_2m,wind_speed_10m,weather_code`, `timezone=auto`

---

## Pruebas Unitarias
* `app/src/test/java/com/example/app_kotlin/WeatherViewModelTest.kt` — Prueba los estados de `WeatherViewModel` con un `WeatherRepository` falso (respuesta exitosa y error de red).
* `app/src/test/java/com/example/app_kotlin/CandidataValidatorTest.kt` — Valida casos correctos y de error para nombres, correos y teléfonos.

Ejecución desde PowerShell:
```powershell
.\gradlew.bat :app:testDebugUnitTest
```

---

## APK Firmado y Keystore (`.jks`)
* **APK release firmado (Esquema V2 verificado con `apksigner`):** `release/app-release.apk`
* **Llave de firma (`.jks`):** `keystore/wim-release.jks`
* **Configuración de firma:** Bloque `signingConfigs` en `app/build.gradle.kts` (lee `signing.properties` en la raíz del proyecto; plantilla disponible en `signing.properties.example`).

Para recompilar el APK firmado localmente:
```powershell
.\gradlew.bat :app:assembleRelease
```
El artefacto se genera en `app/build/outputs/apk/release/app-release.apk`.

---

## Instrucciones para Ejecutar el Proyecto

### 1. Backend (Docker + MariaDB + Spring Boot)
1. Iniciar Docker Desktop y asegurarse de tener corriendo el contenedor de MariaDB con las bases `wim100` y `wim100_evaluaciones`.
2. Levantar `candidatas-service` en el puerto `8081` y `evaluaciones-service` en el puerto `8082`.

### 2. Aplicación Móvil (Android)
1. Abrir el proyecto en Android Studio y sincronizar Gradle.
2. En `app/src/main/java/com/example/appsemestral/data/remote/RetrofitClient.kt`, ajustar la constante `HOST` según el entorno:
    * **Dispositivo físico:** IPv4 local del equipo donde corre Docker (ambos en la misma red local).
    * **Emulador Android:** `10.0.2.2`.
3. Ejecutar el módulo `app` en un emulador o dispositivo Android (API 24+) desde Android Studio (`Run`), compilar por consola con `.\gradlew.bat :app:assembleDebug`, o instalar directamente `release/app-release.apk`.
