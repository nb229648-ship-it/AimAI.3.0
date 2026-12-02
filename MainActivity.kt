package com.example.carromai

import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.SeekBar
import android.widget.TextView
import android.widget.Toast

class MainActivity : Activity() {
    private val bg = Color.rgb(10, 15, 18)
    private val panel = Color.rgb(20, 29, 32)
    private val green = Color.rgb(83, 230, 154)
    private val muted = Color.rgb(151, 169, 165)
    private var selectedMode = "DIRECT"
    private var power = 65

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = bg
        window.navigationBarColor = bg
        window.decorView.systemUiVisibility = 0

        val page = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(18), dp(20), dp(28))
            setBackgroundColor(bg)
        }
        val scroll = ScrollView(this).apply { isFillViewport = true; addView(page) }

        val top = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL }
        val brand = column().apply {
            addView(label("CARROM  /  AI", 12f, green, true))
            addView(label("Aim Studio", 28f, Color.WHITE, true))
        }
        top.addView(brand, LinearLayout.LayoutParams(0, -2, 1f))
        val badge = TextView(this).apply {
            text = "●  BETA"
            textSize = 11f
            setTextColor(green)
            setPadding(dp(12), dp(8), dp(12), dp(8))
            background = shape(Color.rgb(24, 59, 47), 30)
        }
        top.addView(badge)
        page.addView(top)
        page.addView(space(22))

        val hero = column().apply {
            setPadding(dp(20), dp(20), dp(20), dp(20))
            background = gradientCard()
            addView(label("LIVE SHOT ASSIST", 11f, green, true))
            addView(space(8))
            addView(label("Read the board.\nPlan your next shot.", 25f, Color.WHITE, true))
            addView(space(8))
            addView(label("A visual guide for direct and bank-shot practice.", 13f, Color.rgb(191, 210, 203), false))
            addView(space(18))
            val statusRow = LinearLayout(this@MainActivity).apply { gravity = Gravity.CENTER_VERTICAL }
            val dot = TextView(this@MainActivity).apply { text = "●"; textSize = 12f; setTextColor(green) }
            statusRow.addView(dot)
            val status = TextView(this@MainActivity).apply {
                text = "  Overlay ${if (Settings.canDrawOverlays(this@MainActivity)) "permission ready" else "permission required"}"
                textSize = 12f; setTextColor(Color.WHITE)
            }
            statusRow.addView(status)
            addView(statusRow)
        }
        page.addView(hero, matchWidth())
        page.addView(space(20))

        page.addView(sectionTitle("SHOT CONFIGURATION", "01  /  SETUP"))
        page.addView(space(10))
        val modeCard = card()
        modeCard.addView(label("Shot type", 14f, Color.WHITE, true))
        modeCard.addView(space(12))
        val modes = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        val direct = modeButton("DIRECT")
        val bank = modeButton("BANK SHOT")
        modes.addView(direct, LinearLayout.LayoutParams(0, dp(46), 1f).apply { marginEnd = dp(8) })
        modes.addView(bank, LinearLayout.LayoutParams(0, dp(46), 1f).apply { marginStart = dp(8) })
        modeCard.addView(modes)
        page.addView(modeCard, matchWidth())
        page.addView(space(12))

        val powerCard = card()
        val powerHeader = LinearLayout(this).apply { gravity = Gravity.CENTER_VERTICAL }
        powerHeader.addView(label("Striker force", 14f, Color.WHITE, true), LinearLayout.LayoutParams(0, -2, 1f))
        val powerValue = label("$power%", 16f, green, true)
        powerHeader.addView(powerValue)
        powerCard.addView(powerHeader)
        powerCard.addView(space(6))
        val seek = SeekBar(this).apply {
            max = 100; progress = power
            progressTintList = android.content.res.ColorStateList.valueOf(green)
            thumbTintList = android.content.res.ColorStateList.valueOf(green)
            progressBackgroundTintList = android.content.res.ColorStateList.valueOf(Color.rgb(55, 70, 68))
            setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                override fun onProgressChanged(seekBar: SeekBar?, value: Int, fromUser: Boolean) { power = value; powerValue.text = "$value%" }
                override fun onStartTrackingTouch(seekBar: SeekBar?) {}
                override fun onStopTrackingTouch(seekBar: SeekBar?) {}
            })
        }
        powerCard.addView(seek)
        val range = LinearLayout(this).apply { gravity = Gravity.CENTER_VERTICAL }
        range.addView(label("SOFT", 10f, muted, true), LinearLayout.LayoutParams(0, -2, 1f))
        range.addView(label("HARD", 10f, muted, true))
        powerCard.addView(range)
        page.addView(powerCard, matchWidth())
        page.addView(space(20))

        page.addView(sectionTitle("AIM ASSIST", "02  /  CONTROL"))
        page.addView(space(10))
        val start = actionButton("START FLOATING AIM GUIDE", green, Color.rgb(8, 24, 18))
        start.setOnClickListener {
            if (Settings.canDrawOverlays(this)) {
                startService(Intent(this, AimOverlayService::class.java))
                Toast.makeText(this, "Floating guide started", Toast.LENGTH_SHORT).show()
            } else {
                startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName")))
            }
        }
        page.addView(start, matchWidth(dp(54)))
        page.addView(space(10))
        val controls = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        val permission = actionButton("OVERLAY PERMISSION", Color.rgb(37, 51, 52), Color.WHITE)
        permission.setOnClickListener {
            if (!Settings.canDrawOverlays(this)) startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName")))
            else Toast.makeText(this, "Overlay permission is already enabled", Toast.LENGTH_SHORT).show()
        }
        val stop = actionButton("STOP GUIDE", Color.rgb(55, 35, 39), Color.rgb(255, 166, 166))
        stop.setOnClickListener { stopService(Intent(this, AimOverlayService::class.java)); Toast.makeText(this, "Floating guide stopped", Toast.LENGTH_SHORT).show() }
        controls.addView(permission, LinearLayout.LayoutParams(0, dp(48), 1f).apply { marginEnd = dp(5) })
        controls.addView(stop, LinearLayout.LayoutParams(0, dp(48), 1f).apply { marginStart = dp(5) })
        page.addView(controls)
        page.addView(space(20))

        val note = card()
        note.addView(label("ENGINE STATUS", 11f, green, true))
        note.addView(space(8))
        note.addView(label("Interface ready  •  Detection engine not connected", 13f, Color.WHITE, true))
        note.addView(space(5))
        note.addView(label("This build provides the redesigned controls and floating guide launcher. Automatic board recognition and physics-based shot prediction are still under development.", 12f, muted, false))
        page.addView(note, matchWidth())
        page.addView(space(18))
        page.addView(label("CARROM AIM STUDIO     •     BUILT FOR PRACTICE", 10f, muted, true).apply { gravity = Gravity.CENTER })

        setContentView(scroll)
        updateModes(direct, bank)
    }

    private fun updateModes(direct: Button, bank: Button) {
        styleMode(direct, selectedMode == "DIRECT")
        styleMode(bank, selectedMode == "BANK SHOT")
    }
    private fun modeButton(text: String): Button = Button(this).apply {
        this.text = text; textSize = 12f; typeface = Typeface.DEFAULT_BOLD; isAllCaps = false
        setOnClickListener { selectedMode = text; (parent as? LinearLayout)?.let { row -> updateModes(row.getChildAt(0) as Button, row.getChildAt(1) as Button) } }
    }
    private fun styleMode(button: Button, active: Boolean) {
        button.setTextColor(if (active) Color.rgb(8, 24, 18) else Color.WHITE)
        button.background = shape(if (active) green else Color.rgb(38, 51, 52), 14)
    }
    private fun column() = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
    private fun card() = column().apply { setPadding(dp(16), dp(16), dp(16), dp(16)); background = shape(panel, 18) }
    private fun label(text: String, size: Float, color: Int, bold: Boolean) = TextView(this).apply {
        this.text = text; textSize = size; setTextColor(color); if (bold) typeface = Typeface.DEFAULT_BOLD
    }
    private fun sectionTitle(title: String, index: String) = LinearLayout(this).apply {
        gravity = Gravity.CENTER_VERTICAL
        addView(label(title, 12f, Color.WHITE, true), LinearLayout.LayoutParams(0, -2, 1f))
        addView(label(index, 10f, muted, true))
    }
    private fun actionButton(text: String, color: Int, textColor: Int) = Button(this).apply {
        this.text = text; textSize = 11f; typeface = Typeface.DEFAULT_BOLD; isAllCaps = false
        setTextColor(textColor); background = shape(color, 14)
    }
    private fun shape(color: Int, radius: Int) = GradientDrawable().apply { setColor(color); cornerRadius = dp(radius).toFloat() }
    private fun gradientCard() = GradientDrawable(GradientDrawable.Orientation.TL_BR, intArrayOf(Color.rgb(24, 67, 52), Color.rgb(20, 39, 38))).apply { cornerRadius = dp(22).toFloat() }
    private fun space(height: Int) = View(this).apply { layoutParams = LinearLayout.LayoutParams(1, dp(height)) }
    private fun matchWidth(height: Int = -2) = LinearLayout.LayoutParams(-1, height)
    private fun dp(value: Int) = (value * resources.displayMetrics.density).toInt()
}
