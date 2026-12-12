package tr.edu.nyp.depo.model;

import tr.edu.nyp.depo.exception.StokYetersizException;

/**
 * Garanti süresi ve hassas/kırılgan taşıma bilgisi içeren elektronik ürünleri temsil eder.
 */
public class ElektronikUrun extends Urun {
    private int garantiAy;
    private boolean kirilganMi;
    private int voltaj;

    /**
     * Tam parametreli ElektronikUrun yapıcısı.
     */
    public ElektronikUrun(String urunKodu, String ad, double fiyat, int stokMiktari,
                          float agirlikKg, char rafBlokHarfi, byte rafKatNo, int rafX, int rafY,
                          int garantiAy, boolean kirilganMi, int voltaj) throws StokYetersizException {
        super(urunKodu, ad, fiyat, stokMiktari, agirlikKg, rafBlokHarfi, rafKatNo, rafX, rafY);
        setGarantiAy(garantiAy);
        this.kirilganMi = kirilganMi;
        this.voltaj = voltaj;
    }

    /**
     * Varsayılan 24 ay garanti ve 220V ile ElektronikUrun oluşturan aşırı yüklenmiş yapıcı.
     */
    public ElektronikUrun(String urunKodu, String ad, double fiyat, int stokMiktari,
                          float agirlikKg, boolean kirilganMi) throws StokYetersizException {
        this(urunKodu, ad, fiyat, stokMiktari, agirlikKg, 'E', (byte) 2, 5, 4,
                24, kirilganMi, 220);
    }

    @Override
    public String kategoriGetir() {
        return "ELEKTRONIK";
    }

    @Override
    public boolean ozelKosulGerekliMi() {
        return kirilganMi;
    }

    public int getGarantiAy() {
        return garantiAy;
    }

    public void setGarantiAy(int garantiAy) {
        if (garantiAy < 0 || garantiAy > 120) {
            throw new IllegalArgumentException("Garanti süresi 0 ile 120 ay arasında olmalıdır.");
        }
        this.garantiAy = garantiAy;
    }

    public boolean isKirilganMi() {
        return kirilganMi;
    }

    public void setKirilganMi(boolean kirilganMi) {
        this.kirilganMi = kirilganMi;
    }

    public int getVoltaj() {
        return voltaj;
    }

    public void setVoltaj(int voltaj) {
        this.voltaj = voltaj;
    }

    @Override
    public String toString() {
        return super.toString() + String.format(" | Garanti: %d Ay | Kırılgan: %s | %dV",
                garantiAy, kirilganMi ? "EVET (Hassas)" : "HAYIR", voltaj);
    }
}
