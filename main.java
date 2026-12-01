import java.io.BufferedReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class main {

    public static void main(String[] args) {
        Path logFile = Path.of("app.log");
        Map<String, Integer> levelCounts = new HashMap<>();
        Map<String, Integer> errorCounts = new HashMap<>();
        int totalLines = 0;

        try (BufferedReader reader = Files.newBufferedReader(logFile)) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.isBlank()) {
                    continue;
                }
                totalLines++;

                String[] parts = line.trim().split("\\s+", 3);
                if (parts.length < 3) {
                    levelCounts.put("MALFORMED", levelCounts.getOrDefault("MALFORMED", 0) + 1);
                    continue;
                }

                String level = parts[1].toUpperCase();
                String message = parts[2].trim();

                levelCounts.put(level, levelCounts.getOrDefault(level, 0) + 1);

                if (level.equals("ERROR")) {
                    errorCounts.put(message, errorCounts.getOrDefault(message, 0) + 1);
                }
            }

            List<String> errorMessages = new ArrayList<>(errorCounts.keySet());
            errorMessages.sort((a, b) -> errorCounts.get(b) - errorCounts.get(a));

            StringBuilder report = new StringBuilder();
            report.append("Total lines: ").append(totalLines).append("\n");
            report.append("Levels: ").append(levelCounts).append("\n");
            report.append("Top errors:\n");
            for (int i = 0; i < Math.min(3, errorMessages.size()); i++) {
                String msg = errorMessages.get(i);
                report.append("  ").append(errorCounts.get(msg)).append("x - ").append(msg).append("\n");
            }

            System.out.print(report);
            Files.writeString(Path.of("summary.txt"), report.toString());
        } catch (IOException e) {
            System.out.println("Error reading or writing file: " + e.getMessage());
        }
    }
}
