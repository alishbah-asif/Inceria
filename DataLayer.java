import java.sql.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;



enum IncidentType   { FIRE, THEFT, ACCIDENT }
enum IncidentStatus { REPORTED, PENDING, TEAM_ASSIGNED, IN_PROGRESS, UNDER_REVIEW, RESOLVED }
enum MapLocation    { CITY_CENTER, GREEN_VALLEY, WESTERN_BRIDGE, SEONS_ALLEY }
enum DisputeRole    { CITIZEN, TEAM }
enum DisputeStatus  { OPEN, RESOLVED }

enum CitizenDisputeType {
    TEAM_DID_NOT_ARRIVE("Team did not arrive"),
    ISSUE_NOT_RESOLVED("Issue not resolved"),
    WRONG_TEAM_ASSIGNED("Wrong team assigned"),
    DELAY_IN_RESPONSE("Delay in response"),
    LOCATION_MISMATCH("Location mismatch");

    private final String label;
    CitizenDisputeType(String label) { this.label = label; }
    public String getLabel() { return label; }
    @Override public String toString() { return label; }
}

enum TeamDisputeType {
    FALSE_REPORT("False report / prank"),
    DUPLICATE_INCIDENT("Duplicate incident"),
    INCIDENT_ALREADY_RESOLVED("Incident already resolved"),
    WRONG_CATEGORY("Wrong category"),
    LOCATION_UNREACHABLE("Location unreachable");

    private final String label;
    TeamDisputeType(String label) { this.label = label; }
    public String getLabel() { return label; }
    @Override public String toString() { return label; }
}

class MapLocationNames {
    public static String displayName(MapLocation loc) {
        switch (loc) {
            case CITY_CENTER:    return "City Center";
            case GREEN_VALLEY:   return "Green Valley";
            case WESTERN_BRIDGE: return "Western Bridge";
            case SEONS_ALLEY:    return "Seon's Alley";
            default:             return loc.name();
        }
    }
}


class Dispute {
    private String       disputeId;
    private String       incidentId;
    private String       raisedBy;      
    private DisputeRole  role;
    private String       type;          // CitizenDisputeType or TeamDisputeType label
    private LocalDateTime timestamp;
    private DisputeStatus status;
    private String       action;        // "CONFIRM_ARRIVAL","CONFIRM_RESOLUTION","MARK_ARRIVAL","MARK_RESOLUTION"

    public Dispute(String disputeId, String incidentId, String raisedBy,
                   DisputeRole role, String type, String action) {
        this.disputeId  = disputeId;
        this.incidentId = incidentId;
        this.raisedBy   = raisedBy;
        this.role       = role;
        this.type       = type;
        this.action     = action;
        this.timestamp  = LocalDateTime.now();
        this.status     = DisputeStatus.OPEN;
    }

    public String        getDisputeId()  { return disputeId; }
    public String        getIncidentId() { return incidentId; }
    public String        getRaisedBy()   { return raisedBy; }
    public DisputeRole   getRole()       { return role; }
    public String        getType()       { return type; }
    public String        getAction()     { return action; }
    public LocalDateTime getTimestamp()  { return timestamp; }
    public DisputeStatus getStatus()     { return status; }
    public void setStatus(DisputeStatus s) { this.status = s; }
    public void setTimestamp(LocalDateTime t) { this.timestamp = t; }

    public String getFormattedTimestamp() {
        return timestamp.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));
    }
}


class Citizen {
    private int     id;
    private String  name;
    private String  email;
    private boolean acceptedDeclaration;
    private boolean blocked;
    private int     rewardPoints;

    public Citizen(int id, String name, String email, boolean acceptedDeclaration) {
        this.id = id; this.name = name; this.email = email;
        this.acceptedDeclaration = acceptedDeclaration;
        this.blocked = false; this.rewardPoints = 0;
    }
    public Citizen(String name, String email, boolean acceptedDeclaration) {
        this(-1, name, email, acceptedDeclaration);
    }

    public int     getId()                  { return id; }
    public void    setId(int id)            { this.id = id; }
    public String  getName()                { return name; }
    public String  getEmail()               { return email; }
    public boolean hasAcceptedDeclaration() { return acceptedDeclaration; }
    public boolean isBlocked()              { return blocked; }
    public void    setBlocked(boolean b)    { this.blocked = b; }
    public int     getRewardPoints()        { return rewardPoints; }
    public void    setRewardPoints(int p)   { this.rewardPoints = p; }
    public void    addRewardPoints(int p)   { this.rewardPoints += p; }

    @Override public String toString() { return "Citizen{" + name + ", " + email + "}"; }
}

class Admin {
    private int    id;
    private String name;
    private String password;
    private String workId;

    public Admin(int id, String name, String password, String workId) {
        this.id = id; this.name = name; this.password = password; this.workId = workId;
    }
    public int    getId()       { return id; }
    public String getName()     { return name; }
    public String getPassword() { return password; }
    public String getWorkId()   { return workId; }

    @Override public String toString() { return "Admin{" + name + ", " + workId + "}"; }
}

abstract class ResponseTeam {
    protected int          id;
    protected String       teamName;
    protected String       vehicleNumber;
    protected String       teamLeader;
    protected IncidentType category;
    protected boolean      available;

    public ResponseTeam(int id, String teamName, String vehicleNumber,
                        String teamLeader, IncidentType category, boolean available) {
        this.id = id; this.teamName = teamName; this.vehicleNumber = vehicleNumber;
        this.teamLeader = teamLeader; this.category = category; this.available = available;
    }

    public abstract String getTeamType();

    public int          getId()            { return id; }
    public String       getTeamName()      { return teamName; }
    public String       getVehicleNumber() { return vehicleNumber; }
    public String       getTeamLeader()    { return teamLeader; }
    public IncidentType getCategory()      { return category; }
    public boolean      isAvailable()      { return available; }
    public void         setAvailable(boolean v) { this.available = v; }

    @Override public String toString() {
        return getTeamType() + ": " + teamName + " | Leader: " + teamLeader + " | Avail: " + available;
    }
}

class FireBrigadeTeam extends ResponseTeam {
    public FireBrigadeTeam(int id, String name, String vehicle, String leader, boolean available) {
        super(id, name, vehicle, leader, IncidentType.FIRE, available);
    }
    @Override public String getTeamType() { return "Fire Brigade"; }
}

