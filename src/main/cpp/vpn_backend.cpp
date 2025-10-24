#include <iostream>
#include <string>
#include <thread>
#include <chrono>
#include <signal.h>
#include "tun_interface.h"
#include "packet_handler.h"

class VpnBackend {
private:
    TunInterface tunInterface;
    PacketHandler packetHandler;
    bool running;
    std::thread tunThread;
    std::thread networkThread;

public:
    VpnBackend() : running(false) {}
    
    ~VpnBackend() {
        stop();
    }
    
    bool initialize(const std::string& tunName, const std::string& localIp, const std::string& remoteIp) {
        std::cout << "Initializing VPN backend..." << std::endl;
        
        if (!tunInterface.create(tunName)) {
            std::cerr << "Failed to create TUN interface" << std::endl;
            return false;
        }
        
        if (!tunInterface.configure(localIp, remoteIp)) {
            std::cerr << "Failed to configure TUN interface" << std::endl;
            return false;
        }
        
        if (!packetHandler.initialize()) {
            std::cerr << "Failed to initialize packet handler" << std::endl;
            return false;
        }
        
        std::cout << "VPN backend initialized successfully" << std::endl;
        return true;
    }
    
    void start() {
        if (running) {
            std::cout << "VPN backend is already running" << std::endl;
            return;
        }
        
        running = true;
        
        // Start TUN interface thread
        tunThread = std::thread([this]() {
            this->tunInterfaceLoop();
        });
        
        // Start network thread
        networkThread = std::thread([this]() {
            this->networkLoop();
        });
        
        std::cout << "VPN backend started" << std::endl;
    }
    
    void stop() {
        if (!running) {
            return;
        }
        
        running = false;
        
        if (tunThread.joinable()) {
            tunThread.join();
        }
        
        if (networkThread.joinable()) {
            networkThread.join();
        }
        
        tunInterface.destroy();
        packetHandler.cleanup();
        
        std::cout << "VPN backend stopped" << std::endl;
    }
    
    bool isRunning() const {
        return running;
    }

private:
    void tunInterfaceLoop() {
        std::cout << "TUN interface loop started" << std::endl;
        
        while (running) {
            std::vector<uint8_t> packet = tunInterface.readPacket();
            if (!packet.empty()) {
                // Process packet and forward to network
                packetHandler.processPacket(packet);
            }
            
            std::this_thread::sleep_for(std::chrono::milliseconds(1));
        }
        
        std::cout << "TUN interface loop stopped" << std::endl;
    }
    
    void networkLoop() {
        std::cout << "Network loop started" << std::endl;
        
        while (running) {
            std::vector<uint8_t> packet = packetHandler.receivePacket();
            if (!packet.empty()) {
                // Forward packet to TUN interface
                tunInterface.writePacket(packet);
            }
            
            std::this_thread::sleep_for(std::chrono::milliseconds(1));
        }
        
        std::cout << "Network loop stopped" << std::endl;
    }
};

// Global instance for signal handling
VpnBackend* g_vpnBackend = nullptr;

void signalHandler(int signal) {
    if (g_vpnBackend) {
        std::cout << "\nReceived signal " << signal << ", shutting down..." << std::endl;
        g_vpnBackend->stop();
    }
}

int main(int argc, char* argv[]) {
    std::cout << "Simple VPN Backend v1.0" << std::endl;
    
    // Parse command line arguments
    std::string tunName = "tun0";
    std::string localIp = "10.0.0.1";
    std::string remoteIp = "10.0.0.2";
    
    for (int i = 1; i < argc; i++) {
        std::string arg = argv[i];
        if (arg == "--tun" && i + 1 < argc) {
            tunName = argv[++i];
        } else if (arg == "--local-ip" && i + 1 < argc) {
            localIp = argv[++i];
        } else if (arg == "--remote-ip" && i + 1 < argc) {
            remoteIp = argv[++i];
        } else if (arg == "--help") {
            std::cout << "Usage: " << argv[0] << " [options]" << std::endl;
            std::cout << "Options:" << std::endl;
            std::cout << "  --tun <name>        TUN interface name (default: tun0)" << std::endl;
            std::cout << "  --local-ip <ip>     Local IP address (default: 10.0.0.1)" << std::endl;
            std::cout << "  --remote-ip <ip>    Remote IP address (default: 10.0.0.2)" << std::endl;
            std::cout << "  --help              Show this help message" << std::endl;
            return 0;
        }
    }
    
    // Create VPN backend instance
    VpnBackend vpnBackend;
    g_vpnBackend = &vpnBackend;
    
    // Set up signal handlers
    signal(SIGINT, signalHandler);
    signal(SIGTERM, signalHandler);
    
    // Initialize and start VPN backend
    if (!vpnBackend.initialize(tunName, localIp, remoteIp)) {
        std::cerr << "Failed to initialize VPN backend" << std::endl;
        return 1;
    }
    
    vpnBackend.start();
    
    // Wait for shutdown signal
    while (vpnBackend.isRunning()) {
        std::this_thread::sleep_for(std::chrono::milliseconds(100));
    }
    
    std::cout << "VPN backend shutdown complete" << std::endl;
    return 0;
}