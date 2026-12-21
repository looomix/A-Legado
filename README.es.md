<div align="center">

<img src="app/src/main/res/drawable-nodpi/brand_logo.png" width="120" alt="A-Legado" />

# A-Legado

**Un lector más tranquilo**

Fuentes de libros · Suscripciones · Lectura en voz alta · Lectura local · Sincronización y copia de seguridad

[![License](https://img.shields.io/badge/license-GPL--3.0-4a6fa5?style=flat-square)](LICENSE)
[![Platform](https://img.shields.io/badge/platform-Android%205.0%2B-3c8d5a?style=flat-square)](#descarga)
[![Version](https://img.shields.io/badge/version-3.4.3-c08a3e?style=flat-square)](https://github.com/looomix/A-Legado)
[![Build](https://img.shields.io/badge/build-GitHub%20Actions-6e6e6e?style=flat-square)](../../actions)

<sub>[简体中文](README.md) | [English](README.en.md) | [繁體中文](README.zh-TW.md) | [Français](README.fr.md) | [Deutsch](README.de.md) | **Español** | [Português](README.pt.md) | [日本語](README.ja.md) | [한국어](README.ko.md) | [Русский](README.ru.md) | [हिन्दी](README.hi.md)</sub>

</div>

---

## Presentación

A-Legado es un lector local para Android basado en una arquitectura optimizada del proyecto de código abierto [gedoor/legado](https://github.com/gedoor/legado). La app no ofrece libros ni contenido audiovisual: solo aporta análisis de reglas, composición y renderizado, lectura en voz alta y gestión de datos. Las fuentes de libros y suscripciones las importa el usuario, el contenido procede de sitios de terceros configurados por el usuario y todos los datos permanecen en el dispositivo.

La interfaz sigue un sistema visual de «papel cálido + noche de tinta + dorado», incluye varias fuentes de código abierto y usa la fuente del sistema de forma predeterminada.

## Características

**Fuentes de libros y suscripciones**

- Fuentes de libros y de suscripción personalizadas, con grupos, orden, búsqueda y gestión por selección múltiple; importación/exportación con deduplicación automática
- Depuración paso a paso de fuentes, con copia de respuestas sin procesar y registros de depuración; el registro incluye el tiempo de cada paso
- Reglas de índice, sustitución/limpieza y diccionario configurables, exportadas junto con las copias de seguridad

**Verificación por lotes**

- En la gestión de fuentes, pasa a selección múltiple (incluido «seleccionar todo») y pulsa «Verificar selección» para comprobar por lotes dominio / búsqueda / descubrimiento / detalles / índice / cuerpo
- Tiempo de espera por fuente y «Omitir si aparece verificación web» (activado por defecto); la verificación bloquea el audio y el vídeo web, sin que aparezcan vídeos
- Si la verificación tiene éxito se conserva la fuente y se limpian errores antiguos en los comentarios; con «Preguntar cómo tratar las fuentes no válidas tras verificar» activado, al terminar se muestra un informe clasificado por causa de fallo
- La página «Informe de verificación» filtra por causa, desactiva o elimina por lotes y exporta el informe; todas las acciones se pueden deshacer
- El filtro «No válidas» solo se compara con el grupo de la fuente, por lo que un nombre, una URL o un comentario que contenga esa palabra no se marca por error

**Lectura y lectura en voz alta**

- Animaciones de cambio de página, fuentes y tamaños, interlineado y espaciado de párrafo, fondos y modo nocturno; libros locales epub / txt / umd y caché sin conexión
- TTS del sistema y TTS HTTP en línea; el TTS en línea admite varias voces (variable `speakVoice`, asignación de voces por personaje) y un número de párrafos prealmacenados del siguiente capítulo
- Las teclas multimedia del auricular / Bluetooth controlan reproducir-pausa, párrafo anterior / siguiente y capítulo anterior / siguiente

**Estadísticas, notas y temas**

- La página de historial muestra la lectura de hoy, el avance del objetivo diario, un gráfico de barras de 7 días, los días activos y la racha, y los 5 libros con más tiempo
- Notas de lectura: extractos y anotaciones, consulta por libro, compartir, editar/eliminar y exportar a Markdown
- 10 temas predefinidos con colores e imágenes de fondo personalizables; los paquetes de temas se pueden exportar / importar

**Tipografía y fuentes**

- La fuente de la interfaz sigue el sistema de forma predeterminada (cambiar la fuente de la ROM actualiza toda la interfaz); se puede cambiar a la Inter integrada con pesos normal / seminegrita
- Los títulos y números usan Newsreader / JetBrains Mono; la fuente china de lectura integrada es LXGW WenKai y se descomprime automáticamente en el primer inicio

**Idiomas**

- Cambio de idioma en cualquier momento y efecto inmediato: seguir el sistema + inglés, chino simplificado, chino tradicional, francés, alemán, español, portugués, japonés, coreano, ruso e hindi — 11 idiomas en total
- Al seguir el sistema se reconocen automáticamente las variantes regionales (chino simplificado / tradicional, portugués de Brasil / de Europa); los idiomas no admitidos vuelven al inglés

**Datos y seguridad**

- Sin servidor, sin telemetría, sin anuncios y sin SDK de analítica
- Copia de seguridad WebDAV y local; vista previa del número de registros antes de restaurar; las escrituras en la base de datos usan una sola transacción con reversión
- En tabletas (sw600dp), estantería y panel de ajustes en dos columnas; la estantería admite una cuadrícula compacta

## Descarga

| Paquete | ABI | Dispositivos |
| --- | --- | --- |
| `A-Legado_app_3.4.3_universal.apk` | todas | Elígelo si dudas — el de mayor tamaño |
| `A-Legado_app_3.4.3_arm64-v8a.apk` | arm64-v8a | Teléfonos actuales más comunes |
| `A-Legado_app_3.4.3_armeabi-v7a.apk` | armeabi-v7a | Dispositivos de 32 bits antiguos |
| `A-Legado_app_3.4.3_x86_64.apk` | x86_64 | Emuladores, algunas tabletas |
| `A-Legado_app_3.4.3_x86.apk` | x86 | Emuladores antiguos |

Los paquetes se publican en Assets en la página de versiones del repositorio de GitHub y requieren Android 5.0 o superior. Cada versión incluye también `SHA256SUMS.txt` y el mapeo de ofuscación `mapping-appRelease.zip`; las notas de versión indican la huella SHA-256 del certificado de firma para comprobar el origen de la descarga.

En el primer inicio la lista de fuentes está vacía: añade fuentes que tengas derecho legal a usar desde «Yo → Fuentes de libros → Importar».

## Historial de cambios

| Versión | Resumen |
| --- | --- |
| **Sin publicar** | Cambio de idioma dentro de la app: seguir el sistema + inglés, chino simplificado, chino tradicional, francés, alemán, español, portugués, japonés, coreano, ruso, hindi (11 idiomas), traducciones completadas; nuevas entradas de página oficial de versiones y correo de contacto en «Acerca de» |
| **3.4.3** | Descargo de responsabilidad bilingüe chino–inglés completo; eliminadas las entradas integradas de suscripción y uso compartido de terceros; README reorganizado |
| **3.4.2** | Corregidos los falsos positivos del filtro «No válidas» (solo por grupo); limpieza de notas de error antiguas tras verificar con éxito; el icono de inicio vuelve al diseño clásico de «lectura» |
| **3.4.1** | Informe de estado de fuentes como página independiente: filtro por causa, desactivación / eliminación por lotes, exportación y deshacer |
| **3.4** | Fuente de la interfaz que sigue el sistema y cambio a Inter integrada; verificación que omite la validación web y bloquea audio/vídeo web; estadísticas de lectura y objetivos diarios; notas de lectura; importación/exportación de paquetes de temas; lectura en voz alta con varias voces y teclas multimedia; copia de seguridad en una transacción y vista previa al restaurar |
| **3.3** | Interfaz rediseñada «papel cálido + noche de tinta + dorado»; fuentes de código abierto integradas; verificación de fuentes por lotes; publicación automática por CI |

## Compilación

Requisitos: JDK 17, Android SDK Platform 36, Gradle 8.14.4 (el wrapper está incluido).

```bash
# 1. Indicar la ruta del SDK
echo "sdk.dir=/path/to/Android/Sdk" > local.properties

# 2. Configurar la firma (opcional; sin ella se generan paquetes sin firma)
#    keystore.properties:
#      storeFile=../keystore/a-legado.jks
#      storePassword=******
#      keyAlias=alegado
#      keyPassword=******

# 3. Compilar (genera 5 paquetes: por ABI y universal)
./gradlew :app:assembleAppRelease
```

Si las dependencias se descargan lentamente en China continental, define la variable `GRADLE_CN_MIRROR=1` antes de compilar para priorizar los espejos nacionales (la CI siempre usa las fuentes oficiales). Compilación local en un paso con sumas de verificación: `powershell -File scripts\build-release.ps1`.

La única fuente de versiones es `version.properties` (`versionName` / `versionCode`), que leen tanto Gradle como la CI.

## Integración continua

| Flujo de trabajo | Disparador | Contenido |
| --- | --- | --- |
| `CI` | push, pull request | Compilar la variante release → pruebas unitarias → escaneo de huellas de marca; las comprobaciones estáticas son solo informativas |
| `Release` | push de etiquetas `v*` | Restaurar la firma → compilar 5 paquetes → reunir sumas de verificación → crear un Release y subir los archivos |

`Release` necesita estos secretos del repositorio: `KEYSTORE_BASE64`, `KEYSTORE_PASSWORD`, `KEY_ALIAS`, `KEY_PASSWORD`.

## Estructura del proyecto

```text
app/                Módulo principal (Kotlin, paquete com.alegado.reader)
modules/book/       Análisis de libros electrónicos (epub / umd)
modules/rhino/      Envoltorio del motor JS Rhino
modules/web/        Estantería web (opcional)
scripts/            Scripts de publicación
```

Las licencias y procedencias de las fuentes integradas están en `app/src/main/assets/字体说明.md`; todas son SIL Open Font License 1.1.

## Cumplimiento y descargo de responsabilidad

- Este proyecto es una **herramienta de lectura local**: no ofrece, almacena ni distribuye libros ni contenido audiovisual, y no tiene servidor de contenido; el autor no puede controlar ni revisar el contenido de sitios de terceros.
- Todas las fuentes y reglas de suscripción las importa o escribe el usuario, que debe garantizar su legalidad y la de sus propias acciones, y asume las consecuencias.
- Apoya las ediciones legales. Se prohíbe usar este software para obtener o difundir contenido infractor, eludir medidas técnicas de protección o rastrear o atacar sitios de terceros.
- Los titulares de derechos que consideren que el código, la documentación o los recursos de este repositorio infringen sus derechos pueden enviar por Issue la prueba de titularidad y la ubicación; el autor actuará conforme a la ley.

Los términos completos (indemnización del usuario, limitación de responsabilidad, licencia de código abierto y requisitos de notificación) están en el **[Descargo de responsabilidad (chino–inglés)](app/src/main/assets/disclaimer.md)**, también disponible en la app en «Yo → Acerca de → Descargo de responsabilidad». Este descargo no constituye asesoramiento jurídico.

## Agradecimientos

Este proyecto está optimizado a partir del proyecto de código abierto [gedoor/legado](https://github.com/gedoor/legado). Gracias al autor original y a los colaboradores de la comunidad, y a los autores de todas las fuentes de código abierto integradas.

## Licencia

Este proyecto contiene código derivado de un proyecto de código abierto con licencia GPL-3.0 y se distribuye en conjunto bajo **GPL-3.0**. Los avisos originales de derechos de autor y licencia se conservan en `LICENSE` y `app/src/main/assets/LICENSE.md` y no deben eliminarse; la redistribución debe cumplir las obligaciones de GPL-3.0.