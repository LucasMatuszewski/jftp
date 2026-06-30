# Utilities Agent Instructions

This package provides common helper classes used across the project.

## Key Utilities
- `SystemUtil.java`: OS detection and system properties.
- `ResourceLoader.java`: Helper for loading resource bundles.
- `FileChangeMonitor.java`: Monitors local files for changes to prompt re-upload.

## Guidelines
- Keep utility classes stateless and focused on a single responsibility.
- Ensure that utilities remain platform-independent unless explicitly handling OS-specific logic in `SystemUtil`.
