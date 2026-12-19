public class Main {
    public static void main(String[] args) {
        Blocklist primodataset = new Blocklist("feed","OpenPhish");
        primodataset.riempiBlocklist();
        Blocklist secondodataset = new Blocklist("phishing-links-ACTIVE1","Phishing Database");
        secondodataset.riempiBlocklist();
         // creazione oggetto contenitore del link ricevuto dall'interfaccia
        Link testlink = new Link("https://expired.badssl.com");

        Boolean temp1=primodataset.controlloLink(testlink.getUrl());
        Boolean temp2=secondodataset.controlloLink(testlink.getUrl());
        testlink.setPericoloso(temp1);
        testlink.setPericoloso(temp2);
        if(temp1==true||temp2==true){
            // l'analisi non continua il sito è pericoloso viene già mostrato a schermo il risultato ... pericoloso al 100%
            System.err.println("sito ritrovato nelle blocklist pubbliche, il sito è considerato malevolo \n PERICOLO NON LO USARE!\n");
        }else{
            //analisi interna del link inizia perchè non è stato ritrovato nelle blocklist pubbliche
            System.err.println("il sito non è stato ritrovato nelle blocklist a noi disponibili,\n stiamo analizzando il link per determinarne la sua validità...\n attendere... \n");
        }

        testlink.infodate();
        testlink.hacertificato();
    }
}
