package util;

public final class KonsolRenk {
    public static final String RESET = "\u001B[0m";
    public static final String KIRMIZI = "\u001B[31m";
    public static final String YESIL = "\u001B[32m";
    public static final String SARI = "\u001B[33m";
    public static final String MAVI = "\u001B[34m";
    public static final String MOR = "\u001B[35m";
    public static final String CYAN = "\u001B[36m";
    public static final String KALIN = "\u001B[1m";

    private KonsolRenk(){}

    public static String basari(String metin) {
        return YESIL + KALIN + "[BAŞARILI] " + RESET + YESIL + metin + RESET;
    }

    public static String hata(String metin) {
        return KIRMIZI + KALIN + "[HATA] " + RESET + KIRMIZI + metin + RESET;
    }

    public static String uyari(String metin) {
        return SARI + KALIN + "[UYARI] " + RESET + SARI + metin + RESET;
    }

    public static String bilgi(String metin) {
        return CYAN + metin + RESET;
    }
}
