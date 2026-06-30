# Project Structure & Key Components

## 📂 Folder Structure

- `src/main/java/com/myjavaworld/jftp`: Core application logic and GUI management.
- `src/main/java/com/myjavaworld/gui`: Custom reusable Swing UI components.
- `src/main/java/com/myjavaworld/util`: Shared utility classes.
- `src/main/java/com/myjavaworld/zip`: ZIP/UNZIP functionality.
- `src/main/resources`: Localization bundles and images.

## 📄 Key Files

### Core Application
- `JFTPApplication.java`: Entry point. Initializes look and feel, macOS adapters, and launches the main window.
- `JFTP.java`: The main application frame. Manages the menu bar, toolbar, and the tabbed interface for multiple FTP sessions.
- `FTPSession.java`: The central controller for an FTP connection. Manages the lifecycle of a session, including connecting, transferring files, and updating the UI.
- `RemoteHost.java`: DTO encapsulating connection details for an FTP server.
- `JFTPPreferences.java`: Handles serialization/deserialization of user settings to `~/.jftp/data/preferences.ser`.

### UI Panes
- `LocalPane.java`: View for the local filesystem, handling directory navigation and file selection.
- `RemotePane.java`: View for the remote FTP filesystem, handling directory navigation and file selection.
- `StatusBar.java`: Provides real-time feedback on transfer progress, speed, and connection security.

### Logic & Utilities
- `LocalFile.java` / `RemoteFile.java`: Abstractions for filesystem entities on local and remote systems.
- `SwingWorker.java`: A custom threading utility to perform background tasks without freezing the Swing EDT.
- `MFrame.java`: Base frame class providing "busy" state management via a glass pane.
