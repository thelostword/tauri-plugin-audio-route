import { invoke } from '@tauri-apps/api/core'

/**
 * 音频输出路由
 * - speaker: 扬声器（外放）
 * - earpiece: 听筒（贴耳收听）
 */
export type AudioRoute = 'speaker' | 'earpiece';

/**
 * 设置音频输出路由，将 WebView 视频播放声音切换到扬声器或听筒。
 *
 * @param route - 目标路由：'speaker'（扬声器）或 'earpiece'（听筒）
 * @returns Promise，包含操作是否成功及消息
 *
 * @example
 * // 切换到听筒播放
 * await setAudioRoute('earpiece');
 *
 * @example
 * // 切换回扬声器播放
 * await setAudioRoute('speaker');
 */
export async function setAudioRoute(route: AudioRoute): Promise<{ success: boolean; message?: string }> {
  return await invoke<{ success: boolean; message?: string }>('plugin:audio-route|set_audio_route', {
    payload: { route },
  });
}

/**
 * 获取当前音频输出路由。
 *
 * @returns Promise，包含当前路由（'speaker' | 'earpiece' | 'unknown'）及操作状态
 *
 * @example
 * const { route } = await getAudioRoute();
 * console.log('Current audio route:', route);
 */
export async function getAudioRoute(): Promise<{ success: boolean; route?: AudioRoute | 'unknown'; message?: string }> {
  return await invoke<{ success: boolean; route?: AudioRoute | 'unknown'; message?: string }>('plugin:audio-route|get_audio_route');
}

