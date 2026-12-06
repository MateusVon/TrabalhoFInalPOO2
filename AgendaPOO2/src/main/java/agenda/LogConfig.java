package agenda;

import java.io.IOException;
import java.util.logging.FileHandler;
import java.util.logging.Filter;
import java.util.logging.Level;
import java.util.logging.Logger;

public class LogConfig {
    public static void configurar() throws IOException {
        Logger logger = Logger.getLogger("agenda");
        logger.setUseParentHandlers(false);
        logger.setLevel(Level.FINEST);

        FileHandler handler = new FileHandler("agenda.log", true);
        handler.setEncoding("UTF-8");
        handler.setLevel(Level.FINEST);
        Filter filtro = record -> record.getLoggerName() != null
                && (record.getLoggerName().equals("agenda") || record.getLoggerName().startsWith("agenda."));
        handler.setFilter(filtro);
        handler.setFormatter(new MyFormatter());
        logger.addHandler(handler);
        logger.fine("Logging configurado");
    }
}
