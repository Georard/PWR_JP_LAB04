package pl.edu.pwr.hyartsev.jp.client.model;

import java.time.LocalDateTime;

/**
 * Reprezentuje pojedynczy pomiar na jednej stacji
 */
public record Pomiar(
        LocalDateTime dataPomiaru,
        Integer stanWody,
        Double temperaturaWody,
        Double przeplyw
) {}
