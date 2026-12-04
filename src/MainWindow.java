import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Insets;
import java.io.File;
import java.io.IOException;
import java.nio.file.Path;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class MainWindow extends JFrame {

    private final LogParser parser = new LogParser();
    private final LogAnalyzer analyzer = new LogAnalyzer();
    private final ReportExporter exporter = new ReportExporter();

    private final DefaultTableModel tableModel =
            new DefaultTableModel(new String[]{"Fecha y hora", "IP", "Usuario", "Evento"}, 0);
    private final JTextArea summary = new JTextArea();
    private final JButton exportButton = new JButton("Exportar resumen");

    private AnalysisResult result;
    private String fileName;

    public MainWindow() {
        super("Log Sentinel");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(900, 500);
        setLocationRelativeTo(null);
        ((JPanel) getContentPane()).setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        JButton loadButton = new JButton("Cargar archivo");
        loadButton.addActionListener(e -> loadFile());
        exportButton.addActionListener(e -> exportSummary());
        exportButton.setEnabled(false);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT));
        buttons.add(loadButton);
        buttons.add(exportButton);

        JTable table = new JTable(tableModel);
        table.setDefaultEditor(Object.class, null); // tabla de solo lectura
        table.setFillsViewportHeight(true);
        table.setRowHeight(22);

        summary.setEditable(false);
        summary.setLineWrap(true);
        summary.setWrapStyleWord(true);
        summary.setMargin(new Insets(6, 6, 6, 6));
        JScrollPane summaryPanel = new JScrollPane(summary);
        summaryPanel.setBorder(BorderFactory.createTitledBorder("Resumen"));
        summaryPanel.setPreferredSize(new Dimension(300, 0));

        add(buttons, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(summaryPanel, BorderLayout.EAST);
    }

    private void loadFile() {
        JFileChooser chooser = new JFileChooser(".");
        if (chooser.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        Path path = chooser.getSelectedFile().toPath();

        tableModel.setRowCount(0);
        summary.setText("");
        exportButton.setEnabled(false);

        try {
            ParseResult parsed = parser.parseFile(path);
            if (parsed.isEmpty()) {
                JOptionPane.showMessageDialog(this, "El archivo está vacío.");
                return;
            }
            result = analyzer.analyze(parsed);
            fileName = path.getFileName().toString();

            for (LogRecord r : parsed.records()) {
                tableModel.addRow(new Object[]{r.date(), r.ip(), r.user(), r.event()});
            }
            summary.setText(exporter.buildReport(result, fileName));
            exportButton.setEnabled(true);
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "No se ha podido leer el archivo.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void exportSummary() {
        JFileChooser chooser = new JFileChooser(".");
        chooser.setSelectedFile(new File("resumen.txt"));
        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        try {
            exporter.export(result, fileName, chooser.getSelectedFile().toPath());
            JOptionPane.showMessageDialog(this, "Resumen guardado.");
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "No se ha podido guardar el resumen.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
