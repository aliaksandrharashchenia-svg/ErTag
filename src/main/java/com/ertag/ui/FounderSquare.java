package com.ertag.ui;

import com.ertag.ErTagApplication;
import com.ertag.db.dao.SquareDao;
import com.ertag.db.dao.SquareDirectoryDao;
import com.ertag.db.dao.SquareStageDao;
import com.ertag.model.Square;
import com.ertag.model.SquareDirectory;
import com.ertag.model.SquareStage;
import com.ertag.service.LogService;
import org.springframework.boot.SpringApplication;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.jdbc.core.JdbcTemplate;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

/**
 * Сканирует директорию с папками исполнителей и заполняет таблицы:
 * square (исполнители), square_directory (директории),
 * square_stage (этапы обработки). Разделитель — '~'.
 *
 * @author alex.garag
 * @version 1.0
 * @since 2026-12-12
 */
public class FounderSquare {

    private static class StageRule {
        long stageId;
        String prefix;
        String suffix;
        String stageName;

        StageRule(long stageId, String prefix, String suffix, String stageName) {
            this.stageId = stageId;
            this.prefix = prefix;
            this.suffix = suffix;
            this.stageName = stageName;
        }
    }

    public static void main(String[] args) {
        ConfigurableApplicationContext context = SpringApplication.run(ErTagApplication.class, args);

        LogService log = context.getBean(LogService.class);
        SquareDao squareDao = context.getBean(SquareDao.class);
        SquareDirectoryDao directoryDao = context.getBean(SquareDirectoryDao.class);
        SquareStageDao stageDao = context.getBean(SquareStageDao.class);
        JdbcTemplate jdbcTemplate = context.getBean(JdbcTemplate.class);

        String className = "FounderSquare";
        String description = "поиск исполнителей";
        log.startMethod(className, description);

        List<StageRule> rules = loadRules(jdbcTemplate);

        if (rules.isEmpty()) {
            log.warning("В таблице stage_prf_sff нет активных записей.");
            context.close();
            return;
        }

        Scanner scanner = new Scanner(System.in);
        System.out.print("Введите путь к директории с папками исполнителей: ");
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
        List<String> errors = new ArrayList<>();

        for (File subfolder : subfolders) {
            String folderName = subfolder.getName().trim();
            if (folderName.isEmpty()) {
                continue;
            }

            List<StageRule> matches = findMatches(rules, folderName);

            if (matches.isEmpty()) {
                errors.add("Папка '" + folderName + "': не найден подходящий префикс/суффикс.");
                continue;
            }

            if (matches.size() > 1) {
                errors.add("Папка '" + folderName + "': неоднозначность (найдено " + matches.size() + " правил).");
                continue;
            }

            StageRule rule = matches.get(0);
            String artistName = cleanName(folderName, rule.prefix, rule.suffix);

            if (artistName.isEmpty()) {
                errors.add("Папка '" + folderName + "': имя исполнителя пустое после очистки.");
                continue;
            }

            Square square = new Square();
            square.setName(artistName);
            square.setDescription("Создано из папки: " + folderName);
            squareDao.save(square);

            Long squareId = jdbcTemplate.queryForObject(
                    "SELECT id FROM square WHERE name = ? ORDER BY id DESC LIMIT 1",
                    Long.class, artistName);

            SquareDirectory dir = new SquareDirectory();
            dir.setSquareId(squareId);
            dir.setName(subfolder.getAbsolutePath());
            dir.setDescription("Правило: " + rule.stageName + " (prefix=" + rule.prefix + ", suffix=" + rule.suffix + ")");
            directoryDao.save(dir);

            SquareStage ss = new SquareStage();
            ss.setSquareId(squareId);
            ss.setStageId(rule.stageId);
            ss.setName(rule.stageName);
            ss.setDescription("Автоматически создано по правилу папки");
            stageDao.save(ss);

            count++;
            log.debug("  [OK] " + artistName + " (id=" + squareId + ", этап=" + rule.stageName + ")");
        }

        if (!errors.isEmpty()) {
            log.info("--- ОШИБКИ ОБРАБОТКИ ---");
            for (String error : errors) {
                log.warning("  " + error);
            }
        }

        log.info("Ошибок: " + errors.size());
        log.info("Всего обработано папок: " + count);

        log.endMethod(className, description);
        context.close();
        scanner.close();
    }

    private static List<StageRule> loadRules(JdbcTemplate jdbcTemplate) {
        String sql = "SELECT sps.stage_id, sps.prefix, sps.suffix, s.name AS stage_name " +
                "FROM stage_prf_sff sps " +
                "JOIN stage s ON s.id = sps.stage_id " +
                "WHERE sps.closed_at IS NULL";
        List<Map<String, Object>> rows = jdbcTemplate.queryForList(sql);
        List<StageRule> rules = new ArrayList<>();
        for (Map<String, Object> row : rows) {
            long stageId = ((Number) row.get("stage_id")).longValue();
            String prefix = (String) row.get("prefix");
            String suffix = (String) row.get("suffix");
            String stageName = (String) row.get("stage_name");
            rules.add(new StageRule(stageId, prefix, suffix, stageName));
        }
        return rules;
    }

    private static List<StageRule> findMatches(List<StageRule> rules, String folderName) {
        List<StageRule> matches = new ArrayList<>();
        for (StageRule rule : rules) {
            if (matchesRule(folderName, rule)) {
                matches.add(rule);
            }
        }
        return matches;
    }

    private static boolean matchesRule(String folderName, StageRule rule) {
        boolean prefixOk = rule.prefix == null || rule.prefix.isBlank() || folderName.startsWith(rule.prefix + "~");
        boolean suffixOk = rule.suffix == null || rule.suffix.isBlank() || folderName.endsWith("~" + rule.suffix);
        return prefixOk && suffixOk;
    }

    private static String cleanName(String folderName, String prefix, String suffix) {
        String result = folderName;
        if (prefix != null && !prefix.isBlank() && result.startsWith(prefix + "~")) {
            result = result.substring(prefix.length() + 1).trim();
        }
        if (suffix != null && !suffix.isBlank() && result.endsWith("~" + suffix)) {
            result = result.substring(0, result.length() - suffix.length() - 1).trim();
        }
        return result;
    }
}