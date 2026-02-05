/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package ok.means;

import Penyimpanan.DataSender;
import java.io.File;
import java.util.concurrent.ThreadLocalRandom;
import javax.swing.SwingUtilities;
import javax.swing.WindowConstants;

/**
 *
 * @author Dion Christian
 */
public class Simulated_Annealing {

    DataSender dataStore;
    ScatterPlotExample example;

    int iterasi = 0;
    int maksIterasi = 1000000;
    double suhuSekarang = 10000.0;
    double alpha = 0.995;
    K_Means solusi;
    // Variabel penentu nilai energi
    double energi;
    K_Means solusiTerbaik;
    double energiTerbaik;
    K_Means solusiBerikutnya;
    double energiSolusiBerikutnya;

    public void setDataReceiver(DataSender dataStore) {
        this.dataStore = dataStore;
    }

    Simulated_Annealing() {
        deleteFolder(new File("Gambar"));
    }

    public void start() {
        //        try {
        buatSolusiAwal();
        energiSolusiAwal();
        System.out.print("Solusi Awal : ");
        //cetakSolusi(solusi);
        System.out.println("Nilai energi awal : " + energi);
        System.out.println("Proses Utama Simulated Annealing");
        do {
            // Membangkitkan solusi baru
            solusiBerikutnya = kemungkinanSolusiBerikutnya(solusi);
            energiSolusiBerikutnya = hitungEnergi(solusiBerikutnya);

            // Cek apakah solusi baru memiliki energi yang lebih baik
            if (energiSolusiBerikutnya < energiTerbaik) {
                solusiTerbaik = solusiBerikutnya;
                energiTerbaik = energiSolusiBerikutnya;
                System.out.println("Iterasi ke " + iterasi + ", pada suhu " + suhuSekarang + " derajat");
                System.out.println("Solusi terbaik yang baru : ");
//                cetakSolusi(solusiTerbaik);
                System.out.println("Dengan nilai energi :" + energiTerbaik);
//                solusiTerbaik.cetakGambar(iterasi);
                mulaiScatterPlot(iterasi);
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
            dataStore.SaSuhu.setText("Sisa Iterasi : " + suhuSekarang);

        } while (iterasi < maksIterasi && suhuSekarang > 0.0001);

        System.out.println("Suhu sudah turun dan mendekati 0 derajat pada iterasi ke : " + iterasi);
        System.out.println("Solusi terbaik yang ditemukan : ");
//        cetakSolusi(solusiTerbaik);
        System.out.println("Dengan nilai energi = " + energiTerbaik);
    }

    void buatSolusiAwal() {
        solusi = new K_Means();
        solusi.setDataReceiver(dataStore);
        solusi.start();
        mulaiScatterPlot(0);
    }

    void energiSolusiAwal() {
        energi = hitungEnergi(solusi);
        solusiTerbaik = solusi;
        energiTerbaik = energi;
    }

    K_Means kemungkinanSolusiBerikutnya(K_Means solusiSekarang) {
        solusiSekarang = new K_Means();
        solusiSekarang.setDataReceiver(dataStore);
        solusiSekarang.start();
        return solusiSekarang;
    }

    double hitungEnergi(K_Means solusi) {
        double hasil = 0;
        hasil = solusi.outlier.daftarCData.size();
        return hasil;
    }

    void cetakSolusi(int[] solusi) {
    }

    public static void deleteFolder(File folder) {
        File[] files = folder.listFiles();
        if (files != null) { //some JVMs return null for empty dirs
            for (File f : files) {
                if (f.isDirectory()) {
                    deleteFolder(f);
                } else {
                    f.delete();
                }
            }
        }
//    folder.delete();
    }

    public void mulaiScatterPlot(int nama) {
        SwingUtilities.invokeLater(() -> {
            example = new ScatterPlotExample("Scatter Chart : " + nama, dataStore);
            example.setSize(800, 400);
            example.setLocationRelativeTo(null);
            example.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
            example.setVisible(true);
        });
    }
}
