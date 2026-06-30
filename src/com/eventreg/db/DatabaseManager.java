package com.eventreg.db;

import com.eventreg.exception.EventRegistrationException;
import com.eventreg.model.Event;
import com.eventreg.model.Participant;
import com.eventreg.model.Registration;

import java.io.File;
import java.sql.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Singleton database manager handling JDBC connections and CRUD queries to SQLite.
 */
public class DatabaseManager {
    private static DatabaseManager instance;
    private Connection connection;
    private final String DB_URL = "jdbc:sqlite:event_registration.db";

    private DatabaseManager() throws EventRegistrationException {
        initDatabase();
    }

    public static synchronized DatabaseManager getInstance() throws EventRegistrationException {
        if (instance == null) {
            instance = new DatabaseManager();
        }
        return instance;
    }

    private void initDatabase() throws EventRegistrationException {
        try {
            // Load SQLite driver
            Class.forName("org.sqlite.JDBC");
            connection = DriverManager.getConnection(DB_URL);
            
            // Enable Foreign Keys in SQLite
            try (Statement stmt = connection.createStatement()) {
                stmt.execute("PRAGMA foreign_keys = ON;");
            }

            createTables();
            prepopulateEvents();
        } catch (ClassNotFoundException e) {
            throw new EventRegistrationException("SQLite JDBC Driver not found in classpath.", e);
        } catch (SQLException e) {
            throw new EventRegistrationException("Failed to initialize database connection.", e);
        }
    }

    private void createTables() throws SQLException {
        try (Statement stmt = connection.createStatement()) {
            // Create participants table
            stmt.execute("CREATE TABLE IF NOT EXISTS participants (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "name TEXT NOT NULL, " +
                    "email TEXT UNIQUE NOT NULL, " +
                    "phone TEXT NOT NULL, " +
                    "age INTEGER NOT NULL CHECK(age > 0)" +
                    ");");

            // Create events table
            stmt.execute("CREATE TABLE IF NOT EXISTS events (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "name TEXT UNIQUE NOT NULL, " +
                    "description TEXT, " +
                    "date TEXT NOT NULL, " +
                    "capacity INTEGER NOT NULL CHECK(capacity >= 0), " +
                    "fee REAL NOT NULL CHECK(fee >= 0.0)" +
                    ");");

            // Create registrations table
            stmt.execute("CREATE TABLE IF NOT EXISTS registrations (" +
                    "registration_id TEXT PRIMARY KEY, " +
                    "participant_id INTEGER NOT NULL, " +
                    "event_id INTEGER NOT NULL, " +
                    "registration_date TEXT NOT NULL, " +
                    "FOREIGN KEY(participant_id) REFERENCES participants(id) ON DELETE CASCADE, " +
                    "FOREIGN KEY(event_id) REFERENCES events(id) ON DELETE CASCADE, " +
                    "UNIQUE(participant_id, event_id)" +
                    ");");
        }
    }

    private void prepopulateEvents() throws SQLException {
        // Check if events table is empty
        String checkSql = "SELECT COUNT(*) FROM events";
        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(checkSql)) {
            if (rs.next() && rs.getInt(1) > 0) {
                return; // Already populated
            }
        }

        // Insert default events
        String insertSql = "INSERT INTO events (name, description, date, capacity, fee) VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement pstmt = connection.prepareStatement(insertSql)) {
            // Event 1
            pstmt.setString(1, "Tech Conference 2026");
            pstmt.setString(2, "Annual tech symposium featuring talks on AI, cloud, and future technology trends.");
            pstmt.setString(3, "2026-07-15");
            pstmt.setInt(4, 100);
            pstmt.setDouble(5, 50.00);
            pstmt.executeUpdate();

            // Event 2
            pstmt.setString(1, "AI & Robotics Workshop");
            pstmt.setString(2, "Hands-on coding workshop designing simple neural networks and robot control scripts.");
            pstmt.setString(3, "2026-08-10");
            pstmt.setInt(4, 5); // Small capacity for capacity test validation
            pstmt.setDouble(5, 75.00);
            pstmt.executeUpdate();

            // Event 3
            pstmt.setString(1, "Web Development Bootcamp");
            pstmt.setString(2, "Learn Modern Web Design with HTML, CSS, JavaScript and backend APIs.");
            pstmt.setString(3, "2026-09-05");
            pstmt.setInt(4, 80);
            pstmt.setDouble(5, 120.00);
            pstmt.executeUpdate();

