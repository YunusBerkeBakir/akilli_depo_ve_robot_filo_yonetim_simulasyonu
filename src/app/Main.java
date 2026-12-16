package app;

import exception.RobotKapasiteException;
import exception.StokYetersizException;
import model.ElektronikUrun;
import model.GidaUrunu;
import model.PaketlemeRobotu;
import model.Robot;
import model.Siparis;
import model.TasimaRobotu;
import model.Urun;
import service.DepoYonetici;
import service.RobotSarjThread;
import service.SimulasyonThread;
import util.AgirligaGoreKiyasla;
import util.DosyaIslemleri;
import util.FiyataGoreKiyasla;
import util.KonsolRenk;

import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.InputMismatchException;
import java.util.List;
import java.util.Scanner;

public class Main {
    private static final Scanner scanner = new Scanner(System.in);
    private static final DepoYonetici yonetici = DepoYonetici.getInstance();

    public static void main(String[] args) {
        System.out.println(KonsolRenk.CYAN + KonsolRenk.KALIN + "================================================================");
        System.out.println("AKILLI DEPO VE ROBOT FİLO YÖNETİM SİMÜLASYONU");
        System.out.println("================================================================" + KonsolRenk.RESET);

        yonetici.baslangic_verilerini_yukle();
        int dosya_kayit_sayisi = DosyaIslemleri.kayit_satir_sirasini_getir(DosyaIslemleri.KAYIT_DOSYA_YOLU);
        if (dosya_kayit_sayisi > 0) {
            System.out.println(KonsolRenk.bilgi("Kayıt dosyasındaki aktif satır sayısı: " + dosya_kayit_sayisi));
        }

        int secim = 0;
        do {
            menuyu_yazdir();
            secim = guvenli_int_oku("Seçiminiz (1-10): ", 1, 10);

            switch (secim) {
                case 1:
                    yeni_urun_ekle_menusu();
                    break;
                case 2:
                    urun_listele_ve_filtrele_menusu();
                    break;
                case 3:
                    yeni_robot_ekle_menusu();
                    break;
                case 4:
                    filo_ve_harita_durumu_menusu();
                    break;
                case 5:
                    yeni_siparis_olustur_menusu();
                    break;
                case 6:
                    es_zamanli_simulasyon_baslat_menusu();
                    break;
                case 7:
                    dusuk_batarya_sarj_menusu();
                    break;
                case 8:
                    urun_siralama_menusu();
                    break;
                case 9:
                    kaydet_ve_rapor_al_menusu();
                    break;
                case 10:
                    cikis_islemi();
                    break;
                default:
                    System.out.println(KonsolRenk.uyari("Geçersiz seçim! Lütfen 1-10 arasında bir değer girin."));
            }
        } while (secim != 10);

        scanner.close();
    }

    private static void menuyu_yazdir() {
        System.out.println(KonsolRenk.MAVI + KonsolRenk.KALIN + "----------------------- ANA MENÜ -----------------------" + KonsolRenk.RESET);
        System.out.println("1. Depoya Yeni Ürün / Raf Ekle");
        System.out.println("2. Stoktaki Ürünleri Listele, Ara ve Filtrele");
        System.out.println("3. Filoya Yeni Robot Ekle (Taşıma / Paketleme)");
        System.out.println("4. Filo Durumunu, 2B Depo Haritasını ve İstatistikleri Gör");
        System.out.println("5. Yeni Sipariş Oluştur");
        System.out.println("6. Eş Zamanlı Taşıma Simülasyonunu Başlat");
        System.out.println("7. Bataryası Düşük Robotları Şarja Gönder");
        System.out.println("8. Ürünleri Sırala");
        System.out.println("9. Depo Durumunu Dosyaya Kaydet ve Gün Sonu Raporu Al");
        System.out.println("10. Sistemden Çıkış");
        System.out.println(KonsolRenk.MAVI + "--------------------------------------------------------" + KonsolRenk.RESET);
    }

