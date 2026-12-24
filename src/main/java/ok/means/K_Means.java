/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package ok.means;

import Jama.Matrix;
import Penyimpanan.DataSender;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;
import javax.imageio.ImageIO;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import javax.swing.WindowConstants;
import ok.means.PCA.PrincipleComponent;

/**
 *
 * @author Dion Christian
 */
public class K_Means {
//    Halaman_Utama halaman;

    DataSender dataStore;

    ArrayList<DataStore> daftarData = new ArrayList<DataStore>();
    DataStore tempData;
    int jumlahAtribut;// = atribut.length;
    int jumlahData;// = data.length;
    int jumlahCluster = 3;
    Cluster[] listCluster = new Cluster[jumlahCluster];
    Cluster outlier = new Cluster();
    static int jumlahIterasi = 100;
    String[] infoIterasi = new String[jumlahIterasi];
    int iterasi = 0;

    public void setDataReceiver(DataSender datastore) {
        this.dataStore = datastore;
    }

    void initData() {
        daftarData.clear();
        for (int i = 0; i < dataStore.data.length; i++) {
            tempData = new DataStore();
            tempData.nomor = i + 1;
            tempData.id = (dataStore.daftarNama != null
                    && i < dataStore.daftarNama.length
                    && dataStore.daftarNama[i] != null)
                    ? dataStore.daftarNama[i]
                    : String.valueOf(i + 1);
            tempData.isi = dataStore.data[i];
            tempData.status = "";
            daftarData.add(tempData);
        }
        if (!daftarData.isEmpty()) {
            jumlahAtribut = daftarData.get(0).isi.length;
        }
        jumlahData = daftarData.size();
    }

    public void applyToDataStore() {
        dataStore.listCluster = this.listCluster;
        dataStore.outlier = this.outlier;
    }

    public void runWithInitialMeans(double[][] initialMeans) {
        initData();
        if (jumlahData == 0) {
            return;
        }
        clusteringFromMeans(initialMeans, false);
    }

    public void start() {
        initData();
        if (jumlahData == 0) {
            return;
        }
        // Melakukan pengelompokkan data awal
        clustering();
        applyToDataStore();
        mulaiPCA();
//        mulaiScatterPlot();
//        cetakGambar(0);

    }

    // Fungsi untuk mengelompokkan data
    void clustering() {
        int[] indices = new int[jumlahData];
        for (int i = 0; i < jumlahData; i++) {
            indices[i] = i;
        }
        int swapCount = Math.min(jumlahCluster, jumlahData);
        for (int i = 0; i < swapCount; i++) {
            int j = ThreadLocalRandom.current().nextInt(i, jumlahData);
            int tmp = indices[i];
            indices[i] = indices[j];
            indices[j] = tmp;
        }
        double[][] initialMeans = new double[jumlahCluster][jumlahAtribut];
        for (int k = 0; k < jumlahCluster; k++) {
            int idx = indices[k % jumlahData];
            initialMeans[k] = Arrays.copyOf(daftarData.get(idx).isi, jumlahAtribut);
        }
        clusteringFromMeans(initialMeans, true);
    }

