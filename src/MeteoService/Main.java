package MeteoService;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class Main {
    public static void main(String[] args) {

        String apiKey = "727d4be8-0b2e-4f0d-ac78-abc88de882d2";
        Double lat = 55.75;
        Double lon = 37.62;
        int limit = 4;
        WeatherClient client = new WeatherClient();

        try {
            String jsonResponse = client.fetchWeather(apiKey, lat, lon, limit);

            System.out.println("--- Полный ответ от сервиса ---");
            System.out.println(jsonResponse);
            System.out.println("--------------------------------\n");

            String factTemp = extractValue(jsonResponse, "temp");
            System.out.println("Текущая температура: " + factTemp + "°C");

            List<Double> avgTemps = new ArrayList<>();
            String[] parts = jsonResponse.split("\"day\":.*\"temp_avg\":");

            for (int i = 1; i < parts.length; i++) {
                // Берем число до следующей запятой или закрывающей скобки
                String val = parts[i].split("[,}]")[0].trim();
                try {
                    avgTemps.add(Double.parseDouble(val));
                } catch (NumberFormatException e) {
                    System.err.println(e.getMessage());
                }
            }

            if (!avgTemps.isEmpty()) {
                double sum = 0;
                for (double temp : avgTemps) {
                    sum += temp;
                }
                double average = sum / avgTemps.size();
                System.out.println("Средняя температура за " + avgTemps.size() + " суток: " + String.format("%.2f", average) + "°C");
            }

        } catch (Exception e) {
            System.err.println("Произошла ошибка: " + e.getMessage());
        }
    }

    private static String extractValue(String json, String key) {
        Pattern pattern = Pattern.compile("\"" + key + "\":\\s*([-+]?[0-9]*\\.?[0-9]+)");
        Matcher matcher = pattern.matcher(json);

        if (matcher.find()) {
            return matcher.group(1); // Возвращаем только то, что попало в скобки (группа 1)
        }
        return null;
    }
}
