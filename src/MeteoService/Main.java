package MeteoService;

public class Main {
    public static void main(String[] args) {

        String apiKey = "727d4be8-0b2e-4f0d-ac78-abc88de882d2";
        Double lat = 55.75;
        Double lon = 37.62;
        int limit = 5;
        WeatherClient client = new WeatherClient();

        try {
            String jsonResponse = client.fetchWeather(apiKey, lat, lon, limit);

            System.out.println("--- Полный ответ от сервиса ---");
            System.out.println(jsonResponse);
            System.out.println("--------------------------------\n");

            WeatherParser.WeatherData data = WeatherParser.parse(jsonResponse);

            if (data.factTemp() != -1) {
                System.out.println("Текущая температура: " + data.factTemp() + " C");
            }
            if (!data.avgTemps().isEmpty()) {
                double averageTemp = data.avgTemps().stream()
                        .mapToDouble(Double::doubleValue)
                        .average()
                        .orElse(0.0);
                System.out.println("Средняя температура за " + data.avgTemps().size() +
                        " суток: " + String.format("%.1f", averageTemp) + "C");
            }

        } catch (Exception e) {
            System.err.println("Произошла ошибка: " + e.getMessage());
        }
    }
}
