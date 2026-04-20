package application;

import data.DataStorage;
import model.Patient;
import javafx.fxml.FXML;
import javafx.scene.control.TextField;
import javafx.scene.control.TextArea;
import javafx.scene.control.Alert;

public class SearchController {
    @FXML private TextField amkaField, phoneField;
    @FXML private TextArea resultArea;

    @FXML private void searchPatient() {
        String amka = amkaField.getText().trim();
        String phone = phoneField.getText().trim();
        Patient found = null;
        if (!amka.isEmpty()) {
            found = DataStorage.getPatients().stream().filter(p -> p.getAmka().equals(amka)).findFirst().orElse(null);
        } else if (!phone.isEmpty()) {
            found = DataStorage.getPatients().stream().filter(p -> p.getPhone().equals(phone)).findFirst().orElse(null);
        } else {
            resultArea.setText("Συμπλήρωσε ΑΜΚΑ ή τηλέφωνο");
            return;
        }
        if (found != null) {
            resultArea.setText("Ασθενής: " + found.getFirstName() + " " + found.getLastName() +
                    "\nΑΜΚΑ: " + found.getAmka() +
                    "\nΤηλέφωνο: " + found.getPhone() +
                    "\nΙστορικό:\n" + (found.getHistory() == null ? "Κανένα" : found.getHistory()));
        } else {
            resultArea.setText("Δεν βρέθηκε ασθενής");
        }
    }
}