package ok.means;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.io.IOException;
import java.nio.file.FileAlreadyExistsException;
import java.nio.file.Path;
import java.util.concurrent.ExecutionException;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JSplitPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;
import javax.swing.SwingWorker;
import javax.swing.filechooser.FileNameExtensionFilter;
import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.data.xy.XYSeries;
import org.jfree.data.xy.XYSeriesCollection;

final class Desktop extends JFrame {
    private final JTextField inputField = new JTextField(34);
    private final JCheckBox header = new JCheckBox("First row is a header");
    private final JSpinner idColumn = new JSpinner(new SpinnerNumberModel(0, 0, Integer.MAX_VALUE, 1));
    private final JSpinner clusters = new JSpinner(new SpinnerNumberModel(3, 1, Integer.MAX_VALUE, 1));
    private final JSpinner steps = new JSpinner(new SpinnerNumberModel(50, 0, Integer.MAX_VALUE, 1));
    private final JTextField seed = new JTextField("42", 8);
    private final JComboBox<Clustering.Method> method = new JComboBox<>(Clustering.Method.values());
    private final JCheckBox ranked = new JCheckBox("Rank three clusters by score");
    private final JButton run = new JButton("Run clustering");
    private final JButton export = new JButton("Export assignments");
    private final JLabel status = new JLabel("Choose a CSV or Excel file to begin.");
    private final JTextArea summary = new JTextArea();
    private final JPanel chart = new JPanel(new BorderLayout());
    private Analysis analysis;

    Desktop() {
        super("Ok-Means");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(760, 525));

        JPanel content = new JPanel(new BorderLayout(0, 12));
        content.setBorder(BorderFactory.createEmptyBorder(12, 14, 12, 14));
        content.add(inputs(), BorderLayout.NORTH);