class RescueTeam extends ResponseTeam {
    public RescueTeam(int id, String name, String vehicle, String leader, boolean available) {
        super(id, name, vehicle, leader, IncidentType.ACCIDENT, available);
    }
    @Override public String getTeamType() { return "Rescue Team"; }
}

class PoliceTeam extends ResponseTeam {
    public PoliceTeam(int id, String name, String vehicle, String leader, boolean available) {
        super(id, name, vehicle, leader, IncidentType.THEFT, available);
    }
    @Override public String getTeamType() { return "Police Unit"; }
}

class Incident {
    private String         incidentId;
    private String         description;
    private IncidentType   type;
    private MapLocation    location;
    private IncidentStatus status;
    private LocalDateTime  timestamp;
    private List<Citizen>  linkedCitizens;
    private ResponseTeam   assignedTeam;
    private String         disputeNote;
    private boolean        disputeRaised;
    private boolean        disputeResolved;
    private boolean        arrivedNotified;
    private boolean        teamMarkedResolved;
    // Disputes raised during actions
    private List<Dispute>  disputes;

    public Incident(String incidentId, String description, IncidentType type,
                    MapLocation location, IncidentStatus status, LocalDateTime timestamp) {
        this.incidentId      = incidentId;
        this.description     = description;
        this.type            = type;
        this.location        = location;
        this.status          = status;
        this.timestamp       = timestamp;
        this.linkedCitizens  = new ArrayList<>();
        this.disputes        = new ArrayList<>();
        this.disputeRaised   = false;
        this.disputeResolved = false;
        this.arrivedNotified = false;
        this.teamMarkedResolved = false;
    }

    public Incident(String incidentId, String description, IncidentType type, MapLocation location) {
        this(incidentId, description, type, location, IncidentStatus.REPORTED, LocalDateTime.now());
    }

    public String         getIncidentId()       { return incidentId; }
    public String         getDescription()      { return description; }
    public IncidentType   getType()             { return type; }
    public MapLocation    getLocation()         { return location; }
    public IncidentStatus getStatus()           { return status; }
    public LocalDateTime  getTimestamp()        { return timestamp; }
    public List<Citizen>  getLinkedCitizens()   { return linkedCitizens; }
    public ResponseTeam   getAssignedTeam()     { return assignedTeam; }
    public String         getDisputeNote()      { return disputeNote; }
    public boolean        isDisputeRaised()     { return disputeRaised; }
    public boolean        isDisputeResolved()   { return disputeResolved; }
    public boolean        isArrivedNotified()   { return arrivedNotified; }
    public boolean        isTeamMarkedResolved(){ return teamMarkedResolved; }
    public List<Dispute>  getDisputes()         { return disputes; }

   
    public Citizen getFirstReporter() {
        return linkedCitizens.isEmpty() ? null : linkedCitizens.get(0);
    }

    public int getReporterNumber(String email) {
        for (int i = 0; i < linkedCitizens.size(); i++)
            if (linkedCitizens.get(i).getEmail().equalsIgnoreCase(email))
                return i + 1;
        return -1;
    }

    public void setStatus(IncidentStatus s)         { this.status = s; }
    public void setAssignedTeam(ResponseTeam t)     { this.assignedTeam = t; }
    public void setDisputeNote(String n)            { this.disputeNote = n; }
    public void setDisputeRaised(boolean v)         { this.disputeRaised = v; }
    public void setDisputeResolved(boolean v)       { this.disputeResolved = v; }
    public void setArrivedNotified(boolean v)       { this.arrivedNotified = v; }
    public void setTeamMarkedResolved(boolean v)    { this.teamMarkedResolved = v; }
    public void addDispute(Dispute d)               { this.disputes.add(d); }

    public void addLinkedCitizen(Citizen c) {
        for (Citizen e : linkedCitizens)
            if (e.getEmail().equalsIgnoreCase(c.getEmail())) return;
        linkedCitizens.add(c);
    }

    // Check if a citizen is the first (original) reporter 
    public boolean isFirstReporter(String email) {
        Citizen first = getFirstReporter();
        return first != null && first.getEmail().equalsIgnoreCase(email);
    }


    public boolean isAssignedTeam(String teamName) {
        return assignedTeam != null && assignedTeam.getTeamName().equals(teamName);
    }

    public String getFormattedTimestamp() {
        return timestamp.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));
    }

    @Override public String toString() {
        return "[" + incidentId + "] " + type + " @ " + location + " | " + status;
    }
}

class MapPoint {
    private MapLocation    location;
    private double         rx, ry;
    private IncidentStatus currentStatus;

    public MapPoint(MapLocation location, double rx, double ry) {
        this.location = location; this.rx = rx; this.ry = ry;
        this.currentStatus = IncidentStatus.RESOLVED;
    }

    public MapLocation    getLocation()      { return location; }
    public double         getRX()            { return rx; }
    public double         getRY()            { return ry; }
    public IncidentStatus getCurrentStatus() { return currentStatus; }
    public void setCurrentStatus(IncidentStatus s) { this.currentStatus = s; }

    public java.awt.Color getColor() {
        switch (currentStatus) {
            case REPORTED:      return new java.awt.Color(220,  30,  30);
            case PENDING:       return new java.awt.Color(120, 120, 120);
            case TEAM_ASSIGNED: return new java.awt.Color(220, 200,  20);
            case IN_PROGRESS:   return new java.awt.Color(230, 140,  20);
            case UNDER_REVIEW:  return new java.awt.Color(140,  30, 220);
            case RESOLVED:      return new java.awt.Color( 30, 130, 200);
            default:            return new java.awt.Color( 30, 130, 200);
        }
    }
}


// VALIDATION


class ValidationResult {
    private final boolean valid;
    private final String  message;

    public ValidationResult(boolean valid, String message) { this.valid=valid; this.message=message; }
    public boolean isValid()    { return valid; }
    public String  getMessage() { return message; }

    public static ValidationResult ok()           { return new ValidationResult(true,  "OK"); }
    public static ValidationResult fail(String m) { return new ValidationResult(false, m); }
}

class InputValidator {
    private static final java.util.regex.Pattern EMAIL =
        java.util.regex.Pattern.compile("^[a-zA-Z0-9._%+\\-]+@[a-zA-Z0-9.\\-]+\\.[a-zA-Z]{2,}$");

