# manaudio
# MANAUDIO

**A minimal, customizable music player for Android.**

MANAUDIO is a local music player project by **MANACODE**, built with Kotlin and Jetpack Compose. It aims to provide a clean listening experience with a monochrome interface, useful playback controls, and deep visual customization.

> MANAUDIO is currently under active development. Features and behavior may change, and the project has not yet reached a stable release.

## Features

- Local music playback
- Music library and playback controls
- Queue and favorites
- Mini player
- Cava-inspired audio visualizer
- Mini Cava visualizer toggle
- Equalizer and sleep timer
- Dark and light themes
- Personalization options for appearance and motion
- Customizable visualizer styles and accent colors
- English and Persian interface support

Some features may still be evolving as development continues.

## Screenshots

Screenshots will be added here as the interface and release build are finalized.

## Building from source

### Requirements

- Android SDK
- A compatible JDK
- Git

### Build a debug APK

Clone the repository:

```bash
git clone https://github.com/aligurgi4/manaudio.git
cd manaudio
```

Build the debug APK using the Gradle wrapper:

```bash
./gradlew assembleDebug
```

The APK is normally generated at:

```text
app/build/outputs/apk/debug/app-debug.apk
```

You can install it on a connected Android device with:

```bash
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

The first build may need to download Gradle and project dependencies.

## Project status

MANAUDIO is being developed as a free and open-source music player.

- The project is still in development.
- There is currently no stable release.
- Release builds and distribution channels will be announced when ready.

## License

MANAUDIO is licensed under the **Apache License 2.0**. See the [LICENSE](LICENSE) file for details.

## Contributing

Issues, suggestions, and contributions are welcome. Please open an issue to discuss a significant change before submitting a pull request.

## About

Created by **MANACODE**.

Repository: https://github.com/aligurgi4/manaudio
