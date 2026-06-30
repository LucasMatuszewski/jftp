# Zip Module Agent Instructions

This module implements the compression and decompression logic for FTP transfers.

## Key Components
- `Zip.java` / `Unzip.java`: Core logic for archive operations.
- `ZipListener.java`: Observer for monitoring zip progress.

## Guidelines
- Ensure that temporary files created during zipping/unzipping are properly cleaned up.
- Maintain compatibility with the `ZipEvent` system used by `FTPSession`.
