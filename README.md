# MPAZ PRO 3° - Aplicación Móvil Escuela Marcela Paz

Aplicación móvil desarrollada en **Kotlin** y **Jetpack Compose** para Android Studio, diseñada para la gestión de contenidos y actividades educativas de la Escuela Escritora Marcela Paz.

---

## 👥 Integrantes del Equipo
* **Jocelyn** ([@Jocelyn1988](https://github.com/Jocelyn1988))
* **Daniela** ([@danicastillo20](https://github.com/danicastillo20))

---

## 🚀 Requerimientos y Funcionalidades
* **RF05 - ViewModel e Integración:** Control de estados, persistencia de datos local con Room y lógica de negocio para la plataforma.
* **Autenticación y Roles:** Módulos de ingreso con vistas para:
  * Jefatura UTP
  * Docente de 3° Básico
  * Estudiante
* **Persistencia de Datos:** Implementación de entidad, DAO y base de datos local con Room (`Rf05IntentosEntity`, `Rf05IntentosDao`, `Rf05Database`).

---

## 🛠️ Tecnologías Utilizadas
* **Lenguaje:** Kotlin
* **Entorno de Desarrollo:** Android Studio
* **Interfaz de Usuario:** Jetpack Compose
* **Base de Datos Local:** Room Database
* **Control de Versiones:** Git & GitHub / GitHub Desktop

---

## 📱 Instrucciones para Ejecutar el Proyecto
1. Clona este repositorio o descarga el código fuente:
   ```bash
   git clone [https://github.com/Jocelyn1988/Seccion007_MpazPro3_ProyectoBase.git](https://github.com/Jocelyn1988/Seccion007_MpazPro3_ProyectoBase.git)

## Generación y Firma del APK (`release`)

Para preparar la versión de distribución (`release`) de la aplicación **MpazPro3**, se generó un archivo `.apk` firmado digitalmente desde Android Studio utilizando una llave exclusiva para este proyecto académico.

### Procedimiento realizado
1. En Android Studio se ingresó al menú **Build > Generate Signed App Bundle / APK...** y se seleccionó la opción **APK**.
2. Se creó una nueva llave mediante **Create new...**, generando el archivo `.jks` con alias `key0` y una validez de 25 años.
3. Se seleccionó la variante de compilación **`release`** y se ejecutó la construcción del paquete firmado.
4. Una vez finalizada la compilación (*Build completed successfully*), se ubicó el archivo generado **`app-release.apk`** dentro de la ruta `app/release`.

### Medidas de seguridad aplicadas
* **Resguardo de la llave privada:** El archivo `.jks` se guardó en una carpeta local (`keystore`) **fuera del repositorio** para evitar exponer la llave en GitHub.
* **Protección de credenciales:** Ni las contraseñas del *keystore* ni la contraseña del alias se incluyen en el código fuente, en `build.gradle.kts` ni en este documento.

### Evidencias del proceso
* **Selección de variante y compilación:**
  ![Compilación exitosa](docs/firma1.png)
* **Ubicación del APK firmado (`app-release.apk`):**
  ![APK generado](docs/firma2.png)
