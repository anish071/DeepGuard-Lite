# DeepGuard Lite 🛡️

An AI-powered Android mobile application for detecting deepfake videos and cloned voices using local machine learning models and digital watermark verification.

## Features

- **Video Deepfake Detection**: Analyze videos frame-by-frame using TensorFlow Lite CNN models
- **Voice Clone Detection**: Detect manipulated audio using local ML inference
- **Digital Watermark Verification**: Verify embedded watermarks to confirm media authenticity
- **Forensic Reports**: Generate detailed reports with visual analytics
- **Offline Capability**: All processing happens locally on device
- **Privacy-Focused**: No data sent externally, all reports stored locally
- **Material 3 UI**: Modern, clean interface with dynamic theming

## Tech Stack

- **Language**: Kotlin
- **Framework**: Android Jetpack (ViewModel, Room, Compose)
- **Architecture**: MVVM + Repository Pattern
- **UI**: Jetpack Compose with Material Design 3
- **AI/ML**: TensorFlow Lite
- **Database**: Room (offline storage)
- **Media Processing**: FFmpeg, MediaMetadataRetriever
- **Dependency Injection**: Hilt
- **Async**: Coroutines & Flow

## Architecture

```
com.deepguardlite
├── data
│   ├── db (Room entities + DAO)
│   └── repository (Data layer)
├── domain
│   ├── model (Domain models)
│   └── usecase (Business logic)
├── ui
│   ├── home (Home screen)
│   ├── analysis (Analysis screen)
│   ├── result (Results screen)
│   ├── report (Reports list)
│   ├── settings (Settings)
│   └── theme (Material 3 theme)
├── ml
│   ├── DeepfakeDetector.kt
│   ├── VoiceCloneDetector.kt
│   └── WatermarkVerifier.kt
└── utils (Utilities)
```

## Setup

### Prerequisites

- Android Studio Hedgehog or later
- JDK 17
- Android SDK 26+
- Gradle 8.2+

### Installation

1. Clone the repository:
```bash
git clone https://github.com/yourusername/deepguard-lite.git
cd deepguard-lite
```

2. Open the project in Android Studio

3. Add TensorFlow Lite models:
   - Place `deepfake_detector.tflite` in `app/src/main/assets/`
   - Place `voice_clone_detector.tflite` in `app/src/main/assets/`

4. Sync Gradle and build the project

5. Run on device or emulator (API 26+)

## ML Models

The app expects two TensorFlow Lite models:

### 1. Deepfake Detector (`deepfake_detector.tflite`)
- Input: 224x224x3 RGB image
- Output: 2-class probability (authentic/manipulated)
- Recommended: Fine-tuned model based on FaceForensics++ dataset

### 2. Voice Clone Detector (`voice_clone_detector.tflite`)
- Input: Audio features (MFCC or similar)
- Output: 2-class probability (authentic/cloned)
- Recommended: Model based on ASVspoof or similar dataset

## Usage

1. **Launch App**: Open DeepGuard Lite
2. **Select Media**: Choose "Analyze Video" or "Analyze Audio"
3. **Pick File**: Select media from device storage
4. **Wait for Analysis**: AI models process the media locally
5. **View Results**: See authenticity score and detailed forensic report
6. **Access Reports**: View all past analyses in the Reports tab

## Permissions

The app requires the following permissions:
- `READ_MEDIA_VIDEO` (Android 13+) / `READ_EXTERNAL_STORAGE` (Android 12-)
- `READ_MEDIA_AUDIO` (Android 13+)
- `RECORD_AUDIO` (for live audio recording)

## Testing

### Unit Tests
```bash
./gradlew test
```

### Instrumented Tests
```bash
./gradlew connectedAndroidTest
```

## Security & Privacy

- All analysis happens on-device
- No data transmitted to external servers
- Reports stored locally using Room database
- Optional encrypted storage using AndroidX Security Crypto
- SHA-256 file hashing for integrity verification

## Performance

- Optimized for mobile devices
- Multi-threaded TensorFlow Lite inference
- Efficient frame extraction (max 30 frames per video)
- Background processing with Coroutines
- Minimal battery impact

## Roadmap

- [ ] Add real-time camera analysis
- [ ] Support for more media formats
- [ ] Enhanced watermark detection algorithms
- [ ] Export reports as PDF
- [ ] Batch processing
- [ ] Cloud model updates (optional)

## Contributing

Contributions are welcome! Please follow these steps:

1. Fork the repository
2. Create a feature branch (`git checkout -b feature/amazing-feature`)
3. Commit your changes (`git commit -m 'Add amazing feature'`)
4. Push to the branch (`git push origin feature/amazing-feature`)
5. Open a Pull Request

## License

This project is licensed under the MIT License - see the [LICENSE](LICENSE) file for details.

## Acknowledgments

- TensorFlow Lite team for mobile ML framework
- FaceForensics++ dataset contributors
- Material Design team for UI guidelines
- Android Jetpack team for modern Android development tools

## Disclaimer

This app is for educational and research purposes. Detection accuracy depends on the quality of ML models used. Always verify results with multiple sources for critical applications.

## Contact

For questions or support, please open an issue on GitHub.

---

Built with ❤️ using Kotlin and Jetpack Compose
