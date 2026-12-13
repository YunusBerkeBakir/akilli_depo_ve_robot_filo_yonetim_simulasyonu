package tr.edu.nyp.depo.model;

import java.util.Objects;

/**
 * Depodaki tüm robot türlerinin ortak özelliklerini ve temel davranışlarını
 * tanımlayan en üst soyut (abstract) sınıftır.
 */
public abstract class Robot {
    public static final int MAKS_BATARYA = 100;
    public static final int KRITIK_BATARYA_ESIGI = 20;

    private static int toplamRobotSayisi = 0;

    private final String robotId;
    private String modelAdi;
    private int bataryaSeviyesi;
    private RobotDurumu durum;
    private boolean aktifMi;

    /**
     * Tam parametreli robot yapıcısı.
     *
     * @param robotId         Benzersiz robot kimliği
     * @param modelAdi        Robot model adı
     * @param bataryaSeviyesi Başlangıç batarya yüzdesi (0-100)
     */
    public Robot(String robotId, String modelAdi, int bataryaSeviyesi) {
        if (robotId == null || robotId.trim().isEmpty()) {
            throw new IllegalArgumentException("Robot ID boş veya null olamaz.");
        }
        this.robotId = robotId.trim().toUpperCase();
        setModelAdi(modelAdi);
        setBataryaSeviyesi(bataryaSeviyesi);
        this.durum = RobotDurumu.BOSTA;
        this.aktifMi = true;
        toplamRobotSayisi++;
    }

    /**
     * Varsayılan tam batarya (%100) ile robot oluşturan aşırı yüklenmiş yapıcı.
     *
     * @param robotId  Benzersiz robot kimliği
     * @param modelAdi Robot model adı
     */
    public Robot(String robotId, String modelAdi) {
        this(robotId, modelAdi, MAKS_BATARYA);
    }

    /**
     * Her alt robot türünün kendine özgü ana görevini icra ettiği soyut metot.
     */
    public abstract void gorevYap();

    /**
     * Robotun sınıf türünü metinsel olarak döndüren soyut metot.
     *
     * @return Robot türü adı
     */
    public abstract String robotTipiGetir();

    /**
     * Batarya kritik seviyenin altına düştüğünde uyarı verir.
     * Güvenlik standardı gereği alt sınıflar tarafından değiştirilememesi için final yapılmıştır.
     */
    public final void bataryaKritikUyariVer() {
        if (this.bataryaSeviyesi <= KRITIK_BATARYA_ESIGI) {
            System.out.println("[KRİTİK BATARYA UYARISI] " + robotId + " batarya seviyesi %" + bataryaSeviyesi + "!");
        }
    }

    /**
     * Yalnızca alt sınıfların operasyon sırasında batarya tüketebilmesi için
     * protected erişim belirteciyle tanımlanmış yardımcı metottur.
     *
     * @param miktar Tüketilecek batarya yüzdesi
     */
    protected void enerjiTuket(int miktar) {
        if (miktar < 0) {
            return;
        }
        int yeniSeviye = Math.max(0, this.bataryaSeviyesi - miktar);
        this.bataryaSeviyesi = yeniSeviye;
        bataryaKritikUyariVer();
    }

    /**
     * Robotun temel durum raporunu döndürür. Alt sınıflar super.durumRaporuOlustur() ile genişletir.
     *
     * @return Durum raporu metni
     */
    public String durumRaporuOlustur() {
        String bataryaEtiketi = bataryaSeviyesi <= KRITIK_BATARYA_ESIGI ? "KRİTİK" : "NORMAL";
        return String.format("[%s] %s (%s) | Batarya: %%%d (%s) | Durum: %s",
                robotId, modelAdi, robotTipiGetir(), bataryaSeviyesi, bataryaEtiketi, durum.getAciklama());
    }

    public static int getToplamRobotSayisi() {
        return toplamRobotSayisi;
    }

    public String getRobotId() {
        return robotId;
    }

    public String getModelAdi() {
        return modelAdi;
    }

    public void setModelAdi(String modelAdi) {
        if (modelAdi == null || modelAdi.trim().isEmpty()) {
            throw new IllegalArgumentException("Model adı boş veya null olamaz.");
        }
        this.modelAdi = modelAdi.trim();
    }

    public int getBataryaSeviyesi() {
        return bataryaSeviyesi;
    }

    public void setBataryaSeviyesi(int bataryaSeviyesi) {
        if (bataryaSeviyesi < 0 || bataryaSeviyesi > MAKS_BATARYA) {
            throw new IllegalArgumentException("Batarya seviyesi 0 ile 100 arasında olmalıdır: " + bataryaSeviyesi);
        }
        this.bataryaSeviyesi = bataryaSeviyesi;
    }

    public RobotDurumu getDurum() {
        return durum;
    }

    public void setDurum(RobotDurumu durum) {
        if (durum == null) {
            throw new IllegalArgumentException("Robot durumu null olamaz.");
        }
        this.durum = durum;
    }

    public boolean isAktifMi() {
        return aktifMi;
    }

    public void setAktifMi(boolean aktifMi) {
        this.aktifMi = aktifMi;
    }

    @Override
    public String toString() {
        return durumRaporuOlustur();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Robot)) return false;
        Robot robot = (Robot) o;
        return Objects.equals(robotId, robot.robotId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(robotId);
    }
}
