#!/bin/bash

# Simple VPN Build Script
set -e

echo "Building Simple VPN..."

# Create build directory
mkdir -p build

# Detect operating system
OS=$(uname -s)
ARCH=$(uname -m)

echo "Detected OS: $OS, Architecture: $ARCH"

# Build Java application
echo "Building Java application..."
./gradlew clean build

# Build C++ backend (Linux only)
if [[ "$OS" == "Linux" ]]; then
    echo "Building C++ backend for Linux..."
    
    # Check if g++ is available
    if command -v g++ &> /dev/null; then
        g++ -std=c++17 -O2 -Wall -Wextra \
            -o build/vpn_backend \
            src/main/cpp/vpn_backend.cpp \
            src/main/cpp/tun_interface.cpp \
            src/main/cpp/packet_handler.cpp
        
        echo "C++ backend built successfully: build/vpn_backend"
    else
        echo "Warning: g++ not found. C++ backend not built."
        echo "Install g++ to build the C++ backend:"
        echo "  Ubuntu/Debian: sudo apt-get install g++"
        echo "  CentOS/RHEL: sudo yum install gcc-c++"
        echo "  Fedora: sudo dnf install gcc-c++"
    fi
else
    echo "C++ backend not built (Linux only)"
fi

# Create executable JAR
echo "Creating executable JAR..."
./gradlew shadowJar

echo "Build complete!"
echo ""
echo "To run the Java application:"
echo "  ./gradlew run"
echo ""
echo "To run the C++ backend (Linux only):"
echo "  sudo ./build/vpn_backend"
echo ""
echo "To run the executable JAR:"
echo "  java -jar build/libs/vpn-client.jar"