package gui;

import chatapp.ChatPeer;
import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class ChatGUI {
    private ChatPeer chatPeer;
    private JFrame frame;
    private JTextArea textArea;
    private JTextField textField;
    private JButton sendButton;

    public ChatGUI(ChatPeer chatPeer) {
        this.chatPeer = chatPeer;
        // --- ADDED THIS LINE ---
        // This tells the peer how to find this GUI
        this.chatPeer.setGUI(this);
    }

    // --- ADDED THIS ENTIRE METHOD ---
    // This gives ChatPeer a way to add messages to the GUI
    public void appendMessage(String message) {
        textArea.append(message + "\n");
    }

    public void initGUI() {
        frame = new JFrame("Chat Application");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(400, 300);

        textArea = new JTextArea();
        textArea.setEditable(false);
        frame.add(new JScrollPane(textArea), BorderLayout.CENTER);

        JPanel panel = new JPanel();
        panel.setLayout(new BorderLayout());

        textField = new JTextField();
        panel.add(textField, BorderLayout.CENTER);

        sendButton = new JButton("Send");
        panel.add(sendButton, BorderLayout.EAST);

        frame.add(panel, BorderLayout.SOUTH);

        sendButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String message = textField.getText();
                chatPeer.sendMessage(message);
                textArea.append("You: " + message + "\n");
                textField.setText("");
            }
        });

        frame.setVisible(true);

        // This wait loop is correct.
        new Thread(() -> {
            try {
                while (chatPeer.getInput() == null) {
                    Thread.sleep(100); // Wait for connection
                }
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
            
            // This loop is correct.
            while (true) {
                String message = chatPeer.receiveMessage();
                if (message != null) {
                    textArea.append("Peer: " + message + "\n");
                } else {
                    textArea.append("Peer disconnected.\n");
                    break;
                }
            }
        }).start();
    }
}