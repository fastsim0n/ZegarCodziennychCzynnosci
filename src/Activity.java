
public class Activity {

    String nazwa;
    int czas;
    int punkty;
    boolean obowiazkowa;
    boolean wykonana;

    public Activity(String nazwa, int czas, int punkty,
                    boolean obowiazkowa) {
        this.nazwa = nazwa;
        this.czas = czas;
        this.punkty = punkty;
        this.obowiazkowa = obowiazkowa;
        this.wykonana = false;
    }
}
