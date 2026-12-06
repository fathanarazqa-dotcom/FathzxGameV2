package id.fathzx.os

import android.app.Activity
import android.app.WallpaperManager
import android.content.ComponentName
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import rikka.shizuku.Shizuku

class MainActivity : Activity() {
    private lateinit var statusText: TextView
    private var pendingStart = false
    private val permissionRequestCode = 7421
    private val imageRequestCode = 7422

    private val permissionListener = Shizuku.OnRequestPermissionResultListener { requestCode, grantResult ->
        if (requestCode == permissionRequestCode) {
            if (grantResult == PackageManager.PERMISSION_GRANTED) {
                ShellBridge.bind(this)
                if (pendingStart && Settings.canDrawOverlays(this)) startOverlayNow()
            } else {
                toast("Izin Shizuku belum diberikan.")
            }
            refreshStatus()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = Color.rgb(8, 11, 19)
        window.navigationBarColor = Color.rgb(8, 11, 19)
        Shizuku.addRequestPermissionResultListener(permissionListener)
        buildUi()
        refreshStatus()
    }

    private fun buildUi() {
        val scroll = ScrollView(this).apply {
            setBackgroundColor(Color.rgb(8, 11, 19))
            clipToPadding = false
            setPadding(dp(18), dp(20), dp(18), dp(28))
        }
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
        }
        scroll.addView(root)

        val brand = TextView(this).apply {
            text = "FATHZX OS"
            textSize = 29f
            setTextColor(Color.WHITE)
            typeface = Typeface.create("sans-serif", Typeface.BOLD)
            letterSpacing = 0.08f
        }
        root.addView(brand, matchWrap())
        val subtitle = TextView(this).apply {
            text = "LIQUID SYSTEM LAB  •  PROTOTYPE 0.1"
            textSize = 10f
            letterSpacing = 0.12f
            setTextColor(0xFF8AD7FF.toInt())
            setPadding(0, dp(5), 0, dp(20))
        }
        root.addView(subtitle, matchWrap())

        val hero = card()
        hero.addView(label("A floating interface for your Vivo.", 19f, Color.WHITE, true))
        hero.addView(label("FPS Island, Shizuku bridge, liquid-glass styling, and motion wallpaper.", 13f, 0xFFB9C5D8.toInt(), false))
        root.addView(hero, matchWrap())

        val fps = card()
        fps.addView(sectionTitle("01  /  FPS ISLAND"))
        statusText = label("Checking permissions…", 12f, 0xFFB9C5D8.toInt(), false)
        statusText.setPadding(0, dp(6), 0, dp(12))
        fps.addView(statusText)
        fps.addView(actionButton("CONNECT SHIZUKU") { connectShizuku() })
        fps.addView(actionButton("ALLOW FLOATING WINDOW") { requestOverlayPermission() })
        fps.addView(actionButton("START FPS ISLAND") { startOverlay() })
        fps.addView(actionButton("STOP FPS ISLAND") {
            stopService(Intent(this, OverlayService::class.java))
            toast("FPS Island dihentikan.")
        })
        fps.addView(label("Island dapat digeser dan diketuk untuk membuka detail. Angka berasal dari timestamp layer SurfaceFlinger; jika ROM tidak menyediakan data, aplikasi menampilkan --.", 11f, 0xFF91A0B8.toInt(), false))
        root.addView(fps, matchWrap())

        val wallpaper = card()
        wallpaper.addView(sectionTitle("02  /  MOTION WALLPAPER"))
        wallpaper.addView(label("Pilih gambar, lalu jadikan live wallpaper. Gambar akan bergerak mengikuti sensor akselerometer.", 13f, 0xFFB9C5D8.toInt(), false))
        wallpaper.addView(actionButton("CHOOSE WALLPAPER IMAGE") { chooseWallpaper() })
        wallpaper.addView(actionButton("PREVIEW / APPLY MOTION WALLPAPER") { previewWallpaper() })
        wallpaper.addView(label("Prototype 0.1 menggerakkan seluruh gambar. Pemilihan area/objek terpisah akan dibuat pada iterasi berikutnya.", 11f, 0xFF91A0B8.toInt(), false))
        root.addView(wallpaper, matchWrap())

        val note = card()
        note.addView(sectionTitle("03  /  HONEST STATUS"))
        note.addView(label("FPS lintas aplikasi tidak punya API universal di Android. Pembacaan SurfaceFlinger ini best-effort, bukan jaminan uncapped render FPS. Shizuku memakai identitas shell ADB, bukan root.", 12f, 0xFFB9C5D8.toInt(), false))
        root.addView(note, matchWrap())

        setContentView(scroll)
    }

    private fun refreshStatus() {
        if (!::statusText.isInitialized) return
        val shizuku = if (ShellBridge.isShizukuReady()) "Shizuku: permission granted" else if (Shizuku.pingBinder()) "Shizuku: permission needed" else "Shizuku: not running"
        val overlay = if (Settings.canDrawOverlays(this)) "Overlay: allowed" else "Overlay: not allowed"
        statusText.text = "$shizuku\n$overlay"
    }

