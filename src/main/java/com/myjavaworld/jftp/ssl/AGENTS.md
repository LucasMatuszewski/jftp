# SSL Module Agent Instructions

This module handles the secure communication (FTPS) aspects of the application.

## Key Components
- `JFTPSSLContext.java`: Manages the SSL context for secure connections.
- `KeyStoreManager.java`: Handles loading and saving of certificates.
- `CertificateManagerDlg.java`: GUI for managing trusted certificates.

## Guidelines
- When modifying SSL logic, ensure that the `JFTPSSLContext` is correctly updated to prevent connection drops.
- Maintain backward compatibility with the certificate store format.