    private static void yeni_urun_ekle_menusu() {
        System.out.println(" --- YENİ ÜRÜN EKLEME --");
        int tur = guvenli_int_oku("Ürün Türü (1: Gıda Ürünü, 2: Elektronik Ürün): ", 1, 2);

        System.out.print("Ürün Kodu (ör: GDA-205 / ELK-305): ");
        String kod = scanner.nextLine().trim().toUpperCase();
        if (kod.indexOf('-') == -1 && kod.length() > 3) {
            kod = kod.substring(0, 3) + "-" + kod.substring(3);
        }

        System.out.print("Ürün Adı: ");
        String ad = scanner.nextLine().trim();

        double fiyat = guvenli_double_oku("Birim Fiyat (TL): ", 0.1, 1_000_000.0);
        int stok = guvenli_int_oku("Stok Adedi: ", 0, 100_000);
        float agirlik = (float) guvenli_double_oku("Birim Ağırlık (kg): ", 0.01, 500.0);

        System.out.print("Raf Blok Harfi (A-Z): ");
        String blok_girdi = scanner.nextLine().trim().toUpperCase();
        char blok_harfi = blok_girdi.isEmpty() ? 'A' : blok_girdi.charAt(0);
        byte kat_no = (byte) guvenli_int_oku("Raf Kat No (1-10): ", 1, 10);
        int rafX = guvenli_int_oku("2B Depo Raf X Koordinatı (0-9): ", 0, 9);
        int rafY = guvenli_int_oku("2B Depo Raf Y Koordinatı (0-9): ", 0, 9);

        try {
            Urun yeniUrun;
            if (tur == 1) {
                int gun_sonra_skt = guvenli_int_oku("Son Kullanma Tarihine Kalan Gün Sayısı: ", -30, 3650);
                int soguk_secim = guvenli_int_oku("Soğuk Zincir Gerekli mi? (1: Evet, 0: Hayır): ", 0, 1);
                boolean soguk = soguk_secim == 1;
                double sicaklik = soguk ? 4.0 : 18.0;
                yeniUrun = new GidaUrunu(kod, ad, fiyat, stok, agirlik, blok_harfi, kat_no, rafX, rafY,
                        LocalDate.now().plusDays(gun_sonra_skt), soguk, sicaklik);
            } else {
                int garanti = guvenli_int_oku("Garanti Süresi (Ay): ", 0, 120);
                int kirilgan_secim = guvenli_int_oku("Kırılgan / Hassas Ürün mü? (1: Evet, 0: Hayır): ", 0, 1);
                yeniUrun = new ElektronikUrun(kod, ad, fiyat, stok, agirlik, blok_harfi, kat_no, rafX, rafY,
                        garanti, kirilgan_secim == 1, 220);
            }

            if (yonetici.urun_ekle(yeniUrun)) {
                yonetici.getGenel_depo().islem_logla("Yeni ürün eklendi: " + yeniUrun.getUrunKodu());
                System.out.println(KonsolRenk.basari("Ürün başarıyla depoya eklendi: " + yeniUrun));
            }
        } catch (StokYetersizException e) {
            System.out.println(KonsolRenk.hata("Stok kuralı hatası: " + e.getMessage()));
        } catch (IllegalArgumentException e) {
            System.out.println(KonsolRenk.hata("Geçersiz parametre: " + e.getMessage()));
        } catch (Exception e) {
            System.out.println(KonsolRenk.hata("Beklenmeyen hata: " + e.getMessage()));
        }
    }

