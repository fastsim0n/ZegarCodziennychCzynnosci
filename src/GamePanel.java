
import javax.swing.*;
import java.awt.*;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class GamePanel extends JPanel {

    GameLogic gra = new GameLogic();

    JLabel godzina;
    JLabel punkty;
    JLabel komunikat;
    JLabel pozostalyCzas;

    JTextArea osCzasu = new JTextArea();

    ClockPanel zegarAnalogowy = new ClockPanel();

    public GamePanel(GameWindow okno) {

        setLayout(new BorderLayout(15, 15));
        setBorder(BorderFactory.createEmptyBorder(
                20, 30, 20, 30));

        JLabel tytul = new JLabel(
                "Etap 1 - Poranek",
                SwingConstants.CENTER);

        tytul.setFont(new Font("Arial", Font.BOLD, 24));
        add(tytul, BorderLayout.NORTH);

        // Zegar i informacje
        JPanel zegar = new JPanel(new BorderLayout());

        zegar.add(zegarAnalogowy, BorderLayout.CENTER);

        JPanel informacje = new JPanel(new GridLayout(5, 1));

        godzina = new JLabel("07:00", SwingConstants.CENTER);
        godzina.setFont(new Font("Arial", Font.BOLD, 32));

        punkty = new JLabel("Punkty: 0",
                SwingConstants.CENTER);

        pozostalyCzas = new JLabel("Czas do wyjścia: 50 min",
                SwingConstants.CENTER);

        informacje.add(godzina);
        informacje.add(new JLabel("Autobus: 08:00",
                SwingConstants.CENTER));
        informacje.add(new JLabel("Dojście: 10 minut",
                SwingConstants.CENTER));
        informacje.add(pozostalyCzas);
        informacje.add(punkty);

        zegar.add(informacje, BorderLayout.SOUTH);
        add(zegar, BorderLayout.WEST);

        // Przyciski czynności
        // Formę zapisu losujemy raz na cały poranek.
        List<ZapisCzasu> zapisy = Arrays.asList(ZapisCzasu.values());
        Collections.shuffle(zapisy);
        JPanel zadania = new JPanel(
                new GridLayout(6, 1, 10, 10));

        for (int i = 0; i < gra.czynnosci.length; i++) {

            final int numer = i;
            Activity a = gra.czynnosci[i];

            ZapisCzasu zapis = zapisy.get(i % zapisy.size());
            JButton przycisk = new JButton(a.nazwa + " - " + zapis.opis(a.czas));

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
        JButton autobus = new JButton("Idź na autobus");

        autobus.addActionListener(e -> {

            String poczatek = gra.pobierzGodzine();
            String wynik = gra.zakonczEtap();

            osCzasu.append(poczatek + " - "
                    + gra.pobierzGodzine()
                    + " | Dojście na przystanek\n");

            aktualizuj();
            komunikat.setText(wynik);

            JOptionPane.showMessageDialog(this,
                    wynik + "\nGodzina: " +
                            gra.pobierzGodzine() +
                            "\nWynik: " + gra.punkty);

            okno.dispose();
            new GameWindow();
        });

        zadania.add(autobus);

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

        // Przy autobusie o 08:00 i 10 minutach drogi trzeba wyjść do 07:50.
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
