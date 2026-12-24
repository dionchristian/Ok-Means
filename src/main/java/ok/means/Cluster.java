/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package ok.means;

import java.util.ArrayList;

/**
 *
 * @author Dion Christian
 */
public class Cluster {

    int nomor;
    ArrayList<DataStore> daftarCData = new ArrayList<DataStore>();
    double[] means;
//    double angkaMeans;
    DataStore centroid;

    public void hitungMeans() {
        for (int i = 0; i < means.length; i++) {
            means[i] = 0.0;
            for (int j = 0; j < daftarCData.size(); j++) {
                means[i] += daftarCData.get(j).isi[i];
            }
            if (daftarCData.size() > 0) {
                means[i] /= daftarCData.size();
            } else {
                means[i] = 0;
            }
        }
    }

    public void hitungCentroid() {
        if (daftarCData.isEmpty()) {
            centroid = null;
            return;
        }
        double jarakTerpendek = Double.POSITIVE_INFINITY;
        centroid = null;
        for (int j = 0; j < daftarCData.size(); j++) {
            double jarakSekarang = hitungJarak(daftarCData.get(j).isi);
            if (jarakSekarang < jarakTerpendek) {
                jarakTerpendek = jarakSekarang;
                centroid = daftarCData.get(j);
            }
        }
    }

    double hitungJarak(double[] tuple) {
        double jumlahKuadratDariSelisih = 0.0;
        for (int j = 0; j < tuple.length; j++) {
            jumlahKuadratDariSelisih = jumlahKuadratDariSelisih + Math.pow((tuple[j] - means[j]), 2);
        }
        return Math.sqrt(jumlahKuadratDariSelisih);
    }
}
