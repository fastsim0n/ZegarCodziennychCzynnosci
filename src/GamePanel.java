
import javax.swing.*;
import java.awt.*;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class GamePanel extends JPanel {

    final GameLogic gra;

    JLabel godzina;
    JLabel punkty;
    JLabel komunikat;
    JLabel pozostalyCzas;

    JTextArea osCzasu = new JTextArea();

    ClockPanel zegarAnalogowy = new ClockPanel();

    public GamePanel(GameWindow okno) {
        this(okno, new GameLogic(), "");
    }

    private GamePanel(GameWindow okno, GameLogic gra, String historia) {
        this.gra = gra;
        osCzasu.setText(historia + gra.pobierzGodzine() + (gra.popoludnie ? " | Powrót ze szkoły\n" : " | Pobudka\n"));

        setLayout(new BorderLayout(15, 15));
        setBorder(BorderFactory.createEmptyBorder(
                20, 30, 20, 30));

        JLabel tytul = new JLabel(
                gra.popoludnie ? "Etap 2 - Popołudnie" : "Etap 1 - Poranek",
                SwingConstants.CENTER);

        tytul.setFont(new Font("Arial", Font.BOLD, 24));
        add(tytul, BorderLayout.NORTH);

        // Zegar i informacje
        JPanel zegar = new JPanel(new BorderLayout());

        zegar.add(zegarAnalogowy, BorderLayout.CENTER);

        JPanel informacje = new JPanel(new GridLayout(5, 1));

        godzina = new JLabel("", SwingConstants.CENTER);
        godzina.setFont(new Font("Arial", Font.BOLD, 32));

        punkty = new JLabel("",
                SwingConstants.CENTER);

        pozostalyCzas = new JLabel("",
                SwingConstants.CENTER);

        informacje.add(godzina);
        informacje.add(new JLabel((gra.popoludnie ? "Trening: " : "Autobus: ") + String.format("%02d:%02d", gra.termin / 60, gra.termin % 60),
                SwingConstants.CENTER));
        informacje.add(new JLabel("Dojście: " + gra.dojazd + " min",
                SwingConstants.CENTER));
        informacje.add(pozostalyCzas);
        informacje.add(punkty);

        zegar.add(informacje, BorderLayout.SOUTH);
        add(zegar, BorderLayout.WEST);

        // Przyciski czynności
        // Formę zapisu losujemy raz na cały etap.
        List<ZapisCzasu> zapisy = Arrays.asList(ZapisCzasu.values());
        Collections.shuffle(zapisy);
        JPanel zadania = new JPanel(
                new GridLayout(6, 1, 10, 10));

        for (int i = 0; i < gra.czynnosci.length; i++) {

            final int numer = i;
            Activity a = gra.czynnosci[i];

            ZapisCzasu zapis = zapisy.get(i % zapisy.size());
            JButton przycisk = new JButton((a.obowiazkowa ? "" : "Odpoczynek: ") + a.nazwa + " - " + zapis.opis(a.czas));

            przycisk.addActionListener(e -> {
                // Anulowanie pakowania pozwala wrócić do poranka bez utraty czasu.
                if (a == gra.pakowaniePlecaka && !spakujPlecak()) {
                    return;
                }

                String poczatek = gra.pobierzGodzine();

                komunikat.setText(
                        gra.wykonajCzynnosc(numer));

                osCzasu.append(poczatek + " - "
                        + gra.pobierzGodzine()
                        + " | " + a.nazwa + "\n");

                przycisk.setEnabled(false);
                aktualizuj();
            });

            zadania.add(przycisk);
        }

        // Zakończenie etapu
        JButton wyjscie = new JButton(gra.popoludnie ? "Idź na trening" : "Idź na autobus");

        wyjscie.addActionListener(e -> {

            String poczatek = gra.pobierzGodzine();
            String wynik = gra.zakonczEtap();

            osCzasu.append(poczatek + " - "
                    + gra.pobierzGodzine()
                    + (gra.popoludnie ? " | Dojście na trening\n" : " | Dojście na przystanek\n"));

            aktualizuj();
            komunikat.setText(wynik);

            JOptionPane.showMessageDialog(this,
                    wynik + "\nGodzina: " +
                            gra.pobierzGodzine() +
                            (gra.popoludnie ? "\nŁączny wynik: " : "\nWynik poranka: ") + gra.punkty);

            if (gra.popoludnie) {
                okno.dispose();
                new GameWindow();
            } else {
                gra.rozpocznijPopoludnie();
                okno.setContentPane(new GamePanel(okno, gra, osCzasu.getText() + "\n"));
                okno.revalidate();
                okno.repaint();
            }
        });

        zadania.add(wyjscie);

        JButton powrot = new JButton("Wróć do menu");

        powrot.addActionListener(e -> {
            okno.dispose();
            new GameWindow();
        });

        zadania.add(powrot);
        add(zadania, BorderLayout.CENTER);

        // Oś czasu
        JPanel dol = new JPanel(new BorderLayout(5, 5));

        osCzasu.setEditable(false);
        osCzasu.setRows(5);
        osCzasu.setFont(new Font("Arial", Font.PLAIN, 13));

        JScrollPane przewijanie = new JScrollPane(osCzasu);

        przewijanie.setBorder(
                BorderFactory.createTitledBorder("Oś czasu"));

        dol.add(przewijanie, BorderLayout.CENTER);

        komunikat = new JLabel("Wybierz pierwszą czynność.");
        dol.add(komunikat, BorderLayout.SOUTH);

        add(dol, BorderLayout.SOUTH);
        aktualizuj();
    }

    private final PlanszaPlecaka plansza = new PlanszaPlecaka();

    private boolean spakujPlecak() {

        JLabel opis = new JLabel("Przeciągnij do plecaka trzy rzeczy potrzebne na lekcję.");
        JPanel panel = new JPanel(new BorderLayout(0, 8));
        panel.add(opis, BorderLayout.NORTH);
        panel.add(plansza);
        Object[] opcje = {"Sprawdź", "Anuluj"};
        while (JOptionPane.showOptionDialog(this, panel, "Spakuj plecak",
                JOptionPane.DEFAULT_OPTION, JOptionPane.PLAIN_MESSAGE,
                null, opcje, opcje[0]) == 0) {
            if (plansza.poprawnieSpakowany()) return true;
            opis.setText("Popraw zawartość. Zbędne rzeczy przeciągnij na biurko.");
        }
        return false;
    }

    private void aktualizuj() {
        godzina.setText(gra.pobierzGodzine());
        punkty.setText("Punkty: " + gra.punkty);

        zegarAnalogowy.ustawCzas(gra.czas);

        int pozostalo = gra.termin - gra.dojazd - gra.czas;

        if (pozostalo >= 0) {
            pozostalyCzas.setText(
                    "Czas do wyjścia: " + pozostalo + " min");
        } else {
            pozostalyCzas.setText(
                    "Spóźnienie: " + (-pozostalo) + " min");
        }
    }
}
