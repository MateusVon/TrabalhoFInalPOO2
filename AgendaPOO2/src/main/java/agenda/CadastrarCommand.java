package agenda;

import java.util.logging.Logger;

public class CadastrarCommand implements Command {
    private final CompromissoDAO dao;
    private final Compromisso compromisso;

    public CadastrarCommand(CompromissoDAO dao, Compromisso compromisso) {
        this.dao = dao;
        this.compromisso = compromisso;
    }

    @Override
    public void executar() throws Exception {
        Logger.getLogger(getClass().getName()).fine("Executando comando cadastrar");
        dao.cadastrar(compromisso);
    }
}
