package com.vpn.service;

import com.vpn.config.VpnConfig;
import com.vpn.network.VpnClient;
import com.vpn.network.VpnServer;
import com.vpn.tun.TunInterface;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

/**
 * Main VPN Service that coordinates between TUN interface and network communication
 */
public class VpnService {
    private static final Logger logger = LoggerFactory.getLogger(VpnService.class);
    
    private final VpnConfig config;
    private final TunInterface tunInterface;
    private final VpnClient vpnClient;
    private final VpnServer vpnServer;
    private final ExecutorService executor;
    
    private boolean isRunning = false;
    private Future<?> tunToNetworkTask;
    private Future<?> networkToTunTask;
    
    public VpnService(VpnConfig config) throws IOException {
        this.config = config;
        this.tunInterface = new TunInterface(config);
        this.vpnClient = new VpnClient(config);
        this.vpnServer = new VpnServer(config);
        this.executor = Executors.newFixedThreadPool(4);
    }
    
    public void start() throws IOException {
        if (isRunning) {
            logger.warn("VPN service is already running");
            return;
        }
        
        logger.info("Starting VPN service...");
        
        // Initialize TUN interface
        tunInterface.create();
        tunInterface.configure();
        
        // Start network communication
        vpnClient.connect();
        
        // Start packet forwarding tasks
        startPacketForwarding();
        
        isRunning = true;
        logger.info("VPN service started successfully");
    }
    
    public void stop() {
        if (!isRunning) {
            logger.warn("VPN service is not running");
            return;
        }
        
        logger.info("Stopping VPN service...");
        
        // Stop packet forwarding
        stopPacketForwarding();
        
        // Disconnect network
        vpnClient.disconnect();
        
        // Clean up TUN interface
        try {
            tunInterface.destroy();
        } catch (IOException e) {
            logger.error("Error destroying TUN interface", e);
        }
        
        // Shutdown executor
        executor.shutdown();
        
        isRunning = false;
        logger.info("VPN service stopped");
    }
    
    public boolean isRunning() {
        return isRunning;
    }
    
    public VpnConfig getConfig() {
        return config;
    }
    
    private void startPacketForwarding() {
        // Task to forward packets from TUN to network
        tunToNetworkTask = executor.submit(() -> {
            try {
                byte[] buffer = new byte[4096];
                while (isRunning) {
                    int bytesRead = tunInterface.read(buffer);
                    if (bytesRead > 0) {
                        vpnClient.sendPacket(buffer, bytesRead);
                    }
                }
            } catch (Exception e) {
                logger.error("Error in TUN to network forwarding", e);
            }
        });
        
        // Task to forward packets from network to TUN
        networkToTunTask = executor.submit(() -> {
            try {
                while (isRunning) {
                    byte[] packet = vpnClient.receivePacket();
                    if (packet != null && packet.length > 0) {
                        tunInterface.write(packet);
                    }
                }
            } catch (Exception e) {
                logger.error("Error in network to TUN forwarding", e);
            }
        });
    }
    
    private void stopPacketForwarding() {
        if (tunToNetworkTask != null) {
            tunToNetworkTask.cancel(true);
        }
        if (networkToTunTask != null) {
            networkToTunTask.cancel(true);
        }
    }
}