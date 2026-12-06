package com.perefv.lockscreenwidget;

import android.accessibilityservice.AccessibilityService;
import android.view.accessibility.AccessibilityEvent;

/**
 * Servicio de accesibilidad cuya única función es bloquear la pantalla.
 *
 * Se usa GLOBAL_ACTION_LOCK_SCREEN (y no DevicePolicyManager.lockNow()) porque
 * lockNow() obliga a introducir el PIN/patrón en el siguiente desbloqueo,
 * mientras que esta acción equivale a pulsar el botón de encendido: la huella
 * dactilar sigue funcionando para desbloquear.
 */
public class LockAccessibilityService extends AccessibilityService {

    private static LockAccessibilityService instance;

    @Override
    protected void onServiceConnected() {
        super.onServiceConnected();
        instance = this;
    }

    @Override
    public boolean onUnbind(android.content.Intent intent) {
        instance = null;
        return super.onUnbind(intent);
    }

    @Override
    public void onDestroy() {
        instance = null;
        super.onDestroy();
    }

    @Override
    public void onAccessibilityEvent(AccessibilityEvent event) {
        // No escuchamos eventos.
    }

    @Override
    public void onInterrupt() {
    }

    /** @return true si se ha podido bloquear la pantalla. */
    public static boolean lockScreen() {
        LockAccessibilityService service = instance;
        return service != null && service.performGlobalAction(GLOBAL_ACTION_LOCK_SCREEN);
    }

    public static boolean isRunning() {
        return instance != null;
    }
}