    public static ValidationResult validateEmail(String email) {
        if (email == null || email.trim().isEmpty()) return ValidationResult.fail("Email cannot be empty.");
        if (!EMAIL.matcher(email.trim()).matches())  return ValidationResult.fail("Invalid email format.");
        return ValidationResult.ok();
    }
    public static ValidationResult validateName(String name) {
        if (name == null || name.trim().isEmpty()) return ValidationResult.fail("Name cannot be empty.");
        if (name.trim().length() < 2)              return ValidationResult.fail("Name must be at least 2 characters.");
        if (!name.trim().matches("[a-zA-Z ]+"))    return ValidationResult.fail("Name must contain letters and spaces only.");
        return ValidationResult.ok();
    }
    public static ValidationResult validateDescription(String desc) {
        if (desc == null || desc.trim().isEmpty()) return ValidationResult.fail("Description cannot be empty.");
        if (desc.trim().length() < 10)             return ValidationResult.fail("Description must be at least 10 characters.");
        return ValidationResult.ok();
    }
    public static ValidationResult validateDisputeNote(String note) {
        if (note == null || note.trim().isEmpty()) return ValidationResult.fail("Dispute reason cannot be empty.");
        if (note.trim().length() < 5)              return ValidationResult.fail("Dispute reason must be at least 5 characters.");
        return ValidationResult.ok();
    }
}

// DB HANDLER


class DBHandler {
    private static DBHandler instance;

    private static final String URL =
        "jdbc:sqlserver://YOUR_DB_IP:1433;instanceName=SQLEXPRESS;" +
        "databaseName=YOUR_DB_NAME;" +
        "encrypt=true;trustServerCertificate=true;";
    private static final String DB_USER = "YOUR_DB_USERNAME";
    private static final String DB_PASS = "YOUR_DB_PASSWORD";

    private Connection connection;

    private DBHandler() { connect(); initSchema(); seedData(); }

    public static synchronized DBHandler getInstance() {
        if (instance == null) instance = new DBHandler();
        return instance;
    }

    private void connect() {
        try {
            Class.forName("com.microsoft.sqlserver.jdbc.SQLServerDriver");
            connection = DriverManager.getConnection(URL, DB_USER, DB_PASS);
            System.out.println("[DB] Connected to SQL Server.");
        } catch (Exception e) {
            System.err.println("[DB] Connection failed: " + e.getMessage());
            connection = null;
        }
    }

    public Connection getConnection() {
        try { if (connection == null || connection.isClosed()) connect(); }
        catch (SQLException e) { connect(); }
        return connection;
    }

    public boolean isConnected() {
        try { return connection != null && !connection.isClosed(); }
        catch (SQLException e) { return false; }
    }

    private void initSchema() {
        if (!isConnected()) return;
        String[] ddl = {
            "IF NOT EXISTS (SELECT * FROM sysobjects WHERE name='Admins' AND xtype='U') " +
            "CREATE TABLE Admins (AdminID INT IDENTITY(1,1) PRIMARY KEY, Name NVARCHAR(100) NOT NULL, Password NVARCHAR(100) NOT NULL, WorkID NVARCHAR(20) NOT NULL UNIQUE)",

            "IF NOT EXISTS (SELECT * FROM sysobjects WHERE name='Citizens' AND xtype='U') " +
            "CREATE TABLE Citizens (CitizenID INT IDENTITY(1,1) PRIMARY KEY, Name NVARCHAR(100) NOT NULL, Email NVARCHAR(150) NOT NULL UNIQUE, AcceptedDeclaration BIT NOT NULL DEFAULT 0)",

            "IF NOT EXISTS (SELECT * FROM sysobjects WHERE name='ResponseTeams' AND xtype='U') " +
            "CREATE TABLE ResponseTeams (TeamID INT IDENTITY(1,1) PRIMARY KEY, TeamName NVARCHAR(100) NOT NULL UNIQUE, TeamType NVARCHAR(50) NOT NULL, Category NVARCHAR(20) NOT NULL, VehicleNumber NVARCHAR(30) NOT NULL, TeamLeader NVARCHAR(100) NOT NULL, Available BIT NOT NULL DEFAULT 1)",

            "IF NOT EXISTS (SELECT * FROM sysobjects WHERE name='Incidents' AND xtype='U') " +
            "CREATE TABLE Incidents (IncidentID NVARCHAR(20) PRIMARY KEY, Description NVARCHAR(500) NOT NULL, IncidentType NVARCHAR(20) NOT NULL, Location NVARCHAR(20) NOT NULL, Status NVARCHAR(20) NOT NULL DEFAULT 'REPORTED', Timestamp DATETIME NOT NULL DEFAULT GETDATE(), AssignedTeamID INT NULL REFERENCES ResponseTeams(TeamID), DisputeNote NVARCHAR(500) NULL, DisputeRaised BIT NOT NULL DEFAULT 0, DisputeResolved BIT NOT NULL DEFAULT 0, ArrivedNotified BIT NOT NULL DEFAULT 0, TeamMarkedResolved BIT NOT NULL DEFAULT 0)",

            "IF NOT EXISTS (SELECT * FROM sysobjects WHERE name='Incident_Citizens' AND xtype='U') " +
            "CREATE TABLE Incident_Citizens (IncidentID NVARCHAR(20) NOT NULL REFERENCES Incidents(IncidentID), CitizenID INT NOT NULL REFERENCES Citizens(CitizenID), SortOrder INT NOT NULL DEFAULT 0, PRIMARY KEY (IncidentID, CitizenID))",

            "IF NOT EXISTS (SELECT * FROM sysobjects WHERE name='Disputes' AND xtype='U') " +
            "CREATE TABLE Disputes (DisputeID NVARCHAR(30) PRIMARY KEY, IncidentID NVARCHAR(20) NOT NULL REFERENCES Incidents(IncidentID), RaisedBy NVARCHAR(150) NOT NULL, Role NVARCHAR(10) NOT NULL, Type NVARCHAR(100) NOT NULL, Action NVARCHAR(30) NOT NULL, Timestamp DATETIME NOT NULL DEFAULT GETDATE(), Status NVARCHAR(10) NOT NULL DEFAULT 'OPEN')"
        };
        try (Statement st = connection.createStatement()) {
            for (String sql : ddl) st.execute(sql);
            // Alter columns for existing tables
            String[] alters = {
                "IF NOT EXISTS (SELECT 1 FROM sys.columns WHERE object_id=OBJECT_ID('Incidents') AND name='ArrivedNotified') ALTER TABLE Incidents ADD ArrivedNotified BIT NOT NULL DEFAULT 0",
                "IF NOT EXISTS (SELECT 1 FROM sys.columns WHERE object_id=OBJECT_ID('Incidents') AND name='TeamMarkedResolved') ALTER TABLE Incidents ADD TeamMarkedResolved BIT NOT NULL DEFAULT 0",
                "IF NOT EXISTS (SELECT 1 FROM sys.columns WHERE object_id=OBJECT_ID('Citizens') AND name='Blocked') ALTER TABLE Citizens ADD Blocked BIT NOT NULL DEFAULT 0",
                "IF NOT EXISTS (SELECT 1 FROM sys.columns WHERE object_id=OBJECT_ID('Citizens') AND name='RewardPoints') ALTER TABLE Citizens ADD RewardPoints INT NOT NULL DEFAULT 0",
                "IF NOT EXISTS (SELECT 1 FROM sys.columns WHERE object_id=OBJECT_ID('Citizens') AND name='DeclarationAccepted') ALTER TABLE Citizens ADD DeclarationAccepted BIT NOT NULL DEFAULT 0",
                "IF NOT EXISTS (SELECT 1 FROM sys.columns WHERE object_id=OBJECT_ID('Incident_Citizens') AND name='SortOrder') ALTER TABLE Incident_Citizens ADD SortOrder INT NOT NULL DEFAULT 0"
            };
            for (String sql : alters) try { st.execute(sql); } catch (Exception ex) { /* column may already exist */ }
            System.out.println("[DB] Schema ready.");
        } catch (SQLException e) {
            System.err.println("[DB] Schema error: " + e.getMessage());
        }
    }

