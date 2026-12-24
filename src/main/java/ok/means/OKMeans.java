/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package ok.means;

import Penyimpanan.DataSender;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;

/**
 *
 * @author Dion Christian
 */
public class OKMeans {

    DataSender dataStore;
    File outputFile;

    public OKMeans(DataSender dataStor) {
        this(dataStor, new File("output.txt"));
    }

    public OKMeans(DataSender dataStor, File outputFile) {
        this.dataStore = dataStor;
        this.outputFile = (outputFile != null) ? outputFile : new File("output.txt");
        init();
    }

    public void init() {
        Simulated_Annealing SA = new Simulated_Annealing();
        SA.setDataReceiver(dataStore);
        SA.start();
//        K_Means km = new K_Means();
//        km.setDataReceiver(dataStore);
//        km.start();
//        km.cetakGambar(0);

        int numClusters = dataStore.listCluster.length;
        double[] nilai = new double[numClusters];
        for (int i = 0; i < numClusters; i++) {
            double tempNilai = 0;
            System.out.println("\n Cluster MEAN ke-" + i);
            double[] means = dataStore.listCluster[i].means;
            if (means != null && means.length > 0) {
                for (int j = 0; j < means.length; j++) {
                    tempNilai += means[j];
                    System.out.println(means[j] + "\t");
                }
                nilai[i] = tempNilai / means.length;
            }
        }

        Integer[] clusterOrder = new Integer[numClusters];
        for (int i = 0; i < numClusters; i++) {
            clusterOrder[i] = i;
        }
        Arrays.sort(clusterOrder, (a, b) -> Double.compare(nilai[a], nilai[b]));

        double[] hasilNilai;
        for (int i = 0; i < numClusters; i++) {
            Cluster cluster = dataStore.listCluster[i];
            int numAttr = (cluster.means != null) ? cluster.means.length : 0;
            hasilNilai = new double[numAttr];
            System.out.println("\n Cluster manual ke-" + i);
            int size = cluster.daftarCData.size();
            if (size > 0 && numAttr > 0) {
                for (int j = 0; j < size; j++) {
                    double[] isi = cluster.daftarCData.get(j).isi;
                    for (int k = 0; k < isi.length; k++) {
                        hasilNilai[k] += isi[k];
                    }
                }
                for (int j = 0; j < hasilNilai.length; j++) {
                    System.out.println((hasilNilai[j] / size) + "\t");
                }
            }
        }

        StringBuilder txtOut = new StringBuilder();
        for (int rank = 0; rank < clusterOrder.length; rank++) {
            int clusterIdx = clusterOrder[rank];
            if (rank == 0) {
                txtOut.append("Kelompok Kurang Baik \n");
            } else if (rank == 1) {
                txtOut.append("Kelompok Cukup \n");
            } else if (rank == 2) {
                txtOut.append("Kelompok Baik \n");
            } else {
                txtOut.append("Kelompok ").append(rank + 1).append(" \n");
            }

            Cluster cluster = dataStore.listCluster[clusterIdx];
            for (int j = 0; j < cluster.daftarCData.size(); j++) {
                DataStore item = cluster.daftarCData.get(j);
                boolean isOutlier = item.status != null && !item.status.isEmpty();
                txtOut.append("Mahasiswa dengan NIM : ")
                        .append(item.id)
                        .append(" dengan isi : ")
                        .append(Arrays.toString(item.isi));
                if (isOutlier) {
                    txtOut.append(" Outlier");
                }
                txtOut.append("\n");
            }
            txtOut.append("\n");
        }
//        System.out.println(txtOut);

        try (Writer writer = new BufferedWriter(new OutputStreamWriter(
                new FileOutputStream(outputFile), StandardCharsets.UTF_8))) {
            writer.write(txtOut.toString());
        } catch (IOException ex) {
            ex.printStackTrace();
        }

    }

}
