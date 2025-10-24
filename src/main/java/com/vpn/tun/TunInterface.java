package com.vpn.tun;

import com.vpn.config.VpnConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.channels.FileChannel;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;

/**
 * TUN interface wrapper for cross-platform TUN/TAP operations
 */
public class TunInterface {
    private static final Logger logger = LoggerFactory.getLogger(TunInterface.class);
    
    private final VpnConfig config;
    private FileChannel tunChannel;
    private String tunDevice;
    
    public TunInterface(VpnConfig config) {
        this.config = config;
    }
    
    public void create() throws IOException {
        String os = System.getProperty("os.name").toLowerCase();
        
        if (os.contains("linux")) {
            createLinuxTun();
        } else if (os.contains("windows")) {
            createWindowsTun();
        } else {
            throw new UnsupportedOperationException("Unsupported operating system: " + os);
        }
        
        logger.info("TUN interface created: {}", tunDevice);
    }
    
    private void createLinuxTun() throws IOException {
        // For Linux, we'll use a simple file-based approach
        // In a real implementation, you'd use JNI to call native TUN creation
        tunDevice = "/dev/net/tun";
        tunChannel = FileChannel.open(Paths.get(tunDevice), StandardOpenOption.READ, StandardOpenOption.WRITE);
    }
    
    private void createWindowsTun() throws IOException {
        // For Windows, we'll use a file-based approach
        // In a real implementation, you'd use JNI to call native TUN creation
        tunDevice = "tun0";
        tunChannel = FileChannel.open(Paths.get("tun0.dat"), 
            StandardOpenOption.CREATE, StandardOpenOption.READ, StandardOpenOption.WRITE);
    }
    
    public void configure() throws IOException {
        // Configure the TUN interface with IP address and routing
        // This would typically involve system calls to configure the interface
        logger.info("Configuring TUN interface {} with IP {}", tunDevice, config.getLocalIp());
        
        // In a real implementation, you'd:
        // 1. Set the IP address on the interface
        // 2. Bring the interface up
        // 3. Add routing rules
        // 4. Configure firewall rules
    }
    
    public int read(byte[] buffer) throws IOException {
        if (tunChannel == null || !tunChannel.isOpen()) {
            return -1;
        }
        
        ByteBuffer byteBuffer = ByteBuffer.wrap(buffer);
        int bytesRead = tunChannel.read(byteBuffer);
        
        if (bytesRead > 0) {
            logger.debug("Read {} bytes from TUN interface", bytesRead);
        }
        
        return bytesRead;
    }
    
    public void write(byte[] data) throws IOException {
        if (tunChannel == null || !tunChannel.isOpen()) {
            throw new IOException("TUN interface not available");
        }
        
        ByteBuffer byteBuffer = ByteBuffer.wrap(data);
        int bytesWritten = tunChannel.write(byteBuffer);
        
        if (bytesWritten > 0) {
            logger.debug("Wrote {} bytes to TUN interface", bytesWritten);
        }
    }
    
    public void destroy() throws IOException {
        if (tunChannel != null && tunChannel.isOpen()) {
            tunChannel.close();
            logger.info("TUN interface destroyed");
        }
    }
}