use serde::de::DeserializeOwned;
use tauri::{plugin::PluginApi, AppHandle, Runtime};

use crate::models::*;

pub fn init<R: Runtime, C: DeserializeOwned>(
  app: &AppHandle<R>,
  _api: PluginApi<R, C>,
) -> crate::Result<AudioRouteManager<R>> {
  Ok(AudioRouteManager(app.clone()))
}

/// Access to the audio-route APIs.
pub struct AudioRouteManager<R: Runtime>(AppHandle<R>);

impl<R: Runtime> AudioRouteManager<R> {
  pub fn set_audio_route(&self, _payload: SetAudioRouteRequest) -> crate::Result<SetAudioRouteResponse> {
    Ok(SetAudioRouteResponse {
      success: false,
      message: Some("Audio route switching is not supported on desktop platforms".to_string()),
    })
  }

  pub fn get_audio_route(&self) -> crate::Result<GetAudioRouteResponse> {
    Ok(GetAudioRouteResponse {
      success: false,
      route: None,
      message: Some("Audio route is not supported on desktop platforms".to_string()),
    })
  }
}
