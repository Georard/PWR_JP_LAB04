package pl.edu.pwr.hyartsev.jp.client.web.http;

import pl.edu.pwr.hyartsev.jp.client.service.HydroClientException;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.HttpTimeoutException;
import java.nio.charset.StandardCharsets;

import pl.edu.pwr.hyartsev.jp.client.config.HydroConfig;

/**
 * Odpowiada za transport danych.
 * Wysyła żądania GET, a niskopoziomowe wyjątki sieciowe
 * pakuje do własnego HydroClientException.
 */
public class ImgwHttpClient {

    private final HttpClient httpClient;
    private final URI endpointUri;

    public ImgwHttpClient() {
        this(HydroConfig.DEFAULT_HYDRO_ENDPOINT);
    }

    public ImgwHttpClient(String endpointUrl) {
        this.endpointUri = URI.create(endpointUrl);
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(HydroConfig.CONNECT_TIMEOUT)
                .followRedirects(HttpClient.Redirect.NORMAL)
                .build();
    }

    public String fetchRawHydroJson() throws HydroClientException {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(endpointUri)
                .timeout(HydroConfig.REQUEST_TIMEOUT)
                .header("Accept", "application/json") // content negotiation header
                .header("User-Agent", "PWr-Lab04-HydroClient/1.0") // identyfikuje aplikację
                .GET()
                .build();

        try {
            HttpResponse<String> response = httpClient.send(
                    request,
                    HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8)
            );

            int statusCode = response.statusCode();
            if (statusCode == 429) {
                throw new HydroClientException("Przekroczono limit zapytań do API IMGW: HTTP 429. Spróbuj ponownie później.");
            }
            if (statusCode != 200) {
                throw new HydroClientException("Serwer IMGW zwrócił nieoczekiwany kod odpowiedzi: HTTP " + statusCode);
            }

            return response.body();

        } catch (HttpTimeoutException e) {
            throw new HydroClientException("Przekroczono czas oczekiwania na odpowiedź serwera IMGW.", e);
        } catch (IOException e) {
            throw new HydroClientException("Błąd połączenia sieciowego z API IMGW. Sprawdź dostęp do Internetu.", e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new HydroClientException("Pobieranie danych z IMGW zostało przerwane.", e);
        }
    }
}