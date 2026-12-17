package com.ertag.ui;

import com.ertag.ErTagApplication;
import com.ertag.service.LogService;
import org.springframework.boot.SpringApplication;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.jdbc.core.JdbcTemplate;

import java.io.File;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

/**
 * Переименовывает папки в указанной директории согласно этапам обработки.
 * ^ ==> flac
 * _ ==> work
 * иное ==> work
 * Использует таблицы stage и stage_prf_sff.
 * Разделитель — '~'.
 * Логирование через LogService (режимы debug/work).
 *
 * @author alex.garag
 * @version 1.0
 * @since 2026-12-13
 */
public class RenamerDirectory {

    public static void main(String[] args) {
        ConfigurableApplicationContext context = SpringApplication.run(ErTagApplication.class, args);

        LogService log = context.getBean(LogService.class);
        JdbcTemplate jdbcTemplate = context.getBean(JdbcTemplate.class);

        String className = "RenamerDirectory";
        String description = "переименование папок";
        log.startMethod(className, description);

        String[] flac = getPrefixSuffix(jdbcTemplate, "FLAC");
        if (flac == null) {
            log.warning("Нет активной записи в stage_prf_sff для этапа FLAC.");
            context.close();
            return;
        }

        String[] work = getPrefixSuffix(jdbcTemplate, "WORK");
        if (work == null) {
            log.warning("Нет активной записи в stage_prf_sff для этапа WORK.");
            context.close();
            return;
        }

        String flacPrefix = flac[0];
        String flacSuffix = flac[1];
        String workPrefix = work[0];
        String workSuffix = work[1];

        log.debug("FLAC: prefix=" + flacPrefix + ", suffix=" + flacSuffix);
        log.debug("WORK: prefix=" + workPrefix + ", suffix=" + workSuffix);

        Scanner scanner = new Scanner(System.in);
        System.out.print("Введите путь к директории с папками: ");
        String folderPath = scanner.nextLine().trim();

        File root = new File(folderPath);
        if (!root.exists() || !root.isDirectory()) {
            log.warning("Указанный путь не является директорией: " + folderPath);
            context.close();
            scanner.close();
            return;
        }

        log.info("Целевая директория: " + folderPath);

        File[] subfolders = root.listFiles(File::isDirectory);
        if (subfolders == null) {
            log.warning("Нет доступа к директории: " + folderPath);
            context.close();
            scanner.close();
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
                    log.warning("Файл с именем '" + newName + "' уже существует. Пропуск.");
                } else {
                    if (subfolder.renameTo(newFile)) {
                        count++;
                        log.debug("  [OK] " + subfolder.getName() + " -> " + newName);
                    } else {
                        log.warning("Не удалось переименовать: " + subfolder.getName());
                    }
                }
            }
        }

        log.info("Всего переименовано папок: " + count);

        log.endMethod(className, description);
        context.close();
        scanner.close();
    }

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
            sb.append(prefix.trim()).append("~");
        }
        sb.append(body);
        if (suffix != null && !suffix.isBlank()) {
            sb.append("~").append(suffix.trim());
        }
        return sb.toString();
    }
}