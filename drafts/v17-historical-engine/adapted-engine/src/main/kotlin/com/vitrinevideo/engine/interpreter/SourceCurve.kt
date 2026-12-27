package com.vitrinevideo.engine.interpreter

import org.json.JSONArray
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.pow

/** Curves of the declared transition profiles: `[{"frame": n, "value": v}, …]` with a named easing. */
object SourceCurve {
    fun valueAt(curve: JSONArray, localFrame: Int, easing: String): Double {
        if (curve.length() == 0) return 0.0
        val first = curve.getJSONObject(0)
        if (localFrame <= first.getInt("frame")) return first.getDouble("value")
        for (index in 1 until curve.length()) {
            val a = curve.getJSONObject(index - 1)
            val b = curve.getJSONObject(index)
            val from = a.getInt("frame")
            val to = b.getInt("frame")
            if (localFrame <= to) {
                val t = ease(easing, ((localFrame - from).toDouble() / max(1, to - from)).coerceIn(0.0, 1.0), index)
                return a.getDouble("value") + (b.getDouble("value") - a.getDouble("value")) * t
            }
        }
        return curve.getJSONObject(curve.length() - 1).getDouble("value")
    }

    fun eased(easing: String, from: Double, to: Double, t: Double): Double = from + (to - from) * ease(easing, t, 1)

    private fun ease(name: String, t: Double, segment: Int): Double = when (name.lowercase()) {
        "sine_in" -> 1.0 - cos(t * PI * 0.5)
        "sine_in_out" -> 0.5 - 0.5 * cos(PI * t)
        "cubic_in_out" -> if (t < 0.5) 4.0 * t * t * t else 1.0 - (-2.0 * t + 2.0).pow(3.0) / 2.0
        "cubic_out" -> 1.0 - (1.0 - t).pow(3.0)
        "cubic_out_then_in" -> if (segment == 1) 1.0 - (1.0 - t).pow(3.0) else t * t * t
        "quintic_out" -> 1.0 - (1.0 - t).pow(5.0)
        else -> t
    }
}
