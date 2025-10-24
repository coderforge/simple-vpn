#!/bin/bash

# Simple VPN Setup Script
set -e

echo "Setting up Simple VPN project..."

# Check if Java is installed
if ! command -v java &> /dev/null; then
    echo "Error: Java is not installed. Please install Java 11 or higher."
    echo "Ubuntu/Debian: sudo apt-get install openjdk-11-jdk"
    echo "CentOS/RHEL: sudo yum install java-11-openjdk-devel"
    echo "Fedora: sudo dnf install java-11-openjdk-devel"
    exit 1
fi

# Check Java version
JAVA_VERSION=$(java -version 2>&1 | head -n 1 | cut -d'"' -f2 | cut -d'.' -f1)
if [ "$JAVA_VERSION" -lt 11 ]; then
    echo "Error: Java 11 or higher is required. Found Java $JAVA_VERSION"
    exit 1
fi

echo "Java version: $(java -version 2>&1 | head -n 1)"

# Check if Gradle is available
if ! command -v gradle &> /dev/null; then
    echo "Gradle not found. Using Gradle wrapper..."
    GRADLE_CMD="./gradlew"
else
    echo "Using system Gradle: $(gradle --version | head -n 1)"
    GRADLE_CMD="gradle"
fi

# Create necessary directories
mkdir -p build
mkdir -p logs

# Download Gradle wrapper if not present
if [ ! -f "gradle/wrapper/gradle-wrapper.jar" ]; then
    echo "Downloading Gradle wrapper..."
    $GRADLE_CMD wrapper
fi

# Build the project
echo "Building project..."
$GRADLE_CMD build

# Check if C++ compiler is available
if command -v g++ &> /dev/null; then
    echo "Building C++ backend..."
    $GRADLE_CMD buildCpp
else
    echo "Warning: g++ not found. C++ backend not built."
    echo "Install g++ to build the C++ backend:"
    echo "  Ubuntu/Debian: sudo apt-get install g++"
    echo "  CentOS/RHEL: sudo yum install gcc-c++"
    echo "  Fedora: sudo dnf install gcc-c++"
fi

echo ""
echo "Setup complete!"
echo ""
echo "To run the Java application:"
echo "  $GRADLE_CMD run"
echo ""
echo "To run the C++ backend (Linux only):"
echo "  sudo ./build/vpn_backend"
echo ""
echo "To run the executable JAR:"
echo "  java -jar build/libs/vpn-client.jar"
echo ""
echo "For more information, see README.md"