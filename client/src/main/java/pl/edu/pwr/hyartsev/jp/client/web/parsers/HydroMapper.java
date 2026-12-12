package pl.edu.pwr.hyartsev.jp.client.web.parsers;

import pl.edu.pwr.hyartsev.jp.client.model.Pomiar;
import pl.edu.pwr.hyartsev.jp.client.model.StacjaHydro;
import pl.edu.pwr.hyartsev.jp.client.repository.HydroRepository.OdczytZApi;
import pl.edu.pwr.hyartsev.jp.client.web.rawdto.ImgwHydroDto;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Optional;

/**
 * Klasa odpowiedzialna za parsowanie surowych danych
 * z DTO na obiekty czystego modelu domenowego do gui
 */
public class HydroMapper {

    private static final DateTimeFormatter IMGW_DATE_FORMAT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public List<OdczytZApi> mapAll(List<ImgwHydroDto> dtos) {
        if (dtos == null || dtos.isEmpty()) {
            return List.of();
        }
        return dtos.stream()
                .map(this::mapSingle)
                .flatMap(Optional::stream)
                .toList();
    }

    public Optional<OdczytZApi> mapSingle(ImgwHydroDto dto) {
        if (dto == null || isBlank(dto.getIdStacji()) || isBlank(dto.getStacja())) {
            return Optional.empty();
        }

        StacjaHydro stacja = new StacjaHydro(
                dto.getIdStacji().trim(),
                dto.getStacja().trim(),
                normalizeText(dto.getRzeka()),
                normalizeText(dto.getWojewodztwo()),
                parseInteger(dto.getStanOstrzegawczy()),
                parseInteger(dto.getStanAlarmowy())
        );

        Pomiar pomiar = mapPomiar(dto).orElse(null);
        return Optional.of(new OdczytZApi(stacja, pomiar));
    }

    private Optional<Pomiar> mapPomiar(ImgwHydroDto dto) {
        LocalDateTime dataPomiaru = parseDateTime(dto.getStanWodyDataPomiaru());
        if (dataPomiaru == null) {
            return Optional.empty();
        }

        return Optional.of(new Pomiar(
                dataPomiaru,
                parseInteger(dto.getStanWody()),
                parseDouble(dto.getTemperaturaWody()),
                parseDouble(dto.getPrzeplyw())
        ));
    }

    private Integer parseInteger(String value) {
        if (isBlank(value)) {
            return null;
        }
        try {
            return Integer.parseInt(value.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private Double parseDouble(String value) {
        if (isBlank(value)) {
            return null;
        }
        try {
            return Double.parseDouble(value.trim().replace(',', '.'));
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private LocalDateTime parseDateTime(String value) {
        if (isBlank(value)) {
            return null;
        }
        try {
            return LocalDateTime.parse(value.trim(), IMGW_DATE_FORMAT);
        } catch (DateTimeParseException e) {
            return null;
        }
    }

    private String normalizeText(String value) {
        return isBlank(value) ? "Brak danych" : value.trim();
    }

    // własna metoda sprawdzająca, czy wartość z dto null, czy pusta
    private boolean isBlank(String value) {
            return value == null || value.isBlank() || "null".equalsIgnoreCase(value.trim());
    }
}