package com.example.autoswipe

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.GestureDescription
import android.content.SharedPreferences
import android.graphics.Path
import android.os.Handler
import android.os.Looper
import android.view.accessibility.AccessibilityEvent

class AutoSwipeService : AccessibilityService() {

    private val handler = Handler(Looper.getMainLooper())
    private lateinit var prefs: SharedPreferences
    private var swiping = false
    private var touching = false

    private val prefListener = SharedPreferences.OnSharedPreferenceChangeListener { _, _ -> schedule() }
    private val swipeRunnable = Runnable { doSwipe() }

    override fun onServiceConnected() {
        prefs = getSharedPreferences("cfg", MODE_PRIVATE)
        prefs.registerOnSharedPreferenceChangeListener(prefListener)
        schedule()
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent) {
        if (swiping) return
        when (event.eventType) {
            AccessibilityEvent.TYPE_TOUCH_INTERACTION_START -> {
                touching = true
                handler.removeCallbacks(swipeRunnable)
            }
            AccessibilityEvent.TYPE_TOUCH_INTERACTION_END -> {
                touching = false
                schedule()
            }
        }
    }

    private fun schedule() {
        handler.removeCallbacks(swipeRunnable)
        if (!prefs.getBoolean("enabled", false) || touching) return
        val sec = prefs.getInt("seconds", 5).coerceAtLeast(1)
        handler.postDelayed(swipeRunnable, sec * 1000L)
    }

    private fun doSwipe() {
        if (!prefs.getBoolean("enabled", false)) return
        val m = resources.displayMetrics
        val w = m.widthPixels.toFloat()
        val h = m.heightPixels.toFloat()
        val p = Path()
        when (prefs.getString("dir", "up")) {
            "up" -> { p.moveTo(w * 0.5f, h * 0.75f); p.lineTo(w * 0.5f, h * 0.25f) }
            "down" -> { p.moveTo(w * 0.5f, h * 0.25f); p.lineTo(w * 0.5f, h * 0.75f) }
            "left" -> { p.moveTo(w * 0.85f, h * 0.5f); p.lineTo(w * 0.15f, h * 0.5f) }
            else -> { p.moveTo(w * 0.15f, h * 0.5f); p.lineTo(w * 0.85f, h * 0.5f) }
        }
        val g = GestureDescription.Builder()
            .addStroke(GestureDescription.StrokeDescription(p, 0, 300))
            .build()
        swiping = true
        val ok = dispatchGesture(g, object : GestureResultCallback() {
            override fun onCompleted(d: GestureDescription?) { swiping = false; schedule() }
            override fun onCancelled(d: GestureDescription?) { swiping = false; schedule() }
        }, null)
        if (!ok) { swiping = false; schedule() }
    }

    override fun onInterrupt() {}

    override fun onDestroy() {
        handler.removeCallbacks(swipeRunnable)
        if (::prefs.isInitialized) prefs.unregisterOnSharedPreferenceChangeListener(prefListener)
        super.onDestroy()
    }
}
