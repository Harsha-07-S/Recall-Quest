package com.example.recallquest10;

import android.content.Context;
import android.content.Intent;
import android.widget.TextView;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;

public class ServerThread extends Thread {
    private final Context context;
    private final TextView statusTextView;
    private ServerSocket serverSocket;

    public ServerThread(Context context, TextView statusTextView) {
        this.context = context;
        this.statusTextView = statusTextView;
    }

    @Override
    public void run() {
        try {
            serverSocket = new ServerSocket(8888); // Listen on port 8888
            Socket clientSocket = serverSocket.accept(); // Block until client connects

            ((MultiplayerActivity) context).runOnUiThread(() -> {
                statusTextView.setText("Client connected!");
                startGameActivity();
            });

            // You can now use clientSocket.getInputStream() and getOutputStream()

        } catch (IOException e) {
            e.printStackTrace();
            ((MultiplayerActivity) context).runOnUiThread(() ->
                    statusTextView.setText("Server error: " + e.getMessage()));
        } finally {
            try {
                if (serverSocket != null) serverSocket.close();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    private void startGameActivity() {
        Intent intent = new Intent(context, EasyMode.class);
        context.startActivity(intent);
    }
}
