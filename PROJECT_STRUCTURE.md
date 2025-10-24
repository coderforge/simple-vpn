# Simple VPN - Project Structure

## Overview
This project implements a simple VPN with a Java frontend and C++ backend. The Java application provides a cross-platform GUI and network communication, while the C++ backend handles low-level TUN interface operations on Linux.

## Project Structure

```
simple-vpn/
├── build.gradle                 # Gradle build configuration
├── settings.gradle              # Gradle settings
├── gradle.properties            # Gradle properties
├── Makefile                     # C++ build configuration
├── build.sh                     # Linux build script
├── build.bat                    # Windows build script
├── README.md                    # Main documentation
├── PROJECT_STRUCTURE.md         # This file
├── LICENSE                      # License file
├── .gitignore                   # Git ignore rules
│
├── src/
│   ├── main/
│   │   ├── java/com/vpn/        # Java source code
│   │   │   ├── VpnApplication.java      # Main application entry point
│   │   │   ├── config/
│   │   │   │   └── VpnConfig.java       # Configuration management
│   │   │   ├── service/
│   │   │   │   └── VpnService.java      # Core VPN service
│   │   │   ├── network/
│   │   │   │   ├── VpnClient.java       # Network client
│   │   │   │   └── VpnServer.java       # Network server
│   │   │   ├── tun/
│   │   │   │   └── TunInterface.java    # TUN interface wrapper
│   │   │   └── ui/
│   │   │       └── VpnGui.java          # Swing GUI
│   │   ├── cpp/                 # C++ source code
│   │   │   ├── vpn_backend.cpp          # Main C++ application
│   │   │   ├── tun_interface.h          # TUN interface header
│   │   │   ├── tun_interface.cpp        # TUN interface implementation
│   │   │   ├── packet_handler.h         # Packet handler header
│   │   │   └── packet_handler.cpp       # Packet handler implementation
│   │   └── resources/           # Application resources
│   │       ├── logback.xml              # Logging configuration
│   │       └── vpn-config.json          # Default configuration
│   └── test/
│       └── java/com/vpn/        # Java test code
│           └── VpnApplicationTest.java  # Unit tests
│
└── build/                       # Build output directory
    ├── libs/                    # JAR files
    ├── classes/                 # Compiled Java classes
    └── vpn_backend              # C++ executable (Linux)
```

## Component Descriptions

### Java Components

#### VpnApplication.java
- **Purpose**: Main entry point for the Java application
- **Responsibilities**: 
  - Initialize configuration
  - Start VPN service
  - Launch GUI
  - Handle application lifecycle

#### VpnConfig.java
- **Purpose**: Configuration management
- **Responsibilities**:
  - Load configuration from command line args
  - Load configuration from JSON file
  - Provide default values
  - Save configuration to file

#### VpnService.java
- **Purpose**: Core VPN service coordination
- **Responsibilities**:
  - Coordinate between TUN interface and network
  - Manage packet forwarding
  - Handle service lifecycle
  - Thread management

#### TunInterface.java
- **Purpose**: Cross-platform TUN interface wrapper
- **Responsibilities**:
  - Abstract TUN operations
  - Handle platform-specific differences
  - Provide simple read/write interface

#### VpnClient.java
- **Purpose**: Network communication client
- **Responsibilities**:
  - Connect to VPN server
  - Send/receive packets
  - Handle network errors
  - Manage connection state

#### VpnServer.java
- **Purpose**: Network communication server
- **Responsibilities**:
  - Accept client connections
  - Handle multiple clients
  - Forward packets between clients
  - Manage client lifecycle

#### VpnGui.java
- **Purpose**: User interface
- **Responsibilities**:
  - Provide connect/disconnect controls
  - Display status information
  - Show log output
  - Handle user interactions

### C++ Components

#### vpn_backend.cpp
- **Purpose**: Main C++ application
- **Responsibilities**:
  - Parse command line arguments
  - Initialize components
  - Manage main event loop
  - Handle signals

#### tun_interface.h/cpp
- **Purpose**: Linux TUN interface management
- **Responsibilities**:
  - Create TUN devices
  - Configure network interfaces
  - Read/write packets
  - Execute system commands

#### packet_handler.h/cpp
- **Purpose**: Packet processing and forwarding
- **Responsibilities**:
  - Process incoming packets
  - Forward packets to network
  - Handle packet queuing
  - Manage packet lifecycle

## Build System

### Gradle (Java)
- **Build file**: `build.gradle`
- **Dependencies**: 
  - SLF4J for logging
  - Logback for log implementation
  - Jackson for JSON processing
  - Apache Commons Lang
  - JUnit for testing
- **Tasks**:
  - `build`: Compile Java code
  - `test`: Run tests
  - `shadowJar`: Create executable JAR
  - `buildCpp`: Compile C++ backend

### Make (C++)
- **Build file**: `Makefile`
- **Compiler**: GCC with C++17 support
- **Flags**: `-std=c++17 -O2 -Wall -Wextra`
- **Target**: `build/vpn_backend`

## Configuration

### Command Line Arguments
- `--server <host:port>`: VPN server address
- `--tun <name>`: TUN interface name
- `--local-ip <ip>`: Local IP address
- `--remote-ip <ip>`: Remote IP address
- `--debug`: Enable debug mode

### JSON Configuration
- **File**: `src/main/resources/vpn-config.json`
- **Format**: JSON with key-value pairs
- **Override**: Command line arguments override JSON values

## Dependencies

### Java Dependencies
- **Java 11+**: Required for compilation and runtime
- **Gradle 7.0+**: Required for building
- **IntelliJ IDEA**: Recommended IDE

### C++ Dependencies
- **GCC 7.0+**: Required for compilation
- **Linux Kernel**: TUN/TAP support required
- **Root Privileges**: Required for TUN interface creation

## Development Workflow

### From IntelliJ on Windows
1. Import project using `build.gradle`
2. Let Gradle sync dependencies
3. Run `VpnApplication` main class
4. For C++ development, use WSL2

### From Linux
1. Install dependencies: `sudo apt-get install g++`
2. Build: `./build.sh`
3. Run: `sudo ./build/vpn_backend`

### Testing
1. Run Java tests: `./gradlew test`
2. Test C++ compilation: `make cpp`
3. Test full build: `./build.sh`

## Security Considerations

⚠️ **This is a demonstration project and should not be used in production without proper security measures:**

- No encryption implemented
- No authentication
- No packet validation
- No security hardening
- No access control

## Future Enhancements

### Planned Features
- [ ] Encryption support (AES, ChaCha20)
- [ ] Authentication (PSK, certificates)
- [ ] Packet validation
- [ ] Windows TUN support
- [ ] macOS TUN support
- [ ] Configuration GUI
- [ ] Logging improvements
- [ ] Performance optimization

### Technical Debt
- [ ] Error handling improvements
- [ ] Memory management
- [ ] Thread safety
- [ ] Resource cleanup
- [ ] Documentation updates