    private static void urun_listele_ve_filtrele_menusu() {
        System.out.println(" --- ÜRÜN LİSTELEME VE FİLTRELEME ---");
        System.out.println("1. Tüm Ürünleri Listele");
        System.out.println("2. Ürün Kodu veya Adına Göre Ara");
        System.out.println("3. Belirli Fiyat Üzerindeki Ürünleri Filtrele");
        System.out.println("4. Son Kullanma Tarihi Geçmiş Gıdaları Denetle");
        int alt_secim = guvenli_int_oku("Seçim (1-4): ", 1, 4);

        if (alt_secim == 1) {
            List<Urun> liste = yonetici.getGenel_depo().tum_urunleri_getir();
            if (liste.isEmpty()) {
                System.out.println(KonsolRenk.uyari("Depoda kayıtlı ürün bulunmuyor."));
                return;
            }
            for (Urun u : liste) {
                System.out.println(u);
            }
            yonetici.raf_dagilimini_yazdir();
        } else if (alt_secim == 2) {
            System.out.print("Aranacak ürün kodu veya adı: ");
            String aranan = scanner.nextLine().trim();
            Urun tam_eslesen = yonetici.urun_ara(aranan);
            if (tam_eslesen != null) {
                System.out.println(KonsolRenk.basari("Tam Eşleşme Bulundu:"));
                System.out.println(tam_eslesen);
            } else {
                List<Urun> kismi_sonuclar = yonetici.urun_ara(aranan, true);
                if (kismi_sonuclar.isEmpty()) {
                    System.out.println(KonsolRenk.uyari("Eşleşen ürün bulunamadı."));
                } else {
                    System.out.println(KonsolRenk.basari(kismi_sonuclar.size() + " sonuç bulundu:"));
                    for (Urun u : kismi_sonuclar) {
                        System.out.println(u);
                    }
                }
            }
        } else if (alt_secim == 3) {
            double min_fiyat = guvenli_double_oku("Minimum Fiyat (TL): ", 0, 1_000_000);
            List<Urun> filtreli = yonetici.fiyata_gore_filtreleme_stream(min_fiyat);
            System.out.println(KonsolRenk.bilgi("Filtrelenen Ürün Sayısı: " + filtreli.size()));
            filtreli.forEach(System.out::println);
        } else if (alt_secim == 4) {
            List<GidaUrunu> tarihi_gecmis = yonetici.tarihi_gecmis_gidalari_bul();
            if (tarihi_gecmis.isEmpty()) {
                System.out.println(KonsolRenk.basari("Son kullanma tarihi geçmiş gıda ürünü yok."));
            } else {
                System.out.println(KonsolRenk.uyari("Son Kullanma Tarihi Geçmiş Ürünler:"));
                tarihi_gecmis.forEach(System.out::println);
            }
        }
    }

    private static void yeni_robot_ekle_menusu() {
        System.out.println(" --- FİLOYA YENİ ROBOT EKLEME ---");
        int tur = guvenli_int_oku("Robot Türü (1: Taşıma Robotu [AGV], 2: Paketleme Robotu): ", 1, 2);

        System.out.print("Robot ID: ");
        String id = scanner.nextLine().trim().toUpperCase();
        System.out.print("Model Adı: ");
        String model = scanner.nextLine().trim();
        int batarya = guvenli_int_oku("Başlangıç Batarya Seviyesi (0-100): ", 0, 100);

        try {
            if (tur == 1) {
                int x = guvenli_int_oku("Başlangıç X Koordinatı (0-9): ", 0, 9);
                int y = guvenli_int_oku("Başlangıç Y Koordinatı (0-9): ", 0, 9);
                int hiz = guvenli_int_oku("Hareket Hızı (1-5): ", 1, 5);
                double kapasite = guvenli_double_oku("Taşıma Kapasitesi (kg, maks 500): ", 1.0, 500.0);
                TasimaRobotu tr = new TasimaRobotu(id, model, batarya, x, y, hiz, kapasite);
                yonetici.robot_ekle(tr);
                System.out.println(KonsolRenk.basari("Taşıma robotu filoya eklendi: " + tr));
            } else {
                int hiz = guvenli_int_oku("Paketleme Hızı (paket/dk, 1-120): ", 1, 120);
                short istasyon = (short) guvenli_int_oku("İstasyon Numarası (1-20): ", 1, 20);
                PaketlemeRobotu pr = new PaketlemeRobotu(id, model, batarya, hiz, istasyon);
                yonetici.robot_ekle(pr);
                System.out.println(KonsolRenk.basari("Paketleme robotu filoya eklendi: " + pr));
            }
        } catch (RobotKapasiteException | IllegalArgumentException e) {
            System.out.println(KonsolRenk.hata("Robot oluşturma hatası: " + e.getMessage()));
        }
    }

    private static void filo_ve_harita_durumu_menusu() {
        System.out.println(" --- FİLO DURUMU (POLİMORFİK LİSTE) ---");
        List<Robot> filo = yonetici.getRobot_filosu();
        for (Robot r : filo) {
            System.out.println(r.durumRaporuOlustur());
            r.bataryaKritikUyariVer();
        }
        System.out.println("Sistemdeki Toplam Robot Sayacı (static): " + Robot.getToplamRobotSayisi());

        yonetici.depo_haritasini_cizdir();

        DepoYonetici.GunlukIstatistik istatistik = yonetici.new GunlukIstatistik();
        System.out.println(" --- ANLIK DEPO İSTATİSTİKLERİ (INNER CLASS) ---");
        System.out.printf("Ürün Çeşidi: %d | Toplam Stok: %d | Envanter Değeri: %.2f TL | Düşük Bataryalı Robot: %d%n",
                istatistik.toplam_urun_cesidi(),
                istatistik.toplam_stok_adedi(),
                istatistik.toplam_envanter_degeri(),
                istatistik.dusuk_bataryali_robot_sayisi());
    }

