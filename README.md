# JPremium

A modern authentication plugin for Minecraft proxy networks supporting **BungeeCord**, **Velocity**, and **Paper / Spigot / Folia** backend servers.

## Features

- **Multi-Platform Single JAR**: Runs on BungeeCord (`bungee.yml`), Velocity (`velocity-plugin.json`), and Paper/Spigot/Folia (`plugin.yml`).
- **Authentication & Security**:
  - Premium / Cracked / Bedrock (Floodgate) account detection and UUID handling.
  - Password hashing with `SHA-256`, `SHA-512`, and `BCrypt` (with automatic rehashing).
  - TOTP Two-Factor Authentication (`GoogleAuthenticator`), email password recovery (`Jakarta Mail`), and map-based CAPTCHA.
  - Automatic session management and brute-force rate limiting.
- **Storage Backends**:
  - SQLite (flat-file), MySQL, MariaDB, and PostgreSQL via HikariCP.
  - Runtime dependency downloading and relocation via `DependencyManager`.
- **Backend Protections**:
  - Handshake access-token validation (Paper native `PlayerHandshakeEvent`, ProtocolLib, or Velocity modern forwarding / BungeeGuard).
  - Unauthenticated movement/interaction restrictions and `PlaceholderAPI` integration.

## Project Structure

```text
src/main/java/com/jakub/jpremium/
├── backend/              # Paper/Spigot/Folia backend plugin
│   ├── feature/          # Captcha renderer, plugin messaging, PlaceholderAPI
│   ├── handshake/        # Handshake validation (Paper & ProtocolLib)
│   └── listener/         # Player session & movement/interaction restrictions
├── bungee/               # BungeeCord proxy implementation
│   ├── command/          # Base/system commands
│   │   ├── admin/        # Admin Force* commands
│   │   └── player/       # Player authentication commands
│   └── listener/         # BungeeCord event listeners & pre-login task
├── velocity/             # Velocity proxy implementation
│   ├── command/          # Base/system commands
│   │   ├── admin/        # Admin Force* commands
│   │   └── player/       # Player authentication commands
│   └── listener/         # Velocity event listeners & pre-login task
├── common/               # Shared core modules
│   ├── crypto/           # PasswordHasher
│   ├── dependency/       # Runtime dependency loader & relocator
│   ├── exception/        # Login flow exceptions
│   ├── resolver/         # Mojang profile resolver
│   ├── storage/          # UserRepository & SQL/HikariCP connection factories
│   ├── user/             # UserProfile & UserManager
│   └── util/             # Common utilities & SecurityCache
└── proxy/api/            # Public Proxy API & Events (BungeeCord & Velocity)
```

## Building

### Requirements

- **JDK 17+** (targets Java 17 via `--release 17`)
- **Apache Maven 3.8+**

### Build Command

```bash
mvn clean package
```

The shaded plugin JAR will be generated in `target/jpremium-1.26.0.jar`.
