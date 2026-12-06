package agenda;

import java.awt.Desktop;
import java.net.URI;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.format.DateTimeFormatter;
import java.util.logging.Logger;

public class WhatsAppCommand implements Command {
    private final Compromisso compromisso;
    private static final Logger LOG = Logger.getLogger(WhatsAppCommand.class.getName());

    public WhatsAppCommand(Compromisso compromisso) {
        this.compromisso = compromisso;
    }

    public URI montarLink() {
        String mensagem = "Olá, " + compromisso.contato() + "! Lembrete: " + compromisso.descricao()
                + " em " + compromisso.data().format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))
                + " às " + compromisso.horario().format(DateTimeFormatter.ofPattern("HH:mm")) + ".";
        String texto = URLEncoder.encode(mensagem, StandardCharsets.UTF_8);
        LOG.finer("Texto do lembrete codificado na URL");
        return URI.create("https://wa.me/" + compromisso.telefone() + "?text=" + texto);
    }

    @Override
    public void executar() throws Exception {
        LOG.fine("Executando comando preparar lembrete WhatsApp");
        URI url = montarLink();
        if (!Desktop.isDesktopSupported() || !Desktop.getDesktop().isSupported(Desktop.Action.BROWSE)) {
            throw new IllegalStateException("O navegador padrão não está disponível neste computador.");
        }
        Desktop.getDesktop().browse(url);
        LOG.fine("Navegador solicitado; envio depende do usuário");
    }
}
