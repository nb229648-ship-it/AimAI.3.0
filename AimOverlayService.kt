package com.example.carromai

import android.app.Service
import android.content.Intent
import android.graphics.PixelFormat
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.os.IBinder
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import android.widget.Button
import android.widget.LinearLayout
import android.widget.SeekBar
import android.widget.TextView

class AimOverlayService : Service() {
    private var wm: WindowManager? = null
    private var panel: LinearLayout? = null
    private var params: WindowManager.LayoutParams? = null
    private var thicknessLabel: TextView? = null
    private var selectedStyle = "Focus"

    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()

    private fun rounded(color: Int, radius: Float = 18f): GradientDrawable =
        GradientDrawable().apply { setColor(color); cornerRadius = radius * resources.displayMetrics.density }

    private fun label(text: String, size: Float, color: Int, bold: Boolean = false) =
        TextView(this).apply {
            this.text = text
            textSize = size
            setTextColor(color)
            if (bold) typeface = Typeface.DEFAULT_BOLD
            setPadding(dp(8), dp(6), dp(8), dp(6))
        }

    private fun button(text: String, onClick: () -> Unit) =
        Button(this).apply {
            this.text = text
            textSize = 12f
            isAllCaps = false
            setOnClickListener { onClick() }
        }

    override fun onCreate() {
        super.onCreate()
        wm = getSystemService(WINDOW_SERVICE) as WindowManager

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(12), dp(10), dp(12), dp(12))
            background = rounded(0xF21A1029.toInt(), 20f)
        }
        val header = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        val title = label("AIMAI  •  CARROM", 16f, 0xFFFFFFFF.toInt(), true)
        title.layoutParams = LinearLayout.LayoutParams(0, -2, 1f)
        header.addView(title)
        header.addView(button("×") { stopSelf() })
        root.addView(header)

        val subtitle = label("TRAINING ASSISTANT", 10f, 0xFFBFA5E8.toInt(), true)
        root.addView(subtitle)

        val tabs = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        tabs.addView(button("DRAWINGS") { showDrawings() })
        tabs.addView(button("ANALYSIS") { showAnalysis() })
        root.addView(tabs)

        val body = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            tag = "body"
        }
        root.addView(body)
        showDrawings(body)

        val drag = View.OnTouchListener { _, event ->
            val p = params ?: return@OnTouchListener false
            when (event.action) {
                MotionEvent.ACTION_DOWN -> {
                    p.x0 = p.x; p.y0 = p.y
                    p.touchX = event.rawX; p.touchY = event.rawY
                    true
                }
                MotionEvent.ACTION_MOVE -> {
                    p.x = (p.x0 + p.touchX - event.rawX).toInt()
                    p.y = (p.y0 + event.rawY - p.touchY).toInt()
                    wm?.updateViewLayout(root, p)
                    true
                }
                else -> false
            }
        }
        header.setOnTouchListener(drag)

        val type = if (Build.VERSION.SDK_INT >= 26)
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
        else @Suppress("DEPRECATION") WindowManager.LayoutParams.TYPE_PHONE

        params = WindowManager.LayoutParams(
            dp(290), WindowManager.LayoutParams.WRAP_CONTENT, type,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT
        ).apply { gravity = Gravity.TOP or Gravity.END; x = dp(12); y = dp(120) }
        wm?.addView(root, params)
        panel = root
    }

    private fun body(): LinearLayout = panel?.findViewWithTag("body") ?: LinearLayout(this)

    private fun showDrawings() = showDrawings(body())

    private fun showDrawings(target: LinearLayout) {
        target.removeAllViews()
        target.addView(label("LINE STYLE", 11f, 0xFFBFA5E8.toInt(), true))
        val styles = listOf("Focus", "Glow", "Flow", "Rainbow", "Pulse", "Aurora")
        styles.chunked(3).forEach { rowItems ->
            val row = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
            rowItems.forEach { name ->
                val b = button(name) {
                    selectedStyle = name
                    showDrawings()
                }
                b.alpha = if (selectedStyle == name) 1f else 0.72f
                row.addView(b, LinearLayout.LayoutParams(0, dp(44), 1f))
            }
            target.addView(row)
        }
        target.addView(label("LINE THICKNESS", 11f, 0xFFBFA5E8.toInt(), true))
        thicknessLabel = label("Thickness: 5", 13f, 0xFFFFFFFF.toInt())
        target.addView(thicknessLabel)
        target.addView(SeekBar(this).apply {
            max = 18; progress = 5
            setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                override fun onProgressChanged(s: SeekBar?, value: Int, user: Boolean) {
                    thicknessLabel?.text = "Thickness: ${value.coerceAtLeast(1)}"
                }
                override fun onStartTrackingTouch(s: SeekBar?) {}
                override fun onStopTrackingTouch(s: SeekBar?) {}
            })
        })
        target.addView(label("Collision display", 11f, 0xFFBFA5E8.toInt(), true))
        val row = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        row.addView(button("Sharp") { })
        row.addView(button("Smooth") { })
        target.addView(row)
        target.addView(label("Visual controls are ready. Live board detection is the next development stage.", 11f, 0xFFE8DFF5.toInt()))
    }

    private fun showAnalysis() {
        val target = body()
        target.removeAllViews()
        target.addView(label("SHOT ANALYSIS", 12f, 0xFFBFA5E8.toInt(), true))
        target.addView(label("Board detection: not connected", 13f, 0xFFFFFFFF.toInt()))
        target.addView(label("Striker / coins: waiting for screen input", 12f, 0xFFE8DFF5.toInt()))
        target.addView(label("Recommended shot: --", 13f, 0xFFFFFFFF.toInt(), true))
        target.addView(label("This build provides visual controls only. It does not capture the game screen or perform shots.", 11f, 0xFFE8DFF5.toInt()))
        target.addView(button("Back to drawings") { showDrawings() })
    }

    override fun onDestroy() {
        panel?.let { try { wm?.removeView(it) } catch (_: Exception) {} }
        panel = null
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    private var WindowManager.LayoutParams.x0: Int
        get() = (this as? Any)?.let { dragX } ?: 0
        set(value) { dragX = value }
    private var WindowManager.LayoutParams.y0: Int
        get() = dragY
        set(value) { dragY = value }
    private var WindowManager.LayoutParams.touchX: Float
        get() = dragTouchX
        set(value) { dragTouchX = value }
    private var WindowManager.LayoutParams.touchY: Float
        get() = dragTouchY
        set(value) { dragTouchY = value }
    private var dragX = 0
    private var dragY = 0
    private var dragTouchX = 0f
    private var dragTouchY = 0f
}
