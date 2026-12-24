package crm;

import crm.database.DatabaseConnection;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.stage.Stage;

/**
 * Clasa principală a aplicației CRM JavaFX.
 * Punctul de intrare în aplicație.
 *
 * Proiect realizat de: Stici Denis
 */
public class Main extends Application {

    @Override
    public void start(Stage primaryStage) throws Exception {
        // Inițializăm baza de date
        DatabaseConnection.getInstance();

        // Încărcăm fereastra principală
        FXMLLoader loader = new FXMLLoader(
            getClass().getResource("/fxml/main.fxml")
        );
        Scene scene = new Scene(loader.load(), 1280, 800);

        // Aplicăm CSS
        scene.getStylesheets().add(
            getClass().getResource("/css/style.css").toExternalForm()
        );

        primaryStage.setTitle("CRM System — Stici Denis");
        primaryStage.setScene(scene);
        primaryStage.setMinWidth(1024);
        primaryStage.setMinHeight(700);
        primaryStage.show();
    }

    @Override
    public void stop() {
        // Închidem conexiunea la baza de date la ieșire
        DatabaseConnection.getInstance().closeConnection();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
