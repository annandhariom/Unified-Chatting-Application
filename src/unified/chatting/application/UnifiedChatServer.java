package unified.chatting.application;

import java.net.*;
import java.io.*;
import java.util.concurrent.*;

public class UnifiedChatServer implements Runnable {
    
    private Socket socket;
    private String username;
    private BufferedReader reader;
    private BufferedWriter writer;
    
    // Shared data structures
    // Maps Username -> Handler (for Personal Chat lookups)
    private static ConcurrentHashMap<String, ClientHandler> onlineUsers = new ConcurrentHashMap<>();
    
    // List of active handlers (for Group Chat broadcasting)
    // storing ClientHandler directly prevents expensive lookups during broadcast
    private static CopyOnWriteArrayList<ClientHandler> activeClients = new CopyOnWriteArrayList<>();
    
    // Inner class to hold client information
    static class ClientHandler {
        BufferedWriter writer;
        String username;
        
        ClientHandler(BufferedWriter writer, String username) {
            this.writer = writer;
            this.username = username;
        }
    }
    
    public UnifiedChatServer(Socket socket) {
        try {
            this.socket = socket;
            this.reader = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            this.writer = new BufferedWriter(new OutputStreamWriter(socket.getOutputStream()));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    @Override
    public void run() {
        try {
            // 1. Handshake (LOGIN)
            String loginMsg = reader.readLine();
            if (loginMsg != null && loginMsg.startsWith("LOGIN:")) {
                username = loginMsg.substring(6).trim();
                
                ClientHandler handler = new ClientHandler(writer, username);
                
                // Register user
                onlineUsers.put(username, handler);
                activeClients.add(handler);
                
                System.out.println(username + " connected to the server");
                
                // Send confirmation to this user
                writer.write("SERVER:Welcome " + username + "! You are now connected.\r\n");
                writer.flush();
                
                // Notify others
                broadcastToGroup("SERVER:" + username + " joined the chat", username);
                
                // 2. Message Loop
                while (true) {
                    String data = reader.readLine();
                    if (data == null) break; // Client disconnected
                    
                    data = data.trim();
                    System.out.println("Received from " + username + ": " + data);
                    
                    if (data.startsWith("GROUP:")) {
                        handleGroupMessage(data);
                    } else if (data.startsWith("PERSONAL:")) {
                        handlePersonalMessage(data);
                    } else {
                        // Backward compatibility / Server messages
                        broadcastToGroup(data, null);
                    }
                }
            }
        } catch (SocketException se) {
            // Expected when client disconnects abruptly
            System.out.println(username + " connection reset.");
        } catch (Exception e) {
            System.out.println("Error with client " + username + ": " + e.getMessage());
        } finally {
            cleanup();
        }
    }
    
    private void handleGroupMessage(String data) {
        try {
            // Protocol: GROUP:<username>:<message>
            String[] parts = data.split(":", 3);
            if (parts.length >= 3) {
                String sender = parts[1];
                String message = parts[2];
                // HTML format required by client UI
                String fullMessage = "<html><p>" + sender + "</p><p>" + message + "</p></html>";
                broadcastToGroup(fullMessage, null);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    private void handlePersonalMessage(String data) {
        try {
            // Protocol: PERSONAL:<sender>:<recipient>:<message>
            String[] parts = data.split(":", 4);
            if (parts.length >= 4) {
                String sender = parts[1];
                String recipient = parts[2];
                String message = parts[3];
                
                ClientHandler recipientHandler = onlineUsers.get(recipient);
                
                if (recipientHandler != null) {
                    // Send to recipient
                    String formattedMessage = "PERSONAL_MSG:" + sender + ":" + message;
                    recipientHandler.writer.write(formattedMessage + "\r\n");
                    recipientHandler.writer.flush();
                    System.out.println("Personal message from " + sender + " to " + recipient);
                } else {
                    // Notify sender that recipient is offline
                    writer.write("SERVER:User " + recipient + " is not online.\r\n");
                    writer.flush();
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    private void broadcastToGroup(String message, String excludeUsername) {
        // Iterate safely using CopyOnWriteArrayList
        for (ClientHandler client : activeClients) {
            try {
                // Skip if this is the excluded user
                if (excludeUsername != null && client.username.equals(excludeUsername)) {
                    continue;
                }
                
                client.writer.write(message);
                client.writer.write("\r\n");
                client.writer.flush();
            } catch (Exception e) {
                System.out.println("Could not broadcast to " + client.username + ". Removing.");
                // Safe removal
                activeClients.remove(client);
                onlineUsers.remove(client.username);
            }
        }
    }
    
    private void cleanup() {
        try {
            if (username != null) {
                // Remove from maps
                ClientHandler handler = onlineUsers.remove(username);
                if (handler != null) {
                    activeClients.remove(handler);
                }
                
                broadcastToGroup("SERVER:" + username + " left the chat", null);
                System.out.println(username + " disconnected");
            }
            
            if (reader != null) reader.close();
            if (writer != null) writer.close();
            if (socket != null && !socket.isClosed()) socket.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    public static void main(String[] args) {
        System.out.println("=== Unified Chat Server Started ===");
        System.out.println("Listening on port 2003");
        System.out.println("Supports both Group Chat and Personal Chat");
        System.out.println("===================================\n");
        
        try (ServerSocket serverSocket = new ServerSocket(2003)) {
            while (true) {
                Socket socket = serverSocket.accept();
                System.out.println("New client connection from: " + socket.getInetAddress());
                
                UnifiedChatServer server = new UnifiedChatServer(socket);
                Thread thread = new Thread(server);
                thread.start();
            }
        } catch (Exception e) {
            System.out.println("Server error: " + e.getMessage());
            e.printStackTrace();
        }
    }
}