package util;

import exception.StokYetersizException;
import model.ElektronikUrun;
import model.GidaUrunu;
import model.Urun;
import model.Robot;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public final class DosyaIslemleri {
    public static final String VERI_KLASORU = "data";
    public static final String KAYIT_DOSYA_YOLU = VERI_KLASORU + File.separator + "depo_kayit.txt";
    public static final String RAPOR_DOSYA_YOLU = VERI_KLASORU + File.separator + "gun_sonu_raporu.txt";

    private DosyaIslemleri() {
    }

    public static void verileri_kaydet(List<Urun> urunler, List<Robot> robotlar) throws IOException {
        File klasor = new File(VERI_KLASORU);
        if (!klasor.exists()) {
            klasor.mkdirs();
        }
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(KAYIT_DOSYA_YOLU))) {
            for (Urun u : urunler) {
                if (u instanceof GidaUrunu) {
                    GidaUrunu g = (GidaUrunu) u;
                    writer.write(String.join(";", "GIDA",
                            g.getUrunKodu(),
                            g.getAd(),
                            String.valueOf(g.getFiyat()),
                            String.valueOf(g.getStokMiktari()),
                            String.valueOf(g.getAgirlikKg()),
                            String.valueOf(g.getRafBlokHarfi()),
                            String.valueOf(g.getRafKatNo()),
                            String.valueOf(g.getRafX()),
                            String.valueOf(g.getRafY()),
                            g.getSonKullanmaTarihi().toString(),
                            String.valueOf(g.isSogukZincirGerekli()),
                            String.valueOf(g.getDepolamaSicakligi())
                    ));
                } else if (u instanceof ElektronikUrun) {
                    ElektronikUrun e = (ElektronikUrun) u;
                    writer.write(String.join(";",
                            "ELEKTRONIK",
                            e.getUrunKodu(),
                            e.getAd(),
                            String.valueOf(e.getFiyat()),
                            String.valueOf(e.getStokMiktari()),
                            String.valueOf(e.getAgirlikKg()),
                            String.valueOf(e.getRafBlokHarfi()),
                            String.valueOf(e.getRafKatNo()),
                            String.valueOf(e.getRafX()),
                            String.valueOf(e.getRafY()),
                            String.valueOf(e.getGarantiAy()),
                            String.valueOf(e.isKirilganMi()),
                            String.valueOf(e.getVoltaj())
                    ));

                }
                writer.newLine();
            }

        }
    }

    public static List<Urun> urunleri_dosyadan_yukle(String dosya_yolu){
        List<Urun> yuklenenler = new ArrayList<>();
        File dosya = new File(dosya_yolu);
        if(!dosya.exists()){
            return yuklenenler;
        }
        Scanner dosya_scanner = null;
        try {
            dosya_scanner = new Scanner(dosya, "UTF-8");
            while (dosya_scanner.hasNextLine()){
                String satir = dosya_scanner.nextLine().trim();
                if (satir.isEmpty() ||satir.startsWith("#")){
                    continue;
                }
                String[] parcalar = satir.split(";");
                if(parcalar.length < 13){
                    continue;
                }
                String tip = parcalar[0].trim().toUpperCase();
                String kod = parcalar[1].trim();
                String ad = parcalar[2].trim();
                double fiyat = Double.parseDouble(parcalar[3].trim());
                int stok = Integer.parseInt(parcalar[4].trim());
                float agirlik = Float.parseFloat(parcalar[5].trim());
                char blok = parcalar[6].trim().charAt(0);
                byte kat = Byte.parseByte(parcalar[7].trim());
                int rafX = Integer.parseInt(parcalar[8].trim());
                int rafY = Integer.parseInt(parcalar[9].trim());

                if(tip.equals("GIDA")){
                    LocalDate skt = LocalDate.parse(parcalar[10].trim());
                    boolean soguk = Boolean.parseBoolean(parcalar[11].trim());
                    double sicaklik = Double.parseDouble(parcalar[12].trim());
                    yuklenenler.add(new GidaUrunu(kod, ad, fiyat, stok, agirlik, blok, kat, rafX, rafY, skt, soguk, sicaklik));
                } else if (tip.equals("ELEKTRONIK")) {
                    int garanti = Integer.parseInt(parcalar[10].trim());
                    boolean kirilgan = Boolean.parseBoolean(parcalar[11].trim());
                    int voltaj = Integer.parseInt(parcalar[12].trim());
                    yuklenenler.add(new ElektronikUrun(kod, ad, fiyat, stok, agirlik, blok, kat, rafX, rafY, garanti, kirilgan, voltaj));
                }
                }
            }catch (FileNotFoundException e) {
            System.out.println(KonsolRenk.uyari("Kayıt dosyası bulunamadı: " + dosya_yolu));
        } catch (StokYetersizException | NumberFormatException e) {
            System.out.println(KonsolRenk.hata("Dosya veri ayrıştırma hatası: " + e.getMessage()));
        } finally {
            if (dosya_scanner != null) {
                dosya_scanner.close();
            }
        }
        return yuklenenler;
    }

    public static int kayit_satir_sirasini_getir(String dosya_yolu){
        File dosya = new File(dosya_yolu);
        if(!dosya.exists()){
            return 0;
        }
        int sayac = 0;
        try(BufferedReader reader = new BufferedReader(new FileReader(dosya))){
            String satir;
            while ((satir = reader.readLine()) != null){
                if (!satir.trim().isEmpty() && !satir.startsWith("#")) {
                    sayac++;
            }
        }
    }catch (IOException e){
            System.out.println(KonsolRenk.hata("Satır sayısı okunamadı: " + e.getMessage()));
        }
        return sayac;
}
public static void gun_sonu_raporu_olustur(String rapor_metni)throws IOException{
        File klasor = new File(VERI_KLASORU);
        if(!klasor.exists()) {
            klasor.mkdirs();
        }
    DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm:ss");
    String zaman_zamgasi = LocalDateTime.now().format(fmt);

    try (BufferedWriter writer = new BufferedWriter(new FileWriter(RAPOR_DOSYA_YOLU))) {
        writer.write("======================================================");
        writer.newLine();
        writer.write("AKILLI DEPO VE ROBOT FİLO YÖNETİMİ - GÜN SONU RAPORU");
        writer.newLine();
        writer.write("Oluşturulma Zamanı: " + zaman_zamgasi);
        writer.newLine();
        writer.write("======================================================");
        writer.newLine();
        writer.write(rapor_metni);
        writer.newLine();
    }
}






}


