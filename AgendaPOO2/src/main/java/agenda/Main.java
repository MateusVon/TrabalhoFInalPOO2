package agenda;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import java.util.logging.Logger;

public class Main {
    public static void main(String[] args) {
        try {
            LogConfig.configurar();
            Banco.inicializar();
            SwingUtilities.invokeLater(() -> new TelaAgenda().setVisible(true));
        } catch (Exception e) {
            Logger.getLogger(Main.class.getName()).severe("Falha na inicialização: " + e.getClass().getSimpleName());
            JOptionPane.showMessageDialog(null, "Erro ao iniciar: " + e.getMessage());
        }
    }
}
