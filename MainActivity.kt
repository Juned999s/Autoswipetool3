package com.example.autoswipe

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.view.ViewGroup
import android.widget.*

class MainActivity : Activity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val prefs = getSharedPreferences("cfg", MODE_PRIVATE)
        val pad = (20 * resources.displayMetrics.density).toInt()

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(pad, pad * 2, pad, pad)
        }
        fun text(s: String, size: Float = 16f) = TextView(this).apply { text = s; textSize = size }

        root.addView(text("Auto Swipe", 26f))
        root.addView(text("Touch na karne par itne second baad swipe hoga:").apply { setPadding(0, pad, 0, 0) })

        val secLabel = text("")
        val seek = SeekBar(this).apply {
            max = 59 // 1..60 seconds
            progress = prefs.getInt("seconds", 5) - 1
        }
        fun upd() { secLabel.text = "${seek.progress + 1} second" }
        upd()
        seek.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(s: SeekBar?, p: Int, u: Boolean) {
                upd(); prefs.edit().putInt("seconds", p + 1).apply()
            }
            override fun onStartTrackingTouch(s: SeekBar?) {}
            override fun onStopTrackingTouch(s: SeekBar?) {}
        })
        root.addView(secLabel); root.addView(seek)

        root.addView(text("Swipe ki disha:").apply { setPadding(0, pad, 0, 0) })
        val dirs = listOf("up" to "Upar", "down" to "Neeche", "left" to "Baayen", "right" to "Daayen")
        val group = RadioGroup(this)
        dirs.forEachIndexed { i, (key, label) ->
            group.addView(RadioButton(this).apply { text = label; id = 100 + i })
        }
        val cur = dirs.indexOfFirst { it.first == prefs.getString("dir", "up") }.coerceAtLeast(0)
        group.check(100 + cur)
        group.setOnCheckedChangeListener { _, id ->
            prefs.edit().putString("dir", dirs[id - 100].first).apply()
        }
        root.addView(group)

        val toggle = Switch(this).apply {
            text = "Auto swipe chalu"
            isChecked = prefs.getBoolean("enabled", false)
            setOnCheckedChangeListener { _, c -> prefs.edit().putBoolean("enabled", c).apply() }
        }
        root.addView(toggle, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply { topMargin = pad })

        val btn = Button(this).apply {
            text = "Accessibility settings kholein"
            setOnClickListener { startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)) }
        }
        root.addView(btn, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply { topMargin = pad })

        root.addView(text("Pehli baar: Accessibility settings me \"Auto Swipe\" ko chalu karein, phir yahan upar switch on karein.", 13f).apply {
            gravity = Gravity.START; setPadding(0, pad, 0, 0)
        })

        setContentView(ScrollView(this).apply { addView(root) })
    }
}
