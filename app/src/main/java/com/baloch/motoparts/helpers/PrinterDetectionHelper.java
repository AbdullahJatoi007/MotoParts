package com.baloch.motoparts.helpers;

import android.content.Context;
import android.net.ConnectivityManager;
import android.net.NetworkCapabilities;
import android.net.wifi.WifiManager;
import android.print.PrintManager;
import android.widget.Toast;

import java.io.IOException;
import java.net.InetAddress;

public class PrinterDetectionHelper {

    /**
     * Check if device is connected to WiFi
     */
    public static boolean isConnectedToWiFi(Context context) {
        ConnectivityManager connectivityManager =
                (ConnectivityManager) context.getSystemService(Context.CONNECTIVITY_SERVICE);

        if (connectivityManager != null) {
            NetworkCapabilities capabilities = connectivityManager.getNetworkCapabilities(
                    connectivityManager.getActiveNetwork());

            if (capabilities != null) {
                return capabilities.hasTransport(NetworkCapabilities.TRANSPORT_WIFI);
            }
        }
        return false;
    }

    /**
     * Check if device is connected to mobile data
     */
    public static boolean isConnectedToMobileData(Context context) {
        ConnectivityManager connectivityManager =
                (ConnectivityManager) context.getSystemService(Context.CONNECTIVITY_SERVICE);

        if (connectivityManager != null) {
            NetworkCapabilities capabilities = connectivityManager.getNetworkCapabilities(
                    connectivityManager.getActiveNetwork());

            if (capabilities != null) {
                return capabilities.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR);
            }
        }
        return false;
    }

    /**
     * Get WiFi SSID (network name)
     */
    public static String getWiFiSSID(Context context) {
        WifiManager wifiManager =
                (WifiManager) context.getApplicationContext().getSystemService(Context.WIFI_SERVICE);

        if (wifiManager != null && wifiManager.getConnectionInfo() != null) {
            String ssid = wifiManager.getConnectionInfo().getSSID();
            if (ssid != null) {
                return ssid.replace("\"", "");
            }
        }
        return "Unknown";
    }

    /**
     * Get WiFi IP address
     */
    public static String getDeviceIPAddress(Context context) {
        WifiManager wifiManager =
                (WifiManager) context.getApplicationContext().getSystemService(Context.WIFI_SERVICE);

        if (wifiManager != null) {
            int ipAddress = wifiManager.getConnectionInfo().getIpAddress();
            return String.format("%d.%d.%d.%d",
                    (ipAddress & 0xff),
                    (ipAddress >> 8 & 0xff),
                    (ipAddress >> 16 & 0xff),
                    (ipAddress >> 24 & 0xff));
        }
        return "0.0.0.0";
    }

    /**
     * Check if printer is reachable (ping test)
     * Note: Add this method if you know printer IP
     */
    public static boolean isPrinterReachable(String printerIP) {
        try {
            InetAddress address = InetAddress.getByName(printerIP);
            return address.isReachable(3000); // 3 second timeout
        } catch (IOException e) {
            return false;
        }
    }

    /**
     * Check if Print Service is available
     */
    public static boolean isPrintServiceAvailable(Context context) {
        PrintManager printManager =
                (PrintManager) context.getSystemService(Context.PRINT_SERVICE);
        return printManager != null;
    }

    /**
     * Get connection information as string
     */
    public static String getConnectionInfo(Context context) {
        StringBuilder info = new StringBuilder();

        if (isConnectedToWiFi(context)) {
            info.append("📡 WiFi Connected\n");
            info.append("Network: ").append(getWiFiSSID(context)).append("\n");
            info.append("IP Address: ").append(getDeviceIPAddress(context)).append("\n");
        } else if (isConnectedToMobileData(context)) {
            info.append("📱 Mobile Data Connected\n");
        } else {
            info.append("❌ No Internet Connection\n");
        }

        info.append(isPrintServiceAvailable(context) ?
                "✓ Print Service Available" : "✗ Print Service Not Available");

        return info.toString();
    }

    /**
     * Display connection status dialog
     */
    public static void showConnectionStatus(Context context) {
        String status = getConnectionInfo(context);
        Toast.makeText(context, status, Toast.LENGTH_LONG).show();
    }
}