    void clusteringFromMeans(double[][] initialMeans, boolean updateProgress) {
        iterasi = 0;
        outlier.daftarCData.clear();
        for (int k = 0; k < jumlahCluster; k++) {
            Cluster temp = new Cluster();
            temp.nomor = k;
            temp.means = Arrays.copyOf(initialMeans[k], jumlahAtribut);
            listCluster[k] = temp;
        }

        int[] assignment = new int[jumlahData];
        Arrays.fill(assignment, -1);
        boolean bPindahCluster;

        // Lakukan pengulangan selama masih terjadi perpindahan data
        do {
            // Pindahkan node ke cluster lain berdasarkan jarak ke means
            bPindahCluster = updateCluster(assignment);

            // Empty-cluster rescue bila jumlah data >= jumlah cluster
            if (jumlahData >= jumlahCluster) {
                for (int k = 0; k < jumlahCluster; k++) {
                    if (listCluster[k].daftarCData.isEmpty()) {
                        int donorCluster = -1;
                        int donorIdx = -1;
                        double maxDist = -1.0;
                        for (int c = 0; c < jumlahCluster; c++) {
                            if (listCluster[c].daftarCData.size() <= 1) {
                                continue;
                            }
                            for (int j = 0; j < listCluster[c].daftarCData.size(); j++) {
                                double dist = hitungJarak(listCluster[c].daftarCData.get(j).isi, listCluster[c].means);
                                if (dist > maxDist) {
                                    maxDist = dist;
                                    donorCluster = c;
                                    donorIdx = j;
                                }
                            }
                        }
                        if (donorCluster != -1 && donorIdx != -1) {
                            DataStore moved = listCluster[donorCluster].daftarCData.remove(donorIdx);
                            listCluster[k].daftarCData.add(moved);
                            assignment[moved.nomor - 1] = k;
                            bPindahCluster = true;
                        }
                    }
                }
            }

            // Hitung kembali rata" dan centroid setiap cluster
            for (int i = 0; i < jumlahCluster; i++) {
                if (!listCluster[i].daftarCData.isEmpty()) {
                    listCluster[i].hitungMeans();
                    listCluster[i].hitungCentroid();
                } else {
                    listCluster[i].centroid = null;
                }
            }

            if (updateProgress && dataStore != null && dataStore.bar != null) {
                final int progress = iterasi;
                SwingUtilities.invokeLater(() -> dataStore.bar.setValue(progress));
            }
            iterasi++;
        } while (bPindahCluster && iterasi < jumlahIterasi);

        tandaiOutlier();
    }

    // Melakukan pengecekan apakah ada data yang harus berpindah, bila ada, kembalikan nilai true
    boolean updateCluster() {
        int[] assignment = new int[jumlahData];
        Arrays.fill(assignment, -1);
        for (int k = 0; k < jumlahCluster; k++) {
            for (DataStore data : listCluster[k].daftarCData) {
                assignment[data.nomor - 1] = k;
            }
        }
        return updateCluster(assignment);
    }

    boolean updateCluster(int[] assignment) {
        boolean bPindahCluster = false;
        // Jarak dari data ke means di setiap cluster
        double[] daftarJarak = new double[jumlahCluster];
        for (int i = 0; i < jumlahData; i++) {
            DataStore point = daftarData.get(i);
            // Hitung jarak data ke setiap cluster means
            for (int k = 0; k < jumlahCluster; k++) {
                daftarJarak[k] = hitungJarak(point.isi, listCluster[k].means);
            }

            // Menentukan Cluster baru yang memiliki jarak terpendek
            int clusterBaru = 0;
            double jarakTerpendek = daftarJarak[0];
            for (int k = 1; k < daftarJarak.length; k++) {
                if (daftarJarak[k] < jarakTerpendek) {
                    jarakTerpendek = daftarJarak[k];
                    clusterBaru = k;
                }
            }

            // Jika nilai cluster berbeda, pindahkan data
            int clusterLama = assignment[i];
            if (clusterLama != clusterBaru) {
                if (clusterLama != -1) {
                    listCluster[clusterLama].daftarCData.remove(point);
                }
                listCluster[clusterBaru].daftarCData.add(point);
                assignment[i] = clusterBaru;
                bPindahCluster = true;
            }
        }
        return bPindahCluster;
    }

    // Fungsi untuk menghitung data dari centroid
    double hitungJarak(double[] tuple, double[] vector) {
        double jumlahKuadratDariSelisih = 0.0;
        for (int j = 0; j < tuple.length; j++) {
            double diff = tuple[j] - vector[j];
            jumlahKuadratDariSelisih += diff * diff;
        }
        return Math.sqrt(jumlahKuadratDariSelisih);
    }

