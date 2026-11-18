package com.ertag.db.dao;

import com.ertag.db.DatabaseConfig;
import java.sql.Connection;
import java.sql.SQLException;

/**
 * Базовый класс для всех DAO, предоставляющий доступ к соединению.
 *
 * @author alex.garag
 * @version 1.0
 * @since 2026-11-18
 */
public abstract class BaseDao {

    protected Connection getConnection() throws SQLException {
        return DatabaseConfig.getDataSource().getConnection();
    }
}