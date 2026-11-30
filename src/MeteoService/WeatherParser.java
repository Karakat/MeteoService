package MeteoService;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class WeatherParser {
    // Паттерн для поиска всех значений temp_avg
    private static final Pattern AVG_TEMP_PATTERN = Pattern.compile("\"temp_avg\":\\s*([-+]?[0-9]*\\.?[0-9]+)");

    public static WeatherData parse(String json) {
        Double factTemp = extractDouble(json, "temp");
        List<Double> avgTemps = new ArrayList<>();

        // Ищем все вхождения temp_avg
        Matcher matcher = AVG_TEMP_PATTERN.matcher(json);
        while (matcher.find()) {
            int currentPos = matcher.start();

            // Ищем ближайший ключ перед найденным числом
            String nearestKey = findNearestKey(json, currentPos);

            // Если ближайший ключ — это "day", добавляем в список
            if ("day".equals(nearestKey)) {
                try {
                    avgTemps.add(Double.parseDouble(matcher.group(1)));
                } catch (NumberFormatException e) {
                    System.err.println("Произошла ошибка: " + e.getMessage());
                }
            }
        }

        return new WeatherData(factTemp, avgTemps);
    }

    /**
     * Ищет ближайший ключ перед указанной позицией в строке.
     * Возвращает название ключа (например, "day", "morning" и т.д.)
     */
    private static String findNearestKey(String json, int pos) {
        // Список ключей, которые могут предшествовать temp_avg
        String[] keys = {"\"day\":", "\"morning\":", "\"evening\":", "\"night\":", "\"day_short\":"};
        String nearestKey = "";
        int maxIndex = -1;

        for (String key : keys) {
            int index = json.lastIndexOf(key, pos);
            if (index != -1 && index > maxIndex) {
                maxIndex = index;
                // Очищаем ключ от кавычек и двоеточия для сравнения
                nearestKey = key.replace("\"", "").replace(":", "");
            }
        }
        return nearestKey;
    }

    private static Double extractDouble(String json, String key) {
        Pattern pattern = Pattern.compile("\"" + key + "\":\\s*([-+]?[0-9]*\\.?[0-9]+)");
        Matcher matcher = pattern.matcher(json);
        if (matcher.find()) {
            try {
                return Double.parseDouble(matcher.group(1));
            } catch (NumberFormatException e) {
                return null;
            }
        }
        return null;
    }

    public record WeatherData(Double factTemp, List<Double> avgTemps) {
    }
}
