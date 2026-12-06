import agenda.*;
import javax.swing.*;
import java.awt.*;
import java.nio.file.*;
import java.lang.reflect.Field;

public class TesteTela {
    private static <T> T campo(TelaAgenda tela, String nome, Class<T> tipo) throws Exception {
        Field f = TelaAgenda.class.getDeclaredField(nome);
        f.setAccessible(true);
        return tipo.cast(f.get(tela));
    }
    private static JButton botao(Container c, String nome) {
        for (Component item : c.getComponents()) {
            if (item instanceof JButton b && b.getText().equals(nome)) return b;
            if (item instanceof Container p) { JButton b = botao(p, nome); if (b != null) return b; }
        }
        return null;
    }
    public static void main(String[] args) throws Exception {
        System.setProperty("agenda.jdbc.url", "jdbc:hsqldb:file:" + Files.createTempDirectory("agenda-tela-").resolve("teste") + ";shutdown=true");
        LogConfig.configurar(); Banco.inicializar();
        SwingUtilities.invokeAndWait(() -> {
            TelaAgenda tela = new TelaAgenda();
            try {
                tela.setVisible(true);
                campo(tela, "descricao", JTextField.class).setText("Apresentação de teste");
                campo(tela, "data", JTextField.class).setText("01/12/2026");
                campo(tela, "horario", JTextField.class).setText("14:30");
                campo(tela, "contato", JTextField.class).setText("Pessoa fictícia");
                campo(tela, "telefone", JTextField.class).setText("5531999999999");
                botao(tela, "Cadastrar").doClick();
                JTable tabela = campo(tela, "tabela", JTable.class);
                if (tabela.getRowCount() != 1) throw new AssertionError("Cadastro pela tela");
                tabela.setRowSelectionInterval(0, 0);
                campo(tela, "descricao", JTextField.class).setText("Apresentação editada");
                botao(tela, "Alterar").doClick();
                if (!"Apresentação editada".equals(tabela.getValueAt(0, 1))) throw new AssertionError("Alteração pela tela");
                tabela.setRowSelectionInterval(0, 0);
                botao(tela, "Concluir").doClick();
                if (!"Concluído".equals(tabela.getValueAt(0, 6))) throw new AssertionError("Conclusão pela tela");
                campo(tela, "filtro", JComboBox.class).setSelectedItem("Pendentes");
                if (tabela.getRowCount() != 0) throw new AssertionError("Filtro pela tela");
                System.out.println("OK: Swing, campos, botões, JTable e filtro");
            } catch (Exception e) { throw new RuntimeException(e); }
            finally { tela.dispose(); }
        });
    }
}
