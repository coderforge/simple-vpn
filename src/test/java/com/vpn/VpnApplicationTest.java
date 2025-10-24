package com.vpn;

import com.vpn.config.VpnConfig;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Test cases for VPN Application
 */
public class VpnApplicationTest {
    
    @Test
    public void testVpnConfigDefaultValues() {
        VpnConfig config = new VpnConfig();
        
        assertEquals("127.0.0.1", config.getServerHost());
        assertEquals(8080, config.getServerPort());
        assertEquals("tun0", config.getTunInterface());
        assertEquals("10.0.0.1", config.getLocalIp());
        assertEquals("10.0.0.2", config.getRemoteIp());
        assertFalse(config.isDebugMode());
    }
    
    @Test
    public void testVpnConfigFromArgs() {
        String[] args = {
            "--server", "192.168.1.100:9090",
            "--tun", "tun1",
            "--local-ip", "192.168.0.1",
            "--remote-ip", "192.168.0.2",
            "--debug"
        };
        
        VpnConfig config = VpnConfig.loadFromArgs(args);
        
        assertEquals("192.168.1.100", config.getServerHost());
        assertEquals(9090, config.getServerPort());
        assertEquals("tun1", config.getTunInterface());
        assertEquals("192.168.0.1", config.getLocalIp());
        assertEquals("192.168.0.2", config.getRemoteIp());
        assertTrue(config.isDebugMode());
    }
    
    @Test
    public void testVpnConfigSetters() {
        VpnConfig config = new VpnConfig();
        
        config.setServerHost("10.0.0.1");
        config.setServerPort(9999);
        config.setTunInterface("tun2");
        config.setLocalIp("172.16.0.1");
        config.setRemoteIp("172.16.0.2");
        config.setDebugMode(true);
        
        assertEquals("10.0.0.1", config.getServerHost());
        assertEquals(9999, config.getServerPort());
        assertEquals("tun2", config.getTunInterface());
        assertEquals("172.16.0.1", config.getLocalIp());
        assertEquals("172.16.0.2", config.getRemoteIp());
        assertTrue(config.isDebugMode());
    }
}