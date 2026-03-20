use tauri::{AppHandle, command, Runtime};

use crate::models::*;
use crate::Result;
use crate::AudioRouteExt;

#[command]
pub(crate) async fn set_audio_route<R: Runtime>(
    app: AppHandle<R>,
    payload: SetAudioRouteRequest,
) -> Result<SetAudioRouteResponse> {
    app.audio_route().set_audio_route(payload)
}

#[command]
pub(crate) async fn get_audio_route<R: Runtime>(
    app: AppHandle<R>,
) -> Result<GetAudioRouteResponse> {
    app.audio_route().get_audio_route()
}