    private static void yeni_siparis_olustur_menusu() {
        System.out.println(" --- YENİ SİPARİŞ OLUŞTURMA ---");
        System.out.print("Sipariş Edilecek Ürün Kodu: ");
        String kod = scanner.nextLine().trim().toUpperCase();
        int adet = guvenli_int_oku("Sipariş Adedi: ", 1, 10_000);

        try {
            Siparis siparis = yonetici.siparis_olustur(kod, adet);
            System.out.println(KonsolRenk.basari("Sipariş Oluşturuldu!"));
            System.out.println(siparis);
            if (siparis.getAtananRobotId().equals("ATANMADI")) {
                System.out.println(KonsolRenk.uyari("Şu an uygun kapasite/bataryaya sahip boşta taşıma robotu yok. Sipariş kuyruğa alındı."));
            }
        } catch (StokYetersizException e) {
            System.out.println(KonsolRenk.hata(e.getMessage()));
        } catch (IllegalArgumentException e) {
            System.out.println(KonsolRenk.hata("Geçersiz sipariş bilgisi: " + e.getMessage()));
        }
    }

    private static void es_zamanli_simulasyon_baslat_menusu() {
        System.out.println(" --- EŞ ZAMANLI TAŞIMA SİMÜLASYONU (MULTITHREADING & SYNCHRONIZED) ---");
        List<Urun> urunler = yonetici.getGenel_depo().tum_urunleri_getir();
        if (urunler.isEmpty()) {
            System.out.println(KonsolRenk.uyari("Simülasyon için depoda en az 1 ürün olmalıdır."));
            return;
        }

        Urun hedef_urun = urunler.get(0);
        List<TasimaRobotu> musait_tasima_robotlari = new ArrayList<>();
        for (Robot r : yonetici.getRobot_filosu()) {
            if (r instanceof TasimaRobotu && r.getBataryaSeviyesi() > Robot.KRITIK_BATARYA_ESIGI) {
                musait_tasima_robotlari.add((TasimaRobotu) r);
            }
        }

        if (musait_tasima_robotlari.isEmpty()) {
            System.out.println(KonsolRenk.uyari("Simülasyon için yeterli bataryaya sahip taşıma robotu yok. Önce şarj edin (Menü 7)."));
            return;
        }

        PaketlemeRobotu paketleyici = yonetici.musait_paketleme_robotu_bul();
        List<SimulasyonThread> thread_listesi = new ArrayList<>();

        int thread_sayisi = Math.min(musait_tasima_robotlari.size(), 2);
        for (int i = 0; i < thread_sayisi; i++) {
            TasimaRobotu tr = musait_tasima_robotlari.get(i);
            Siparis s = new Siparis(hedef_urun.getUrunKodu(), 2);
            s.setAtananRobotId(tr.getRobotId());
            yonetici.getSiparis_haritasi().put(s.getSiparisNo(), s);

            SimulasyonThread t = new SimulasyonThread("GorevThread-" + (i + 1), yonetici, tr, paketleyici, s, hedef_urun);
            thread_listesi.add(t);
            t.start();
        }

        for (SimulasyonThread t : thread_listesi) {
            try {
                t.join();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                System.out.println(KonsolRenk.hata("Thread bekleme kesintiye uğradı."));
            }
        }
        System.out.println(KonsolRenk.basari("Tüm eş zamanlı görev thread'leri senkronize biçimde tamamlandı."));
    }

    private static void dusuk_batarya_sarj_menusu() {
        System.out.println(" --- OTOMATİK ŞARJ SERVİSİ (RUNNABLE THREAD) ---");
        int esik = guvenli_int_oku("Şarj Eşik Batarya Yüzdesi (varsayılan 20 için 20 girin): ", 1, 99);
        RobotSarjThread sarj_gorevi = new RobotSarjThread(yonetici.getRobot_filosu(), esik);
        Thread sarj_thread = new Thread(sarj_gorevi, "SarjKontrolThread");
        sarj_thread.start();
        try {
            sarj_thread.join();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.out.println(KonsolRenk.hata("Şarj servisi kesintiye uğradı."));
        }
    }

