
import javax.swing.*;
import java.awt.*;

public class GameWindow extends JFrame {

    public GameWindow() {

        setTitle("Zegar codziennych czynności");
        setSize(900, 650);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel menu = new JPanel();
        menu.setLayout(new GridLayout(7, 1, 10, 10));
        menu.setBorder(BorderFactory.createEmptyBorder(30, 180, 30, 180));

        JLabel tytul = new JLabel("Zegar codziennych czynności", SwingConstants.CENTER);
        tytul.setFont(new Font("Arial", Font.BOLD, 24));

        JButton nowaGra = new JButton("Nowa gra");
        JButton ranking = new JButton("Ranking wyników");
        JButton ustawienia = new JButton("Ustawienia");
        JButton instrukcja = new JButton("Instrukcja");
        JButton wyjscie = new JButton("Wyjście");

        menu.add(tytul);
        menu.add(nowaGra);
        menu.add(ranking);
        menu.add(ustawienia);
        menu.add(instrukcja);
        menu.add(wyjscie);

        nowaGra.addActionListener(e -> {
            setContentPane(new GamePanel(this));
            revalidate();
            repaint();
        });
        instrukcja.addActionListener(e ->
                JOptionPane.showMessageDialog(this,
                        "Zaplanuj dzień i wykonaj obowiązki na czas."));

        wyjscie.addActionListener(e -> System.exit(0));

        add(menu);
        setVisible(true);
    }
}
