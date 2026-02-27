# JFTP Architecture Document

> Baseline reference for the JFTP codebase prior to upgrade/refactor.
> Generated from source analysis of v5.0.2-SNAPSHOT.

---

## 1. Project Overview

| Property | Value |
|----------|-------|
| **Name** | JFTP - The Universal FTP Client |
| **Version** | 5.0.2-SNAPSHOT (build 20120623, inception 2000) |
| **Developer** | Sai Pullabhotla, jMethods, Inc. |
| **License** | Apache License 2.0 |
| **Build System** | Maven (`pom.xml`) |
| **Java Source/Target** | Java 8 |
| **Packaging** | Executable JAR |
| **Entry Point** | `com.myjavaworld.jftp.JFTPApplication.main()` |
| **UI Framework** | Java Swing (with custom `M*` component wrappers) |

---

## 2. External Dependencies

### Runtime Dependencies

| GroupId | ArtifactId | Version | Purpose |
|---------|-----------|---------|---------|
| `com.myjavaworld` | `ftpapi` | 3.0.0 | Custom FTP protocol library (FTPClient, ListParser, RemoteFile interfaces) |
| `javax.help` | `javahelp` | 2.0.05 | Integrated help documentation system (155 help files) |

### Test Dependencies

| GroupId | ArtifactId | Version | Purpose |
|---------|-----------|---------|---------|
| `org.junit.jupiter` | `junit-jupiter` | 5.11.4 | JUnit 5 test framework |
| `org.assertj` | `assertj-core` | 3.27.3 | Fluent assertion library |
| `org.mockito` | `mockito-core` | 5.14.2 | Mocking framework |
| `org.mockito` | `mockito-junit-jupiter` | 5.14.2 | Mockito JUnit 5 integration |
| `org.assertj` | `assertj-swing-junit` | 3.17.1 | GUI testing support |

### Build Plugins

| Plugin | Version | Purpose |
|--------|---------|---------|
| `maven-compiler-plugin` | 2.4 | Java 8 compilation, excludes `OSXAdapterOld.java` |
| `maven-jar-plugin` | 2.4 | Executable JAR with manifest (mainClass, classpath) |
| `maven-surefire-plugin` | 3.5.2 | Test execution with `--add-opens` for Java module system |
| `maven-assembly-plugin` | 2.3 | Binary distribution assembly |
| `maven-source-plugin` | 2.1.2 | Source JAR generation |
| `maven-release-plugin` | 2.3 | Release management |

---

## 3. Package Structure

```
com.myjavaworld
├── ftp/                     # [External: ftpapi-3.0.0] FTP protocol layer
├── gui/                     # (~50 classes) Custom Swing components (M* wrappers)
├── jftp/                    # (~72 classes) Core application
│   ├── actions/             # (31 classes) Action handlers (singleton pattern)
│   └── ssl/                 # (10 classes) SSL/TLS security
├── util/                    # (~15 classes) Utilities, events, resource loading
└── zip/                     # (4 classes) ZIP archive support
```

### Package Roles

| Package | Classes | Role |
|---------|---------|------|
| `com.myjavaworld.jftp` | ~72 | Core application: main window, sessions, preferences, file browsers, dialogs |
| `com.myjavaworld.jftp.actions` | 31 | Action handlers for menu items and toolbar buttons (all singletons) |
| `com.myjavaworld.jftp.ssl` | 10 | SSL/TLS: certificate management, trust managers, SSL context factory |
| `com.myjavaworld.gui` | ~50 | Custom Swing components: `MFrame`, `MTable`, `MButton`, `MComboBox`, etc. |
| `com.myjavaworld.util` | ~15 | Utilities: `ResourceLoader`, events, filters, `SystemUtil`, `FileChangeMonitor` |
| `com.myjavaworld.zip` | 4 | ZIP archive operations: `Zip`, `Unzip`, `ZipEvent`, `ZipListener` |

**Total:** ~182 Java source files, ~29,244 lines of code.

---

## 4. Component Architecture

