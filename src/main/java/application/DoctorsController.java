package application;

import data.DataStorage;
import model.Doctor;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

public class DoctorsController {
    @FXML private TableView<Doctor> doctorsTable;
    @FXML private TableColumn<Doctor, Integer> colId;
    @FXML private TableColumn<Doctor, String> colName;
    @FXML private TableColumn<Doctor, String> colSpecialty;
    @FXML private TextField nameField, specialtyField;

    private ObservableList<Doctor> doctorList = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colName.setCellValueFactory(new PropertyValueFactory<>("name"));
        colSpecialty.setCellValueFactory(new PropertyValueFactory<>("specialty"));
        refreshTable();
    }

    private void refreshTable() {
        doctorList.setAll(DataStorage.getDoctors());
        doctorsTable.setItems(doctorList);
    }

    @FXML private void addDoctor() {
        String name = nameField.getText().trim();
        String spec = specialtyField.getText().trim();
        if (name.isEmpty() || spec.isEmpty()) {
            showAlert("Σφάλμα", "Συμπλήρωσε όλα τα πεδία");
            return;
        }
        int newId = DataStorage.getNextDoctorId();
        Doctor d = new Doctor(newId, name, spec);
        DataStorage.addDoctor(d);
        refreshTable();
        nameField.clear();
        specialtyField.clear();
    }

    @FXML private void deleteDoctor() {
        Doctor selected = doctorsTable.getSelectionModel().getSelectedItem();
        if (selected == null) { showAlert("Σφάλμα", "Επίλεξε ιατρό"); return; }
        DataStorage.deleteDoctor(selected.getId());
        refreshTable();
    }

    @FXML private void updateDoctor() {
        Doctor selected = doctorsTable.getSelectionModel().getSelectedItem();
        if (selected == null) return;
        String name = nameField.getText().trim();
        String spec = specialtyField.getText().trim();
        if (!name.isEmpty()) selected.setName(name);
        if (!spec.isEmpty()) selected.setSpecialty(spec);
        DataStorage.updateDoctor(selected);
        refreshTable();
        nameField.clear();
        specialtyField.clear();
    }

    private void showAlert(String title, String msg) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle(title); alert.setContentText(msg); alert.showAndWait();
    }
}