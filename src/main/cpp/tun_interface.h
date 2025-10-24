#ifndef TUN_INTERFACE_H
#define TUN_INTERFACE_H

#include <string>
#include <vector>
#include <cstdint>

class TunInterface {
private:
    int tunFd;
    std::string interfaceName;
    bool isOpen;

public:
    TunInterface();
    ~TunInterface();
    
    bool create(const std::string& name);
    bool configure(const std::string& localIp, const std::string& remoteIp);
    std::vector<uint8_t> readPacket();
    bool writePacket(const std::vector<uint8_t>& packet);
    void destroy();
    
    bool isInterfaceOpen() const { return isOpen; }
    const std::string& getInterfaceName() const { return interfaceName; }

private:
    bool createTunDevice(const std::string& name);
    bool configureInterface(const std::string& localIp, const std::string& remoteIp);
    bool executeCommand(const std::string& command);
};

#endif // TUN_INTERFACE_H