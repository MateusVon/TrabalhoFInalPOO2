package agenda;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.logging.Logger;

public class Banco {
    private static final Logger LOG = Logger.getLogger(Banco.class.getName());
    private static final String URL = System.getProperty("agenda.jdbc.url", "jdbc:hsqldb:file:dados/agenda;shutdown=true");

    public static Connection conectar() throws SQLException {
        LOG.finer("Abrindo conexão JDBC");
        return DriverManager.getConnection(URL, "SA", "");
    }

    public static void inicializar() throws Exception {
        Files.createDirectories(Path.of("dados"));
        Class.forName("org.hsqldb.jdbcDriver");
        try (Connection con = conectar()) {
            boolean existe;
            try (ResultSet rs = con.getMetaData().getTables(null, null, "COMPROMISSO", new String[]{"TABLE"})) {
                existe = rs.next();
            }
            if (!existe) {
                try (InputStream in = Banco.class.getResourceAsStream("/banco.sql"); Statement st = con.createStatement()) {
                    if (in == null) throw new IllegalStateException("banco.sql não encontrado");
                    String sql = new String(in.readAllBytes(), StandardCharsets.UTF_8);
                    st.executeUpdate(sql.trim().replaceFirst(";\\s*$", ""));
                    LOG.fine("Tabela compromisso criada");
                }
            } else {
                LOG.fine("Tabela compromisso já existe");
            }
        }
    }
}
