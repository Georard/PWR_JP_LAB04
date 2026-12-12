package pl.edu.pwr.hyartsev.jp.client.service;

import pl.edu.pwr.hyartsev.jp.client.model.StacjaHydro;

import java.time.Duration;
import java.util.List;

public record RefreshResult(
        boolean executedNetworkCall,
        int newMeasurementsCount,
        Duration remainingCooldown,
        List<StacjaHydro> stations
) {}
