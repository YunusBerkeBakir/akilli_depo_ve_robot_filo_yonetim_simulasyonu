package model;

/**
 * Depodaki robotların anlık operasyonel durumlarını temsil eden Enum yapısıdır.
 */
public enum RobotDurumu {
    BOSTA("Boşta / Göreve Hazır"),
    TASIMA_YAPIYOR("Taşıma Görevinde"),
    PAKETLEME_YAPIYOR("Paketleme İşleminde"),
    SARJDA("Şarj İstasyonunda"),
    ARIZALI("Bakım / Arıza Durumunda");

    private final String aciklama;

    RobotDurumu(String aciklama) {
        this.aciklama = aciklama;
    }

    public String getAciklama() {
        return aciklama;
    }
}
