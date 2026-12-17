import java.time.*;
import java.net.http;
public class Link {
    private String url;
    private String descrizione;
    private Boolean pericoloso= true;
    private Date dataCreazione;
    private String proprietario;
    private String ceritficatosicurezza;
    private int visualizzazioni,visualizzazionigiorno;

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
    
}
