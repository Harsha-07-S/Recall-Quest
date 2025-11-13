package com.example.recallquest10;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;

public class HostActivity extends AppCompatActivity {

    private ServerSocket serverSocket;
    private final int PORT = 8888;
    private TextView statusTextView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.a9_host);

        statusTextView = findViewById(R.id.hostNameTextView);
        Button startGameButton = findViewById(R.id.button);

        startServer();

        startGameButton.setOnClickListener(v -> {
            Intent intent = new Intent(this, PracticeActivity.class);
            startActivity(intent);
        });
    }

    @SuppressLint("SetTextI18n")
    private void startServer() {
        new Thread(() -> {
            try {
                serverSocket = new ServerSocket(PORT);
                runOnUiThread(() -> statusTextView.setText("Waiting for client..."));

                Socket client = serverSocket.accept(); // Blocking call
                SocketHandler.setSocket(client);

                runOnUiThread(() -> {
                    Toast.makeText(this, "Client connected!", Toast.LENGTH_SHORT).show();
                    statusTextView.setText("Client connected: " + client.getInetAddress());
                });

            } catch (IOException e) {
                runOnUiThread(() -> Toast.makeText(this, "Server error: " + e.getMessage(), Toast.LENGTH_LONG).show());
            }
        }).start();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        try {
            if (serverSocket != null) serverSocket.close();
        } catch (IOException ignored) {}
    }
}
