# Escudo Spam

[🇺🇸 English](README.md) | [🇧🇷 Português (BR)](README.pt-BR.md) | **🇪🇸 Español**

Bloqueador local y ligero (~77 KB) de llamadas de telemarketing y spam para Android (API 29+), construido sobre la API oficial `CallScreeningService`, sin dependencias externas y con **0 permisos solicitados**.

---

## Capturas de Pantalla (v1.5)

| Escudo y Resumen (7 días) | Reglas, Simulador y Copia |
| :---: | :---: |
| <img src="docs/preview-es-1.png" alt="Escudo Spam v1.5 — Pestaña Escudo" width="260" /> | <img src="docs/preview-es-2.png" alt="Escudo Spam v1.5 — Pestaña Reglas" width="260" /> |

| Listas y Números Bloqueados | Ajustes, Tema e Idiomas |
| :---: | :---: |
| <img src="docs/preview-es-3.png" alt="Escudo Spam v1.5 — Pestaña Listas" width="260" /> | <img src="docs/preview-es-4.png" alt="Escudo Spam v1.5 — Pestaña Ajustes" width="260" /> |

---

## Transparencia y Desarrollo

Este proyecto fue creado con **ayuda de IA** para resolver una molestia real del día a día (llamadas diarias de telemarketing sin querer dar acceso a los contactos ni a internet a apps cerradas de identificación de llamadas).

Por eso, el código se mantiene intencionalmente **pequeño y fácil de auditar**:
- Solo **6 archivos Java puros** (`MainActivity`, `UiKit`, `SpamCallScreeningService`, `SpamEvaluator`, `SpamRulesEngine`, `SpamPrefs`)
- **Sin bibliotecas de terceros**, sin dependencias pesadas de Gradle, sin analíticas y sin rastreadores
- **0 permisos** en `AndroidManifest.xml` — el propio sistema Android garantiza que la app no puede acceder a la red ni a tus contactos

Revisiones de código, reportes de errores y pull requests son bienvenidos.

## Descarga (APK listo)