```mermaid
classDiagram
    class JFTPApplication {
        -JFTP jftp
        +main(String[] args)
        -registerForMacOSXEvents()
    }

    class JFTP {
        -static Map THEMES
        -static Map PARSERS
        -static Map CLIENTS
        +static JFTPPreferences prefs
        -JFTPToolBar toolBar
        -JTabbedPane tabs
        +newSession()
        +exit()
        +getCurrentSession() FTPSession
        +static loadPreferences() JFTPPreferences
        +static savePreferences(JFTPPreferences)
    }

    class FTPSession {
        -JFTP jftp
        -LocalPane localPane
        -RemotePane remotePane
        -FTPClient client
        -ListParser listParser
        -RemoteHost remoteHost
        -LocalFile lwd
        -RemoteFile rwd
        -StatusWindow statusWindow
        -StatusBar statusBar
        +connect(RemoteHost)
        +disconnect()
        +download()
        +upload()
        +closeSession()
    }

    class LocalPane {
        -FTPSession session
        -LocalFileTableModel model
        -MTable table
        +setData(LocalFile, LocalFile[])
        +getSelectedFiles() LocalFile[]
        +refresh()
    }

    class RemotePane {
        -FTPSession session
        -RemoteFileTableModel model
        -MTable table
        +setData(RemoteFile, RemoteFile[])
        +getSelectedFiles() RemoteFile[]
        +refresh()
    }

    class JFTPPreferences {
        <<Serializable>>
        -Locale locale
        -String laf
        -String theme
        -String localDirectory
        -int timeout
        -int bufferSize
        -boolean passive
        -int sslUsage
        +28 fields total
    }

    class RemoteHost {
        <<Serializable>>
        #String name
        #String hostName
        #int port
        #String user
        #String password
        #String ftpClientClassName
        #String listParserClassName
        #boolean passive
        #int sslUsage
    }

    class Favorite {
        <<Serializable>>
    }

    class FavoritesManager {
        -static File FAV_FILE
        +static getFavorites() List
        +static saveFavorites(List)
        +static addFavorite(RemoteHost)
        -static getCipher(int) Cipher
    }

    class LocalFile {
        <<Serializable>>
        -File file
        -String name
        -String extension
        -long size
        -long lastModified
        -boolean dir
        -String displayName
    }

    class KeyStoreManager {
        -static KeyStore serverCertificateStore
        -static KeyStore clientCertificateStore
        +static getServerCertificateStore() KeyStore
        +static addServerCertificate(Certificate[])
        +static deleteServerCertificate(String)
    }

    class JFTPSSLContext {
        +static getSSLContext(JFTP, String) SSLContext
    }

    class JFTPTrustManager {
        <<X509TrustManager>>
        -JFTP jftp
        -String hostName
        -X509TrustManager tm
        +checkServerTrusted(X509Certificate[], String)
    }

    JFTPApplication --> JFTP : creates
    JFTP *-- "0..*" FTPSession : manages via JTabbedPane
    JFTP --> JFTPPreferences : static prefs
    JFTP --> FavoritesManager : uses
    FTPSession *-- LocalPane : left panel
    FTPSession *-- RemotePane : right panel
    FTPSession --> RemoteHost : connection params
    FTPSession ..> FTPClient : Class.forName()
    FTPSession ..> ListParser : Class.forName()
    Favorite --|> RemoteHost : extends
    FavoritesManager --> Favorite : serializes
    LocalPane --> LocalFile : displays
    JFTPSSLContext --> JFTPTrustManager : creates
    JFTPSSLContext --> KeyStoreManager : uses
    JFTPTrustManager --> KeyStoreManager : verifies against
```

---

## 5. Application Startup Flow

```mermaid
sequenceDiagram
    participant Main as JFTPApplication.main()
    participant App as JFTPApplication
    participant JFTP_Static as JFTP (static init)
    participant JFTP_Inst as JFTP (instance)
    participant Session as FTPSession
    participant LP as LocalPane
    participant RP as RemotePane
    participant AU as AutoUpdater

    Main->>App: new JFTPApplication()

    Note over App: Detect OS (Mac specific setup)
    App->>App: Set system properties (Mac menu bar)
    App->>App: registerForMacOSXEvents() [Mac only]

    Note over App: Configure UI
    App->>JFTP_Static: Access JFTP.prefs (triggers static init)

    Note over JFTP_Static: Static initializer block
    JFTP_Static->>JFTP_Static: Populate THEMES map (8 themes)
    JFTP_Static->>JFTP_Static: Populate CLIENTS map (2 FTP clients)
    JFTP_Static->>JFTP_Static: Populate PARSERS map (2 list parsers)
    JFTP_Static->>JFTP_Static: loadPreferences() from ~/.jftp/data/preferences.ser
    JFTP_Static->>JFTP_Static: JFTPUtil.updateProxySettings()

    App->>App: Set Locale from prefs
    App->>App: Set Look and Feel from prefs

    App->>JFTP_Inst: new JFTP()
    JFTP_Inst->>JFTP_Inst: Load ResourceBundle
    JFTP_Inst->>JFTP_Inst: Set icon, layout, menu bar
    JFTP_Inst->>JFTP_Inst: Create JTabbedPane
    JFTP_Inst->>JFTP_Inst: Create JFTPToolBar

    App->>JFTP_Inst: setVisible(true)

    Note over JFTP_Inst: windowOpened event fires
    JFTP_Inst->>JFTP_Inst: Maximize if no saved bounds
    JFTP_Inst->>AU: new AutoUpdater(delay=true)
    AU->>AU: start() (background thread, 15s delay)

    App->>JFTP_Inst: newSession()
    JFTP_Inst->>Session: new FTPSession(jftp)
    Session->>LP: new LocalPane(session)
    LP->>LP: List local files from default directory
    Session->>RP: new RemotePane(session)
    RP->>RP: Empty (not connected)
    Session->>Session: Create StatusWindow, StatusBar
    JFTP_Inst->>JFTP_Inst: Add session tab, select it
```

---

## 6. FTP Session Lifecycle

