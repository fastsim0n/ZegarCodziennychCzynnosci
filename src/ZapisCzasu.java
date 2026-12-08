enum ZapisCzasu {
    CYFRY, SLOWA, ZAGADKA, RZYMSKI;

    String opis(int minuty) {
        String zwykly = minuty + " min";
        switch (this) {
            case SLOWA:
                switch (minuty) {
                    case 5: return "pięć minut";
                    case 10: return "dziesięć minut";
                    case 20: return "dwadzieścia minut";
                    case 25: return "dwadzieścia pięć minut";
                    default: return zwykly;
                }
            case ZAGADKA:
                switch (minuty) {
                    case 5: return "jedna trzecia kwadransa";
                    case 10: return "kwadrans bez pięciu minut";
                    case 20: return "jedna trzecia godziny";
                    case 25: return "pół godziny bez pięciu minut";
                    default: return zwykly;
                }
            case RZYMSKI:
                switch (minuty) {
                    case 5: return "V min (zapis rzymski)";
                    case 10: return "X min (zapis rzymski)";
                    case 20: return "XX min (zapis rzymski)";
                    case 25: return "XXV min (zapis rzymski)";
                    default: return zwykly;
                }
            default:
                return zwykly;
        }
    }
}
