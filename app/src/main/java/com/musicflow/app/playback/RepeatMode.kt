package com.musicflow.app.playback

/** How the queue repeats. The repeat button cycles Off, then All, then One, then back to Off. */
enum class RepeatMode {
    Off,
    All,
    One,
    ;

    fun next(): RepeatMode = when (this) {
        Off -> All
        All -> One
        One -> Off
    }
}