        chart.add(new JLabel("PCA plot", JLabel.CENTER), BorderLayout.CENTER);
        summary.setEditable(false);
        summary.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        JScrollPane summaryPane = new JScrollPane(summary);
        summaryPane.setBorder(BorderFactory.createTitledBorder("Cluster summary"));
        summaryPane.setPreferredSize(new Dimension(260, 300));
        JSplitPane results = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, chart, summaryPane);
        results.setResizeWeight(0.73);
        content.add(results, BorderLayout.CENTER);

        JPanel footer = new JPanel(new BorderLayout());
        footer.add(status, BorderLayout.CENTER);
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        actions.add(export);
        actions.add(run);
        footer.add(actions, BorderLayout.EAST);
        content.add(footer, BorderLayout.SOUTH);
        setContentPane(content);
        getRootPane().setDefaultButton(run);

        method.setSelectedItem(Clustering.Method.ANNEAL);
        method.addActionListener(event -> steps.setEnabled(method.getSelectedItem() != Clustering.Method.KMEANS));
        run.addActionListener(event -> analyze());
        export.addActionListener(event -> export());
        export.setEnabled(false);
        setSize(1060, 680);
        setLocationByPlatform(true);
    }

    private JPanel inputs() {
        JPanel form = new JPanel(new BorderLayout(0, 6));
        JPanel path = new JPanel(new BorderLayout(8, 0));
        JLabel fileLabel = new JLabel("Data file");
        fileLabel.setLabelFor(inputField);
        JButton browse = new JButton("Browse…");
        browse.addActionListener(event -> chooseInput());
        path.add(fileLabel, BorderLayout.WEST);
        path.add(inputField, BorderLayout.CENTER);
        path.add(browse, BorderLayout.EAST);
        form.add(path, BorderLayout.NORTH);

        JPanel fields = new JPanel(new GridBagLayout());
        GridBagConstraints cell = new GridBagConstraints();
        cell.anchor = GridBagConstraints.WEST;
        cell.insets = new Insets(2, 0, 2, 12);
        cell.gridx = 0;
        cell.gridy = 0;
        labelAndField(fields, cell, "Method", method);
        labelAndField(fields, cell, "Clusters", clusters);
        labelAndField(fields, cell, "Seed", seed);
        cell.gridx = 0;
        cell.gridy++;
        labelAndField(fields, cell, "Extra trials", steps);
        labelAndField(fields, cell, "ID column (0 = none)", idColumn);
        fields.add(header, cell);
        cell.gridx = 0;
        cell.gridy++;
        cell.gridwidth = 6;
        ranked.setToolTipText("Use only when higher values in every feature indicate better performance.");
        fields.add(ranked, cell);
        form.add(fields, BorderLayout.CENTER);
        return form;
    }

    private static void labelAndField(JPanel fields, GridBagConstraints cell, String name, Component field) {
        JLabel label = new JLabel(name);
        label.setLabelFor(field);
        fields.add(label, cell);
        cell.gridx++;
        fields.add(field, cell);
        cell.gridx++;
    }

    private void chooseInput() {
        JFileChooser chooser = new JFileChooser();
        chooser.setFileFilter(new FileNameExtensionFilter("CSV, text, or Excel", "csv", "txt", "xls", "xlsx"));
        if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            inputField.setText(chooser.getSelectedFile().getAbsolutePath());
        }
    }

    private void analyze() {
        if (inputField.getText().isBlank()) {
            showError("Choose an input file.", "Clustering");
            return;
        }
        try {
            idColumn.commitEdit();
            clusters.commitEdit();
            steps.commitEdit();
            Path input = Path.of(inputField.getText().strip());
            boolean hasHeader = header.isSelected();
            int id = (int) idColumn.getValue();
            Clustering.Options options = new Clustering.Options((int) clusters.getValue(),
                    (Clustering.Method) method.getSelectedItem(), (int) steps.getValue(),
                    Long.parseLong(seed.getText().strip()), ranked.isSelected());
            run.setEnabled(false);
            export.setEnabled(false);
            status.setText("Clustering " + input.getFileName() + "…");
            new SwingWorker<Analysis, Void>() {
                @Override
                protected Analysis doInBackground() throws IOException {
                    Dataset data = DatasetFiles.read(input, hasHeader, id);
                    Clustering.Result result = Clustering.run(data, options);
                    return new Analysis(input, data, options, result, PcaProjection.project(result.standardized()));
                }

                @Override
                protected void done() {
                    try {
                        analysis = get();
                        showAnalysis();
                    } catch (InterruptedException error) {
                        Thread.currentThread().interrupt();
                        status.setText("Clustering interrupted.");
                    } catch (ExecutionException error) {
                        status.setText("Clustering failed.");
                        showError(error.getCause().getMessage(), "Clustering");
                    } finally {
                        run.setEnabled(true);
                        export.setEnabled(analysis != null);
                    }
                }
            }.execute();
        } catch (NumberFormatException | java.text.ParseException error) {
            showError("Cluster count, ID column, trials, and seed must be integers.", "Clustering");
        } catch (IllegalArgumentException error) {
            showError(error.getMessage(), "Clustering");
        }
    }

    private void showAnalysis() {
        summary.setText(Report.summary(analysis.data(), analysis.options(), analysis.result()));
        summary.setCaretPosition(0);
        chart.removeAll();
        ChartPanel plot = new ChartPanel(ChartFactory.createScatterPlot("Cluster projection", "PC 1", "PC 2",
                series(analysis.projection(), analysis.result())));
        chart.add(plot, BorderLayout.CENTER);
        chart.revalidate();
        chart.repaint();
        status.setText("Showing " + analysis.data().values().length + " rows from " + analysis.path().getFileName());
    }

    private static XYSeriesCollection series(double[][] projection, Clustering.Result result) {
        XYSeriesCollection dataset = new XYSeriesCollection();
        XYSeries[] series = new XYSeries[result.labels().length];
        XYSeries outliers = new XYSeries("Outliers", false, true);
        for (int cluster = 0; cluster < series.length; cluster++) {
            series[cluster] = new XYSeries(result.labels()[cluster], false, true);
            dataset.addSeries(series[cluster]);
        }
        for (int row = 0; row < projection.length; row++) {
            XYSeries group = result.outliers()[row] ? outliers : series[result.assignments()[row]];
            group.add(projection[row][0], projection[row][1], false);
        }
        if (!outliers.isEmpty()) {
            dataset.addSeries(outliers);
        }
        return dataset;
    }

    private void export() {
        JFileChooser chooser = new JFileChooser();
        chooser.setFileFilter(new FileNameExtensionFilter("CSV assignments", "csv"));
        chooser.setSelectedFile(new java.io.File("assignments.csv"));
        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        Path path = chooser.getSelectedFile().toPath();
        try {
            Report.write(path, analysis.data(), analysis.result());
            status.setText("Saved " + path.getFileName());
        } catch (FileAlreadyExistsException error) {
            showError("Choose a new filename. The file already exists.", "Export");
        } catch (IOException error) {
            showError(error.getMessage(), "Export");
        }
    }

    private void showError(String message, String title) {
        JOptionPane.showMessageDialog(this, message, title, JOptionPane.ERROR_MESSAGE);
    }

    private record Analysis(Path path, Dataset data, Clustering.Options options,
                            Clustering.Result result, double[][] projection) {}
}
