package model;

/**
 * Depo siparişlerinin yaşam döngüsü aşamalarını tanımlayan Enum yapısıdır.
 */
public enum SiparisDurumu {
    BEKLEMEDE("Beklemede"),
    ROBOT_ATANDI("Robot Atandı"),
    TASINIYOR("Raftan Paketleme Alanına Taşınıyor"),
    PAKETLENIYOR("Paketleme İstasyonunda"),
    TAMAMLANDI("Tamamlandı"),
    IPTAL("İptal Edildi");

    private final String aciklama;

    SiparisDurumu(String aciklama) {
        this.aciklama = aciklama;
    }

    public String getAciklama() {
        return aciklama;
    }
}
