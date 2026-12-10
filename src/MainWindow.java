import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.LayoutManager;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.Toolkit;
import java.awt.datatransfer.DataFlavor;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutionException;
import java.util.regex.Pattern;
import javax.swing.AbstractAction;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ButtonModel;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComponent;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.KeyStroke;
import javax.swing.RowFilter;
import javax.swing.RowSorter;
import javax.swing.Scrollable;
import javax.swing.SortOrder;
import javax.swing.SwingConstants;
import javax.swing.SwingWorker;
import javax.swing.TransferHandler;
import javax.swing.UIManager;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.plaf.basic.BasicButtonUI;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableRowSorter;

public class MainWindow extends JFrame {

    // ---------- Paleta de colores ----------
    private static final Color BG = new Color(0xF3F5F9);
    private static final Color CARD = Color.WHITE;
    private static final Color BORDER = new Color(0xE5E7EB);
    private static final Color BORDER_STRONG = new Color(0xD1D5DB);
    private static final Color TEXT = new Color(0x1F2937);
    private static final Color MUTED = new Color(0x6B7280);
    private static final Color PRIMARY = new Color(0x2563EB);
    private static final Color PRIMARY_HOVER = new Color(0x1D4ED8);
    private static final Color PRIMARY_PRESSED = new Color(0x1E40AF);
    private static final Color DANGER = new Color(0xDC2626);
    private static final Color DANGER_BG = new Color(0xFEF2F2);
    private static final Color WARN = new Color(0xB45309);
    private static final Color WARN_BG = new Color(0xFFFBEB);
    private static final Color OK = new Color(0x16A34A);
    private static final Color ZEBRA = new Color(0xF9FAFB);
    private static final Color SELECTION = new Color(0xDBEAFE);

    private static final int ALERT_TEXT_WIDTH = 230;
    private static final String[] COLUMNS = {"Fecha y hora", "IP", "Usuario", "Evento"};
    private static final int EVENT_COLUMN = 3;

    // ---------- Lógica (sin cambios) ----------
    private final LogParser parser = new LogParser();
    private final LogAnalyzer analyzer = new LogAnalyzer();
    private final ReportExporter exporter = new ReportExporter();

