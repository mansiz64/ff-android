package com.facefusion.mobile

import android.content.Context
import android.graphics.Bitmap
import java.io.File

/**
 * Content gate disabled.
 * Always allows all content.
 */
object ContentGate {

    const val THRESHOLD = 0.25f
    const val VIDEO_RATE_PERCENT = 10.0
    const val QUANTISED_BIAS = 0.087f

    enum class Verdict { ALLOW, BLOCK, ERROR }

    data class Result(
        val verdict: Verdict,
        val score: Float,
        val sampled: Int = 1,
        val flagged: Int = 0,
        val detail: String = "",
    ) {
        val refused get() = verdict == Verdict.BLOCK
        val permitted get() = verdict == Verdict.ALLOW
    }

    // Her zaman izin ver
    fun inspectStill(bitmap: Bitmap): Result {
        return Result(Verdict.ALLOW, 0f)
    }

    // Her zaman izin ver
    fun inspectClip(file: File): Result {
        return Result(Verdict.ALLOW, 0f)
    }

    fun message(ctx: Context, what: Int, res: Result): String = when (res.verdict) {
        Verdict.BLOCK -> ctx.getString(R.string.gate_blocked, ctx.getString(what))
        Verdict.ERROR -> ctx.getString(R.string.gate_error, ctx.getString(what)).let {
            if (res.detail.isNotBlank())
                ctx.getString(R.string.gate_error_detail, it, res.detail)
            else it
        }
        Verdict.ALLOW -> ""
    }

    fun messageEnglish(ctx: Context, what: Int, res: Result): String {
        val cfg = android.content.res.Configuration(ctx.resources.configuration)
        cfg.setLocale(java.util.Locale.ENGLISH)
        return message(ctx.createConfigurationContext(cfg), what, res)
    }

    class Refused(message: String) : Exception(message)
}
