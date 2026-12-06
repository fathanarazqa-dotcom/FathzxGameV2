package id.fathzx.os

import android.content.ComponentName
import android.content.Context
import android.content.ServiceConnection
import android.os.IBinder
import android.content.pm.PackageManager
import id.fathzx.os.shell.FpsShellUserService
import id.fathzx.os.shell.IFpsShell
import rikka.shizuku.Shizuku

object ShellBridge {
    @Volatile private var remote: IFpsShell? = null
    @Volatile private var binding = false
    private val connection = object : ServiceConnection {
        override fun onServiceConnected(name: ComponentName?, service: IBinder?) {
            remote = service?.let { IFpsShell.Stub.asInterface(it) }
            binding = false
        }
        override fun onServiceDisconnected(name: ComponentName?) {
            remote = null
            binding = false
        }
    }

    fun isShizukuReady(): Boolean = try {
        Shizuku.pingBinder() && Shizuku.checkSelfPermission() == PackageManager.PERMISSION_GRANTED
    } catch (_: Exception) { false }

    @Synchronized
    fun bind(context: Context) {
        if (remote != null || binding || !isShizukuReady()) return
        try {
            val args = Shizuku.UserServiceArgs(
                ComponentName(context, FpsShellUserService::class.java)
            ).daemon(true)
                .processNameSuffix("fps-shell")
                .tag("fathzx-os-fps-shell")
                .version(1)
            binding = true
            Shizuku.bindUserService(args, connection)
        } catch (_: Exception) { binding = false }
    }

    fun exec(vararg args: String): String? = try {
        remote?.exec(args)
    } catch (_: Exception) {
        remote = null
        null
    }
}
