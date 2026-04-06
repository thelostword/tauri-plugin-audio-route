# tauri-plugin-audio-route

A Tauri plugin to switch audio output between the **speaker** (loudspeaker) and **earpiece** (receiver) for WebView video/audio playback on Android and iOS.

| Platform | Supported |
| -------- | --------- |
| Linux    | ✗         |
| Windows  | ✗         |
| macOS    | ✗         |
| Android  | ✓         |
| iOS      | ✓         |


## Install

_This plugin requires a Rust version of at least **1.77.2**_

Add the core plugin to your `Cargo.toml`:

`src-tauri/Cargo.toml`

```toml
[dependencies]
tauri-plugin-audio-route = { git = "https://github.com/thelostword/tauri-plugin-audio-route", branch = "main" }
```

Install the JavaScript guest bindings using your preferred package manager:

```sh
bun add https://github.com/thelostword/tauri-plugin-audio-route
# or
pnpm add https://github.com/thelostword/tauri-plugin-audio-route
# or
npm add https://github.com/thelostword/tauri-plugin-audio-route
# or
yarn add https://github.com/thelostword/tauri-plugin-audio-route
```

## Usage

Register the plugin with Tauri:

`src-tauri/src/lib.rs`

```rust
#[cfg_attr(mobile, tauri::mobile_entry_point)]
pub fn run() {
    tauri::Builder::default()
        .plugin(tauri_plugin_audio_route::init())
        .run(tauri::generate_context!())
        .expect("error while running tauri application");
}
```

Add the required permissions:

`src-tauri/capabilities/default.json`

```json
{
  "permissions": [
    "audio-route:default"
  ]
}
```

Then use the plugin APIs in your JavaScript/TypeScript code:

```typescript
import { setAudioRoute, getAudioRoute } from 'tauri-plugin-audio-route';

// Switch to earpiece (play audio through the phone receiver)
await setAudioRoute('earpiece');

// Switch back to speaker (play audio through the loudspeaker)
await setAudioRoute('speaker');

// Get the current audio route
const { route } = await getAudioRoute();
console.log('Current audio route:', route); // 'speaker' | 'earpiece' | 'unknown'
```

## API

### `setAudioRoute(route: AudioRoute): Promise<{ success: boolean; message?: string }>`

Sets the audio output route.

| Parameter | Type          | Description                         |
|-----------|---------------|-------------------------------------|
| `route`   | `AudioRoute`  | `'speaker'` or `'earpiece'`         |

### `getAudioRoute(): Promise<{ success: boolean; route?: AudioRoute \| 'unknown'; message?: string }>`

Returns the current audio output route.

### `AudioRoute`

```typescript
type AudioRoute = 'speaker' | 'earpiece';
```

## Platform Notes

- **Android**: On API 31+ (Android 12+), uses `AudioManager.setCommunicationDevice()` / `communicationDevice`. On older versions, uses `AudioManager` with `MODE_IN_COMMUNICATION`. Requires the `MODIFY_AUDIO_SETTINGS` permission (automatically declared by the plugin).
- **iOS**: Uses `AVAudioSession` with the `.playAndRecord` category to override the audio output port. **Important**: Your app's `Info.plist` must include `NSMicrophoneUsageDescription`, as the `.playAndRecord` category requires microphone permission declaration.
- **Desktop**: Not supported; all calls return `success: false`.

## Credits and Thanks

- [plugins-workspace](https://github.com/tauri-apps/plugins-workspace) - For showing me how to build Tauri Plugins
- This plugin was developed with the assistance of AI technology (GitHub Copilot / Claude)

