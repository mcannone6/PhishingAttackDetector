import java.io.BufferedReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.util.HashMap;

public class PopularityList {

    private LocalDate dataAggiornamento= LocalDate.of(2026, 12, 20);
    private HashMap<String,Integer> linkPopolari= new HashMap<String,Integer>();

    public PopularityList() {
        riempilista();
    }

 public LocalDate getDataAggiornamento() {
        return dataAggiornamento;
    }

 private void riempilista() {
    Path percorso = Paths.get("datilocali", "top-1m.csv");
    try (BufferedReader reader = Files.newBufferedReader(percorso)) {
        String temp;
        while ((temp = reader.readLine()) != null) {
            int virgola = temp.indexOf(",");
            if (virgola == -1) {
                continue;                       // riga vuota o senza virgola: la salto
            }
            try {
                int posizione = Integer.parseInt(temp.substring(0, virgola));
                String dominio = temp.substring(virgola + 1).trim();
                linkPopolari.put(dominio, posizione);
            } catch (NumberFormatException e) {
                // riga con un primo campo che non è un numero (per esempio un'intestazione): la salto
            }
        }
        System.out.println("la lista dei siti più popolari è stata caricata \n la sua dimensione è " + linkPopolari.size());
    } catch (IOException e) {
        e.printStackTrace();
        System.out.println(percorso.toAbsolutePath());
        System.out.println("la lista non è stata letta correttamente");
    }
}

    public Integer controlloLink(String url) {
        if(linkPopolari.containsKey(url)){
            return linkPopolari.get(url);
        }
        return null;
    }
}