    private void seedData() {
        if (!isConnected()) return;
        try {
            // Admins
            try (PreparedStatement ps = connection.prepareStatement(
                    "IF NOT EXISTS (SELECT 1 FROM Admins WHERE WorkID=?) INSERT INTO Admins(Name,Password,WorkID) VALUES(?,?,?)")) {
                       Object[][] admins = {
            {"Alishbah Asif","Admin@123","ADM001"},
            {"Laiba Amer",   "Secure#456","ADM002"},
            {"Rida Zainab",  "Pass!789",  "ADM003"}
        };

        for (Object[] a : admins) {
            ps.setString(1,(String)a[2]); // WorkID check
            ps.setString(2,(String)a[0]); // Name
            ps.setString(3,(String)a[1]); // Password
            ps.setString(4,(String)a[2]); // WorkID insert
             ps.executeUpdate(); 
}
                    }
            // Teams
            Object[][] teams = {
                {"Fire Brigade Alpha","Fire Brigade","FIRE",   "FB-001", "Capt. Hassan Ali"},
                {"Fire Brigade Beta", "Fire Brigade","FIRE",   "FB-002", "Lt. Sara Khan"},
                {"Rescue Unit 1",     "Rescue Team", "ACCIDENT","AMB-101","Dr. Amina Raza"},
                {"Rescue Unit 2",     "Rescue Team", "ACCIDENT","AMB-102","Paramedic Tariq"},
                {"Police Squad A",    "Police Unit", "THEFT",  "PAT-201","Inspector Bilal"},
                {"Police Squad B",    "Police Unit", "THEFT",  "PAT-202","Sgt. Nadia Noor"}
            };
            try (PreparedStatement ps = connection.prepareStatement(
                    "IF NOT EXISTS (SELECT 1 FROM ResponseTeams WHERE TeamName=?) INSERT INTO ResponseTeams(TeamName,TeamType,Category,VehicleNumber,TeamLeader,Available) VALUES(?,?,?,?,?,1)")) {
                for (Object[] t : teams) {
                    ps.setString(1,(String)t[0]); ps.setString(2,(String)t[0]);
                    ps.setString(3,(String)t[1]); ps.setString(4,(String)t[2]);
                    ps.setString(5,(String)t[3]); ps.setString(6,(String)t[4]);
                    ps.executeUpdate();
                }
            }
            System.out.println("[DB] Seed data inserted.");
        } catch (SQLException e) {
            System.err.println("[DB] Seed error: " + e.getMessage());
        }
    }

    public synchronized String generateIncidentId() {
        if (isConnected()) {
            try (PreparedStatement ps = connection.prepareStatement("SELECT COUNT(*) FROM Incidents")) {
                ResultSet rs = ps.executeQuery();
                if (rs.next()) return "INC-" + (1000 + rs.getInt(1) + 1);
            } catch (SQLException e) { /* fall through */ }
        }
        return "INC-" + System.currentTimeMillis();
    }

    public synchronized String generateDisputeId() {
        return "DIS-" + System.currentTimeMillis();
    }
}

// REPOSITORIES


class CitizenRepository {
    private final DBHandler db = DBHandler.getInstance();

    public Citizen save(Citizen citizen) {
        if (!db.isConnected()) return citizen;
        try {
            try (PreparedStatement ps = db.getConnection().prepareStatement(
                    "SELECT CitizenID FROM Citizens WHERE Email=?")) {
                ps.setString(1, citizen.getEmail().toLowerCase());
                ResultSet rs = ps.executeQuery();
                if (rs.next()) { citizen.setId(rs.getInt(1)); return citizen; }
            }
            try (PreparedStatement ps = db.getConnection().prepareStatement(
                    "INSERT INTO Citizens(Name,Email,AcceptedDeclaration) VALUES(?,?,?)",
                    Statement.RETURN_GENERATED_KEYS)) {
                ps.setString(1, citizen.getName());
                ps.setString(2, citizen.getEmail().toLowerCase());
                ps.setBoolean(3, citizen.hasAcceptedDeclaration());
                ps.executeUpdate();
                ResultSet keys = ps.getGeneratedKeys();
                if (keys.next()) citizen.setId(keys.getInt(1));
            }
        } catch (SQLException e) { System.err.println("[CitizenRepo] save: " + e.getMessage()); }
        return citizen;
    }

