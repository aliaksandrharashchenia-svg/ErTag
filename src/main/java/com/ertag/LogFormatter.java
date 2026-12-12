package com.ertag;

import java.util.logging.Formatter;
import java.util.logging.LogRecord;

/**
 * Форматтер для вывода логов в одну строку.
 * Формат: "INFO: сообщение"
 *
 * @author alex.garag
 * @version 1.0
 * @since 2026-12-12
 */
public class LogFormatter extends Formatter {

    @Override
    public String format(LogRecord record) {
        return record.getLevel() + ": " + record.getMessage() + "\n";
    }
}