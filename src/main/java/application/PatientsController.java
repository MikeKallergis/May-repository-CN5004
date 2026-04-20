package application;

import data.DataStorage;
import model.Patient;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.control.TextFormatter;

public class PatientsController {
    @FXML private TableView<Patient> patientsTable;
    @FXML private TableColumn<Patient, Integer> colId;
    @FXML private TableColumn<Patient, String> colFirstName, colLastName, colAmka, colPhone;
    @FXML private TextField firstNameField, lastNameField, patientAmkaField, patientPhoneField;
    @FXML private TextArea historyArea;

    private ObservableList<Patient> patientList = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colFirstName.setCellValueFactory(new PropertyValueFactory<>("firstName"));
        colLastName.setCellValueFactory(new PropertyValueFactory<>("lastName"));
        colAmka.setCellValueFactory(new PropertyValueFactory<>("amka"));
        colPhone.setCellValueFactory(new PropertyValueFactory<>("phone"));

        // TextFormatter για ΑΜΚΑ (μόνο αριθμοί, max 11)
        patientAmkaField.setTextFormatter(new TextFormatter<>(change -> {
            String newText = change.getControlNewText();
            return newText.matches("\\d{0,11}") ? change : null;
        }));
        // Τηλέφωνο (μόνο αριθμοί, max 10)
        patientPhoneField.setTextFormatter(new TextFormatter<>(change -> {
            String newText = change.getControlNewText();
            return newText.matches("\\d{0,10}") ? change : null;
        }));

        refreshTable();
        patientsTable.getSelectionModel().selectedItemProperty().addListener((obs, old, selected) -> {
            if (selected != null) historyArea.setText(selected.getHistory() == null ? "Κανένα ιστορικό" : selected.getHistory());
            else historyArea.setText("");
        });
    }

    private void refreshTable() {
        patientList.setAll(DataStorage.getPatients());
        patientsTable.setItems(patientList);
    }

    private boolean validateAmka(String amka) { return amka != null && amka.matches("\\d{11}"); }
    private boolean validatePhone(String phone) { return phone != null && phone.matches("69\\d{8}"); }

    @FXML private void addPatient() {
        String fname = firstNameField.getText().trim();
        String lname = lastNameField.getText().trim();
        String amka = patientAmkaField.getText().trim();
        String phone = patientPhoneField.getText().trim();
        if (fname.isEmpty() || lname.isEmpty() || amka.isEmpty() || phone.isEmpty()) {
            showAlert("Σφάλμα", "Συμπλήρωσε όλα τα πεδία");
            return;
        }
        if (!validateAmka(amka)) { showAlert("Λάθος ΑΜΚΑ", "Το ΑΜΚΑ πρέπει να έχει 11 ψηφία"); return; }
        if (!validatePhone(phone)) { showAlert("Λάθος τηλέφωνο", "Το τηλέφωνο πρέπει να ξεκινά με 69 και έχει 10 ψηφία"); return; }
        int newId = DataStorage.getNextPatientId();
        Patient p = new Patient(newId, fname, lname, amka, phone);
        DataStorage.addPatient(p);
        refreshTable();
        firstNameField.clear(); lastNameField.clear(); patientAmkaField.clear(); patientPhoneField.clear();
    }

    @FXML private void deletePatient() {
        Patient selected = patientsTable.getSelectionModel().getSelectedItem();
        if (selected == null) { showAlert("Σφάλμα", "Επίλεξε ασθενή"); return; }
        DataStorage.deletePatient(selected.getId());
        refreshTable();
        historyArea.clear();
    }

    @FXML private void updatePatient() {
        Patient selected = patientsTable.getSelectionModel().getSelectedItem();
        if (selected == null) return;
        String fname = firstNameField.getText().trim();
        String lname = lastNameField.getText().trim();
        String amka = patientAmkaField.getText().trim();
        String phone = patientPhoneField.getText().trim();
        if (!fname.isEmpty()) selected.setFirstName(fname);
        if (!lname.isEmpty()) selected.setLastName(lname);
        if (!amka.isEmpty()) {
            if (!validateAmka(amka)) { showAlert("Λάθος ΑΜΚΑ", "Πρέπει να έχει 11 ψηφία"); return; }
            selected.setAmka(amka);
        }
        if (!phone.isEmpty()) {
            if (!validatePhone(phone)) { showAlert("Λάθος τηλέφωνο", "Πρέπει να ξεκινά με 69 και 10 ψηφία"); return; }
            selected.setPhone(phone);
        }
        DataStorage.updatePatient(selected);
        refreshTable();
        firstNameField.clear(); lastNameField.clear(); patientAmkaField.clear(); patientPhoneField.clear();
    }

    private void showAlert(String title, String msg) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle(title); alert.setContentText(msg); alert.showAndWait();
    }
}