    public double hitungSSE() {
        double sse = 0.0;
        for (Cluster cluster : listCluster) {
            if (cluster == null || cluster.means == null) {
                continue;
            }
            for (DataStore data : cluster.daftarCData) {
                for (int j = 0; j < data.isi.length; j++) {
                    double diff = data.isi[j] - cluster.means[j];
                    sse += diff * diff;
                }
            }
        }
        return sse;
    }

    double nilaiStandardDeviation(int cluster) {
        if (listCluster[cluster].daftarCData.isEmpty()) {
            return 0.0;
        }
        double selisihDenganMean = 0.0;
        for (DataStore data : listCluster[cluster].daftarCData) {
            double jumlahKuadratDariSelisih = 0.0;
            for (int i = 0; i < data.isi.length; i++) {
                jumlahKuadratDariSelisih += Math.pow(listCluster[cluster].means[i] - data.isi[i], 2);
            }
            selisihDenganMean += jumlahKuadratDariSelisih;
        }
        return Math.sqrt(selisihDenganMean / listCluster[cluster].daftarCData.size());
    }

    double[] nilaiStandardDeviation(int cluster, boolean value) {
        double[] kembali = new double[jumlahAtribut];
        if (listCluster[cluster].daftarCData.isEmpty()) {
            return kembali;
        }
        for (DataStore data : listCluster[cluster].daftarCData) {
            for (int i = 0; i < data.isi.length; i++) {
                double diff = listCluster[cluster].means[i] - data.isi[i];
                kembali[i] += diff * diff;
            }
        }
        for (int i = 0; i < kembali.length; i++) {
            kembali[i] = Math.sqrt(kembali[i] / listCluster[cluster].daftarCData.size());
        }
        return kembali;
    }

    void tandaiOutlier() {
        outlier.daftarCData.clear();
        double[] daftarStandardDeviation = new double[listCluster.length];
        for (int i = 0; i < listCluster.length; i++) {
            if (listCluster[i].daftarCData.isEmpty()) {
                continue;
            }
            daftarStandardDeviation[i] = nilaiStandardDeviation(i) * 2.0;
            for (DataStore data : listCluster[i].daftarCData) {
                double jarakKeCentroid = hitungJarak(data.isi, listCluster[i].means);
                if (jarakKeCentroid > daftarStandardDeviation[i]) {
                    outlier.daftarCData.add(data);
                    data.status = Integer.toString(i);
                } else {
                    data.status = "";
                }
            }
        }
    }

    public void mulaiPCA() {
        double[][] matrix;
        matrix = dataStore.data;
        Matrix originalData = new Matrix(matrix);
//        originalData.print(8, 4);

        PCA pca = new PCA(matrix);

        int numComponents = pca.getNumComponents();
//        bug("There are " + numComponents + " components");
        int k = Math.min(2, numComponents);
        List<PrincipleComponent> mainComponents = pca.getDominantComponents(k);
        int counter = 1;
//        bug("Showing top " + k + " principle components.");
        for (PrincipleComponent pc : mainComponents) {
//            bug("Component " + (counter++) + ": " + pc);
        }
        Matrix features = PCA.getDominantComponentsMatrix(mainComponents);
//        bug("Feature matrix (k=" + k + ") :");
//        features.print(8, 4);

        Matrix featuresXpose = features.transpose();
//        bug("Xposed feature matrix (k=" + k + ") :");
//        featuresXpose.print(8, 4);

        double[][] matrixAdjusted = PCA.getMeanAdjusted(matrix, pca.getMeans());
        Matrix adjustedInput = new Matrix(matrixAdjusted);
//        bug("Original input adjusted by dimension means (k=" + k + ") :");
//        adjustedInput.print(8, 4);
        Matrix xformedData = featuresXpose.times(adjustedInput.transpose());
//        bug("Transformed data into PCA-space (k=" + k + ") :");
        dataStore.afterPCA = xformedData.transpose().getArray();
//        xformedData.transpose().print(8, 4);
    }

