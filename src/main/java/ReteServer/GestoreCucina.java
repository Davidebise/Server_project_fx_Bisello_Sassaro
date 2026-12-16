package ReteServer;

import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import org.example.server_project_fx_bisello_sassaro.Annuncio;

public class GestoreCucina {

    private static GestoreCucina instance;
    //la observable fa in modo che la grafica venga aggiornata automaticamente
    private final ObservableList<RichiestaPairing> richieste = FXCollections.observableArrayList();  //contiene le richieste che arrivano
    private final ObservableList<OrdineRicevuto> ordini = FXCollections.observableArrayList();
    private boolean avviato;

    private GestoreCucina() {}

    public static synchronized GestoreCucina getInstance() {  //synchronized serve per i thread
        if (instance == null) {
            instance = new GestoreCucina();
        }
        return instance;
    }

    public synchronized void avvia() {
        if (avviato) return;
        avviato = true;

        new ServerCucina(5000,
                r -> Platform.runLater(() -> richieste.add(r)),  //thread separato per aggiornare dopo la grafica
                o -> Platform.runLater(() -> ordini.add(o))
        ).avvia();
        Annuncio.avvia();
    }

    public ObservableList<RichiestaPairing> getRichieste() { return richieste; }
    public ObservableList<OrdineRicevuto> getOrdini()      { return ordini; }
}