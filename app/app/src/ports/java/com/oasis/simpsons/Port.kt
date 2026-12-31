package com.oasis.simpsons

import android.view.Surface

/** The native side (native/android_window.cpp + the PC port's own start-up code). */
object Port {
    init { System.loadLibrary("oasissimpsons") }
    @JvmStatic external fun surface(surface: Surface?, width: Int, height: Int)
    @JvmStatic external fun pad(buttons: Int, axes: Int)
    @JvmStatic external fun mute(on: Boolean)
    @JvmStatic external fun env(name: String, value: String)
    @JvmStatic external fun look(options: Int)
    @JvmStatic external fun autosave(seconds: Int)
    @JvmStatic external fun playing(on: Boolean)
    @JvmStatic external fun quickSave()
    @JvmStatic external fun skip(on: Boolean)
    @JvmStatic external fun bootOver(): Boolean
    @JvmStatic external fun run(args: Array<String>): Int
}
