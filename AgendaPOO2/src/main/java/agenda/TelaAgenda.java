package agenda;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.ResolverStyle;
import java.util.List;
import java.util.logging.Logger;

public class TelaAgenda extends JFrame {
    private static final Logger LOG = Logger.getLogger(TelaAgenda.class.getName());
    private static final DateTimeFormatter DATA = DateTimeFormatter.ofPattern("dd/MM/uuuu").withResolverStyle(ResolverStyle.STRICT);
    private static final DateTimeFormatter HORA = DateTimeFormatter.ofPattern("HH:mm").withResolverStyle(ResolverStyle.STRICT);
    private final CompromissoDAO dao = new CompromissoDAO();
    private final JTextField descricao = new JTextField(24), data = new JTextField(10), horario = new JTextField(5),
            contato = new JTextField(24), telefone = new JTextField(16), dataFiltro = new JTextField(10);
    private final JComboBox<String> situacao = new JComboBox<>(new String[]{"Pendente", "Concluído"});
    private final JComboBox<String> filtro = new JComboBox<>(new String[]{"Todos", "Pendentes", "Concluídos", "Atrasados", "Por data"});
    private final DefaultTableModel modelo = new DefaultTableModel(new String[]{"Código", "Descrição", "Data", "Horário", "Contato", "Telefone", "Situação"}, 0) {
        @Override public boolean isCellEditable(int linha, int coluna) { return false; }
    };
    private final JTable tabela = new JTable(modelo);
    private final JLabel status = new JLabel(" ");
    private List<Compromisso> registros = List.of();
    private int codigo = 0;
    private boolean atualizando = false;

    public TelaAgenda() {
        super("Agenda de compromissos");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1020, 580);
        setMinimumSize(new Dimension(790, 480));
        setLocationRelativeTo(null);
        JPanel painel = new JPanel(new BorderLayout(8, 8));
        painel.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        setContentPane(painel);

