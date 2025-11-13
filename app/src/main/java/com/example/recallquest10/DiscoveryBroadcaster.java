package com.example.recallquest10;

import android.util.Log;

import java.io.IOException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;

/** @noinspection ALL*/
public class DiscoveryBroadcaster extends Thread {

    private boolean running = true;
    private static final int BROADCAST_PORT = 8889;
    private static final int BROADCAST_INTERVAL = 1000; // 1 second

    public void stopBroadcasting() {
        running = false;
        interrupt();
    }

    @Override
    public void run() {
        try (DatagramSocket socket = new DatagramSocket()) {
            socket.setBroadcast(true);
            InetAddress broadcastAddress = InetAddress.getByName("255.255.255.255");

            String localIp = Utils.getLocalIpAddress(); // Create a utility class to fetch IP

            while (running) {
                byte[] buffer = localIp.getBytes();
                DatagramPacket packet = new DatagramPacket(buffer, buffer.length, broadcastAddress, BROADCAST_PORT);
                socket.send(packet);
                sleep(BROADCAST_INTERVAL);
            }

        } catch (IOException | InterruptedException e) {
            Log.e("DiscoveryBroadcaster", "Broadcasting failed", e);
        }
    }
}
