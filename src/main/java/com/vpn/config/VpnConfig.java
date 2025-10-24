package com.vpn.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.commons.lang3.StringUtils;

import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

/**
 * VPN Configuration class
 */
public class VpnConfig {
    private String serverHost = "127.0.0.1";
    private int serverPort = 8080;
    private String tunInterface = "tun0";
    private String localIp = "10.0.0.1";
    private String remoteIp = "10.0.0.2";
    private String subnet = "10.0.0.0/24";
    private boolean debugMode = false;
    private String logLevel = "INFO";
    
    public VpnConfig() {}
    
    public static VpnConfig loadFromArgs(String[] args) {
        VpnConfig config = new VpnConfig();
        
        for (int i = 0; i < args.length; i++) {
            switch (args[i]) {
                case "--server":
                    if (i + 1 < args.length) {
                        String[] parts = args[i + 1].split(":");
                        config.serverHost = parts[0];
                        if (parts.length > 1) {
                            config.serverPort = Integer.parseInt(parts[1]);
                        }
                        i++;
                    }
                    break;
                case "--tun":
                    if (i + 1 < args.length) {
                        config.tunInterface = args[i + 1];
                        i++;
                    }
                    break;
                case "--local-ip":
                    if (i + 1 < args.length) {
                        config.localIp = args[i + 1];
                        i++;
                    }
                    break;
                case "--remote-ip":
                    if (i + 1 < args.length) {
                        config.remoteIp = args[i + 1];
                        i++;
                    }
                    break;
                case "--debug":
                    config.debugMode = true;
                    config.logLevel = "DEBUG";
                    break;
            }
        }
        
        return config;
    }
    
    public static VpnConfig loadFromFile(String configPath) throws IOException {
        ObjectMapper mapper = new ObjectMapper();
        return mapper.readValue(new File(configPath), VpnConfig.class);
    }
    
    public void saveToFile(String configPath) throws IOException {
        ObjectMapper mapper = new ObjectMapper();
        mapper.writerWithDefaultPrettyPrinter().writeValue(new File(configPath), this);
    }
    
    // Getters and Setters
    public String getServerHost() { return serverHost; }
    public void setServerHost(String serverHost) { this.serverHost = serverHost; }
    
    public int getServerPort() { return serverPort; }
    public void setServerPort(int serverPort) { this.serverPort = serverPort; }
    
    public String getTunInterface() { return tunInterface; }
    public void setTunInterface(String tunInterface) { this.tunInterface = tunInterface; }
    
    public String getLocalIp() { return localIp; }
    public void setLocalIp(String localIp) { this.localIp = localIp; }
    
    public String getRemoteIp() { return remoteIp; }
    public void setRemoteIp(String remoteIp) { this.remoteIp = remoteIp; }
    
    public String getSubnet() { return subnet; }
    public void setSubnet(String subnet) { this.subnet = subnet; }
    
    public boolean isDebugMode() { return debugMode; }
    public void setDebugMode(boolean debugMode) { this.debugMode = debugMode; }
    
    public String getLogLevel() { return logLevel; }
    public void setLogLevel(String logLevel) { this.logLevel = logLevel; }
}