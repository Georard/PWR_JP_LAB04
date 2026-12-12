package pl.edu.pwr.hyartsev.jp.client.repository;

import pl.edu.pwr.hyartsev.jp.client.model.Pomiar;
import pl.edu.pwr.hyartsev.jp.client.model.StacjaHydro;

import java.util.List;

record StoredStation(
        String idStacji,
        String nazwa,
        String rzeka,
        String wojewodztwo,
        Integer stanOstrzegawczy,
        Integer stanAlarmowy,
        List<Pomiar> historia
) {
    static StoredStation fromDomain(StacjaHydro stacja) {
        return new StoredStation(
                stacja.getIdStacji(),
                stacja.getNazwa(),
                stacja.getRzeka(),
                stacja.getWojewodztwo(),
                stacja.getStanOstrzegawczy(),
                stacja.getStanAlarmowy(),
                List.copyOf(stacja.getHistoria())
        );
    }

    StacjaHydro toDomain() {
        StacjaHydro stacja = new StacjaHydro(
                idStacji,
                nazwa,
                rzeka,
                wojewodztwo,
                stanOstrzegawczy,
                stanAlarmowy
        );
        if (historia != null) {
            historia.forEach(stacja::dodajPomiarJesliNowy);
        }
        return stacja;
    }
}