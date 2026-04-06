package com.plugin.audio_route

import android.app.Activity
import android.content.Context
import android.media.AudioDeviceInfo
import android.media.AudioManager
import android.os.Build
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
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                        val earpiece = audioManager.availableCommunicationDevices
                            .firstOrNull { it.type == AudioDeviceInfo.TYPE_BUILTIN_EARPIECE }
                        if (earpiece == null) {
                            val ret = JSObject()
                            ret.put("success", false)
                            ret.put("message", "Earpiece device not available")
                            invoke.resolve(ret)
                            return
                        }
                        audioManager.setCommunicationDevice(earpiece)
                    } else {
                        @Suppress("DEPRECATION")
                        audioManager.mode = AudioManager.MODE_IN_COMMUNICATION
                        @Suppress("DEPRECATION")
                        audioManager.isSpeakerphoneOn = false
                    }
                }
                "speaker" -> {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                        val speaker = audioManager.availableCommunicationDevices
                            .firstOrNull { it.type == AudioDeviceInfo.TYPE_BUILTIN_SPEAKER }
                        if (speaker == null) {
                            val ret = JSObject()
                            ret.put("success", false)
                            ret.put("message", "Speaker device not available")
                            invoke.resolve(ret)
                            return
                        }
                        audioManager.setCommunicationDevice(speaker)
                    } else {
                        @Suppress("DEPRECATION")
                        audioManager.mode = AudioManager.MODE_IN_COMMUNICATION
                        @Suppress("DEPRECATION")
                        audioManager.isSpeakerphoneOn = true
                    }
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
            val routeName: String = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                when (audioManager.communicationDevice?.type) {
                    AudioDeviceInfo.TYPE_BUILTIN_EARPIECE -> "earpiece"
                    AudioDeviceInfo.TYPE_BUILTIN_SPEAKER -> "speaker"
                    else -> "unknown"
                }
            } else {
                @Suppress("DEPRECATION")
                val mode = audioManager.mode
                @Suppress("DEPRECATION")
                val isSpeakerOn = audioManager.isSpeakerphoneOn
                when {
                    mode == AudioManager.MODE_IN_COMMUNICATION && isSpeakerOn -> "speaker"
                    mode == AudioManager.MODE_IN_COMMUNICATION && !isSpeakerOn -> "earpiece"
                    else -> "unknown"
                }
            }

            val ret = JSObject()
            ret.put("success", true)
            ret.put("route", routeName)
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
