package id.fathzx.os

data class FpsSample(val fps: Double?, val source: String, val detail: String)

object SurfaceFlingerFpsReader {
    private val packagePattern = Regex("([A-Za-z0-9_]+(?:\\.[A-Za-z0-9_]+)+)/")

    fun sample(): FpsSample {
        val activityDump = ShellBridge.exec("dumpsys", "activity", "activities")
            ?: return FpsSample(null, "Shizuku", "Shell service belum tersambung")
        val focusLine = activityDump.lineSequence().firstOrNull {
            it.contains("mResumedActivity") || it.contains("topResumedActivity") || it.contains("mFocusedApp")
        } ?: activityDump
        val packageName = packagePattern.find(focusLine)?.groupValues?.getOrNull(1)
            ?: return FpsSample(null, "SurfaceFlinger", "Aplikasi aktif tidak terdeteksi")

        val layerDump = ShellBridge.exec("dumpsys", "SurfaceFlinger", "--list")
            ?: return FpsSample(null, "SurfaceFlinger", "Daftar layer tidak bisa dibaca")
        val layers = layerDump.lineSequence()
            .map { it.trim() }
            .filter { it.isNotEmpty() && it.contains(packageName, ignoreCase = true) }
            .sortedByDescending {
                when {
                    it.contains("SurfaceView", true) -> 3
                    it.contains("BLAST", true) -> 2
                    else -> 1
                }
            }
            .take(6)
            .toList()

        if (layers.isEmpty()) return FpsSample(null, "SurfaceFlinger", "Layer untuk $packageName tidak ditemukan")

        var best: Double? = null
        var bestLayer = ""
        for (layer in layers) {
            val latency = ShellBridge.exec("dumpsys", "SurfaceFlinger", "--latency", layer) ?: continue
            val timestamps = latency.lineSequence()
                .drop(1)
                .mapNotNull { line ->
                    val columns = line.trim().split(Regex("\\s+"))
                    columns.getOrNull(1)?.toLongOrNull()
                }
                .filter { it > 0L }
                .distinct()
                .sorted()
                .toList()
                .takeLast(40)
            if (timestamps.size < 3) continue
            val span = timestamps.last() - timestamps.first()
            if (span <= 0L) continue
            val value = (timestamps.size - 1) * 1_000_000_000.0 / span
            if (value.isFinite() && (best == null || value > best)) {
                best = value
                bestLayer = layer
            }
        }
        return if (best != null) {
            FpsSample(best, "SurfaceFlinger", bestLayer.substringAfterLast('/').take(42))
        } else {
            FpsSample(null, "SurfaceFlinger", "Timestamp frame tidak tersedia pada ROM/layer ini")
        }
    }
}
