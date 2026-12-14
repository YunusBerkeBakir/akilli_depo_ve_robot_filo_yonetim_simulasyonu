package model;

/**
 * Batarya ile çalışan ve şarj istasyonunda enerji doldurabilen
 * robotların uygulaması gereken arayüzdür (Interface).
 */
public interface SarjEdilebilir {

    /**
     * Robotun bataryasını belirtilen yüzde kadar doldurur.
     *
     * @param miktar Eklenecek batarya yüzdesi
     */
    void sarjEt(int miktar);

    /**
     * Robotun güncel batarya seviyesini yüzde olarak döndürür.
     *
     * @return Batarya yüzdesi (0-100)
     */
    int bataryaOlcu();

    /**
     * Batarya durumunu metinsel olarak raporlar.
     *
     * @return Batarya durum özeti
     */
    String sarjDurumuGetir();
}
