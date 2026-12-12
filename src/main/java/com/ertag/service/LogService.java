package com.ertag.service;

/**
 * Сервис для логирования.
 * Универсальный интерфейс, позволяющий в зависимости от режима (debug/work)
 * выводить разный объем информации.
 *
 * @author alex.garag
 * @version 1.0
 * @since 2026-12-12
 */
public interface LogService {

    /**
     * Логирует начало работы метода.
     * В режиме debug выводится всегда, в work — только для ключевых методов.
     */
    void startMethod(String className, String description);

    /**
     * Логирует окончание работы метода.
     * В режиме debug выводится всегда, в work — только для ключевых методов.
     */
    void endMethod(String className, String description);

    /**
     * Логирует промежуточное сообщение (выводится только в debug).
     */
    void debug(String message);

    /**
     * Логирует информационное сообщение (выводится в debug и work).
     */
    void info(String message);

    /**
     * Логирует предупреждение (выводится в debug и work).
     */
    void warning(String message);
}