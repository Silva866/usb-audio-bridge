# Changelog

## [0.0.3] - 2026-08-28

### ✨ Added
- **Professional Audio Driver**: Universal stereo audio driver supporting all USB audio class devices
- **Live Mixer Support**: Full support for MPS-002 and compatible live sound cards with real-time monitoring
- **VU Meter & Level Monitoring**: Real-time visualization of audio levels (L/R) with peak detection
- **Mixer Control Panel**: Remote control interface for:
  - Equalizer controls (per-channel)
  - Gain adjustment (input/output)
  - Button management and customization
  - Input port monitoring (P2, microphone, line-in detection)
  - Light/LED management (all hardware lights)
- **Function Management**: Support for advanced features:
  - Mute mode
  - Internal player integration
  - Ducking (automatic volume reduction)
  - Denoise (noise suppression)
  - Bluetooth audio integration
- **Live Streaming Integration**:
  - RTMP/RTMPS protocol support
  - Icecast streaming
  - HTTP/HTTPS streaming
  - URL-based audio transmission
- **Multiple Audio Codecs**:
  - PCM (uncompressed)
  - Opus (high-quality compression)
  - MP3 (standard compression)
- **Sample Rate Support**: 44.1 kHz, 48 kHz
- **Bit Depth Support**: 16-bit, 24-bit, 32-bit
- **Universal Device Profile**: Automatic device detection and profile loading for multiple USB mixers
- **Live Streaming App Selection**: In-app selection of streaming destinations
- **Premium Quality**: Optimized audio processing pipeline with minimal latency and errors
- **Real-time Monitoring**: Complete visibility into mixer state and audio flow
- **Advanced Session Management**: Support for RTMP/RTMPS and Icecast sessions

### 🎯 Features
- Stereo audio driver for Android
- Live mixer control and monitoring
- Professional-grade audio processing
- Multi-protocol streaming support
- Universal device compatibility
- Real-time VU metering
- Advanced function management
- Premium audio quality assurance

### 📦 Dependencies Updated
- Added audio codec libraries (opus, lame)
- Added logging infrastructure (pino)
- Updated core audio handling

### 🔄 Improved
- Audio quality and reliability
- Driver detection and compatibility
- Real-time monitoring accuracy
- Error handling and recovery

---

## [0.0.2] - Previous

- Initial Android module integration
- Basic PCM stereo routing
- USB device enumeration
- Foreground service support

---

## [0.0.1] - Initial Release

- Project foundation
- Basic UI structure
