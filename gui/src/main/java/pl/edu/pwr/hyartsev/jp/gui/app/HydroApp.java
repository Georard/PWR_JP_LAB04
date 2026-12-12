/*
 * Uruchomienie z linii komend (z katalogu głównego projektu lab04 po wykonaniu 'mvn clean package'):
 *
 * 1) Dla Liberica JDK Full (z wbudowanym JavaFX):
 * java --module-path "gui/target/gui-1.0-SNAPSHOT.jar;gui/target/libs" -m gui/pl.edu.pwr.hyartsev.jp.gui.app.HydroApp
 *
 * 2) Dla standardowego JDK (z osobnym JavaFX SDK):
 * java --module-path "gui/target/gui-1.0-SNAPSHOT.jar;gui/target/libs;C:\sciezka\do\javafx-sdk\lib" --add-modules javafx.controls,javafx.fxml -m gui/pl.edu.pwr.hyartsev.jp.gui.app.HydroApp
 */
package pl.edu.pwr.hyartsev.jp.gui.app;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;
import java.net.URL;

public class HydroApp extends Application {

    @Override
    public void start(Stage stage) throws IOException {
        URL fxmlUrl = HydroApp.class.getResource("/pl/edu/pwr/hyartsev/jp/gui/view/main-view.fxml");
        FXMLLoader loader = new FXMLLoader(fxmlUrl);

        Scene scene = new Scene(loader.load(), 1050, 680);
        stage.setTitle("Monitor Hydrologiczny IMGW-PIB");
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}