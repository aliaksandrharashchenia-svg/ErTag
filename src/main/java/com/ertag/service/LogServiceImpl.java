package com.ertag.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.logging.Logger;

/**
 * Реализация сервиса логирования на основе java.util.logging.
 * Управляет выводом в зависимости от режима (debug/work).
 * Добавляет разделители между блоками.
 *
 * @author alex.garag
 * @version 1.0
 * @since 2026-12-12
 */
@Service
public class LogServiceImpl implements LogService {

    private static final Logger logger = Logger.getLogger(LogServiceImpl.class.getName());
    private static final SimpleDateFormat DATE_FORMAT = new SimpleDateFormat("dd.MM.yyyy HH:mm");
    private static final String SEPARATOR = "-----";

    private final boolean isDebug;

    public LogServiceImpl(@Value("${ertag.logging.level:debug}") String level) {
        this.isDebug = "debug".equalsIgnoreCase(level);
    }

    @Override
    public void startMethod(String className, String description) {
        if (isDebug || isKeyMethod(className)) {
            logger.info(SEPARATOR);
            logger.info(className + " (" + description + ") начат: " + DATE_FORMAT.format(new Date()));
        }
    }

    @Override
    public void endMethod(String className, String description) {
        if (isDebug || isKeyMethod(className)) {
            logger.info(className + " (" + description + ") закончен: " + DATE_FORMAT.format(new Date()));
//            logger.info(SEPARATOR);
        }
    }

    @Override
    public void debug(String message) {
        if (isDebug) {
            logger.info(message);
        }
    }

    @Override
    public void info(String message) {
        logger.info(message);
    }

    @Override
    public void warning(String message) {
        logger.warning(message);
    }

    private boolean isKeyMethod(String className) {
        return true;
    }
}