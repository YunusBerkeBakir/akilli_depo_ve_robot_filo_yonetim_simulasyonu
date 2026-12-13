package tr.edu.nyp.depo.model;

import tr.edu.nyp.depo.exception.RobotKapasiteException;
import tr.edu.nyp.depo.util.MesafeHesaplayici;

/**
 * Ürünleri raflardan alıp paketleme alanına taşıyan otonom mobil robottur.
 * 3. seviye kalıtım sınıfıdır ve hem SarjEdilebilir hem HareketEdebilir arayüzlerini uygular.
 */
public class TasimaRobotu extends MobilRobot implements SarjEdilebilir, HareketEdebilir {
    public static final double MAKS_TASIMA_KAPASITESI = 500.0;

    private double tasimaKapasitesi;
    private double mevcutYuk;
    private String aktifSiparisNo;
    private int tamamlananTasimaSayisi;

    /**
     * Tam parametreli TasimaRobotu yapıcısı.
     *
     * @param robotId          Robot kimliği
     * @param modelAdi         Model adı
     * @param bataryaSeviyesi  Başlangıç batarya yüzdesi
     * @param konumX           Başlangıç X koordinatı
     * @param konumY           Başlangıç Y koordinatı
     * @param hiz              Hareket hızı
     * @param tasimaKapasitesi Maksimum yük kapasitesi (kg)
     */
    public TasimaRobotu(String robotId, String modelAdi, int bataryaSeviyesi,
                        int konumX, int konumY, int hiz, double tasimaKapasitesi) {
        super(robotId, modelAdi, bataryaSeviyesi, konumX, konumY, hiz);
        setTasimaKapasitesi(tasimaKapasitesi);
        this.mevcutYuk = 0.0;
        this.aktifSiparisNo = "YOK";
        this.tamamlananTasimaSayisi = 0;
    }

    /**
     * Standart başlangıç konumu (0, 0) ve tam batarya ile taşıma robotu oluşturan aşırı yüklenmiş yapıcı.
     *
     * @param robotId          Robot kimliği
     * @param modelAdi         Model adı
     * @param tasimaKapasitesi Maksimum yük kapasitesi (kg)
     */
    public TasimaRobotu(String robotId, String modelAdi, double tasimaKapasitesi) {
        this(robotId, modelAdi, MAKS_BATARYA, 0, 0, 2, tasimaKapasitesi);
    }

    @Override
    public void gorevYap() {
        setDurum(RobotDurumu.TASIMA_YAPIYOR);
        System.out.println("-> " + getRobotId() + " taşıma görevini icra ediyor (Aktif Sipariş: " + aktifSiparisNo + ").");
        enerjiTuket(5);
        tamamlananTasimaSayisi++;
        setDurum(RobotDurumu.BOSTA);
    }

    @Override
    public String robotTipiGetir() {
        return "Taşıma Robotu (AGV)";
    }

    @Override
    public double yukKapasitesiGetir() {
        return tasimaKapasitesi;
    }

    @Override
    public int tahminiSureHesapla(int hedefX, int hedefY) {
        int mesafe = MesafeHesaplayici.manhattanMesafesiHesapla(getKonumX(), getKonumY(), hedefX, hedefY);
        int hizDegeri = getHiz() > 0 ? getHiz() : 1;
        return (int) Math.ceil((double) mesafe / hizDegeri);
    }

    @Override
    public void hedefeGit(int hedefX, int hedefY) {
        int mesafe = MesafeHesaplayici.manhattanMesafesiHesapla(getKonumX(), getKonumY(), hedefX, hedefY);
        setDurum(RobotDurumu.TASIMA_YAPIYOR);
        konumuGuncelle(hedefX, hedefY);
        mesafeEkle(mesafe);
        int harcananEnerji = Math.max(1, mesafe / 2);
        enerjiTuket(harcananEnerji);
    }

    /**
     * Koordinat dizisi alarak hedefe yönlendirme yapan aşırı yüklenmiş (overloaded) metot.
     *
     * @param koordinat 2 elemanlı [x, y] koordinat dizisi
     */
    public void hedefeGit(int[] koordinat) {
        if (koordinat == null || koordinat.length < 2) {
            throw new IllegalArgumentException("Geçersiz koordinat dizisi.");
        }
        hedefeGit(koordinat[0], koordinat[1]);
    }

    @Override
    public void konumuGuncelle(int yeniX, int yeniY) {
        setKonumX(yeniX);
        setKonumY(yeniY);
    }

    @Override
    public void dur() {
        setDurum(RobotDurumu.BOSTA);
    }

    @Override
    public void sarjEt(int miktar) {
        if (miktar <= 0) {
            throw new IllegalArgumentException("Şarj miktarı pozitif olmalıdır.");
        }
        setDurum(RobotDurumu.SARJDA);
        int yeniSeviye = Math.min(MAKS_BATARYA, getBataryaSeviyesi() + miktar);
        setBataryaSeviyesi(yeniSeviye);
        if (yeniSeviye == MAKS_BATARYA) {
            setDurum(RobotDurumu.BOSTA);
        }
    }

    /**
     * Robotun bataryasını %100 seviyesine kadar tam şarj eden aşırı yüklenmiş metot.
     */
    public void sarjEt() {
        sarjEt(MAKS_BATARYA - getBataryaSeviyesi() > 0 ? MAKS_BATARYA - getBataryaSeviyesi() : 1);
        setDurum(RobotDurumu.BOSTA);
    }

    @Override
    public int bataryaOlcu() {
        return getBataryaSeviyesi();
    }

    @Override
    public String sarjDurumuGetir() {
        return getRobotId() + " Batarya: %" + getBataryaSeviyesi() + " [" + getDurum().getAciklama() + "]";
    }

    @Override
    public String durumRaporuOlustur() {
        return super.durumRaporuOlustur() + String.format(" | Kapasite: %.1f kg | Tamamlanan: %d",
                tasimaKapasitesi, tamamlananTasimaSayisi);
    }

    public double getTasimaKapasitesi() {
        return tasimaKapasitesi;
    }

    public void setTasimaKapasitesi(double tasimaKapasitesi) {
        if (tasimaKapasitesi <= 0 || tasimaKapasitesi > MAKS_TASIMA_KAPASITESI) {
            throw new RobotKapasiteException(getRobotId(), tasimaKapasitesi,
                    "Taşıma kapasitesi 0 ile " + MAKS_TASIMA_KAPASITESI + " kg arasında olmalıdır.");
        }
        this.tasimaKapasitesi = tasimaKapasitesi;
    }

    public double getMevcutYuk() {
        return mevcutYuk;
    }

    public void setMevcutYuk(double mevcutYuk) {
        if (mevcutYuk < 0 || mevcutYuk > tasimaKapasitesi) {
            throw new RobotKapasiteException(getRobotId(), mevcutYuk, "Mevcut yük taşıma kapasitesini aşamaz.");
        }
        this.mevcutYuk = mevcutYuk;
    }

    public String getAktifSiparisNo() {
        return aktifSiparisNo;
    }

    public void setAktifSiparisNo(String aktifSiparisNo) {
        this.aktifSiparisNo = aktifSiparisNo != null ? aktifSiparisNo : "YOK";
    }

    public int getTamamlananTasimaSayisi() {
        return tamamlananTasimaSayisi;
    }
}
