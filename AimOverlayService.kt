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
    private var bubble: TextView? = null
    private var panelParams: WindowManager.LayoutParams? = null
    private var bubbleParams: WindowManager.LayoutParams? = null
    private var thicknessLabel: TextView? = null

    private var selectedStyle = "Focus"

    private var dragStartX = 0
    private var dragStartY = 0
    private var dragTouchX = 0f
    private var dragTouchY = 0f

    private fun dp(v: Int) =
        (v * resources.displayMetrics.density).toInt()

    private fun rounded(
        color: Int,
        radius: Float = 18f
    ): GradientDrawable =
        GradientDrawable().apply {
            setColor(color)
            cornerRadius = radius * resources.displayMetrics.density
        }

    private fun label(
        text: String,
        size: Float,
        color: Int,
        bold: Boolean = false
    ) =
        TextView(this).apply {
            this.text = text
            textSize = size
            setTextColor(color)

            if (bold) {
                typeface = Typeface.DEFAULT_BOLD
            }

            setPadding(dp(8), dp(6), dp(8), dp(6))
        }

    private fun button(
        text: String,
        onClick: () -> Unit
    ) =
        Button(this).apply {
            this.text = text
            textSize = 12f
            isAllCaps = false
            setOnClickListener { onClick() }
        }

    private fun overlayParams(
        width: Int,
        height: Int
    ): WindowManager.LayoutParams {

        val type =
            if (Build.VERSION.SDK_INT >= 26) {
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
            } else {
                @Suppress("DEPRECATION")
                WindowManager.LayoutParams.TYPE_PHONE
            }

        return WindowManager.LayoutParams(
            width,
            height,
            type,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.END
            x = dp(12)
            y = dp(120)
        }
    }

    override fun onCreate() {
        super.onCreate()

        wm = getSystemService(WINDOW_SERVICE) as WindowManager

        // MAIN MENU

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL

            setPadding(
                dp(10),
                dp(8),
                dp(10),
                dp(10)
            )

            background = rounded(
                0xF21A1029.toInt(),
                18f
            )
        }

        // HEADER

        val header = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }

        val title = label(
            "AIMAI • CARROM",
            15f,
            0xFFFFFFFF.toInt(),
            true
        )

        title.layoutParams =
            LinearLayout.LayoutParams(0, -2, 1f)

        header.addView(title)

        header.addView(
            button("—") {
                minimizePanel()
            }
        )

        header.addView(
            button("×") {
                stopSelf()
            }
        )

        root.addView(header)

        root.addView(
            label(
                "TRAINING ASSISTANT",
                10f,
                0xFFBFA5E8.toInt(),
                true
            )
        )

        // TABS

        val tabs = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
        }

        tabs.addView(
            button("DRAWINGS") {
                showDrawings()
            },
            LinearLayout.LayoutParams(0, dp(42), 1f)
        )

        tabs.addView(
            button("ANALYSIS") {
                showAnalysis()
            },
            LinearLayout.LayoutParams(0, dp(42), 1f)
        )

        root.addView(tabs)

        // MENU BODY

        val body = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            tag = "body"
        }

        root.addView(body)

        showDrawings(body)

        // MAIN PANEL

        panelParams = overlayParams(
            dp(270),
            WindowManager.LayoutParams.WRAP_CONTENT
        )

        wm?.addView(root, panelParams)

        panel = root

        // FLOATING AIMAI BUTTON

        bubble = TextView(this).apply {

            text = "AI"
            textSize = 16f

            typeface = Typeface.DEFAULT_BOLD

            gravity = Gravity.CENTER

            setTextColor(
                0xFFFFFFFF.toInt()
            )

            background = rounded(
                0xFF20A86B.toInt(),
                28f
            )

            elevation = dp(8).toFloat()

            setOnClickListener {
                restorePanel()
            }
        }

        bubbleParams = overlayParams(
            dp(54),
            dp(54)
        )

        bubbleParams?.y = dp(180)

        bubble?.visibility = View.GONE

        wm?.addView(
            bubble,
            bubbleParams
        )

        // DRAG CONTROLS

        installDrag(
            header,
            root,
            panelParams
        )

        bubble?.let {
            installDrag(
                it,
                it,
                bubbleParams
            )
        }
    }

    // DRAGGABLE WINDOWS

    private fun installDrag(
        touchView: View,
        movedView: View,
        layoutParams: WindowManager.LayoutParams?
    ) {

        touchView.setOnTouchListener { _, event ->

            val p = layoutParams
                ?: return@setOnTouchListener false

            when (event.action) {

                MotionEvent.ACTION_DOWN -> {

                    dragStartX = p.x
                    dragStartY = p.y

                    dragTouchX = event.rawX
                    dragTouchY = event.rawY

                    true
                }

                MotionEvent.ACTION_MOVE -> {

                    p.x = (
                        dragStartX +
                            dragTouchX -
                            event.rawX
                        ).toInt()

                    p.y = (
                        dragStartY +
                            event.rawY -
                            dragTouchY
                        ).toInt()

                    try {
                        wm?.updateViewLayout(
                            movedView,
                            p
                        )
                    } catch (_: Exception) {
                    }

                    true
                }

                else -> false
            }
        }
    }

    // MINIMIZE MENU

    private fun minimizePanel() {

        panel?.visibility = View.GONE

        bubble?.visibility = View.VISIBLE
    }

    // OPEN MENU

    private fun restorePanel() {

        bubble?.visibility = View.GONE

        panel?.visibility = View.VISIBLE
    }

    private fun body(): LinearLayout =
        panel?.findViewWithTag("body")
            ?: LinearLayout(this)

    // DRAWINGS TAB

    private fun showDrawings() =
        showDrawings(body())

    private fun showDrawings(
        target: LinearLayout
    ) {

        target.removeAllViews()

        target.addView(
            label(
                "LINE STYLE",
                11f,
                0xFFBFA5E8.toInt(),
                true
            )
        )

        val styles = listOf(
            "Focus",
            "Glow",
            "Flow",
            "Rainbow",
            "Pulse",
            "Aurora"
        )

        styles.chunked(3).forEach { rowItems ->

            val row = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
            }

            rowItems.forEach { name ->

                val b = button(name) {

                    selectedStyle = name

                    showDrawings()
                }

                b.alpha =
                    if (selectedStyle == name) 1f
                    else 0.72f

                row.addView(
                    b,
                    LinearLayout.LayoutParams(
                        0,
                        dp(40),
                        1f
                    )
                )
            }

            target.addView(row)
        }

        // LINE THICKNESS

        target.addView(
            label(
                "LINE THICKNESS",
                11f,
                0xFFBFA5E8.toInt(),
                true
            )
        )

        thicknessLabel = label(
            "Thickness: 5",
            13f,
            0xFFFFFFFF.toInt()
        )

        target.addView(thicknessLabel)

        target.addView(
            SeekBar(this).apply {

                max = 18
                progress = 5

                setOnSeekBarChangeListener(
                    object :
                        SeekBar.OnSeekBarChangeListener {

                        override fun onProgressChanged(
                            s: SeekBar?,
                            value: Int,
                            user: Boolean
                        ) {

                            thicknessLabel?.text =
                                "Thickness: ${value.coerceAtLeast(1)}"
                        }

                        override fun onStartTrackingTouch(
                            s: SeekBar?
                        ) {
                        }

                        override fun onStopTrackingTouch(
                            s: SeekBar?
                        ) {
                        }
                    }
                )
            }
        )

        // COLLISION DISPLAY

        target.addView(
            label(
                "COLLISION DISPLAY",
                11f,
                0xFFBFA5E8.toInt(),
                true
            )
        )

        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
        }

        row.addView(
            button("Sharp") {}
        )

        row.addView(
            button("Smooth") {}
        )

        target.addView(row)

        target.addView(
            label(
                "Overlay controls are active. Live aiming lines need board/coin position detection.",
                10f,
                0xFFE8DFF5.toInt()
            )
        )
    }

    // ANALYSIS TAB

    private fun showAnalysis() {

        val target = body()

        target.removeAllViews()

        target.addView(
            label(
                "SHOT ANALYSIS",
                12f,
                0xFFBFA5E8.toInt(),
                true
            )
        )

        target.addView(
            label(
                "Board detection: not connected",
                13f,
                0xFFFFFFFF.toInt()
            )
        )

        target.addView(
            label(
                "Striker / coins: waiting for screen input",
                12f,
                0xFFE8DFF5.toInt()
            )
        )

        target.addView(
            label(
                "Recommended shot: --",
                13f,
                0xFFFFFFFF.toInt(),
                true
            )
        )

        target.addView(
            label(
                "This file adds the floating control and compact menu. It does not yet read the game screen or calculate live shots.",
                10f,
                0xFFE8DFF5.toInt()
            )
        )

        target.addView(
            button("Back to drawings") {
                showDrawings()
            }
        )
    }

    // CLEANUP

    override fun onDestroy() {

        try {
            panel?.let {
                wm?.removeView(it)
            }
        } catch (_: Exception) {
        }

        try {
            bubble?.let {
                wm?.removeView(it)
            }
        } catch (_: Exception) {
        }

        panel = null
        bubble = null

        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? {
        return null
    }
}