```mermaid
stateDiagram-v2
    [*] --> Disconnected: new FTPSession()

    Disconnected --> Connecting: connect(RemoteHost)

    state Connecting {
        [*] --> CreatingClient: Class.forName(ftpClientClassName)
        CreatingClient --> SettingUpSSL: if SSL enabled
        CreatingClient --> Authenticating: if no SSL
        SettingUpSSL --> Authenticating: SSL context created
        Authenticating --> ExecutingCommands: login success
        ExecutingCommands --> ListingRemote: post-connect commands done
        ListingRemote --> [*]: initial directory listed
    }

    Connecting --> Connected: success
    Connecting --> Disconnected: failure (IOException/FTPException)

    state Connected {
        [*] --> Idle

        Idle --> Downloading: download()
        Downloading --> Idle: transfer complete
        Downloading --> Idle: abort

        Idle --> Uploading: upload()
        Uploading --> Idle: transfer complete
        Uploading --> Idle: abort

        Idle --> ZipUploading: zipAndUpload()
        ZipUploading --> Idle: complete

        Idle --> DownloadUnzipping: downloadAndUnzip()
        DownloadUnzipping --> Idle: complete

        Idle --> ChangingRemoteDir: setRemoteWorkingDirectory()
        ChangingRemoteDir --> Idle: directory listed

        Idle --> ExecutingCommand: executeCommand()
        ExecutingCommand --> Idle: response received
    }

    Connected --> Disconnecting: disconnect()
    Connected --> Disconnecting: connection lost
    Disconnecting --> Disconnected: client.disconnect()

    Disconnected --> [*]: closeSession()
```

---

## 7. Component Communication Map

```mermaid
flowchart TB
    subgraph UI["UI Layer"]
        JFTP_Main["JFTP (Main Window)"]
        ToolBar["JFTPToolBar"]
        MenuBar["Menu Bar<br/>(FTPMenu, LocalSystemMenu,<br/>RemoteSystemMenu, ToolsMenu,<br/>TransferModeMenu, HelpMenu)"]
        Actions["Action Singletons<br/>(31 classes)"]
    end

    subgraph Session["Session Layer"]
        FTPSess["FTPSession"]
        LP["LocalPane"]
        RP["RemotePane"]
        SW["StatusWindow"]
        SB["StatusBar"]
    end

    subgraph Data["Data Layer"]
        Prefs["JFTPPreferences<br/>(~/.jftp/data/preferences.ser)"]
        FavMgr["FavoritesManager<br/>(~/.jftp/data/favorites.ser)"]
        KSMgr["KeyStoreManager<br/>(JKS keystores)"]
    end

    subgraph FTP["FTP Protocol Layer (ftpapi)"]
        Client["FTPClient<br/>(DefaultFTPClient / AS400FTPClient)"]
        Parser["ListParser<br/>(DefaultListParser / DosListParser)"]
        SSL["JFTPSSLContext<br/>+ JFTPTrustManager"]
    end

    subgraph Events["Event Flow"]
        direction LR
        FTPConnEvt["FTPConnectionEvent"]
        CtrlEvt["ControlConnectionEvent"]
        DataEvt["DataConnectionEvent"]
        FileChgEvt["FileChangeEvent"]
        ProgEvt["ProgressEvent"]
        ZipEvt["ZipEvent"]
    end

    %% UI -> Session
    JFTP_Main -->|"manages tabs"| FTPSess
    MenuBar -->|"ActionEvent"| Actions
    ToolBar -->|"ActionEvent"| Actions
    Actions -->|"delegates to"| FTPSess

    %% Session internals
    FTPSess -->|"displays local files"| LP
    FTPSess -->|"displays remote files"| RP
    FTPSess -->|"shows FTP commands"| SW
    FTPSess -->|"shows transfer status"| SB

    %% Session -> FTP
    FTPSess -->|"Class.forName()"| Client
    FTPSess -->|"Class.forName()"| Parser
    FTPSess -->|"creates for SSL connections"| SSL

    %% FTP -> Session (events)
    Client -.->|"FTPConnectionEvent"| FTPSess
    Client -.->|"ControlConnectionEvent"| FTPSess
    Client -.->|"DataConnectionEvent"| FTPSess

    %% Data layer
    JFTP_Main -->|"loadPreferences()/savePreferences()"| Prefs
    Actions -->|"getFavorites()/saveFavorites()"| FavMgr
    SSL -->|"getServerCertificateStore()"| KSMgr

    %% Event listeners on FTPSession
    FTPConnEvt -.-> FTPSess
    CtrlEvt -.-> FTPSess
    DataEvt -.-> FTPSess
    FileChgEvt -.-> FTPSess
    ProgEvt -.-> FTPSess
    ZipEvt -.-> FTPSess

    style Events fill:#f0f0f0,stroke:#999
```

### Listener Interfaces Implemented by FTPSession

| Interface | Events Received | Source |
|-----------|----------------|--------|
| `FTPConnectionListener` | `FTPConnectionEvent` (connected/disconnected) | `FTPClient` |
| `ControlConnectionListener` | `ControlConnectionEvent` (command/reply strings) | `FTPClient` |
| `DataConnectionListener` | `DataConnectionEvent` (bytes transferred) | `FTPClient` |
| `ActionListener` | `ActionEvent` (timer ticks for transfer timing) | `javax.swing.Timer` |
| `FileChangeListener` | `FileChangeEvent` (local file modified externally) | `FileChangeMonitor` |
| `ProgressListener` | `ProgressEvent` (zip/unzip progress percentage) | `Zip`/`Unzip` |
| `ZipListener` | `ZipEvent` (file being zipped/unzipped) | `Zip`/`Unzip` |

