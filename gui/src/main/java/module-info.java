module gui {
    requires client;
    requires javafx.controls;
    requires javafx.fxml;

    // Pozwala silnikowi JavaFX uruchomić klasę dziedziczącą po Application
    exports pl.edu.pwr.hyartsev.jp.gui.app to javafx.graphics;

    // Pozwala FXMLLoaderowi wstrzykiwać pola @FXML i wywoływać metody obsługi zdarzeń
    opens pl.edu.pwr.hyartsev.jp.gui.controller to javafx.fxml;
}