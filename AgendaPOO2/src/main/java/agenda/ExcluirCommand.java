package agenda;

import java.util.logging.Logger;

public class ExcluirCommand implements Command {
    private final CompromissoDAO dao;
    private final int codigo;

    public ExcluirCommand(CompromissoDAO dao, int codigo) {
        this.dao = dao;
        this.codigo = codigo;
    }

    @Override
    public void executar() throws Exception {
        Logger.getLogger(getClass().getName()).fine("Executando comando excluir");
        dao.excluir(codigo);
    }
}