---

## 8. Data Structures Catalog

### 8.1 JFTPPreferences

**Location:** `com.myjavaworld.jftp.JFTPPreferences`
**Implements:** `Serializable`
**serialVersionUID:** `4316033315068041786L`
**Stored at:** `~/.jftp/data/preferences.ser` (Java Object Serialization)

| # | Type | Field | Default Value |
|---|------|-------|---------------|
| 1 | `Locale` | `locale` | `Locale.getDefault()` |
| 2 | `String` | `laf` | System LAF (Mac/Win) or CrossPlatform LAF |
| 3 | `String` | `theme` | `"Default"` |
| 4 | `String` | `localDirectory` | `FileSystemView.getDefaultDirectory()` |
| 5 | `String` | `email` | `"you@yourcompany.com"` |
| 6 | `String` | `client` | `"com.myjavaworld.ftp.DefaultFTPClient"` |
| 7 | `String` | `listParser` | `"com.myjavaworld.ftp.DefaultListParser"` |
| 8 | `int` | `timeout` | `FTPConstants.DEFAULT_TIMEOUT` |
| 9 | `int` | `bufferSize` | `FTPConstants.DEFAULT_BUFFER_SIZE` |
| 10 | `int` | `dateFormat` | `DateFormat.SHORT` |
| 11 | `int` | `timeFormat` | `DateFormat.SHORT` |
| 12 | `int` | `defaultTransferType` | `FTPConstants.TYPE_BINARY` |
| 13 | `Map` | `transferTypes` | TreeMap of 28 file extension -> ASCII/Binary mappings |
| 14 | `boolean` | `passive` | `true` |
| 15 | `boolean` | `useJavaWindows` | `false` |
| 16 | `int` | `toolBarType` | `0` |
| 17 | `String` | `serverCertificateStore` | `~/.jftp/data/serverCertificates.jks` |
| 18 | `String` | `clientCertificateStore` | `~/.jftp/data/clientCertificates.jks` |
| 19 | `char[]` | `serverCertificateStorePassword` | `"changeit"` |
| 20 | `char[]` | `clientCertificateStorePassword` | `"changeit"` |
| 21 | `Boolean` | `useProxy` | `Boolean.FALSE` |
| 22 | `String` | `proxyHost` | `""` |
| 23 | `Integer` | `proxyPort` | `1080` |
| 24 | `String` | `proxyUser` | `""` |
| 25 | `char[]` | `proxyPassword` | `new char[0]` |
| 26 | `Integer` | `sslUsage` | `FTPConstants.USE_NO_SSL` |
| 27 | `Integer` | `implicitSSLPort` | `FTPConstants.DEFAULT_IMPLICIT_SSL_PORT` |
| 28 | `Boolean` | `dataChannelUnencrypted` | `Boolean.FALSE` |
| 29 | `Rectangle` | `windowBounds` | `null` (means maximize) |
| 30 | `Boolean` | `licenseAgreed` | `null` |
| 31 | `String` | `licenseAgreedForVersion` | `null` |
| 32 | `Boolean` | `checkForUpdates` | `Boolean.TRUE` |

> **Note:** Some fields use boxed types (`Boolean`, `Integer`) because they were added after the initial serialized version and need to handle `null` for backwards compatibility with older serialized files.

### 8.2 RemoteHost

**Location:** `com.myjavaworld.jftp.RemoteHost`
**Implements:** `Serializable`, `Comparable`
**serialVersionUID:** `-3213664402994404410L`

| # | Type | Field | Default Value |
|---|------|-------|---------------|
| 1 | `String` | `name` | `""` |
| 2 | `String` | `hostName` | `""` |
| 3 | `int` | `port` | `FTPConstants.DEFAULT_PORT` (21) |
| 4 | `String` | `user` | `""` |
| 5 | `String` | `password` | `""` |
| 6 | `String` | `account` | `""` |
| 7 | `String` | `ftpClientClassName` | `"com.myjavaworld.ftp.DefaultFTPClient"` |
| 8 | `String` | `listParserClassName` | `"com.myjavaworld.ftp.DefaultListParser"` |
| 9 | `boolean` | `passive` | `true` |
| 10 | `String[]` | `commands` | `new String[0]` (post-connect commands) |
| 11 | `String` | `initialLocalDirectory` | `""` |
| 12 | `String` | `initialRemoteDirectory` | `""` |
| 13 | `int` | `sslUsage` | `FTPConstants.USE_NO_SSL` |
| 14 | `boolean` | `dataChannelUnencrypted` | `true` |
| 15 | `Integer` | `implicitSSLPort` | `FTPConstants.DEFAULT_IMPLICIT_SSL_PORT` |

> **Note:** All fields use `protected` access, allowing `Favorite` subclass direct access.

### 8.3 Favorite

**Location:** `com.myjavaworld.jftp.Favorite`
**Extends:** `RemoteHost`
**Implements:** `Serializable`, `Comparable`
**serialVersionUID:** `-8742993458243896488L`

