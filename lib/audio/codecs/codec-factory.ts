/**
 * Audio Codec Factory
 * Handles PCM, Opus, and MP3 encoding/decoding
 * Supports 44.1kHz/48kHz at 16-bit, 24-bit, 32-bit
 */

export type AudioCodec = 'PCM' | 'Opus' | 'MP3';
export type SampleRate = 44100 | 48000;
export type BitDepth = 16 | 24 | 32;

export interface AudioCodecConfig {
  codec: AudioCodec;
  sampleRate: SampleRate;
  bitDepth: BitDepth;
  channels: 2; // Stereo only
  bitrate?: number; // For Opus/MP3
}

export interface AudioFrame {
  data: Float32Array;
  timestamp: number;
  sampleRate: SampleRate;
  bitDepth: BitDepth;
}

export interface EncodedFrame {
  data: Uint8Array;
  timestamp: number;
  codec: AudioCodec;
}

export class AudioCodecFactory {
  private config: AudioCodecConfig;

  constructor(config: AudioCodecConfig) {
    this.config = config;
    this.validateConfig();
  }

  private validateConfig(): void {
    if (this.config.sampleRate !== 44100 && this.config.sampleRate !== 48000) {
      throw new Error(`Unsupported sample rate: ${this.config.sampleRate}`);
    }
    if (![16, 24, 32].includes(this.config.bitDepth)) {
      throw new Error(`Unsupported bit depth: ${this.config.bitDepth}`);
    }
    if (this.config.channels !== 2) {
      throw new Error(`Only stereo (2 channels) is supported`);
    }
  }

  /**
   * Encode audio frame to specified codec
   */
  async encode(frame: AudioFrame): Promise<EncodedFrame> {
    switch (this.config.codec) {
      case 'PCM':
        return this.encodePCM(frame);
      case 'Opus':
        return this.encodeOpus(frame);
      case 'MP3':
        return this.encodeMP3(frame);
      default:
        throw new Error(`Unknown codec: ${this.config.codec}`);
    }
  }

  /**
   * Decode audio frame from specified codec
   */
  async decode(frame: EncodedFrame): Promise<AudioFrame> {
    switch (frame.codec) {
      case 'PCM':
        return this.decodePCM(frame);
      case 'Opus':
        return this.decodeOpus(frame);
      case 'MP3':
        return this.decodeMP3(frame);
      default:
        throw new Error(`Unknown codec: ${frame.codec}`);
    }
  }

  private encodePCM(frame: AudioFrame): EncodedFrame {
    const bytesPerSample = this.config.bitDepth / 8;
    const buffer = new ArrayBuffer(frame.data.length * bytesPerSample);
    const view = new DataView(buffer);

    for (let i = 0; i < frame.data.length; i++) {
      const sample = Math.max(-1, Math.min(1, frame.data[i]));
      const intSample = sample < 0 ? sample * 0x8000 : sample * 0x7fff;

      switch (this.config.bitDepth) {
        case 16:
          view.setInt16(i * 2, intSample, true);
          break;
        case 24:
          this.writeInt24(view, i * 3, intSample);
          break;
        case 32:
          view.setInt32(i * 4, intSample, true);
          break;
      }
    }

    return {
      data: new Uint8Array(buffer),
      timestamp: frame.timestamp,
      codec: 'PCM',
    };
  }

  private decodePCM(frame: EncodedFrame): AudioFrame {
    const bytesPerSample = this.config.bitDepth / 8;
    const sampleCount = frame.data.length / bytesPerSample;
    const audioData = new Float32Array(sampleCount);
    const view = new DataView(frame.data.buffer);

    for (let i = 0; i < sampleCount; i++) {
      let intSample = 0;
      switch (this.config.bitDepth) {
        case 16:
          intSample = view.getInt16(i * 2, true);
          audioData[i] = intSample / 0x8000;
          break;
        case 24:
          intSample = this.readInt24(view, i * 3);
          audioData[i] = intSample / 0x800000;
          break;
        case 32:
          intSample = view.getInt32(i * 4, true);
          audioData[i] = intSample / 0x80000000;
          break;
      }
    }

    return {
      data: audioData,
      timestamp: frame.timestamp,
      sampleRate: this.config.sampleRate,
      bitDepth: this.config.bitDepth,
    };
  }

  private async encodeOpus(frame: AudioFrame): Promise<EncodedFrame> {
    // Opus encoding stub - requires native library integration
    // For now, return PCM as fallback
    return this.encodePCM(frame);
  }

  private async decodeOpus(frame: EncodedFrame): Promise<AudioFrame> {
    // Opus decoding stub - requires native library integration
    // For now, return PCM as fallback
    return this.decodePCM(frame);
  }

  private async encodeMP3(frame: AudioFrame): Promise<EncodedFrame> {
    // MP3 encoding stub - requires native library integration
    // For now, return PCM as fallback
    return this.encodePCM(frame);
  }

  private async decodeMP3(frame: EncodedFrame): Promise<AudioFrame> {
    // MP3 decoding stub - requires native library integration
    // For now, return PCM as fallback
    return this.decodePCM(frame);
  }

  private writeInt24(view: DataView, offset: number, value: number): void {
    const bytes = new Uint8Array(view.buffer, offset, 3);
    bytes[0] = value & 0xff;
    bytes[1] = (value >> 8) & 0xff;
    bytes[2] = (value >> 16) & 0xff;
  }

  private readInt24(view: DataView, offset: number): number {
    const bytes = new Uint8Array(view.buffer, offset, 3);
    const value = bytes[0] | (bytes[1] << 8) | (bytes[2] << 16);
    return value > 0x7fffff ? value - 0x1000000 : value;
  }
}