Descarga el APK firmado directamente desde [**Releases**](https://github.com/RixusDev/escudo-spam/releases/latest):

1. Descarga `escudo-spam.apk` en la release más reciente (el hash SHA-256 está incluido en las notas de la release).
2. Instálalo en tu dispositivo Android (Android 10+ / API 29+).
3. Abre **Escudo Spam** y pulsa **Activar como Bloqueador Predeterminado**.

> **Probado en:** Samsung Galaxy S23 FE (Android 16 / One UI). Debería funcionar en cualquier dispositivo con Android 10+ (API 29+), aunque los filtros nativos y políticas de batería varían según el fabricante. ¿Lo probaste en otro teléfono? Comparte tu resultado en el [Issue #14](https://github.com/RixusDev/escudo-spam/issues/14).
>
> **Idiomas y Regiones:** Interfaz nativa en **Español**, **Inglés** y **Portugués (BR)** (sigue el idioma de Android o puede cambiarse en 1 toque dentro de **Ajustes**). Funciona internacionalmente — soporta prefijos/códigos de país globales (`1800`, `44`, `34`, `0303`), códigos de área de 3 dígitos de EE. UU./Canadá (`+1 NXX...`), códigos de área brasileños de 2 dígitos (`+55`) y lista negra/blanca por coincidencia exacta o sufijo.

### Cómo actualizar

Como **Escudo Spam** funciona 100% sin conexión, no busca actualizaciones por sí solo. Para actualizar sin perder tus reglas, listas ni contadores, descarga el nuevo `escudo-spam.apk` desde [**Releases**](https://github.com/RixusDev/escudo-spam/releases/latest) e instálalo **encima de la app actual sin desinstalar** (también puedes exportar una copia de seguridad JSON antes).

#### Actualizaciones automáticas con Obtainium (manteniendo 0 permisos)

[![Obtener en Obtainium](https://img.shields.io/badge/Obtener_en-Obtainium-6A1B9A?style=for-the-badge)](https://apps.obtainium.imranr.dev/redirect?r=obtainium://add/https://github.com/RixusDev/escudo-spam)

1. Instala [Obtainium](https://github.com/ImranR98/Obtainium).
2. Pulsa el botón de arriba (o pulsa **Añadir App** y pega `https://github.com/RixusDev/escudo-spam`).
3. Obtainium te avisará cada vez que salga una nueva Release y actualizará el APK en 1 toque, manteniendo **Escudo Spam** 100% sin conexión.

### Desinstalación segura

Usa **Ajustes → Datos y Limpieza → Desinstalar y borrar todo** dentro de la app para borrar de forma segura todas las reglas, listas, historial, archivos temporales y caché antes de abrir la pantalla de información de Android para completar la desinstalación (0 permisos extra) — o desinstala normalmente desde los Ajustes de Android (`adb uninstall com.rixus.spamblocker`).

## Privacidad y Seguridad

- **Cero permisos solicitados:** no declara `INTERNET`, `READ_CONTACTS`, almacenamiento ni ubicación.
- **100% sin conexión:** todas las reglas, listas e historial permanecen localmente en `SharedPreferences` (`MODE_PRIVATE`). La exportación/importación JSON usa el selector nativo de Android (Storage Access Framework, 0 permisos).
- **Manifiesto endurecido:** `android:allowBackup="false"` y `android:debuggable="false"`.
- **Servicio protegido:** `SpamCallScreeningService` exige `android.permission.BIND_SCREENING_SERVICE` (solo el sistema Android Telecom puede invocarlo).

## Cómo funciona el filtrado de llamadas en Android (Notas importantes)

- **Requiere ser el bloqueador predeterminado:** tras instalar, abre la app y pulsa **Activar como Bloqueador Predeterminado** para que Android envíe las llamadas entrantes a `SpamCallScreeningService`.
- **El bloqueo nativo del fabricante corre primero:** si un número ya está bloqueado por la lista nativa del teléfono o el filtro del fabricante (como Samsung Smart Call), el sistema rechaza la llamada *antes* de invocar a Escudo Spam, por lo que no aparecerá en el contador ni en el historial.
- **Los contactos guardados nunca se filtran:** por diseño de privacidad en versiones actuales de Android, las llamadas de contactos guardados no se envían a apps de `CallScreeningService` de terceros. Solo se analizan números fuera de tus contactos.
- **Optimización de batería:** en dispositivos con restricciones agresivas en segundo plano (Samsung One UI *Suspensión profunda*, Xiaomi, etc.), configura **Ajustes → Aplicaciones → Escudo Spam → Batería → Sin restricciones** para responder siempre dentro del límite de 5 segundos de Android.

## Funciones

- **Interfaz organizada en 4 pestañas:**
  - **Escudo:** estado del sistema, interruptor principal, contadores **Hoy / 7 días / Total** y resumen compacto del historial (se expande al historial completo al tocarlo).
  - **Reglas:** chips interactivos para prefijos y códigos de área recomendados, bloqueo silencioso, **Simulador de Reglas** integrado y botones rápidos de **Exportar / Importar (JSON)**.
  - **Listas:** **Lista Negra** y **Lista Blanca** con chips interactivos + tarjeta de **Números Bloqueados** con botón **Permitir** en 1 toque y botón **Limpiar**.
  - **Ajustes:** **Comportamiento** (bloquear fuera de contactos, llamada repetida en 3 min, números privados/ocultos y **Excepción por horario laboral**), **Datos y Limpieza** (exportar/importar JSON, 3 botones de limpieza para temporales, caché o ambos, limpiar historial, restablecer ajustes y **Desinstalar y borrar todo**), **Apariencia e Idioma** (tema Sistema/Oscuro/Claro + selector de idioma con banderas `PT` / `EN` / `ES`) y **Acerca de** (versión, GitHub, Obtainium, licencia MIT y nota de IA).
- **Prefijos y códigos de área configurables:** bloquea cualquier prefijo o código de país global (`0303`, `1800`, `44`, `114000`), códigos de área de 3 dígitos de EE. UU./Canadá (`+1 NXX...`) y códigos brasileños de 2 dígitos (`+55`).
- **Bloquear todo fuera de contactos (opcional, 0 permisos):** bloquea desconocidos sin pedir `READ_CONTACTS`, con opción de **permitir llamada repetida en 3 min** y **excepción por horario laboral** (pausa el bloqueo de desconocidos en el horario elegido manteniendo activa la Lista Negra).

## Preguntas Frecuentes (FAQ)

### 1. ¿Cómo pruebo mis reglas de bloqueo de forma segura?
Abre la pestaña **Reglas** y usa el **Simulador de Reglas**. Escribe cualquier número (ej.: `03031234567`) o toca una prueba rápida y pulsa **Probar ahora** para ver si sería bloqueado o permitido sin hacer llamadas reales.

### 2. ¿Qué ocurre si un número está en la Lista Blanca y en la Lista Negra?
**La Lista Blanca siempre tiene prioridad.** Si un número está en tu Lista Blanca, Escudo Spam siempre permitirá la llamada, aunque coincida con la Lista Negra, códigos de área o prefijos bloqueados.

### 3. ¿Cómo hago una copia de seguridad antes de cambiar de teléfono?
Ve a **Reglas** (o **Ajustes → Datos y Limpieza**) y pulsa **Exportar reglas y listas (JSON)** para guardar el archivo donde quieras mediante el selector nativo de Android (0 permisos). En el teléfono nuevo, pulsa **Importar reglas y listas (JSON)**.

## Compilar desde el código fuente

El proyecto compila directamente con OpenJDK 17 y Android SDK (`platforms;android-35` y `build-tools;35.0.0`), sin Gradle:

```bash
KEYSTORE_PASS="elige-una-contrasena" JAVA_HOME=/ruta/a/jdk17 ANDROID_SDK_ROOT=/ruta/a/android-sdk ./build.sh
```

Para ejecutar las pruebas unitarias en Java puro sin necesitar el Android SDK:

```bash
javac --release 11 -d build/test-classes src/com/rixus/spamblocker/SpamRulesEngine.java tests/SpamRulesEngineTest.java
java -cp build/test-classes com.rixus.spamblocker.SpamRulesEngineTest
```

El script genera un APK firmado en `build/escudo-spam.apk` (creando una keystore local `escudo-spam.keystore` ignorada por Git).

> **Nota sobre la firma:** Si compilas desde el código fuente con tu propia keystore, Android no permitirá instalar ese APK encima de la Release oficial porque las firmas difieren. Exporta tus reglas en JSON, desinstala la versión anterior, instala tu compilación e importa tu copia de seguridad.

### Instalar vía ADB

```bash
adb install -r build/escudo-spam.apk
```

## Licencia

Distribuido bajo la licencia [MIT](LICENSE).