Inherits all 15 fields from `RemoteHost`. Adds no new fields. Overrides:
- `equals()` -- compares by `name` only (case-insensitive)
- `compareTo()` -- sorts by `name` (case-insensitive)
- `hashcode()` -- (note: lowercase 'c', does not properly override `hashCode()`)

### 8.4 LocalFile

**Location:** `com.myjavaworld.jftp.LocalFile`
**Implements:** `Serializable`
**serialVersionUID:** `-3450118298480840794L`

| # | Type | Field | Populated From |
|---|------|-------|---------------|
| 1 | `File` | `file` | Constructor parameter |
| 2 | `String` | `name` | `file.getName()` |
| 3 | `String` | `extension` | Extracted from name (uppercase, null for dirs) |
| 4 | `long` | `size` | `file.length()` |
| 5 | `long` | `lastModified` | `file.lastModified()` |
| 6 | `boolean` | `dir` | `file.isDirectory()` |
| 7 | `String` | `displayName` | `FileSystemView.getSystemDisplayName(file)` |

### 8.5 RemoteFile (ftpapi interface)

**Location:** `com.myjavaworld.ftp.RemoteFile` (external library)

The `RemoteFile` interface from the ftpapi library provides these accessor methods:

| Method | Return Type | Description |
|--------|-------------|-------------|
| `getName()` | `String` | File name |
| `getSize()` | `long` | File size in bytes |
| `getType()` | `String` | File type description |
| `getLastModified()` | `long` | Last modified timestamp |
| `getAttributes()` | `String` | Permission/attribute string (e.g., `rwxr-xr-x`) |
| `isDirectory()` | `boolean` | True if directory |
| `isFile()` | `boolean` | True if regular file |
| `isLink()` | `boolean` | True if symbolic link |
| `getLinkTarget()` | `String` | Symbolic link target |
| `getParent()` | `RemoteFile` | Parent directory |
| `getAbsolutePath()` | `String` | Full remote path |

### 8.6 TransferObject

**Location:** `com.myjavaworld.jftp.TransferObject`

| # | Type | Field | Description |
|---|------|-------|-------------|
| 1 | `int` | `direction` | `DOWNLOAD` (1) or `UPLOAD` (2) |
| 2 | `LocalFile` | `localFile` | Local file reference |
| 3 | `RemoteFile` | `remoteFile` | Remote file reference |

**Constants:**
- `public static int DOWNLOAD = 1`
- `public static int UPLOAD = 2`

### 8.7 LocalFileFilter

**Location:** `com.myjavaworld.jftp.LocalFileFilter`
**Implements:** `com.myjavaworld.util.Filter`

| # | Type | Field | Default | Description |
|---|------|-------|---------|-------------|
| 1 | `RegexFilter` | `regexFilter` | `null` | Filename pattern filter |
| 2 | `DateFilter` | `dateFilter` | `null` | Date range filter |
| 3 | `boolean` | `showHiddenFiles` | `true` | Whether to show hidden files |
| 4 | `boolean` | `exclusionFilter` | `false` | Inverts filter logic when true |

> **Behavior:** Directories always pass the filter. When `exclusionFilter` is true, the accept/reject logic is inverted.

### 8.8 Event Objects

#### StatusEvent (`com.myjavaworld.util.StatusEvent`)

Extends `java.util.EventObject`.

| Type | Field | Description |
|------|-------|-------------|
| `String` | `status` | Status message text |

#### ProgressEvent (`com.myjavaworld.util.ProgressEvent`)

Extends `java.util.EventObject`.

| Type | Field | Description |
|------|-------|-------------|
| `int` | `progress` | Progress percentage (0-100) |

#### FileChangeEvent (`com.myjavaworld.util.FileChangeEvent`)

Extends `java.util.EventObject`.

| Type | Field | Access | Description |
|------|-------|--------|-------------|
| `File` | `file` | `public` | The file that changed |
| `long` | `oldDate` | `public` | Previous modification timestamp |
| `long` | `newDate` | `public` | New modification timestamp |

#### ZipEvent (`com.myjavaworld.zip.ZipEvent`)

Extends `java.util.EventObject`.

| Type | Field | Description |
|------|-------|-------------|
| `int` | `type` | `ZIP` (1) or `UNZIP` (2) |
| `String` | `file` | Name of file being processed |

### 8.9 Table Models

#### LocalFileTableModel

Extends `AbstractTableModel`. Data: `LocalFile[]`.

| Column Index | Header Key | Java Class | Value Source |
|-------------|------------|------------|--------------|
| 0 | `text.name` | `LocalFile.class` | The `LocalFile` object (rendered with icon) |
| 1 | `text.type` | `Object.class` | `localFile.getType()` |
| 2 | `text.size` | `Long.class` | `localFile.getSize()` |
| 3 | `text.lastModified` | `Date.class` | `localFile.getLastModified()` |

#### RemoteFileTableModel

Extends `AbstractTableModel`. Data: `RemoteFile[]`.

