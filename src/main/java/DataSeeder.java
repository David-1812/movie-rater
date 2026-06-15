import java.sql.*;
import java.io.*;

public class DataSeeder {

    private static final String CSV_FILE = "movie_habits.csv";

    public static void seed(Connection connection) throws SQLException {
        File csvFile = new File(CSV_FILE);

        if (!csvFile.exists()) {
            throw new SQLException(
                    "CSV file not found: " + csvFile.getAbsolutePath() + "\n" +
                            "Please place movie_habits.csv in the folder where you run the program.");
        }

        System.out.println("[Seeder] Reading from: " + csvFile.getAbsolutePath());

        String insertUser = "INSERT OR IGNORE INTO User  (UserID, Age) VALUES (?, ?)";
        String insertMovie = "INSERT OR IGNORE INTO Movie (MovieID, Title, ReleaseYear, Director, Genre) VALUES (?, ?, ?, ?, ?)";
        String insertVH = "INSERT OR IGNORE INTO ViewingHabit (UserID, MovieID, MinutesWatched) VALUES (?, ?, ?)";

        try (
                BufferedReader br = new BufferedReader(new FileReader(csvFile));
                PreparedStatement psUser = connection.prepareStatement(insertUser);
                PreparedStatement psMovie = connection.prepareStatement(insertMovie);
                PreparedStatement psVH = connection.prepareStatement(insertVH)) {
            String header = br.readLine(); // skip header line
            if (header == null)
                throw new SQLException("CSV file is empty.");

            connection.setAutoCommit(false);

            String line;
            int rowCount = 0;

            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty())
                    continue;

                String[] parts = line.split(",", 8);
                if (parts.length < 8) {
                    System.out.println("[Seeder] Skipping malformed row: " + line);
                    continue;
                }

                int userId = Integer.parseInt(parts[0].trim());
                int age = Integer.parseInt(parts[1].trim());
                int movieId = Integer.parseInt(parts[2].trim());
                String title = parts[3].trim();
                int releaseYear = Integer.parseInt(parts[4].trim());
                String director = parts[5].trim();
                String genre = parts[6].trim();
                int minutes = Integer.parseInt(parts[7].trim());

                psUser.setInt(1, userId);
                psUser.setInt(2, age);
                psUser.addBatch();

                psMovie.setInt(1, movieId);
                psMovie.setString(2, title);
                psMovie.setInt(3, releaseYear);
                psMovie.setString(4, director);
                psMovie.setString(5, genre);
                psMovie.addBatch();

                psVH.setInt(1, userId);
                psVH.setInt(2, movieId);
                psVH.setInt(3, minutes);
                psVH.addBatch();

                rowCount++;
            }

            psUser.executeBatch();
            psMovie.executeBatch();
            psVH.executeBatch();
            connection.commit();
            connection.setAutoCommit(true);

            System.out.println("[Seeder] Loaded " + rowCount + " rows from CSV.");

        } catch (IOException e) {
            throw new SQLException("Error reading CSV file: " + e.getMessage());
        }
    }
}
