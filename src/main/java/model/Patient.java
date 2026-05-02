package model;

public class Patient {
    private int id;
    private String firstName;
    private String lastName;
    private String amka;
    private String phone;
    private String history;

    public Patient(int id, String firstName, String lastName, String amka, String phone) {
        this.id = id;
        this.firstName = firstName;
        this.lastName = lastName;
        this.amka = amka;
        this.phone = phone;
        this.history = "";
    }

    // Getters / Setters
    public int getId() { return id; }
    public String getFirstName() { return firstName; }
    public String getLastName() { return lastName; }
    public String getAmka() { return amka; }
    public String getPhone() { return phone; }
    public String getHistory() { return history; }
    public void setId(int id) { this.id = id; }
    public void setFirstName(String firstName) { this.firstName = firstName; }
    public void setLastName(String lastName) { this.lastName = lastName; }
    public void setAmka(String amka) { this.amka = amka; }
    public void setPhone(String phone) { this.phone = phone; }
    public void setHistory(String history) { this.history = history; }

    public String toStringForFile() {
        // Αντικατάσταση κόμματων και αλλαγή γραμμής μέσα στο history για να μην σπάει η CSV
        String cleanHistory = history == null ? "" : history.replace(",", ";").replace("\n", " | ");
        return id + "," + firstName + "," + lastName + "," + amka + "," + phone + "," + cleanHistory;
    }

    public static Patient fromString(String line) {
        String[] parts = line.split(",", 6); // max 6 τμήματα
        int id = Integer.parseInt(parts[0]);
        String firstName = parts[1];
        String lastName = parts[2];
        String amka = parts[3];
        String phone = parts[4];
        String history = parts.length > 5 ? parts[5].replace(";", ",").replace(" | ", "\n") : "";
        Patient p = new Patient(id, firstName, lastName, amka, phone);
        p.setHistory(history);
        return p;
    }

    @Override
    public String toString() {
        return firstName + " " + lastName + " (ΑΜΚΑ: " + amka + ")";
    }
}