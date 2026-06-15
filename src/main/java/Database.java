import java.sql.*;

public class Database {

    private final String dbPath;
    private Connection connection;

    public Database(String dbPath) {
        this.dbPath = dbPath;
    }

    public void initialize() {
        try {
            Class.forName("org.sqlite.JDBC");
            connection = DriverManager.getConnection("jdbc:sqlite:" + dbPath);
            System.out.println("[DB] Connected to: " + dbPath);
            createTables();
            seedData();
        } catch (ClassNotFoundException e) {
            System.out.println("[DB ERROR] SQLite JDBC driver not found: " + e.getMessage());
        } catch (SQLException e) {
            System.out.println("[DB ERROR] Could not connect: " + e.getMessage());
        }
    }

    private void createTables() throws SQLException {
        String createUser = """
                CREATE TABLE IF NOT EXISTS User (
                    UserID INTEGER PRIMARY KEY,
                    Age    INTEGER NOT NULL
                );
                """;

        String createMovie = """
                CREATE TABLE IF NOT EXISTS Movie (
                    MovieID     INTEGER PRIMARY KEY,
                    Title       TEXT NOT NULL,
                    ReleaseYear INTEGER,
                    Director    TEXT,
                    Genre       TEXT
                );
                """;

        String createViewingHabit = """
                CREATE TABLE IF NOT EXISTS ViewingHabit (
                    UserID         INTEGER NOT NULL,
                    MovieID        INTEGER NOT NULL,
                    MinutesWatched INTEGER,
                    PRIMARY KEY (UserID, MovieID),
                    FOREIGN KEY (UserID)  REFERENCES User(UserID),
                    FOREIGN KEY (MovieID) REFERENCES Movie(MovieID)
                );
                """;

        try (Statement stmt = connection.createStatement()) {
            stmt.execute(createUser);
            stmt.execute(createMovie);
            stmt.execute(createViewingHabit);
        }
    }

    private void seedData() throws SQLException {
        try (Statement stmt = connection.createStatement()) {
            ResultSet rs = stmt.executeQuery("SELECT COUNT(*) AS cnt FROM User");
            if (rs.next() && rs.getInt("cnt") > 0) {
                System.out.println("[DB] Data already seeded, skipping.");
                return;
            }
        }
        System.out.println("[DB] Seeding data from CSV...");
        DataSeeder.seed(connection);
        System.out.println("[DB] Seeding complete.");
    }

    public void close() {
        try {
            if (connection != null)
                connection.close();
        } catch (SQLException e) {
            System.out.println("[DB ERROR] " + e.getMessage());
        }
    }