            // Event 4
            pstmt.setString(1, "Coding Hackathon 2026");
            pstmt.setString(2, "24-hour coding marathon to solve community problems and build awesome software.");
            pstmt.setString(3, "2026-10-20");
            pstmt.setInt(4, 200);
            pstmt.setDouble(5, 0.00);
            pstmt.executeUpdate();
        }
    }

    // --- Participant CRUD ---

    public void registerParticipant(String name, String email, String phone, int age) throws EventRegistrationException {
        // Validate inputs
        if (name == null || name.trim().isEmpty()) {
            throw new EventRegistrationException("Name cannot be empty.");
        }
        if (!name.trim().matches("^[a-zA-Z\\s]+$")) {
            throw new EventRegistrationException("Name must contain only alphabetic characters and spaces.");
        }
        if (email == null || !email.matches("^[A-Za-z0-9+_.-]+@(.+)$")) {
            throw new EventRegistrationException("Invalid email format.");
        }
        if (phone == null || phone.trim().isEmpty()) {
            throw new EventRegistrationException("Phone number cannot be empty.");
        }
        if (!phone.trim().matches("^\\d{10}$")) {
            throw new EventRegistrationException("Phone number must be a valid 10-digit number.");
        }
        if (age <= 0 || age > 120) {
            throw new EventRegistrationException("Age must be between 1 and 120.");
        }

        String sql = "INSERT INTO participants (name, email, phone, age) VALUES (?, ?, ?, ?)";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, name.trim());
            pstmt.setString(2, email.trim().toLowerCase());
            pstmt.setString(3, phone.trim());
            pstmt.setInt(4, age);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            if (e.getMessage().contains("UNIQUE constraint failed: participants.email")) {
                throw new EventRegistrationException("A participant with this email already exists.", e);
            }
            throw new EventRegistrationException("Failed to register participant database error.", e);
        }
    }

    public List<Participant> getAllParticipants() throws EventRegistrationException {
        List<Participant> list = new ArrayList<>();
        String sql = "SELECT * FROM participants ORDER BY name ASC";
        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                list.add(new Participant(
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getString("email"),
                        rs.getString("phone"),
                        rs.getInt("age")
                ));
            }
        } catch (SQLException e) {
            throw new EventRegistrationException("Failed to retrieve participants.", e);
        }
        return list;
    }

    public Participant getParticipantById(int id) throws EventRegistrationException {
        String sql = "SELECT * FROM participants WHERE id = ?";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return new Participant(
                            rs.getInt("id"),
                            rs.getString("name"),
                            rs.getString("email"),
                            rs.getString("phone"),
                            rs.getInt("age")
                    );
                }
            }
        } catch (SQLException e) {
            throw new EventRegistrationException("Failed to retrieve participant.", e);
        }
        return null;
    }

    // --- Event CRUD ---

    public void addEvent(String name, String description, String date, int capacity, double fee) throws EventRegistrationException {
        if (name == null || name.trim().isEmpty()) {
            throw new EventRegistrationException("Event name cannot be empty.");
        }
        if (date == null || date.trim().isEmpty()) {
            throw new EventRegistrationException("Event date cannot be empty.");
        }
        if (capacity <= 0) {
            throw new EventRegistrationException("Capacity must be greater than 0.");
        }
        if (fee < 0.0) {
            throw new EventRegistrationException("Fee cannot be negative.");
        }

        String sql = "INSERT INTO events (name, description, date, capacity, fee) VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, name.trim());
            pstmt.setString(2, description == null ? "" : description.trim());
            pstmt.setString(3, date.trim());
            pstmt.setInt(4, capacity);
            pstmt.setDouble(5, fee);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            if (e.getMessage().contains("UNIQUE constraint failed: events.name")) {
                throw new EventRegistrationException("An event with this name already exists.", e);
            }
            throw new EventRegistrationException("Failed to add event.", e);
        }
    }

    public List<Event> getAllEvents() throws EventRegistrationException {
        List<Event> list = new ArrayList<>();
        String sql = "SELECT * FROM events ORDER BY date ASC";
        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                list.add(new Event(
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getString("description"),
                        rs.getString("date"),
                        rs.getInt("capacity"),
                        rs.getDouble("fee")
                ));
            }
        } catch (SQLException e) {
            throw new EventRegistrationException("Failed to retrieve events.", e);
        }
        return list;
    }

    public Event getEventById(int id) throws EventRegistrationException {
        String sql = "SELECT * FROM events WHERE id = ?";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return new Event(
                            rs.getInt("id"),
                            rs.getString("name"),
                            rs.getString("description"),
                            rs.getString("date"),
                            rs.getInt("capacity"),
                            rs.getDouble("fee")
                    );
                }
            }
        } catch (SQLException e) {
            throw new EventRegistrationException("Failed to retrieve event.", e);
        }
        return null;
    }

    // --- Registration CRUD ---

    public synchronized String registerParticipantForEvent(int participantId, int eventId) throws EventRegistrationException {
        // Validate participant
        Participant participant = getParticipantById(participantId);
        if (participant == null) {
            throw new EventRegistrationException("Selected participant does not exist.");
        }

        // Validate event
        Event event = getEventById(eventId);
        if (event == null) {
            throw new EventRegistrationException("Selected event does not exist.");
        }

        // Check if participant is already registered for this event
        if (isAlreadyRegistered(participantId, eventId)) {
            throw new EventRegistrationException("Participant is already registered for this event.");
        }

        // Check if event has remaining capacity
        int currentRegistrations = getRegistrationCountForEvent(eventId);
        if (currentRegistrations >= event.getCapacity()) {
            throw new EventRegistrationException("The event is fully booked! (Capacity limit reached: " + event.getCapacity() + ")");
        }

        // Generate registration ID: REG-YYYY-[Random 4 Alphanumeric]
        String year = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy"));
        String rand = UUID.randomUUID().toString().substring(0, 4).toUpperCase();
        String registrationId = "REG-" + year + "-" + rand;

        // Date of registration
        String dateStr = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));

        String sql = "INSERT INTO registrations (registration_id, participant_id, event_id, registration_date) VALUES (?, ?, ?, ?)";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, registrationId);
            pstmt.setInt(2, participantId);
            pstmt.setInt(3, eventId);
            pstmt.setString(4, dateStr);
            pstmt.executeUpdate();
            return registrationId;
        } catch (SQLException e) {
            throw new EventRegistrationException("Registration failed due to a database error.", e);
        }
    }

    private boolean isAlreadyRegistered(int participantId, int eventId) throws EventRegistrationException {
        String sql = "SELECT COUNT(*) FROM registrations WHERE participant_id = ? AND event_id = ?";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, participantId);
            pstmt.setInt(2, eventId);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        } catch (SQLException e) {
            throw new EventRegistrationException("Error checking registration status.", e);
        }
        return false;
    }

    public int getRegistrationCountForEvent(int eventId) throws EventRegistrationException {
        String sql = "SELECT COUNT(*) FROM registrations WHERE event_id = ?";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, eventId);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        } catch (SQLException e) {
            throw new EventRegistrationException("Error retrieving registration count.", e);
        }
        return 0;
    }

    public List<Registration> getAllRegistrations() throws EventRegistrationException {
        List<Registration> list = new ArrayList<>();
        String sql = "SELECT r.registration_id, r.registration_date, " +
                "p.id as p_id, p.name as p_name, p.email as p_email, p.phone as p_phone, p.age as p_age, " +
                "e.id as e_id, e.name as e_name, e.description as e_description, e.date as e_date, e.capacity as e_capacity, e.fee as e_fee " +
                "FROM registrations r " +
                "JOIN participants p ON r.participant_id = p.id " +
                "JOIN events e ON r.event_id = e.id " +
                "ORDER BY r.registration_date DESC";
        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                Participant p = new Participant(
                        rs.getInt("p_id"),
                        rs.getString("p_name"),
                        rs.getString("p_email"),
                        rs.getString("p_phone"),
                        rs.getInt("p_age")
                );
                Event e = new Event(
                        rs.getInt("e_id"),
                        rs.getString("e_name"),
                        rs.getString("e_description"),
                        rs.getString("e_date"),
                        rs.getInt("e_capacity"),
                        rs.getDouble("e_fee")
                );
                list.add(new Registration(
                        rs.getString("registration_id"),
                        p,
                        e,
                        rs.getString("registration_date")
                ));
            }
        } catch (SQLException e) {
            throw new EventRegistrationException("Failed to retrieve registrations.", e);
        }
        return list;
    }

    public List<Registration> getRegistrationsByParticipant(int participantId) throws EventRegistrationException {
        List<Registration> list = new ArrayList<>();
        String sql = "SELECT r.registration_id, r.registration_date, " +
                "p.id as p_id, p.name as p_name, p.email as p_email, p.phone as p_phone, p.age as p_age, " +
                "e.id as e_id, e.name as e_name, e.description as e_description, e.date as e_date, e.capacity as e_capacity, e.fee as e_fee " +
                "FROM registrations r " +
                "JOIN participants p ON r.participant_id = p.id " +
                "JOIN events e ON r.event_id = e.id " +
                "WHERE r.participant_id = ? " +
                "ORDER BY r.registration_date DESC";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, participantId);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    Participant p = new Participant(
                            rs.getInt("p_id"),
                            rs.getString("p_name"),
                            rs.getString("p_email"),
                            rs.getString("p_phone"),
                            rs.getInt("p_age")
                    );
                    Event e = new Event(
                            rs.getInt("e_id"),
                            rs.getString("e_name"),
                            rs.getString("e_description"),
                            rs.getString("e_date"),
                            rs.getInt("e_capacity"),
                            rs.getDouble("e_fee")
                    );
                    list.add(new Registration(
                            rs.getString("registration_id"),
                            p,
                            e,
                            rs.getString("registration_date")
                    ));
                }
            }
        } catch (SQLException e) {
            throw new EventRegistrationException("Failed to retrieve participant registrations.", e);
        }
        return list;
    }

    public void close() {
        if (connection != null) {
            try {
                connection.close();
            } catch (SQLException ignored) {}
        }
    }
}
