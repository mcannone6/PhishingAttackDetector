import java.time.*;
import java.time.temporal.ChronoUnit;
import java.net.URI;
import java.net.http.*;
import java.net.http.HttpResponse.BodyHandlers;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.io.IOException;
import com.google.gson.*;
public class Link {
    private String url;
    private String descrizione;
    private Boolean pericoloso= true;
    private LocalDate dataCreazione;
    private LocalDate dataUltimaModifica;
    private LocalDate dataScadenza;
    private boolean certificatoValido= false;
    private int popolarita;
    private int percpericolosita=0;
    private boolean RDAPprotocollo;

    public Link(String url) {
        this.url = url;
        normalizzazione();
    }
    public String getUrl() {
        return url;
        
    }
    public LocalDate getDataCreazione() {
        return dataCreazione;
    }
    public LocalDate getDataUltimaModifica() {
        return dataUltimaModifica;
    }
    public LocalDate getDataScadenza() {
        return dataScadenza;
    }
    public boolean isCertificatoValido() {
        return certificatoValido;
    }
    public int getPopolarita() {
        return popolarita;
    }
    public int getPercpericolosita() {
        return percpericolosita;
    }
    private void normalizzazione() {
        //Controlla che il link non sia nullo o vuoto
        if (this.url == null || this.url.trim().isEmpty()) {
            this.url = "";
            return;
        }

        String risultato = this.url.trim();

        // Rimuove eventuale http:// o https:// iniziale per evitare duplicati
        risultato = risultato.replaceFirst("(?i)^https?://", "");

        //Rimuove "www." se presente all'inizio
        risultato = risultato.replaceFirst("(?i)^www\\.", "");

        //Tiene solo l'inizio del dominio (taglia via /, ? o # se presenti)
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
        this.url = "https://" + risultato;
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
    public boolean analisiblocklist(){
        Blocklist primodataset = new Blocklist("feed","OpenPhish");
        Blocklist secondodataset = new Blocklist("phishing-links-ACTIVE1","Phishing Database");
        
        boolean temp1=primodataset.controlloLink(url);
        boolean temp2=secondodataset.controlloLink(url);
        if(temp1==true||temp2==true){
            // l'analisi non continua il sito è pericoloso viene già mostrato a schermo il risultato ... pericoloso al 100%
            System.out.println("sito ritrovato nelle blocklist pubbliche, il sito è considerato malevolo \n PERICOLO NON LO USARE!\n");
            return pericoloso=true;
        }else{
            //analisi interna del link inizia perchè non è stato ritrovato nelle blocklist pubbliche
            System.out.println("il sito non è stato ritrovato nelle blocklist a noi disponibili,\n stiamo analizzando il link per determinarne la sua validità...\n attendere... \n");
            return pericoloso=false;
        }
    }
    public void risultatoanalisi(){
        infodate();
        hacertificato();
        if(!certificatoValido){
            percpericolosita=30;
        }
        if (dataCreazione!=null||dataScadenza!=null){
            //conversione delle date in giorni e calcolo della differenza tra le due date con un eventuale conversione a valore assoluto perchè magari qualchè valore è negativo
            int numgiornicreaz=Math.absExact((int)(ChronoUnit.DAYS.between(dataCreazione, LocalDate.now())));
            int numgiorniscad=Math.absExact((int)(ChronoUnit.DAYS.between(dataScadenza, LocalDate.now())));
            int numgiornimod=Math.absExact((int)(ChronoUnit.DAYS.between(dataUltimaModifica, LocalDate.now())));
            if(numgiornicreaz<=30){
                percpericolosita=percpericolosita+40;
            }else if(numgiornicreaz>30&&numgiornicreaz<=180){
                percpericolosita=percpericolosita+20;
            }else if(numgiornicreaz<=360){
                percpericolosita=percpericolosita+10;
            }

            if(numgiorniscad<=180){
                    percpericolosita=percpericolosita+10;
                }
            if(numgiornimod<=7){
                   percpericolosita=percpericolosita+10;
            }
            infotrafficolink();
            if(popolarita==0){
                percpericolosita=percpericolosita+5;
            }else if(popolarita<1000&&percpericolosita>0){
               percpericolosita=percpericolosita-5;
            }
        }
        pericoloso=true;
    }
private void infotrafficolink() {
        popolarita = 0;
        String host;
        try {
            host = URI.create(url).getHost();
        } catch (IllegalArgumentException e) {
            return;
        }
        if (host == null) {
            return;
        }

        host = host.toLowerCase();
        if (host.startsWith("www.")) {
            host = host.substring(4);
        }

        PopularityList p = new PopularityList();
        Integer posizione = p.controlloLink(host);
        if (posizione != null) {
            popolarita = posizione;
        }
    }
    private void hacertificato(){
        String urlprincipale;
        try {
            URI urltemp = URI.create(url);
            urlprincipale=urltemp.getHost();
        } catch (IllegalArgumentException e) {
            certificatoValido = false;
            return;
        }
        HttpClient client = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(10))
            .build();

        HttpRequest request = HttpRequest.newBuilder()
            .method("HEAD", HttpRequest.BodyPublishers.noBody()) //richiedo solo l'intestazione della risposta senza caricarlo
            .uri(URI.create("https://" +urlprincipale))
            .timeout(Duration.ofSeconds(10))
            .build();

        try {
            client.send(request, BodyHandlers.discarding());
            certificatoValido = true;     // la connessione sicura è riuscita il sito ha qualche tipo di certificato
        } catch (IOException e) {
            certificatoValido = false;    // certificato non valido, assente o sito irraggiungibile
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            certificatoValido = false;
        }
        System.out.println("il cerificato risulta "+certificatoValido);
    }
    private void infodate(){
        String temp = cercaDatiurl();
        
        if(temp!=null){
        try{
            JsonObject jsoniniziale = JsonParser.parseString(temp).getAsJsonObject(); // conversione della risposta.body() passata dal metodo di ricerca in json
            if (!jsoniniziale.has("events")) {
                System.out.println("non siamo riusciti a risalire alle date di creazione e di scadenza, \n il protocollo RDAP non ha restituito dei valori appropriati per il controllo.");
                return;
            }
            JsonArray eventi = jsoniniziale.getAsJsonArray("events");
            for (JsonElement elemento : eventi) {
                JsonObject evento = elemento.getAsJsonObject();
                String azione = evento.get("eventAction").getAsString();
                String testoData = evento.get("eventDate").getAsString();

                    if (azione.equals("registration")) {
                        dataCreazione = OffsetDateTime.parse(testoData).toLocalDate();
                        System.out.println("la data di creazione del sito che abbiamo trovato è " + dataCreazione);
                    } else if (azione.equals("last changed")) {
                        dataUltimaModifica = OffsetDateTime.parse(testoData).toLocalDate();
                        System.out.println("la data di ultima modifica del sito che abbiamo trovato è " + dataUltimaModifica);
                    } else if (azione.equals("expiration")) {
                        dataScadenza = OffsetDateTime.parse(testoData).toLocalDate();
                        System.out.println("la data di scadenza del sito che abbiamo trovato è " + dataScadenza);
                    }
                }
                
            } catch (Exception e) {   // JSON non valido o campi mancanti
            e.printStackTrace();
                return;
            }
        }
    }
    // il metodo aspetta la normalizzazione per evitare errori 
    private String cercaDatiurl(){
        URI urltemp = URI.create(url);
        String urlprincipale = urltemp.getHost();
        HttpClient client = HttpClient.newBuilder()
            .followRedirects(HttpClient.Redirect.NORMAL)
            .connectTimeout(Duration.ofSeconds(10))
            .build();
        HttpRequest request = HttpRequest.newBuilder()
            .GET()
            .uri(URI.create("https://rdap.org/domain/"+urlprincipale)) //richiesta al protocollo rdap per ricevere un json di informazioni sull'url sospetto
            .timeout(Duration.ofSeconds(10))
            .build();
        try { // try catch standard per vedere l'errore lanciato dal metodo send
            HttpResponse<String> rispostaserver = client.send(request,BodyHandlers.ofString());
             //get delle informazioni ricevute dalla risposta 
            if (rispostaserver.statusCode() != 200) {//richiesta non andata a buon fine
            System.out.println("RDAP ha risposto con codice " + rispostaserver.statusCode());
            return null;
           
            }
            RDAPprotocollo=true;
            return rispostaserver.body();
        } catch (IOException e) {
            System.out.println("si è verificato un errore ");
            e.printStackTrace();
        } catch (InterruptedException e) {
            System.out.println("si è verificato un errore ");
            e.printStackTrace();
        }
        RDAPprotocollo=false;
        return null; // se è arrivato fino alla fine del metodo senza restituire nulla c'è stato un errore nella richiesta
    }
    public boolean isRDAPprotocollo() {
        return RDAPprotocollo;
    }
    private String ricavaTipologia() {
    if (pericoloso) {
        return "pericoloso";          // blocklist o punteggio sopra soglia
    } else if (percpericolosita >= 25) {   
        return "sospetto";
    }
    return "affidabile";
    }

    public boolean salvaRisultatoAnalisi() {
        String dbUrl = "jdbc:mysql://localhost:3306/memorizzalink";   // dati privati del database da configurare in locale
        String utente = System.getenv("DB_USER");
        String password = System.getenv("DB_PASSWORD");

        String sql = "INSERT INTO t1 (link, data_scansione, tipologia) VALUES (?, ?, ?)";

        try (Connection conn = DriverManager.getConnection(dbUrl, utente, password);
            PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, this.url);
            pstmt.setTimestamp(2, Timestamp.from(Instant.now()));
            pstmt.setString(3, ricavaTipologia());
            pstmt.executeUpdate();
            return true;

        } catch (SQLException e) {
            System.err.println("Errore durante il salvataggio su MySQL: " + e.getMessage());
            return false;
        }
    }
}
