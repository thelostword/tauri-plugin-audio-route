use serde::de::DeserializeOwned;
use tauri::{
  plugin::{PluginApi, PluginHandle},
  AppHandle, Runtime,
};

use crate::models::*;

#[cfg(target_os = "ios")]
tauri::ios_plugin_binding!(init_plugin_audio_route);

// initializes the Kotlin or Swift plugin classes
pub fn init<R: Runtime, C: DeserializeOwned>(
  _app: &AppHandle<R>,
  api: PluginApi<R, C>,
) -> crate::Result<AudioRouteManager<R>> {
  #[cfg(target_os = "android")]
  let handle = api.register_android_plugin("com.plugin.audio_route", "AudioRoutePlugin")?;
  #[cfg(target_os = "ios")]
  let handle = api.register_ios_plugin(init_plugin_audio_route)?;
  Ok(AudioRouteManager(handle))
}

/// Access to the audio-route APIs.
pub struct AudioRouteManager<R: Runtime>(PluginHandle<R>);

impl<R: Runtime> AudioRouteManager<R> {
  pub fn set_audio_route(&self, payload: SetAudioRouteRequest) -> crate::Result<SetAudioRouteResponse> {
    self
      .0
      .run_mobile_plugin("setAudioRoute", payload)
      .map_err(Into::into)
  }

  pub fn get_audio_route(&self) -> crate::Result<GetAudioRouteResponse> {
    self
      .0
      .run_mobile_plugin("getAudioRoute", ())
      .map_err(Into::into)
  }
}
