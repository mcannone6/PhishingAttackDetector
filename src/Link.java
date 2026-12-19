import java.time.*;
import java.net.URI;
import java.net.http.*;
import java.net.http.HttpResponse.BodyHandlers;
import java.io.IOException;
import com.google.gson.*;
public class Link {
    private String url;
    private String descrizione;
    private Boolean pericoloso= true;
    private LocalDate dataCreazione;
    private LocalDate dataUltimaModifica;
    private LocalDate dataScadenza;
    private String registrar;
    private boolean certificatoValido= false;
    private int visualizzazioni,visualizzazionigiorno;
    private int punteggiopericolosita;
    public Link(String url) {
        this.url = url;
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
    private void cercaregistrar(){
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
    public void hacertificato(){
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
        System.out.println(certificatoValido);
    }
    public void infodate(){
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
        String urlprincipale=urltemp.getHost();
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
            return rispostaserver.body();
        } catch (IOException e) {
            System.out.println("si è verificato un errore ");
            e.printStackTrace();
        } catch (InterruptedException e) {
            System.out.println("si è verificato un errore ");
            e.printStackTrace();
        }
        return null;// se è arrivato fino alla fine del metodo senza restituire nulla c'è stato un errore nella richiesta
    }
}
