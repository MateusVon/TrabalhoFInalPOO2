import agenda.*;
import java.time.*;
import java.nio.file.*;

public class TesteIntegracao {
    private static void verificar(boolean ok, String mensagem) {
        if (!ok) throw new AssertionError(mensagem);
    }
    public static void main(String[] args) throws Exception {
        Path pasta = Files.createTempDirectory("agenda-teste-");
        System.setProperty("agenda.jdbc.url", "jdbc:hsqldb:file:" + pasta.resolve("teste").toAbsolutePath() + ";shutdown=true");
        LogConfig.configurar();
        Banco.inicializar();
        Banco.inicializar();
        CompromissoDAO dao = new CompromissoDAO();
        LocalDate dia = LocalDate.now().minusDays(1);
        Compromisso c = new Compromisso(0, "Revisão de POO2", dia, LocalTime.of(14, 0), "Contato de teste", "5531999999999", "Pendente");
        new CadastrarCommand(dao, c).executar();
        var lista = dao.consultar("Todos", null);
        verificar(lista.size() == 1 && lista.get(0).codigo() > 0, "Cadastro e ID automático");
        c = lista.get(0);
        verificar(dao.consultar("Atrasados", null).size() == 1, "Filtro atraso");
        verificar(dao.consultar("Por data", dia).size() == 1, "Filtro data");
        verificar(dao.consultar("Pendentes", null).size() == 1, "Filtro pendente");
        verificar(new WhatsAppCommand(c).montarLink().toString().contains("https://wa.me/5531999999999?text="), "Link WhatsApp");
        new AlterarCommand(dao, new Compromisso(c.codigo(), "Revisão concluída", dia, c.horario(), c.contato(), c.telefone(), "Concluído")).executar();
        verificar(dao.consultar("Concluídos", null).size() == 1 && dao.consultar("Atrasados", null).isEmpty(), "Alteração e conclusão");
        new ExcluirCommand(dao, c.codigo()).executar();
        verificar(dao.consultar("Todos", null).isEmpty(), "Exclusão");
        System.out.println("OK: criação, persistência, CRUD, filtros e URL do WhatsApp");
    }
}
