import java.util.concurrent.ThreadLocalRandom;

public class GameLogic {

    int czas = 7 * 60;
    int punkty = 0;
    int termin = 8 * 60;
    int dojazd = 10;

    final Activity pakowaniePlecaka = new Activity("Spakuj plecak", 10, 10, true);

    Activity[] czynnosci = {
            new Activity(losuj("Zjedz śniadanie", "Przygotuj drugie śniadanie", "Wyprowadź psa"), 20, 10, true),
            pakowaniePlecaka,
            new Activity(losuj("Umyj zęby", "Pościel łóżko", "Napełnij bidon"), 5, 10, true),
            new Activity(losuj("Obejrzyj bajkę", "Zagraj na konsoli", "Poczytaj komiks"), 25, -5, false)
    };

    private static String losuj(String... nazwy) {
        return nazwy[ThreadLocalRandom.current().nextInt(nazwy.length)];
    }

    public String wykonajCzynnosc(int numer) {

        Activity a = czynnosci[numer];

        if (a.wykonana) {
            return "Ta czynność została już wykonana.";
        }

        czas = czas + a.czas;
        a.wykonana = true;

        int zdobytePunkty = a.punkty;

        // Pełne punkty za obowiązek przysługują, gdy zostaje czas na dojście na przystanek.
        if (a.obowiazkowa && czas + dojazd > termin) {
            zdobytePunkty = 2;
        }

        punkty = punkty + zdobytePunkty;

        return a.nazwa + " | Punkty: " + zdobytePunkty;
    }

    public String pobierzGodzine() {
        return String.format("%02d:%02d",
                czas / 60, czas % 60);
    }

    public String zakonczEtap() {

        for (Activity a : czynnosci) {
            if (a.obowiazkowa && !a.wykonana) {
                punkty = punkty - 10;
            }
        }

        czas = czas + dojazd;

        if (czas <= termin) {
            punkty = punkty + 10;
            return "Zdążyłeś na autobus!";
        } else {
            punkty = punkty - 10;
            return "Spóźniłeś się na autobus!";
        }
    }
}