| Column Index | Header Key | Java Class | Value Source |
|-------------|------------|------------|--------------|
| 0 | `text.name` | `RemoteFile.class` | The `RemoteFile` object (rendered with icon) |
| 1 | `text.type` | `Object.class` | `remoteFile.getType()` |
| 2 | `text.size` | `Long.class` | `remoteFile.getSize()` |
| 3 | `text.lastModified` | `Date.class` | `remoteFile.getLastModified()` |
| 4 | `text.attributes` | `Object.class` | `remoteFile.getAttributes()` |

#### CertificateTableModel

Extends `AbstractTableModel`. Data: `KeyStore` + `List<String>` aliases.

| Column Index | Header Key | Java Class | Value Source |
|-------------|------------|------------|--------------|
| 0 | `text.subject` | `Object.class` | Certificate Subject DN "O" (Organization) |
| 1 | `text.issuer` | `Object.class` | Certificate Issuer DN "O" (Organization) |
| 2 | `text.validFrom` | `Date.class` | `certificate.getNotBefore()` |
| 3 | `text.validTo` | `Date.class` | `certificate.getNotAfter()` |

---

## 9. Dynamic Class Loading

`Class.forName()` is used in three locations to provide pluggable implementations:

### FTPSession.java (lines 624-626)

```java
client = (FTPClient) Class.forName(remoteHost.getFTPClientClassName()).newInstance();
listParser = (ListParser) Class.forName(remoteHost.getListParserClassName()).newInstance();
```

**Resolved classes:**

| Registry | Name | Class |
|----------|------|-------|
| `CLIENTS` | "Default FTP Client" | `com.myjavaworld.ftp.DefaultFTPClient` |
| `CLIENTS` | "AS/400 FTP Client" | `com.myjavaworld.ftp.AS400FTPClient` |
| `PARSERS` | "Default List Parser (Unix)" | `com.myjavaworld.ftp.DefaultListParser` |
| `PARSERS` | "MS-DOS List Parser" | `com.myjavaworld.ftp.DosListParser` |

### JFTP.java (THEMES map -- used via UIManager)

| Name | Class |
|------|-------|
| "Default" | `com.myjavaworld.gui.DefaultTheme` |
| "Default - Large" | `com.myjavaworld.gui.DefaultLargeTheme` |
| "Green" | `com.myjavaworld.gui.GreenMetalTheme` |
| "Green - Large" | `com.myjavaworld.gui.GreenMetalLargeTheme` |
| "Sandstone" | `com.myjavaworld.gui.SandstoneTheme` |
| "Sandstone - Large" | `com.myjavaworld.gui.SandstoneLargeTheme` |
| "High Contrast" | `com.myjavaworld.gui.HighContrastTheme` |
| "High Contrast - Large" | `com.myjavaworld.gui.HighContrastLargeTheme` |

### OSXAdapter.java (Mac OS X integration)

| Target Class | Purpose |
|-------------|---------|
| `com.apple.eawt.Application` | Mac application menu integration |
| `com.apple.eawt.FullScreenUtilities` | Mac full-screen mode |
| Handler classes via reflection | About/Preferences/Quit handlers |

---

## 10. Serialization Map

| What | Class | serialVersionUID | Storage Location | Encryption |
|------|-------|-----------------|-----------------|------------|
| User preferences | `JFTPPreferences` | `4316033315068041786L` | `~/.jftp/data/preferences.ser` | None (plain `ObjectOutputStream`) |
| Favorites list | `List<Favorite>` | N/A (standard `ArrayList`) | `~/.jftp/data/favorites.ser` | AES-128 via `javax.crypto.SealedObject` |
| Each favorite | `Favorite` (extends `RemoteHost`) | `-8742993458243896488L` | Inside favorites.ser | Part of sealed object |
| Server certificates | JKS KeyStore | N/A | `~/.jftp/data/serverCertificates.jks` | JKS keystore password: `"changeit"` |
| Client certificates | JKS KeyStore | N/A | `~/.jftp/data/clientCertificates.jks` | JKS keystore password: `"changeit"` |

### FavoritesManager Encryption Details

- **Algorithm:** AES-128 (ECB mode, default padding)
- **Key:** Hardcoded 16-byte key in `FavoritesManager.getCipher()`
- **Wrapper:** `javax.crypto.SealedObject` wraps the `List<Favorite>`
- **Backwards compatibility:** If deserialized object is a plain `List` (pre-encryption format), it re-saves with encryption
- **Fallback:** If AES provider is unavailable, saves unencrypted

### Serialization Flow

```
Save: JFTPPreferences -> ObjectOutputStream -> preferences.ser
Load: preferences.ser -> ObjectInputStream -> JFTPPreferences

Save: List<Favorite> -> SealedObject(AES) -> ObjectOutputStream -> favorites.ser
Load: favorites.ser -> ObjectInputStream -> SealedObject -> Cipher(DECRYPT) -> List<Favorite>
```

---

## 11. Event/Listener System

### Listeners Registered on FTPClient (from ftpapi)

| Listener Interface | Events | Registered By | Handler |
|-------------------|--------|---------------|---------|
| `FTPConnectionListener` | `connectionOpened()`, `connectionClosed()` | `FTPSession.connect()` | `FTPSession` -- updates UI, title, toolbar |
| `ControlConnectionListener` | `commandSent(ControlConnectionEvent)`, `replyReceived(ControlConnectionEvent)` | `FTPSession.connect()` | `FTPSession` -- writes to StatusWindow |
| `DataConnectionListener` | `dataTransferred(DataConnectionEvent)` | `FTPSession.connect()` | `FTPSession` -- updates bytes transferred counter |

