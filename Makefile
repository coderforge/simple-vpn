# Simple VPN Makefile
CXX = g++
CXXFLAGS = -std=c++17 -O2 -Wall -Wextra
TARGET = build/vpn_backend
SOURCES = src/main/cpp/vpn_backend.cpp src/main/cpp/tun_interface.cpp src/main/cpp/packet_handler.cpp
OBJECTS = $(SOURCES:.cpp=.o)

.PHONY: all clean cpp java test

all: cpp java

cpp: $(TARGET)

$(TARGET): $(OBJECTS)
	@mkdir -p build
	$(CXX) $(OBJECTS) -o $(TARGET)

%.o: %.cpp
	$(CXX) $(CXXFLAGS) -c $< -o $@

java:
	./gradlew build

test:
	./gradlew test

clean:
	rm -f $(OBJECTS) $(TARGET)
	./gradlew clean

install-deps:
	@echo "Installing dependencies..."
	@echo "For Ubuntu/Debian:"
	@echo "sudo apt-get update"
	@echo "sudo apt-get install gcc g++ make"
	@echo "For CentOS/RHEL:"
	@echo "sudo yum install gcc gcc-c++ make"
	@echo "For Fedora:"
	@echo "sudo dnf install gcc gcc-c++ make"

help:
	@echo "Available targets:"
	@echo "  all      - Build both C++ and Java components"
	@echo "  cpp      - Build C++ backend only"
	@echo "  java     - Build Java application only"
	@echo "  test     - Run tests"
	@echo "  clean    - Clean build artifacts"
	@echo "  install-deps - Show dependency installation commands"
	@echo "  help     - Show this help message"