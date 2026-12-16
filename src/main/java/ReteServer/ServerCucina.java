package ReteServer;

import modello.Ordine;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.function.Consumer;

public class  ServerCucina {

    private static final String IP_AMMESSO = "26.183.87.208";

    private final int porta;
    private final Consumer<RichiestaPairing> richiestaAccoppiamento;  //si collegano al gestore cucina per aggiornare le liste
    private final Consumer<OrdineRicevuto> nuovoOrdine;
    private volatile SessioneServer sessioneAttiva;

    public ServerCucina(int porta,
                        Consumer<RichiestaPairing> richiestaAccoppiamento,
                        Consumer<OrdineRicevuto> nuovoOrdine) {
        this.porta = porta;
        this.richiestaAccoppiamento = richiestaAccoppiamento;
        this.nuovoOrdine = nuovoOrdine;
    }

    public void avvia() {  //thread per ascoltare le richieste di connessione
        Thread t = new Thread(() -> {
            try (ServerSocket server = new ServerSocket(porta)) {
                System.out.println("Server in ascolto sulla porta " + porta);
                while (true) {
                    Socket client = server.accept();  //metodo che aspetta la connessione, client viene definito appena qualcuno si connette
                    accettaClient(client);
                }
            } catch (IOException e) {
                System.out.println("Errore server: " + e.getMessage());
            }
        });
        t.setDaemon(true);
        t.start();
    }

    private void accettaClient(Socket client) {
        try {
            String ip = client.getInetAddress().getHostAddress();

            if (!ip.equals(IP_AMMESSO)) {
                System.out.println("Connessione rifiutata da " + ip);
                client.close();
                return;
            }
            if (sessioneAttiva != null && sessioneAttiva.isConnesso()) {
                System.out.println("Sessione già attiva, connessione rifiutata");
                client.close();
                return;
            }

            SessioneServer s = new SessioneServer(client);
            sessioneAttiva = s;
            System.out.println("Client connesso: " + ip);

            Thread tc = new Thread(() -> gestisci(s));
            tc.setDaemon(true);
            tc.start();
        } catch (IOException e) {
            System.out.println("Errore accettando il client: " + e.getMessage());
            try { client.close(); } catch (IOException ignored) {}
        }
    }

    private void gestisci(SessioneServer s) {
        try {
            String riga;
            while ((riga = s.leggiRiga()) != null) {
                System.out.println("Ricevuto: " + riga);

                if (riga.startsWith("PAIR_REQ|")) {
                    String[] p = riga.split("\\|", 3);
                    if (p.length == 3) {
                        s.impostaTablet(p[1], p[2]);
                        richiestaAccoppiamento.accept(new RichiestaPairing(s));
                    } else {
                        s.inviaRiga("ERRORE;richiesta di accoppiamento non valida");
                    }
                } else if (s.isAccoppiato()) {
                    Ordine o = s.leggiOrdine(riga);
                    if (o != null) {
                        nuovoOrdine.accept(new OrdineRicevuto(o, s));
                    } else {
                        s.inviaRiga("ERRORE;ordine non valido");
                    }
                } else {
                    s.inviaRiga("ERRORE;non accoppiato");
                }
            }
        } catch (IOException e) {
            System.out.println("Client disconnesso: " + e.getMessage());
        } finally {
            s.chiudi();
            if (sessioneAttiva == s) sessioneAttiva = null;
            System.out.println("Sessione chiusa");
        }
    }
}