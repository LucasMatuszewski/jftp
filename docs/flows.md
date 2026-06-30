# Data and User Flows in JFTP

This document describes the primary workflows and data movements within the JFTP application using Mermaid diagrams.

## 🏗️ System Architecture

The following diagram illustrates the high-level component relationship of the application.

```mermaid
graph TB
    subgraph UI_Layer [Presentation Layer]
        App[👤 JFTPApplication] --> Main[🖼️ JFTP Main Window]
        Main --> Session[📑 FTPSession Tab]
        Session --> LP[📂 LocalPane]
        Session --> RP[🌐 RemotePane]
        Session --> SB[📊 StatusBar]
    end

    subgraph Logic_Layer [Session & Logic Layer]
        Session --> Prefs[⚙️ JFTPPreferences]
        Session --> Client[🔌 FTPClient]
        Session --> SW[🧵 SwingWorker]
    end

    subgraph External_Layer [External Layer]
        Client --> Server[📡 FTP Server]
        Prefs --> Disk[💾 preferences.ser]
    end

    %% Styling
    classDef primary fill:#90EE90,stroke:#333,stroke-width:2px,color:darkgreen
    classDef secondary fill:#87CEEB,stroke:#333,stroke-width:2px,color:darkblue
    classDef external fill:#E6E6FA,stroke:#333,stroke-width:2px,color:darkblue

    class App,Main,Session,LP,RP,SB primary
    class Prefs,Client,SW secondary
    class Server,Disk external
```

## 🔐 Connection Flow

The sequence diagram below details the process of establishing a secure or standard FTP connection.

```mermaid
sequenceDiagram
    autonumber
    participant User as 👤 User
    participant Session as 📑 FTPSession
    participant Client as 🔌 FTPClient
    participant Server as 📡 FTP Server

    User->>Session: Initiate Connect (Host, User, Pass)
    Session->>Session: Load Client/Parser via Reflection
    Session->>Client: setSSLUsage() / setPassive()
    Session->>Client: connect(host, port)
    Client->>Server: TCP Connection
    Server-->>Client: Connection Established
    Session->>Client: login(user, pass, account)
    Client->>Server: USER / PASS commands
    Server-->>Client: 230 User logged in
    Session->>Client: setWorkingDirectory(initialDir)
    Client->>Server: CWD command
    Server-->>Client: 250 Directory changed
    Session->>Client: list(filter)
    Client->>Server: LIST/NLST command
    Server-->>Client: File List Data
    Session->>Session: Update RemotePane View
```

## 🚀 File Transfer Workflow

This activity diagram describes the asynchronous process of uploading or downloading files.

```mermaid
flowchart TD
    Start([🚀 Start Transfer]) --> Select[🖱️ Select File in Pane]
    Select --> Trigger[⚡ Trigger Upload/Download]
    Trigger --> SW[🧵 Start SwingWorker]
    
    subgraph Background_Thread [Worker Thread]
        SW --> Init[⚙️ Initialize FTP Client Transfer]
        Init --> Transfer[🔄 Stream Data]
        Transfer --> Progress{📈 Progress?}
        Progress -->|Yes| Event[📨 Fire DataConnectionEvent]
        Event --> Transfer
        Progress -->|No| EndTransfer[✅ Transfer Complete]
    end

    subgraph UI_Thread [Event Dispatch Thread]
        Event --> UpdateSB[📊 Update StatusBar]
        EndTransfer --> RefreshPane[🔄 Refresh Local/Remote Pane]
        RefreshPane --> Done([🏁 Done])
    end

    %% Styling
    classDef worker fill:#87CEEB,stroke:#333,stroke-width:2px,color:darkblue
    classDef ui fill:#90EE90,stroke:#333,stroke-width:2px,color:darkgreen
    
    class Init,Transfer,Progress,Event,EndTransfer worker
    class UpdateSB,RefreshPane,Done ui
```

## 💾 Preference Data Flow

The flow of configuration data from storage to the application.

```mermaid
flowchart LR
    Disk[(💾 preferences.ser)] -->|Deserialize| Prefs[⚙️ JFTPPreferences]
    Prefs -->|Inject| Main[🖼️ JFTP Window]
    Main -->|Read| Session[📑 FTPSession]
    Session -->|Configure| Client[🔌 FTPClient]
    
    User[👤 User] -->|Change Setting| Prefs
    Prefs -->|Serialize| Disk
    
    classDef primary fill:#90EE90,stroke:#333,stroke-width:2px,color:darkgreen
    classDef secondary fill:#87CEEB,stroke:#333,stroke-width:2px,color:darkblue
    classDef external fill:#E6E6FA,stroke:#333,stroke-width:2px,color:darkblue
    
    class Main,Session primary
    class Prefs secondary
    class Disk,User external
```
