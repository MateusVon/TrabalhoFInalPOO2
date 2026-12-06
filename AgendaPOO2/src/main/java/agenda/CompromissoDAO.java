package agenda;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Logger;

public class CompromissoDAO {
    private static final Logger LOG = Logger.getLogger(CompromissoDAO.class.getName());

    public void cadastrar(Compromisso c) throws SQLException {
        String sql = "INSERT INTO compromisso (descricao, data_compromisso, horario, contato, telefone, situacao) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection con = Banco.conectar(); PreparedStatement ps = con.prepareStatement(sql)) {
            preencher(ps, c);
            LOG.finest("Executando INSERT");
            ps.executeUpdate();
            LOG.fine("Cadastro concluído");
        }
    }

    public void alterar(Compromisso c) throws SQLException {
        String sql = "UPDATE compromisso SET descricao=?, data_compromisso=?, horario=?, contato=?, telefone=?, situacao=? WHERE codigo=?";
        try (Connection con = Banco.conectar(); PreparedStatement ps = con.prepareStatement(sql)) {
            preencher(ps, c);
            ps.setInt(7, c.codigo());
            LOG.finest("Executando UPDATE do código " + c.codigo());
            if (ps.executeUpdate() != 1) throw new SQLException("Compromisso não encontrado");
            LOG.fine("Alteração concluída");
        }
    }

    public void excluir(int codigo) throws SQLException {
        try (Connection con = Banco.conectar(); PreparedStatement ps = con.prepareStatement("DELETE FROM compromisso WHERE codigo=?")) {
            ps.setInt(1, codigo);
            LOG.finest("Executando DELETE do código " + codigo);
            if (ps.executeUpdate() != 1) throw new SQLException("Compromisso não encontrado");
            LOG.fine("Exclusão concluída");
        }
    }

    public List<Compromisso> consultar(String filtro, LocalDate data) throws SQLException {
        String sql = "SELECT * FROM compromisso";
        if (filtro.equals("Pendentes") || filtro.equals("Atrasados")) sql += " WHERE situacao=?";
        if (filtro.equals("Concluídos")) sql += " WHERE situacao=?";
        if (filtro.equals("Por data")) sql += " WHERE data_compromisso=?";
        sql += " ORDER BY data_compromisso, horario, codigo";
        List<Compromisso> lista = new ArrayList<>();
        try (Connection con = Banco.conectar(); PreparedStatement ps = con.prepareStatement(sql)) {
            if (filtro.equals("Pendentes") || filtro.equals("Atrasados")) ps.setString(1, "Pendente");
            if (filtro.equals("Concluídos")) ps.setString(1, "Concluído");
            if (filtro.equals("Por data")) ps.setDate(1, Date.valueOf(data));
            LOG.finest("Executando SELECT com filtro: " + filtro);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Compromisso c = new Compromisso(rs.getInt("codigo"), rs.getString("descricao"),
                            rs.getDate("data_compromisso").toLocalDate(), rs.getTime("horario").toLocalTime(),
                            rs.getString("contato"), rs.getString("telefone"), rs.getString("situacao"));
                    if (!filtro.equals("Atrasados") || c.atrasado()) lista.add(c);
                }
            }
        }
        LOG.fine("Consulta concluída: " + lista.size() + " registro(s)");
        return lista;
    }

    private void preencher(PreparedStatement ps, Compromisso c) throws SQLException {
        ps.setString(1, c.descricao());
        ps.setDate(2, Date.valueOf(c.data()));
        ps.setTime(3, Time.valueOf(c.horario()));
        ps.setString(4, c.contato());
        ps.setString(5, c.telefone());
        ps.setString(6, c.situacao());
        LOG.finer("Parâmetros SQL preenchidos");
    }
}
