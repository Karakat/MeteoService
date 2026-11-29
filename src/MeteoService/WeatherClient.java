package MeteoService;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

/**
 * Класс для выполнения HTTP-запросов к API Яндекс-Погоды
 */

public class WeatherClient {
    private final HttpClient client;

    public WeatherClient() {
        this.client = HttpClient.newHttpClient();
    }

    /**
     * Получает данные о погоде в формате JSON.
     *
     * @param apiKey Ключ API Яндекса
     * @param lat    Широта
     * @param lon    Долгота
     * @param limit  Количество суток
     * @return Строка с JSON-ответом
     * @throws IOException          При ошибке сети
     * @throws InterruptedException При прерывании потока
     */

    public String fetchWeather(String apiKey, Double lat, Double lon, int limit) throws IOException, InterruptedException {

        String url = String.format("https://api.weather.yandex.ru/v2/forecast?lat=%s&lon=%s&limit=%d",
                lat, lon, limit);

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .header("X-Yandex-Weather-Key", apiKey)
                .header("Accept", "application/json")
                .GET()
                .build();

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() != 200) {
            throw new RuntimeException("Failed : HTTP error code : " + response.statusCode());
        }

        return response.body();
    }
}