    // ---------- Componentes ----------
    private final DefaultTableModel tableModel = new DefaultTableModel(COLUMNS, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false; // tabla de solo lectura
        }
    };
    private final ModernButton loadButton = new ModernButton("Cargar archivo", true);
    private final ModernButton exportButton = new ModernButton("Exportar resumen", false);
    private final JLabel subtitle = new JLabel(DEFAULT_SUBTITLE());
    private final JLabel statusLabel = new JLabel();
    private final JLabel countLabel = new JLabel(" ");
    private final JCheckBox onlyFailed = new JCheckBox("Solo inicios de sesión fallidos");
    private final JPanel alertsPanel = new JPanel();
    private final StatCard validCard = new StatCard("Registros válidos");
    private final StatCard invalidCard = new StatCard("Registros inválidos");
    private final StatCard failedCard = new StatCard("Inicios de sesión fallidos");
    private final StatCard alertsCard = new StatCard("Avisos");

    private JTextField searchField;
    private JTable table;
    private TableRowSorter<DefaultTableModel> sorter;

    // ---------- Estado ----------
    private AnalysisResult result;
    private String fileName;
    private boolean hasData;
    private File lastDirectory = new File(".");

    public MainWindow() {
        super("Log Sentinel");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1120, 700);
        setMinimumSize(new Dimension(940, 560));
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new BorderLayout(0, 14));
        root.setBackground(BG);
        root.setBorder(new EmptyBorder(16, 18, 10, 18));
        setContentPane(root);

        JPanel top = new JPanel(new BorderLayout(0, 14));
        top.setOpaque(false);
        top.add(buildHeader(), BorderLayout.NORTH);
        top.add(buildStats(), BorderLayout.CENTER);

        JPanel center = new JPanel(new BorderLayout(14, 0));
        center.setOpaque(false);
        center.add(buildTableCard(), BorderLayout.CENTER);
        center.add(buildAlertsCard(), BorderLayout.EAST);

        statusLabel.setFont(font(Font.PLAIN, 12));
        statusLabel.setForeground(MUTED);
        statusLabel.setBorder(new EmptyBorder(2, 4, 0, 4));

        root.add(top, BorderLayout.NORTH);
        root.add(center, BorderLayout.CENTER);
        root.add(statusLabel, BorderLayout.SOUTH);

        exportButton.setEnabled(false);
        loadButton.addActionListener(e -> loadFile());
        exportButton.addActionListener(e -> exportSummary());

        bindShortcut(KeyEvent.VK_O, "cargar", this::loadFile);
        bindShortcut(KeyEvent.VK_S, "exportar", () -> {
            if (exportButton.isEnabled()) {
                exportSummary();
            }
        });
        installDropSupport(getRootPane(), table);

        clearResults();
    }

    private static String DEFAULT_SUBTITLE() {
        return "Analizador de registros de acceso";
    }

    // =====================================================================
    //  Construcción de la interfaz
    // =====================================================================

    private JComponent buildHeader() {
        JLabel logo = new JLabel("LS", SwingConstants.CENTER) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(PRIMARY);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 14, 14);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        logo.setFont(font(Font.BOLD, 16));
        logo.setForeground(Color.WHITE);
        logo.setPreferredSize(new Dimension(46, 46));

        JLabel title = new JLabel("Log Sentinel");
        title.setFont(font(Font.BOLD, 22));
        title.setForeground(TEXT);
        subtitle.setFont(font(Font.PLAIN, 13));
        subtitle.setForeground(MUTED);

        JPanel texts = new JPanel();
        texts.setOpaque(false);
        texts.setLayout(new BoxLayout(texts, BoxLayout.Y_AXIS));
        texts.add(title);
        texts.add(Box.createVerticalStrut(2));
        texts.add(subtitle);

        JPanel left = new JPanel(new BorderLayout(12, 0));
        left.setOpaque(false);
        left.add(logo, BorderLayout.WEST);
        left.add(texts, BorderLayout.CENTER);

        loadButton.setToolTipText("Cargar archivo de log (Ctrl+O)");
        exportButton.setToolTipText("Guardar el resumen en un .txt (Ctrl+S)");
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        buttons.setOpaque(false);
        buttons.add(loadButton);
        buttons.add(exportButton);

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.add(left, BorderLayout.WEST);
        header.add(buttons, BorderLayout.EAST);
        return header;
    }

    private JComponent buildStats() {
        JPanel stats = new JPanel(new GridLayout(1, 4, 12, 0));
        stats.setOpaque(false);
        stats.add(validCard);
        stats.add(invalidCard);
        stats.add(failedCard);
        stats.add(alertsCard);
        return stats;
    }

    private JComponent buildTableCard() {
        // Tabla
        table = new JTable(tableModel) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (getRowCount() == 0) {
                    String msg;
                    if (!hasData) {
                        msg = "Carga o arrastra aquí un archivo de log";
                    } else if (tableModel.getRowCount() == 0) {
                        msg = "El archivo no contiene registros válidos";
                    } else {
                        msg = "Ningún registro coincide con el filtro";
                    }
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                            RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                    g2.setFont(font(Font.PLAIN, 14));
                    g2.setColor(MUTED);
                    FontMetrics fm = g2.getFontMetrics();
                    int x = (getWidth() - fm.stringWidth(msg)) / 2;
                    int y = Math.max(getHeight() / 3, 40);
                    g2.drawString(msg, Math.max(x, 10), y);
                    g2.dispose();
                }
            }
        };
        table.setFillsViewportHeight(true);
        table.setRowHeight(30);
        table.setShowGrid(false);
        table.setIntercellSpacing(new Dimension(0, 0));
        table.setSelectionBackground(SELECTION);
        table.setSelectionForeground(TEXT);
        table.setBackground(CARD);
        table.setFont(font(Font.PLAIN, 13));
        table.getTableHeader().setReorderingAllowed(false);
        table.getTableHeader().setPreferredSize(new Dimension(0, 34));
        table.getTableHeader().setDefaultRenderer(new HeaderRenderer());
        table.setDefaultRenderer(Object.class, new CellRenderer());

        sorter = new TableRowSorter<>(tableModel);
        table.setRowSorter(sorter);
        sorter.addRowSorterListener(e -> updateCount());

        table.getColumnModel().getColumn(0).setPreferredWidth(170);
        table.getColumnModel().getColumn(1).setPreferredWidth(130);
        table.getColumnModel().getColumn(2).setPreferredWidth(140);
        table.getColumnModel().getColumn(3).setPreferredWidth(150);

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createMatteBorder(1, 0, 1, 0, BORDER));
        scroll.getViewport().setBackground(CARD);

        // Barra de búsqueda
        searchField = new JTextField() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (getText().isEmpty()) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                            RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                    g2.setColor(MUTED);
                    g2.setFont(getFont());
                    FontMetrics fm = g2.getFontMetrics();
                    Insets in = getInsets();
                    int y = (getHeight() - fm.getHeight()) / 2 + fm.getAscent();
                    g2.drawString("Buscar por fecha, IP, usuario o evento…", in.left + 4, y);
                    g2.dispose();
                }
            }
        };
        searchField.setFont(font(Font.PLAIN, 13));
        searchField.setForeground(TEXT);
        searchField.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(BORDER_STRONG, 1, true), new EmptyBorder(6, 10, 6, 10)));
        searchField.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                applyFilter();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                applyFilter();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                applyFilter();
            }
        });

        onlyFailed.setOpaque(false);
        onlyFailed.setFont(font(Font.PLAIN, 13));
        onlyFailed.setForeground(TEXT);
        onlyFailed.setFocusPainted(false);
        onlyFailed.addActionListener(e -> applyFilter());

        JPanel toolbar = new JPanel(new BorderLayout(14, 0));
        toolbar.setOpaque(false);
        toolbar.setBorder(new EmptyBorder(10, 12, 10, 12));
        toolbar.add(searchField, BorderLayout.CENTER);
        toolbar.add(onlyFailed, BorderLayout.EAST);

        countLabel.setFont(font(Font.PLAIN, 12));
        countLabel.setForeground(MUTED);
        countLabel.setBorder(new EmptyBorder(7, 14, 7, 14));

        RoundedPanel card = new RoundedPanel(new BorderLayout());
        card.setBorder(new EmptyBorder(3, 3, 3, 3));
        card.add(toolbar, BorderLayout.NORTH);
        card.add(scroll, BorderLayout.CENTER);
        card.add(countLabel, BorderLayout.SOUTH);
        return card;
    }

    private JComponent buildAlertsCard() {
        JLabel title = new JLabel("Avisos");
        title.setFont(font(Font.BOLD, 15));
        title.setForeground(TEXT);
        title.setBorder(new EmptyBorder(14, 16, 8, 16));

        alertsPanel.setOpaque(false);
        alertsPanel.setLayout(new BoxLayout(alertsPanel, BoxLayout.Y_AXIS));

        JPanel holder = new ScrollableColumn();
        holder.setBorder(new EmptyBorder(0, 14, 8, 14));
        holder.add(alertsPanel, BorderLayout.NORTH);

        JScrollPane scroll = new JScrollPane(holder);
        scroll.setBorder(null);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        scroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);

        WrapText disclaimer = new WrapText("Los avisos son orientativos: no confirman que exista un ataque.",
                font(Font.ITALIC, 11), MUTED, ALERT_TEXT_WIDTH + 10);
        disclaimer.setBorder(new EmptyBorder(8, 16, 14, 16));

        RoundedPanel card = new RoundedPanel(new BorderLayout());
        card.setPreferredSize(new Dimension(320, 0));
        card.setBorder(new EmptyBorder(2, 2, 2, 2));
        card.add(title, BorderLayout.NORTH);
        card.add(scroll, BorderLayout.CENTER);
        card.add(disclaimer, BorderLayout.SOUTH);
        return card;
    }

    private JComponent buildAlertCard(Alert alert) {
        boolean brute = alert.type() == AlertType.POSIBLE_FUERZA_BRUTA;
        Color accent = brute ? DANGER : WARN;
        Color fill = brute ? DANGER_BG : WARN_BG;
        String heading = brute ? "Posible fuerza bruta" : "Cuenta importante";

        JLabel head = new JLabel(heading);
        head.setFont(font(Font.BOLD, 13));
        head.setForeground(accent);

        WrapText msg = new WrapText(alert.message(), font(Font.PLAIN, 12), TEXT, ALERT_TEXT_WIDTH);

        RoundedPanel card = new RoundedPanel(new BorderLayout(0, 4), fill, accent);
        card.setBorder(new EmptyBorder(10, 14, 10, 14));
        card.add(head, BorderLayout.NORTH);
        card.add(msg, BorderLayout.CENTER);
        card.setAlignmentX(Component.LEFT_ALIGNMENT);
        return card;
    }

    private JComponent buildNoAlertsCard() {
        JLabel head = new JLabel("Sin avisos");
        head.setFont(font(Font.BOLD, 13));
        head.setForeground(OK);
        WrapText msg = new WrapText("No se ha detectado ningún comportamiento sospechoso en este archivo.",
                font(Font.PLAIN, 12), TEXT, ALERT_TEXT_WIDTH);

        RoundedPanel card = new RoundedPanel(new BorderLayout(0, 4), new Color(0xF0FDF4), OK);
        card.setBorder(new EmptyBorder(10, 14, 10, 14));
        card.add(head, BorderLayout.NORTH);
        card.add(msg, BorderLayout.CENTER);
        card.setAlignmentX(Component.LEFT_ALIGNMENT);
        return card;
    }

    // =====================================================================
    //  Acciones
    // =====================================================================

    private void loadFile() {
        JFileChooser chooser = new JFileChooser(lastDirectory);
        chooser.setDialogTitle("Cargar archivo de log");
        FileNameExtensionFilter logs = new FileNameExtensionFilter("Archivos de log (*.log, *.txt)", "log", "txt");
        chooser.addChoosableFileFilter(logs);
        chooser.setFileFilter(logs);
        if (chooser.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        lastDirectory = chooser.getCurrentDirectory();
        loadPath(chooser.getSelectedFile().toPath());
    }

    private void loadPath(Path path) {
        setBusy(true, "Analizando " + path.getFileName() + "…");
        new SwingWorker<ParseResult, Void>() {
            @Override
            protected ParseResult doInBackground() throws Exception {
                return parser.parseFile(path);
            }

            @Override
            protected void done() {
                try {
                    showResult(get(), path);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } catch (ExecutionException e) {
                    clearResults();
                    JOptionPane.showMessageDialog(MainWindow.this, "No se ha podido leer el archivo.",
                            "Error", JOptionPane.ERROR_MESSAGE);
                } finally {
                    setBusy(false, null);
                }
            }
        }.execute();
    }

    private void showResult(ParseResult parsed, Path path) {
        clearResults();
        if (parsed.isEmpty()) {
            JOptionPane.showMessageDialog(this, "El archivo está vacío.");
            statusLabel.setText("El archivo " + path.getFileName() + " está vacío.");
            return;
        }
        result = analyzer.analyze(parsed);
        fileName = path.getFileName().toString();

        for (LogRecord r : parsed.records()) {
            tableModel.addRow(new Object[]{r.date(), r.ip(), r.user(), r.event()});
        }
        hasData = true;

        validCard.setValue(String.valueOf(result.validRecords()), PRIMARY);
        invalidCard.setValue(String.valueOf(result.invalidRecords()),
                result.invalidRecords() > 0 ? WARN : MUTED);
        failedCard.setValue(String.valueOf(result.failedLogins()),
                result.failedLogins() > 0 ? DANGER : MUTED);
        alertsCard.setValue(String.valueOf(result.alerts().size()),
                result.alerts().isEmpty() ? OK : DANGER);

        if (result.alerts().isEmpty()) {
            alertsPanel.add(buildNoAlertsCard());
        }
        for (Alert alert : result.alerts()) {
            alertsPanel.add(buildAlertCard(alert));
            alertsPanel.add(Box.createVerticalStrut(8));
        }
        alertsPanel.revalidate();
        alertsPanel.repaint();

        subtitle.setText("Archivo: " + fileName);
        statusLabel.setText(result.validRecords() + " registros analizados · "
                + result.alerts().size() + (result.alerts().size() == 1 ? " aviso" : " avisos"));
        exportButton.setEnabled(true);
        updateCount();
        table.repaint();
    }

    private void clearResults() {
        result = null;
        fileName = null;
        hasData = false;
        tableModel.setRowCount(0);
        if (searchField != null) {
            searchField.setText("");
        }
        onlyFailed.setSelected(false);
        alertsPanel.removeAll();
        alertsPanel.revalidate();
        alertsPanel.repaint();
        validCard.reset();
        invalidCard.reset();
        failedCard.reset();
        alertsCard.reset();
        subtitle.setText(DEFAULT_SUBTITLE());
        statusLabel.setText("Listo. Carga un archivo de log o arrástralo a la ventana.");
        exportButton.setEnabled(false);
        countLabel.setText(" ");
        if (table != null) {
            table.repaint();
        }
    }

    private void exportSummary() {
        if (result == null) {
            return;
        }
        JFileChooser chooser = new JFileChooser(lastDirectory);
        chooser.setDialogTitle("Exportar resumen");
        chooser.setSelectedFile(new File(lastDirectory, "resumen.txt"));
        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        File target = chooser.getSelectedFile();
        if (Files.exists(target.toPath())) {
            int answer = JOptionPane.showConfirmDialog(this,
                    "El archivo \"" + target.getName() + "\" ya existe. ¿Quieres sobrescribirlo?",
                    "Confirmar", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
            if (answer != JOptionPane.YES_OPTION) {
                return;
            }
        }
        try {
            exporter.export(result, fileName, target.toPath());
            lastDirectory = chooser.getCurrentDirectory();
            statusLabel.setText("Resumen guardado en " + target.getName());
            JOptionPane.showMessageDialog(this, "Resumen guardado.");
        } catch (java.io.IOException e) {
            JOptionPane.showMessageDialog(this, "No se ha podido guardar el resumen.", "Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    // =====================================================================
    //  Utilidades de interfaz
    // =====================================================================

    private void applyFilter() {
        List<RowFilter<Object, Object>> filters = new ArrayList<>();
        String query = searchField.getText().trim();
        if (!query.isEmpty()) {
            filters.add(RowFilter.regexFilter("(?i)" + Pattern.quote(query)));
        }
        if (onlyFailed.isSelected()) {
            filters.add(RowFilter.regexFilter("^LOGIN_FAILED$", EVENT_COLUMN));
        }
        if (filters.isEmpty()) {
            sorter.setRowFilter(null);
        } else {
            RowFilter<Object, Object> combined = RowFilter.andFilter(filters);
            sorter.setRowFilter(combined);
        }
        updateCount();
    }

    private void updateCount() {
        if (!hasData) {
            countLabel.setText(" ");
            return;
        }
        countLabel.setText("Mostrando " + table.getRowCount() + " de " + tableModel.getRowCount() + " registros");
    }

    private void setBusy(boolean busy, String message) {
        loadButton.setEnabled(!busy);
        setCursor(busy ? Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR) : Cursor.getDefaultCursor());
        if (message != null) {
            statusLabel.setText(message);
        }
    }

    private void bindShortcut(int key, String name, Runnable action) {
        int mask = Toolkit.getDefaultToolkit().getMenuShortcutKeyMaskEx();
        getRootPane().getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke(key, mask), name);
        getRootPane().getActionMap().put(name, new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                action.run();
            }
        });
    }

    // Permite arrastrar un archivo de log sobre la ventana
    private void installDropSupport(JComponent... components) {
        TransferHandler handler = new TransferHandler() {
            @Override
            public boolean canImport(TransferSupport support) {
                return support.isDataFlavorSupported(DataFlavor.javaFileListFlavor);
            }

            @Override
            @SuppressWarnings("unchecked")
            public boolean importData(TransferSupport support) {
                if (!canImport(support)) {
                    return false;
                }
                try {
                    List<File> files = (List<File>) support.getTransferable()
                            .getTransferData(DataFlavor.javaFileListFlavor);
                    if (files.isEmpty() || !files.get(0).isFile()) {
                        return false;
                    }
                    loadPath(files.get(0).toPath());
                    return true;
                } catch (Exception e) {
                    return false;
                }
            }
        };
        for (JComponent c : components) {
            c.setTransferHandler(handler);
        }
    }

    private static Font font(int style, int size) {
        Font base = UIManager.getFont("Label.font");
        String family = base != null ? base.getFamily() : Font.SANS_SERIF;
        return new Font(family, style, size);
    }

    // =====================================================================
    //  Componentes personalizados
    // =====================================================================

    // Texto que se ajusta al ancho disponible (sin HTML ni anchos en píxeles)
    private static class WrapText extends javax.swing.JTextArea {
        private final int width;

        WrapText(String text, Font font, Color color, int width) {
            super(text);
            this.width = width;
            setFont(font);
            setForeground(color);
            setLineWrap(true);
            setWrapStyleWord(true);
            setEditable(false);
            setFocusable(false);
            setOpaque(false);
            setBorder(null);
        }

        @Override
        public Dimension getPreferredSize() {
            setSize(width, Short.MAX_VALUE);
            return new Dimension(width, super.getPreferredSize().height);
        }
    }

    // Contenedor que siempre ocupa el ancho visible del scroll (nunca se desborda)
    private static class ScrollableColumn extends JPanel implements Scrollable {
        ScrollableColumn() {
            super(new BorderLayout());
            setOpaque(false);
        }

        @Override
        public Dimension getPreferredScrollableViewportSize() {
            return getPreferredSize();
        }

        @Override
        public int getScrollableUnitIncrement(Rectangle visibleRect, int orientation, int direction) {
            return 16;
        }

        @Override
        public int getScrollableBlockIncrement(Rectangle visibleRect, int orientation, int direction) {
            return visibleRect.height;
        }

        @Override
        public boolean getScrollableTracksViewportWidth() {
            return true;
        }

        @Override
        public boolean getScrollableTracksViewportHeight() {
            return false;
        }
    }

    // Panel con esquinas redondeadas y borde fino
    private static class RoundedPanel extends JPanel {
        private final Color fill;
        private final Color line;

        RoundedPanel(LayoutManager layout) {
            this(layout, CARD, BORDER);
        }

        RoundedPanel(LayoutManager layout, Color fill, Color line) {
            super(layout);
            this.fill = fill;
            this.line = line;
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(fill);
            g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 16, 16);
            g2.setColor(line);
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 16, 16);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    // Tarjeta de estadística (título + número grande)
    private static class StatCard extends RoundedPanel {
        private final JLabel value = new JLabel("–");

        StatCard(String title) {
            super(new BorderLayout(0, 2));
            setBorder(new EmptyBorder(12, 16, 12, 16));
            JLabel t = new JLabel(title);
            t.setFont(font(Font.PLAIN, 12));
            t.setForeground(MUTED);
            value.setFont(font(Font.BOLD, 28));
            value.setForeground(MUTED);
            add(t, BorderLayout.NORTH);
            add(value, BorderLayout.CENTER);
        }

        void setValue(String text, Color color) {
            value.setText(text);
            value.setForeground(color);
        }

        void reset() {
            setValue("–", MUTED);
        }
    }

    // Botón redondeado con efecto hover
    private static class ModernButton extends JButton {
        private final boolean primary;

        ModernButton(String text, boolean primary) {
            super(text);
            this.primary = primary;
            setUI(new BasicButtonUI());
            setContentAreaFilled(false);
            setFocusPainted(false);
            setBorderPainted(false);
            setOpaque(false);
            setRolloverEnabled(true);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setFont(font(Font.BOLD, 13));
            setForeground(primary ? Color.WHITE : TEXT);
            setBorder(new EmptyBorder(10, 20, 10, 20));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            ButtonModel m = getModel();
            Color bg;
            if (!isEnabled()) {
                bg = new Color(0xE5E7EB);
            } else if (primary) {
                bg = m.isPressed() ? PRIMARY_PRESSED : m.isRollover() ? PRIMARY_HOVER : PRIMARY;
            } else {
                bg = m.isPressed() ? new Color(0xE5E7EB) : m.isRollover() ? new Color(0xF3F4F6) : CARD;
            }
            g2.setColor(bg);
            g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 12, 12);
            if (!primary && isEnabled()) {
                g2.setColor(BORDER_STRONG);
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 12, 12);
            }
            g2.dispose();
            super.paintComponent(g);
        }
    }

    // Cabecera de la tabla con flechita de ordenación
    private static class HeaderRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable t, Object value, boolean selected,
                                                       boolean focus, int row, int col) {
            super.getTableCellRendererComponent(t, value, false, false, row, col);
            String text = String.valueOf(value);
            RowSorter<?> rs = t.getRowSorter();
            if (rs != null && !rs.getSortKeys().isEmpty()) {
                RowSorter.SortKey key = rs.getSortKeys().get(0);
                if (key.getColumn() == t.convertColumnIndexToModel(col)) {
                    if (key.getSortOrder() == SortOrder.ASCENDING) {
                        text += "  ▲";
                    } else if (key.getSortOrder() == SortOrder.DESCENDING) {
                        text += "  ▼";
                    }
                }
            }
            setText(text);
            setFont(font(Font.BOLD, 12));
            setForeground(MUTED);
            setBackground(ZEBRA);
            setHorizontalAlignment(SwingConstants.LEFT);
            setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER), new EmptyBorder(0, 10, 0, 10)));
            return this;
        }
    }

    // Celdas con filas cebradas y colores según el evento
    private static class CellRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable t, Object value, boolean selected,
                                                       boolean focus, int row, int col) {
            super.getTableCellRendererComponent(t, value, selected, false, row, col);
            String event = String.valueOf(t.getValueAt(row, EVENT_COLUMN));
            boolean failed = "LOGIN_FAILED".equals(event);
            boolean login = event.startsWith("LOGIN") && !failed;

            setBorder(new EmptyBorder(0, 10, 0, 10));
            setFont(col == 1 ? new Font(Font.MONOSPACED, Font.PLAIN, 13) : font(Font.PLAIN, 13));
            setForeground(TEXT);
            if (selected) {
                setBackground(SELECTION);
            } else {
                setBackground(failed ? DANGER_BG : (row % 2 == 0 ? CARD : ZEBRA));
            }
            if (col == EVENT_COLUMN) {
                setFont(font(Font.BOLD, 12));
                setForeground(failed ? DANGER : login ? OK : TEXT);
            }
            return this;
        }
    }
}