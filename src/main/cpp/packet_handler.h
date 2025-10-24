#ifndef PACKET_HANDLER_H
#define PACKET_HANDLER_H

#include <vector>
#include <cstdint>
#include <thread>
#include <mutex>
#include <queue>
#include <condition_variable>

class PacketHandler {
private:
    bool initialized;
    std::queue<std::vector<uint8_t>> packetQueue;
    std::mutex queueMutex;
    std::condition_variable queueCondition;
    std::thread networkThread;
    bool running;

public:
    PacketHandler();
    ~PacketHandler();
    
    bool initialize();
    void cleanup();
    void processPacket(const std::vector<uint8_t>& packet);
    std::vector<uint8_t> receivePacket();
    
    bool isInitialized() const { return initialized; }

private:
    void networkLoop();
    void handleIncomingPacket(const std::vector<uint8_t>& packet);
    void handleOutgoingPacket(const std::vector<uint8_t>& packet);
};

#endif // PACKET_HANDLER_H