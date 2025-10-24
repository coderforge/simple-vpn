package com.vpn;

import com.vpn.config.VpnConfig;
import com.vpn.service.VpnService;
import com.vpn.ui.VpnGui;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;

/**
 * Main VPN Application class
 */
public class VpnApplication {
    private static final Logger logger = LoggerFactory.getLogger(VpnApplication.class);
    
    public static void main(String[] args) {
        logger.info("Starting Simple VPN Application");
        
        try {
            VpnConfig config = VpnConfig.loadFromArgs(args);
            VpnService vpnService = new VpnService(config);
            
            // Start GUI
            VpnGui gui = new VpnGui(vpnService);
            gui.start();
            
        } catch (Exception e) {
            logger.error("Failed to start VPN application", e);
            System.exit(1);
        }
    }
}