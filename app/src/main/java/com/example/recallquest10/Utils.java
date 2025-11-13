package com.example.recallquest10;

import java.net.InetAddress;
import java.net.NetworkInterface;
import java.util.Enumeration;

public class Utils {
    public static String getLocalIpAddress() {
        try {
            for (Enumeration<NetworkInterface> interfaces = NetworkInterface.getNetworkInterfaces();
                 interfaces.hasMoreElements();) {

                NetworkInterface iface = interfaces.nextElement();
                for (Enumeration<InetAddress> addresses = iface.getInetAddresses(); addresses.hasMoreElements();) {
                    InetAddress addr = addresses.nextElement();
                    String ip = addr.getHostAddress();
                    if (!addr.isLoopbackAddress() && ip != null && ip.indexOf(':') < 0) {
                        return ip;
                    }
                }
            }
        } catch (Exception ignored) {}
        return "0.0.0.0";
    }
}
