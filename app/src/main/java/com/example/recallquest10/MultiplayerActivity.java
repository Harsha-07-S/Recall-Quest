package com.example.recallquest10;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;

public class MultiplayerActivity extends AppCompatActivity {

    private TextView statusTextView;
    private EditText messageInput;
    private TextView chatView;

    private DiscoveryBroadcaster discoveryBroadcaster;
    private DiscoveryListener discoveryListener;
    private PrintWriter output;

    private Socket socket; // Track socket for cleanup

    private static final int PORT = 8888;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_multiplayer);

        statusTextView = findViewById(R.id.statusTextView);
        EditText ipInput = findViewById(R.id.ipInput);
        Button hostButton = findViewById(R.id.hostButton);
        Button joinButton = findViewById(R.id.joinButton);
        Button sendButton = findViewById(R.id.sendButton);
        Button easyModeButton = findViewById(R.id.easyModeButton); // NEW
        messageInput = findViewById(R.id.messageInput);
        chatView = findViewById(R.id.chatView);

        hostButton.setOnClickListener(v -> startHosting());
        joinButton.setOnClickListener(v -> startDiscovery());
        sendButton.setOnClickListener(v -> sendMessage(messageInput.getText().toString()));
        easyModeButton.setOnClickListener(v -> startEasyMode()); // NEW
    }

    private void startEasyMode() {
        Intent intent = new Intent(this, EasyMode.class);
        startActivity(intent);
    }

    @SuppressLint("SetTextI18n")
    private void startHosting() {
        ServerThread serverThread = new ServerThread();
        serverThread.start();
        statusTextView.setText("Hosting on port " + PORT);

        discoveryBroadcaster = new DiscoveryBroadcaster();
        discoveryBroadcaster.start();
    }

    @SuppressLint("SetTextI18n")
    private void startDiscovery() {
        discoveryListener = new DiscoveryListener(hostIp -> runOnUiThread(() -> connectToHost(hostIp)));
        discoveryListener.start();
        statusTextView.setText("Searching for host...");
    }

    @SuppressLint("SetTextI18n")
    private void connectToHost(String hostIp) {
        ClientThread clientThread = new ClientThread(hostIp);
        clientThread.start();
        statusTextView.setText("Connecting to " + hostIp);
    }

    private void sendMessage(String message) {
        if (output != null && !message.trim().isEmpty()) {
            output.println(message);
            chatView.append("Me: " + message + "\n");
            messageInput.setText("");
        }
    }

    private void launchGameActivity() {
        runOnUiThread(() -> {
            Toast.makeText(this, "Connection successful! Starting game...", Toast.LENGTH_SHORT).show();
            Intent intent = new Intent(this, GameActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(intent);
            finish(); // Optional: Close MultiplayerActivity
        });
    }

    class ServerThread extends Thread {
        @SuppressLint("SetTextI18n")
        public void run() {
            try (ServerSocket serverSocket = new ServerSocket(PORT)) {
                socket = serverSocket.accept();
                runOnUiThread(() -> statusTextView.setText("Client connected!"));

                output = new PrintWriter(new OutputStreamWriter(socket.getOutputStream()), true);
                BufferedReader input = new BufferedReader(new InputStreamReader(socket.getInputStream()));

                // Launch game once client connects
                launchGameActivity();

                String line;
                while ((line = input.readLine()) != null) {
                    String finalLine = line;
                    runOnUiThread(() -> chatView.append("Client: " + finalLine + "\n"));
                }

            } catch (IOException e) {
                runOnUiThread(() -> Toast.makeText(MultiplayerActivity.this, "Server error: " + e.getMessage(), Toast.LENGTH_SHORT).show());
            }
        }
    }

    class ClientThread extends Thread {
        private final String hostIp;

        ClientThread(String hostIp) {
            this.hostIp = hostIp;
        }

        @SuppressLint("SetTextI18n")
        public void run() {
            try {
                socket = new Socket(hostIp, PORT);
                runOnUiThread(() -> statusTextView.setText("Connected to host!"));

                output = new PrintWriter(new OutputStreamWriter(socket.getOutputStream()), true);
                BufferedReader input = new BufferedReader(new InputStreamReader(socket.getInputStream()));

                // Launch game once connected
                launchGameActivity();

                String line;
                while ((line = input.readLine()) != null) {
                    String finalLine = line;
                    runOnUiThread(() -> chatView.append("Host: " + finalLine + "\n"));
                }

            } catch (IOException e) {
                runOnUiThread(() -> Toast.makeText(MultiplayerActivity.this, "Client error: " + e.getMessage(), Toast.LENGTH_SHORT).show());
            }
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (discoveryBroadcaster != null) discoveryBroadcaster.stopBroadcasting();
        if (discoveryListener != null) discoveryListener.stopListening();
        if (socket != null && !socket.isClosed()) {
            try {
                socket.close();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }
}
