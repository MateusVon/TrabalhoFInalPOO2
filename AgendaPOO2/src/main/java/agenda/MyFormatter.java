package agenda;

import java.util.Date;
import java.util.logging.Formatter;
import java.util.logging.LogRecord;

public class MyFormatter extends Formatter {
    @Override
    public String format(LogRecord record) {
        return record.getLongThreadID() + "::"
                + record.getLevel() + "::"
                + record.getSourceClassName() + "::"
                + record.getSourceMethodName() + "::"
                + new Date(record.getMillis()) + "::"
                + formatMessage(record).replace('\n', ' ').replace('\r', ' ')
                + System.lineSeparator();
    }
}
