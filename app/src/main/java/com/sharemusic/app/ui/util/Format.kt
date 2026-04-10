package com.sharemusic.app.ui.util

fun formatDurationSec(sec: Int?): String {
    if (sec == null || sec <= 0) return "--:--"
    val m = sec / 60
    val s = sec % 60
    return "%d:%02d".format(m, s)
}
