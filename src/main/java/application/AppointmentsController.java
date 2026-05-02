package application;

import data.DataStorage;
import model.Doctor;
import model.Patient;
import model.Appointment;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import java.time.LocalDate;
import java.time.LocalTime;

public class AppointmentsController {

    @FXML private TableView<Appointment> appointmentsTable;
    @FXML private TableColumn<Appointment, Integer> colId;
    @FXML private TableColumn<Appointment, LocalDate> colDate;
    @FXML private TableColumn<Appointment, LocalTime> colTime;
    @FXML private TableColumn<Appointment, String> colPatient;
    @FXML private TableColumn<Appointment, String> colDoctor;
    @FXML private DatePicker appointmentDatePicker;
    @FXML private ComboBox<String> hourCombo;
    @FXML private ComboBox<Doctor> doctorCombo;
    @FXML private ComboBox<Patient> patientCombo;
    @FXML private Label appointmentStatusLabel;

    private ObservableList<Appointment> appointmentList = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colDate.setCellValueFactory(new PropertyValueFactory<>("date"));
        colTime.setCellValueFactory(new PropertyValueFactory<>("time"));
        colPatient.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(
                c.getValue().getPatient().getFirstName() + " " + c.getValue().getPatient().getLastName()));
        colDoctor.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(
                c.getValue().getDoctor().getName()));

        ObservableList<String> hours = FXCollections.observableArrayList();
        for (int h = 8; h <= 20; h++) hours.add(String.format("%02d:00", h));
        hourCombo.setItems(hours);

        appointmentDatePicker.setValue(LocalDate.now());
        refreshComboBoxes();
        refreshTable();

        appointmentDatePicker.valueProperty().addListener((obs, old, nv) -> updateHourStatus());
        doctorCombo.valueProperty().addListener((obs, old, nv) -> updateHourStatus());
    }

    private void refreshComboBoxes() {
        doctorCombo.setItems(FXCollections.observableArrayList(DataStorage.getDoctors()));
        patientCombo.setItems(FXCollections.observableArrayList(DataStorage.getPatients()));
    }

    private void refreshTable() {
        appointmentList.setAll(DataStorage.getAppointments());
        appointmentsTable.setItems(appointmentList);
    }

    private void updateHourStatus() {
        LocalDate date = appointmentDatePicker.getValue();
        Doctor doc = doctorCombo.getValue();
        if (date == null || doc == null) return;
        hourCombo.setCellFactory(lv -> new ListCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setDisable(false);
                } else {
                    setText(item);
                    LocalTime time = LocalTime.parse(item);
                    boolean taken = !DataStorage.isTimeSlotAvailable(doc, date, time);
                    setDisable(taken);
                    setStyle(taken ? "-fx-opacity: 0.5; -fx-text-fill: gray;" : "");
                }
            }
        });
        hourCombo.setButtonCell(new ListCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) setText(null);
                else setText(item);
            }
        });
    }

    @FXML
    private void addAppointment() {
        LocalDate date = appointmentDatePicker.getValue();
        String hour = hourCombo.getValue();
        Doctor doc = doctorCombo.getValue();
        Patient pat = patientCombo.getValue();
        if (date == null || hour == null || doc == null || pat == null) {
            appointmentStatusLabel.setText("Συμπλήρωσε όλα τα πεδία!");
            return;
        }
        LocalTime time = LocalTime.parse(hour);
        if (!DataStorage.isTimeSlotAvailable(doc, date, time)) {
            appointmentStatusLabel.setText("Η ώρα δεν είναι διαθέσιμη!");
            return;
        }
        int newId = DataStorage.getNextAppointmentId();
        Appointment a = new Appointment(newId, date, time, pat, doc);
        DataStorage.addAppointment(a);
        refreshTable();
        refreshComboBoxes();
        hourCombo.getSelectionModel().clearSelection();
        appointmentStatusLabel.setText("Ραντεβού προγραμματίστηκε!");
        showAlert("Επιτυχία", "Το ραντεβού προγραμματίστηκε.");
    }

    @FXML
    private void cancelAppointment() {
        Appointment selected = appointmentsTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("Σφάλμα", "Επίλεξε ραντεβού");
            return;
        }
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION, "Ακύρωση ραντεβού;", ButtonType.YES, ButtonType.NO);
        if (confirm.showAndWait().orElse(ButtonType.NO) == ButtonType.YES) {
            DataStorage.deleteAppointment(selected.getId());
            DataStorage.renumberAppointments();
            refreshTable();
            showAlert("Ακύρωση", "Το ραντεβού ακυρώθηκε και τα IDs αναριθμήθηκαν.");
        }
    }

    @FXML
    private void closeAppointment() {
        Appointment selected = appointmentsTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("Σφάλμα", "Επίλεξε ραντεβού για κλείσιμο");
            return;
        }

        String note = "Ραντεβού με γιατρό " + selected.getDoctor().getName() +
                " στις " + selected.getDate() + " " + selected.getTime() +
                " ολοκληρώθηκε.";
        DataStorage.addToPatientHistory(selected.getPatient().getId(), note);

        DataStorage.deleteAppointment(selected.getId());
        DataStorage.renumberAppointments();

        refreshTable();
        refreshComboBoxes();

        showAlert("Κλείσιμο", "Το ραντεβού ολοκληρώθηκε, προστέθηκε στο ιστορικό και τα IDs αναριθμήθηκαν.");
    }

    @FXML
    private void sendReminder() {
        Appointment selected = appointmentsTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("Σφάλμα", "Επίλεξε ραντεβού");
            return;
        }
        String msg = "Υπενθύμιση: Ραντεβού " + selected.getDate() + " " + selected.getTime() +
                " με γιατρό " + selected.getDoctor().getName();
        System.out.println("Αποστολή σε: " + selected.getPatient().getPhone() + " - " + msg);
        showAlert("Reminder", "Στάλθηκε υπενθύμιση.");
    }

    private void showAlert(String title, String msg) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setContentText(msg);
        alert.showAndWait();
    }
}