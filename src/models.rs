use serde::{Deserialize, Serialize};

/// 音频输出路由
#[derive(Debug, Clone, Deserialize, Serialize)]
#[serde(rename_all = "camelCase")]
pub enum AudioRoute {
  /// 扬声器（外放）
  Speaker,
  /// 听筒（听筒播放）
  Earpiece,
}

#[derive(Debug, Deserialize, Serialize)]
#[serde(rename_all = "camelCase")]
pub struct SetAudioRouteRequest {
  pub route: AudioRoute,
}

#[derive(Debug, Clone, Default, Deserialize, Serialize)]
#[serde(rename_all = "camelCase")]
pub struct SetAudioRouteResponse {
  pub success: bool,
  pub message: Option<String>,
}

#[derive(Debug, Clone, Default, Deserialize, Serialize)]
#[serde(rename_all = "camelCase")]
pub struct GetAudioRouteResponse {
  pub success: bool,
  pub route: Option<String>,
  pub message: Option<String>,
}
