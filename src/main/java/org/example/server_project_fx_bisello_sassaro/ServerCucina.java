package org.example.server_project_fx_bisello_sassaro;

import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.util.function.Consumer;

public class ServerCucina {
    private final int porta;
    private final Consumer<Ordine> nuovoOrdine;

    public ServerCucina(int porta, Consumer<Ordine> nuovoOrdine) {
        this.porta = porta;
        this.nuovoOrdine = nuovoOrdine;
    }

    public void avvia() {
        Thread t = new Thread(() -> {
            try (ServerSocket server = new ServerSocket(porta)) {
                while (true) {
                    Socket client = server.accept();   // aspetta un cliente
                    Thread tc = new Thread(() -> gestisci(client));
                    tc.setDaemon(true);
                    tc.start();
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
        });
        t.setDaemon(true);   // si chiude insieme alla finestra
        t.start();
    }

    private void gestisci(Socket client) {
        try (client;
             BufferedReader in = new BufferedReader(
                     new InputStreamReader(client.getInputStream(), StandardCharsets.UTF_8));
             PrintWriter out = new PrintWriter(
                     new OutputStreamWriter(client.getOutputStream(), StandardCharsets.UTF_8), true)) {

            String riga;
            while ((riga = in.readLine()) != null) {
                nuovoOrdine.accept(new Ordine(riga, out));
            }
        } catch (IOException e) {
            System.out.println("Client disconnesso: " + e.getMessage());
        }
    }
}
