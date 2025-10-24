package com.vpn.network;

import com.vpn.config.VpnConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.net.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * VPN Server for handling multiple client connections
 */
public class VpnServer {
    private static final Logger logger = LoggerFactory.getLogger(VpnServer.class);
    
    private final VpnConfig config;
    private DatagramSocket serverSocket;
    private final ConcurrentHashMap<SocketAddress, VpnClientHandler> clients;
    private final ExecutorService executor;
    private boolean running = false;
    
    public VpnServer(VpnConfig config) {
        this.config = config;
        this.clients = new ConcurrentHashMap<>();
        this.executor = Executors.newCachedThreadPool();
    }
    
    public void start() throws IOException {
        if (running) {
            logger.warn("Server is already running");
            return;
        }
        
        try {
            serverSocket = new DatagramSocket(config.getServerPort());
            running = true;
            
            // Start server thread
            startServerThread();
            
            logger.info("VPN server started on port {}", config.getServerPort());
            
        } catch (IOException e) {
            logger.error("Failed to start VPN server", e);
            throw e;
        }
    }
    
    public void stop() {
        if (!running) {
            return;
        }
        
        running = false;
        
        if (serverSocket != null && !serverSocket.isClosed()) {
            serverSocket.close();
        }
        
        // Close all client connections
        clients.values().forEach(VpnClientHandler::close);
        clients.clear();
        
        executor.shutdown();
        
        logger.info("VPN server stopped");
    }
    
    private void startServerThread() {
        Thread serverThread = new Thread(() -> {
            byte[] buffer = new byte[4096];
            
            while (running && serverSocket != null && !serverSocket.isClosed()) {
                try {
                    DatagramPacket packet = new DatagramPacket(buffer, buffer.length);
                    serverSocket.receive(packet);
                    
                    SocketAddress clientAddress = packet.getSocketAddress();
                    VpnClientHandler handler = clients.computeIfAbsent(clientAddress, 
                        addr -> new VpnClientHandler(addr, this));
                    
                    handler.handlePacket(packet);
                    
                } catch (IOException e) {
                    if (running) {
                        logger.error("Error in server thread", e);
                    }
                }
            }
        });
        
        serverThread.setDaemon(true);
        serverThread.start();
    }
    
    public void sendToClient(SocketAddress clientAddress, byte[] data) {
        if (serverSocket == null || serverSocket.isClosed()) {
            return;
        }
        
        try {
            DatagramPacket packet = new DatagramPacket(data, data.length, clientAddress);
            serverSocket.send(packet);
            
        } catch (IOException e) {
            logger.error("Failed to send packet to client", e);
        }
    }
    
    public void removeClient(SocketAddress clientAddress) {
        VpnClientHandler handler = clients.remove(clientAddress);
        if (handler != null) {
            handler.close();
        }
    }
    
    public boolean isRunning() {
        return running;
    }
    
    private static class VpnClientHandler {
        private final SocketAddress clientAddress;
        private final VpnServer server;
        
        public VpnClientHandler(SocketAddress clientAddress, VpnServer server) {
            this.clientAddress = clientAddress;
            this.server = server;
        }
        
        public void handlePacket(DatagramPacket packet) {
            // Process the packet and forward it
            byte[] data = new byte[packet.getLength()];
            System.arraycopy(packet.getData(), 0, data, 0, packet.getLength());
            
            // In a real implementation, you'd process the packet here
            // and forward it to the appropriate destination
            
            logger.debug("Handled packet from client: {} bytes", data.length);
        }
        
        public void close() {
            // Clean up resources
        }
    }
}