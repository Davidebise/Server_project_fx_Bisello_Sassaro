package ReteServer;

import modello.Ordine;
import modello.RigaOrdine;

public class OrdineRicevuto {

    private final Ordine ordine;
    private final SessioneServer sessione;

    public OrdineRicevuto(Ordine ordine, SessioneServer sessione) {
        this.ordine = ordine;
        this.sessione = sessione;
    }

    public Ordine getOrdine() {
        return ordine;
    }

    public SessioneServer getSessione() {
        return sessione;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("Tavolo ").append(ordine.getIdTavolo())
                .append(" | Ordine #").append(ordine.getIdOrdine())
                .append(" | ");

        boolean primo = true;
        for (RigaOrdine r : ordine.getRigheOrdine()) {
            if (!primo) sb.append(", ");
            sb.append(r.getQuantita()).append("x ").append(r.getPiatto().getNome());
            primo = false;
        }

        sb.append(" | Tot € ").append(String.format("%.2f", ordine.getTotale()));

        String note = ordine.getNoteAggiuntive();
        if (note != null && !note.isEmpty()) {
            sb.append(" | Note: ").append(note);
        }
        return sb.toString();
    }
}