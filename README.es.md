# Escudo Spam

[🇺🇸 English](README.md) | [🇧🇷 Português (BR)](README.pt-BR.md) | **🇪🇸 Español**

[![Última Release](https://img.shields.io/github/v/release/RixusDev/escudo-spam?style=flat-square&color=2563EB)](https://github.com/RixusDev/escudo-spam/releases/latest)
[![CI Build y Pruebas](https://img.shields.io/github/actions/workflow/status/RixusDev/escudo-spam/ci.yml?branch=main&style=flat-square&label=CI)](https://github.com/RixusDev/escudo-spam/actions)
[![Android 10+](https://img.shields.io/badge/Android-10%2B%20(API%2029%2B)-3DDC84?style=flat-square&logo=android&logoColor=white)](https://github.com/RixusDev/escudo-spam/releases/latest)
[![Licencia: MIT](https://img.shields.io/badge/Licencia-MIT-blue?style=flat-square)](LICENSE)

Bloqueador local y ligero (~110 KB) de llamadas de telemarketing y spam para Android (API 29+), construido sobre la API oficial `CallScreeningService`, **sin dependencias externas**, **sin acceso a tus contactos** y con **bloqueo de llamadas 100% sin conexión**.

---

## Capturas de Pantalla (v1.6)

| Bloqueo, Pausa y Gráficos (7 días) | Reglas, Comodines y Simulador |
| :---: | :---: |
| <img src="docs/preview-es-1.png" alt="Escudo Spam v1.6 — Pestaña Bloqueo" width="260" /> | <img src="docs/preview-es-2.png" alt="Escudo Spam v1.6 — Pestaña Reglas" width="260" /> |

| Listas con Búsqueda y Bloqueados | Ajustes, Días y Actualizador |
| :---: | :---: |
| <img src="docs/preview-es-3.png" alt="Escudo Spam v1.6 — Pestaña Listas" width="260" /> | <img src="docs/preview-es-4.png" alt="Escudo Spam v1.6 — Pestaña Ajustes" width="260" /> |

---

## Transparencia y Desarrollo

Este proyecto fue creado con **ayuda de IA** para resolver una molestia real del día a día (llamadas diarias de telemarketing sin querer dar acceso a los contactos a apps cerradas de identificación de llamadas).

Por eso, el código se mantiene intencionalmente **pequeño y fácil de auditar**:
- Solo **8 archivos Java puros** (`MainActivity`, `UiKit`, `SpamCallScreeningService`, `SpamEvaluator`, `SpamRulesEngine`, `SpamPrefs`, `UpdateChecker`, `ApkUpdateProvider`)
- **Sin bibliotecas de terceros**, sin Gradle/AndroidX pesado, sin analíticas y sin rastreadores
- **Solo 2 permisos** en `AndroidManifest.xml` (`INTERNET` y `REQUEST_INSTALL_PACKAGES`), usados **exclusivamente** para comprobar e instalar Releases oficiales de GitHub con **verificación SHA-256** — nunca solicita `READ_CONTACTS`, almacenamiento ni ubicación

Revisiones de código, reportes de errores y pull requests son bienvenidos.

## Descarga (APK listo)

Descarga el APK firmado directamente desde [**Releases**](https://github.com/RixusDev/escudo-spam/releases/latest):

1. Descarga `escudo-spam.apk` en la release más reciente (incluye `escudo-spam.apk.sha256` para verificación).
2. Instálalo en tu dispositivo Android (Android 10+ / API 29+).
3. Abre **Escudo Spam** y pulsa **Activar como Bloqueador Predeterminado**.

> **Idiomas y Regiones:** Interfaz nativa en **Español**, **Inglés** y **Portugués (BR)** (sigue el idioma de Android o cambia en 1 toque dentro de **Ajustes** con banderas). Soporta prefijos globales (`900`, `800`, `1800`, `+44`, `0303`), comodines `*` (`900*`, `*4004*`), códigos de área de EE. UU./Canadá (`+1 NXX...`) y códigos brasileños (`+55`).

### Cómo actualizar

- **Actualizador integrado vía GitHub (v1.6+):** Comprueba `api.github.com/repos/RixusDev/escudo-spam/releases/latest` como máximo 1 vez cada 24h usando `ETag` (`304 Not Modified`). Cuando hay una versión nueva, un aviso te permite ver las novedades e instalar directamente dentro de la app tras **verificación automática SHA-256** (con opción alternativa por navegador). Puedes desactivarlo en **Ajustes → Acerca de**.
- **O mediante Obtainium:**

[![Obtener en Obtainium](https://img.shields.io/badge/Obtener_en-Obtainium-6A1B9A?style=for-the-badge)](https://apps.obtainium.imranr.dev/redirect?r=obtainium://add/https://github.com/RixusDev/escudo-spam)

### Desinstalación segura

Usa **Ajustes → Datos y Limpieza → Desinstalar y borrar todo** dentro de la app para borrar todas las reglas, listas, historial, archivos temporales y caché antes de abrir la pantalla de información de Android para completar la desinstalación — o desinstala normalmente desde los Ajustes de Android (`adb uninstall com.rixus.spamblocker`).

## Compatibilidad Probada

| Dispositivo | Android / Sistema | Versión | Estado | Fecha |
| :--- | :--- | :---: | :---: | :---: |
| Samsung Galaxy S23 FE | Android 16 / One UI | v1.6 | Verificado | 2026-12-28 |

¿Lo probaste en Xiaomi, Motorola, Pixel o Android 10–14? Comparte tu resultado en el [**Issue #14**](https://github.com/RixusDev/escudo-spam/issues/14) o abre un [Reporte de Compatibilidad](.github/ISSUE_TEMPLATE/compatibility.md).

## Privacidad y Seguridad

- **Bloqueo 100% sin conexión:** los números entrantes, reglas, listas e historial nunca salen de tu teléfono (`SharedPreferences`, `MODE_PRIVATE`).
- **Sin permisos de contactos, archivos ni ubicación:** la exportación/importación JSON usa el selector nativo de Android (Storage Access Framework, 0 permisos).
- **Canal de actualización auditable:** `INTERNET` + `REQUEST_INSTALL_PACKAGES` solo se conectan por HTTPS a las Releases de `RixusDev/escudo-spam` con verificación `SHA-256` y limpieza automática de caché.
- **Manifiesto endurecido:** `android:allowBackup="false"`, `android:debuggable="false"` y `SpamCallScreeningService` exige `android.permission.BIND_SCREENING_SERVICE`.

## Cómo funciona en Android (Notas importantes)

- **Requiere ser el bloqueador predeterminado:** pulsa **Activar como Bloqueador Predeterminado** para que Android envíe las llamadas entrantes a `SpamCallScreeningService`.
- **El bloqueo nativo del fabricante corre primero:** los números ya bloqueados en la app Teléfono o por Samsung Smart Call se rechazan *antes* de invocar a Escudo Spam.
- **Los contactos guardados nunca se filtran:** por diseño de privacidad de Android actual, las llamadas de contactos guardados no se envían a bloqueadores de terceros.
- **Optimización de batería:** en dispositivos con restricciones agresivas (Samsung *Suspensión profunda*, Xiaomi, etc.), configura **Ajustes → Aplicaciones → Escudo Spam → Batería → Sin restricciones**.

## Funciones

- **Interfaz en 4 pestañas con iconos vectoriales e indicador de estado:**
  - **Bloqueo:** indicador `Activo`/`Pausado`/`Apagado`, **Pausa temporal** (`30 min` / `1 hora` con reactivación automática), contadores **Hoy / 7 días / Total**, **gráfico de barras de 7 días** (toca cada barra para ver el total), **barras de motivos** e historial expandible.
  - **Reglas:** prefijos regionales (`ES`, `MX`, `US`, `UK`, `BR`), **comodines `*`** (`900*`, `*4004*`), códigos de área, modo **Solo silenciar** vs. rechazar al instante, **Simulador de Reglas** con número normalizado y acceso rápido **Exportar/Importar (JSON)**.
  - **Listas:** **búsqueda en tiempo real**, **Lista Negra** con comodines, **Lista Blanca** (máxima prioridad) y **Números Bloqueados** con botones **Permitir**, **Bloquear** y **Copiar**.
  - **Ajustes:** **Comportamiento** (bloquear fuera de contactos, llamada repetida en 3 min, privados/ocultos y **Excepción por horario laboral** con **días Lun–Dom** + **línea de tiempo 24h**), **Datos y Limpieza** (copia JSON, 3 botones para temporales/caché/ambos, limpiar historial, restablecer y **Desinstalar y borrar todo**), **Apariencia e Idioma** (tema Sistema/Oscuro/Claro + banderas `PT` / `EN` / `ES`) y **Acerca de y Actualizaciones** (comprobación automática GitHub, botón manual y Obtainium).

## Preguntas Frecuentes (FAQ)

### 1. ¿Cómo pruebo mis reglas de forma segura?
Abre **Reglas → Simulador de Reglas**, escribe cualquier número (ej.: `+34 900 123 456` o `+52 55 1234 5678`) y pulsa **Probar ahora** para ver el resultado y cómo se normalizó el número.

### 2. ¿Qué ocurre si un número está en la Lista Blanca y en la Lista Negra?
**La Lista Blanca siempre tiene prioridad**, incluso frente a comodines de la Lista Negra, códigos de área o bloqueo fuera de contactos.

### 3. ¿Cómo hago una copia de seguridad antes de cambiar de teléfono?
Ve a **Reglas** (o **Ajustes → Datos y Limpieza**) y pulsa **Exportar reglas y listas (JSON)**. En el teléfono nuevo, pulsa **Importar reglas y listas (JSON)**.

## Compilar desde el código fuente

Compila directamente con OpenJDK 17 y Android SDK (`platforms;android-35` y `build-tools;35.0.0`), sin Gradle:

```bash
KEYSTORE_PASS="elige-una-contrasena" JAVA_HOME=/ruta/a/jdk17 ANDROID_SDK_ROOT=/ruta/a/android-sdk ./build.sh
```

Ejecuta las pruebas unitarias en Java puro (**76 pruebas**, sin necesitar Android SDK):

```bash
javac --release 11 -d build/test-classes src/com/rixus/spamblocker/SpamRulesEngine.java tests/SpamRulesEngineTest.java
java -cp build/test-classes com.rixus.spamblocker.SpamRulesEngineTest
```

Consulta el historial completo de versiones en [CHANGELOG.md](CHANGELOG.md).

## Licencia

Distribuido bajo la licencia [MIT](LICENSE).
