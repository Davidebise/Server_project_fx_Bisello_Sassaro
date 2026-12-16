package ReteServer;

public class RichiestaPairing {

    private final SessioneServer sessione;

    public RichiestaPairing(SessioneServer sessione) {
        this.sessione = sessione;
    }

    public SessioneServer getSessione() {
        return sessione;
    }

    @Override
    public String toString() {
        return "Richiesta di accoppiamento: " + sessione.getNomeTablet()
                + " (" + sessione.getIdTablet() + ")";
    }
}