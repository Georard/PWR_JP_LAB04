package pl.edu.pwr.hyartsev.jp.client.web.rawdto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * DTO dla pobierania surowych danych z sieci,
 * dopasowana do parsowania Jsona
 */
@NoArgsConstructor
@Getter
@JsonIgnoreProperties(ignoreUnknown = true)
public class ImgwHydroDto {

    @JsonProperty("id_stacji")
    private String idStacji;

    @JsonProperty("stacja")
    private String stacja;

    @JsonProperty("rzeka")
    private String rzeka;

    @JsonProperty("wojewodztwo")
    private String wojewodztwo;

    @JsonProperty("stan_wody")
    private String stanWody;

    @JsonProperty("stan_wody_data_pomiaru")
    private String stanWodyDataPomiaru;

    @JsonProperty("stan_ostrzegawczy")
    private String stanOstrzegawczy;

    @JsonProperty("stan_alarmowy")
    private String stanAlarmowy;

    @JsonProperty("temperatura_wody")
    private String temperaturaWody;

    @JsonProperty("przelyw")
    private String przeplyw;

}