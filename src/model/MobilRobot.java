package tr.edu.nyp.depo.model;

import tr.edu.nyp.depo.exception.RobotKapasiteException;

/**
 * 2B depo haritası üzerinde konum bilgisine sahip ve hareket kabiliyeti
 * bulunan robotlar için ara soyut (abstract) sınıftır (2. Seviye Kalıtım).
 */
public abstract class MobilRobot extends Robot {
    public static final int DEPO_SINIR = 10;

    private int konumX;
    private int konumY;
    private int hiz;
    private double toplamKatEdilenMesafe;

    /**
     * Tam parametreli MobilRobot yapıcısı.
     *
     * @param robotId         Robot kimliği
     * @param modelAdi        Model adı
     * @param bataryaSeviyesi Batarya yüzdesi
     * @param konumX          Başlangıç X koordinatı (0-9)
     * @param konumY          Başlangıç Y koordinatı (0-9)
     * @param hiz             Birim hareket hızı
     */
    public MobilRobot(String robotId, String modelAdi, int bataryaSeviyesi, int konumX, int konumY, int hiz) {
        super(robotId, modelAdi, bataryaSeviyesi);
        setKonumX(konumX);
        setKonumY(konumY);
        motorHiziniAyarla(hiz);
        this.toplamKatEdilenMesafe = 0.0;
    }

    /**
     * Varsayılan batarya ve hız ile konum belirterek MobilRobot oluşturan yapıcı.
     *
     * @param robotId  Robot kimliği
     * @param modelAdi Model adı
     * @param konumX   Başlangıç X koordinatı
     * @param konumY   Başlangıç Y koordinatı
     */
    public MobilRobot(String robotId, String modelAdi, int konumX, int konumY) {
        this(robotId, modelAdi, MAKS_BATARYA, konumX, konumY, 2);
    }

    /**
     * Mobil robotun taşıyabileceği maksimum yük kapasitesini döndüren soyut metot.
     *
     * @return Maksimum yük kapasitesi (kg)
     */
    public abstract double yukKapasitesiGetir();

    /**
     * Belirtilen hedef koordinata tahmini varış süresini (saniye) hesaplayan soyut metot.
     *
     * @param hedefX Hedef X koordinatı
     * @param hedefY Hedef Y koordinatı
     * @return Tahmini süre (saniye)
     */
    public abstract int tahminiSureHesapla(int hedefX, int hedefY);

    /**
     * Yalnızca alt sınıfların motor hızını güvenli aralıkta ayarlayabilmesi için
     * protected olarak tanımlanmış metottur.
     *
     * @param yeniHiz Yeni hız değeri (1-5)
     */
    protected void motorHiziniAyarla(int yeniHiz) {
        if (yeniHiz < 1 || yeniHiz > 5) {
            throw new RobotKapasiteException(getRobotId(), yeniHiz, "Motor hızı 1 ile 5 arasında olmalıdır.");
        }
        this.hiz = yeniHiz;
    }

    /**
     * Robotu depo giriş/park noktası olan (0, 0) koordinatına geri döndürür.
     */
    public void baslangicNoktasinaDon() {
        this.konumX = 0;
        this.konumY = 0;
        setDurum(RobotDurumu.BOSTA);
    }

    @Override
    public String durumRaporuOlustur() {
        return super.durumRaporuOlustur() + String.format(" | Konum: (%d,%d) | Hız: %d br/sn", konumX, konumY, hiz);
    }

    public int getKonumX() {
        return konumX;
    }

    public void setKonumX(int konumX) {
        if (konumX < 0 || konumX >= DEPO_SINIR) {
            throw new RobotKapasiteException(getRobotId(), konumX, "X koordinatı 0-" + (DEPO_SINIR - 1) + " dışında olamaz.");
        }
        this.konumX = konumX;
    }

    public int getKonumY() {
        return konumY;
    }

    public void setKonumY(int konumY) {
        if (konumY < 0 || konumY >= DEPO_SINIR) {
            throw new RobotKapasiteException(getRobotId(), konumY, "Y koordinatı 0-" + (DEPO_SINIR - 1) + " dışında olamaz.");
        }
        this.konumY = konumY;
    }

    public int getHiz() {
        return hiz;
    }

    public double getToplamKatEdilenMesafe() {
        return toplamKatEdilenMesafe;
    }

    protected void mesafeEkle(double mesafe) {
        if (mesafe > 0) {
            this.toplamKatEdilenMesafe += mesafe;
        }
    }
}