### Listeners Registered on Zip/Unzip

| Listener Interface | Events | Registered By | Handler |
|-------------------|--------|---------------|---------|
| `ZipListener` | `beginFile(ZipEvent)`, `endFile(ZipEvent)` | `FTPSession.zipAndUpload()`, `downloadAndUnzip()` | `FTPSession` -- updates status bar |
| `ProgressListener` | `progressChanged(ProgressEvent)` | `FTPSession.zipAndUpload()`, `downloadAndUnzip()` | `FTPSession` -- updates progress bar |

### UI Event Listeners

| Component | Listener Interface | Handler | Actions |
|-----------|-------------------|---------|---------|
| `JFTP` (main window) | `WindowListener` | `JFTP` | `windowClosing` -> `exit()`, `windowOpened` -> maximize + auto-update |
| `JTabbedPane` (tabs) | `ChangeListener` | `JFTP` | `stateChanged` -> `updateToolBar()` |
| `LocalPane` table | `ListSelectionListener` | `LocalPane` | Updates status bar and toolbar on selection change |
| `LocalPane` table | `MouseListener` | `LocalPane` | Double-click open, right-click popup, header sort |
| `RemotePane` table | `ListSelectionListener` | `RemotePane` | Updates status bar and toolbar on selection change |
| `RemotePane` table | `MouseListener` | `RemotePane` | Double-click navigate/open, right-click popup, header sort |
| `Timer` (transfer timing) | `ActionListener` | `FTPSession` | Increments elapsed time counter |
| `FileChangeMonitor` | `FileChangeListener` | `FTPSession` | Re-uploads locally edited remote file |

### Event Flow During File Transfer (Download)

```
1. FTPSession.download() called
2. SwingWorker thread starts
3. client.download() begins
   -> ControlConnectionEvent (RETR command sent)
   -> ControlConnectionEvent (server reply)
   -> DataConnectionEvent (bytes transferred, repeating)
4. Timer ticks -> ActionEvent -> FTPSession updates status bar
5. Transfer complete
   -> ControlConnectionEvent (226 Transfer complete)
6. Local pane refreshed
```

---

## 12. External API Contract (ftpapi)

The JFTP application depends on these interfaces from `com.myjavaworld:ftpapi:3.0.0`:

### FTPClient Interface

The core FTP protocol abstraction. Implementations: `DefaultFTPClient`, `AS400FTPClient`.

| Method Group | Key Methods |
|-------------|-------------|
| **Connection** | `connect(host, port)`, `disconnect()`, `isConnected()`, `login(user, pass, acct)` |
| **Configuration** | `setTimeout(int)`, `setBufferSize(int)`, `setPassive(boolean)`, `setSSLUsage(int)`, `setSSLContext(SSLContext)`, `setDataChannelUnencrypted(boolean)` |
| **Navigation** | `setWorkingDirectory(path)`, `getWorkingDirectory()`, `list(ListParser, dir)`, `getParent(ListParser, file)` |
| **Transfer** | `download(RemoteFile, LocalFile, int type, boolean append)`, `upload(LocalFile, RemoteFile, int type, boolean append)` |
| **File Operations** | `deleteFile(RemoteFile)`, `makeDirectory(path)`, `rename(old, new)`, `changePermissions(RemoteFile, int)` |
| **Commands** | `executeCommand(String)` |
| **Listeners** | `addFTPConnectionListener()`, `addControlConnectionListener()`, `addDataConnectionListener()` |

### ListParser Interface

Parses FTP LIST output into `RemoteFile` objects. Implementations: `DefaultListParser` (Unix), `DosListParser` (MS-DOS).

| Method | Description |
|--------|-------------|
| `parse(String[], RemoteFile parent)` | Parses raw LIST output lines into `RemoteFile[]` |
| `createRemoteFile(RemoteFile parent, String name)` | Creates a new `RemoteFile` with the given parent and name |

### FTPConstants Interface

Protocol constants used throughout the application.

| Constant Group | Values |
|---------------|--------|
| Transfer types | `TYPE_ASCII`, `TYPE_BINARY` |
| SSL modes | `USE_NO_SSL`, `USE_EXPLICIT_SSL`, `USE_IMPLICIT_SSL` |
| Ports | `DEFAULT_PORT` (21), `DEFAULT_IMPLICIT_SSL_PORT` (990) |
| Sizes | `DEFAULT_TIMEOUT`, `DEFAULT_BUFFER_SIZE` |

### Event Classes (from ftpapi)

| Event | Source | Listener Interface |
|-------|--------|-------------------|
| `FTPConnectionEvent` | `FTPClient` | `FTPConnectionListener` |
| `ControlConnectionEvent` | `FTPClient` | `ControlConnectionListener` |
| `DataConnectionEvent` | `FTPClient` | `DataConnectionListener` |

---

## 13. Singleton Pattern Usage

