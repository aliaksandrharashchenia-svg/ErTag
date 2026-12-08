package com.ertag.ui;

import com.ertag.ErTagApplication;
import com.ertag.db.dao.SquareDao;
import com.ertag.db.dao.SquareDirectoryDao;
import com.ertag.db.dao.SquareStageDao;
import com.ertag.db.dao.StageDao;
import com.ertag.model.Square;
import com.ertag.model.SquareDirectory;
import com.ertag.model.SquareStage;
import com.ertag.model.Stage;
import org.springframework.boot.SpringApplication;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.jdbc.core.JdbcTemplate;

import java.io.File;
import java.util.Arrays;
import java.util.List;
import java.util.Scanner;
import java.util.stream.Collectors;

public class FounderSquare {

    public static void main(String[] args) {
        ConfigurableApplicationContext context = SpringApplication.run(ErTagApplication.class, args);

        SquareDao squareDao = context.getBean(SquareDao.class);
        SquareDirectoryDao directoryDao = context.getBean(SquareDirectoryDao.class);
        SquareStageDao stageDao = context.getBean(SquareStageDao.class);
        StageDao stageRefDao = context.getBean(StageDao.class);
        JdbcTemplate jdbcTemplate = context.getBean(JdbcTemplate.class);

        Scanner scanner = new Scanner(System.in);

        System.out.print("Введите путь к директории: ");
        String folderPath = scanner.nextLine().trim();

        System.out.print("Введите префиксы (через запятую или пробел): ");
        List<String> prefixes = parseTokens(scanner.nextLine());

        System.out.print("Введите суффиксы (через запятую или пробел): ");
        List<String> suffixes = parseTokens(scanner.nextLine());

        File root = new File(folderPath);
        if (!root.exists() || !root.isDirectory()) {
            System.out.println("Ошибка: путь не является директорией.");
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
            String rawName = subfolder.getName();
            String cleanName = cleanName(rawName, prefixes, suffixes);

            if (cleanName.isEmpty()) {
                continue;
            }

            // 1. Генерируем ID для square
            Long squareId = jdbcTemplate.queryForObject("SELECT COALESCE(MAX(id), 0) + 1 FROM square", Long.class);

            Square square = new Square();
            square.setId(squareId);
            square.setName(cleanName);
            square.setDescription("Создано из папки: " + rawName);
            squareDao.save(square); // save теперь использует переданный id

            // 2. Генерируем ID для square_directory
            Long dirId = jdbcTemplate.queryForObject("SELECT COALESCE(MAX(id), 0) + 1 FROM square_directory", Long.class);

            SquareDirectory dir = new SquareDirectory();
            dir.setId(dirId);
            dir.setSquareId(squareId);
            dir.setName(rawName);
            dir.setDescription("Префиксы: " + prefixes + ", Суффиксы: " + suffixes);
            directoryDao.save(dir);

            // 3. Сохраняем этапы (если префикс "^")
            if (prefixes.contains("^")) {
                saveStage(stageRefDao, stageDao, jdbcTemplate, squareId, "FLAC");
                saveStage(stageRefDao, stageDao, jdbcTemplate, squareId, "MP3");
            }

            count++;
            System.out.println("  [OK] " + cleanName + " (id=" + squareId + ")");
        }

        System.out.println("\nВсего обработано папок: " + count);
        context.close();
        scanner.close();
    }

    private static List<String> parseTokens(String input) {
        if (input == null || input.isBlank()) return List.of();
        return Arrays.stream(input.split("[,\\s]+"))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .collect(Collectors.toList());
    }

    private static String cleanName(String name, List<String> prefixes, List<String> suffixes) {
        String result = name;
        for (String prefix : prefixes) {
            if (result.startsWith(prefix)) {
                result = result.substring(prefix.length()).trim();
            }
        }
        for (String suffix : suffixes) {
            if (result.endsWith(suffix)) {
                result = result.substring(0, result.length() - suffix.length()).trim();
            }
        }
        return result;
    }

    private static void saveStage(StageDao stageRefDao, SquareStageDao stageDao, JdbcTemplate jdbcTemplate, long squareId, String stageName) {
        try {
            List<Stage> stages = stageRefDao.getAll();
            Stage target = stages.stream()
                    .filter(s -> s.getName().equalsIgnoreCase(stageName))
                    .findFirst()
                    .orElse(null);

            if (target != null) {
                Long ssId = jdbcTemplate.queryForObject("SELECT COALESCE(MAX(id), 0) + 1 FROM square_stage", Long.class);

                SquareStage ss = new SquareStage();
                ss.setId(ssId);
                ss.setSquareId(squareId);
                ss.setStageId(target.getId());
                ss.setName(stageName);
                ss.setDescription("Автоматически создано для префикса ^");
                stageDao.save(ss);
            } else {
                System.err.println("  [WARN] Этап '" + stageName + "' не найден в справочнике stage.");
            }
        } catch (Exception e) {
            System.err.println("  [ERROR] Не удалось сохранить этап " + stageName + ": " + e.getMessage());
        }
    }
}