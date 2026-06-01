package view;

import model.Aluno;
import repository.AlunoRepository;
import table.AlunoTableModel;

import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.RowFilter;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.nio.file.Files;
import java.nio.file.Path;
import java.text.Normalizer;
import java.util.Locale;
import java.util.Objects;

public class AlunoView extends JFrame {
    private final JTextField txtBusca = new JTextField();
    private final JTable table;
    private final JLabel lblFoto = new JLabel("Foto do aluno aparecerá aqui", SwingConstants.CENTER);
    private final AlunoTableModel model;
    private final TableRowSorter<AlunoTableModel> sorter;
    private final Path baseDir;

    public AlunoView(AlunoRepository repo, Path baseDir) {
        super("Busca de Alunos (sem BD)");
        this.baseDir = baseDir;

        this.model = new AlunoTableModel(repo.getAll());
        this.table = new JTable(model);
        this.table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        this.sorter = new TableRowSorter<>(model);
        table.setRowSorter(sorter);

        // UI
        lblFoto.setPreferredSize(new Dimension(320, 320));
        lblFoto.setBorder(BorderFactory.createTitledBorder("Foto"));
        JPanel top = new JPanel(new BorderLayout(8, 8));
        top.add(new JLabel("Digite parte do nome:"), BorderLayout.WEST);
        top.add(txtBusca, BorderLayout.CENTER);

        JScrollPane scroll = new JScrollPane(table);

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, scroll, lblFoto);
        split.setResizeWeight(0.6);

        getContentPane().setLayout(new BorderLayout(8, 8));
        getContentPane().add(top, BorderLayout.NORTH);
        getContentPane().add(split, BorderLayout.CENTER);

        setSize(800, 500);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        // Filtro em tempo real
        txtBusca.getDocument().addDocumentListener(new DocumentListener() {
            private void applyFilter() {
                String text = txtBusca.getText();
                if (text == null || text.trim().isEmpty()) {
                    sorter.setRowFilter(null);
                } else {
                    String needle = normalize(text.trim());
                    sorter.setRowFilter(new RowFilter<AlunoTableModel, Integer>() {
                        @Override
                        public boolean include(Entry<? extends AlunoTableModel, ? extends Integer> entry) {
                            String nome = Objects.toString(entry.getStringValue(1), "");
                            return normalize(nome).contains(needle);
                        }
                    });
                }
            }
            @Override public void insertUpdate(DocumentEvent e) { applyFilter(); }
            @Override public void removeUpdate(DocumentEvent e) { applyFilter(); }
            @Override public void changedUpdate(DocumentEvent e) { applyFilter(); }
        });

        // Seleção -> carrega foto
        table.getSelectionModel().addListSelectionListener(e -> {
            if (e.getValueIsAdjusting()) return;
            int viewRow = table.getSelectedRow();
            if (viewRow >= 0) {
                int modelRow = table.convertRowIndexToModel(viewRow);
                Aluno a = model.getAt(modelRow);
                showFoto(a);
            }
        });

        // Duplo clique: só para UX
        table.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    int row = table.getSelectedRow();
                    if (row >= 0) lblFoto.requestFocusInWindow();
                }
            }
        });
    }

    private static String normalize(String s) {
        String n = Normalizer.normalize(s.toLowerCase(Locale.ROOT), Normalizer.Form.NFD);
        return n.replaceAll("\\p{M}", ""); // remove acentos
    }

    private void showFoto(Aluno a) {
        try {
            Path path = (a.fotoPath == null || a.fotoPath.isEmpty())
                    ? baseDir.resolve("data/fotos/" + a.id + ".jpg")
                    : baseDir.resolve(a.fotoPath).normalize();

            if (!Files.exists(path)) {
                lblFoto.setText("Foto não encontrada: " + path.getFileName());
                lblFoto.setIcon(null);
                return;
            }

            BufferedImage img = ImageIO.read(path.toFile());
            if (img == null) throw new Exception("Formato de imagem não suportado");

            img = rotateImage90Clockwise(img);

            Image scaled = scaleToFit(img, lblFoto.getWidth() - 10, lblFoto.getHeight() - 30);
            lblFoto.setIcon(new ImageIcon(scaled));
            lblFoto.setText(null);
        } catch (Exception ex) {
            lblFoto.setText("Erro ao carregar foto: " + ex.getMessage());
            lblFoto.setIcon(null);
        }
    }

    private static BufferedImage rotateImage90Clockwise(BufferedImage img) {
        int width = img.getWidth();
        int height = img.getHeight();
        
        BufferedImage rotated = new BufferedImage(height, width, BufferedImage.TYPE_INT_RGB);
        Graphics2D g2d = rotated.createGraphics();
        g2d.translate(height, 0);
        g2d.rotate(Math.PI / 2);
        g2d.drawImage(img, 0, 0, null);
        g2d.dispose();
        
        return rotated;
    }

    private static Image scaleToFit(BufferedImage img, int maxW, int maxH) {
        if (maxW <= 0 || maxH <= 0) return img;
        double rw = (double) maxW / img.getWidth();
        double rh = (double) maxH / img.getHeight();
        double r = Math.min(rw, rh);
        int w = Math.max(1, (int)Math.round(img.getWidth() * r));
        int h = Math.max(1, (int)Math.round(img.getHeight() * r));
        return img.getScaledInstance(w, h, Image.SCALE_SMOOTH);
    }
}
