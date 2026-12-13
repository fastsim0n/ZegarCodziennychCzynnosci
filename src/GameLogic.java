import java.util.concurrent.ThreadLocalRandom;

public class GameLogic {

    int punkty = 0;
    int czas = losujPoczatekEtapu(7);
    int termin = 8 * 60;
    int dojazd = 10;

    boolean popoludnie;

    final Activity pakowaniePlecaka = new Activity("Spakuj plecak", 10, 10, true);

    Activity[] czynnosci = {
            new Activity(losuj("Zjedz śniadanie", "Przygotuj drugie śniadanie", "Wyprowadź psa"), 20, 10, true),
            pakowaniePlecaka,
            new Activity(losuj("Umyj zęby", "Pościel łóżko", "Napełnij bidon"), 5, 10, true),
            new Activity(losuj("Obejrzyj bajkę", "Zagraj na konsoli", "Poczytaj komiks"), 25, 0, false)
    };

    void rozpocznijPopoludnie() {
        popoludnie = true;
        czas = losujPoczatekEtapu(15);
        termin = 16 * 60;
        dojazd = 15;
        czynnosci = new Activity[] {
                new Activity(losuj("Zjedz obiad", "Odrób zadanie z matematyki", "Przygotuj prezentację do szkoły"), 20, 10, true),
                new Activity(losuj("Przygotuj strój sportowy", "Znajdź buty na trening", "Przygotuj przekąskę na trening"), 10, 10, true),
                new Activity(losuj("Nalej wody do bidonu", "Schowaj klucze do torby", "Sprawdź trasę na trening"), 5, 10, true),
                new Activity(losuj("Włącz grę na telefonie", "Obejrzyj odcinek serialu", "Przejrzyj filmiki"), 25, 0, false)
        };
    }

    private static int losujPoczatekEtapu(int godzina) {
        int zapas = ThreadLocalRandom.current().nextBoolean() ? 15 : 0;
        return godzina * 60 - zapas;
    }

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

        // Pełne punkty za obowiązek przysługują, gdy zostaje czas na dotarcie na miejsce.
        if (a.obowiazkowa && czas + dojazd > termin) {
            zdobytePunkty = 2;
        }

        punkty = punkty + zdobytePunkty;

        if (!a.obowiazkowa) return a.nazwa + " | Czas na odpoczynek.";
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
            return popoludnie ? "Zdążyłeś na trening!" : "Zdążyłeś na autobus!";
        } else {
            punkty = punkty - 10;
            return popoludnie ? "Spóźniłeś się na trening!" : "Spóźniłeś się na autobus!";
        }
    }
}
