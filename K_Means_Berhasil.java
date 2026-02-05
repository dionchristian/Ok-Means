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
import java.io.File;
import java.io.IOException;
import java.nio.charset.Charset;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;
import javax.imageio.ImageIO;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import oracle.jrockit.jfr.events.Bits;
import static oracle.jrockit.jfr.events.Bits.intValue;

/**
 *
 * @author Dion Christian
 */
public class K_Means {

    ArrayList<DataStore> daftarData = new ArrayList<DataStore>();
    DataStore tempData;
    String[] atribut = {"IPA", "IPS", "Bahasa"};
//    double[][] data = new double[][]{
//        {50, 60, 70},
//        {65, 80, 73},
//        {72, 70, 65},
//        {83, 65, 80},
//        {40, 82, 73},
//        {95, 71, 85},
//        {60, 74, 96},
//        {75, 75, 92},
//        {83, 55, 70},
//        {91, 60, 65},
//        {92, 91, 55},
//        {76, 80, 59},
//        {75, 65, 74},
//        {74, 76, 89},
//        {63, 79, 69},
//        {58, 93, 76},
//        {82, 50, 80},
//        {81, 65, 88},
//        {76, 74, 70},
//        {77, 71, 55}};
    double[][] data;
    int jumlahAtribut;// = atribut.length;
    int jumlahData;// = data.length;
    static int jumlahCluster = 3;
    Cluster[] listCluster = new Cluster[jumlahCluster];
    Cluster outlier = new Cluster();
    static int jumlahIterasi = 100;
    String [] infoIterasi = new String[jumlahIterasi];
    int iterasi = 0;

    K_Means(String dir) {
        List<String> list = new ArrayList<String>();
        File file = new File(dir);
        if (file.exists()) {
            try {
                list = Files.readAllLines(file.toPath(), Charset.defaultCharset());
            } catch (IOException ex) {
                ex.printStackTrace();
            }
            if (list.isEmpty()) {
                return;
            }
        }
        int baris = 0;
        data = new double[list.size()][2];
        for (String line : list) {
            String[] res = line.split(",");
            data[baris][0] = Double.parseDouble(res[0]);
            data[baris][1] = Double.parseDouble(res[1]);
            baris++;
        }

        for (int i = 0; i < data.length; i++) {
            for (int j = 0; j < data[0].length; j++) {
                System.out.print(data[i][j] + " ");
            }
            System.out.println();
        }

        for (int i = 0; i < data.length; i++) {
            tempData = new DataStore();
            tempData.nomor = i + 1;
            tempData.isi = data[i];
            daftarData.add(tempData);
        }
        jumlahAtribut = daftarData.get(0).isi.length;
        jumlahData = daftarData.size();
        System.out.println("Jumlah Atribut : " + jumlahAtribut);
        System.out.println("Jumlah Cluster : " + jumlahCluster);
        System.out.println("Jumlah Maksimum Iterasi = " + jumlahIterasi);
        System.out.println();
        // Melakukan pengelompokkan data awal
        int[] daftarCluster = clustering();

        // Menampilkan data yang sudah dikelompokkan
        System.out.println("Data yang sudah dikelompokkan :");
        System.out.println("=====================================");

        for (int i = 0; i < jumlahCluster; i++) {
            System.out.println("Cluster ke-" + (i + 1));
            for (int j = 0; j < listCluster[i].daftarCData.size(); j++) {
                System.out.println("Siswa ke-" + listCluster[i].daftarCData.get(j).nomor + "\t" + Arrays.toString(listCluster[i].daftarCData.get(j).isi));
            }
            System.out.println("Dengan Centroid data dengan nomor : " + listCluster[i].centroid.nomor);
            System.out.println();
            System.out.println("=======================================================");
            System.out.println("Cluster ke : " + i + " Memiliki nilai Standard Deviation sebesar : " + nilaiStandardDeviation(i));
            System.out.println("=======================================================");
        }
//==============================================================================================================
//        cetakGambar(999);
    }

    public void cetakGambar(int number) {
        final BufferedImage image = new BufferedImage(1100, 1100,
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
//        g.setColor(Color.white);
//        g.fillRect(0, 0, image.getWidth(), image.getHeight());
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
//                g.drawRect(intValue(listCluster[k].daftarCData.get(j).isi[0] / 1000), intValue(listCluster[k].daftarCData.get(j).isi[1] / 1000), 1, 1);
                g.drawRect(intValue(listCluster[k].daftarCData.get(j).isi[0] * 10), intValue(listCluster[k].daftarCData.get(j).isi[1] * 10), 5, 5);
//                g.drawLine(intValue(listCluster[k].daftarCData.get(j).isi[0] * 10), intValue(listCluster[k].daftarCData.get(j).isi[1] * 10), intValue(listCluster[k].centroid.isi[0] * 10), intValue(listCluster[k].centroid.isi[1] * 10));
//                g.drawString(Integer.toString(listCluster[k].daftarCData.get(j).nomor), intValue(listCluster[k].daftarCData.get(j).isi[0] * 10), intValue(listCluster[k].daftarCData.get(j).isi[1] * 10));
            }
//            g.drawOval(intValue(listCluster[k].centroid.isi[0] - intValue(nilaiStandardDeviation(k)) / 2) * 10, intValue(listCluster[k].centroid.isi[1] - intValue(nilaiStandardDeviation(k)) / 2) * 10, intValue(nilaiStandardDeviation(k, true)[0]) * 10, intValue(nilaiStandardDeviation(k, true)[1]) * 10);
//            g.drawOval(intValue(listCluster[k].centroid.isi[0] * 10)-intValue(nilaiStandardDeviation(k)), intValue(listCluster[k].centroid.isi[0] * 10)-intValue(nilaiStandardDeviation(k)), 2*intValue(nilaiStandardDeviation(k)), 2*intValue(nilaiStandardDeviation(k)));
            g.setColor(Color.white);
//            g.fillRect(intValue(listCluster[k].centroid.isi[0] / 1000), intValue(listCluster[k].centroid.isi[1] / 1000), 10, 10);
            g.drawRect(intValue(listCluster[k].centroid.isi[0] * 10) - 5, intValue(listCluster[k].centroid.isi[1] * 10) - 5, 10, 10);

        }
        for (int i = 0; i < outlier.daftarCData.size(); i++) {
            g.setColor(Color.yellow);
            g.drawString("X", intValue(outlier.daftarCData.get(i).isi[0]) * 10, intValue(outlier.daftarCData.get(i).isi[1]) * 10+5);
        }
        try {
            // retrieve image
            File outputfile = new File("Gambar\\saved" + number + ".png");
            ImageIO.write(image, "png", outputfile);
        } catch (IOException e) {
        }