    public void mulaiScatterPlot() {
        SwingUtilities.invokeLater(() -> {
            ScatterPlotExample example = new ScatterPlotExample("Scatter Chart Example", dataStore);
            example.setSize(800, 400);
            example.setLocationRelativeTo(null);
            example.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
            example.setVisible(true);
        });
    }

    double[] getMinMax(double[][] value, int idx) {
        double max = Double.NEGATIVE_INFINITY;
        double min = Double.POSITIVE_INFINITY;
        for (int i = 0; i < value.length; i++) {
            if (min > value[i][idx]) {
                min = value[i][idx];
            }
        }
        for (int i = 0; i < value.length; i++) {
            if (max < value[i][idx]) {
                max = value[i][idx];
            }
        }
        double[] send = {min, max};
        return send;
    }

    public BufferedImage cetakGambar(int number) {
        return cetakGambar(number, new File("Gambar"));
    }

    public BufferedImage cetakGambar(int number, File outputDir) {
        if (dataStore == null || dataStore.afterPCA == null
                || dataStore.afterPCA.length == 0 || dataStore.afterPCA[0].length < 2) {
            throw new IllegalStateException("Data PCA 2D belum tersedia untuk digambar.");
        }

        double[] rangeX = getMinMax(dataStore.afterPCA, 0);
        double[] rangeY = getMinMax(dataStore.afterPCA, 1);

        int padding = 20;
        int width = Math.max(100, (int) Math.ceil(rangeX[1] - rangeX[0]) + padding * 2);
        int height = Math.max(100, (int) Math.ceil(rangeY[1] - rangeY[0]) + padding * 2);
        double offsetX = -rangeX[0] + padding;
        double offsetY = -rangeY[0] + padding;

        final BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        Graphics g = image.getGraphics();
        g.setColor(Color.white);
        for (int k = 0; k < jumlahCluster; k++) {
            // Perbaiki pewarnaan
            if (k == 0) {
                g.setColor(Color.red);
            } else if (k == 1) {
                g.setColor(Color.green);
            } else {
                g.setColor(Color.blue);
            }
            for (int j = 0; j < listCluster[k].daftarCData.size(); j++) {
                int idx = listCluster[k].daftarCData.get(j).nomor - 1;
                g.drawRect(
                        (int) Math.round(dataStore.afterPCA[idx][0] + offsetX),
                        (int) Math.round(dataStore.afterPCA[idx][1] + offsetY),
                        5, 5
                );
            }
            g.setColor(Color.white);
            if (listCluster[k].centroid != null) {
                int cidx = listCluster[k].centroid.nomor - 1;
                g.drawRect(
                        (int) Math.round(dataStore.afterPCA[cidx][0] + offsetX),
                        (int) Math.round(dataStore.afterPCA[cidx][1] + offsetY),
                        10, 10
                );
            }
        }
        for (int i = 0; i < outlier.daftarCData.size(); i++) {
            g.setColor(Color.yellow);
            int oidx = outlier.daftarCData.get(i).nomor - 1;
            int ox = (int) Math.round(dataStore.afterPCA[oidx][0] + offsetX);
            int oy = (int) Math.round(dataStore.afterPCA[oidx][1] + offsetY);
            g.drawRect(ox, oy, 5, 5);
            g.drawString(outlier.daftarCData.get(i).status, ox, oy);
        }

        try {
            File dir = (outputDir != null) ? outputDir : new File("Gambar");
            if (!dir.exists()) {
                dir.mkdirs();
            }
            File outputfile = new File(dir, "saved" + number + ".png");
            ImageIO.write(image, "png", outputfile);
        } catch (IOException e) {
            e.printStackTrace();
        }

        g.dispose();
        return image;
    }

}
