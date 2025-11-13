package com.example.recallquest10;

import android.content.Context;
import android.content.Intent;
import android.widget.TextView;

import java.io.IOException;
import java.net.Socket;

public class ClientThread extends Thread {
    private final Context context;
    private final String hostAddress;
    private final TextView statusTextView;

    public ClientThread(Context context, String hostAddress, TextView statusTextView) {
        this.context = context;
        this.hostAddress = hostAddress;
        this.statusTextView = statusTextView;
    }

    @Override
    public void run() {
        try {
            Socket socket = new Socket(hostAddress, 8888); // Connect to server

            ((MultiplayerActivity) context).runOnUiThread(() -> {
                statusTextView.setText("Connected to host!");
                startGameActivity();
            });

            // Use socket.getInputStream() and getOutputStream() for communication

        } catch (IOException e) {
            e.printStackTrace();
            ((MultiplayerActivity) context).runOnUiThread(() ->
                    statusTextView.setText("Connection failed: " + e.getMessage()));
        }
    }

    private void startGameActivity() {
        Intent intent = new Intent(context, EasyMode.class);
        context.startActivity(intent);
    }
}
