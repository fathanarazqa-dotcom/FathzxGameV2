package id.fathzx.os

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.net.Uri
import android.service.wallpaper.WallpaperService
import android.view.SurfaceHolder
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import java.io.InputStream
import kotlin.math.max

class MotionWallpaperService : WallpaperService() {
    override fun onCreateEngine(): Engine = MotionEngine()

    inner class MotionEngine : Engine(), SensorEventListener {
        private val sensorManager = getSystemService(SENSOR_SERVICE) as SensorManager
        private val sensor: Sensor? = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        private val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
        private var bitmap: Bitmap? = null
        private var offsetX = 0f
        private var offsetY = 0f
        private var targetX = 0f
        private var targetY = 0f
        private var visible = false

        override fun onCreate(surfaceHolder: SurfaceHolder) {
            super.onCreate(surfaceHolder)
            setTouchEventsEnabled(false)
            loadWallpaper()
        }

        private fun loadWallpaper() {
            val value = getSharedPreferences("fathzx_os", MODE_PRIVATE).getString("wallpaper_uri", null) ?: return
            try {
                val stream: InputStream? = contentResolver.openInputStream(Uri.parse(value))
                stream?.use { bitmap = BitmapFactory.decodeStream(it) }
            } catch (_: Exception) { bitmap = null }
        }

        override fun onVisibilityChanged(isVisible: Boolean) {
            visible = isVisible
            if (isVisible) {
                sensor?.let { sensorManager.registerListener(this, it, SensorManager.SENSOR_DELAY_GAME) }
                drawFrame()
            } else {
                sensorManager.unregisterListener(this)
            }
        }

        override fun onSurfaceChanged(holder: SurfaceHolder, format: Int, width: Int, height: Int) {
            super.onSurfaceChanged(holder, format, width, height)
            drawFrame()
        }

        override fun onSensorChanged(event: SensorEvent) {
            if (event.sensor.type != Sensor.TYPE_ACCELEROMETER) return
            targetX = (-event.values[0] * 2.8f).coerceIn(-26f, 26f)
            targetY = (event.values[1] * 2.8f).coerceIn(-26f, 26f)
            offsetX += (targetX - offsetX) * 0.22f
            offsetY += (targetY - offsetY) * 0.22f
            drawFrame()
        }

        override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit

        private fun drawFrame() {
            if (!surfaceHolder.surface.isValid) return
            var canvas: Canvas? = null
            try {
                canvas = surfaceHolder.lockCanvas()
                if (canvas != null) {
                    canvas.drawColor(Color.rgb(7, 10, 18))
                    val image = bitmap
                    if (image != null && !image.isRecycled) {
                        val scale = max(canvas.width.toFloat() / image.width, canvas.height.toFloat() / image.height)
                        val width = image.width * scale
                        val height = image.height * scale
                        val left = (canvas.width - width) / 2f + offsetX
                        val top = (canvas.height - height) / 2f + offsetY
                        canvas.drawBitmap(image, null, RectF(left, top, left + width, top + height), paint)
                    } else {
                        paint.color = Color.WHITE
                        paint.textSize = 42f
                        canvas.drawText("FATHZX MOTION", 48f, canvas.height / 2f, paint)
                        paint.color = Color.LTGRAY
                        paint.textSize = 24f
                        canvas.drawText("Pilih gambar di aplikasi FATHZX OS", 48f, canvas.height / 2f + 44f, paint)
                    }
                }
            } catch (_: Exception) {
            } finally {
                if (canvas != null) try { surfaceHolder.unlockCanvasAndPost(canvas) } catch (_: Exception) {}
            }
        }

        override fun onDestroy() {
            visible = false
            sensorManager.unregisterListener(this)
            bitmap?.recycle()
            bitmap = null
            super.onDestroy()
        }
    }
}