    private fun connectShizuku() {
        try {
            if (!Shizuku.pingBinder()) {
                startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://shizuku.rikka.app/download/")))
                toast("Jalankan Shizuku terlebih dahulu.")
                return
            }
            if (Shizuku.checkSelfPermission() == PackageManager.PERMISSION_GRANTED) {
                ShellBridge.bind(this)
                toast("Izin Shizuku sudah aktif.")
            } else {
                Shizuku.requestPermission(permissionRequestCode)
            }
        } catch (e: Exception) {
            toast("Shizuku belum siap: ${e.message ?: "unknown error"}")
        }
        refreshStatus()
    }

    private fun requestOverlayPermission() {
        if (Settings.canDrawOverlays(this)) {
            toast("Izin overlay sudah aktif.")
            return
        }
        val intent = Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName"))
        startActivityForResult(intent, 1)
    }

    private fun startOverlay() {
        pendingStart = true
        if (!Settings.canDrawOverlays(this)) {
            requestOverlayPermission()
            return
        }
        if (!ShellBridge.isShizukuReady()) {
            connectShizuku()
            if (!ShellBridge.isShizukuReady()) {
                toast("Aktifkan izin Shizuku, lalu tekan START lagi.")
                return
            }
        }
        startOverlayNow()
    }

    private fun startOverlayNow() {
        pendingStart = false
        ShellBridge.bind(this)
        val intent = Intent(this, OverlayService::class.java)
        if (Build.VERSION.SDK_INT >= 26) startForegroundService(intent) else startService(intent)
        toast("FPS Island dimulai. Buka game untuk menguji.")
    }

    private fun chooseWallpaper() {
        val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
            addCategory(Intent.CATEGORY_OPENABLE)
            type = "image/*"
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION)
        }
        startActivityForResult(intent, imageRequestCode)
    }

    private fun previewWallpaper() {
        val uri = getSharedPreferences("fathzx_os", MODE_PRIVATE).getString("wallpaper_uri", null)
        if (uri == null) {
            toast("Pilih gambar terlebih dahulu.")
            return
        }
        val intent = Intent(WallpaperManager.ACTION_CHANGE_LIVE_WALLPAPER).apply {
            putExtra(
                WallpaperManager.EXTRA_LIVE_WALLPAPER_COMPONENT,
                ComponentName(this@MainActivity, MotionWallpaperService::class.java)
            )
        }
        try {
            startActivity(intent)
        } catch (_: Exception) {
            toast("Preview live wallpaper tidak tersedia di ROM ini.")
        }
    }

    @Deprecated("Legacy result callback used for broad Android compatibility")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == imageRequestCode && resultCode == RESULT_OK) {
            val uri = data?.data ?: return
            try {
                contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
            } catch (_: Exception) {}
            getSharedPreferences("fathzx_os", MODE_PRIVATE).edit().putString("wallpaper_uri", uri.toString()).apply()
            toast("Gambar wallpaper disimpan.")
        }
        if (requestCode == 1 && pendingStart && Settings.canDrawOverlays(this)) {
            if (ShellBridge.isShizukuReady()) startOverlayNow() else connectShizuku()
        }
        refreshStatus()
    }

    override fun onResume() {
        super.onResume()
        refreshStatus()
    }

    override fun onDestroy() {
        Shizuku.removeRequestPermissionResultListener(permissionListener)
        super.onDestroy()
    }

    private fun card(): LinearLayout = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(dp(17), dp(17), dp(17), dp(17))
        background = GradientDrawable(
            GradientDrawable.Orientation.TOP_BOTTOM,
            intArrayOf(0xE51B2536.toInt(), 0xD9101725.toInt())
        ).apply {
            cornerRadius = dp(23).toFloat()
            setStroke(dp(1), 0x557AD7FF)
        }
        elevation = dp(5).toFloat()
        layoutParams = LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = dp(14) }
    }

    private fun sectionTitle(text: String) = label(text, 11f, 0xFF8AD7FF.toInt(), true).apply {
        letterSpacing = 0.12f
        setPadding(0, 0, 0, dp(8))
    }

    private fun label(text: String, size: Float, color: Int, bold: Boolean): TextView = TextView(this).apply {
        this.text = text
        textSize = size
        setTextColor(color)
        typeface = Typeface.create("sans-serif", if (bold) Typeface.BOLD else Typeface.NORMAL)
        setLineSpacing(dp(3).toFloat(), 1f)
        setPadding(0, dp(3), 0, dp(8))
    }

    private fun actionButton(text: String, action: () -> Unit): Button = Button(this).apply {
        this.text = text
        textSize = 11f
        isAllCaps = false
        setTextColor(Color.WHITE)
        typeface = Typeface.create("sans-serif-medium", Typeface.BOLD)
        background = GradientDrawable(
            GradientDrawable.Orientation.LEFT_RIGHT,
            intArrayOf(0xFF234A70.toInt(), 0xFF26345B.toInt())
        ).apply { cornerRadius = dp(15).toFloat() }
        setPadding(dp(12), dp(4), dp(12), dp(4))
        setOnClickListener { action() }
        layoutParams = LinearLayout.LayoutParams(-1, dp(48)).apply { topMargin = dp(6); bottomMargin = dp(4) }
    }

    private fun matchWrap() = LinearLayout.LayoutParams(-1, -2)
    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()
    private fun toast(message: String) = Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
}
