# Lock Screen Widget

Widget de Android de 1×1 con un botón pequeño que **apaga la pantalla** (como pulsar el botón de encendido). Después puedes **desbloquear con la huella dactilar** con normalidad.

Pensado para el Pixel 10a con Android 17 (funciona en cualquier Android 9 o superior).

## ¿Por qué la huella sigue funcionando?

Muchas apps de "bloquear pantalla" usan el permiso de *administrador de dispositivo* (`DevicePolicyManager.lockNow()`), que obliga a meter el PIN/patrón en el siguiente desbloqueo y desactiva la huella.

Esta app usa en su lugar un **servicio de accesibilidad** con la acción `GLOBAL_ACTION_LOCK_SCREEN`, que es exactamente lo mismo que pulsar el botón de encendido. Por eso la huella sigue funcionando.

El servicio **no lee ni recopila nada** de la pantalla: no escucha eventos ni tiene acceso al contenido de las ventanas. Su única función es apagar la pantalla cuando pulsas el widget. La app tampoco pide permiso de Internet.

---

## 1. Conseguir el APK

El APK se compila con **GitHub Actions**, no hace falta Android Studio ni tener nada instalado en el ordenador.

### Opción A: descargar el último build de este repo

1. Ve a la pestaña **[Actions](../../actions)** de este repositorio.
2. Abre la última ejecución con éxito (✅) del workflow **Build APK**.
3. Abajo del todo, en **Artifacts**, descarga `lock-screen-widget-apk` (necesitas haber iniciado sesión en GitHub).
4. Descomprime el `.zip`: dentro está `lock-screen-widget.apk`.

Si hay alguna versión publicada en **[Releases](../../releases)**, también puedes descargar el `.apk` directamente desde ahí, sin zip y sin iniciar sesión.

### Opción B: compilarlo tú mismo en tu cuenta de GitHub

1. Pulsa **Fork** (arriba a la derecha) para copiar el repo a tu cuenta.
2. En tu fork, ve a **Actions** y, si te lo pide, pulsa *"I understand my workflows, go ahead and enable them"*.
3. Selecciona el workflow **Build APK** → **Run workflow** → **Run workflow**.
4. Cuando termine (~3 minutos), descarga el artefacto como en la opción A.

### Opción C: compilarlo en tu ordenador (opcional)

Necesitas JDK 17, el Android SDK y Gradle 8.14:

```bash
git clone https://github.com/perefv/lock-screen-widget.git
cd lock-screen-widget
gradle assembleDebug
# El APK queda en app/build/outputs/apk/debug/app-debug.apk
```

### Publicar una release con el APK (para el dueño del repo)

```bash
git tag v0.1.0
git push origin v0.1.0
```

El workflow compila y adjunta `lock-screen-widget.apk` a una release nueva.

---

## 2. Instalar en el móvil

1. Pasa `lock-screen-widget.apk` al móvil (o descárgalo directamente desde el navegador del móvil).
2. Ábrelo desde la app **Archivos** y pulsa **Instalar**.
   - Si te lo pide, permite **instalar apps de fuentes desconocidas** para esa app (Archivos / Chrome).
   - Si Play Protect avisa de que la app es desconocida, pulsa **Más detalles → Instalar de todas formas**.

## 3. Activar el servicio de accesibilidad

1. Abre la app **Lock Screen Widget** y pulsa **Abrir ajustes de accesibilidad**.
2. Entra en **Apps descargadas** → **Lock Screen Widget** y actívalo.
3. **Si aparece en gris como "Ajuste restringido"** (normal en apps instaladas fuera de Play Store):
   1. Ve a **Ajustes → Apps → Lock Screen Widget**.
   2. Pulsa el menú **⋮** (arriba a la derecha) → **Permitir ajustes restringidos** y confirma con tu huella/PIN.
   3. Vuelve al paso 2.
4. Vuelve a la app: debe poner *✅ Servicio activado*. Puedes probarlo con **Probar: bloquear ahora**.

> Si tienes activada la **Protección avanzada** de Android, el sistema puede impedir activar servicios de accesibilidad de apps que no sean herramientas de accesibilidad. En ese caso tendrás que desactivarla para usar este widget.

## 4. Añadir el widget

1. Mantén pulsado un hueco vacío de la pantalla de inicio → **Widgets**.
2. Busca **Lock Screen Widget** y arrastra **Bloquear pantalla** donde quieras.
3. Toca el botón: la pantalla se apaga. Desbloquea con la huella. 🎉

Si al tocarlo aparece el mensaje *"Activa «Lock Screen Widget» en Ajustes → Accesibilidad"*, repite el paso 3 (a veces Android desactiva el servicio tras actualizar la app).

---

## Actualizar a una versión nueva

Cada build de GitHub Actions se firma con una clave de depuración distinta, así que para instalar una versión nueva **desinstala primero la anterior** y repite los pasos 2–4.

## Desinstalar

Ajustes → Apps → Lock Screen Widget → **Desinstalar**.

## Estructura del proyecto

```
app/src/main/
├── AndroidManifest.xml
├── java/com/perefv/lockscreenwidget/
│   ├── LockWidgetProvider.java        # El widget: al tocarlo pide bloquear
│   ├── LockAccessibilityService.java  # Ejecuta GLOBAL_ACTION_LOCK_SCREEN
│   └── MainActivity.java              # Pantalla con instrucciones y estado
└── res/                                # Layouts, iconos y textos
.github/workflows/build.yml             # Compilación en GitHub Actions
```
