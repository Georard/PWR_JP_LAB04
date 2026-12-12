package pl.edu.pwr.hyartsev.jp.client.repository;

import pl.edu.pwr.hyartsev.jp.client.model.Pomiar;
import pl.edu.pwr.hyartsev.jp.client.model.StacjaHydro;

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

    public int zapiszNoweDane(List<OdczytZApi> odczyty) {
        int liczbaNowych = 0;

        // sprawdzenie, czy już istnieje w mapie
        for (OdczytZApi odczyt : odczyty) {
            StacjaHydro metadane = odczyt.stacja();
            StacjaHydro stacjaWRepo = stacje.computeIfAbsent(
                    metadane.getIdStacji(),
                    id -> metadane
            );

            // dodanie nowych pomiarów na stacji
            if (odczyt.pomiar() != null && stacjaWRepo.dodajPomiarJesliNowy(odczyt.pomiar())) {
                liczbaNowych++;
            }
        }
        return liczbaNowych;
    }

    public Collection<StacjaHydro> pobierzWszystkieStacje() {
        return Collections.unmodifiableCollection(stacje.values());
    }

    public Optional<StacjaHydro> znajdzPoId(String idStacji) {
        return Optional.ofNullable(stacje.get(idStacji));
    }
}