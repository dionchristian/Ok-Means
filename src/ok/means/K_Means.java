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
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;
import javax.imageio.ImageIO;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import javax.swing.WindowConstants;
import ok.means.PCA.PrincipleComponent;
import static oracle.jrockit.jfr.events.Bits.intValue;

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

    public void start() {
        for (int i = 0; i < dataStore.data.length; i++) {
            tempData = new DataStore();
            tempData.nomor = i + 1;
            tempData.isi = dataStore.data[i];
            daftarData.add(tempData);
        }
        jumlahAtribut = daftarData.get(0).isi.length;
        jumlahData = daftarData.size();
        // Melakukan pengelompokkan data awal
        clustering();
        dataStore.listCluster = this.listCluster;
        dataStore.outlier = this.outlier;
        mulaiPCA();
//        mulaiScatterPlot();
//        cetakGambar(0);

    }

    // Fungsi untuk mengelompokkan data
    void clustering() {
        int rnd;
        int[] daftarCluster = new int[jumlahData];

        // Random posisi awal node
        for (int i = 0; i < jumlahCluster; i++) {
            Cluster temp = new Cluster();
            listCluster[i] = temp;
            listCluster[i].nomor = i;
            listCluster[i].daftarCData.add(daftarData.get(i));
        }

        int indeksTerakhir = -1;
        int r = indeksTerakhir;
        for (int i = jumlahCluster; i < daftarCluster.length; i++) {
            do {
                r = ThreadLocalRandom.current().nextInt(0, jumlahCluster);
            } while (r == indeksTerakhir);
            listCluster[r].daftarCData.add(daftarData.get(i));
            indeksTerakhir = r;
        }

        for (int k = 0; k < jumlahCluster; k++) {
            listCluster[k].means = new double[jumlahAtribut];
        }
        boolean bPindahCluster = true;

        // Lakukan pengulangan selama masih terjadi perpindahan data
        do {
            // Hitung kembali rata" setiap cluster
            for (int i = 0; i < jumlahCluster; i++) {
                listCluster[i].hitungMeans();
                listCluster[i].hitungCentroid();
            }
            // Pindahkan node ke cluster lain
            bPindahCluster = updateCluster();
            tandaiOutlier();

            dataStore.bar.setValue(iterasi);
            iterasi++;
        } while (bPindahCluster == true && iterasi < jumlahIterasi);
    }

    // Melakukan pengecekan apakah ada data yang harus berpindah, bila ada, kembalikan nilai true
    boolean updateCluster() {
        boolean bPidahCluter = false;
        // Jarak dari data ke centroid di setiap cluster
        double[] daftarJarak = new double[jumlahCluster];
        double[] daftarStandardDeviation = new double[jumlahCluster];
        for (int i = 0; i < jumlahData; i++) {
            // Hitung jarak data ke setiap centroid
            for (int k = 0; k < jumlahCluster; k++) {
                daftarJarak[k] = hitungJarak(daftarData.get(i).isi, listCluster[k].centroid.isi);
            }

            // Menentukan Cluster baru yang memiliki jarak terpendek
            int clusterBaru = 0;
            double jarakTerpendek = daftarJarak[0];
            for (int k = 0; k < daftarJarak.length; k++) {
                if (daftarJarak[k] < jarakTerpendek) {
                    jarakTerpendek = daftarJarak[k];
                    clusterBaru = k;
                }
            }

            // Jika nilai cluster berbeda, pindahkan data
            boolean sudahPindah = false;
            for (int j = 0; j < jumlahCluster; j++) {
                for (int k = 0; k < listCluster[j].daftarCData.size(); k++) {
                    if (daftarData.get(i).nomor == listCluster[j].daftarCData.get(k).nomor) {
                        if (clusterBaru != j) {
                            bPidahCluter = true;
                            sudahPindah = true;
                            listCluster[clusterBaru].daftarCData.add(listCluster[j].daftarCData.get(k));
                            listCluster[j].daftarCData.remove(k);
                            break;
                        }
                    }

                }
                if (sudahPindah) {
                    break;
                }
            }
        }
        return bPidahCluter;
    }

    // Fungsi untuk menghitung data dari centroid
    double hitungJarak(double[] tuple, double[] vector
    ) {
        double jumlahKuadratDariSelisih = 0.0;
        for (int j = 0; j < tuple.length; j++) {
            jumlahKuadratDariSelisih = jumlahKuadratDariSelisih + Math.pow((tuple[j] - vector[j]), 2);
        }
        return Math.sqrt(jumlahKuadratDariSelisih);
    }

    double nilaiStandardDeviation(int cluster) {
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
        double selisihDenganMean = 0.0;
        double[] kembali = new double[listCluster[cluster].daftarCData.get(0).isi.length];
        for (DataStore data : listCluster[cluster].daftarCData) {
            double jumlahKuadratDariSelisih = 0.0;
            for (int i = 0; i < data.isi.length; i++) {
                jumlahKuadratDariSelisih += Math.pow(listCluster[cluster].means[i] - data.isi[i], 2);
                kembali[i] += jumlahKuadratDariSelisih;
            }
            selisihDenganMean += jumlahKuadratDariSelisih;
        }
        for (int i = 0; i < kembali.length; i++) {
            kembali[i] = Math.sqrt(kembali[i] / listCluster[cluster].daftarCData.size());
        }
        return kembali;
    }

    void tandaiOutlier() {
        outlier.daftarCData.clear();
        double[] daftarStandardDeviation = new double[listCluster.length];
        double jarakKeCentroid = 0.0;
        for (int i = 0; i < listCluster.length; i++) {
            daftarStandardDeviation[i] = nilaiStandardDeviation(i);
            for (DataStore data : listCluster[i].daftarCData) {
                jarakKeCentroid = hitungJarak(data.isi, listCluster[i].centroid.isi) * 2;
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
        int k = 2;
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
        double max = Double.MIN_VALUE;
        double min = Double.MAX_VALUE;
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
        double[] rangeX = getMinMax(dataStore.afterPCA, 0);
        double[] rangeY = getMinMax(dataStore.afterPCA, 1);

        final BufferedImage image = new BufferedImage((int) Math.ceil(rangeX[1]), (int) Math.ceil(rangeY[1]),
                BufferedImage.TYPE_INT_RGB);
        JPanel canvas = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                g.drawImage(image, 0, 0, this);
            }
        };
        JFrame frame = new JFrame();
        frame.setLayout(new BorderLayout());   // <== make panel fill frame
        frame.add(canvas, BorderLayout.CENTER);
        frame.setSize(500, 500);
//        frame.setVisible(true);

        // do you drawing somewhere else, maybe a different thread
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
                g.drawRect(
                        intValue(Math.ceil(dataStore.afterPCA[listCluster[k].daftarCData.get(j).nomor - 1][0])),
                        intValue(Math.ceil(dataStore.afterPCA[listCluster[k].daftarCData.get(j).nomor - 1][1])),
                        5, 5
                );
//                g.drawRect(intValue(listCluster[k].daftarCData.get(j).isi[0] * 10), intValue(listCluster[k].daftarCData.get(j).isi[1] * 10), 5, 5);
            }
            g.setColor(Color.white);
