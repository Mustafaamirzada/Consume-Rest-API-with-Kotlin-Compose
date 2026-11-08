package com.example.apiapplication.data.util

data class JalaliDate(val year: Int, val month: Int, val day: Int)
data class GregorianDate(val year: Int, val month: Int, val day: Int)

object JalaliCalendar {

    private val BREAKS = intArrayOf(
        -61, 9, 38, 199, 426, 686, 756, 818, 1111, 1181, 1210,
        1635, 2060, 2097, 2192, 2262, 2324, 2394, 2456, 3178
    )

    private class LeapInfo(val leap: Int, val gy: Int, val march: Int)

    private fun div(a: Int, b: Int): Int = a / b

    private fun mod(a: Int, b: Int): Int = ((a % b) + b) % b

    private fun div(a: Long, b: Long): Long = a / b

    private fun mod(a: Long, b: Long): Long = ((a % b) + b) % b

    private fun jalCal(jy: Int): LeapInfo {
        val bl = BREAKS.size
        require(jy >= BREAKS.first() && jy < BREAKS.last()) { "Invalid Jalali year $jy" }
        var leapJ = -14
        var jp = BREAKS[0]
        var jump = 0
        var i = 1
        while (i < bl) {
            val jm = BREAKS[i]
            jump = jm - jp
            if (jy < jm) break
            leapJ += div(jump, 33) * 8 + div(mod(jump, 33), 4)
            jp = jm
            i++
        }
        var n = jy - jp
        leapJ += div(n, 33) * 8 + div(mod(n, 33) + 3, 4)
        if (mod(jump, 33) == 4 && jump - n == 4) leapJ += 1
        val gy = jy + 621
        val leapG = div(gy, 4) - div((div(gy, 100) + 1) * 3, 4) - 150
        val march = 20 + leapJ - leapG
        if (jump - n < 6) n = n - jump + div(jump + 4, 33) * 33
        var leap = mod(mod(n + 1, 33) - 1, 4)
        if (leap == -1) leap = 4
        return LeapInfo(leap, gy, march)
    }

    private fun g2d(gy: Int, gm: Int, gd: Int): Int {
        var d = div((gy + div(gm - 8, 6) + 100100) * 1461, 4) +
            div(153 * mod(gm + 9, 12) + 2, 5) + gd - 34840408
        d -= div(div(gy + 100100 + div(gm - 8, 6), 100) * 3, 4)
        d += 752
        return d
    }

    fun toJdn(jy: Int, jm: Int, jd: Int): Int {
        val r = jalCal(jy)
        return g2d(r.gy, 3, r.march) + (jm - 1) * 31 - div(jm, 7) * (jm - 7) + jd - 1
    }

    fun jdnToGregorian(jdn0: Int): GregorianDate {
        val jdn = jdn0.toLong()
        var j: Long = 4 * jdn + 139361631
        j += div(div(4 * jdn + 183187720, 146097) * 3, 4) * 4 - 3908
        val i = div(mod(j, 1461), 4) * 5 + 308
        val gd = div(mod(i, 153), 5) + 1
        val gm = mod(div(i, 153), 12) + 1
        val gy = div(j, 1461) - 100100 + div(8L - gm, 6)
        return GregorianDate(gy.toInt(), gm.toInt(), gd.toInt())
    }

    fun toGregorian(jy: Int, jm: Int, jd: Int): GregorianDate =
        jdnToGregorian(toJdn(jy, jm, jd))

    fun fromJdn(jdn: Int): JalaliDate {
        val gy = jdnToGregorian(jdn).year
        var jy = gy - 621
        val r = jalCal(jy)
        val jdn1f = g2d(r.gy, 3, r.march)
        var k = jdn - jdn1f
        if (k >= 0) {
            if (k <= 185) {
                val jm = 1 + div(k, 31)
                val jd = mod(k, 31) + 1
                return JalaliDate(jy, jm, jd)
            }
            k -= 186
        } else {
            jy -= 1
            k += 179
            if (r.leap == 1) k += 1
        }
        val jm = 7 + div(k, 30)
        val jd = mod(k, 30) + 1
        return JalaliDate(jy, jm, jd)
    }

    fun isLeapYear(jy: Int): Boolean = jalCal(jy).leap == 0

    fun daysInMonth(jy: Int, jm: Int): Int = when {
        jm <= 6 -> 31
        jm <= 11 -> 30
        isLeapYear(jy) -> 30
        else -> 29
    }

    fun dayOfWeek(jy: Int, jm: Int, jd: Int): Int = mod(toJdn(jy, jm, jd) + 2, 7)
}
