package agenda;

import java.util.logging.Logger;

public class AlterarCommand implements Command {
    private final CompromissoDAO dao;
    private final Compromisso compromisso;

    public AlterarCommand(CompromissoDAO dao, Compromisso compromisso) {
        this.dao = dao;
        this.compromisso = compromisso;
    }

    @Override
    public void executar() throws Exception {
        Logger.getLogger(getClass().getName()).fine("Executando comando alterar");
        dao.alterar(compromisso);
    }
}
