import SwiftRs
import Tauri
import UIKit
import WebKit
import AVFoundation

class SetAudioRouteArgs: Decodable {
  let route: String
}

class AudioRoutePlugin: Plugin {
  @objc public func setAudioRoute(_ invoke: Invoke) throws {
    let args = try invoke.parseArgs(SetAudioRouteArgs.self)
    let route = args.route.lowercased()

    do {
      let audioSession = AVAudioSession.sharedInstance()

      switch route {
      case "earpiece":
        try audioSession.setCategory(.playAndRecord, mode: .default, options: [])
        try audioSession.setActive(true)
        try audioSession.overrideOutputAudioPort(.none)
        invoke.resolve([
          "success": true,
          "message": "Audio route set to earpiece"
        ])
      case "speaker":
        try audioSession.setCategory(.playAndRecord, mode: .default, options: [.defaultToSpeaker])
        try audioSession.setActive(true)
        try audioSession.overrideOutputAudioPort(.speaker)
        invoke.resolve([
          "success": true,
          "message": "Audio route set to speaker"
        ])
      default:
        invoke.resolve([
          "success": false,
          "message": "Invalid route: '\(route)'. Must be 'speaker' or 'earpiece'."
        ])
      }
    } catch {
      invoke.resolve([
        "success": false,
        "message": "Failed to set audio route: \(error.localizedDescription)"
      ])
    }
  }

  @objc public func getAudioRoute(_ invoke: Invoke) throws {
    let audioSession = AVAudioSession.sharedInstance()
    let currentRoute = audioSession.currentRoute

    var routeName = "unknown"
    for output in currentRoute.outputs {
      if output.portType == .builtInReceiver {
        routeName = "earpiece"
        break
      } else if output.portType == .builtInSpeaker {
        routeName = "speaker"
        break
      }
    }

    invoke.resolve([
      "success": true,
      "route": routeName
    ])
  }
}

@_cdecl("init_plugin_audio_route")
func initPlugin() -> Plugin {
  return AudioRoutePlugin()
}
