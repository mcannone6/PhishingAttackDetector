import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;

public class Main {
    
    // Variabile dove viene salvato l'ultimo link ricevuto come stringa
    private static String ultimoLinkSalvato = "";
    private static Risultati risultati;
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            risultati = new Risultati();
            JFrame frame = new JFrame("Analizzatore Link");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setSize(520, 240);
            frame.setLocationRelativeTo(null);

            // Sfondo esterno neutro per far risaltare il rettangolo bianco
            JPanel sfondoEsterno = new JPanel(new GridBagLayout());
            sfondoEsterno.setBackground(new Color(235, 238, 242));

            // Rettangolo bianco centrale
            JPanel rettangoloBianco = new JPanel(new BorderLayout(12, 12));
            rettangoloBianco.setBackground(Color.WHITE);
            rettangoloBianco.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(new Color(200, 205, 212), 1),
                    BorderFactory.createEmptyBorder(20, 20, 20, 20)
            ));
            rettangoloBianco.setPreferredSize(new Dimension(450, 150));

            // Titolo richiesto
            JLabel titolo = new JLabel("inserisci il tuo link per farlo analizzare", SwingConstants.CENTER);
            titolo.setFont(new Font("SansSerif", Font.BOLD, 15));
            titolo.setForeground(Color.BLACK);

            // Riga dinamica con rettangolino di input + pulsante di invio
            JPanel rigaInserimento = new JPanel(new BorderLayout(8, 0));
            rigaInserimento.setOpaque(false);

            JTextField campoLink = new JTextField();
            JButton btnInvia = new JButton("Invia");

            // Etichetta dinamica che riflette lo stato appena il gestore salva la stringa
            JLabel statoSalvataggio = new JLabel("Nessun link salvato al momento.", SwingConstants.CENTER);
            statoSalvataggio.setFont(new Font("SansSerif", Font.PLAIN, 12));
            statoSalvataggio.setForeground(new Color(80, 80, 80));

            // Gestore degli eventi: appena riceve il link lo salva in una String
            Action gestoreInvio = new AbstractAction() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    String linkInserito = campoLink.getText().trim();

                    if (linkInserito.isEmpty()) {
                        statoSalvataggio.setText("Inserisci un link prima di inviare.");
                        statoSalvataggio.setForeground(new Color(180, 40, 40));
                        return;
                    }

                    // Salvataggio del link come String nella variabile
                    ultimoLinkSalvato = linkInserito;
                    risultati.mostra(new Link(ultimoLinkSalvato));
                    
                    // Aggiornamento dinamico dell'interfaccia
                    statoSalvataggio.setText("Salvato in memoria: " + ultimoLinkSalvato);
                    statoSalvataggio.setForeground(new Color(25, 110, 55));

                    campoLink.setText("");
                    campoLink.requestFocusInWindow();

                    rettangoloBianco.revalidate();
                    rettangoloBianco.repaint();
                }
            };

            btnInvia.addActionListener(gestoreInvio);
            campoLink.addActionListener(gestoreInvio);

            rigaInserimento.add(campoLink, BorderLayout.CENTER);
            rigaInserimento.add(btnInvia, BorderLayout.EAST);

            rettangoloBianco.add(titolo, BorderLayout.NORTH);
            rettangoloBianco.add(rigaInserimento, BorderLayout.CENTER);
            rettangoloBianco.add(statoSalvataggio, BorderLayout.SOUTH);

            sfondoEsterno.add(rettangoloBianco);
            frame.add(sfondoEsterno);
            frame.setVisible(true);
        });
    }
}