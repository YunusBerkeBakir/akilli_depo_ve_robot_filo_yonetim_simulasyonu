package service;

import exception.StokYetersizException;
import model.ElektronikUrun;
import model.GidaUrunu;
import model.PaketlemeRobotu;
import model.Robot;
import model.RobotDurumu;
import model.Siparis;
import model.SiparisDurumu;
import model.TasimaRobotu;
import model.Urun;
import util.DosyaIslemleri;
import util.KonsolRenk;
import util.MesafeHesaplayici;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

public class DepoYonetici {
    private static DepoYonetici instance;

    public static final int GRID_BOYUTU = 10;
    private static final String[] RAF_KATEGORILERI;

    static {
        RAF_KATEGORILERI =  new String[]{"GIDA", "ELEKTRONIK", "SOGUK_ZINCIR", "HASSAS_EKIPMAN", "GENEL_STOK"};
    }

    private final int[][] depo_grid;
    private final Depo<Urun> genel_depo;
    private final List<Robot> robot_filosu;
    private final Set<Urun> benzersiz_urun_seti;
    private final Map<String,Siparis> raf_urun_haritasi;
    private final Map<String, Siparis> siparis_haritasi;

    private DepoYonetici(){
        this.depo_grid = new int[GRID_BOYUTU][GRID_BOYUTU];
        this.genel_depo = new Depo<>();
        this.robot_filosu = new ArrayList<>();
        this.benzersiz_urun_seti = new HashSet<>();
        this.raf_urun_haritasi = new HashMap<>();
        this.siparis_haritasi = new TreeMap<>();
        haritayi_hazirla();
    }

    public static synchronized DepoYonetici getInstance(){
        if(instance == null){
            instance = new DepoYonetici();
        }
        return instance;
    }

    private void haritayi_hazirla(){
        for (int i = 0; i< GRID_BOYUTU;i++){
            for(int j = 0; j <GRID_BOYUTU; j++){
                depo_grid[i][j] = 0;
            }
        }
        depo_grid[0][9] = 2;
        depo_grid[0][8] = 2;
        depo_grid[9][9] = 3;
        depo_grid[9][8] = 3;
    }

    void raf_hizalamasini_kontrol_et(){
        for(Urun u : genel_depo.tum_urunleri_getir()){
            depo_grid[u.getRaf_yatay()][u.getRaf_dikey()] = 1;
        }
    }

    public boolean urun_ekle(Urun urun){
        if(urun == null){
            return false;
        }
        if(benzersiz_urun_seti.contains(urun)){
            System.out.println(KonsolRenk.uyari("Bu ürün kodu zaten depoda mevcut: "+urun.getUrun_kodu()));
            return false;
        }
        int mevcut_hucre = depo_grid[urun.getRaf_yatay()][urun.getRaf_dikey()];
        if(mevcut_hucre == 2 || mevcut_hucre == 3 ){
            System.out.println(KonsolRenk.hata("Seçilen koordinatta şarj veya paketleme istasyonu bulunuyor!"));
            return false;
        }
        genel_depo.urun_ekle(urun);
        benzersiz_urun_seti.add(urun);
        depo_grid[urun.getRaf_yatay()][urun.getRaf_dikey()] = 1;

        String blok_anahtari = String.valueOf(urun.getRaf_blok_harfi());
        raf_urun_haritasi.computeIfAbsent(blok_anahtari, k -> new ArrayList<>()).add(urun);
        raf_hizalamasini_kontrol_et();
        return true;
    }

    public Urun urun_ara(String urun_kodu){
        if(urun_kodu == null ){
            return null;
        }
        String temiz_kod = urun_kodu.trim().toUpperCase().replace(" ","");
        for (Urun u : genel_depo.tum_urunleri_getir()){
            if(u.getUrun_kodu().equalsIgnoreCase(temiz_kod)){
                return u;
            }
        }
        return null;
    }

    public List<Urun> urun_ara(String ad_parca, boolean kismi_arama){
        List<Urun> sonuclar = new ArrayList<>();
        if(ad_parca == null || ad_parca.trim().isEmpty()){
            return sonuclar;
        }
        String aranan = ad_parca.trim().toLowerCase();
        for(Urun u : genel_depo.tum_urunleri_getir()){
            String urun_adi = u.getAd().toLowerCase();
            if(kismi_arama ? urun_adi.contains(aranan): urun_adi.equals(aranan)){
                sonuclar.add(u);
            }
        }
        return sonuclar;
    }

    public boolean urun_sil(String urun_kodu){
        Urun hedef = urun_ara(urun_kodu);
        if(hedef == null){
            return false;
        }
        genel_depo.urun_cikar(hedef);
        benzersiz_urun_seti.remove(hedef);
        String blok = String.valueOf(hedef.getRaf_blok_harfi());
        if(raf_urun_haritasi.containsKey(blok)){
            raf_urun_haritasi.get(blok).remove(hedef);
        }
        return true;
    }