        JPanel campos = new JPanel(new GridBagLayout());
        campos.setBorder(BorderFactory.createTitledBorder("Dados do compromisso"));
        adicionarCampo(campos, 0, 0, "Descrição", descricao);
        adicionarCampo(campos, 0, 1, "Data (dd/mm/aaaa)", data);
        adicionarCampo(campos, 0, 2, "Horário (hh:mm)", horario);
        adicionarCampo(campos, 1, 0, "Contato", contato);
        adicionarCampo(campos, 1, 1, "WhatsApp (DDI + DDD)", telefone);
        adicionarCampo(campos, 1, 2, "Situação", situacao);
        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.LEFT));
        botao(botoes, "Cadastrar", () -> salvar(false));
        botao(botoes, "Alterar", () -> salvar(true));
        botao(botoes, "Excluir", this::excluir);
        botao(botoes, "Concluir", this::concluir);
        botao(botoes, "WhatsApp", this::whatsapp);
        botao(botoes, "Limpar", this::limpar);
        JPanel topo = new JPanel(new BorderLayout());
        topo.add(campos, BorderLayout.CENTER);
        topo.add(botoes, BorderLayout.SOUTH);
        painel.add(topo, BorderLayout.NORTH);

        JPanel consultas = new JPanel(new FlowLayout(FlowLayout.LEFT));
        consultas.add(new JLabel("Exibir:")); consultas.add(filtro);
        consultas.add(new JLabel("Data do filtro:")); consultas.add(dataFiltro);
        botao(consultas, "Consultar", () -> consultarComTratamento());
        dataFiltro.setEnabled(false);
        filtro.addActionListener(e -> {
            LOG.fine("Filtro selecionado: " + filtro.getSelectedItem());
            dataFiltro.setEnabled("Por data".equals(filtro.getSelectedItem()));
            if (!dataFiltro.isEnabled()) consultarComTratamento();
        });
        dataFiltro.addActionListener(e -> { LOG.fine("Enter no filtro de data"); consultarComTratamento(); });
        tabela.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabela.setRowHeight(25);
        tabela.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(JTable t, Object valor, boolean selecionado, boolean foco, int linha, int coluna) {
                Component c = super.getTableCellRendererComponent(t, valor, selecionado, foco, linha, coluna);
                if (!selecionado) {
                    c.setBackground(registros.get(t.convertRowIndexToModel(linha)).atrasado() ? new Color(255, 222, 222) : Color.WHITE);
                    c.setForeground(Color.BLACK);
                }
                return c;
            }
        });
        tabela.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && !atualizando && tabela.getSelectedRow() >= 0) selecionar();
        });
        JPanel centro = new JPanel(new BorderLayout(4, 4));
        centro.add(consultas, BorderLayout.NORTH);
        centro.add(new JScrollPane(tabela), BorderLayout.CENTER);
        painel.add(centro, BorderLayout.CENTER);
        painel.add(status, BorderLayout.SOUTH);
        observar(descricao, "Descrição"); observar(data, "Data"); observar(horario, "Horário");
        observar(contato, "Contato"); observar(telefone, "Telefone"); observar(dataFiltro, "Data do filtro");
        situacao.addActionListener(e -> { if (!atualizando) LOG.finer("Situação selecionada: " + situacao.getSelectedItem()); });
        LOG.fine("Tela inicializada");
        consultarComTratamento();
    }

    private void adicionarCampo(JPanel p, int linha, int coluna, String nome, JComponent campo) {
        GridBagConstraints g = new GridBagConstraints();
        g.gridx = coluna * 2; g.gridy = linha; g.anchor = GridBagConstraints.WEST;
        g.insets = new Insets(5, 5, 5, 5);
        p.add(new JLabel(nome + ":"), g);
        g.gridx++; g.fill = GridBagConstraints.HORIZONTAL; g.weightx = 1;
        p.add(campo, g);
    }

    private void observar(JTextField campo, String nome) {
        campo.getDocument().addDocumentListener(new DocumentListener() {
            private void registrar() { if (!atualizando) LOG.finest("Edição do campo " + nome); }
            public void insertUpdate(DocumentEvent e) { registrar(); }
            public void removeUpdate(DocumentEvent e) { registrar(); }
            public void changedUpdate(DocumentEvent e) { registrar(); }
        });
    }

    private void botao(JPanel painel, String nome, Runnable acao) {
        JButton b = new JButton(nome);
        b.addActionListener(e -> { LOG.fine("Clique no botão " + nome); acao.run(); });
        painel.add(b);
    }

    private LocalDate lerData(String valor) {
        try { return LocalDate.parse(valor.trim(), DATA); }
        catch (Exception e) { throw new IllegalArgumentException("Informe uma data válida no formato dd/mm/aaaa."); }
    }

    private Compromisso lerFormulario() {
        String d = descricao.getText().trim(), c = contato.getText().trim(), t = telefone.getText().trim();
        if (d.isEmpty() || c.isEmpty()) throw new IllegalArgumentException("Preencha descrição e contato.");
        if (d.length() > 200 || c.length() > 100) throw new IllegalArgumentException("Descrição: máximo 200 caracteres; contato: máximo 100.");
        if (!t.matches("[+0-9 ()-]+")) throw new IllegalArgumentException("Informe um telefone válido.");
        t = t.replaceAll("[^0-9]", "");
        if (!t.matches("[1-9][0-9]{9,14}")) throw new IllegalArgumentException("Informe o telefone com DDI e DDD, somente de 10 a 15 dígitos.");
        LocalDate dia = lerData(data.getText());
        LocalTime h;
        try { h = LocalTime.parse(horario.getText().trim(), HORA); }
        catch (Exception e) { throw new IllegalArgumentException("Informe um horário válido no formato hh:mm."); }
        LOG.finer("Formulário validado");
        return new Compromisso(codigo, d, dia, h, c, t, (String) situacao.getSelectedItem());
    }

    private Compromisso selecionado() {
        int linha = tabela.getSelectedRow();
        if (linha < 0) throw new IllegalArgumentException("Selecione um compromisso na tabela.");
        return registros.get(tabela.convertRowIndexToModel(linha));
    }

    private void selecionar() {
        Compromisso c = selecionado();
        atualizando = true;
        try {
            codigo = c.codigo(); descricao.setText(c.descricao()); data.setText(c.data().format(DATA));
            horario.setText(c.horario().format(HORA)); contato.setText(c.contato()); telefone.setText(c.telefone()); situacao.setSelectedItem(c.situacao());
        } finally { atualizando = false; }
        LOG.fine("Linha selecionada: código " + codigo);
    }

    private void limpar() {
        atualizando = true;
        try {
            codigo = 0; tabela.clearSelection(); descricao.setText(""); data.setText(""); horario.setText("");
            contato.setText(""); telefone.setText(""); situacao.setSelectedIndex(0);
        } finally { atualizando = false; }
        LOG.finer("Formulário limpo");
    }

    private void executar(Command comando) throws Exception {
        LOG.finer("Invocando " + comando.getClass().getSimpleName());
        comando.executar();
    }

    private void validarFiltro() {
        if ("Por data".equals(filtro.getSelectedItem())) lerData(dataFiltro.getText());
    }

    private void salvar(boolean alterar) {
        try {
            validarFiltro();
            if (alterar) selecionado();
            Compromisso c = lerFormulario();
            executar(alterar ? new AlterarCommand(dao, c) : new CadastrarCommand(dao, c));
            atualizarTabela(); status.setText(alterar ? "Compromisso alterado." : "Compromisso cadastrado.");
        } catch (Exception e) { erro(e); }
    }

    private void excluir() {
        try {
            validarFiltro();
            Compromisso c = selecionado();
            int opcao = JOptionPane.showConfirmDialog(this, "Excluir este compromisso?", "Confirmar", JOptionPane.YES_NO_OPTION);
            LOG.fine("Confirmação de exclusão: " + (opcao == JOptionPane.YES_OPTION ? "sim" : "não"));
            if (opcao != JOptionPane.YES_OPTION) return;
            executar(new ExcluirCommand(dao, c.codigo()));
            atualizarTabela(); status.setText("Compromisso excluído.");
        } catch (Exception e) { erro(e); }
    }

    private void concluir() {
        try {
            validarFiltro();
            Compromisso c = selecionado();
            executar(new AlterarCommand(dao, new Compromisso(c.codigo(), c.descricao(), c.data(), c.horario(), c.contato(), c.telefone(), "Concluído")));
            atualizarTabela(); status.setText("Compromisso concluído.");
        } catch (Exception e) { erro(e); }
    }

    private void whatsapp() {
        try {
            executar(new WhatsAppCommand(selecionado()));
            status.setText("Lembrete preparado. Confirme o envio no WhatsApp.");
        } catch (Exception e) { erro(e); }
    }

    private void consultarComTratamento() {
        try { atualizarTabela(); } catch (Exception e) { erro(e); }
    }

    private void atualizarTabela() throws Exception {
        String f = (String) filtro.getSelectedItem();
        LocalDate dia = "Por data".equals(f) ? lerData(dataFiltro.getText()) : null;
        List<Compromisso> novos = dao.consultar(f, dia);
        limpar();
        registros = novos;
        modelo.setRowCount(0);
        for (Compromisso c : registros) modelo.addRow(new Object[]{c.codigo(), c.descricao(), c.data().format(DATA), c.horario().format(HORA), c.contato(), c.telefone(), c.situacao()});
        status.setText(registros.size() + " compromisso(s). Linhas em vermelho indicam atraso.");
        LOG.finer("JTable atualizada");
    }

    private void erro(Exception e) {
        LOG.warning("Falha na operação: " + e.getClass().getSimpleName());
        JOptionPane.showMessageDialog(this, e.getMessage(), "Atenção", JOptionPane.WARNING_MESSAGE);
    }
}
