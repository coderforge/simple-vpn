package com.vpn.ui;

import com.vpn.service.VpnService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

/**
 * Simple GUI for the VPN application
 */
public class VpnGui extends JFrame {
    private static final Logger logger = LoggerFactory.getLogger(VpnGui.class);
    
    private final VpnService vpnService;
    private JButton connectButton;
    private JButton disconnectButton;
    private JLabel statusLabel;
    private JTextArea logArea;
    private JScrollPane logScrollPane;
    
    public VpnGui(VpnService vpnService) {
        this.vpnService = vpnService;
        initializeComponents();
        setupLayout();
        setupEventHandlers();
    }
    
    private void initializeComponents() {
        setTitle("Simple VPN Client");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(600, 400);
        setLocationRelativeTo(null);
        
        // Status components
        statusLabel = new JLabel("Status: Disconnected");
        statusLabel.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 14));
        
        // Buttons
        connectButton = new JButton("Connect");
        disconnectButton = new JButton("Disconnect");
        disconnectButton.setEnabled(false);
        
        // Log area
        logArea = new JTextArea(15, 50);
        logArea.setEditable(false);
        logArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        logScrollPane = new JScrollPane(logArea);
        logScrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_ALWAYS);
    }
    
    private void setupLayout() {
        setLayout(new BorderLayout());
        
        // Top panel with status and buttons
        JPanel topPanel = new JPanel(new FlowLayout());
        topPanel.add(statusLabel);
        topPanel.add(Box.createHorizontalStrut(20));
        topPanel.add(connectButton);
        topPanel.add(disconnectButton);
        
        // Center panel with log
        JPanel centerPanel = new JPanel(new BorderLayout());
        centerPanel.setBorder(BorderFactory.createTitledBorder("Log Output"));
        centerPanel.add(logScrollPane, BorderLayout.CENTER);
        
        add(topPanel, BorderLayout.NORTH);
        add(centerPanel, BorderLayout.CENTER);
    }
    
    private void setupEventHandlers() {
        connectButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                connect();
            }
        });
        
        disconnectButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                disconnect();
            }
        });
    }
    
    private void connect() {
        try {
            logMessage("Connecting to VPN server...");
            vpnService.start();
            
            statusLabel.setText("Status: Connected");
            statusLabel.setForeground(Color.GREEN);
            connectButton.setEnabled(false);
            disconnectButton.setEnabled(true);
            
            logMessage("Successfully connected to VPN server");
            
        } catch (Exception e) {
            logMessage("Failed to connect: " + e.getMessage());
            logger.error("Connection failed", e);
        }
    }
    
    private void disconnect() {
        try {
            logMessage("Disconnecting from VPN server...");
            vpnService.stop();
            
            statusLabel.setText("Status: Disconnected");
            statusLabel.setForeground(Color.RED);
            connectButton.setEnabled(true);
            disconnectButton.setEnabled(false);
            
            logMessage("Disconnected from VPN server");
            
        } catch (Exception e) {
            logMessage("Error during disconnect: " + e.getMessage());
            logger.error("Disconnect error", e);
        }
    }
    
    private void logMessage(String message) {
        SwingUtilities.invokeLater(() -> {
            logArea.append("[" + java.time.LocalTime.now() + "] " + message + "\n");
            logArea.setCaretPosition(logArea.getDocument().getLength());
        });
    }
    
    public void start() {
        SwingUtilities.invokeLater(() -> {
            setVisible(true);
            logMessage("VPN Client started");
        });
    }
}