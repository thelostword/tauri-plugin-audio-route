use tauri::{
  plugin::{Builder, TauriPlugin},
  Manager, Runtime,
};

pub use models::*;

#[cfg(desktop)]
mod desktop;
#[cfg(mobile)]
mod mobile;

mod commands;
mod error;
mod models;

pub use error::{Error, Result};

#[cfg(desktop)]
use desktop::AudioRouteManager;
#[cfg(mobile)]
use mobile::AudioRouteManager;

/// Extensions to [`tauri::App`], [`tauri::AppHandle`] and [`tauri::Window`] to access the audio-route APIs.
pub trait AudioRouteExt<R: Runtime> {
  fn audio_route(&self) -> &AudioRouteManager<R>;
}

impl<R: Runtime, T: Manager<R>> crate::AudioRouteExt<R> for T {
  fn audio_route(&self) -> &AudioRouteManager<R> {
    self.state::<AudioRouteManager<R>>().inner()
  }
}

/// Initializes the plugin.
pub fn init<R: Runtime>() -> TauriPlugin<R> {
  Builder::new("audio-route")
    .invoke_handler(tauri::generate_handler![
        commands::set_audio_route,
        commands::get_audio_route
    ])
    .setup(|app, api| {
      #[cfg(mobile)]
      let audio_route = mobile::init(app, api)?;
      #[cfg(desktop)]
      let audio_route = desktop::init(app, api)?;
      app.manage(audio_route);
      Ok(())
    })
    .build()
}
