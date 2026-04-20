package application;

import data.DataStorage;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.layout.BorderPane;
import javafx.stage.Stage;

public class Main extends Application {

    @Override
    public void start(Stage primaryStage) throws Exception {
        // Φόρτωση όλων των δεδομένων από τα αρχεία (αν υπάρχουν)
        DataStorage.loadAllData();

        FXMLLoader loader = new FXMLLoader(getClass().getResource("MainView.fxml"));
        BorderPane root = loader.load();
        MainController controller = loader.getController();
        controller.setPrimaryStage(primaryStage);

        Scene scene = new Scene(root, 1000, 700);
        primaryStage.setTitle("MK CLINIC");
        primaryStage.setScene(scene);

        // Όταν κλείνει το παράθυρο, αποθήκευση όλων των δεδομένων
        primaryStage.setOnCloseRequest(event -> {
            DataStorage.saveAllData();
        });

        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}