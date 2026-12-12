package pl.edu.pwr.hyartsev.jp.client.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import lombok.AllArgsConstructor;
import pl.edu.pwr.hyartsev.jp.client.config.HydroConfig;
import pl.edu.pwr.hyartsev.jp.client.model.StacjaHydro;
import pl.edu.pwr.hyartsev.jp.client.repository.HydroRepository;
import pl.edu.pwr.hyartsev.jp.client.repository.HydroRepository.OdczytZApi;
import pl.edu.pwr.hyartsev.jp.client.web.http.ImgwHttpClient;
import pl.edu.pwr.hyartsev.jp.client.web.parsers.HydroJsonParser;
import pl.edu.pwr.hyartsev.jp.client.web.parsers.HydroMapper;
import pl.edu.pwr.hyartsev.jp.client.web.rawdto.ImgwHydroDto;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

/**
 * Fasada. Blokuje częste żądania do API.
 * Koordynuje przepływ pracy.
 */
@AllArgsConstructor
public class HydroService {

    private final ImgwHttpClient httpClient;
    private final HydroJsonParser jsonParser;
    private final HydroMapper mapper;
    private final HydroRepository repository;
    private final Duration minRefreshInterval;

    private Instant lastFetchTime;

    public HydroService() {
        this(
                new ImgwHttpClient(),
                new HydroJsonParser(),
                new HydroMapper(),
                new HydroRepository(),
                HydroConfig.MIN_REFRESH_INTERVAL
        );
    }

    // widoczność pakietowa
    HydroService(ImgwHttpClient httpClient,
                        HydroJsonParser jsonParser,
                        HydroMapper mapper,
                        HydroRepository repository,
                        Duration minRefreshInterval) {
        this.httpClient = httpClient;
        this.jsonParser = jsonParser;
        this.mapper = mapper;
        this.repository = repository;
        this.minRefreshInterval = minRefreshInterval;
    }

    // wzajemne wykluczania, kolejka wątków + widoczność w pamięci
    public synchronized RefreshResult refreshData() throws HydroClientException {
        Duration remaining = getRemainingCooldown();
        if (!remaining.isZero()) {
            return new RefreshResult(false, 0, remaining, getAllStations());
        }

        try {
            // zapytanie do API
            String rawJson = httpClient.fetchRawHydroJson();
            // przetworzenie na DTO
            List<ImgwHydroDto> dtos = jsonParser.parse(rawJson);
            // mapowanie na czysty model dla gui
            List<OdczytZApi> mappedReadings = mapper.mapAll(dtos);
            // zapisanie nowych danych do repo
            int addedCount = repository.zapiszNoweDane(mappedReadings);
            // zapisanie czasu ostatniego przeniesienia
            lastFetchTime = Instant.now();
            return new RefreshResult(true, addedCount, Duration.ZERO, getAllStations());

        } catch (JsonProcessingException e) {
            throw new HydroClientException("Błąd podczas parsowania odpowiedzi JSON z API IMGW.", e);
        }
    }

    public List<StacjaHydro> getAllStations() {
        return List.copyOf(repository.pobierzWszystkieStacje());
    }

    public Optional<StacjaHydro> findStationById(String idStacji) {
        return repository.znajdzPoId(idStacji);
    }

    public synchronized Duration getRemainingCooldown() {
        if (lastFetchTime == null) {
            return Duration.ZERO;
        }
        Duration elapsed = Duration.between(lastFetchTime, Instant.now());
        if (elapsed.compareTo(minRefreshInterval) >= 0) {
            return Duration.ZERO;
        }
        return minRefreshInterval.minus(elapsed);
    }
}
