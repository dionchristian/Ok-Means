/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package ok.means;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.concurrent.ThreadLocalRandom;

/**
 *
 * @author Dion Christian
 */
public class Simulated_Annealing {

    ArrayList<Karyawan> listKaryawan = new ArrayList<Karyawan>();
    Karyawan temp;
    private double rnd;
    // Inisialisasi Data Awal
    int jumlahKaryawan = 15;
    double[][] data = new double[][]{
        {15, 7, 5, 0, 0, 0},
        {0, 3, 9, 7, 0, 0},
        {0, 0, 7, 11, 7, 0},
        {0, 0, 0, 13, 3, 9},
        {5, 0, 0, 0, 5, 5},
        {13, 1, 5, 1, 2, 6},
        {2, 10, 4, 4, 7, 10},
        {9, 6, 1, 13, 3, 12},
        {6, 15, 10, 6, 5, 11},
        {2, 1, 8, 13, 9, 15},
        {5, 8, 9, 11, 3, 11},
        {11, 14, 9, 10, 6, 12},
        {1, 15, 14, 11, 12, 5},
        {9, 5, 8, 15, 8, 10},
        {1, 9, 4, 1, 1, 6}};
    int jumlahPekerjaan = 6;
    String[] pekerjaan = {"menggoreng", "merebus", "mencetak", "menyaring", "mencuci", "memotong"};
    int iterasi = 0;
    int maksIterasi = 1000000;
    double suhuSekarang = 10000.0;
    double alpha = 0.995;
    int[] solusi = new int[jumlahPekerjaan - 1];
    // Variabel penentu nilai energi
    double energi;
    int[] solusiTerbaik;
    double energiTerbaik;
    int[] solusiBerikutnya;
    double energiSolusiBerikutnya;

    Simulated_Annealing() {
        for (int i = 0; i < data.length; i++) {
            temp = new Karyawan();
            temp.nomor = i;
            temp.pekerjaan = data[i];
            listKaryawan.add(temp);
        }
//        try {
        rnd = ThreadLocalRandom.current().nextDouble(0, 1);
        buatSolusiAwal();
        energiSolusiAwal();
        System.out.print("Solusi Awal : ");
        cetakSolusi(solusi);
        System.out.println("Nilai energi awal : " + energi);
        System.out.println("Proses Utama Simulated Annealing");
        do {
            // Membangkitkan solusi baru
            solusiBerikutnya = kemungkinanSolusiBerikutnya(solusi, data);
            energiSolusiBerikutnya = hitungEnergi(solusiBerikutnya, data);

            // Cek apakah solusi baru memiliki energi yang lebih baik
            if (energiSolusiBerikutnya < energiTerbaik) {
                solusiTerbaik = solusiBerikutnya;
                energiTerbaik = energiSolusiBerikutnya;
                System.out.println("Iterasi ke " + iterasi + ", pada suhu " + suhuSekarang + " derajat");
                System.out.println("Solusi terbaik yang baru : ");
                cetakSolusi(solusiTerbaik);
                System.out.println("Dengan nilai energi :" + energiTerbaik);
            }
            // Menentukan nilai acak sebagai pembanding penerimaan solusi baru
            double p = ThreadLocalRandom.current().nextDouble(0, 1);
            // Menghitung probabilitas penggunaan solusi baru
            double kemungkinanPenerimaanSolusiBaru = 0;
            if (energiSolusiBerikutnya < energi) {
                kemungkinanPenerimaanSolusiBaru = 1;
            } else {
                kemungkinanPenerimaanSolusiBaru = Math.exp((energi - energiSolusiBerikutnya) / suhuSekarang);
            }
            // Juka nilai kemungkinan lebih besar dari nilai acak, maka solusi baru digunakan
            if (kemungkinanPenerimaanSolusiBaru > p) {
                solusi = solusiBerikutnya;
                energi = energiSolusiBerikutnya;
            }
            // Turunkan suhu
            suhuSekarang = suhuSekarang * alpha;
            iterasi++;
        } while (iterasi < maksIterasi && suhuSekarang > 0.0001);

        System.out.println("Suhu sudah turun dan mendekati 0 derajat pada iterasi ke : " + iterasi);
        System.out.println("Solusi terbaik yang ditemukan : ");
        cetakSolusi(solusiTerbaik);
        System.out.println("Dengan nilai energi = " + energiTerbaik);

        // Cetak solusi
        for (int t = 0; t < solusiTerbaik.length - 1; t++) {
            int w = solusiTerbaik[t];
            System.out.println("Pekerjaan " + pekerjaan[t] + " diberikan kepada karyawan " + w + " dengan waktu " + data[w][t] + " menit");
        }
//        } catch (Exception e) {
//            System.out.println(e);
//        }
    }

    void buatSolusiAwal() {
        for (int t = 0; t < jumlahPekerjaan - 1; t++) {
            int w = ThreadLocalRandom.current().nextInt(0, jumlahKaryawan);
            do {
                w++;
                if (w > jumlahKaryawan - 1) {
                    w = 0;
                }
            } while (data[w][t] == 0.0);
            solusi[t] = w;
        }
    }

    void energiSolusiAwal() {
        energi = hitungEnergi(solusi, data);
        solusiTerbaik = solusi;
        energiTerbaik = energi;
    }

    int[] kemungkinanSolusiBerikutnya(int[] solusiSekarang, double[][] data) {
        int jumlahKaryawan = data.length;
        int jumlahPekerjaan = data[0].length;
        int[] solusi = new int[jumlahPekerjaan - 1];

        int pekerjaan = ThreadLocalRandom.current().nextInt(0, jumlahPekerjaan - 1);
        int karyawan = ThreadLocalRandom.current().nextInt(0, jumlahKaryawan);

        do {
            karyawan++;
            if (karyawan > jumlahKaryawan - 1) {
                karyawan = 0;
            }
        } while (data[karyawan][pekerjaan] == 0.0);

        System.arraycopy(solusi, 0, solusiSekarang, 0, solusi.length);
        if (pekerjaan > solusi.length) {
            System.out.println(pekerjaan + " ||| " + solusi.length);
        } else {
            solusi[pekerjaan] = karyawan;
        }
        return solusi;
    }

    double hitungEnergi(int[] solusi, double[][] data) {
        double hasil = 0;
        for (int t = 0; t < solusi.length - 1; t++) {
            int karyawan = solusi[t];
            double waktu = data[karyawan][t];
            hasil += waktu;
        }

        int jumlahKaryawan = data.length;
        int[] jumlahPekerjaan = new int[jumlahKaryawan - 1];
        for (int t = 0; t < solusi.length - 1; t++) {
            int karyawan = solusi[t];
//            try{
            if (karyawan >= jumlahPekerjaan.length) {
                System.out.println(karyawan + " === " + jumlahPekerjaan.length);
            } else {
                jumlahPekerjaan[karyawan] += 1;
                if (jumlahPekerjaan[karyawan] > 1) {
                    hasil += 5;
                }
            }
//            }catch(Exception e){
//                System.out.println(e);
//                System.out.println(karyawan + " === " + jumlahPekerjaan.length);
//            }

        }
        return hasil;
    }

    void cetakSolusi(int[] solusi) {
        for (int i = 0; i < solusi.length - 1; i++) {
            System.out.print(solusi[i] + " ");
        }
        System.out.println();
    }
}
