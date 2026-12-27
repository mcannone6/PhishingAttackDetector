
import java.io.BufferedReader;
import java.io.IOException;
import java.nio.file.*;
import java.time.*;
import java.util.HashSet;

public class Blocklist {
    private String nome;
    private String creatore;
    private LocalDate dataAggiornamento= LocalDate.of(2026, 12, 9); // 09/12/2026 data installazione blacklist in locale
    private HashSet<String> linkPericolosi= new HashSet<>();
    public Blocklist(String nome, String creatore) {
        this.nome = nome;
        this.creatore = creatore;
        riempiBlocklist();
    }

    private void riempiBlocklist() {
        // Path /datilocali/...nome del dataset.txt
        String temppercorso=""+nome+".txt";
        Path percorso=Paths.get("datilocali",temppercorso);
        try(BufferedReader reader=Files.newBufferedReader(percorso)){
            String temp;
                do{
                    temp=reader.readLine();
                    linkPericolosi.add(temp);
                }while(temp!=null);
                System.out.println("la blocklist è stata caricata \n la sua dimensione è "+linkPericolosi.size());
            }catch(IOException e){
                e.printStackTrace();
                System.out.println(percorso.toAbsolutePath());
                System.out.println("la blocklist non è stata letta correttamente ");
            }
        
    }
    public boolean controlloLink(String url) {
        if(linkPericolosi.contains(url)){
            return true;
        }
        else{
            return false;
        }
    }
    public void setadataggiornamento(LocalDate tempdata){
            dataAggiornamento=tempdata;
    }
    public void getaggiornamento(){
        System.out.println("l'ultimo aggiornamento della blocklist "+nome+" risale al : "+dataAggiornamento);
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getCreatore() {
        return creatore;
    }

    public void setCreatore(String creatore) {
        this.creatore = creatore;
    }
    
}
