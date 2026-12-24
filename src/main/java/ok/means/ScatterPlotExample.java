package ok.means;

import Penyimpanan.DataSender;
import java.awt.Color;
import javax.swing.JFrame;
import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.plot.XYPlot;
import org.jfree.chart.renderer.xy.XYItemRenderer;
import org.jfree.data.xy.XYDataset;
import org.jfree.data.xy.XYSeries;
import org.jfree.data.xy.XYSeriesCollection;

/**
 * @author imssbora
 */
public class ScatterPlotExample extends JFrame {

    private static final long serialVersionUID = 6294689542092367723L;
    DataSender dataStore;

    public ScatterPlotExample(String title, DataSender dataStore) {
        super(title);
        this.dataStore = dataStore;
        // Create dataset
        XYDataset dataset = createDataset();

        // Create chart
        JFreeChart chart = ChartFactory.createScatterPlot(
                "Comparison chart",
                "X-Axis", "Y-Axis", dataset);

        //Changes background color
        XYPlot plot = (XYPlot) chart.getPlot();
        plot.setBackgroundPaint(new Color(255, 228, 196));

        //Pewarnaan centroid
        XYItemRenderer renderer = plot.getRenderer();
        renderer.setSeriesPaint(0, Color.BLACK);
        renderer.setSeriesPaint(1, new Color(255, 255, 255, 125));

        // Create Panel
        ChartPanel panel = new ChartPanel(chart);
        setContentPane(panel);
    }

    private XYDataset createDataset() {
        XYSeriesCollection dataset = new XYSeriesCollection();
        int[] outlier = new int[dataStore.listCluster.length];
        XYSeries series0 = new XYSeries("Centroid");
        for (int i = 0; i < dataStore.listCluster.length; i++) {
            series0.add(
                    dataStore.afterPCA[dataStore.listCluster[i].centroid.nomor - 1][0],
                    dataStore.afterPCA[dataStore.listCluster[i].centroid.nomor - 1][1]
            );
        }
        dataset.addSeries(series0);
        // Outlier Detection
        series0 = new XYSeries("Outlier : " + dataStore.outlier.daftarCData.size());
        for (int i = 0; i < dataStore.outlier.daftarCData.size(); i++) {
            series0.add(
                    dataStore.afterPCA[dataStore.outlier.daftarCData.get(i).nomor - 1][0],
                    dataStore.afterPCA[dataStore.outlier.daftarCData.get(i).nomor - 1][1]
            );
            outlier[Integer.valueOf(dataStore.outlier.daftarCData.get(i).status)]+=1;
        }
        
        dataset.addSeries(series0);
        for (int i = 0; i < dataStore.listCluster.length; i++) {
            XYSeries series1 = new XYSeries("Cluster " + (dataStore.listCluster[i].nomor + 1) + " " + (((double)(dataStore.listCluster[i].daftarCData.size()-outlier[i])/dataStore.data.length)*100) + "%");
            for (int j = 0; j < dataStore.listCluster[i].daftarCData.size(); j++) {
                series1.add(
                        dataStore.afterPCA[(dataStore.listCluster[i].daftarCData.get(j).nomor - 1)][0], 
                        dataStore.afterPCA[(dataStore.listCluster[i].daftarCData.get(j).nomor - 1)][1]
                );
            }
            dataset.addSeries(series1);
        }

        //Boys (Age,weight) series
//        XYSeries series1 = new XYSeries("Boys");
//        series1.add(1, 72.9);
//        series1.add(2, 81.6);
//        series1.add(3, 88.9);
//        series1.add(4, 96);
//        series1.add(5, 102.1);
//        series1.add(6, 108.5);
//        series1.add(7, 113.9);
//        series1.add(8, 119.3);
//        series1.add(9, 123.8);
//        series1.add(10, 124.4);
//
//        dataset.addSeries(series1);
//
//        //Girls (Age,weight) series
//        XYSeries series2 = new XYSeries("Girls");
//        series2.add(1, 72.5);
//        series2.add(2, 80.1);
//        series2.add(3, 87.2);
//        series2.add(4, 94.5);
//        series2.add(5, 101.4);
//        series2.add(6, 107.4);
//        series2.add(7, 112.8);
//        series2.add(8, 118.2);
//        series2.add(9, 122.9);
//        series2.add(10, 123.4);
//
//        dataset.addSeries(series2);
        return dataset;
    }
}
