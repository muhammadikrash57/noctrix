package com.noctrix.app.service

import android.accessibilityservice.AccessibilityService
import android.view.KeyEvent
import android.view.accessibility.AccessibilityEvent

/**
 * Listens for simultaneous Volume Up + Volume Down press to trigger Quick Capture popup.
 */
class VolumeShortcutService : AccessibilityService() {

    private var volUpPressedAt = 0L
    private var volDownPressedAt = 0L
    private val comboWindowMs = 350L

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        // No-op
    }

    override fun onInterrupt() {
        // No-op
    }

    override fun onKeyEvent(event: KeyEvent): Boolean {
        if (event.action == KeyEvent.ACTION_DOWN) {
            val now = System.currentTimeMillis()
            when (event.keyCode) {
                KeyEvent.KEYCODE_VOLUME_UP -> {
                    volUpPressedAt = now
                    if (now - volDownPressedAt <= comboWindowMs) {
                        volDownPressedAt = 0L
                        FloatingCaptureService.startOrShowPopup(this)
                        return true
                    }
                }
                KeyEvent.KEYCODE_VOLUME_DOWN -> {
                    volDownPressedAt = now
                    if (now - volUpPressedAt <= comboWindowMs) {
                        volUpPressedAt = 0L
                        FloatingCaptureService.startOrShowPopup(this)
                        return true
                    }
                }
            }
        }
        return super.onKeyEvent(event)
    }
}
