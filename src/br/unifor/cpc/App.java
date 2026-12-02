package br.unifor.cpc;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JSplitPane;
import javax.swing.JTabbedPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;
import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;
import javax.swing.UIManager;

public final class App extends JFrame {
    private final JTextField fileField = new JTextField("amostras/Dracula-165307.txt", 32);
    private final JTextField wordField = new JTextField("the", 10);
    private final JSpinner threadsSpinner = new JSpinner(
        new SpinnerNumberModel(Runtime.getRuntime().availableProcessors(), 1, 256, 1));
    private final JTextArea output = new JTextArea(16, 70);

    private final DefaultListModel<ChartGenerator.Chart> chartModel = new DefaultListModel<>();
    private final JList<ChartGenerator.Chart> chartList = new JList<>(chartModel);
    private final JPanel chartCanvas = new JPanel() {
        @Override protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            ChartGenerator.Chart c = chartList.getSelectedValue();
            if (c != null) c.draw((Graphics2D) g, getWidth(), getHeight());
        }
    };

    public App() {
        super("Contagem de palavras – Serial × Paralelo CPU × GPU (OpenCL)");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Contagem", countTab());
        tabs.addTab("Gráficos", chartsTab());
        add(tabs);
        setSize(1100, 720);
        setLocationRelativeTo(null);
        loadCharts(Path.of("resultados", "resumo.csv"), false);
    }

    private JPanel countTab() {
        JPanel form = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton browse = new JButton("Escolher...");
        browse.addActionListener(e -> {
            JFileChooser fc = new JFileChooser(new File("amostras"));
            if (fc.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
                fileField.setText(fc.getSelectedFile().getPath());
            }
        });
        JButton run = new JButton("Contar");
        run.addActionListener(e -> runCount(run));
        form.add(new JLabel("Arquivo:"));
        form.add(fileField);
        form.add(browse);
        form.add(new JLabel("Palavra:"));
        form.add(wordField);
        form.add(new JLabel("Threads:"));
        form.add(threadsSpinner);
        form.add(run);

        output.setEditable(false);
        output.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 14));
        output.setText("Escolha um arquivo, digite a palavra e clique em Contar.\n");

        JPanel p = new JPanel(new BorderLayout(8, 8));
        p.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        p.add(form, BorderLayout.NORTH);
        p.add(new JScrollPane(output), BorderLayout.CENTER);
        return p;
    }

    private void runCount(JButton button) {
        button.setEnabled(false);
        String file = fileField.getText();
        String word = wordField.getText();
        int threads = (Integer) threadsSpinner.getValue();
        new SwingWorker<String, Void>() {
            @Override protected String doInBackground() throws Exception {
                char[] w = TextUtils.normalizeWord(word);
                char[] text = TextUtils.loadText(Path.of(file));
                StringBuilder sb = new StringBuilder();
                sb.append(String.format("Arquivo: %s (%s caracteres) | palavra \"%s\" | %d threads%n%n",
                    Path.of(file).getFileName(), TextUtils.humanSize(text.length), new String(w), threads));

                long t = System.nanoTime();
                int c = SerialCPU.count(text, w);
                sb.append(line("SerialCPU", c, (System.nanoTime() - t) / 1e6));

                try (ParallelCPU cpu = new ParallelCPU(threads)) {
                    t = System.nanoTime();
                    c = cpu.count(text, w);
                    sb.append(line("ParallelCPU", c, (System.nanoTime() - t) / 1e6));
                }
                try (ParallelGPU gpu = new ParallelGPU()) {
                    ParallelGPU.Result r = gpu.count(text, w);
                    sb.append(line("ParallelGPU", r.count(), r.totalMs()));
                    sb.append(String.format(Locale.ROOT, "%n  dispositivo: %s%n  setup OpenCL (1x): %.1f ms%n",
                        gpu.deviceName(), gpu.setupMillis()));
                } catch (Throwable ex) {
                    sb.append("ParallelGPU: indisponível - ").append(ex.getMessage()).append('\n');
                }
                return sb.toString();
            }

            @Override protected void done() {
                try {
                    output.setText(get() + "\n(uma execução isolada; para médias use o Benchmark)\n");
                } catch (Exception ex) {
                    output.setText("Erro: " + (ex.getCause() != null ? ex.getCause().getMessage() : ex.getMessage()));
                }
                button.setEnabled(true);
            }
        }.execute();
    }

    private static String line(String name, int count, double ms) {
        return String.format("%s: %d ocorrências em %.2f ms%n", name, count, ms);
    }

    private JPanel chartsTab() {
        chartList.setCellRenderer((list, value, index, sel, focus) -> {
            JLabel l = new JLabel(value.title());
            l.setOpaque(true);
            l.setBorder(BorderFactory.createEmptyBorder(6, 8, 6, 8));
            l.setBackground(sel ? list.getSelectionBackground() : list.getBackground());
            l.setForeground(sel ? list.getSelectionForeground() : list.getForeground());
            return l;
        });
        chartList.addListSelectionListener(e -> chartCanvas.repaint());

        JButton open = new JButton("Abrir resumo.csv...");
        open.addActionListener(e -> {
            JFileChooser fc = new JFileChooser(new File("resultados"));
            if (fc.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
                loadCharts(fc.getSelectedFile().toPath(), true);
            }
        });
        JPanel left = new JPanel(new BorderLayout(4, 4));
        left.add(open, BorderLayout.NORTH);
        left.add(new JScrollPane(chartList), BorderLayout.CENTER);
        left.setPreferredSize(new Dimension(300, 100));

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, left, chartCanvas);
        JPanel p = new JPanel(new BorderLayout());
        p.add(split, BorderLayout.CENTER);
        return p;
    }

    private void loadCharts(Path csv, boolean showErrors) {
        chartModel.clear();
        if (!Files.exists(csv)) {
            if (showErrors) JOptionPane.showMessageDialog(this, "Arquivo não encontrado: " + csv);
            return;
        }
        try {
            List<ChartGenerator.Chart> charts = new ArrayList<>(ChartGenerator.buildCharts(csv));
            charts.forEach(chartModel::addElement);
            if (!charts.isEmpty()) chartList.setSelectedIndex(0);
        } catch (Exception ex) {
            if (showErrors) JOptionPane.showMessageDialog(this, "Erro ao ler " + csv + ": " + ex.getMessage());
        }
    }

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) { }
        SwingUtilities.invokeLater(() -> new App().setVisible(true));
    }
}
