package com.example.recallquest10;

import android.util.Log;

import java.io.IOException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;

public class DiscoveryListener extends Thread {

    private static final int BROADCAST_PORT = 8889;
    private final DiscoveryCallback callback;
    private boolean running = true;

    public interface DiscoveryCallback {
        void onHostDiscovered(String ip);
    }

    public DiscoveryListener(DiscoveryCallback callback) {
        this.callback = callback;
    }

    public void stopListening() {
        running = false;
        interrupt();
    }

    @Override
    public void run() {
        try (DatagramSocket socket = new DatagramSocket(BROADCAST_PORT)) {
            socket.setBroadcast(true);

            byte[] buffer = new byte[1024];
            DatagramPacket packet = new DatagramPacket(buffer, buffer.length);

            while (running) {
                socket.receive(packet);
                String hostIp = new String(packet.getData(), 0, packet.getLength()).trim();

                Log.d("DiscoveryListener", "Discovered host: " + hostIp);
                callback.onHostDiscovered(hostIp);
            }

        } catch (IOException e) {
            Log.e("DiscoveryListener", "Listener failed", e);
        }
    }
}
