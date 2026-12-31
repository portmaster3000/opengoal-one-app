package com.oasis.deadlocked

import android.content.Context
import android.os.PowerManager
import java.io.File

// IS THE PHONE HOLDING ITS PROCESSOR BACK RIGHT NOW? (ABOUT page, read only.) Measured 2026-12-23: after two hours of test runs this phone
// held its fastest core at 2,438,400 of 4,742,400 kHz while Android's thermal status still read 0, and Deadlocked ran 19 pictures a second
// instead of 45. So both are shown: the fastest core's present limit against its real top speed (the kernel's own files, the same ones
// cool.sh reads over the cable) and Android's thermal status. Nothing is changed on the phone; if a file cannot be read the line says so.
object Heat {
    private fun num(path: String): Long? = runCatching { File(path).readText().trim().toLong() }.getOrNull()
    fun text(c: Context): String {
        val cores = File("/sys/devices/system/cpu").list { _, n -> n.matches(Regex("cpu[0-9]+")) }?.map { it.substring(3).toInt() }?.sorted() ?: emptyList()
        // the fastest core = the one with the highest top speed
        var top = 0L; var now = 0L
        for (i in cores) {
            val t = num("/sys/devices/system/cpu/cpu$i/cpufreq/cpuinfo_max_freq") ?: continue
            val n = num("/sys/devices/system/cpu/cpu$i/cpufreq/scaling_max_freq") ?: continue
            if (t > top) { top = t; now = n }
        }
        val status = runCatching { (c.getSystemService(Context.POWER_SERVICE) as PowerManager).currentThermalStatus }.getOrDefault(-1)
        val heat = when (status) { 0 -> "cool"; 1 -> "warm"; 2 -> "hot"; -1 -> "heat unknown"; else -> "very hot" }
        if (top == 0L) return "cannot read the processor limit \u00b7 phone says: $heat"
        val pct = now * 100 / top
        return if (pct >= 97) "FULL SPEED \u00b7 phone says: $heat" else "HELD BACK to $pct% by the phone \u00b7 games run slow until it cools \u00b7 phone says: $heat"
    }
}