    public synchronized void stok_dus(String urun_kodu,int miktar)throws StokYetersizException{
        Urun urun = urun_ara(urun_kodu);
        if(urun == null){
            throw new StokYetersizException("Ürün bulunamadı: "+urun_kodu);
        }
        if (urun.getStok_miktari()<miktar){
            throw new StokYetersizException(urun_kodu,urun.getStok_miktari(),miktar);
        }
        urun.setStok_miktari(urun.getStok_miktari()-miktar);
    }
    public void robot_ekle(Robot robot){
        if(robot != null && !robot_filosu.contains(robot)){
            robot_filosu.add(robot);
        }
    }
    public TasimaRobotu en_uygun_robotu_sec(Urun hedef_urun, int adet){
        double toplam_agirlik = hedef_urun.getAgirlik_kg() * adet;
        TasimaRobotu en_iyi_robot = null;
        double en_yuksek_skor = -Double.MAX_VALUE;

        for(Robot r : robot_filosu){
            if(!(r instanceof TasimaRobotu)){
                continue;;
            }
            TasimaRobotu tr = (TasimaRobotu) r;
            if(tr.getDurum()!=RobotDurumu.BOSTA || !tr.isAktifMi()){
                continue;
            }
            if (tr.bataryaOlcu()<=Robot.KRITIK_BATARYA_ESİGİ){
                continue;;
            }
            int mesafe = MesafeHesaplayici.manhattan_mesafesi_hesapla(tr.getKonum_yatay(), tr.getKonum_dikey(), hedef_urun.getRaf_yatay(), hedef_urun.getRaf_dikey());
            double skor = MesafeHesaplayici.uygunluk_skoru_hesapla(tr.bataryaOlcu(),mesafe,tr.getTasimaKapasitesi(),toplam_agirlik);

            if (skor > 0 && skor > en_yuksek_skor){
                en_yuksek_skor = skor;
                en_iyi_robot = tr;
            }
        }
        return en_iyi_robot;
    }

    public PaketlemeRobotu musait_paketleme_robotu_bul(){
        for(Robot r : robot_filosu){
            if(r instanceof PaketlemeRobotu && r.getDurum() == RobotDurumu.BOSTA && r.isAktifMi()){
                return (PaketlemeRobotu) r;
            }
        }
        return null;
    }

    public Siparis siparis_olustur(String urun_kodu, int adet)throws StokYetersizException{
        Urun urun = urun_ara(urun_kodu);
        if(urun == null){
            throw new StokYetersizException("Sipariş verilmek istenen ürün sistemde yok: "+urun_kodu);
        }
        if (urun.setStok_miktari()<adet){
            throw new StokYetersizException(urun.getUrun_kodu(),urun.getStok_miktari(),adet);
        }

        Siparis siparis = new Siparis(urun.getUrun_kodu(),adet);
        TasimaRobotu secilen_robot = en_uygun_robotu_sec(urun,adet);
        if (secilen_robot != null){
            siparis.setAtananRobotId(secilen_robot.getRobotId());
            siparis.setDurum(SiparisDurumu.ROBOT_ATANDI);
        }
        siparis_haritasi.put(siparis.getSiparisNo(),siparis);
        return siparis;
    }

    public List<Urun> fiyata_gore_filtreleme_stream(double min_fiyat){
        return genel_depo.tum_urunleri_getir().stream()
                .filter(u -> u.getFiyat() >= min_fiyat)
                .sorted(Comparator.comparingDouble(Urun::getFiyat).reversed())
                .collect(Collectors.toList());
    }


    public List<GidaUrunu> tarihi_gecmis_gidalari_bul(){
        return genel_depo.tum_urunleri_getir().stream()
                .filter(u -> u instanceof GidaUrunu)
                .map(u -> (GidaUrunu) u)
                .filter(GidaUrunu::sonKullanmaTarihiGectiMi)
                .collect(Collectors.toList());
    }
     public  void depo_haritasini_cizdir(){
         System.out.println(" --- 2B DEPO IZGARASI (0: Yol | 1: Raf | 2: Şarj | 3: Paketleme) ---");
         System.out.println("   ");
         for (int sutun = 0; sutun < GRID_BOYUTU; sutun++){
             System.out.println(sutun+ " ");
         }
         System.out.println();
         for (int satir = 0; satir<GRID_BOYUTU; satir++){
             System.out.println(satir+" | ");
             for (int sutun = 0; sutun< GRID_BOYUTU; sutun++){
                 int hucre = depo_grid[satir][sutun];
                 char sembol = hucre == 1 ? 'R' : (hucre == 2 ? 'S' : (hucre == 3 ? 'P' : '.'));
                 System.out.print(sembol + " ");
             }
             System.out.println();
         }

     }