    public Citizen findByEmail(String email) {
        if (!db.isConnected()) return null;
        try (PreparedStatement ps = db.getConnection().prepareStatement(
                "SELECT CitizenID,Name,Email,AcceptedDeclaration FROM Citizens WHERE Email=?")) {
            ps.setString(1, email.toLowerCase());
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return new Citizen(rs.getInt(1),rs.getString(2),rs.getString(3),rs.getBoolean(4));
        } catch (SQLException e) { System.err.println("[CitizenRepo] findByEmail: " + e.getMessage()); }
        return null;
    }

    // Check if citizen has previously accepted the declaration (persisted) 
    public boolean hasDeclarationAccepted(String email) {
        if (!db.isConnected()) return false;
        try (PreparedStatement ps = db.getConnection().prepareStatement(
                "SELECT ISNULL(DeclarationAccepted,0) FROM Citizens WHERE Email=?")) {
            ps.setString(1, email.toLowerCase());
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getBoolean(1);
        } catch (SQLException e) { System.err.println("[CitizenRepo] hasDeclarationAccepted: " + e.getMessage()); }
        return false;
    }

    // Persist declaration acceptance so it won't show again 
    public void setDeclarationAccepted(String email) {
        if (!db.isConnected()) return;
        try (PreparedStatement ps = db.getConnection().prepareStatement(
                "UPDATE Citizens SET DeclarationAccepted=1, AcceptedDeclaration=1 WHERE Email=?")) {
            ps.setString(1, email.toLowerCase());
            ps.executeUpdate();
        } catch (SQLException e) { System.err.println("[CitizenRepo] setDeclarationAccepted: " + e.getMessage()); }
    }

    public void setBlocked(String email, boolean blocked) {
        if (!db.isConnected()) return;
        try (PreparedStatement ps = db.getConnection().prepareStatement(
                "UPDATE Citizens SET Blocked=? WHERE Email=?")) {
            ps.setBoolean(1, blocked); ps.setString(2, email.toLowerCase()); ps.executeUpdate();
        } catch (SQLException e) { System.err.println("[CitizenRepo] setBlocked: " + e.getMessage()); }
    }

    public void addRewardPoints(String email, int points) {
        if (!db.isConnected()) return;
        try (PreparedStatement ps = db.getConnection().prepareStatement(
                "UPDATE Citizens SET RewardPoints = ISNULL(RewardPoints,0) + ? WHERE Email=?")) {
            ps.setInt(1, points); ps.setString(2, email.toLowerCase()); ps.executeUpdate();
        } catch (SQLException e) { System.err.println("[CitizenRepo] addRewardPoints: " + e.getMessage()); }
    }

    public int getRewardPoints(String email) {
        if (!db.isConnected()) return 0;
        try (PreparedStatement ps = db.getConnection().prepareStatement(
                "SELECT ISNULL(RewardPoints,0) FROM Citizens WHERE Email=?")) {
            ps.setString(1, email.toLowerCase());
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) { System.err.println("[CitizenRepo] getRewardPoints: " + e.getMessage()); }
        return 0;
    }

    public boolean isBlocked(String email) {
        if (!db.isConnected()) return false;
        try (PreparedStatement ps = db.getConnection().prepareStatement(
                "SELECT ISNULL(Blocked,0) FROM Citizens WHERE Email=?")) {
            ps.setString(1, email.toLowerCase());
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getBoolean(1);
        } catch (SQLException e) { System.err.println("[CitizenRepo] isBlocked: " + e.getMessage()); }
        return false;
    }
}

class AdminRepository {
    private final DBHandler db = DBHandler.getInstance();

    public Admin authenticate(String name, String password, String workId) {
        if (!db.isConnected()) return fallbackAuth(name, password, workId);
        try (PreparedStatement ps = db.getConnection().prepareStatement(
                "SELECT AdminID,Name,Password,WorkID FROM Admins WHERE Name=? AND Password=? AND WorkID=?")) {
            ps.setString(1, name.trim()); ps.setString(2, password); ps.setString(3, workId.trim().toUpperCase());
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return new Admin(rs.getInt(1),rs.getString(2),rs.getString(3),rs.getString(4));
        } catch (SQLException e) { System.err.println("[AdminRepo] auth: " + e.getMessage()); }
        return null;
    }

    private Admin fallbackAuth(String name, String password, String workId) {
        Object[][] creds = {
            {1,"Li","Admin@123", "ADM001"},
            {2,"Bao",   "Secure#456","ADM002"},
            {3,"Dou",  "Pass!789",  "ADM003"}
        };
        for (Object[] c : creds)
            if (((String)c[1]).equalsIgnoreCase(name.trim()) && ((String)c[2]).equals(password)
                && ((String)c[3]).equalsIgnoreCase(workId.trim()))
                return new Admin((int)c[0],(String)c[1],(String)c[2],(String)c[3]);
        return null;
    }
}

class TeamRepository {
    private final DBHandler db = DBHandler.getInstance();

    public List<ResponseTeam> findAll() {
        if (!db.isConnected()) return fallbackTeams();
        List<ResponseTeam> list = new ArrayList<>();
        try (PreparedStatement ps = db.getConnection().prepareStatement(
                "SELECT TeamID,TeamName,TeamType,Category,VehicleNumber,TeamLeader,Available FROM ResponseTeams ORDER BY TeamID");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(mapTeam(rs));
        } catch (SQLException e) { System.err.println("[TeamRepo] findAll: " + e.getMessage()); }
        return list;
    }

    public List<ResponseTeam> findAvailableByType(IncidentType type) {
        if (!db.isConnected()) {
            List<ResponseTeam> r = new ArrayList<>();
            for (ResponseTeam t : fallbackTeams()) if (t.getCategory()==type && t.isAvailable()) r.add(t);
            return r;
        }
        List<ResponseTeam> list = new ArrayList<>();
        try (PreparedStatement ps = db.getConnection().prepareStatement(
                "SELECT TeamID,TeamName,TeamType,Category,VehicleNumber,TeamLeader,Available FROM ResponseTeams WHERE Category=? AND Available=1")) {
            ps.setString(1, type.name()); ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(mapTeam(rs));
        } catch (SQLException e) { System.err.println("[TeamRepo] findAvailableByType: " + e.getMessage()); }
        return list;
    }

