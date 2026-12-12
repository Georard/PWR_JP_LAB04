package pl.edu.pwr.hyartsev.jp.client.web.parsers;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import pl.edu.pwr.hyartsev.jp.client.web.rawdto.ImgwHydroDto;

import java.util.List;

/**
 * Parser Jsona
 * Razem z HydroMapper wchodzi do warstwy translacji
 */
public class HydroJsonParser {

    private final ObjectMapper objectMapper = new ObjectMapper();

    public List<ImgwHydroDto> parse(String rawJson) throws JsonProcessingException {
        return objectMapper.readValue(rawJson, new TypeReference<List<ImgwHydroDto>>() {});
    }
}