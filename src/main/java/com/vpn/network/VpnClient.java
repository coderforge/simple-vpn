package com.vpn.network;

import com.vpn.config.VpnConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.net.*;
import java.nio.ByteBuffer;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;

/**
 * VPN Client for network communication
 */
public class VpnClient {
    private static final Logger logger = LoggerFactory.getLogger(VpnClient.class);
    
    private final VpnConfig config;
    private DatagramSocket socket;
    private InetAddress serverAddress;
    private final BlockingQueue<byte[]> receiveQueue;
    private boolean connected = false;
    
    public VpnClient(VpnConfig config) {
        this.config = config;
        this.receiveQueue = new LinkedBlockingQueue<>();
    }
    
    public void connect() throws IOException {
        if (connected) {
            logger.warn("Client is already connected");
            return;
        }
        
        try {
            serverAddress = InetAddress.getByName(config.getServerHost());
            socket = new DatagramSocket();
            socket.connect(serverAddress, config.getServerPort());
            
            // Start receiving thread
            startReceiveThread();
            
            connected = true;
            logger.info("Connected to VPN server at {}:{}", config.getServerHost(), config.getServerPort());
            
        } catch (Exception e) {
            logger.error("Failed to connect to VPN server", e);
            throw new IOException("Connection failed", e);
        }
    }
    
    public void disconnect() {
        if (!connected) {
            return;
        }
        
        connected = false;
        
        if (socket != null && !socket.isClosed()) {
            socket.close();
        }
        
        logger.info("Disconnected from VPN server");
    }
    
    public void sendPacket(byte[] data, int length) {
        if (!connected || socket == null) {
            logger.warn("Cannot send packet: not connected");
            return;
        }
        
        try {
            byte[] packetData = new byte[length];
            System.arraycopy(data, 0, packetData, 0, length);
            
            DatagramPacket packet = new DatagramPacket(packetData, packetData.length);
            socket.send(packet);
            
            logger.debug("Sent packet of {} bytes", packetData.length);
            
        } catch (IOException e) {
            logger.error("Failed to send packet", e);
        }
    }
    
    public byte[] receivePacket() {
        try {
            return receiveQueue.poll();
        } catch (Exception e) {
            logger.error("Error receiving packet", e);
            return null;
        }
    }
    
    private void startReceiveThread() {
        Thread receiveThread = new Thread(() -> {
            byte[] buffer = new byte[4096];
            
            while (connected && socket != null && !socket.isClosed()) {
                try {
                    DatagramPacket packet = new DatagramPacket(buffer, buffer.length);
                    socket.receive(packet);
                    
                    byte[] receivedData = new byte[packet.getLength()];
                    System.arraycopy(packet.getData(), 0, receivedData, 0, packet.getLength());
                    
                    receiveQueue.offer(receivedData);
                    logger.debug("Received packet of {} bytes", receivedData.length);
                    
                } catch (IOException e) {
                    if (connected) {
                        logger.error("Error receiving packet", e);
                    }
                }
            }
        });
        
        receiveThread.setDaemon(true);
        receiveThread.start();
    }
    
    public boolean isConnected() {
        return connected;
    }
}