    public void addUser(int age) {
        String sql = "INSERT INTO User (Age) VALUES (?)";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, age);
            ps.executeUpdate();
            try (Statement stmt = connection.createStatement()) {
                ResultSet rs = stmt.executeQuery("SELECT last_insert_rowid() AS id");
                if (rs.next()) {
                    System.out.println("[SUCCESS] User added with UserID: " + rs.getInt("id"));
                }
            }
        } catch (SQLException e) {
            System.out.println("[ERROR] " + e.getMessage());
        }
    }

    public void getViewingHabitsForUser(int userId) {
        String sql = """
                SELECT m.Title, m.Genre, m.Director, m.ReleaseYear, vh.MinutesWatched
                FROM   ViewingHabit vh
                JOIN   Movie m ON vh.MovieID = m.MovieID
                WHERE  vh.UserID = ?
                ORDER  BY m.Title
                """;
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();

            System.out.println("\n--- Viewing habits for UserID " + userId + " ---");
            System.out.printf("%-50s %-10s %-25s %-6s %s%n",
                    "Title", "Genre", "Director", "Year", "Minutes");
            System.out.println("-".repeat(105));

            boolean found = false;
            while (rs.next()) {
                found = true;
                System.out.printf("%-50s %-10s %-25s %-6d %d%n",
                        rs.getString("Title"),
                        rs.getString("Genre"),
                        rs.getString("Director"),
                        rs.getInt("ReleaseYear"),
                        rs.getInt("MinutesWatched"));
            }
            if (!found)
                System.out.println("No records found for UserID " + userId + ".");

        } catch (SQLException e) {
            System.out.println("[ERROR] " + e.getMessage());
        }
    }

    public void updateMovieTitle(int movieId, String newTitle) {
        String sql = "UPDATE Movie SET Title = ? WHERE MovieID = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, newTitle);
            ps.setInt(2, movieId);
            int rows = ps.executeUpdate();
            if (rows > 0) {
                System.out.println("[SUCCESS] Movie " + movieId + " renamed to: " + newTitle);
            } else {
                System.out.println("[INFO] No movie found with MovieID " + movieId + ".");
            }
        } catch (SQLException e) {
            System.out.println("[ERROR] " + e.getMessage());
        }
    }

    public void deleteViewingHabit(int userId, int movieId) {
        String sql = "DELETE FROM ViewingHabit WHERE UserID = ? AND MovieID = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setInt(2, movieId);
            int rows = ps.executeUpdate();
            if (rows > 0) {
                System.out.println("[SUCCESS] Deleted viewing habit (UserID=" + userId
                        + ", MovieID=" + movieId + ").");
            } else {
                System.out.println("[INFO] No record found for UserID=" + userId
                        + " and MovieID=" + movieId + ".");
            }
        } catch (SQLException e) {
            System.out.println("[ERROR] " + e.getMessage());
        }
    }

    public void getMeanAge() {
        String sql = "SELECT AVG(Age) AS MeanAge FROM User";
        try (Statement stmt = connection.createStatement();
                ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next()) {
                System.out.printf("Mean age of all users: %.2f years%n", rs.getDouble("MeanAge"));
            }
        } catch (SQLException e) {
            System.out.println("[ERROR] " + e.getMessage());
        }
    }

    public void getUsersWatchedMovie(String titleSearch) {
        String sql = """
                SELECT m.Title, COUNT(DISTINCT vh.UserID) AS UserCount
                FROM   ViewingHabit vh
                JOIN   Movie m ON vh.MovieID = m.MovieID
                WHERE  m.Title LIKE ?
                GROUP  BY m.MovieID
                """;
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, "%" + titleSearch + "%");
            ResultSet rs = ps.executeQuery();

            boolean found = false;
            while (rs.next()) {
                found = true;
                System.out.printf("%-50s -> %d users%n",
                        rs.getString("Title"), rs.getInt("UserCount"));
            }
            if (!found)
                System.out.println("[INFO] No movie found matching: " + titleSearch);

        } catch (SQLException e) {
            System.out.println("[ERROR] " + e.getMessage());
        }
    }

    public void getTotalMinutesWatched() {
        String sql = "SELECT SUM(MinutesWatched) AS Total FROM ViewingHabit";
        try (Statement stmt = connection.createStatement();
                ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next()) {
                System.out.println("Total minutes watched by all users: " + rs.getInt("Total"));
            }
        } catch (SQLException e) {
            System.out.println("[ERROR] " + e.getMessage());
        }
    }

    public void getUsersWithMoreThanOneMovie() {
        String sql = """
                SELECT COUNT(*) AS UserCount
                FROM (
                    SELECT UserID
                    FROM   ViewingHabit
                    GROUP  BY UserID
                    HAVING COUNT(DISTINCT MovieID) > 1
                )
                """;
        try (Statement stmt = connection.createStatement();
                ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next()) {
                System.out.println("Users who watched more than one movie: " + rs.getInt("UserCount"));
            }
        } catch (SQLException e) {
            System.out.println("[ERROR] " + e.getMessage());
        }
    }

    public void addEmailColumn() {
        String sql = "ALTER TABLE User ADD COLUMN Email TEXT";
        try (Statement stmt = connection.createStatement()) {
            stmt.execute(sql);
            System.out.println("[SUCCESS] Email column added to the User table.");
        } catch (SQLException e) {
            if (e.getMessage() != null && e.getMessage().contains("duplicate column name")) {
                System.out.println("[INFO] Email column already exists.");
            } else {
                System.out.println("[ERROR] " + e.getMessage());
            }
        }
    }
}