    public ResponseTeam findByName(String name) {
        if (!db.isConnected()) {
            for (ResponseTeam t : fallbackTeams()) if (t.getTeamName().equals(name)) return t; return null;
        }
        try (PreparedStatement ps = db.getConnection().prepareStatement(
                "SELECT TeamID,TeamName,TeamType,Category,VehicleNumber,TeamLeader,Available FROM ResponseTeams WHERE TeamName=?")) {
            ps.setString(1, name); ResultSet rs = ps.executeQuery();
            if (rs.next()) return mapTeam(rs);
        } catch (SQLException e) { System.err.println("[TeamRepo] findByName: " + e.getMessage()); }
        return null;
    }

    public ResponseTeam findById(int id) {
        if (!db.isConnected()) return null;
        try (PreparedStatement ps = db.getConnection().prepareStatement(
                "SELECT TeamID,TeamName,TeamType,Category,VehicleNumber,TeamLeader,Available FROM ResponseTeams WHERE TeamID=?")) {
            ps.setInt(1, id); ResultSet rs = ps.executeQuery();
            if (rs.next()) return mapTeam(rs);
        } catch (SQLException e) { System.err.println("[TeamRepo] findById: " + e.getMessage()); }
        return null;
    }

    public void setAvailability(String teamName, boolean available) {
        if (!db.isConnected()) return;
        try (PreparedStatement ps = db.getConnection().prepareStatement(
                "UPDATE ResponseTeams SET Available=? WHERE TeamName=?")) {
            ps.setBoolean(1, available); ps.setString(2, teamName); ps.executeUpdate();
        } catch (SQLException e) { System.err.println("[TeamRepo] setAvailability: " + e.getMessage()); }
    }

    private ResponseTeam mapTeam(ResultSet rs) throws SQLException {
        int id = rs.getInt("TeamID"); String name = rs.getString("TeamName");
        String type = rs.getString("TeamType"); String vehicle = rs.getString("VehicleNumber");
        String leader = rs.getString("TeamLeader"); boolean available = rs.getBoolean("Available");
        switch (type) {
            case "Fire Brigade": return new FireBrigadeTeam(id, name, vehicle, leader, available);
            case "Rescue Team":  return new RescueTeam(id, name, vehicle, leader, available);
            default:             return new PoliceTeam(id, name, vehicle, leader, available);
        }
    }

    private List<ResponseTeam> fallbackTeams() {
        return Arrays.asList(
            new FireBrigadeTeam(1,"Fire Brigade Alpha","FB-001","Capt. Hassan Ali",true),
            new FireBrigadeTeam(2,"Fire Brigade Beta", "FB-002","Lt. Sara Khan",   true),
            new RescueTeam(3,     "Rescue Unit 1",     "AMB-101","Dr. Amina Raza", true),
            new RescueTeam(4,     "Rescue Unit 2",     "AMB-102","Paramedic Tariq",true),
            new PoliceTeam(5,     "Police Squad A",    "PAT-201","Inspector Bilal",true),
            new PoliceTeam(6,     "Police Squad B",    "PAT-202","Sgt. Nadia Noor",true)
        );
    }
}

class DisputeRepository {
    private final DBHandler db = DBHandler.getInstance();
    private final List<Dispute> memStore = new ArrayList<>();

    public void save(Dispute d) {
        if (!db.isConnected()) { memStore.add(d); return; }
        try (PreparedStatement ps = db.getConnection().prepareStatement(
                "INSERT INTO Disputes(DisputeID,IncidentID,RaisedBy,Role,Type,Action,Timestamp,Status) VALUES(?,?,?,?,?,?,?,?)")) {
            ps.setString(1, d.getDisputeId()); ps.setString(2, d.getIncidentId());
            ps.setString(3, d.getRaisedBy());  ps.setString(4, d.getRole().name());
            ps.setString(5, d.getType());      ps.setString(6, d.getAction());
            ps.setTimestamp(7, Timestamp.valueOf(d.getTimestamp()));
            ps.setString(8, d.getStatus().name()); ps.executeUpdate();
        } catch (SQLException e) { System.err.println("[DisputeRepo] save: " + e.getMessage()); }
    }

    public void updateStatus(String disputeId, DisputeStatus status) {
        if (!db.isConnected()) {
            for (Dispute d : memStore) if (d.getDisputeId().equals(disputeId)) d.setStatus(status);
            return;
        }
        try (PreparedStatement ps = db.getConnection().prepareStatement(
                "UPDATE Disputes SET Status=? WHERE DisputeID=?")) {
            ps.setString(1, status.name()); ps.setString(2, disputeId); ps.executeUpdate();
        } catch (SQLException e) { System.err.println("[DisputeRepo] updateStatus: " + e.getMessage()); }
    }

    public List<Dispute> findByIncident(String incidentId) {
        if (!db.isConnected()) {
            List<Dispute> r = new ArrayList<>();
            for (Dispute d : memStore) if (d.getIncidentId().equals(incidentId)) r.add(d);
            return r;
        }
        List<Dispute> list = new ArrayList<>();
        try (PreparedStatement ps = db.getConnection().prepareStatement(
                "SELECT DisputeID,IncidentID,RaisedBy,Role,Type,Action,Timestamp,Status FROM Disputes WHERE IncidentID=?")) {
            ps.setString(1, incidentId); ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Dispute d = new Dispute(rs.getString(1),rs.getString(2),rs.getString(3),
                    DisputeRole.valueOf(rs.getString(4)),rs.getString(5),rs.getString(6));
                d.setTimestamp(rs.getTimestamp(7).toLocalDateTime());
                d.setStatus(DisputeStatus.valueOf(rs.getString(8)));
                list.add(d);
            }
        } catch (SQLException e) { System.err.println("[DisputeRepo] findByIncident: " + e.getMessage()); }
        return list;
    }

    public List<Dispute> findOpen() {
        if (!db.isConnected()) {
            List<Dispute> r = new ArrayList<>();
            for (Dispute d : memStore) if (d.getStatus()==DisputeStatus.OPEN) r.add(d);
            return r;
        }
        List<Dispute> list = new ArrayList<>();
        try (PreparedStatement ps = db.getConnection().prepareStatement(
                "SELECT DisputeID,IncidentID,RaisedBy,Role,Type,Action,Timestamp,Status FROM Disputes WHERE Status='OPEN'");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Dispute d = new Dispute(rs.getString(1),rs.getString(2),rs.getString(3),
                    DisputeRole.valueOf(rs.getString(4)),rs.getString(5),rs.getString(6));
                d.setTimestamp(rs.getTimestamp(7).toLocalDateTime());
                d.setStatus(DisputeStatus.valueOf(rs.getString(8)));
                list.add(d);
            }
        } catch (SQLException e) { System.err.println("[DisputeRepo] findOpen: " + e.getMessage()); }
        return list;
    }
}

