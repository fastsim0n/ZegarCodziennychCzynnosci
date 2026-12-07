
import javax.swing.*;
import java.awt.*;

public class ClockPanel extends JPanel {

    private int czas = 7 * 60;

    public ClockPanel() {
        setPreferredSize(new Dimension(180, 180));
    }

    public void ustawCzas(int czas) {
        this.czas = czas;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        Graphics2D g2 = (Graphics2D) g;

        g2.setRenderingHint(
                RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON);

        int x = getWidth() / 2;
        int y = getHeight() / 2;
        int r = Math.min(x, y) - 10;

        // Tarcza zegara
        g2.setColor(Color.WHITE);
        g2.fillOval(x - r, y - r, 2 * r, 2 * r);

        g2.setColor(Color.BLACK);
        g2.drawOval(x - r, y - r, 2 * r, 2 * r);

        // Cyfry na tarczy
        for (int i = 1; i <= 12; i++) {
            double kat = i * Math.PI / 6;

            int px = x + (int) ((r - 15) * Math.sin(kat));
            int py = y - (int) ((r - 15) * Math.cos(kat));

            String liczba = String.valueOf(i);

            g2.drawString(liczba,
                    px - g2.getFontMetrics().stringWidth(liczba) / 2,
                    py + 4);
        }

        // Obliczanie położenia wskazówek
        double minutowa = (czas % 60) * Math.PI / 30;
        double godzinowa = (czas % 720) * Math.PI / 360;

        // Wskazówka godzinowa
        g2.setStroke(new BasicStroke(4));
        g2.drawLine(x, y,
                x + (int) (r * 0.5 * Math.sin(godzinowa)),
                y - (int) (r * 0.5 * Math.cos(godzinowa)));

        // Wskazówka minutowa
        g2.setColor(Color.BLUE);
        g2.setStroke(new BasicStroke(2));
        g2.drawLine(x, y,
                x + (int) (r * 0.75 * Math.sin(minutowa)),
                y - (int) (r * 0.75 * Math.cos(minutowa)));

        g2.setColor(Color.BLACK);
        g2.fillOval(x - 4, y - 4, 8, 8);
    }
}