        g.dispose();
        canvas.repaint();
    }

    // Fungsi untuk mengelompokkan data
    int[] clustering() {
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
//        for (int i = 0; i < daftarCluster.length; i++) {
        for (int i = jumlahCluster; i < daftarCluster.length; i++) {
            do {
                r = ThreadLocalRandom.current().nextInt(0, jumlahCluster);
            } while (r == indeksTerakhir);
            listCluster[r].daftarCData.add(daftarData.get(i));
            indeksTerakhir = r;
        }

        for (int k = 0; k < jumlahCluster; k++) {
            listCluster[k].means = new double[jumlahAtribut];
            listCluster[k].hitungMeans();
            listCluster[k].hitungCentroid();
        }
        tandaiOutlier();
        boolean bPindahCluster = true;

        cetakGambar(0);
        // Lakukan pengulangan selama masih terjadi perpindahan data
        do {
            // Pindahkan node ke cluster lain
            bPindahCluster = updateCluster();
            System.out.println("Iterasi ke-" + iterasi);
            System.out.println("============================================================");
            cetakGambar(iterasi);
            // Hitung kembali rata" setiap cluster
            for (int i = 0; i < jumlahCluster; i++) {
                listCluster[i].hitungMeans();
                listCluster[i].hitungCentroid();
            }
            tandaiOutlier();

            iterasi++;
        } while (bPindahCluster == true && iterasi < jumlahIterasi);

        return daftarCluster;
    }

    // Melakukan pengecekan apakah ada data yang harus berpindah, bila ada, kembalikan nilai true
    boolean updateCluster() {
        boolean bPidahCluter = false;
//        outlier.daftarCData.clear();
        // Jarak dari data ke centroid di setiap cluster
        double[] daftarJarak = new double[jumlahCluster];
        double[] daftarStandardDeviation = new double[jumlahCluster];
        for (int i = 0; i < jumlahData; i++) {
            // Hitung jarak data ke setiap centroid
            for (int k = 0; k < jumlahCluster; k++) {
                System.out.print("Hitung jarak data " + (i + 1) + " dengan centroid ke : " + k + " = ");
                daftarJarak[k] = hitungJarak(daftarData.get(i).isi, listCluster[k].centroid.isi);
//                daftarStandardDeviation[k] = nilaiStandardDeviation(k);
            }

            // Menentukan Cluster baru yang memiliki jarak terpendek
            int clusterBaru = 0;
            double jarakTerpendek = daftarJarak[0];
            for (int k = 0; k < daftarJarak.length; k++) {
                if (daftarJarak[k] < jarakTerpendek) {
                    jarakTerpendek = daftarJarak[k];
                    clusterBaru = k;
                    System.out.println("Jarak terpendek baru " + jarakTerpendek);
                    System.out.println();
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
//                        if (jarakTerpendek>daftarStandardDeviation[j]){
//                            outlier.daftarCData.add(daftarData.get(i));
//                        }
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
        System.out.println(Math.sqrt(jumlahKuadratDariSelisih));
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
//        System.out.println("=======================================================");
//        System.out.println("Cluster ke : " + cluster + " Memiliki nilai Standard Deviation sebesar : " + Math.sqrt(selisihDenganMean)/listCluster[cluster].daftarCData.size());
//        System.out.println("=======================================================");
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
//        System.out.println("=======================================================");
//        System.out.println("Cluster ke : " + cluster + " Memiliki nilai Standard Deviation sebesar : " + Math.sqrt(selisihDenganMean)/listCluster[cluster].daftarCData.size());
//        System.out.println("=======================================================");
        return kembali;
    }

    void tandaiOutlier() {
        outlier.daftarCData.clear();
        double[] daftarStandardDeviation = new double[listCluster.length];
        double jarakKeCentroid = 0.0;
        System.out.println("=======================================================");
        System.out.println("=======================================================");
        System.out.println("=======================================================");
        for (int i = 0; i < listCluster.length; i++) {
            daftarStandardDeviation[i] = nilaiStandardDeviation(i) * 2;
            System.out.println("\nNilai Standard Deviation pada Cluster ke-" + i + " : " + daftarStandardDeviation[i]);
            for (DataStore data : listCluster[i].daftarCData) {
                jarakKeCentroid = hitungJarak(data.isi, listCluster[i].centroid.isi);
                System.out.println("Data dengan nomor : " + data.nomor + " ke centoid adalah : " + jarakKeCentroid);
                if (jarakKeCentroid > daftarStandardDeviation[i]) {
                    outlier.daftarCData.add(data);
                }
            }
        }

        System.out.println("=======================================================");
        System.out.println("=======================================================");
        System.out.println("=======================================================");
    }
}
