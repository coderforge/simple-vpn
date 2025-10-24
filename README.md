# Simple VPN

A cross-platform VPN implementation with Java frontend and C++ backend for Linux systems.

## Features

- **Cross-platform Java GUI**: Works on Windows, Linux, and macOS
- **C++ Backend**: High-performance packet handling for Linux
- **TUN Interface**: Creates and manages TUN interfaces
- **Network Communication**: UDP-based packet forwarding
- **Simple Configuration**: JSON-based configuration
- **Logging**: Comprehensive logging with Logback

## Prerequisites

### For Java Development (Windows/IntelliJ)
- Java 11 or higher
- Gradle 7.0 or higher
- IntelliJ IDEA (recommended)

### For C++ Compilation (Linux)
- GCC 7.0 or higher with C++17 support
- Linux kernel with TUN/TAP support
- Root privileges for TUN interface creation

## Building

### Java Application
```bash
# Build the Java application
./gradlew build

# Create executable JAR
./gradlew shadowJar

# Run the application
./gradlew run
```

### C++ Backend (Linux)
```bash
# Compile C++ backend
./gradlew buildCpp

# Or manually compile
g++ -o build/vpn_backend src/main/cpp/vpn_backend.cpp src/main/cpp/tun_interface.cpp src/main/cpp/packet_handler.cpp -std=c++17 -O2
```

## Usage

### Java GUI Application
1. Run the application: `./gradlew run`
2. Click "Connect" to start the VPN
3. Click "Disconnect" to stop the VPN

### Command Line Options
```bash
# Java application
java -jar build/libs/vpn-client.jar --server 192.168.1.100:8080 --tun tun0 --local-ip 10.0.0.1

# C++ backend
./build/vpn_backend --tun tun0 --local-ip 10.0.0.1 --remote-ip 10.0.0.2
```

## Configuration

The application can be configured via:
1. Command line arguments
2. JSON configuration file (`src/main/resources/vpn-config.json`)
3. Default values

### Configuration Options
- `serverHost`: VPN server hostname/IP
- `serverPort`: VPN server port
- `tunInterface`: TUN interface name
- `localIp`: Local IP address
- `remoteIp`: Remote IP address
- `subnet`: Subnet configuration
- `debugMode`: Enable debug logging

## Architecture

### Java Components
- **VpnApplication**: Main application entry point
- **VpnService**: Core VPN service coordination
- **TunInterface**: TUN interface wrapper
- **VpnClient**: Network communication client
- **VpnServer**: Network communication server
- **VpnGui**: Swing-based GUI

### C++ Components
- **vpn_backend**: Main C++ application
- **TunInterface**: Linux TUN interface management
- **PacketHandler**: Packet processing and forwarding

## Development

### Project Structure
```
src/
├── main/
│   ├── java/com/vpn/
│   │   ├── VpnApplication.java
│   │   ├── config/
│   │   ├── service/
│   │   ├── network/
│   │   ├── tun/
│   │   └── ui/
│   ├── cpp/
│   │   ├── vpn_backend.cpp
│   │   ├── tun_interface.h/cpp
│   │   └── packet_handler.h/cpp
│   └── resources/
│       ├── logback.xml
│       └── vpn-config.json
├── test/
└── build.gradle
```

### Building from IntelliJ on Windows

1. **Import Project**:
   - Open IntelliJ IDEA
   - Import project from `build.gradle`
   - Let Gradle sync dependencies

2. **Configure C++ Compilation**:
   - Install WSL2 (Windows Subsystem for Linux)
   - Install GCC in WSL2: `sudo apt install gcc g++`
   - Configure Gradle to use WSL2 for C++ compilation

3. **Run Configuration**:
   - Create a new "Application" run configuration
   - Main class: `com.vpn.VpnApplication`
   - VM options: `-Djava.library.path=build/libs`

## Security Notes

⚠️ **This is a demonstration project and should not be used in production without proper security measures:**

- No encryption implemented
- No authentication
- No packet validation
- No security hardening

## License

This project is licensed under the MIT License - see the LICENSE file for details.

## Contributing

1. Fork the repository
2. Create a feature branch
3. Make your changes
4. Add tests if applicable
5. Submit a pull request

## Troubleshooting

### Common Issues

1. **TUN Interface Creation Fails**:
   - Ensure running with root privileges
   - Check if TUN/TAP is enabled in kernel
   - Verify `/dev/net/tun` exists

2. **Compilation Errors**:
   - Ensure GCC supports C++17
   - Check all dependencies are installed
   - Verify file paths are correct

3. **Network Issues**:
   - Check firewall settings
   - Verify port availability
   - Ensure proper routing configuration

### Debug Mode
Enable debug mode for detailed logging:
```bash
java -jar build/libs/vpn-client.jar --debug
```