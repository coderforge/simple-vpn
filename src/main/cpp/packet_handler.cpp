#include "packet_handler.h"
#include <iostream>
#include <chrono>

PacketHandler::PacketHandler() : initialized(false), running(false) {}

PacketHandler::~PacketHandler() {
    cleanup();
}

bool PacketHandler::initialize() {
    if (initialized) {
        return true;
    }
    
    std::cout << "Initializing packet handler..." << std::endl;
    
    running = true;
    networkThread = std::thread([this]() {
        this->networkLoop();
    });
    
    initialized = true;
    std::cout << "Packet handler initialized" << std::endl;
    return true;
}

void PacketHandler::cleanup() {
    if (!initialized) {
        return;
    }
    
    running = false;
    queueCondition.notify_all();
    
    if (networkThread.joinable()) {
        networkThread.join();
    }
    
    initialized = false;
    std::cout << "Packet handler cleaned up" << std::endl;
}

void PacketHandler::processPacket(const std::vector<uint8_t>& packet) {
    if (!initialized || packet.empty()) {
        return;
    }
    
    handleOutgoingPacket(packet);
}

std::vector<uint8_t> PacketHandler::receivePacket() {
    if (!initialized) {
        return {};
    }
    
    std::unique_lock<std::mutex> lock(queueMutex);
    
    if (queueCondition.wait_for(lock, std::chrono::milliseconds(10), 
                               [this] { return !packetQueue.empty(); })) {
        std::vector<uint8_t> packet = packetQueue.front();
        packetQueue.pop();
        return packet;
    }
    
    return {};
}

void PacketHandler::networkLoop() {
    std::cout << "Network loop started" << std::endl;
    
    while (running) {
        // Simulate receiving packets from network
        // In a real implementation, this would read from a socket
        
        std::this_thread::sleep_for(std::chrono::milliseconds(10));
    }
    
    std::cout << "Network loop stopped" << std::endl;
}

void PacketHandler::handleIncomingPacket(const std::vector<uint8_t>& packet) {
    if (packet.empty()) {
        return;
    }
    
    // Add packet to queue for TUN interface
    {
        std::lock_guard<std::mutex> lock(queueMutex);
        packetQueue.push(packet);
    }
    queueCondition.notify_one();
    
    std::cout << "Handled incoming packet: " << packet.size() << " bytes" << std::endl;
}

void PacketHandler::handleOutgoingPacket(const std::vector<uint8_t>& packet) {
    if (packet.empty()) {
        return;
    }
    
    // In a real implementation, this would send the packet over the network
    std::cout << "Handled outgoing packet: " << packet.size() << " bytes" << std::endl;
    
    // For demonstration, echo the packet back
    handleIncomingPacket(packet);
}