package pl.edu.pwr.hyartsev.jp.client.config;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

import java.time.Duration;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class HydroConfig {
    public static final String DEFAULT_HYDRO_ENDPOINT = "https://danepubliczne.imgw.pl/api/data/hydro/";
    public static final Duration CONNECT_TIMEOUT = Duration.ofSeconds(10);
    public static final Duration REQUEST_TIMEOUT = Duration.ofSeconds(15);
    public static final Duration MIN_REFRESH_INTERVAL = Duration.ofSeconds(60);

}
