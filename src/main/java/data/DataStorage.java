package data;

import model.Doctor;
import model.Patient;
import model.Appointment;
import java.io.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.*;
import java.util.stream.Collectors;

public class DataStorage {
    private static final String DOCTORS_FILE = "doctors.txt";
    private static final String PATIENTS_FILE = "patients.txt";
    private static final String APPOINTMENTS_FILE = "appointments.txt";

    private static List<Doctor> doctors = new ArrayList<>();
    private static List<Patient> patients = new ArrayList<>();
    private static List<Appointment> appointments = new ArrayList<>();

    private static int nextDoctorId = 1;
    private static int nextPatientId = 1;
    private static int nextAppointmentId = 1;

    public static void loadAllData() {
        loadDoctors();
        loadPatients();
        loadAppointments();
        updateNextIds();
    }

    public static void saveAllData() {
        saveDoctors();
        savePatients();
        saveAppointments();
    }

    // === ΙΑΤΡΟΙ ===
    public static List<Doctor> getDoctors() { return new ArrayList<>(doctors); }
    public static void addDoctor(Doctor doctor) { doctors.add(doctor); saveDoctors(); }
    public static void deleteDoctor(int id) { doctors.removeIf(d -> d.getId() == id); saveDoctors(); }
    public static void updateDoctor(Doctor doctor) {
        for (int i = 0; i < doctors.size(); i++) {
            if (doctors.get(i).getId() == doctor.getId()) {
                doctors.set(i, doctor);
                break;
            }
        }
        saveDoctors();
    }

    private static void loadDoctors() {
        doctors.clear();
        File f = new File(DOCTORS_FILE);
        if (!f.exists()) return;
        try (BufferedReader br = new BufferedReader(new FileReader(f))) {
            String line;
            while ((line = br.readLine()) != null) {
                if (!line.trim().isEmpty()) doctors.add(Doctor.fromString(line));
            }
        } catch (IOException e) { e.printStackTrace(); }
    }

    private static void saveDoctors() {
        try (PrintWriter pw = new PrintWriter(new FileWriter(DOCTORS_FILE))) {
            for (Doctor d : doctors) pw.println(d.toStringForFile());
        } catch (IOException e) { e.printStackTrace(); }
    }

    // === ΑΣΘΕΝΕΙΣ ===
    public static List<Patient> getPatients() { return new ArrayList<>(patients); }
    public static void addPatient(Patient patient) { patients.add(patient); savePatients(); }
    public static void deletePatient(int id) { patients.removeIf(p -> p.getId() == id); savePatients(); }
    public static void updatePatient(Patient patient) {
        for (int i = 0; i < patients.size(); i++) {
            if (patients.get(i).getId() == patient.getId()) {
                patients.set(i, patient);
                break;
            }
        }
        savePatients();
    }
    public static Patient findPatientById(int id) {
        return patients.stream().filter(p -> p.getId() == id).findFirst().orElse(null);
    }
    public static void addToPatientHistory(int patientId, String note) {
        Patient p = findPatientById(patientId);
        if (p != null) {
            String newHistory = (p.getHistory() == null ? "" : p.getHistory() + "\n")
                    + java.time.LocalDateTime.now().format(java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"))
                    + ": " + note;
            p.setHistory(newHistory);
            updatePatient(p);
        }
    }

    private static void loadPatients() {
        patients.clear();
        File f = new File(PATIENTS_FILE);
        if (!f.exists()) return;
        try (BufferedReader br = new BufferedReader(new FileReader(f))) {
            String line;
            while ((line = br.readLine()) != null) {
                if (!line.trim().isEmpty()) patients.add(Patient.fromString(line));
            }
        } catch (IOException e) { e.printStackTrace(); }
    }

    private static void savePatients() {
        try (PrintWriter pw = new PrintWriter(new FileWriter(PATIENTS_FILE))) {
            for (Patient p : patients) pw.println(p.toStringForFile());
        } catch (IOException e) { e.printStackTrace(); }
    }

    // === ΡΑΝΤΕΒΟΥ ===
    public static List<Appointment> getAppointments() { return new ArrayList<>(appointments); }
    public static void addAppointment(Appointment a) { appointments.add(a); saveAppointments(); }
    public static void deleteAppointment(int id) { appointments.removeIf(a -> a.getId() == id); saveAppointments(); }
    public static boolean isTimeSlotAvailable(Doctor doctor, LocalDate date, LocalTime time) {
        return appointments.stream().noneMatch(a ->
                a.getDoctor().getId() == doctor.getId() &&
                        a.getDate().equals(date) &&
                        a.getTime().equals(time)
        );
    }
    public static List<Appointment> getAppointmentsByDate(LocalDate date) {
        return appointments.stream().filter(a -> a.getDate().equals(date)).collect(Collectors.toList());
    }
    public static int getNextAppointmentId() { return nextAppointmentId; }

    private static void loadAppointments() {
        appointments.clear();
        File f = new File(APPOINTMENTS_FILE);
        if (!f.exists()) return;
        Map<Integer, Doctor> doctorMap = doctors.stream().collect(Collectors.toMap(Doctor::getId, d -> d));
        Map<Integer, Patient> patientMap = patients.stream().collect(Collectors.toMap(Patient::getId, p -> p));
        try (BufferedReader br = new BufferedReader(new FileReader(f))) {
            String line;
            while ((line = br.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                String[] parts = line.split(",");
                int id = Integer.parseInt(parts[0]);
                LocalDate date = LocalDate.parse(parts[1]);
                LocalTime time = LocalTime.parse(parts[2]);
                int pid = Integer.parseInt(parts[3]);
                int did = Integer.parseInt(parts[4]);
                Patient p = patientMap.get(pid);
                Doctor d = doctorMap.get(did);
                if (p != null && d != null)
                    appointments.add(new Appointment(id, date, time, p, d));
            }
        } catch (IOException e) { e.printStackTrace(); }
    }

    private static void saveAppointments() {
        try (PrintWriter pw = new PrintWriter(new FileWriter(APPOINTMENTS_FILE))) {
            for (Appointment a : appointments) pw.println(a.toStringForFile());
        } catch (IOException e) { e.printStackTrace(); }
    }

    private static void updateNextIds() {
        nextDoctorId = doctors.stream().mapToInt(Doctor::getId).max().orElse(0) + 1;
        nextPatientId = patients.stream().mapToInt(Patient::getId).max().orElse(0) + 1;
        nextAppointmentId = appointments.stream().mapToInt(Appointment::getId).max().orElse(0) + 1;
    }

    public static int getNextDoctorId() { return nextDoctorId; }
    public static int getNextPatientId() { return nextPatientId; }
}