    private static void urun_siralama_menusu() {
        System.out.println(" --- ÜRÜN SIRALAMA ÖLÇÜTÜ SEÇİN ---");
        System.out.println("1. Ürün Koduna Göre Doğal Sıralama (Comparable)");
        System.out.println("2. Fiyata Göre Azalan Sıralama (FiyataGoreKiyasla Comparator)");
        System.out.println("3. Ağırlığa Göre Artan Sıralama (AgirligaGoreKiyasla Comparator)");
        System.out.println("4. Stok Miktarına Göre Artan Sıralama (Anonim İç Sınıf Comparator)");
        int secim = guvenli_int_oku("Sıralama Ölçütü (1-4): ", 1, 4);

        List<Urun> kopya_liste = new ArrayList<>(yonetici.getGenel_depo().tum_urunleri_getir());
        if (secim == 1) {
            Collections.sort(kopya_liste);
        } else if (secim == 2) {
            kopya_liste.sort(new FiyataGoreKiyasla());
        } else if (secim == 3) {
            kopya_liste.sort(new AgirligaGoreKiyasla());
        } else if (secim == 4) {
            kopya_liste.sort(new Comparator<Urun>() {
                @Override
                public int compare(Urun u1, Urun u2) {
                    return Integer.compare(u1.getStokMiktari(), u2.getStokMiktari());
                }
            });
        }

        for (Urun u : kopya_liste) {
            System.out.println(u);
        }
    }

    private static void kaydet_ve_rapor_al_menusu() {
        try {
            DosyaIslemleri.verileri_kaydet(yonetici.getGenel_depo().tum_urunleri_getir(), yonetici.getRobot_filosu());
            String rapor = yonetici.gun_sonu_rapor_metni_uret();
            DosyaIslemleri.gun_sonu_raporu_olustur(rapor);
            System.out.println(KonsolRenk.basari("Veriler kaydedildi: " + DosyaIslemleri.KAYIT_DOSYA_YOLU));
            System.out.println(KonsolRenk.basari("Gün sonu raporu oluşturuldu: " + DosyaIslemleri.RAPOR_DOSYA_YOLU));
            System.out.println(" " + rapor);
        } catch (IOException e) {
            System.out.println(KonsolRenk.hata("Dosya kaydetme/raporlama hatası: " + e.getMessage()));
        }
    }

    private static void cikis_islemi() {
        try {
            DosyaIslemleri.verileri_kaydet(yonetici.getGenel_depo().tum_urunleri_getir(), yonetici.getRobot_filosu());
            System.out.println(KonsolRenk.basari("Tüm güncel veriler dosyaya kaydedildi. Sistem kapatılıyor..."));
        } catch (IOException e) {
            System.out.println(KonsolRenk.uyari("Çıkış kaydı sırasında hata oluştu: " + e.getMessage()));
        }
    }


    private static int guvenli_int_oku(String mesaj, int min, int max) {
        while (true) {
            System.out.print(mesaj);
            try {
                String satir = scanner.nextLine().trim();
                int deger = Integer.parseInt(satir);
                if (deger < min || deger > max) {
                    System.out.println(KonsolRenk.uyari("Lütfen " + min + " ile " + max + " arasında bir sayı girin."));
                    continue;
                }
                return deger;
            } catch (NumberFormatException | InputMismatchException e) {
                System.out.println(KonsolRenk.hata("Hatalı giriş! Lütfen geçerli bir tam sayı girin."));
            }
        }
    }


    private static double guvenli_double_oku(String mesaj, double min, double max) {
        while (true) {
            System.out.print(mesaj);
            try {
                String satir = scanner.nextLine().trim().replace(",", ".");
                double deger = Double.parseDouble(satir);
                if (deger < min || deger > max) {
                    System.out.println(KonsolRenk.uyari("Lütfen " + min + " ile " + max + " arasında bir değer girin."));
                    continue;
                }
                return deger;
            } catch (NumberFormatException | InputMismatchException e) {
                System.out.println(KonsolRenk.hata("Hatalı giriş! Lütfen geçerli bir sayısal değer girin."));
            }
        }
    }
}

