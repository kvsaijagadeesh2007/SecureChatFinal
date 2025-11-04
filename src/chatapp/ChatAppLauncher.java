package chatapp;


import gui.ChatGUI;

public class ChatAppLauncher {
    public static void main(String[] args) {
        // --- THIS IS THE NEW CODE ---
        
        // Check if we have the right number of arguments
        if (args.length < 2) {
            System.out.println("Error: Please provide two ports.");
            System.out.println("Usage: java chatapp.ChatAppLauncher [My_Port] [Peer_Port]");
            return; // Exit
        }

        // Read the ports from the command line
        int myPort = Integer.parseInt(args[0]);      // e.g., "1234"
        int peerPort = Integer.parseInt(args[1]);    // e.g., "1235"

        // --- THE REST IS YOUR ORIGINAL CODE ---

        ChatPeer chatPeer = new ChatPeer();
        
        // Use the variables instead of hard-coded numbers
        chatPeer.startServer(myPort);
        chatPeer.connectToPeer("localhost", peerPort);

        ChatGUI chatGUI = new ChatGUI(chatPeer);
        chatGUI.initGUI(); 
    }
}