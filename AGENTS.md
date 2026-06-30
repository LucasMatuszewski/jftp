# JFTP Agent Instructions

This project is a legacy Java 5 FTP client with a Swing GUI.

## 🛠 Tech Stack
- **Java**: 1.5 (Target/Source)
- **Build**: Maven
- **UI**: Java Swing
- **Core**: `ftpapi` (External library)

## 🤖 Agent Guidelines

### 1. Documentation Maintenance (CRITICAL)
The project is undergoing modernization. **You MUST update these instructions and any related agent guide files continuously** as you modify the code. If you change a design pattern, refactor a package, or update a dependency, the corresponding `AGENTS.md` or `CLAUDE.md` file must be updated immediately to reflect the current state of the project.

### 2. Documentation Strategy
- **User/Developer Docs**: Detailed technical documentation regarding how the system works should be placed in the `/docs` folder in Markdown format.
- **Agent Guides**: 
    - `AGENTS.md` (Root): General project overview and high-level rules.
    - Specialized guides: Place specific `AGENTS.md` or `CLAUDE.md` files within the nested folders of the system (e.g., `src/main/java/com/myjavaworld/jftp/ssl/AGENTS.md`) to provide context for those specific modules.

### 3. Development Standards
- Mimic existing code style unless explicitly told to modernize.
- When modernizing, prefer incremental changes to avoid breaking the legacy system.
- Always verify changes with a build check if possible.

## 📂 Project Structure Overview
- `src/main/java/com/myjavaworld/jftp`: Core application logic and GUI.
- `src/main/java/com/myjavaworld/gui`: Custom Swing components.
- `src/main/java/com/myjavaworld/util`: Common utility classes.
- `src/main/java/com/myjavaworld/zip`: Zip/Unzip logic.

## 📚 Documentation
- `docs/structure.md`: Project file and folder overview.
- `docs/flows.md`: Data and user flow diagrams.

