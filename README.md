# PixelCrochet Android

Aplicación **Android nativa, instalable y offline** para convertir una imagen y una fotografía de lanas en un patrón de crochet, instrucciones paso a paso y estimaciones de materiales.

No es una PWA, no usa WebView y no necesita abrir un navegador. La interfaz está escrita en Java con vistas Android. El intérprete Python y las bibliotecas científicas se incluyen dentro de la APK mediante Chaquopy.

## Funciones

- Fotografías del patrón y de las lanas mediante cámara o galería.
- Selección táctil del rectángulo de lanas y extracción de la paleta.
- Capacidades máximas de píxeles por color o colores sin límite.
- Técnicas tapestry, intarsia y corner-to-corner (C2C).
- Patrón pixelado, instrucciones en español e inglés, metros por color y tamaño estimado.
- Seguimiento paso a paso con paso actual, último paso completado y fecha.
- Proyectos ordenados por nombre y borradores por fecha de actualización.
- Creación, modificación, copias editables, notas, renombrado y eliminación.
- Guardado automático al navegar Atrás, salir o cerrar la aplicación.
- Temas claro y oscuro.
- Animación nativa durante los cálculos y cancelación real en un proceso Android independiente.
- Secciones de ayuda y «Acerca de», con atribución a **Erika Torres Figueiras**.

Todos los datos y archivos permanecen en el almacenamiento privado de la aplicación. No hay cuenta, backend ni sincronización.

## Compatibilidad

- Android 8.0 (API 26) o superior.
- APK de entrega: arquitectura `arm64-v8a`, usada por los teléfonos Android actuales.
- La APK incluye Python 3.10, NumPy 1.23.3, SciPy 1.8.1, scikit-learn 1.3.2 y OpenCV 4.5.1.48.

## Primera compilación con Android Studio

1. Instala Android Studio, Android SDK 35 y JDK 17.
2. Instala Python 3.10 y asegúrate de que esté disponible en el `PATH`.
3. Abre este directorio en Android Studio.
4. Espera a que termine la sincronización de Gradle. La primera descarga de paquetes científicos Android puede tardar.
5. Conecta un teléfono con depuración USB o inicia un emulador.
6. Pulsa **Run**, o usa **Build > Generate App Bundles or APKs > Build APK(s)**.

## Primera compilación desde terminal

Requisitos: JDK 17, Android SDK 35, Python 3.10 y Git. En Linux/macOS también se necesita `curl` o `wget`, `unzip` y una utilidad SHA-256.

El arrancador textual descarga la distribución oficial de Gradle 8.9 y comprueba su SHA-256 antes de ejecutarla. No necesita un `gradle-wrapper.jar` binario ni una instalación previa de Gradle.

```bash
git clone https://github.com/Albizu189/pixelcrochet-android.git
cd pixelcrochet-android
# Linux/macOS: define estas rutas según tu instalación.
export JAVA_HOME=/ruta/al/jdk-17
export ANDROID_HOME=/ruta/al/android-sdk
sh ./gradlew assembleDebug
```

En Windows puedes abrir el proyecto en Android Studio o ejecutar `gradlew.bat assembleDebug` con las variables de entorno configuradas.

La APK quedará en:

```text
app/build/outputs/apk/debug/app-debug.apk
```

Instalación mediante ADB:

```bash
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

También puedes copiar la APK al teléfono y abrirla. Android puede pedir permiso para instalar aplicaciones desde esa fuente.

Para una build de emulador Intel de 64 bits:

```bash
sh ./gradlew assembleDebug -Dpixelcrochet.abi=x86_64
```

La compilación necesita internet para descargar Gradle y las dependencias. **Después de instalar la APK, la aplicación funciona sin internet, incluida la primera apertura.**

## Pruebas

Pruebas Android de persistencia e instrucciones:

```bash
sh ./gradlew testDebugUnitTest
```

Prueba funcional del algoritmo original y del adaptador Android en el equipo:

```bash
python3 scripts/prepare_source.py
python3 -m pip install numpy opencv-python-headless scipy scikit-learn joblib threadpoolctl
python3 scripts/test_algorithms.py
```

## Estado de verificación

- `assembleDebug`: compilación y firma APK verificadas.
- Cinco pruebas Android superadas, incluida la apertura de `MainActivity`, persistencia, copias independientes e instrucciones bilingües.
- Prueba científica superada para paleta, capacidades, tapestry, C2C, instrucciones y materiales.
- APK `arm64-v8a` inspeccionada: no contiene permiso de Internet ni una interfaz web.
- Pendiente de validación en un teléfono físico: el entorno de compilación no dispone de dispositivo ni de virtualización Android.

## Algoritmo original

`app/src/main/python/original_cell.py` conserva la celda principal del notebook entregado, sin reescribir sus operaciones científicas. Para preservar también los espacios y demás bytes invisibles durante la publicación, la primera compilación restaura este archivo desde los fragmentos verificables de `.import/`; `scripts/prepare_source.py` comprueba el paquete y la celda antes de escribirlo. Para consultarlo sin compilar, ejecuta `python3 scripts/prepare_source.py`.

SHA-256:

```text
a6a5c2f9345c06f0bf152530f146a6c0ac1b69a37cf2a830d08bc2795c2a6237
```

`runner.py` únicamente conecta rutas Android, parámetros, respuestas interactivas, salida de archivos y traducción de instrucciones. Las operaciones de GrabCut, k-means, espacio Lab, asignación por capacidades, RLE, C2C y materiales permanecen en la celda original.

## Privacidad y datos

Desinstalar la aplicación o seleccionar «Borrar datos» en Android elimina fotos, borradores, proyectos, notas y avance. No existe copia en la nube.

## Colaboración

Repositorio público: <https://github.com/Albizu189/pixelcrochet-android>

Consulta `CONTRIBUTING.md` para proponer mejoras. La atribución de la tesis y la conservación del algoritmo original deben mantenerse.