All 31 action classes in `com.myjavaworld.jftp.actions` follow the same singleton pattern:

```java
public class XxxAction implements ActionListener {
    private JFTP jftp = null;
    private static XxxAction instance = null;

    private XxxAction(JFTP jftp) {
        this.jftp = jftp;
    }

    public static synchronized XxxAction getInstance(JFTP jftp) {
        if (instance == null) {
            if (instance == null) {  // double-check (redundant)
                instance = new XxxAction(jftp);
            }
        }
        return instance;
    }

    public void actionPerformed(ActionEvent evt) {
        // delegates to FTPSession or JFTP
    }
}
```

### Complete List of Action Singletons (31)

| Action Class | Triggered By | Delegates To |
|-------------|-------------|-------------|
| `AbortAction` | Menu/Toolbar | `FTPSession.abort()` |
| `ChangeLocalDirectoryAction` | Menu | `FTPSession.changeLocalDirectory()` |
| `ChangeRemoteDirectoryAction` | Menu | `FTPSession.changeRemoteDirectory()` |
| `ConnectAction` | Menu/Toolbar | Shows `ConnectionDlg`, then `FTPSession.connect()` |
| `DeleteLocalFileAction` | Menu/Popup | `FTPSession.deleteLocalFiles()` |
| `DeleteRemoteFileAction` | Menu/Popup | `FTPSession.deleteRemoteFiles()` |
| `DisconnectAction` | Menu/Toolbar | `FTPSession.disconnect()` |
| `DownloadAction` | Menu/Toolbar/Popup | `FTPSession.download()` |
| `DownloadAndUnzipAction` | Menu | Shows dialog, then `FTPSession.downloadAndUnzip()` |
| `DownloadAsAction` | Menu/Popup | Shows dialog, then `FTPSession.download()` |
| `EditLocalFileAction` | Menu/Popup | Opens file with system editor |
| `EditRemoteFileAction` | Menu/Popup | Downloads, opens editor, monitors for changes |
| `EmailLocalFileAction` | Menu | Opens email client with attachment |
| `EmailRemoteFileAction` | Menu | Downloads then emails |
| `ManageCertificatesAction` | Menu | Shows `CertificateManagerDlg` |
| `ManageFavoritesAction` | Menu | Shows `FavoritesDlg` |
| `NewLocalDirectoryAction` | Menu/Popup | Shows dialog, creates local directory |
| `NewLocalFileAction` | Menu/Popup | Shows dialog, creates local file |
| `NewRemoteDirectoryAction` | Menu/Popup | `FTPSession.makeRemoteDirectory()` |
| `NewRemoteFileAction` | Menu/Popup | `FTPSession.createRemoteFile()` |
| `NewSessionAction` | Menu/Toolbar | `JFTP.newSession()` |
| `OpenLocalFileAction` | Menu/Popup | Opens file with system application |
| `OpenRemoteFileAction` | Menu/Popup | Downloads to temp, opens with system application |
| `PrintLocalFileAction` | Menu | Prints local file |
| `PrintRemoteFileAction` | Menu | Downloads then prints |
| `ReconnectAction` | Menu/Toolbar | `FTPSession.connect()` with last `RemoteHost` |
| `RenameLocalFileAction` | Menu/Popup | Shows dialog, renames local file |
| `RenameRemoteFileAction` | Menu/Popup | `FTPSession.renameRemoteFile()` |
| `UploadAction` | Menu/Toolbar/Popup | `FTPSession.upload()` |
| `UploadAsAction` | Menu/Popup | Shows dialog, then `FTPSession.upload()` |
| `ZipAndUploadAction` | Menu | Shows dialog, then `FTPSession.zipAndUpload()` |

---

## 14. Resource Bundle System

### Bundle Distribution

| Locale | Directory | File Count | Coverage |
|--------|-----------|------------|----------|
| English (default) | `src/main/resources/` | 57 | Full |
| German (`de`) | `src/main/resources_de/` | 57 | Full |
| Traditional Chinese (`zh_TW`) | `src/main/resources_zh_TW/` | 57 | Full |

**Total:** 171 `.properties` files across 3 locales (57 base bundles x 3 locales).

### Bundle Loading

All bundles are loaded through `com.myjavaworld.util.ResourceLoader`, which:
1. Wraps `ResourceBundle.getBundle()` with the current `Locale`
2. On `MissingResourceException`: prints error to stderr and calls `System.exit(1)`

### Bundle Usage Pattern

Each class that needs i18n text loads its own bundle:

```java
private static ResourceBundle resources = ResourceLoader.getBundle("com.myjavaworld.jftp.ClassName");
```

### Package Distribution of Bundles

| Package | Bundle Count | Examples |
|---------|-------------|---------|
| `com.myjavaworld.jftp` | 48 | `JFTP`, `FTPSession`, `LocalPane`, `ConnectionDlg`, etc. |
| `com.myjavaworld.jftp.ssl` | 5 | `CertificateManagerDlg`, `SecurityWarningDlg`, etc. |
| `com.myjavaworld.gui` | 3 | `EditPopupMenu`, `LicenseAgreementDlg`, `ProgressDialog` |
| `com.myjavaworld.util` | 1 | `CommonResources` |
