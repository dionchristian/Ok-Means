/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package ok.means;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.concurrent.ThreadLocalRandom;
import javax.swing.JFrame;
import javax.swing.JPanel;
import oracle.jrockit.jfr.events.Bits;

/**
 *
 * @author Dion Christian
 */
public class K_Means {
    ArrayList<DataStore> daftarData = new ArrayList<DataStore>();
    DataStore tempData;
    String[] atribut = {"IPA", "IPS", "Bahasa"};
    double[][] data = new double[][]{
        {50, 60, 70},
        {65, 80, 73},
        {72, 70, 65},
        {83, 65, 80},
        {40, 82, 73},
        {95, 71, 85},
        {60, 74, 96},
        {75, 75, 92},
        {83, 55, 70},
        {91, 60, 65},
        {92, 91, 55},
        {76, 80, 59},
        {75, 65, 74},
        {74, 76, 89},
        {63, 79, 69},
        {58, 93, 76},
        {82, 50, 80},
        {81, 65, 88},
        {76, 74, 70},
        {77, 71, 55}};
    int jumlahAtribut = atribut.length;
    int jumlahData = data.length;
    static int jumlahCluster = 3;
    static int jumlahIterasi = 100;

    K_Means() {
        for (int i=0; i<data.length; i++){
            tempData = new DataStore();
            tempData.isi = data[i];
            daftarData.add(tempData);
        }
        System.out.println("Jumlah Atribut : " + jumlahAtribut);
        System.out.println("Jumlah Cluster : " + jumlahCluster);
        System.out.println("Jumlah Maksimum Iterasi = " + jumlahIterasi);
        System.out.println();
        // Melakukan pengelompokkan data awal
        int[] daftarCluster = cluster(data, jumlahCluster, jumlahAtribut, jumlahIterasi);

        // Menampilkan data yang sudah dikelompokkan
        System.out.println("Data yang sudah dikelompokkan :");
        System.out.println("=====================================");

        boolean[] st = new boolean[]{false, false, false};
        for (int k = 0; k < jumlahCluster; k++) {
            double[] skor = new double[jumlahCluster];
            for (int i = 0; i < jumlahData; i++) {
                if (daftarCluster[i] == k) {
                    System.out.print("Siswa " + (i + 1) + "\t");
                    for (int j = 0; j < data[i].length; j++) {
                        System.out.print(data[i][j] + " ");
                        if (st[j] == false) {
                            skor[j] += data[i][j];
                        }
                    }
                    System.out.println();
                }
            }

            double maks = Double.MIN_VALUE;
            int idxmaks = 0; //-1;
            for (int i = 0; i < jumlahCluster; i++) {
                if (maks < skor[i]) {
                    maks = skor[i];
                    idxmaks = i;
                }
            }
            System.out.println("Kelompok ini memiliki skor terbanyak pada kolom ke " + (idxmaks + 1) + ", -> kelompok data " + atribut[idxmaks]);
            System.out.println("=====================================================");
        }

        final BufferedImage image = new BufferedImage(1000, 1000,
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
        frame.setVisible(true);

        // do you drawing somewhere else, maybe a different thread
        Graphics g = image.getGraphics();
        for (int k = 0; k < jumlahCluster; k++) {
            if (k == 0) {
                g.setColor(Color.red);
            } else if (k == 1) {
                g.setColor(Color.green);
            } else {
                g.setColor(Color.blue);
            }
            for (int i = 0; i < jumlahData; i++) {
                if (daftarCluster[i] == k) {
                    g.drawRect(Bits.intValue(data[i][0])*3, Bits.intValue(data[i][1])*3, 5, 5);
                }
            }
        }
        g.dispose();
        canvas.repaint();
    }

    // Fungsi untuk mengelompokkan data
    int[] cluster(double[][] data, int jumlahCluster, int jumlahAtribut, int jumlahIterasi
    ) {
        int rnd;
        int[] daftarCluster = new int[jumlahData];

        // Random posisi awal node
        for (int i = 0; i < jumlahCluster; i++) {
            daftarCluster[i] = i;
        }

        int indeksTerakhir = -1;
        int r = indeksTerakhir;
        for (int i = jumlahCluster; i < daftarCluster.length; i++) {
            do {
                r = ThreadLocalRandom.current().nextInt(0, jumlahCluster);
            } while (r == indeksTerakhir);
            daftarCluster[i] = r;
            indeksTerakhir = r;
        }
        // Menghitung rata" setiap cluster
        double[][] means = new double[jumlahCluster][];
        for (int k = 0; k < jumlahCluster; k++) {
            means[k] = new double[jumlahAtribut];
        }

        updateMeans(data, daftarCluster, means);
        // Menghitung centroid baru pada cluster
        double[][] centroids = new double[jumlahCluster][];
//        System.out.println("=== " + daftarCluster.length);

        for (int k = 0; k < jumlahCluster; k++) {
            centroids[k] = new double[jumlahAtribut];
        }
        updateCentroids(data, daftarCluster, means, centroids);

        boolean bPindahCluster = true;
        int iCount = 0;

        // Lakukan pengulangan selama masih terjadi perpindahan data
        do {
            // Pindahkan node ke cluster lain
            bPindahCluster = updateCluster(data, daftarCluster, centroids);
            // Hitung kembali rata" setiap cluster
            updateMeans(data, daftarCluster, means);
            updateCentroids(data, daftarCluster, means, centroids);

            iCount++;
        } while (bPindahCluster == true && iCount < jumlahIterasi);

        return daftarCluster;
    }

    // Fungsi untuk menghitung nilai means setiap cluster
    void updateMeans(double[][] data, int[] daftarCluster, double[][] means
    ) {
        int jumlahCluster = means.length;

        for (int k = 0; k < means.length; k++) {
            for (int j = 0; j < means[k].length; j++) {
                means[k][j] = 0.0;
                System.out.println("Mean(" + k + ", " + j + ") = " + means[k][j]);
            }
        }
        // Matriks untuk menghitung jumlah data per cluster
        int[] jumlahDataPerCluster = new int[jumlahCluster];

        // Menghitung jumlah data di setiap cluster
        for (int i = 0; i < jumlahData; i++) {
            int cluster = daftarCluster[i];
//            System.out.println("||| " + cluster + " === " + jumlahDataPerCluster.length);
            jumlahDataPerCluster[cluster] = jumlahDataPerCluster[cluster] + 1;
            for (int j = 0; j < jumlahAtribut; j++) {
                means[cluster][j] = means[cluster][j] + data[i][j];
                System.out.println("Means (" + cluster + ") (" + j + ") = means (" + cluster + ") (" + j + ") + data(" + i + ") (" + j + ")");
                System.out.println(means[cluster][j] + " = " + means[cluster][j] + " + " + data[i][j]);
            }
        }

        // Membagi jumlah nilai dengan jumlah data pada cluster
        for (int k = 0; k < means.length; k++) {
            for (int j = 0; j < means[k].length; j++) {
                if (jumlahDataPerCluster[k] == 0) {
                    means[k][j] = 0;
                } else {
                    means[k][j] /= jumlahDataPerCluster[k];
                }
                System.out.println("means(" + k + ")(" + j + ") = means(" + k + ")(" + j + ") / jumlahDataPerCluster(" + k + ")");
                System.out.println(means[k][j] + " = " + means[k][j] + " / " + jumlahDataPerCluster[k]);
            }
        }
    }

    // Menentukan Centroid baru
    void updateCentroids(double[][] data, int[] daftarCluster, double[][] means, double[][] centroids
    ) {
        for (int k = 0; k < centroids.length; k++) {
            int jumlahAtribut = means[0].length;
            double[] centroid = new double[jumlahAtribut];

            double jarakTerpendek = Double.MAX_VALUE;
            for (int i = 0; i < jumlahData; i++) {
                int c = daftarCluster[i];
                if (c != k) {
                    // Menghitung setiap jarak data dengan centroid yang ada
                    double jarakSekarang = hitungJarak(data[i], means[k]);
                    // Bila jarak yang didapat lebih kecil dari jarak terpendek, pindahkan data
                    if (jarakSekarang < jarakTerpendek) {
                        jarakTerpendek = jarakSekarang;
                        for (int j = 0; j < centroid.length; j++) {
                            centroid[j] = data[i][j];
                            System.out.println("centroid(" + j + ") = data(" + i + ")(" + j + ")");
                            System.out.println(centroid[j] + " = " + data[i][j]);
                        }
                    }
                }
            }
            centroids[k] = centroid;
            System.out.println("Centroids(" + k + ") = centroid \t" + Arrays.toString(centroid));
        }
    }

    // Melakukan pengecekan apakah ada data yang harus berpindah, bila ada, kembalikan nilai true
    boolean updateCluster(double[][] data, int[] daftarCluster, double[][] centroids
    ) {
        int jumlahCluster = centroids.length;
        boolean bPidahCluter = false;

        // Jarak dari data ke centroid di setiap cluster
        double[] daftarJarak = new double[jumlahCluster];
        for (int i = 0; i < jumlahData; i++) {
            // Hitung jarak data ke setiap centroid
            for (int k = 0; k < jumlahCluster; k++) {
                daftarJarak[k] = hitungJarak(data[i], centroids[k]);
            }

            // Menentukan Cluster baru yang memiliki jarak terpendek
            int clusterBaru = 0;
            double jarakTerpendek = daftarJarak[0];
            for (int k = 0; k < daftarJarak.length; k++) {
                if (daftarJarak[k] < jarakTerpendek) {
                    jarakTerpendek = daftarJarak[k];
                    clusterBaru = k;
                    System.out.println("Jarak terpendek baru " + jarakTerpendek);
                }
            }

            // Jika nilai cluster berbeda, pindahkan data
            if (clusterBaru != daftarCluster[i]) {
                bPidahCluter = true;
                daftarCluster[i] = clusterBaru;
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
        System.out.println(Math.sqrt(jumlahKuadratDariSelisih));
        return Math.sqrt(jumlahKuadratDariSelisih);
    }
}
