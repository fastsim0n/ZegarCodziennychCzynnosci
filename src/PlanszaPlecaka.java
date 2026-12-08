import java.awt.*;
import java.awt.event.*;
import javax.swing.*;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

class PlanszaPlecaka extends JPanel {
    private static final List<String> SZKOLNE = Arrays.asList(
            "Zeszyt", "Piórnik", "Podręcznik", "Linijka", "Kredki", "Długopis", "Blok rysunkowy", "Ekierka");
    private static final List<String> DOMOWE = Arrays.asList(
            "Pilot do TV", "Poduszka", "Patelnia", "Wałek do ciasta", "Budzik", "Suszarka do włosów");
    private final String[] nazwy = new String[5];
    private final boolean[] spakowane = new boolean[nazwy.length];
    private final Rectangle biurko = new Rectangle(8, 24, 190, 262);
    private final Rectangle plecak = new Rectangle(232, 24, 190, 262);
    private int trzymany = -1;
    private Point przesuniecie, pozycja;

    PlanszaPlecaka() {
        List<String> szkolne = new ArrayList<>(SZKOLNE);
        List<String> domowe = new ArrayList<>(DOMOWE);
        Collections.shuffle(szkolne);
        Collections.shuffle(domowe);
        List<String> przedmioty = new ArrayList<>(szkolne.subList(0, 3));
        przedmioty.addAll(domowe.subList(0, 2));
        // Mieszamy oba zestawy, żeby pozycja na biurku nie podpowiadała rozwiązania.
        Collections.shuffle(przedmioty);
        przedmioty.toArray(nazwy);

        setPreferredSize(new Dimension(432, 296));
        setBackground(Color.WHITE);
        MouseAdapter mysz = new MouseAdapter() {
            public void mousePressed(MouseEvent e) {
                if (!SwingUtilities.isLeftMouseButton(e)) return;
                for (int i = 0; i < nazwy.length; i++) {
                    Rectangle karta = miejsce(i);
                    if (karta.contains(e.getPoint())) {
                        trzymany = i;
                        pozycja = karta.getLocation();
                        // Karta ma zostać pod kursorem w miejscu, za które gracz ją złapał.
                        przesuniecie = new Point(e.getX() - karta.x, e.getY() - karta.y);
                        setCursor(Cursor.getPredefinedCursor(Cursor.MOVE_CURSOR));
                        break;
                    }
                }
            }
            public void mouseDragged(MouseEvent e) {
                if (trzymany < 0) return;
                pozycja = new Point(e.getX() - przesuniecie.x, e.getY() - przesuniecie.y);
                repaint();
            }
            public void mouseReleased(MouseEvent e) {
                if (trzymany < 0) return;
                // Po upuszczeniu poza obiema strefami karta wraca na swoje miejsce.
                if (plecak.contains(e.getPoint())) spakowane[trzymany] = true;
                if (biurko.contains(e.getPoint())) spakowane[trzymany] = false;
                trzymany = -1;
                setCursor(Cursor.getDefaultCursor());
                repaint();
            }
        };
        addMouseListener(mysz);
        addMouseMotionListener(mysz);
    }

    boolean poprawnieSpakowany() {
        for (int i = 0; i < nazwy.length; i++) {
            if (spakowane[i] != SZKOLNE.contains(nazwy[i])) return false;
        }
        return true;
    }

    private Rectangle miejsce(int i) {
        int wiersz = 0;
        for (int j = 0; j < i; j++) if (spakowane[j] == spakowane[i]) wiersz++;
        return new Rectangle((spakowane[i] ? plecak.x : biurko.x) + 15,
                72 + 40 * wiersz, 160, 33);
    }

    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D r = (Graphics2D) g.create();
        r.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        r.setColor(new Color(238, 222, 196));
        r.fillRoundRect(biurko.x, biurko.y, biurko.width, biurko.height, 14, 14);
        r.setColor(new Color(38, 93, 112));
        r.setStroke(new BasicStroke(5));
        r.drawRoundRect(302, 7, 48, 34, 20, 20);
        r.fillRoundRect(plecak.x, plecak.y, plecak.width, plecak.height, 44, 44);
        r.setColor(Color.DARK_GRAY);
        r.drawString("BIURKO", 27, 55);
        r.setColor(Color.WHITE);
        r.drawString("PLECAK", 251, 55);
        for (int i = 0; i < nazwy.length; i++)
            if (i != trzymany) rysujKarte(r, i, miejsce(i).getLocation());
        if (trzymany >= 0) rysujKarte(r, trzymany, pozycja);
        r.dispose();
    }

    private void rysujKarte(Graphics2D r, int i, Point p) {
        r.setColor(Color.WHITE);
        r.fillRoundRect(p.x, p.y, 160, 33, 12, 12);
        r.setColor(new Color(34, 58, 68));
        r.drawString(nazwy[i], p.x + 14, p.y + 22);
    }
}
