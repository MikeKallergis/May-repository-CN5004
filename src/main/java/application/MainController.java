package application;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;
import java.io.IOException;

public class MainController {
    @FXML private StackPane contentPane;
    @FXML private Label statusLabel;
    private Stage primaryStage;

    @FXML
    public void initialize() {
        showDoctors(); // αρχική οθόνη
    }

    public void setPrimaryStage(Stage stage) { this.primaryStage = stage; }

    @FXML private void showDoctors() { loadView("DoctorsView.fxml"); statusLabel.setText("Διαχείριση Ιατρών"); }
    @FXML private void showPatients() { loadView("PatientsView.fxml"); statusLabel.setText("Διαχείριση Ασθενών"); }
    @FXML private void showAppointments() { loadView("AppointmentsView.fxml"); statusLabel.setText("Προγραμματισμός Ραντεβού"); }
    @FXML private void showSearch() { loadView("SearchView.fxml"); statusLabel.setText("Αναζήτηση"); }
    @FXML private void exitApp() { if (primaryStage != null) primaryStage.close(); }

    private void loadView(String fxmlFile) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlFile));
            Node view = loader.load();
            contentPane.getChildren().setAll(view);
        } catch (IOException e) {
            e.printStackTrace();
            statusLabel.setText("Σφάλμα φόρτωσης: " + fxmlFile);
        }
    }
}