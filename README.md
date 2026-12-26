=====================================================================
BMT-209 NESNE YÖNELİMLİ PROGRAMLAMA - DÖNEM PROJESİ (2026-2027 GÜZ)
Proje Adı : Akıllı Depo ve Robot Filo Yönetim Simülasyonu
=====================================================================

1.GRUP ÜYELERİ
---------------------------------------------------------------------
- Yunus Berke Bakır	Öğrenci No: 24181616041
- Eren Karaduman	Öğrenci No: 24181616773

2.SUNUM VİDEOSU
---------------------------------------------------------------------
YouTube Video Bağlantısı: https://youtu.be/raqY5tmuHAs

3.KULLANILAN TEKNOLOJİ VE JAVA SÜRÜMÜ
---------------------------------------------------------------------
- Java Sürümü	: OpenJDK 27
- IDE		: Intellij IDEA
- Not!		: Herhangi bir harici kütüphane kullanılmamıştır.

4.DERLEME VE ÇALIŞTIRMA ADIMLARI
---------------------------------------------------------------------
Not: Program, göreli dosya yolları yani data/depo_kayit.csv ve data/gun_sonu_raporu.txt kullandığı için komutlar arşivin açıldığı proje kök dizinden (src ve data klasörlerinin bulunduğu dizin) çalıştırılmalıdır.

[1] Windows (PowerShell) ile:
    mkdir out
    javac -encoding UTF-8 -d out (Get-ChildItem -Path src -Recurse -Filter *.java | ForEach-Object { $_.FullName })
    java "-Dfile.encoding=UTF-8" -cp out app.Main

[2] Windows (Komut İstemi / CMD) ile:
    mkdir out
    dir /s /B src\*.java > sources.txt
    javac -encoding UTF-8 -d out @sources.txt
    del sources.txt
    java "-Dfile.encoding=UTF-8" -cp out app.Main

[3] macOS / Linux (Terminal) ile:
    mkdir -p out
    javac -encoding UTF-8 -d out $(find src -name "*.java")
    java -Dfile.encoding=UTF-8 -cp out app.Main

[4] IntelliJ IDEA ile:
    1. Proje klasörünü IntelliJ IDEA ile açın.
    2. "src" klasörünün Sources Root olarak işaretli olduğundan emin olun.
    3. src/app/Main.java dosyasını açıp Run (Shift+F10) ile çalıştırın.

5. PAKET VE VERİ DOSYASI YAPISI
---------------------------------------------------------------------
- src/app/	  	   : Main.java (etkileşimli konsol menüsü)
- src/model/	  	   : Ürün/Robot kalıtım hiyerarşileri, arayüzler,enumlar, Sipariş
- src/service/	  	   : Generic Depo<T>, Singleton DepoYonetici, Thread/Runnable sınıfları
- src/exception/  	   : StokYetersizException (Checked), RobotKapasiteException (Unchecked)
- src/util/      	   : DosyaIslemleri, MesafeHesaplayici, Comparator sınıfları, KonsolRenk
- data/depo_kayit.csv      : Başlangıç ve güncel ürün envanteri
- data/gun_sonu_raporu.txt : Menüden üretilen gün sonu özet raporu

6. KULLANIM NOTU
---------------------------------------------------------------------
- Program açıldığında data/depo_kayit.csv dosyasında kayıtlı ürünleri otomatik yükler çıkışta güncel durumu tekrar kaydeder.
- Windows üzerinde data/depo_kayit.csv dosyası açık bırakılırsa dosya kilidi nedeniyle Menü 9 ve Menü 10 seçimlerinde yazma hatası verebilir.Program çalıştırılmadan önce dosyanın kapalı olması gerekir.
