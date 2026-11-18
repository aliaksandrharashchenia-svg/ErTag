package com.ertag;

import com.ertag.db.DatabaseConfig;
import com.ertag.ui.ConsoleUi;

public class App {
    public static void main(String[] args) {
        DatabaseConfig.init();
        LogConfig.init();
        new ConsoleUi().start();
    }
}