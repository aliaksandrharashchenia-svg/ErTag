package com.ertag;

import java.util.logging.Level;
import java.util.logging.Logger;

public class LogConfig {
    // Статическое поле хранит ссылку, чтобы GC не удалил логгер
    private static final Logger JAUDIOTAGGER_LOGGER = Logger.getLogger("org.jaudiotagger");

    public static void disableJaudiotaggerLogs() {
        JAUDIOTAGGER_LOGGER.setLevel(Level.OFF);
    }
}