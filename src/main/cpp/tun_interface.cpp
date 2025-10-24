#include "tun_interface.h"
#include <iostream>
#include <cstring>
#include <unistd.h>
#include <fcntl.h>
#include <sys/ioctl.h>
#include <linux/if.h>
#include <linux/if_tun.h>
#include <arpa/inet.h>
#include <cstdlib>

TunInterface::TunInterface() : tunFd(-1), isOpen(false) {}

TunInterface::~TunInterface() {
    destroy();
}

bool TunInterface::create(const std::string& name) {
    interfaceName = name;
    
    if (!createTunDevice(name)) {
        std::cerr << "Failed to create TUN device" << std::endl;
        return false;
    }
    
    isOpen = true;
    std::cout << "TUN interface created: " << name << std::endl;
    return true;
}

bool TunInterface::createTunDevice(const std::string& name) {
    // Open /dev/net/tun
    tunFd = open("/dev/net/tun", O_RDWR);
    if (tunFd < 0) {
        std::cerr << "Failed to open /dev/net/tun" << std::endl;
        return false;
    }
    
    // Prepare ifr structure
    struct ifreq ifr;
    memset(&ifr, 0, sizeof(ifr));
    ifr.ifr_flags = IFF_TUN | IFF_NO_PI;
    strncpy(ifr.ifr_name, name.c_str(), IFNAMSIZ - 1);
    
    // Create TUN interface
    if (ioctl(tunFd, TUNSETIFF, (void*)&ifr) < 0) {
        std::cerr << "Failed to create TUN interface" << std::endl;
        close(tunFd);
        tunFd = -1;
        return false;
    }
    
    // Update interface name
    interfaceName = ifr.ifr_name;
    
    return true;
}

bool TunInterface::configure(const std::string& localIp, const std::string& remoteIp) {
    if (!isOpen) {
        std::cerr << "TUN interface is not open" << std::endl;
        return false;
    }
    
    return configureInterface(localIp, remoteIp);
}

bool TunInterface::configureInterface(const std::string& localIp, const std::string& remoteIp) {
    std::cout << "Configuring TUN interface " << interfaceName << std::endl;
    std::cout << "Local IP: " << localIp << ", Remote IP: " << remoteIp << std::endl;
    
    // Bring interface up
    std::string upCmd = "ip link set " + interfaceName + " up";
    if (!executeCommand(upCmd)) {
        std::cerr << "Failed to bring interface up" << std::endl;
        return false;
    }
    
    // Set local IP address
    std::string ipCmd = "ip addr add " + localIp + "/24 dev " + interfaceName;
    if (!executeCommand(ipCmd)) {
        std::cerr << "Failed to set IP address" << std::endl;
        return false;
    }
    
    // Add route for remote IP
    std::string routeCmd = "ip route add " + remoteIp + " dev " + interfaceName;
    executeCommand(routeCmd); // This might fail if route already exists, which is OK
    
    std::cout << "TUN interface configured successfully" << std::endl;
    return true;
}

std::vector<uint8_t> TunInterface::readPacket() {
    if (!isOpen || tunFd < 0) {
        return {};
    }
    
    std::vector<uint8_t> buffer(4096);
    ssize_t bytesRead = read(tunFd, buffer.data(), buffer.size());
    
    if (bytesRead > 0) {
        buffer.resize(bytesRead);
        return buffer;
    }
    
    return {};
}

bool TunInterface::writePacket(const std::vector<uint8_t>& packet) {
    if (!isOpen || tunFd < 0) {
        return false;
    }
    
    ssize_t bytesWritten = write(tunFd, packet.data(), packet.size());
    return bytesWritten == static_cast<ssize_t>(packet.size());
}

void TunInterface::destroy() {
    if (isOpen && tunFd >= 0) {
        close(tunFd);
        tunFd = -1;
        isOpen = false;
        
        // Bring interface down
        if (!interfaceName.empty()) {
            std::string downCmd = "ip link set " + interfaceName + " down";
            executeCommand(downCmd);
        }
        
        std::cout << "TUN interface destroyed" << std::endl;
    }
}

bool TunInterface::executeCommand(const std::string& command) {
    int result = system(command.c_str());
    return result == 0;
}