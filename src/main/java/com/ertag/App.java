package com.ertag;

import com.ertag.ui.ConsoleUi;

public class App {
    public static void main(String[] args) {
        LogConfig.init();
        new ConsoleUi().start();
    }
}