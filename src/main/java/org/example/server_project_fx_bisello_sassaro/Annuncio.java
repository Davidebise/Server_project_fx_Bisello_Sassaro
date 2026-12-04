package org.example.server_project_fx_bisello_sassaro;

import java.io.IOException;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.util.Collections;

public class Annuncio {
    public static void avvia() {
        Thread t = new Thread(() -> {
            try (DatagramSocket socket = new DatagramSocket(
                    new InetSocketAddress(ipRadmin(), 0))) {
                socket.setBroadcast(true);
                byte[] dati = "RISTORANTE;5000".getBytes(StandardCharsets.UTF_8);
                InetAddress broadcast = InetAddress.getByName("26.255.255.255");

                while (true) {
                    socket.send(new DatagramPacket(dati, dati.length, broadcast, 5001));
                    Thread.sleep(2000);
                }
            } catch (IOException | InterruptedException e) {
                e.printStackTrace();
            }
        });
        t.setDaemon(true);
        t.start();
    }

    private static InetAddress ipRadmin() throws IOException {
        for (NetworkInterface ni : Collections.list(NetworkInterface.getNetworkInterfaces())) {
            for (InetAddress a : Collections.list(ni.getInetAddresses())) {
                if (a instanceof Inet4Address && a.getHostAddress().startsWith("26.")) {
                    return a;
                }
            }
        }
        throw new IOException("Radmin VPN non attiva");
    }
}
