package chatapp;

import database.DatabaseHandler;
import gui.ChatGUI; // --- ADDED THIS IMPORT ---
import java.io.*;
import java.net.*;
import java.security.KeyPair;
import java.security.PublicKey;
import util.RSAUtil;

public class ChatPeer {
    private Socket socket;
    private ServerSocket serverSocket;
    private BufferedReader input;
    private PrintWriter output;
    private KeyPair rsaKeyPair;
    private PublicKey publicKey;
    private PublicKey remotePublicKey;
    private DatabaseHandler dbHandler;
    private ChatGUI gui; // --- ADDED THIS VARIABLE ---

    public ChatPeer() {
        dbHandler = new DatabaseHandler();
        // --- !!! CRITICAL FIX !!! ---
        // You MUST put your real MySQL password here.
        dbHandler.connectToDB("jdbc:mysql://localhost:3306/ChatApp", "root", "");
        
        rsaKeyPair = RSAUtil.generateKeyPair();
        publicKey = rsaKeyPair.getPublic();
    }

    // --- ADDED THIS METHOD ---
    public void setGUI(ChatGUI gui) {
        this.gui = gui;
    }

    // This method is correct.
    public BufferedReader getInput() {
        return this.input;
    }

    public void startServer(int port) {
        new Thread(() -> {
            try {
                serverSocket = new ServerSocket(port);
                while (true) {
                    Socket clientSocket = serverSocket.accept();
                    new Thread(() -> handleClient(clientSocket)).start();
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
        }).start();
    }

    // This method is correct.
    private void handleClient(Socket clientSocket) {
        try {
            this.socket = clientSocket;
            this.input = new BufferedReader(new InputStreamReader(this.socket.getInputStream()));
            this.output = new PrintWriter(this.socket.getOutputStream(), true);

            String clientPublicKeyStr = this.input.readLine();
            this.remotePublicKey = RSAUtil.stringToPublicKey(clientPublicKeyStr);
            this.output.println(RSAUtil.keyToString(this.publicKey));

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void connectToPeer(String host, int port) {
        try {
            socket = new Socket(host, port);
            input = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            output = new PrintWriter(socket.getOutputStream(), true);

            output.println(RSAUtil.keyToString(publicKey));
            remotePublicKey = RSAUtil.stringToPublicKey(input.readLine());
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void sendMessage(String message) {
        String encryptedMessage = RSAUtil.encrypt(message, remotePublicKey);
        output.println(encryptedMessage);
        dbHandler.saveMessage("You", message, true);
    }

    public String receiveMessage() {
        try {
            String encryptedMessage = input.readLine();
            // --- FIX FOR "Received: hey" in console ---
            // Decrypt the message
            String decryptedMessage = RSAUtil.decrypt(encryptedMessage, rsaKeyPair.getPrivate());
            
            // Save it to the DB
            dbHandler.saveMessage("Peer", decryptedMessage, false);
            
            // Return it so the GUI can print it
            return decryptedMessage;
            
        } catch (IOException e) {
            // e.printStackTrace(); // This can be noisy, optional
            return null; // This tells the GUI the connection dropped
        }
    }
}