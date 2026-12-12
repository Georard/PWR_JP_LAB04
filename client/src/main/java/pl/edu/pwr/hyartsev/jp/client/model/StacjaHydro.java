package pl.edu.pwr.hyartsev.jp.client.model;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.util.*;

/**
 * Reprezentuje pojedynczą stację hydrologiczną
 * Każda stacja zawiera w sobie historię swoich pomiarów
 */
@RequiredArgsConstructor
@Getter
public class StacjaHydro {
    private final String idStacji;
    private final String nazwa;
    private final String rzeka;
    private final String wojewodztwo;
    private final Integer stanOstrzegawczy;
    private final Integer stanAlarmowy;
    @Getter(AccessLevel.NONE)
    private final List<Pomiar> historia = new ArrayList<>();

    public boolean dodajPomiarJesliNowy(Pomiar nowyPomiar) {
        boolean istnieje = historia.stream()
                .anyMatch(p -> p.dataPomiaru().equals(nowyPomiar.dataPomiaru()));
        if (istnieje) {
            return false;
        }
        historia.add(nowyPomiar);
        historia.sort(Comparator.comparing(Pomiar::dataPomiaru));
        return true;
    }

    public Optional<Pomiar> getOstatniPomiar() {
        return historia.isEmpty()
                ? Optional.empty()
                : Optional.of(historia.getLast());
    }

    public PoziomStanu okreslPoziomStanu() {
        Integer aktualnyStan = getOstatniPomiar()
                .map(Pomiar::stanWody)
                .orElse(null);

        if (aktualnyStan == null) {
            return PoziomStanu.BRAK_DANYCH;
        }
        if (stanAlarmowy != null && aktualnyStan >= stanAlarmowy) {
            return PoziomStanu.ALARMOWY;
        }
        if (stanOstrzegawczy != null && aktualnyStan >= stanOstrzegawczy) {
            return PoziomStanu.OSTRZEGAWCZY;
        }
        if (stanOstrzegawczy == null && stanAlarmowy == null) {
            return PoziomStanu.BRAK_DANYCH;
        }
        return PoziomStanu.NORMA;
    }

    public List<Pomiar> getHistoria() {
        return Collections.unmodifiableList(historia);
    }
}