//            g.drawRect(intValue(listCluster[k].centroid.isi[0] * 10) - 5, intValue(listCluster[k].centroid.isi[1] * 10) - 5, 10, 10);
            g.drawRect(
                    intValue(Math.ceil(dataStore.afterPCA[listCluster[k].centroid.nomor - 1][0])),
                    intValue(Math.ceil(dataStore.afterPCA[listCluster[k].centroid.nomor - 1][0])),
                    10, 10
            );
        }
        for (int i = 0; i < outlier.daftarCData.size(); i++) {
            g.setColor(Color.yellow);
            g.drawRect(
                    intValue(Math.ceil(dataStore.afterPCA[outlier.daftarCData.get(i).nomor - 1][0])),
                    intValue(Math.ceil(dataStore.afterPCA[outlier.daftarCData.get(i).nomor - 1][1])),
                    5, 5
            );
            g.drawString(
                    outlier.daftarCData.get(i).status,
                    intValue(Math.ceil(dataStore.afterPCA[outlier.daftarCData.get(i).nomor - 1][0])),
                    intValue(Math.ceil(dataStore.afterPCA[outlier.daftarCData.get(i).nomor - 1][1]))
            );
//            g.drawString(outlier.daftarCData.get(i).status, intValue(outlier.daftarCData.get(i).isi[0]) * 10, intValue(outlier.daftarCData.get(i).isi[1]) * 10 + 5);
        }
//        BufferedImage dbi = new BufferedImage(image.getWidth(), image.getHeight(), BufferedImage.TYPE_INT_RGB);
//        Graphics2D g2d = dbi.createGraphics();
//        AffineTransform at = AffineTransform.getScaleInstance(100, 100);
//        g2d.drawRenderedImage(image, at);
//        canvas.paintAll(g2d);

        try {
            // retrieve image
            File outputfile = new File("Gambar\\saved" + number + ".png");
            ImageIO.write(image, "png", outputfile);
        } catch (IOException e) {

        }

        g.dispose();
        canvas.repaint();
        return image;
    }

}
