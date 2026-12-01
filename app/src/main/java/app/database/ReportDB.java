package app.database;
// since this is a maven project the source root is normally src/main/java, so app.db lngs
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;

public class ReportDB {
    // separated so that itd have its own db calls/connection
    
    private static final String URL = "jdbc:sqlite:gamereview.db";

    // data class storage
    /*
    used to store the values for the top games
    - not separated into a different class since it only contains attributes mainly
    */
    public static class TopGameDetails {
        private int gameId;
        private String gameTitle;
        private String genre;
        private String publisher;
        private double averageRating;
        private int reviewCount;

        public TopGameDetails(int gameId, String gameTitle, String genre, String publisher, double averageRating, int reviewCount) {
            this.gameId = gameId;
            this.gameTitle = gameTitle;
            this.genre = genre;
            this.publisher = publisher;
            this.averageRating = averageRating;
            this.reviewCount = reviewCount;
        }

        public int getGameId() {
            return gameId;
        }

        public String getGameTitle() {
            return gameTitle;
        }

        public String getGenre() {
            return genre;
        }

        public String getPublisher() {
            return publisher;
        }

        public double getAverageRating() {
            return averageRating;
        }

        public int getReviewCount() {
            return reviewCount;
        }
    }

    // turned to a function so it can be called and not a saved connection bc we only need the connection for operations
    private Connection connect() {
        Connection connection = null;

        try {
            connection = DriverManager.getConnection(URL);

            try (Statement stmt = connection.createStatement()) {
                stmt.execute("PRAGMA foreign_keys = ON");
            }

            return connection;

        } catch (SQLException e) {
            System.out.println("Database connection failed.");
            System.out.println(e.getMessage());
            e.printStackTrace();

            if (connection != null) {
                try {
                    connection.close();
                } catch (SQLException closeError) {
                    closeError.printStackTrace();
                }
            }

            return null;
        }
    }

    /*
    returns an arraylist of all the top games's details
    - gameId will be given with the details
    - dates are validated and topN games are too
    - genre/publisher are allowed to be empty LIKE %searchparam% is used to filter
    */
    public ArrayList<TopGameDetails> getTopGamesReport(LocalDate startDate, LocalDate endDate, int topN, String genre, String publisher) {
        if (startDate == null || endDate == null) {
            System.out.println("Start and end dates cannot be empty");
            // throw excpt here?
            return new ArrayList<>();
        }

        if (endDate.isBefore(startDate)) {
            System.out.println("End date cannot be before start date");
            // excpt here?
            return new ArrayList<>();
        }

        if (topN <= 0) {
            System.out.println("Number of games must be greater than zero");
            // excpt here?
            return new ArrayList<>();
        }

        StringBuilder format = new StringBuilder("""
            SELECT g.game_id, g.game_title, g.genre, g.publisher, AVG(r.rating) AS average_rating, COUNT(r.review_id) AS review_count
            FROM games g
            JOIN reviews r ON g.game_id = r.game_id
            WHERE DATE(r.date_posted) BETWEEN ? AND ?
            AND g.archived = 0
            """);

        ArrayList<Object> parameters = new ArrayList<>();

        parameters.add(startDate.toString());
        parameters.add(endDate.toString());

        if (genre != null && !genre.isBlank()) {
            format.append(" AND g.genre LIKE ?");
            parameters.add("%" + genre.trim() + "%");
        }

        if (publisher != null && !publisher.isBlank()) {
            format.append(" AND g.publisher LIKE ?");
            parameters.add("%" + publisher.trim() + "%");
        }

        // group/sortby
        format.append("""
            \nGROUP BY g.game_id, g.game_title, g.genre, g.publisher
            ORDER BY average_rating DESC, review_count DESC, g.game_id ASC
            LIMIT ?
            """);
        // limit = how many will be shown

        parameters.add(topN);

        ArrayList<TopGameDetails> report = new ArrayList<>();

        try (Connection connection = connect()) {
            if (connection == null) {
                return new ArrayList<>();
            }
            PreparedStatement query = connection.prepareStatement(format.toString());

            for(int i = 0; i < parameters.size(); i++) {
                query.setObject(i + 1, parameters.get(i));
            }

            try (ResultSet res = query.executeQuery()) {
                while(res.next()) {
                    report.add(new TopGameDetails(
                            res.getInt("game_id"), 
                            res.getString("game_title"), 
                            res.getString("genre"), 
                            res.getString("publisher"), 
                            res.getDouble("average_rating"), 
                            res.getInt("review_count")
                        ));
                }
            }
        }
        catch (SQLException e)
        {
            System.out.println("Something has gone terribly wrong.");
            System.out.println(e.getMessage());
            e.printStackTrace();
        }

        return report;
    }
}
