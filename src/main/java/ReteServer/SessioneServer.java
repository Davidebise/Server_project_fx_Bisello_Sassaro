package ReteServer;

import com.google.gson.Gson;
import com.google.gson.JsonParseException;
import com.google.gson.JsonSyntaxException;
import modello.Ordine;
import modello.RigaOrdine;

import java.io.*;
import java.net.Socket;
import java.nio.charset.StandardCharsets;

public class SessioneServer {  //classe che gestisce la ricezione e l'invio dei messaggi

    private static final Gson GSON = new Gson();

    private final Socket socket;    //riferimento immutabile (final)
    private final BufferedReader in;    //per ricevere righe di testo dal client
    private final PrintWriter out;      //per inviare righe di testo al client
    private String nomeTablet;      //nome del "tablet" -> client
    private String idTablet;        //id univoco del tablet
    private volatile boolean accoppiato;    //dice se il tablet (client) è collegato
    //con volatile garantisce che le modifiche sono visibili subito a thread diversi

    public SessioneServer(Socket socket) throws IOException {
        this.socket = socket;
        this.in = new BufferedReader(
                //ingloba flusso di byte in ingresso (socket.get...) in inpustreamreader con codifica utf8
                //e poi lo ingloba ancora nel bufferedreader
                new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
        this.out = new PrintWriter(
                new BufferedWriter(new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8)),
                true); //true indica autoflush->ogni println svuota subito il buffer->inviando i dati sulla rete
    }

    public void impostaTablet(String nome, String id) {
        this.nomeTablet = nome;
        this.idTablet = id;
    }

    public void setAccoppiato(boolean accoppiato)
    {
        this.accoppiato = accoppiato;
    }
    public boolean isAccoppiato()
    {
        return accoppiato;
    }
    public String getNomeTablet()
    {
        return nomeTablet;
    }
    public String getIdTablet(){
        return idTablet;
    }


    public String leggiRiga() throws IOException {
        return in.readLine();   //legge riga inviata dal client
        //returna null se client ha chiuso connessione "cordialmente"
    }

    //synchronized per serializzare la chiamata a questi metodi
    //se 2 o + thread cercano di chiamarlo contemporaneamente
    //evita di mescolare i messaggi
    public synchronized boolean inviaRiga(String messaggio) {
        if (!isConnesso())  //se socket chiuso non prova ad inviare
            return false;
        out.println(messaggio); //scrive stringa e invia subito grazie a auto-flush
        return !out.checkError();   //normalmente out non lancia eccezioni se invio fallisce
        //però c'è una stack di errori da controllare se invio è andato a buon fine
    }


    public Ordine leggiOrdine(String json) {
        try {
            Ordine o = GSON.fromJson(json, Ordine.class);  //il client mi invia gli ordini via gson
            if (o == null || o.getRigheOrdine() == null || o.getRigheOrdine().isEmpty()) {
                return null;
            }
            //scorre ogni singola riga dell'ordine
            for (RigaOrdine r : o.getRigheOrdine()) {
                if (r == null || r.getPiatto() == null || r.getQuantita() <= 0) {
                    return null;    //considera tutto ordine come errore e retuna null
                }
            }
            return o;   //returna l'oggetto Ordine
        } catch (JsonParseException e) {
            return null;
        }
    }


    //converte ordine in stringa e concatena a esito json
    //usato in ordini controller
    public boolean inviaRisposta(String esito, Ordine ordine) {
        return inviaRiga(esito + ";" + GSON.toJson(ordine));
    }


    public boolean isConnesso() {
        return socket != null && !socket.isClosed();
    }

    public synchronized void chiudi() {
        accoppiato = false;
        try {
            out.close();
        }
        catch (Exception ignored)
        {}

        try {
            in.close();
        }
        catch (Exception ignored)
        {}

        try {
            socket.close();
        }
        catch (Exception ignored)
        {}
    }
}