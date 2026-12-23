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

    private void riempilista() {
        Path percorso=Paths.get("datilocali","top-1m.csv");
        try(BufferedReader reader=Files.newBufferedReader(percorso)){
            String temp;
                do{
                    temp=reader.readLine();
                    int virgola = temp.indexOf(",");
                    int posizione = Integer.parseInt(temp.substring(0, virgola));
                    String dominio = temp.substring(virgola + 1);
                    linkPopolari.put(dominio, posizione);
                }while(temp!=null);
                System.out.println("la lista dei siti più popolari è stata caricata \n la sua dimensione è "+linkPopolari.size());
            }catch(IOException e){
                e.printStackTrace();
                System.out.println(percorso.toAbsolutePath());
                System.out.println("la lista non è stata letta correttamente ");
            }    
    }

    public Integer controlloLink(String url) {
        if(linkPopolari.containsValue(url)){
            return linkPopolari.get(url);
        }
        return null;
    }
}