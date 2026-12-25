import java.util.Date;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.Instant;

public class Link {
    private String url;
    private String descrizione;
    private Boolean pericoloso= true;
    private Date dataCreazione;
    private String proprietario;
    private String certificatosicurezza;
    private int visualizzazioni,visualizzazionigiorno;

    public Link(String url) {
        this.url = url;
        normalizzazione ();
    }
    private void normalizzazione() {
        // 1. Controlla che il link non sia nullo o vuoto
        if (this.url == null || this.url.trim().isEmpty()) {
            this.url = "";
            return;
        }

        String risultato = this.url.trim();

        // Rimuove eventuale http:// o https:// iniziale per evitare duplicati
        risultato = risultato.replaceFirst("(?i)^https?://", "");

        // 2. Rimuove "www." se presente all'inizio
        risultato = risultato.replaceFirst("(?i)^www\\.", "");

        // 4. Tiene solo l'inizio del dominio (taglia via /, ? o # se presenti)
        int taglio = risultato.length();
        for (char sep : new char[]{'/', '?', '#'}) {
            int idx = risultato.indexOf(sep);
            if (idx != -1 && idx < taglio) {
                taglio = idx;
            }
        }
        risultato = risultato.substring(0, taglio).toLowerCase();

        if (risultato.isEmpty()) {
            this.url = "";
            return;
        }

        // 3. Aggiunge "https://" all'inizio
        this.url = "https://" + risultato;
    }

public void salvaRisultatoAnalisi(String tipologia) {
    String dbUrl = "jdbc:mysql://localhost:3306/tuo_database";
    String utente = "root";
    String password = System.getenv("DB_PASSWORD");

    String sql = "INSERT INTO t1 (link, data_scansione, tipologia) VALUES (?, ?, ?)";

    String valoreTipologia = (tipologia == null || tipologia.trim().isEmpty())
            ? (Boolean.TRUE.equals(this.pericoloso) ? "pericoloso" : "sicuro")
            : tipologia.trim();

    try (Connection conn = DriverManager.getConnection(dbUrl, utente, password);
         PreparedStatement pstmt = conn.prepareStatement(sql)) {

        pstmt.setString(1, this.url);
        pstmt.setTimestamp(2, Timestamp.from(Instant.now()));
        pstmt.setString(3, valoreTipologia);
        pstmt.executeUpdate();

    } catch (SQLException e) {
        System.err.println("Errore durante il salvataggio su MySQL: " + e.getMessage());
    }
}

    public String getUrl() {
        return url;
    }

    public String getDescrizione() {
        return descrizione;
    }

    public void setDescrizione(String descrizione) {
        this.descrizione = descrizione;
    }

    public Boolean getPericoloso() {
        return pericoloso;
    }

    protected void setPericoloso(Boolean pericoloso) {
        this.pericoloso = pericoloso;
    }
    
}

