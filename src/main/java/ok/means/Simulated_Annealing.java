/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package ok.means;

import Penyimpanan.DataSender;
import java.awt.GraphicsEnvironment;
import java.io.File;
import java.util.Arrays;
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
    double suhuAwal = 10000.0;
    double suhuMin = 0.0001;
    double suhuSekarang = 10000.0;
    double alpha = 0.995;
    double[] minAttr;
    double[] maxAttr;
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

    void computeFeatureBounds() {
        if (dataStore == null || dataStore.data == null || dataStore.data.length == 0) {
            minAttr = new double[0];
            maxAttr = new double[0];
            return;
        }
        int numAttr = dataStore.data[0].length;
        minAttr = new double[numAttr];
        maxAttr = new double[numAttr];
        Arrays.fill(minAttr, Double.POSITIVE_INFINITY);
        Arrays.fill(maxAttr, Double.NEGATIVE_INFINITY);
        for (double[] row : dataStore.data) {
            for (int d = 0; d < numAttr; d++) {
                if (row[d] < minAttr[d]) {
                    minAttr[d] = row[d];
                }
                if (row[d] > maxAttr[d]) {
                    maxAttr[d] = row[d];
                }
            }
        }
    }

    public void start() {
        computeFeatureBounds();
        buatSolusiAwal();
        energiSolusiAwal();
        mulaiScatterPlot(0, solusiTerbaik);
        suhuAwal = suhuSekarang;
        double energiAwal = energi;
        double skalaSuhu = (energiAwal > 0.0) ? (0.1 * energiAwal / suhuAwal) : 1.0;

        System.out.print("Solusi Awal : ");
        //cetakSolusi(solusi);
        System.out.println("Nilai energi awal : " + energi);
        System.out.println("Proses Utama Simulated Annealing");
        do {
            // Membangkitkan solusi baru
            solusiBerikutnya = kemungkinanSolusiBerikutnya(solusi);
            energiSolusiBerikutnya = hitungEnergi(solusiBerikutnya);

            // Cek apakah solusi baru memiliki energi yang lebih baik
            if (energiSolusiBerikutnya < energiTerbaik - 1e-9) {
                solusiTerbaik = solusiBerikutnya;
                energiTerbaik = energiSolusiBerikutnya;
                System.out.println("Iterasi ke " + iterasi + ", pada suhu " + suhuSekarang + " derajat");
                System.out.println("Solusi terbaik yang baru : ");
//                cetakSolusi(solusiTerbaik);
                System.out.println("Dengan nilai energi :" + energiTerbaik);
//                solusiTerbaik.cetakGambar(iterasi);
                mulaiScatterPlot(iterasi, solusiTerbaik);
            }
            // Menentukan nilai acak sebagai pembanding penerimaan solusi baru
            double p = ThreadLocalRandom.current().nextDouble(0, 1);
            // Menghitung probabilitas penggunaan solusi baru
            double kemungkinanPenerimaanSolusiBaru = 0;
            if (energiSolusiBerikutnya < energi) {
                kemungkinanPenerimaanSolusiBaru = 1;
            } else {
                double effectiveT = Math.max(1e-12, suhuSekarang * skalaSuhu);
                kemungkinanPenerimaanSolusiBaru = Math.exp((energi - energiSolusiBerikutnya) / effectiveT);
            }
            // Jika nilai kemungkinan lebih besar dari nilai acak, maka solusi baru digunakan
            if (kemungkinanPenerimaanSolusiBaru > p) {
                solusi = solusiBerikutnya;
                energi = energiSolusiBerikutnya;
            }
            // Turunkan suhu
            suhuSekarang = suhuSekarang * alpha;
            iterasi++;
            if (dataStore.SaSuhu != null) {
                final double suhuLabel = suhuSekarang;
                SwingUtilities.invokeLater(() -> dataStore.SaSuhu.setText("Sisa Iterasi : " + suhuLabel));
            }

        } while (iterasi < maksIterasi && suhuSekarang > suhuMin);

        if (solusiTerbaik != null) {
            solusiTerbaik.applyToDataStore();
        }

        System.out.println("Suhu sudah turun dan mendekati 0 derajat pada iterasi ke : " + iterasi);
        System.out.println("Solusi terbaik yang ditemukan : ");
//        cetakSolusi(solusiTerbaik);
        System.out.println("Dengan nilai energi = " + energiTerbaik);
    }

    void buatSolusiAwal() {
        solusi = new K_Means();
        solusi.setDataReceiver(dataStore);
        solusi.start();
    }

    void energiSolusiAwal() {
        energi = hitungEnergi(solusi);
        solusiTerbaik = solusi;
        energiTerbaik = energi;
    }

    K_Means kemungkinanSolusiBerikutnya(K_Means solusiSekarang) {
        if (minAttr == null || maxAttr == null) {
            computeFeatureBounds();
        }
        int numClusters = solusiSekarang.listCluster.length;
        int numAttr = minAttr.length;
        double[][] newMeans = new double[numClusters][numAttr];
        for (int k = 0; k < numClusters; k++) {
            newMeans[k] = Arrays.copyOf(solusiSekarang.listCluster[k].means, numAttr);
        }

        double rasioSuhu = 0.0;
        if (suhuAwal > suhuMin) {
            rasioSuhu = Math.max(0.0, Math.min(1.0,
                    Math.log(Math.max(suhuSekarang, suhuMin) / suhuMin) / Math.log(suhuAwal / suhuMin)));
        }

        int targetCluster = ThreadLocalRandom.current().nextInt(numClusters);
        if (ThreadLocalRandom.current().nextDouble(0, 1) < 0.25 * rasioSuhu) {
            int randomRow = ThreadLocalRandom.current().nextInt(dataStore.data.length);
            newMeans[targetCluster] = Arrays.copyOf(dataStore.data[randomRow], numAttr);
        } else {
            double stepFactor = 0.02 + 0.30 * rasioSuhu;
            for (int d = 0; d < numAttr; d++) {
                double range = maxAttr[d] - minAttr[d];
                double delta = ThreadLocalRandom.current().nextGaussian() * stepFactor * range;
                double val = newMeans[targetCluster][d] + delta;
                if (val < minAttr[d]) {
                    val = minAttr[d];
                } else if (val > maxAttr[d]) {
                    val = maxAttr[d];
                }
                newMeans[targetCluster][d] = val;
            }
        }

        K_Means candidate = new K_Means();
        candidate.setDataReceiver(dataStore);
        candidate.runWithInitialMeans(newMeans);
        return candidate;
    }

    double hitungEnergi(K_Means solusi) {
        return solusi.hitungSSE();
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
        mulaiScatterPlot(nama, solusiTerbaik != null ? solusiTerbaik : solusi);
    }

    public void mulaiScatterPlot(int nama, K_Means snapshotSolusi) {
        if (GraphicsEnvironment.isHeadless() || snapshotSolusi == null) {
            return;
        }
        DataSender snapshot = new DataSender();
        snapshot.data = dataStore.data;
        snapshot.afterPCA = dataStore.afterPCA;
        snapshot.listCluster = Arrays.copyOf(snapshotSolusi.listCluster, snapshotSolusi.listCluster.length);
        snapshot.outlier = snapshotSolusi.outlier;

        SwingUtilities.invokeLater(() -> {
            example = new ScatterPlotExample("Scatter Chart : " + nama, snapshot);
            example.setSize(800, 400);
            example.setLocationRelativeTo(null);
            example.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
            example.setVisible(true);
        });
    }
}
