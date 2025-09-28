package com.example.slack_bolt_demo.weather;

import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

@Service
public class WeatherService {
    private final WebClient web;

    public WeatherService(WebClient.Builder builder) {
        this.web = builder.build();
    }

    public Mono<String> fetchCurrentWeather(String query) {
        String q = query == null ? "" : query.trim();
        if (q.isEmpty()) {
            return Mono.just("使い方: `/weather 東京` のように地名を指定してください。");
        }
        return web.get().uri(uriBuilder -> uriBuilder
                    .scheme("https")
                    .host("geocoding-api.open-meteo.com")
                    .path("/v1/search")
                    .queryParam("name", q)          // ← エンコードはWebClientが行う
                    .queryParam("count", 1)
                    .queryParam("language", "ja")
                    .queryParam("format", "json")
                    .build())
                .retrieve()
                .bodyToMono(com.fasterxml.jackson.databind.JsonNode.class)
                .flatMap(geo -> {
                    var results = geo.get("results");
                    if (results == null || !results.isArray() || results.isEmpty()) {
                        return Mono.just("場所が見つかりませんでした: " + q);
                    }
                    var first = results.get(0);
                    double lat = first.get("latitude").asDouble();
                    double lon = first.get("longitude").asDouble();
                    String where = first.get("name").asText()
                            // + (first.hasNonNull("admin1") ? " " + first.get("admin1").asText() : "")
                            + (first.hasNonNull("country") ? " (" + first.get("country").asText() + ")" : "");

                    // 予報APIも uriBuilder で
                    Mono<String> tryNew = web.get().uri(b -> b
                                .scheme("https")
                                .host("api.open-meteo.com")
                                .path("/v1/forecast")
                                .queryParam("latitude", lat)
                                .queryParam("longitude", lon)
                                .queryParam("current",
                                        "temperature_2m,apparent_temperature,relative_humidity_2m,wind_speed_10m,weather_code")
                                .queryParam("timezone", "Asia/Tokyo")
                                .build())
                            .retrieve()
                            .bodyToMono(com.fasterxml.jackson.databind.JsonNode.class)
                            .map(fc -> {
                                var cur = fc.get("current");
                                if (cur == null) throw new IllegalStateException("current not found");
                                double temp = cur.get("temperature_2m").asDouble();
                                double feels = cur.get("apparent_temperature").asDouble();
                                int rh = cur.get("relative_humidity_2m").asInt();
                                double wind = cur.get("wind_speed_10m").asDouble();
                                int code = cur.get("weather_code").asInt();
                                return """
                                        *%s の現在の天気*
                                        気温: %.1f°C（体感 %.1f°C）
                                        湿度: %d%%
                                        風速: %.1f m/s
                                        天気コード: %d
                                        """.formatted(where, temp, feels, rh, wind, code);
                            });

                    return tryNew;
                })
                .onErrorResume(e -> {
                    e.printStackTrace();
                    return Mono.just("天気API呼び出しでエラーが発生しました。しばらくしてからお試しください。");
                });
    }
}