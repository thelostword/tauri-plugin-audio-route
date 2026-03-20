package com.plugin.audio_route

import android.app.Activity
import android.content.Context
import android.media.AudioManager
import app.tauri.annotation.Command
import app.tauri.annotation.InvokeArg
import app.tauri.annotation.TauriPlugin
import app.tauri.plugin.JSObject
import app.tauri.plugin.Plugin
import app.tauri.plugin.Invoke

@InvokeArg
class SetAudioRouteArgs {
    var route: String = "speaker"
}

@TauriPlugin
class AudioRoutePlugin(private val activity: Activity) : Plugin(activity) {

    private val audioManager: AudioManager by lazy {
        activity.getSystemService(Context.AUDIO_SERVICE) as AudioManager
    }

    @Command
    fun setAudioRoute(invoke: Invoke) {
        try {
            val args = invoke.parseArgs(SetAudioRouteArgs::class.java)
            val route = args.route.lowercase()

            when (route) {
                "earpiece" -> {
                    audioManager.mode = AudioManager.MODE_IN_COMMUNICATION
                    audioManager.isSpeakerphoneOn = false
                }
                "speaker" -> {
                    audioManager.mode = AudioManager.MODE_IN_COMMUNICATION
                    audioManager.isSpeakerphoneOn = true
                }
                else -> {
                    val ret = JSObject()
                    ret.put("success", false)
                    ret.put("message", "Invalid route: '$route'. Must be 'speaker' or 'earpiece'.")
                    invoke.resolve(ret)
                    return
                }
            }

            val ret = JSObject()
            ret.put("success", true)
            ret.put("message", "Audio route set to $route")
            invoke.resolve(ret)

        } catch (e: Exception) {
            val ret = JSObject()
            ret.put("success", false)
            ret.put("message", "Failed to set audio route: ${e.message}")
            invoke.resolve(ret)
        }
    }

    @Command
    fun getAudioRoute(invoke: Invoke) {
        try {
            val isSpeakerOn = audioManager.isSpeakerphoneOn
            val route = if (isSpeakerOn) "speaker" else "earpiece"

            val ret = JSObject()
            ret.put("success", true)
            ret.put("route", route)
            invoke.resolve(ret)

        } catch (e: Exception) {
            val ret = JSObject()
            ret.put("success", false)
            ret.put("route", "unknown")
            ret.put("message", "Failed to get audio route: ${e.message}")
            invoke.resolve(ret)
        }
    }
}
