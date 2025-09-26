import repository.AlunoRepository;
import view.AlunoView;

import javax.swing.*;
import java.nio.file.Path;
import java.nio.file.Paths;

public class App {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                Path baseDir = detectarBaseDir();
                Path csv = baseDir.resolve("data/alunos.csv");
                AlunoRepository repo = AlunoRepository.fromCsv(csv);
                new AlunoView(repo, baseDir).setVisible(true);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(null, "Falha ao iniciar: " + ex.getMessage(),
                        "Erro", JOptionPane.ERROR_MESSAGE);
            }
        });
    }

    // Descobre a pasta base (raiz do projeto em dev; pasta do JAR em prod)
    private static Path detectarBaseDir() {
        try {
            String path = App.class.getProtectionDomain().getCodeSource().getLocation().toURI().getPath();
            Path p = Paths.get(path);
            if (p.toString().endsWith(".jar")) {
                return p.getParent(); // diretório do JAR
            } else {
                return Paths.get(System.getProperty("user.dir")); // raiz do projeto
            }
        } catch (Exception e) {
            return Paths.get(System.getProperty("user.dir"));
        }
    }
}
