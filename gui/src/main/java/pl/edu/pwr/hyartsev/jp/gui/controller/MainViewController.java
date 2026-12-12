package pl.edu.pwr.hyartsev.jp.gui.controller;

import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.scene.chart.LineChart;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import pl.edu.pwr.hyartsev.jp.client.model.Pomiar;
import pl.edu.pwr.hyartsev.jp.client.model.PoziomStanu;
import pl.edu.pwr.hyartsev.jp.client.model.StacjaHydro;
import pl.edu.pwr.hyartsev.jp.client.service.HydroClientException;
import pl.edu.pwr.hyartsev.jp.client.service.HydroService;
import pl.edu.pwr.hyartsev.jp.client.service.RefreshResult;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;

public class MainViewController {

    private static final DateTimeFormatter TABLE_DATE_FORMAT =
            DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss");
    private static final DateTimeFormatter CHART_DATE_FORMAT =
            DateTimeFormatter.ofPattern("dd-MM HH:mm");

    @FXML private TextField searchField;
    @FXML private CheckBox onlyAlertsCheckBox;
    @FXML private Button refreshButton;
    @FXML private Label statusLabel;

    @FXML private TableView<StacjaHydro> stationsTable;
    @FXML private TableColumn<StacjaHydro, String> stationCol;
    @FXML private TableColumn<StacjaHydro, String> riverCol;
    @FXML private TableColumn<StacjaHydro, Integer> waterLevelCol;
    @FXML private TableColumn<StacjaHydro, PoziomStanu> statusCol;

    @FXML private Label stationNameLabel;
    @FXML private Label riverRegionLabel;
    @FXML private Label thresholdsLabel;

    @FXML private TableView<Pomiar> historyTable;
    @FXML private TableColumn<Pomiar, LocalDateTime> dateCol;
    @FXML private TableColumn<Pomiar, Integer> historyLevelCol;
    @FXML private TableColumn<Pomiar, Double> tempCol;
    @FXML private TableColumn<Pomiar, Double> flowCol;

    @FXML private LineChart<String, Number> waterLevelChart;

    private final HydroService hydroService = new HydroService();
    private final ObservableList<StacjaHydro> masterStations = FXCollections.observableArrayList();
    private FilteredList<StacjaHydro> filteredStations;

    /**
     * Odpowiada za procesy inicjalizacyjne
     */
    @FXML
    public void initialize() {
        searchField.setPromptText("Szukaj stacji lub rzeki...");
        onlyAlertsCheckBox.setText("Tylko stany ostrzegawcze / alarmowe");
        statusLabel.setText("Gotowy");
        riverRegionLabel.setText("-");
        thresholdsLabel.setText("-");
        waterLevelChart.setAnimated(false);
        waterLevelChart.setLegendVisible(false);

        setupStationsTable();
        setupHistoryTable();
        setupFilteringAndSelection();

        masterStations.setAll(hydroService.getAllStations());
        // Automatyczne pierwsze pobranie danych przy starcie okna
        onRefreshClick();
    }

    /**
     * Ustala szerokość kolumn, określa jakie dane wyciągnąć z obiektu stacjaHydro
     * i jak je wizualnie narysować dla tabeli Stacji.
     */
    private void setupStationsTable() {
        // dopasowanie szerokości kolumn
        stationsTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);

