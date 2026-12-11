package com.ertag.ui;

import com.ertag.ErTagApplication;
import org.springframework.boot.SpringApplication;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.jdbc.core.JdbcTemplate;

import java.io.File;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

/**
 * Переименовывает папки в указанной директории согласно этапам обработки.
 * Использует таблицы stage и stage_prf_sff.
 *
 * @author alex.garag
 * @version 1.0
 * @since 2026-12-11
 */
public class RenamerDirectory {

    public static void main(String[] args) {
        ConfigurableApplicationContext context = SpringApplication.run(ErTagApplication.class, args);
        JdbcTemplate jdbcTemplate = context.getBean(JdbcTemplate.class);

        // Получаем префиксы и суффиксы для FLAC и WORK
        String[] flac = getPrefixSuffix(jdbcTemplate, "FLAC");
        if (flac == null) {
            System.out.println("Ошибка: нет активной записи в stage_prf_sff для этапа FLAC.");
            context.close();
            return;
        }

        String[] work = getPrefixSuffix(jdbcTemplate, "WORK");
        if (work == null) {
            System.out.println("Ошибка: нет активной записи в stage_prf_sff для этапа WORK.");
            context.close();
            return;
        }

        String flacPrefix = flac[0];
        String flacSuffix = flac[1];
        String workPrefix = work[0];
        String workSuffix = work[1];

        System.out.println("FLAC: prefix=" + flacPrefix + ", suffix=" + flacSuffix);
        System.out.println("WORK: prefix=" + workPrefix + ", suffix=" + workSuffix);

        Scanner scanner = new Scanner(System.in);
        System.out.print("Введите путь к директории с папками: ");
        String folderPath = scanner.nextLine().trim();

        File root = new File(folderPath);
        if (!root.exists() || !root.isDirectory()) {
            System.out.println("Ошибка: указанный путь не является директорией.");
            context.close();
            return;
        }

        File[] subfolders = root.listFiles(File::isDirectory);
        if (subfolders == null) {
            System.out.println("Нет доступа к директории.");
            context.close();
            return;
        }

        int count = 0;
        for (File subfolder : subfolders) {
            String rawName = subfolder.getName().trim();
            if (rawName.isEmpty()) {
                continue;
            }

            String type;
            String body;

            if (rawName.startsWith("^")) {
                type = "FLAC";
                body = rawName.substring(1).trim();
            } else if (rawName.startsWith("_")) {
                type = "WORK";
                body = rawName.substring(1).trim();
            } else {
                type = "WORK";
                body = rawName;
            }

            String prefix = type.equals("FLAC") ? flacPrefix : workPrefix;
            String suffix = type.equals("FLAC") ? flacSuffix : workSuffix;

            String newName = buildName(prefix, body, suffix);

            if (!newName.equals(subfolder.getName())) {
                File newFile = new File(root, newName);
                if (newFile.exists()) {
                    System.err.println("  [WARN] Файл с именем '" + newName + "' уже существует. Пропуск.");
                } else {
                    if (subfolder.renameTo(newFile)) {
                        count++;
                        System.out.println("  [OK] " + subfolder.getName() + " -> " + newName);
                    } else {
                        System.err.println("  [ERROR] Не удалось переименовать " + subfolder.getName());
                    }
                }
            }
        }

        System.out.println("\nВсего переименовано папок: " + count);
        context.close();
        scanner.close();
    }

    /**
     * Возвращает массив [prefix, suffix] для активной записи этапа.
     * Если активной записи нет — возвращает null.
     */
    private static String[] getPrefixSuffix(JdbcTemplate jdbcTemplate, String stageName) {
        String sql = "SELECT sps.prefix, sps.suffix " +
                "FROM stage_prf_sff sps " +
                "JOIN stage s ON s.id = sps.stage_id " +
                "WHERE s.name = ? AND sps.closed_at IS NULL " +
                "ORDER BY sps.id DESC LIMIT 1";
        List<Map<String, Object>> rows = jdbcTemplate.queryForList(sql, stageName);
        if (rows.isEmpty()) {
            return null;
        }
        Map<String, Object> row = rows.get(0);
        String prefix = (String) row.get("prefix");
        String suffix = (String) row.get("suffix");
        return new String[]{prefix, suffix};
    }

    private static String buildName(String prefix, String body, String suffix) {
        StringBuilder sb = new StringBuilder();
        if (prefix != null && !prefix.isBlank()) {
            sb.append(prefix.trim()).append("_");
        }
        sb.append(body);
        if (suffix != null && !suffix.isBlank()) {
            sb.append("_").append(suffix.trim());
        }
        return sb.toString();
    }
}