package com.example.recallquest10;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.io.IOException;
import java.net.InetAddress;
import java.net.Socket;

public class JoinActivity extends AppCompatActivity {

    private final int PORT = 8888;
    private EditText ipInput;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.a10_join);

        ipInput = findViewById(R.id.ipEditText);
        Button joinButton = findViewById(R.id.joinButton);

        joinButton.setOnClickListener(v -> {
            String ip = ipInput.getText().toString().trim();
            if (!ip.isEmpty()) {
                connectToHost(ip);
            } else {
                Toast.makeText(this, "Enter host IP address", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void connectToHost(String ipAddress) {
        new Thread(() -> {
            try {
                InetAddress hostAddr = InetAddress.getByName(ipAddress);
                Socket socket = new Socket(hostAddr, PORT);
                SocketHandler.setSocket(socket);

                runOnUiThread(() -> {
                    Toast.makeText(this, "Connected to host!", Toast.LENGTH_SHORT).show();
                    Intent intent = new Intent(this, PracticeActivity.class);
                    startActivity(intent);
                });
            } catch (IOException e) {
                runOnUiThread(() -> Toast.makeText(this, "Connection failed: " + e.getMessage(), Toast.LENGTH_LONG).show());
            }
        }).start();
    }
}
