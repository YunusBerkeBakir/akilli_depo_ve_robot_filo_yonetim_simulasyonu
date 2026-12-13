package tr.edu.nyp.depo.model;

import tr.edu.nyp.depo.exception.RobotKapasiteException;

/**
 * Sabit paketleme istasyonunda ürünleri kolileyen ve etiketleyen robot sınıfıdır.
 * Doğrudan Robot soyut sınıfından türetilmiştir (HareketEdebilir arayüzünü almaz).
 */
public class PaketlemeRobotu extends Robot implements SarjEdilebilir {
    private int paketlemeHizi;
    private int gunlukPaketSayisi;
    private short istasyonNo;
    private boolean hassasModAktif;

    /**
     * Tam parametreli PaketlemeRobotu yapıcısı.
     *
     * @param robotId         Robot kimliği
     * @param modelAdi        Model adı
     * @param bataryaSeviyesi Başlangıç batarya seviyesi
     * @param paketlemeHizi   Dakikadaki paketleme kapasitesi
     * @param istasyonNo      Sabit istasyon numarası
     */
    public PaketlemeRobotu(String robotId, String modelAdi, int bataryaSeviyesi, int paketlemeHizi, short istasyonNo) {
        super(robotId, modelAdi, bataryaSeviyesi);
        setPaketlemeHizi(paketlemeHizi);
        setIstasyonNo(istasyonNo);
        this.gunlukPaketSayisi = 0;
        this.hassasModAktif = false;
    }

    /**
     * Varsayılan batarya ile paketleme robotu oluşturan aşırı yüklenmiş yapıcı.
     *
     * @param robotId       Robot kimliği
     * @param modelAdi      Model adı
     * @param paketlemeHizi Dakikadaki paketleme hızı
     * @param istasyonNo    İstasyon numarası
     */
    public PaketlemeRobotu(String robotId, String modelAdi, int paketlemeHizi, short istasyonNo) {
        this(robotId, modelAdi, MAKS_BATARYA, paketlemeHizi, istasyonNo);
    }

    @Override
    public void gorevYap() {
        setDurum(RobotDurumu.PAKETLEME_YAPIYOR);
        gunlukPaketSayisi++;
        enerjiTuket(3);
        System.out.println("-> [İstasyon #" + istasyonNo + "] " + getRobotId()
                + " ürünü paketledi (Günlük Toplam: " + gunlukPaketSayisi + ").");
        setDurum(RobotDurumu.BOSTA);
    }

    @Override
    public String robotTipiGetir() {
        return "Paketleme Robotu (Sabit Kol)";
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

    @Override
    public int bataryaOlcu() {
        return getBataryaSeviyesi();
    }

    @Override
    public String sarjDurumuGetir() {
        return getRobotId() + " (İstasyon #" + istasyonNo + ") Batarya: %" + getBataryaSeviyesi();
    }

    @Override
    public String durumRaporuOlustur() {
        return super.durumRaporuOlustur() + String.format(" | İstasyon: #%d | Hız: %d pkt/dk | Paketlenen: %d",
                istasyonNo, paketlemeHizi, gunlukPaketSayisi);
    }

    public int getPaketlemeHizi() {
        return paketlemeHizi;
    }

    public void setPaketlemeHizi(int paketlemeHizi) {
        if (paketlemeHizi <= 0 || paketlemeHizi > 120) {
            throw new IllegalArgumentException("Paketleme hızı 1 ile 120 paket/dk arasında olmalıdır.");
        }
        this.paketlemeHizi = paketlemeHizi;
    }

    public int getGunlukPaketSayisi() {
        return gunlukPaketSayisi;
    }

    public short getIstasyonNo() {
        return istasyonNo;
    }

    public void setIstasyonNo(short istasyonNo) {
        if (istasyonNo <= 0) {
            throw new RobotKapasiteException(getRobotId(), istasyonNo, "İstasyon numarası pozitif olmalıdır.");
        }
        this.istasyonNo = istasyonNo;
    }

    public boolean isHassasModAktif() {
        return hassasModAktif;
    }

    public void setHassasModAktif(boolean hassasModAktif) {
        this.hassasModAktif = hassasModAktif;
    }
}
