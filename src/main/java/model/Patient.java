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
        return id + "," + firstName + "," + lastName + "," + amka + "," + phone + "," + (history == null ? "" : history);
    }

    public static Patient fromString(String line) {
        String[] parts = line.split(",");
        Patient p = new Patient(Integer.parseInt(parts[0]), parts[1], parts[2], parts[3], parts[4]);
        if (parts.length > 5) p.setHistory(parts[5]);
        return p;
    }

    @Override
    public String toString() {
        return firstName + " " + lastName + " (ΑΜΚΑ: " + amka + ")";
    }
}