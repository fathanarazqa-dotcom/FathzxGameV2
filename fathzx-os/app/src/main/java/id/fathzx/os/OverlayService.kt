package id.fathzx.os

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Intent
import android.content.pm.ServiceInfo
import android.graphics.PixelFormat
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import android.widget.TextView
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import kotlin.math.roundToInt

class OverlayService : Service() {
    private lateinit var windowManager: WindowManager
    private val mainHandler = Handler(Looper.getMainLooper())
    private val worker = Executors.newSingleThreadScheduledExecutor()
    private var pill: TextView? = null
    private var layoutParams: WindowManager.LayoutParams? = null
    private var expanded = false
    private var lastSample = FpsSample(null, "SurfaceFlinger", "Menunggu data")
    private var moved = false
    private var downX = 0f
    private var downY = 0f
    private var startX = 0
    private var startY = 0

    override fun onCreate() {
        super.onCreate()
        windowManager = getSystemService(WINDOW_SERVICE) as WindowManager
        startAsForeground()
        addPill()
        ShellBridge.bind(this)
        worker.scheduleWithFixedDelay({
            lastSample = SurfaceFlingerFpsReader.sample()
            mainHandler.post { renderPill() }
        }, 0, 1200, TimeUnit.MILLISECONDS)
    }

    private fun startAsForeground() {
        val manager = getSystemService(NOTIFICATION_SERVICE) as NotificationManager
        if (Build.VERSION.SDK_INT >= 26) {
            manager.createNotificationChannel(NotificationChannel("fathzx_fps", "FATHZX FPS Island", NotificationManager.IMPORTANCE_LOW))
        }
        val openApp = PendingIntent.getActivity(
            this, 0, Intent(this, MainActivity::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val builder = if (Build.VERSION.SDK_INT >= 26) Notification.Builder(this, "fathzx_fps") else Notification.Builder(this)
        val notification = builder
            .setSmallIcon(android.R.drawable.stat_notify_sync_noanim)
            .setContentTitle("FATHZX FPS Island aktif")
            .setContentText("Overlay berjalan. Buka FATHZX OS untuk menghentikan.")
            .setContentIntent(openApp)
            .setOngoing(true)
            .build()
        if (Build.VERSION.SDK_INT >= 34) {
            startForeground(41, notification, ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE)
        } else {
            startForeground(41, notification)
        }
    }

    private fun addPill() {
        val view = TextView(this).apply {
            text = "FATHZX  FPS --"
            textSize = 12.5f
            setTextColor(0xFFF5F8FF.toInt())
            typeface = Typeface.create("sans-serif-medium", Typeface.BOLD)
            setPadding(dp(16), dp(10), dp(16), dp(10))
            background = GradientDrawable(
                GradientDrawable.Orientation.LEFT_RIGHT,
                intArrayOf(0xE91A2030.toInt(), 0xE9162940.toInt())
            ).apply {
                cornerRadius = dp(28).toFloat()
                setStroke(dp(1), 0x667AD7FF)
            }
            elevation = dp(12).toFloat()
            setOnTouchListener { v, event -> handleTouch(v, event) }
        }
        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL or
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = dp(14)
            y = dp(110)
        }
        try {
            windowManager.addView(view, params)
            pill = view
            layoutParams = params
        } catch (_: Exception) { stopSelf() }
    }

    private fun handleTouch(view: View, event: MotionEvent): Boolean {
        val params = layoutParams ?: return false
        when (event.action) {
            MotionEvent.ACTION_DOWN -> {
                moved = false
                downX = event.rawX
                downY = event.rawY
                startX = params.x
                startY = params.y
                return true
            }
            MotionEvent.ACTION_MOVE -> {
                val dx = (event.rawX - downX).roundToInt()
                val dy = (event.rawY - downY).roundToInt()
                if (kotlin.math.abs(dx) + kotlin.math.abs(dy) > dp(5)) moved = true
                if (moved) {
                    params.x = (startX + dx).coerceAtLeast(0)
                    params.y = (startY + dy).coerceAtLeast(0)
                    try { windowManager.updateViewLayout(view, params) } catch (_: Exception) {}
                }
                return true
            }
            MotionEvent.ACTION_UP -> {
                if (!moved) {
                    expanded = !expanded
                    renderPill()
                    view.performClick()
                }
                return true
            }
        }
        return false
    }

    private fun renderPill() {
        val view = pill ?: return
        val value = lastSample.fps?.let { String.format(java.util.Locale.US, "%.1f", it) } ?: "--"
        val hz = try { windowManager.defaultDisplay.refreshRate.roundToInt() } catch (_: Exception) { 0 }
        view.text = if (expanded) {
            "FATHZX  •  $value FPS\nDISPLAY $hz Hz  •  ${lastSample.source}\n${lastSample.detail}\nTap to collapse  |  Drag to move"
        } else {
            "FATHZX   $value FPS"
        }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int = START_STICKY
    override fun onDestroy() {
        worker.shutdownNow()
        pill?.let { try { windowManager.removeView(it) } catch (_: Exception) {} }
        pill = null
        super.onDestroy()
    }
    override fun onBind(intent: Intent?): IBinder? = null
    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).roundToInt()
}
