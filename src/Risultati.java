import javax.swing.*;
import java.awt.*;

public class Risultati extends JFrame {
    private JLabel verdetto;
    private JTextArea areaAttributi;

    public Risultati() {
        super("Risultati dell'analisi :");
        setDefaultCloseOperation(JFrame.HIDE_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));
        

        verdetto = new JLabel("", SwingConstants.CENTER);
        verdetto.setFont(new Font("SansSerif", Font.BOLD, 40));
        add(verdetto, BorderLayout.CENTER);

        areaAttributi = new JTextArea(12, 50);
        areaAttributi.setEditable(false);
        areaAttributi.setFont(new Font("Monospaced", Font.PLAIN, 13));
        add(new JScrollPane(areaAttributi), BorderLayout.SOUTH);

        pack();
        setSize(700,500);
        setLocationRelativeTo(null);
    }

    public void mostra(Link link) {
    areaAttributi.setText("");   // svuoto i risultati precedenti
    areaAttributi.append(" IL LINK ANALIZZATO È "+link.getUrl()+" \n");
    if (link.analisiblocklist()) {
        verdetto.setText("<html><center>PERICOLOSO<br><span style='font-size:14px'>Link trovato nelle blocklist pubbliche. Non procedere!</span></center></html>");
        verdetto.setForeground(Color.RED);
        setVisible(true);
        toFront();
        return;}
    
    verdetto.setText("<html><center>LINK NON TROVATO NELLE BLOCKLIST PUBBLICHE STIAMO ANALIZZANDO DATI AGGIUNTIVI<br><span style='font-size:14px'></span></center></html>");
    verdetto.setForeground(new Color(0, 120, 0));

    areaAttributi.append("Interrogazione tramite protocollo RDAP: ");
    link.risultatoanalisi();
    if (link.isRDAPprotocollo()==false) {
        areaAttributi.append("NEGATIVO\n");
        areaAttributi.append("Non siamo riusciti a connetterci tramite il protocollo: non è possibile ricavare informazioni.\n procedere con cautela");
    } else {
         areaAttributi.append("POSITIVO\n ecco i dati che siamo riusciti a ricevere dal sito \n");
         areaAttributi.append("Data di creazione: " + link.getDataCreazione() + "\n");
         areaAttributi.append("Data di scadenza: " + link.getDataScadenza() + "\n");
         areaAttributi.append("Data di ultima modifica: " + link.getDataUltimaModifica() + "\n");
        
         areaAttributi.append("Abbiamo inoltre caricato il link per cercare un cerificato di sicurezza \n il risultato è il seguente:");
        if(link.isCertificatoValido()){
            areaAttributi.append("CERTIFICATO IN CORSO DI VALIDITÀ TROVATO\n ");
        }else{
            areaAttributi.append("CERTIFICATO SCADUTO non è un buon segno!\n ");
        }
            areaAttributi.append("infine è stata verificata la presenza del dominio in una lista di popolarità \n su un milione di siti l'url richiesto risulta \n");
        if(link.getPopolarita()==0){
            areaAttributi.append("NON PRESENTE \n");
        }else{
            areaAttributi.append("presente in posizione \n"+link.getPopolarita());
        }
        String risfinale= "il risultato finale dell'analisi del sito da una percentuale di pericolosità del "+link.getPercpericolosita()+"% \n";
            verdetto.setText("<html><center><br><span style='font-size:14px'>"+risfinale+"</span></center></html>");
            verdetto.setForeground(Color.RED);
        }
        setVisible(true);
        toFront();
        if(link.salvaRisultatoAnalisi()){
            areaAttributi.append(" il risultato dell'analisi è stato inserito nel database ");
        }else{
            areaAttributi.append(" è stato inviato il risultato al database ma qualcosa è andato storto e non si è salvato");
        }

    }
}