package com.example.advolumehelper

import android.accessibilityservice.AccessibilityService
import android.media.AudioManager
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo

class AdYouTubeService : AccessibilityService() {
    private lateinit var audio: AudioManager
    private val prefs by lazy { getSharedPreferences(PREFS, MODE_PRIVATE) }
    private var inAd = false
    private var lastClickAt = 0L

    override fun onServiceConnected() {
        audio = getSystemService(AUDIO_SERVICE) as AudioManager
        prefs.registerOnSharedPreferenceChangeListener(listener)
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event?.packageName?.toString() != YOUTUBE) return
        val root = rootInActiveWindow ?: return
        val labels = ArrayList<String>()
        collectLabels(root, labels)
        val adNow = labels.any(::looksLikeAd)
        if (prefs.getBoolean(REDUCE, false)) {
            if (adNow && !inAd) beginAd()
            else if (!adNow && inAd) restoreVolume()
        } else if (inAd) restoreVolume()
        if (prefs.getBoolean(SKIP, false) && adNow) {
            val now = System.currentTimeMillis()
            if (now - lastClickAt > 2500 && clickSkip(root)) lastClickAt = now
        }
        root.recycle()
    }

    private fun beginAd() {
        inAd = true
        if (prefs.getInt(SAVED, -1) < 0) {
            prefs.edit().putInt(SAVED, audio.getStreamVolume(AudioManager.STREAM_MUSIC)).apply()
        }
        val target = prefs.getInt(LEVEL, 2).coerceIn(0, audio.getStreamMaxVolume(AudioManager.STREAM_MUSIC))
        audio.setStreamVolume(AudioManager.STREAM_MUSIC, target, 0)
    }

    private fun restoreVolume() {
        val saved = prefs.getInt(SAVED, -1)
        if (saved >= 0) audio.setStreamVolume(AudioManager.STREAM_MUSIC, saved, 0)
        prefs.edit().remove(SAVED).apply()
        inAd = false
    }

    private fun collectLabels(node: AccessibilityNodeInfo, out: MutableList<String>) {
        node.text?.toString()?.let(out::add)
        node.contentDescription?.toString()?.let(out::add)
        for (i in 0 until node.childCount) node.getChild(i)?.let { child -> collectLabels(child, out); child.recycle() }
    }

    private fun looksLikeAd(raw: String): Boolean {
        val s = raw.trim().lowercase()
        return s == "ad" || s == "advertisement" || s.contains("sponsored") ||
            s.matches(Regex(".*\\b(ad|advertisement)\\s*(\\d+\\s*(of|/)\\s*\\d+)?\\b.*")) ||
            s.contains("ends in") && s.contains("second") || s.contains("skip in")
    }

    private fun clickSkip(node: AccessibilityNodeInfo): Boolean {
        val label = (node.text?.toString() ?: "") + " " + (node.contentDescription?.toString() ?: "")
        val isSkipLabel = label.trim().matches(Regex("(?i)\\s*skip(?:\\s+ads?)?\\s*"))
        if (isSkipLabel && node.isVisibleToUser && node.isEnabled) {
            if (node.isClickable && node.performAction(AccessibilityNodeInfo.ACTION_CLICK)) return true
            var clickableAncestor = node.parent
            var depth = 0
            while (clickableAncestor != null && depth++ < 5) {
                val clicked = clickableAncestor.isVisibleToUser && clickableAncestor.isEnabled &&
                    clickableAncestor.isClickable && clickableAncestor.performAction(AccessibilityNodeInfo.ACTION_CLICK)
                val parent = clickableAncestor.parent
                clickableAncestor.recycle()
                if (clicked) { parent?.recycle(); return true }
                clickableAncestor = parent
            }
        }
        for (i in 0 until node.childCount) {
            val child = node.getChild(i) ?: continue
            val clicked = clickSkip(child)
            child.recycle()
            if (clicked) return true
        }
        return false
    }

    private val listener = android.content.SharedPreferences.OnSharedPreferenceChangeListener { _, key ->
        if ((key == REDUCE && !prefs.getBoolean(REDUCE, false)) || key == SKIP && !prefs.getBoolean(SKIP, false)) {
            if (key == REDUCE) restoreVolume()
        }
    }

    override fun onInterrupt() { if (::audio.isInitialized) restoreVolume() }
    override fun onDestroy() {
        if (::audio.isInitialized) { restoreVolume(); prefs.unregisterOnSharedPreferenceChangeListener(listener) }
        super.onDestroy()
    }

    companion object {
        const val PREFS = "helper_settings"
        const val REDUCE = "reduce_volume"
        const val SKIP = "skip_ads"
        const val LEVEL = "reduced_level"
        private const val SAVED = "saved_media_volume"
        const val MAX_VOLUME = 15
        private const val YOUTUBE = "com.google.android.youtube"
    }
}