class IncidentRepository {
    private final DBHandler         db          = DBHandler.getInstance();
    private final TeamRepository    teamRepo    = new TeamRepository();
    private final CitizenRepository citizenRepo = new CitizenRepository();

    private final List<Incident> memStore = new ArrayList<>();
    private int memCounter = 1000;

    public void create(Incident inc, Citizen reporter) {
        if (!db.isConnected()) { memStore.add(inc); return; }
        try {
            try (PreparedStatement ps = db.getConnection().prepareStatement(
                    "INSERT INTO Incidents(IncidentID,Description,IncidentType,Location,Status,Timestamp) VALUES(?,?,?,?,?,?)")) {
                ps.setString(1, inc.getIncidentId()); ps.setString(2, inc.getDescription());
                ps.setString(3, inc.getType().name()); ps.setString(4, inc.getLocation().name());
                ps.setString(5, inc.getStatus().name()); ps.setTimestamp(6, Timestamp.valueOf(inc.getTimestamp()));
                ps.executeUpdate();
            }
            linkCitizenOrdered(inc.getIncidentId(), reporter, 1);
        } catch (SQLException e) { System.err.println("[IncidentRepo] create: " + e.getMessage()); }
    }

    public void update(Incident inc) {
        if (!db.isConnected()) { updateMem(inc); return; }
        try (PreparedStatement ps = db.getConnection().prepareStatement(
                "UPDATE Incidents SET Status=?, AssignedTeamID=?, DisputeNote=?, DisputeRaised=?, DisputeResolved=?, ArrivedNotified=?, TeamMarkedResolved=? WHERE IncidentID=?")) {
            ps.setString(1, inc.getStatus().name());
            if (inc.getAssignedTeam() != null) ps.setInt(2, inc.getAssignedTeam().getId());
            else ps.setNull(2, Types.INTEGER);
            ps.setString(3, inc.getDisputeNote());
            ps.setBoolean(4, inc.isDisputeRaised()); ps.setBoolean(5, inc.isDisputeResolved());
            ps.setBoolean(6, inc.isArrivedNotified()); ps.setBoolean(7, inc.isTeamMarkedResolved());
            ps.setString(8, inc.getIncidentId()); ps.executeUpdate();
        } catch (SQLException e) { System.err.println("[IncidentRepo] update: " + e.getMessage()); }
    }

    public void linkCitizen(String incidentId, Citizen citizen) {
        Citizen saved = citizenRepo.save(citizen);
        if (!db.isConnected()) return;
        // Get current max sort order
        int nextOrder = 1;
        try (PreparedStatement ps = db.getConnection().prepareStatement(
                "SELECT ISNULL(MAX(SortOrder),0)+1 FROM Incident_Citizens WHERE IncidentID=?")) {
            ps.setString(1, incidentId); ResultSet rs = ps.executeQuery();
            if (rs.next()) nextOrder = rs.getInt(1);
        } catch (SQLException e) { /* default to 1 */ }
        linkCitizenOrdered(incidentId, saved, nextOrder);
    }

    private void linkCitizenOrdered(String incidentId, Citizen citizen, int order) {
        Citizen saved = citizenRepo.save(citizen);
        if (!db.isConnected()) return;
        try (PreparedStatement ps = db.getConnection().prepareStatement(
                "IF NOT EXISTS (SELECT 1 FROM Incident_Citizens WHERE IncidentID=? AND CitizenID=?) INSERT INTO Incident_Citizens(IncidentID,CitizenID,SortOrder) VALUES(?,?,?)")) {
            ps.setString(1, incidentId); ps.setInt(2, saved.getId());
            ps.setString(3, incidentId); ps.setInt(4, saved.getId()); ps.setInt(5, order);
            ps.executeUpdate();
        } catch (SQLException e) { System.err.println("[IncidentRepo] linkCitizenOrdered: " + e.getMessage()); }
    }

    public List<Incident> findAll() {
        if (!db.isConnected()) return new ArrayList<>(memStore);
        List<Incident> list = new ArrayList<>();
        try (PreparedStatement ps = db.getConnection().prepareStatement(
                "SELECT IncidentID,Description,IncidentType,Location,Status,Timestamp,AssignedTeamID,DisputeNote,DisputeRaised,DisputeResolved FROM Incidents ORDER BY Timestamp DESC");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(mapIncident(rs));
        } catch (SQLException e) { System.err.println("[IncidentRepo] findAll: " + e.getMessage()); }
        return list;
    }

    public Incident findById(String id) {
        if (!db.isConnected()) {
            for (Incident i : memStore) if (i.getIncidentId().equals(id)) return i; return null;
        }
        try (PreparedStatement ps = db.getConnection().prepareStatement(
                "SELECT IncidentID,Description,IncidentType,Location,Status,Timestamp,AssignedTeamID,DisputeNote,DisputeRaised,DisputeResolved,ArrivedNotified,TeamMarkedResolved FROM Incidents WHERE IncidentID=?")) {
            ps.setString(1, id); ResultSet rs = ps.executeQuery();
            if (rs.next()) return mapIncident(rs);
        } catch (SQLException e) { System.err.println("[IncidentRepo] findById: " + e.getMessage()); }
        return null;
    }

    public Incident findDuplicate(IncidentType type, MapLocation location) {
        if (!db.isConnected()) {
            for (Incident i : memStore)
                if (i.getType()==type && i.getLocation()==location && i.getStatus()!=IncidentStatus.RESOLVED) return i;
            return null;
        }
        try (PreparedStatement ps = db.getConnection().prepareStatement(
                "SELECT TOP 1 IncidentID,Description,IncidentType,Location,Status,Timestamp,AssignedTeamID,DisputeNote,DisputeRaised,DisputeResolved FROM Incidents WHERE IncidentType=? AND Location=? AND Status<>'RESOLVED'")) {
            ps.setString(1, type.name()); ps.setString(2, location.name());
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return mapIncident(rs);
        } catch (SQLException e) { System.err.println("[IncidentRepo] findDuplicate: " + e.getMessage()); }
        return null;
    }