    public void raf_dagilimini_yazdir() {
        System.out.println(" --- RAF BLOKLARINA GÖRE ÜRÜN DAĞILIMI ---");
        for (Map.Entry<String, List<Urun>> entry : raf_urun_haritasi.entrySet()) {
            System.out.println("Blok [" + entry.getKey() + "] -> " + entry.getValue().size() + " çeşit ürün");
        }
    }
        public void baslangic_verilerini_yukle() {
            List<Urun> dosyadan_gelen = DosyaIslemleri.urunleri_dosyadan_yukle(DosyaIslemleri.KAYIT_DOSYA_YOLU);
            if (!dosyadan_gelen.isEmpty()) {
                for (Urun u : dosyadan_gelen) {
                    urun_ekle(u);
                }
                System.out.println(KonsolRenk.basari(dosyadan_gelen.size() + " ürün kayıt dosyasından yüklendi."));
            } else {
                try {
                    urun_ekle(new GidaUrunu("GDA-101", "Organik Süt 1L", 42.50, 80, 1.05f, 'G', (byte) 1, 2, 2, LocalDate.now().plusDays(15), true, 4.0));
                    urun_ekle(new GidaUrunu("GDA-102", "Zeytinyağı 2L", 480.00, 45, 2.10f, 'G', (byte) 2, 2, 5, LocalDate.now().plusDays(180), false, 18.0));
                    urun_ekle(new GidaUrunu("GDA-103", "Taze Peynir 500g", 135.00, 30, 0.55f, 'G', (byte) 1, 3, 2, LocalDate.now().minusDays(2), true, 3.5));
                    urun_ekle(new ElektronikUrun("ELK-201", "Endüstriyel Barkod Okuyucu", 2450.00, 25, 0.45f, 'E', (byte) 1, 5, 3, 24, true, 12));
                    urun_ekle(new ElektronikUrun("ELK-202", "Akıllı Sensör Modülü", 890.00, 60, 0.30f, 'E', (byte) 2, 6, 4, 36, false, 24));
                    urun_ekle(new ElektronikUrun("ELK-203", "Endüstriyel Tablet PC", 12500.00, 15, 1.20f, 'E', (byte) 3, 7, 6, 24, true, 220));
                } catch (StokYetersizException e) {
                    System.out.println(KonsolRenk.hata(e.getMessage()));
                }
            }

            if (robotFilosu.isEmpty()) {
                robotEkle(new TasimaRobotu("AGV-01", "Atlas-T100", 95, 1, 1, 3, 250.0));
                robotEkle(new TasimaRobotu("AGV-02", "Titan-T200", 78, 4, 4, 2, 400.0));
                robotEkle(new TasimaRobotu("AGV-03", "Swift-T50", 18, 7, 2, 4, 150.0));
                robotEkle(new PaketlemeRobotu("PKG-01", "PackMaster-X1", 90, 25, (short) 1));
                robotEkle(new PaketlemeRobotu("PKG-02", "PackMaster-X2", 85, 30, (short) 2));
            }
        }


        public String gun_sonu_rapor_metni_uret() {
            GunlukIstatistik istatistik = new GunlukIstatistik();
            StringBuilder sb = new StringBuilder();
            sb.append("Toplam Ürün Çeşidi   : ").append(istatistik.toplam_urun_cesidi()).append(" ");
            sb.append("Toplam Stok Adedi    : ").append(istatistik.toplam_stok_adedi()).append(" ");
            sb.append("Toplam Envanter Değeri: ").append(String.format("%.2f TL", istatistik.toplam_envanter_degeri())).append(" ");
            sb.append("Aktif Robot Sayısı   : ").append(robot_filosu.size()).append(" ");
            sb.append("Düşük Bataryalı Robot: ").append(istatistik.dusukBataryaliRobotSayisi()).append(" ");
            sb.append("Toplam Sipariş Sayısı: ").append(siparis_haritasi.size()).append(" ");
            sb.append("Desteklenen Kategoriler: ");
            for (int i = 0; i < RAF_KATEGORILERI.length; i++) {
                sb.append(RAF_KATEGORILERI[i]).append(i < RAF_KATEGORILERI.length - 1 ? ", " : " ");
            }
            return sb.toString();
        }
        public Depo<Urun> getGenel_depo(){return genel_depo;}
    public List<Robot> getRobot_filosu(){return robot_filosu;}

    public Map<String ,Siparis> getSiparis_haritasi(){return siparis_haritasi;}

    public static String[] getRafKategorileri(){return RAF_KATEGORILERI;}

    public class GunlukIstatistik{
        public int toplam_urun_cesidi(){ return genel_depo.kayit_sayisi();}

        public int toplam_stok_adedi(){
            int toplam = 0;
            for (Urun u : genel_depo.tum_urunleri_getir()){
                toplam += u.getStok_miktari();
            }
            return toplam;
        }
        public double toplam_envanter_degeri(){return genel_depo.toplam_envanter_degeri(genel_depo.tum_urunleri_getir());}

        public int dusuk_bataryali_robot_sayisi(){
            int sayac = 0;
            for (Robot r : return robot_filosu){
                if(r.getBataryaSeviyesi() <= Robot.KRITIK_BATARYA_ESIGI){
                    sayac++;
                }
            }
            return sayac;
        }
    }
}


















