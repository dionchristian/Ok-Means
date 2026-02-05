/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package ok.means;

import Penyimpanan.DataSender;
import java.io.BufferedWriter;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.io.Writer;
import java.util.Arrays;

/**
 *
 * @author Dion Christian
 */
public class OKMeans {

    DataSender dataStore;

    public OKMeans(DataSender dataStor) {
        this.dataStore = dataStor;
//        try {
//            PrintStream out = new PrintStream(new FileOutputStream("output1.txt"));
//            System.setOut(out);
//        } catch (Exception ioe) {
//            ioe.printStackTrace();
//        }
        // TODO code application logic here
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

        String txtOut = "";
        double[] nilai = new double[3];
        for (int i = 0; i < dataStore.listCluster.length; i++) {
            double tempNilai = 0;
            System.out.println("\n Cluster MEAN ke-" + i);
            for (int j = 0; j < dataStore.listCluster[i].means.length; j++) {
                tempNilai += dataStore.listCluster[i].means[j];
                System.out.println(dataStore.listCluster[i].means[j] + "\t");
            }
            nilai[i] = tempNilai / dataStore.listCluster[i].means.length;
        }
        double[] sorted = nilai;
        Arrays.sort(sorted);

        double[] hasilNilai;
        for (int i = 0; i < dataStore.listCluster.length; i++) {
            hasilNilai = new double[dataStore.listCluster.length];
            System.out.println("\n Cluster manual ke-" + i);
            for (int j = 0; j < dataStore.listCluster[i].daftarCData.size(); j++) {
                for (int k = 0; k < dataStore.listCluster[i].daftarCData.get(j).isi.length; k++) {
                    hasilNilai[k] += dataStore.listCluster[i].daftarCData.get(j).isi[k];
                }
            }
            for (int j=0; j< hasilNilai.length; j++){
                System.out.println((hasilNilai[j]/dataStore.listCluster[i].daftarCData.size()) + "\t");
            }
        }

//        String[] txtOut = new String[dataStore.data.length];
        for (int i = 0; i < dataStore.listCluster.length; i++) {
            for (int sorting = 0; sorting < nilai.length; sorting++) {
                if (sorting == 0) {
                    if (sorted[sorting] == nilai[i]) {
                        txtOut += "Kelompok Kurang Baik \n";
                    }
                } else if (sorting == 1) {
                    if (sorted[sorting] == nilai[i]) {
                        txtOut += "Kelompok Cukup \n";
                    }
                } else if (sorting == 2) {
                    if (sorted[sorting] == nilai[i]) {
                        txtOut += "Kelompok Baik \n";
                    }
                }
            }

            for (int j = 0; j < dataStore.listCluster[i].daftarCData.size(); j++) {
                if (dataStore.listCluster[i].daftarCData.get(j).status.equals("")) {
                    txtOut += "Mahasiswa dengan NIM : " + dataStore.listCluster[i].daftarCData.get(j).id + " dengan isi : " + Arrays.toString(dataStore.listCluster[i].daftarCData.get(j).isi) + "\n";
                } else {
                    txtOut += "Mahasiswa dengan NIM : " + dataStore.listCluster[i].daftarCData.get(j).id + " dengan isi : " + Arrays.toString(dataStore.listCluster[i].daftarCData.get(j).isi) + " Outlier\n";
                }
            }
            txtOut += "\n";
        }
//        System.out.println(txtOut);

        Writer writer = null;

        try {
            writer = new BufferedWriter(new OutputStreamWriter(
                    new FileOutputStream("output.txt"), "utf-8"));
            writer.write(txtOut);
        } catch (IOException ex) {
            // Report
        } finally {
            try {
                writer.close();
            } catch (Exception ex) {/*ignore*/
            }
        }

    }

}