    public List<Incident> findByCitizen(String email) {
        if (!db.isConnected()) return new ArrayList<>(memStore);
        List<Incident> list = new ArrayList<>();
        try (PreparedStatement ps = db.getConnection().prepareStatement(
                "SELECT i.IncidentID,i.Description,i.IncidentType,i.Location,i.Status,i.Timestamp,i.AssignedTeamID,i.DisputeNote,i.DisputeRaised,i.DisputeResolved,i.ArrivedNotified,i.TeamMarkedResolved FROM Incidents i INNER JOIN Incident_Citizens ic ON i.IncidentID=ic.IncidentID INNER JOIN Citizens c ON ic.CitizenID=c.CitizenID WHERE c.Email=? ORDER BY i.Timestamp DESC")) {
            ps.setString(1, email.toLowerCase()); ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(mapIncident(rs));
        } catch (SQLException e) { System.err.println("[IncidentRepo] findByCitizen: " + e.getMessage()); }
        return list;
    }

    public List<Incident> findByTeamName(String teamName) {
        if (!db.isConnected()) return new ArrayList<>(memStore);
        List<Incident> list = new ArrayList<>();
        try (PreparedStatement ps = db.getConnection().prepareStatement(
                "SELECT i.IncidentID,i.Description,i.IncidentType,i.Location,i.Status,i.Timestamp,i.AssignedTeamID,i.DisputeNote,i.DisputeRaised,i.DisputeResolved FROM Incidents i INNER JOIN ResponseTeams t ON i.AssignedTeamID=t.TeamID WHERE t.TeamName=? ORDER BY i.Timestamp DESC")) {
            ps.setString(1, teamName); ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(mapIncident(rs));
        } catch (SQLException e) { System.err.println("[IncidentRepo] findByTeamName: " + e.getMessage()); }
        return list;
    }

    public List<Incident> findByLocation(MapLocation loc) {
        if (!db.isConnected()) {
            List<Incident> r = new ArrayList<>();
            for (Incident i : memStore) if (i.getLocation()==loc) r.add(i); return r;
        }
        List<Incident> list = new ArrayList<>();
        try (PreparedStatement ps = db.getConnection().prepareStatement(
                "SELECT IncidentID,Description,IncidentType,Location,Status,Timestamp,AssignedTeamID,DisputeNote,DisputeRaised,DisputeResolved FROM Incidents WHERE Location=?")) {
            ps.setString(1, loc.name()); ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(mapIncident(rs));
        } catch (SQLException e) { System.err.println("[IncidentRepo] findByLocation: " + e.getMessage()); }
        return list;
    }

    public List<Incident> findOpenDisputes() {
        if (!db.isConnected()) {
            List<Incident> r = new ArrayList<>();
            for (Incident i : memStore) if (i.isDisputeRaised()&&!i.isDisputeResolved()) r.add(i); return r;
        }
        List<Incident> list = new ArrayList<>();
        try (PreparedStatement ps = db.getConnection().prepareStatement(
                "SELECT IncidentID,Description,IncidentType,Location,Status,Timestamp,AssignedTeamID,DisputeNote,DisputeRaised,DisputeResolved FROM Incidents WHERE DisputeRaised=1 AND DisputeResolved=0");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(mapIncident(rs));
        } catch (SQLException e) { System.err.println("[IncidentRepo] findOpenDisputes: " + e.getMessage()); }
        return list;
    }

    public synchronized String generateId() {
        if (db.isConnected()) return db.generateIncidentId();
        return "INC-" + (++memCounter);
    }

    private Incident mapIncident(ResultSet rs) throws SQLException {
        String id = rs.getString("IncidentID"); String desc = rs.getString("Description");
        IncidentType type = IncidentType.valueOf(rs.getString("IncidentType"));
        MapLocation loc = MapLocation.valueOf(rs.getString("Location"));
        IncidentStatus status = IncidentStatus.valueOf(rs.getString("Status"));
        LocalDateTime ts = rs.getTimestamp("Timestamp").toLocalDateTime();
        Incident inc = new Incident(id, desc, type, loc, status, ts);
        int teamId = rs.getInt("AssignedTeamID");
        if (!rs.wasNull()) inc.setAssignedTeam(teamRepo.findById(teamId));
        String note = rs.getString("DisputeNote");
        if (note != null) inc.setDisputeNote(note);
        inc.setDisputeRaised(rs.getBoolean("DisputeRaised"));
        inc.setDisputeResolved(rs.getBoolean("DisputeResolved"));
        try { inc.setArrivedNotified(rs.getBoolean("ArrivedNotified")); } catch (Exception ex) {}
        try { inc.setTeamMarkedResolved(rs.getBoolean("TeamMarkedResolved")); } catch (Exception ex) {}
        loadLinkedCitizens(inc);
        return inc;
    }

    private void loadLinkedCitizens(Incident inc) {
        if (!db.isConnected()) return;
        try (PreparedStatement ps = db.getConnection().prepareStatement(
                "SELECT c.CitizenID,c.Name,c.Email,c.AcceptedDeclaration FROM Citizens c INNER JOIN Incident_Citizens ic ON c.CitizenID=ic.CitizenID WHERE ic.IncidentID=? ORDER BY ic.SortOrder ASC")) {
            ps.setString(1, inc.getIncidentId()); ResultSet rs = ps.executeQuery();
            while (rs.next())
                inc.addLinkedCitizen(new Citizen(rs.getInt(1),rs.getString(2),rs.getString(3),rs.getBoolean(4)));
        } catch (SQLException e) { System.err.println("[IncidentRepo] loadLinkedCitizens: " + e.getMessage()); }
    }

    private void updateMem(Incident updated) {
        for (int i = 0; i < memStore.size(); i++)
            if (memStore.get(i).getIncidentId().equals(updated.getIncidentId())) { memStore.set(i, updated); return; }
    }
}