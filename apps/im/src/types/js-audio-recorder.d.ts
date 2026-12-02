/**
 * `js-audio-recorder` 的类型声明。
 *
 * 包内自带的 index.d.ts 是对的，但 package.json 里没有 `types` 字段，
 * TS 解析不到，项目原先用 `declare module "js-audio-recorder"` 把整个模块变成 any。
 * 这里按包内 index.d.ts 的真实公开 API 重新声明，只列实际用到的成员。
 */
declare module "js-audio-recorder" {
  export interface RecorderConfig {
    /** 采样位数 */
    sampleBits?: number;
    /** 采样率 */
    sampleRate?: number;
    /** 声道数 */
    numChannels?: number;
    /** 是否边录边播 */
    compiling?: boolean;
  }

  export interface RecorderProgressPayload {
    duration: number;
    fileSize: number;
    vol: number;
    data: DataView[];
  }

  export default class Recorder {
    /** 录音文件大小（字节） */
    fileSize: number;
    /** 录音时长（秒） */
    duration: number;
    onprocess: (duration: number) => void;
    onprogress: (payload: RecorderProgressPayload) => void;
    onplay: () => void;
    onpauseplay: () => void;
    onresumeplay: () => void;
    onstopplay: () => void;
    onplayend: () => void;

    constructor(options?: RecorderConfig);

    setOption: (options?: RecorderConfig) => void;
    initRecorder(): void;
    start(): Promise<unknown>;
    pause(): void;
    resume(): void;
    stop(): void;
    play(): void;
    getPlayTime(): number;
    pausePlay(): void;
    resumePlay(): void;
    stopPlay(): void;
    destroy(): Promise<unknown>;
    getPCMBlob(): Blob;
    getWAVBlob(): Blob;
  }
}
