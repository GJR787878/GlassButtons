package com.gjr.sample

import android.app.Application
import android.content.Context
import android.util.Log
import java.io.File
import java.io.PrintWriter
import java.io.StringWriter
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * 兜底捕获未处理异常：写进 `filesDir/last-crash.txt`，下次启动直接在应用内弹出来。
 *
 * 目的不是“吞掉崩溃”，而是让没有 logcat 的验收场景也能拿到确切堆栈。
 */
object CrashCatcher {

    private const val FILE_NAME = "last-crash.txt"
    private const val TAG = "GlassCrash"

    fun install(app: Application) {
        val previous = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler { thread, error ->
            runCatching {
                val stack = StringWriter().also { buffer ->
                    PrintWriter(buffer).use { error.printStackTrace(it) }
                }.toString()
                val time = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US).format(Date())
                File(app.filesDir, FILE_NAME).writeText("$time  thread=${thread.name}\n$stack")
                Log.e(TAG, stack)
            }
            previous?.uncaughtException(thread, error)
        }
    }

    fun read(context: Context): String? =
        File(context.filesDir, FILE_NAME).takeIf { it.exists() }?.readText()

    fun clear(context: Context) {
        File(context.filesDir, FILE_NAME).delete()
    }
}

class GlassApp : Application() {
    override fun onCreate() {
        super.onCreate()
        CrashCatcher.install(this)
    }
}
