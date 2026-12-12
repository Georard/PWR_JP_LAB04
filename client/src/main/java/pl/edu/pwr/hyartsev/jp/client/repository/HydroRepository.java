package pl.edu.pwr.hyartsev.jp.client.repository;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import pl.edu.pwr.hyartsev.jp.client.config.HydroConfig;
import pl.edu.pwr.hyartsev.jp.client.model.Pomiar;
import pl.edu.pwr.hyartsev.jp.client.model.StacjaHydro;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Klasa odpowiedzialna za utrzymanie w pamięci mapy stacji.
 * Scala odpowiedzi z sieci i odrzuca duplikaty.
 */
public class HydroRepository {

    // paczka łącząca dane i metadane z jsona reprezentująca pojedynczy odczyt z api
    public record OdczytZApi(StacjaHydro stacja, Pomiar pomiar) {}

    // słownik wszystkich stacji
    private final Map<String, StacjaHydro> stacje = new LinkedHashMap<>();
    private final Path storagePath;
    private final ObjectMapper objectMapper;

    public HydroRepository() {
        this(HydroConfig.DEFAULT_HISTORY_FILE);
    }

    public HydroRepository(Path storagePath) {
        this.storagePath = storagePath;
        this.objectMapper = createObjectMapper();
        loadFromDisk();
    }

    private ObjectMapper createObjectMapper() {
        return new ObjectMapper()
                .registerModule(new JavaTimeModule())
                .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS)
                .enable(SerializationFeature.INDENT_OUTPUT);
    }

    public int zapiszNoweDane(List<OdczytZApi> odczyty) {
        int liczbaNowych = 0;
        boolean zmienionoStan = false;

        // sprawdzenie, czy już istnieje w mapie
        for (OdczytZApi odczyt : odczyty) {
            StacjaHydro metadane = odczyt.stacja();

            boolean czyNowaStacja = !stacje.containsKey(metadane.getIdStacji());

            StacjaHydro stacjaWRepo = stacje.computeIfAbsent(
                    metadane.getIdStacji(),
                    id -> metadane
            );

            if (czyNowaStacja) {
                zmienionoStan = true;
            }

            // dodanie nowych pomiarów na stacji
            if (odczyt.pomiar() != null && stacjaWRepo.dodajPomiarJesliNowy(odczyt.pomiar())) {
                liczbaNowych++;
            }
        }

        if (zmienionoStan) {
            saveToDisk();
        }

        return liczbaNowych;
    }

    public Collection<StacjaHydro> pobierzWszystkieStacje() {
        return Collections.unmodifiableCollection(stacje.values());
    }

    public Optional<StacjaHydro> znajdzPoId(String idStacji) {
        return Optional.ofNullable(stacje.get(idStacji));
    }

    private void loadFromDisk() {
        if (storagePath == null || Files.notExists(storagePath)) {
            return;
        }
        try {
            List<StoredStation> wczytane = objectMapper.readValue(
                    storagePath.toFile(),
                    new TypeReference<List<StoredStation>>() {}
            );
            for (StoredStation dto : wczytane) {
                if (dto.idStacji() != null) {
                    stacje.put(dto.idStacji(), dto.toDomain());
                }
            }
        } catch (IOException e) {
            System.err.println("Nie udało się wczytać historii z pliku " + storagePath + ": " + e.getMessage());
        }
    }

    private void saveToDisk() {
        if (storagePath == null) {
            return;
        }
        try {
            Path parent = storagePath.toAbsolutePath().getParent();
            if (parent != null) {
                Files.createDirectories(parent);
            }
            List<StoredStation> doZapisu = stacje.values().stream()
                    .map(StoredStation::fromDomain)
                    .toList();
            objectMapper.writeValue(storagePath.toFile(), doZapisu);
        } catch (IOException e) {
            System.err.println("Nie udało się zapisać historii do pliku " + storagePath + ": " + e.getMessage());
        }
    }
}