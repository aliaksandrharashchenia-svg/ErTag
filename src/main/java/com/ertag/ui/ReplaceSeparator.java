package com.ertag.ui;

import java.io.File;
import java.util.Scanner;

/**
 * Заменяет разделитель '_' на '~' в именах папок указанной директории.
 *
 * @author alex.garag
 * @version 1.0
 * @since 2026-12-12
 */
public class ReplaceSeparator {

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        System.out.print("Введите путь к директории: ");
        String folderPath = scanner.nextLine().trim();
        scanner.close();

        File root = new File(folderPath);
        if (!root.exists() || !root.isDirectory()) {
            System.out.println("Ошибка: указанный путь не является директорией.");
            return;
        }

        File[] subfolders = root.listFiles(File::isDirectory);
        if (subfolders == null) {
            System.out.println("Нет доступа к директории.");
            return;
        }

        int count = 0;
        for (File subfolder : subfolders) {
            String oldName = subfolder.getName();
            if (!oldName.contains("_")) {
                continue;
            }

            String newName = oldName.replace('_', '~');
            File newFile = new File(root, newName);

            if (newFile.exists()) {
                System.err.println("  [WARN] Папка '" + newName + "' уже существует. Пропуск.");
                continue;
            }

            if (subfolder.renameTo(newFile)) {
                count++;
                System.out.println("  [OK] " + oldName + " -> " + newName);
            } else {
                System.err.println("  [ERROR] Не удалось переименовать: " + oldName);
            }
        }

        System.out.println("\nВсего переименовано папок: " + count);
    }
}