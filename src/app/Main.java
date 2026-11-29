package app;

import exception.RobotKapasiteException;
import exception.StokYetersizException;
import model.Urun;
import model.ElektronikUrun;
import model.GidaUrunu;
import model.PaketlemeRobotu;
import model.Robot;
import model.Siparis;
import model.TasimaRobotu;
import service.SimulasyonThread;
import service.DepoYonetici;
import service.RobotSarjThread;
import util.AgirligaGoreKiyasla;
import util.DosyaIslemleri;
import util.KonsolRenk;
import util.FiyataGoreKiyasla;

import java.util.Scanner;
import java.util.List;
import java.util.InputMismatchException;
import java.util.Comparator;
import java.util.Collections;
import java.util.ArrayList;
import java.time.LocalDate;
import java.io.IOException;

public class Main {
    public static void main(String[] args) {
        System.out.println("----------------- GOREV YONETIMI -----------------");
        System.out.println("1 - Depoya Yeni Urun ve Raf Ekleme");
        System.out.println("2 - Urunleri Listeme, Arama, Guncelleme ve Silme");
        System.out.println("3 - Filoya Tasima ve Paketleme Robotu Ekleme, Durumlarini Izleme");
        System.out.println("4 - Siparis Olusturma");
        System.out.println("5 - Es Zamanli Tasima Simulasyonunu Baslatma");
        System.out.println("6 - Urunlerin Raftan Paketleme Alanina Tasinmasini ve Paketlenmesini Takip Etme");
        System.out.println("7 - Dusuk Bataryali Robotlari Sarja Gonder");
        System.out.println("8 - Urunleri Fiyat, Agirlik ve Son Kullanma Tarihine Gore Sirala");
        System.out.println("9 - Depo ve Filo Verilerini Dosyaya Kaydetme, Acilista Yukleme ve Gun Sonu Raporu Olusturma");
        System.out.println("10 - Sistemden Cik");
    }
}

