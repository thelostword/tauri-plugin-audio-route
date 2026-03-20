const COMMANDS: &[&str] = &["set_audio_route", "get_audio_route"];

fn main() {
  tauri_plugin::Builder::new(COMMANDS)
    .android_path("android")
    .ios_path("ios")
    .build();
}