        // ustawienie tego, co ma trafić do komórki - setCellValueFactory()
        stationCol.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getNazwa()));
        riverCol.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getRzeka()));

        waterLevelCol.setCellValueFactory(cell -> {
            Integer stan = cell.getValue().getOstatniPomiar()
                    .map(Pomiar::stanWody)
                    .orElse(null);
            return new SimpleObjectProperty<>(stan);
        });
        // setCellFactory() - odpowiada za to jak narysować komórkę
        waterLevelCol.setCellFactory(col -> createNullableNumberCell());

        statusCol.setCellValueFactory(cell -> new SimpleObjectProperty<>(cell.getValue().okreslPoziomStanu()));
        statusCol.setCellFactory(col -> new TableCell<>() {
            // odpowiada za poprawne odświeżanie się tabeli podczas jej skrolowania
            @Override
            protected void updateItem(PoziomStanu item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setStyle("");
                    return;
                }
                switch (item) {
                    case ALARMOWY -> {
                        setText("ALARMOWY");
                        setStyle("-fx-background-color: #f8d7da; -fx-text-fill: #842029; -fx-font-weight: bold;");
                    }
                    case OSTRZEGAWCZY -> {
                        setText("OSTRZEGAWCZY");
                        setStyle("-fx-background-color: #fff3cd; -fx-text-fill: #664d03; -fx-font-weight: bold;");
                    }
                    case NORMA -> {
                        setText("NORMA");
                        setStyle("-fx-background-color: #d1e7dd; -fx-text-fill: #0f5132; -fx-font-weight: bold;");
                    }
                    case BRAK_DANYCH -> {
                        setText("Brak progów");
                        setStyle("-fx-text-fill: #6c757d;");
                    }
                }
            }
        });
    }

    /**
     * Ustala szerokość kolumn, określa jakie dane wyciągnąć z obiektu stacjaHydro
     * i jak je wizualnie narysować dla tabeli Historii pomiarów.
     */
    private void setupHistoryTable() {
        historyTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);

        dateCol.setCellValueFactory(cell -> new SimpleObjectProperty<>(cell.getValue().dataPomiaru()));
        dateCol.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(LocalDateTime item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : item.format(TABLE_DATE_FORMAT));
            }
        });

        historyLevelCol.setCellValueFactory(cell -> new SimpleObjectProperty<>(cell.getValue().stanWody()));
        historyLevelCol.setCellFactory(col -> createNullableNumberCell());

        tempCol.setCellValueFactory(cell -> new SimpleObjectProperty<>(cell.getValue().temperaturaWody()));
        tempCol.setCellFactory(col -> createNullableNumberCell());

        flowCol.setCellValueFactory(cell -> new SimpleObjectProperty<>(cell.getValue().przeplyw()));
        flowCol.setCellFactory(col -> createNullableNumberCell());
    }

    /**
     * Buduje w pamięci potok reaktywnych list (Decorator)
     * i podpina obserwatory zdarzeń pod kontrolki UI.
     * Oryginalna lista masterStations zostaje przy tym nieporuszona.
     */
    private void setupFilteringAndSelection() {
        // predykat, każda stacja przechodzi przez filtr
        filteredStations = new FilteredList<>(masterStations, stacja -> true);

        // wzorzec obserwatora, czyli co nasłuchujemy podczas naszej filtracji
        searchField.textProperty().addListener((obs, oldVal, newVal) -> applyFilters());
        onlyAlertsCheckBox.selectedProperty().addListener((obs, oldVal, newVal) -> applyFilters());

        // opakowanie w sortedlist, żeby mieć możliwość filtrować w nagłówkach kolumn
        SortedList<StacjaHydro> sortedStations = new SortedList<>(filteredStations);
        sortedStations.comparatorProperty().bind(stationsTable.comparatorProperty());
        stationsTable.setItems(sortedStations);

        // sterowania prawą tabelą historii w zależności od wybranego wiersza z tabeli stacji
        stationsTable.getSelectionModel().selectedItemProperty().addListener(
                (obs, oldSelection, newSelection) -> showStationDetails(newSelection)
        );
    }

    /**
     * Jest wywoływana automatycznie przy każdej zmianie checkboxa czy wyszukiwarki.
     * Pobiera aktualny stan obu kontrolek filtrujących i przekazuje nowy warunek
     * logiczny (Predicate) do listy filtredStations
     */
    private void applyFilters() {
        // pobiera szukaną stację
        String query = searchField.getText() == null ? "" : searchField.getText().trim().toLowerCase();
        // zapamiętuje aktualny stan checkboxa
        boolean onlyAlerts = onlyAlertsCheckBox.isSelected(); // true, jeśli zaznaczony,

        // setPredicate wymusza przejście przez wszystkie stacje z FiletredList
        // i przetestowanie każdego lambdą
        // true - pasuje, pokaż; false - nie pasuje, ukryj
        filteredStations.setPredicate(stacja -> {
            // stan alarmowy lub ostrzegawczy, checkbox = true
            if (onlyAlerts) {
                PoziomStanu poziom = stacja.okreslPoziomStanu();
                if (poziom != PoziomStanu.OSTRZEGAWCZY && poziom != PoziomStanu.ALARMOWY) {
                    return false;
                }
            }
            // nie ma z czym porównywać
            if (query.isEmpty()) {
                return true;
            }
            // sprawdza dopasowania z nazwami
            return stacja.getNazwa().toLowerCase().contains(query)
                    || stacja.getRzeka().toLowerCase().contains(query);
        });
    }

    /**
     * Odpowiada za aktualizację prawego panelu w gui
     * @param stacja stacja co do której dane chcemy zobaczyć
     */
    private void showStationDetails(StacjaHydro stacja) {
        // chroni przed NullPointerException i czyści prawy panel
        if (stacja == null) {
            stationNameLabel.setText("Wybierz stację z listy");
            riverRegionLabel.setText("-");
            thresholdsLabel.setText("-");
            historyTable.getItems().clear();
            waterLevelChart.getData().clear();
            return;
        }

        // uzupełnienie GridPane (takiej karty nagłówkowej na górze prawego panelu)
        stationNameLabel.setText(stacja.getNazwa() + " (ID: " + stacja.getIdStacji() + ")");
        riverRegionLabel.setText(stacja.getRzeka() + " / woj. " + stacja.getWojewodztwo());

        String ostrz = stacja.getStanOstrzegawczy() != null ? stacja.getStanOstrzegawczy() + " cm" : "brak";
        String alarm = stacja.getStanAlarmowy() != null ? stacja.getStanAlarmowy() + " cm" : "brak";
        thresholdsLabel.setText(ostrz + " / " + alarm);

        // Przekazanie historii do TableView<Pomiar>
        historyTable.setItems(FXCollections.observableArrayList(stacja.getHistoria()));

        // budowa serii danych dla wykresu (LineChart)
        XYChart.Series<String, Number> series = new XYChart.Series<>();
        for (Pomiar pomiar : stacja.getHistoria()) {
            if (pomiar.stanWody() != null) {
                String label = pomiar.dataPomiaru().format(CHART_DATE_FORMAT);
                series.getData().add(new XYChart.Data<>(label, pomiar.stanWody()));
            }
        }
        waterLevelChart.getData().setAll(List.of(series));
    }

    /**
     * Odpowiada za uruchomienie pobierania danych z sieci w wątku roboczym w tle
     */
    @FXML
    private void onRefreshClick() {
        // zapobiega wielokrotnemu wciśnięciu
        refreshButton.setDisable(true);
        statusLabel.setText("Pobieranie danych z IMGW-PIB...");

        // zapisywanie aktualnie wybranej stacji
        String previouslySelectedId = Optional.ofNullable(stationsTable.getSelectionModel().getSelectedItem())
                .map(StacjaHydro::getIdStacji)
                .orElse(null);


        Task<RefreshResult> task = new Task<>() {
            @Override
            // uruchomi się w osobnym wątku roboczym
            protected RefreshResult call() throws HydroClientException {
                return hydroService.refreshData();
            }
        };

        task.setOnSucceeded(event -> {
            // wyciąga wynik
            RefreshResult result = task.getValue();
            // aktualizuje tabelę i
            masterStations.setAll(result.stations());

            if (result.executedNetworkCall()) {
                statusLabel.setText("Zaktualizowano (nowych pomiarów: " + result.newMeasurementsCount() + ")");
            } else {
                long sec = result.remainingCooldown().toSeconds();
                statusLabel.setText("Limit zapytań: odczekaj jeszcze " + sec + " s");
            }

            if (previouslySelectedId != null) {
                hydroService.findStationById(previouslySelectedId).ifPresent(stacja -> {
                    stationsTable.getSelectionModel().select(stacja);
                    showStationDetails(stacja);
                });
            }
            // odblokowanie przycisku
            refreshButton.setDisable(false);
        });

        task.setOnFailed(event -> {
            Throwable error = task.getException();
            statusLabel.setText("Błąd pobierania danych");
            refreshButton.setDisable(false);

            // wyświetlenie dialogowego okna alert
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Błąd komunikacji z IMGW-PIB");
            alert.setHeaderText("Nie udało się pobrać danych hydrologicznych");
            alert.setContentText(error != null ? error.getMessage() : "Nieznany błąd.");
            alert.showAndWait();
        });

        // zamknięcie okna natychmiast kończy cały proces
        Thread worker = new Thread(task, "imgw-fetch-thread");
        worker.setDaemon(true);
        worker.start();
    }

    /**
     * pomocniczy „szablon” komórki tabeli
     * @return
     * @param <S> typ obiektu reprezentującego cały wiersz tabeli
     * @param <T> typ wartości w konkretnej komórce
     */
    private <S, T> TableCell<S, T> createNullableNumberCell() {
        return new TableCell<>() {
            @Override
            protected void updateItem(T item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setText(null);
                } else {
                    setText(item == null ? "-" : item.toString());
                }
            }
        };
    }
}
