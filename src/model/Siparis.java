package model;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Müşteri veya sistem tarafından oluşturulan ürün toplama siparişini temsil eder.
 */
public class Siparis {
    private static long siparisSayaci = 1000L;

    private final String siparisNo;
    private String urunKodu;
    private int adet;
    private LocalDateTime olusturmaZamani;
    private LocalDate tahminiTeslimTarihi;
    private SiparisDurumu durum;
    private String atananRobotId;

    /**
     * Yeni bir sipariş nesnesi oluşturur ve otomatik sipariş numarası atar.
     *
     * @param urunKodu Talep edilen ürünün kodu
     * @param adet     Talep edilen miktar
     */
    public Siparis(String urunKodu, int adet) {
        if (urunKodu == null || urunKodu.trim().isEmpty()) {
            throw new IllegalArgumentException("Sipariş ürün kodu boş olamaz.");
        }
        if (adet <= 0) {
            throw new IllegalArgumentException("Sipariş adedi en az 1 olmalıdır.");
        }
        this.siparisNo = "SIP-" + (++siparisSayaci);
        this.urunKodu = urunKodu.trim().toUpperCase();
        this.adet = adet;
        this.olusturmaZamani = LocalDateTime.now();
        this.tahminiTeslimTarihi = LocalDate.now().plusDays(2);
        this.durum = SiparisDurumu.BEKLEMEDE;
        this.atananRobotId = "ATANMADI";
    }

    public String getSiparisNo() {
        return siparisNo;
    }

    public String getUrunKodu() {
        return urunKodu;
    }

    public int getAdet() {
        return adet;
    }

    public LocalDateTime getOlusturmaZamani() {
        return olusturmaZamani;
    }

    public LocalDate getTahminiTeslimTarihi() {
        return tahminiTeslimTarihi;
    }

    public SiparisDurumu getDurum() {
        return durum;
    }

    public void setDurum(SiparisDurumu durum) {
        this.durum = durum;
    }

    public String getAtananRobotId() {
        return atananRobotId;
    }

    public void setAtananRobotId(String atananRobotId) {
        this.atananRobotId = atananRobotId;
    }

    @Override
    public String toString() {
        DateTimeFormatter zamanFmt = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm:ss");
        DateTimeFormatter tarihFmt = DateTimeFormatter.ofPattern("dd.MM.yyyy");
        return String.format("[%s] Ürün: %s x%d | Robot: %s | Durum: %s | Oluşturma: %s | Tahmini Teslim: %s",
                siparisNo, urunKodu, adet, atananRobotId, durum.getAciklama(),
                olusturmaZamani.format(zamanFmt), tahminiTeslimTarihi.format(tarihFmt));
    }
}
