# Just Render It

A high-performance, frame-by-frame rendering tool for Minecraft, designed to record and export cinematic camera paths with 0% real-time impact.

## 🚀 Current Status: Work in Progress (Alpha)
This project is currently in early development. The core infrastructure for recording and data management is being built to provide a professional-grade alternative to existing replay mods.

## ✅ Features Implemented
*   **Asynchronous Data Recording**: Captures camera coordinates ($x, y, z$) and rotations ($yaw, pitch$) without impacting game performance, ensuring stable frame rates during recording.
*   **Custom Binary Format**: Uses an efficient `.bin` format to store movement data for playback.
*   **Security & Compatibility**: Built-in system to detect conflicting mods (like OptiFine) to prevent crashes.
*   **FFmpeg Integration**: Infrastructure ready for automatic FFmpeg handling to export high-quality video files.

## 🛠️ Roadmap (What's coming next)
*   **Playback System**: Finishing the `RenderController` to allow the game to follow the recorded paths exactly.
*   **Render UI**: Implementing a way to render the user UI in the video
*   **Cinematic Features**: Adding support for toggling Ray Tracing/Shaders specifically for the render output.

## 🤝 Contributing
Contributions are welcome! If you are a developer interested in performance-based rendering or UI/UX design in Minecraft, feel free to open an issue or submit a pull request.