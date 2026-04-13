package main;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class DatabaseManager {

    private static final String DB_URL = "jdbc:sqlite:highscores.db";

    public DatabaseManager() {
        initializeDatabase();
    }

    private void initializeDatabase() {
        try {
            Class.forName("org.sqlite.JDBC");
        } catch (ClassNotFoundException e) {
            System.err.println("JDBC Driver not found. Ensure sqlite-jdbc.jar is in classpath.");
        }

        try (Connection conn = DriverManager.getConnection(DB_URL);
             Statement stmt = conn.createStatement()) {
            
            String sql = "CREATE TABLE IF NOT EXISTS Scores (" +
                         "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                         "name TEXT NOT NULL," +
                         "score INTEGER NOT NULL" +
                         ");";
            stmt.execute(sql);
        } catch (Exception e) {
            System.err.println("Error initializing DatabaseManager: " + e.getMessage());
        }
    }

    public void saveScore(String name, int score) {
        String sql = "INSERT INTO Scores(name, score) VALUES(?, ?)";

        try (Connection conn = DriverManager.getConnection(DB_URL);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, name);
            pstmt.setInt(2, score);
            pstmt.executeUpdate();
            
        } catch (Exception e) {
            System.err.println("Error saving score: " + e.getMessage());
        }
    }

    public List<Integer> getTopScores() {
        List<Integer> topScores = new ArrayList<>();
        String sql = "SELECT score FROM Scores ORDER BY score DESC LIMIT 10";

        try (Connection conn = DriverManager.getConnection(DB_URL);
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                topScores.add(rs.getInt("score"));
            }
        } catch (Exception e) {
            System.err.println("Error fetching top scores: " + e.getMessage());
        }
        return topScores;
    }

    public int getHighScore() {
        List<Integer> scores = getTopScores();
        return scores.isEmpty() ? 0 : scores.get(0);
    }
}
