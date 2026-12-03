package app;

import app.controller.GameController;
import app.controller.ReportController;
import app.controller.ReviewController;
import app.controller.UserController;
import app.database.ReportDB;
import app.database.ReviewDB;
import app.model.Game;
import app.model.Review;
import app.model.User;
import app.view.CreateGamePopup;
import app.view.CreateReviewPopup;
import app.view.DatePopUp;
import app.view.MainWindow;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

public class SampleController2 {

    private final MainWindow mainWindow;
    private final CreateGamePopup newGamePopup;
    private final CreateReviewPopup newReviewPopup;
    private final DatePopUp newDatePopUp;

    private final GameController gameController = new GameController();
    private final ReviewController reviewController = new ReviewController();
    private final ReportController reportController = new ReportController();
    private final UserController userController = new UserController();

    private User currentUser;
    private Game selectedGame;
    private User selectedProfile;

    public static void main(String[] args) {
        SwingUtilities.invokeLater(SampleController2::new);
    }

    public SampleController2() {
        mainWindow = new MainWindow();

        newGamePopup = new CreateGamePopup(mainWindow, true);
        newReviewPopup = new CreateReviewPopup(mainWindow, true);
        newDatePopUp = new DatePopUp(mainWindow, true);

        MainFrameListener listener = new MainFrameListener();

        mainWindow.addActionListener(listener);
        newGamePopup.addActionListener(listener);
        newReviewPopup.addActionListener(listener);
        newDatePopUp.addActionListener(listener);

        mainWindow.setVisible(true);
    }

    class MainFrameListener implements ActionListener {

        @Override
        public void actionPerformed(ActionEvent e) {

            String[] parts = e.getActionCommand().split(":", 2);
            String action = parts[0];

            switch (action) {

                case "LOGIN": {
                    User user = userController.login(
                        mainWindow.getUsername(),
                        mainWindow.getPassword()
                    );

                    if (user == null) {
                        JOptionPane.showMessageDialog(
                            mainWindow, "Invalid username or password.");
                    } else {
                        currentUser = user;
                        selectedProfile = user;

                        mainWindow.changeWindowScreen("home");
                        showGameResults();
                        mainWindow.changePanelScreen("gameResults");
                    }
                    break;
                }

                case "SIGNUP": {
                    boolean success = userController.registerUser(
                        mainWindow.getUsername(),
                        mainWindow.getPassword()
                    );

                    JOptionPane.showMessageDialog(
                        mainWindow,
                        success
                            ? "Registration successful. You can now log in."
                            : "Registration failed. Check the username and password."
                    );
                    break;
                }

                case "search":
                    if ("in Games".equals(mainWindow.getSearchFilter())) {
                        showGameResults();
                        mainWindow.changePanelScreen("gameResults");
                    } else if ("in Users".equals(mainWindow.getSearchFilter())) {
                        showUserResults();
                        mainWindow.changePanelScreen("userResults");
                    }
                    break;

                case "GameResultsFilterChanged":
                    showGameResults();
                    break;

                case "UserResultsFilterChanged":
                    showUserResults();
                    break;

                case "GameReviewsFilterChanged":
                    showGameReviewResults();
                    break;

                case "ProfileReviewsFilterChanged":
                    showProfileReviewResults();
                    break;

                case "records": {
                    newDatePopUp.setFilterOptions(
                        gameController.getUniqueGenres(),
                        gameController.getUniquePublishers()
                    );

                    newDatePopUp.resetInput();
                    newDatePopUp.setVisible(true);
                    break;
                }
                
                case "submitDate": {
                    try {
                        LocalDate start = LocalDate.parse(
                            newDatePopUp.getStartDate().trim());

                        LocalDate end = LocalDate.parse(
                            newDatePopUp.getEndDate().trim());

                        if (end.isBefore(start)) {
                            JOptionPane.showMessageDialog(
                                mainWindow,
                                "End date cannot be before start date."
                            );
                            break;
                        }

                        int topN = newDatePopUp.getTopN();

                        if (topN <= 0) {
                            JOptionPane.showMessageDialog(
                                mainWindow,
                                "Top N must be greater than zero."
                            );
                            break;
                        }

                        String genre = newDatePopUp.getGenre();
                        String publisher = newDatePopUp.getPublisher();

                        ArrayList<ReportDB.TopGameDetails> reportGames =
                            reportController.getTopGamesReport(
                                start, end, topN, genre, publisher
                            );

                        mainWindow.clearRecordResults();

                        for (ReportDB.TopGameDetails top : reportGames) {
                            Game game = gameController.getGameById(
                                top.getGameId());

                            if (game == null) {
                                continue;
                            }

                            mainWindow.addRecordRecord(
                                top.getGameTitle(),
                                top.getPublisher(),
                                game.getReleaseDate().toString(),
                                (float) top.getAverageRating(),
                                top.getGameId()
                            );
                        }

                        mainWindow.changePanelScreen("recordResults");

                        newDatePopUp.setVisible(false);
                        newDatePopUp.resetInput();

                        if (reportGames.isEmpty()) {
                            JOptionPane.showMessageDialog(
                                mainWindow,
                                "No games found for that date range."
                            );
                        }

                    } catch (DateTimeParseException ex) {
                        JOptionPane.showMessageDialog(
                            mainWindow, "Enter dates as YYYY-MM-DD.");
                    } catch (NumberFormatException ex) {
                        JOptionPane.showMessageDialog(
                            mainWindow,
                            "Top N must be a valid whole number."
                        );
                    }
                    break;
                }

                case "cancelDate":
                    newDatePopUp.setVisible(false);
                    newDatePopUp.resetInput();
                    break;

                case "profile":
                    selectedProfile = currentUser;
                    //mainWindow.setProfileButtonVisiblity(false);
                    showProfile();
                    break;

                case "archive": {
                    if (selectedGame == null || selectedGame.isArchived()) {
                        break;
                    }

                    int answer = JOptionPane.showConfirmDialog(
                        mainWindow,
                        "Archive this game?",
                        "Confirm",
                        JOptionPane.YES_NO_OPTION
                    );

                    if (answer == JOptionPane.YES_OPTION) {
                        if (gameController.archiveGame(selectedGame.getGameId())) {
                            selectedGame = gameController.getGameById(
                                selectedGame.getGameId());

                            showGameResults();
                            mainWindow.changePanelScreen("gameResults");
                        } else {
                            JOptionPane.showMessageDialog(
                                mainWindow, "Could not archive the game.");
                        }
                    }
                    break;
                }

                case "game": {
                    if (parts.length < 2) {
                        break;
                    }

                    try {
                        selectedGame = gameController.getGameById(
                            Integer.parseInt(parts[1]));

                        if (selectedGame == null) {
                            JOptionPane.showMessageDialog(
                                mainWindow, "Game not found.");
                            break;
                        }

                        showGameDetails();

                    } catch (NumberFormatException ex) {
                        JOptionPane.showMessageDialog(
                            mainWindow, "Invalid game ID.");
                    }
                    break;
                }

                case "user": {
                    if (parts.length < 2) {
                        break;
                    }

                    try {
                        selectedProfile = userController.getUserById(
                            Integer.parseInt(parts[1]));
                        
                        //mainWindow.setProfileButtonVisiblity(false);
                        showProfile();

                    } catch (NumberFormatException ex) {
                        JOptionPane.showMessageDialog(
                            mainWindow, "Invalid user ID.");
                    }
                    break;
                }

                case "addGame":
                    newGamePopup.changeActionCommand("submitGame");
                    newGamePopup.resetInput();
                    newGamePopup.setVisible(true);
                    break;

                case "updateGame":
                    if (selectedGame == null || selectedGame.isArchived()) {
                        break;
                    }

                    newGamePopup.changeActionCommand("submitUpdateGame");
                    newGamePopup.setGameFields(selectedGame);
                    newGamePopup.setVisible(true);
                    break;

                case "cancelGame":
                    newGamePopup.resetInput();
                    newGamePopup.setVisible(false);
                    System.out.println("Cancel Clicked");
                    break;

                case "submitGame": {
                    System.out.println("Submit Called");
                    try {
                        Game game = new Game(
                            newGamePopup.getGameTitle(),
                            newGamePopup.getDescription(),
                            newGamePopup.getGenre(),
                            newGamePopup.getPublisher(),
                            LocalDate.parse(newGamePopup.getDate().trim()),
                            false
                        );

                        if (gameController.addGame(game)) {
                            newGamePopup.setVisible(false);
                            newGamePopup.resetInput();

                            showGameResults();
                            mainWindow.changePanelScreen("gameResults");
                        } else {
                            JOptionPane.showMessageDialog(
                                mainWindow,
                                "Could not add game. Check required fields."
                            );
                        }

                    } catch (DateTimeParseException ex) {
                        JOptionPane.showMessageDialog(
                            mainWindow,
                            "Enter the release date as YYYY-MM-DD."
                        );
                    }
                    break;
                }
                    
                case "submitUpdateGame": {
                    if (selectedGame == null || selectedGame.isArchived()) {
                        break;
                    }
                    try {
                        Game updatedGame = new Game(
                            selectedGame.getGameId(),
                            newGamePopup.getGameTitle(),
                            newGamePopup.getDescription(),
                            newGamePopup.getGenre(),
                            newGamePopup.getPublisher(),
                            LocalDate.parse(newGamePopup.getDate().trim()),
                            selectedGame.isArchived()
                        );

                        if (gameController.updateGame(updatedGame)) {
                            selectedGame = gameController.getGameById(
                                updatedGame.getGameId()
                            );
                            newGamePopup.setVisible(false);
                            newGamePopup.resetInput();

                            showGameResults();
                            mainWindow.changePanelScreen("gameResults");

                            JOptionPane.showMessageDialog(
                                mainWindow, "Game updated successfully."
                            );
                        } else {
                            JOptionPane.showMessageDialog(
                                mainWindow, "Could not update game."
                            );
                        }

                    } catch (DateTimeParseException ex) {
                        JOptionPane.showMessageDialog(
                            mainWindow, "Enter the release date as YYYY-MM-DD."
                        );
                    }

                    break;
                }
                
                case "addReview":
                    if (currentUser != null &&
                        selectedGame != null &&
                        !selectedGame.isArchived()) {
                        newReviewPopup.setVisible(true);
                    }
                    break;

                case "cancelReview":
                    newReviewPopup.resetInput();
                    newReviewPopup.setVisible(false);
                    break;

                case "submitReview": {
                    if (currentUser == null || selectedGame == null) {
                        break;
                    }

                    try {
                        double rating = Double.parseDouble(
                            newReviewPopup.getRating().trim());

                        boolean success = reviewController.addReview(
                            currentUser,
                            selectedGame.getGameId(),
                            rating,
                            newReviewPopup.getReview()
                        );

                        if (success) {
                            newReviewPopup.setVisible(false);
                            newReviewPopup.resetInput();

                            showGameDetails();
                        } else {
                            JOptionPane.showMessageDialog(
                                mainWindow,
                                "Review not saved. Check the rating or whether you already reviewed the game."
                            );
                        }

                    } catch (NumberFormatException ex) {
                        JOptionPane.showMessageDialog(
                            mainWindow,
                            "Rating must be a number between 1 and 5."
                        );
                    }
                    break;
                }

                case "Delete Account": {
                    if (currentUser == null ||
                        selectedProfile == null ||
                        selectedProfile.getUserId() != currentUser.getUserId()) {
                        break;
                    }

                    int answer = JOptionPane.showConfirmDialog(
                        mainWindow,
                        "Delete your account?",
                        "Confirm",
                        JOptionPane.YES_NO_OPTION
                    );

                    if (answer == JOptionPane.YES_OPTION) {
                        if (userController.deleteUser(currentUser.getUserId())) {
                            currentUser = null;
                            selectedProfile = null;
                            selectedGame = null;

                            mainWindow.changeWindowScreen("logIn");
                        } else {
                            JOptionPane.showMessageDialog(
                                mainWindow, "Could not delete account.");
                        }
                    }
                    break;
                }

                case "changePassword": {
                    // only allow the user to change their own password
                    if (currentUser == null || selectedProfile == null ||
                        currentUser.getUserId() != selectedProfile.getUserId() ||
                        !"Active".equals(currentUser.getAccountStatus())) {
                        break;
                    }

                    javax.swing.JPasswordField currentField =
                        new javax.swing.JPasswordField(18);

                    javax.swing.JPasswordField newField =
                        new javax.swing.JPasswordField(18);

                    javax.swing.JPanel panel = new javax.swing.JPanel(
                        new java.awt.GridLayout(0, 1, 0, 5)
                    );

                    panel.add(new javax.swing.JLabel("Current password:"));
                    panel.add(currentField);
                    panel.add(new javax.swing.JLabel("New password:"));
                    panel.add(newField);

                    int choice = JOptionPane.showConfirmDialog(
                        mainWindow,
                        panel,
                        "Change Password",
                        JOptionPane.OK_CANCEL_OPTION,
                        JOptionPane.PLAIN_MESSAGE
                    );

                    if (choice == JOptionPane.OK_OPTION) {
                        char[] currentPassword = currentField.getPassword();
                        char[] newPassword = newField.getPassword();

                        try {
                            boolean success = userController.updatePassword(
                                currentUser.getUserId(),
                                new String(currentPassword),
                                new String(newPassword)
                            );

                            JOptionPane.showMessageDialog(
                                mainWindow,
                                success
                                    ? "Password updated successfully."
                                    : "Password change failed. Check your current password."
                            );

                        } finally {
                            java.util.Arrays.fill(currentPassword, '\0');
                            java.util.Arrays.fill(newPassword, '\0');
                        }
                    }

                    break;
                }
                
                default:
                    break;
            }
        }

        // Display games based on search and selected filter
        private void showGameResults() {
            String filter = mainWindow.getGameRecordFilter();
            String search = mainWindow.getSearchField();

            ArrayList<Game> games;

            switch (filter) {
                case "Publisher":
                    games = gameController.filterGames(
                        null, null, search, null, false);
                    break;

                case "Genre":
                    games = gameController.filterGames(
                        null, search, null, null, false);
                    break;

                case "Archived":
                    games = gameController.filterGames(
                        search, null, null, null, true);
                    break;

                default:
                    games = gameController.filterGames(
                        search, null, null, null, false);
                    break;
            }

            // Retrieve each average only once
            HashMap<Integer, Double> averages = new HashMap<>();

            for (Game game : games) {
                averages.put(
                    game.getGameId(),
                    reviewController.getAverageRating(game.getGameId())
                );
            }

            // Sort the retrieved games
            switch (filter) {
                case "Date Desc":
                    games.sort(
                        Comparator.comparing(Game::getReleaseDate).reversed());
                    break;

                case "Date Asc":
                    games.sort(Comparator.comparing(Game::getReleaseDate));
                    break;

                case "Rating Desc":
                    games.sort(
                        Comparator.comparingDouble(
                            (Game g) -> averages.get(g.getGameId())
                        ).reversed()
                    );
                    break;

                case "Rating Asc":
                    games.sort(
                        Comparator.comparingDouble(
                            (Game g) -> averages.get(g.getGameId())
                        )
                    );
                    break;

                default:
                    break;
            }

            mainWindow.clearGameResults();

            for (Game game : games) {
                mainWindow.addGameRecord(
                    game.getGameTitle(),
                    game.getPublisher(),
                    game.getReleaseDate().toString(),
                    averages.get(game.getGameId()).floatValue(),
                    game.getGameId()
                );
            }
        }

        // Display users and sort by date joined
        private void showUserResults() {
            ArrayList<User> users = userController.filterUsers(
                mainWindow.getSearchField());

            String filter = mainWindow.getUserRecordFilter();

            if ("Date Desc".equals(filter)) {
                users.sort(
                    Comparator.comparing(
                        User::getDateJoined,
                        Comparator.nullsLast(Comparator.naturalOrder())
                    ).reversed()
                );
            } else if ("Date Asc".equals(filter)) {
                users.sort(
                    Comparator.comparing(
                        User::getDateJoined,
                        Comparator.nullsLast(Comparator.naturalOrder())
                    )
                );
            }

            mainWindow.clearUserResults();

            for (User user : users) {
                String date = user.getDateJoined() == null
                    ? "Unknown"
                    : user.getDateJoined().toString();

                mainWindow.addUserRecord(
                    user.getUsername(),
                    date,
                    user.getUserId()
                );
            }
        }

        // Display selected game's details
        private void showGameDetails() {
            if (selectedGame == null) {
                return;
            }

            mainWindow.setGameText(
                selectedGame.getGameTitle(),
                selectedGame.getPublisher(),
                selectedGame.getReleaseDate().toString(),
                selectedGame.getDescription(),
                selectedGame.getGenre(),
                (float) reviewController.getAverageRating(selectedGame.getGameId())
            );

            mainWindow.setGameActionsEnabled(!selectedGame.isArchived());

            showGameReviewResults();
            mainWindow.changePanelScreen("game");
        }

        // Display and sort reviews for the selected game
        private void showGameReviewResults() {
            if (selectedGame == null) {
                return;
            }

            ArrayList<ReviewDB.ReviewDetails> reviews =
                reviewController.getReviewDetailsByGameId(
                    selectedGame.getGameId());

            String filter = mainWindow.getGameReviewsFilter();

            switch (filter) {
                case "Date Desc":
                    reviews.sort(
                        Comparator.comparing(
                            (ReviewDB.ReviewDetails d) ->
                                d.getReview().getDatePosted()
                        ).reversed()
                    );
                    break;

                case "Date Asc":
                    reviews.sort(
                        Comparator.comparing(
                            d -> d.getReview().getDatePosted()
                        )
                    );
                    break;

                case "Rating Desc":
                    reviews.sort(
                        Comparator.comparingDouble(
                            (ReviewDB.ReviewDetails d) ->
                                d.getReview().getRating()
                        ).reversed()
                    );
                    break;

                case "Rating Asc":
                    reviews.sort(
                        Comparator.comparingDouble(
                            d -> d.getReview().getRating()
                        )
                    );
                    break;

                default:
                    break;
            }

            mainWindow.clearReviewRecords();

            for (ReviewDB.ReviewDetails d : reviews) {
                Review r = d.getReview();

                mainWindow.addGameReviewRecord(
                    d.getUsername(),
                    r.getReviewText(),
                    r.getDatePosted().toString(),
                    (float) r.getRating()
                );
            }
        }

        // Open the selected user's profile
        private void showProfile() {
            if (selectedProfile == null) {
                JOptionPane.showMessageDialog(
                    mainWindow, "User not found.");
                return;
            }

            String name = "Deleted".equals(selectedProfile.getAccountStatus())
                ? "Deleted"
                : selectedProfile.getUsername();

            String date = selectedProfile.getDateJoined() == null
                ? "Unknown"
                : selectedProfile.getDateJoined().toString();

            mainWindow.setProfileText(name, date);

            boolean ownActiveProfile =
                currentUser != null &&
                currentUser.getUserId() == selectedProfile.getUserId() &&
                "Active".equals(selectedProfile.getAccountStatus());

            mainWindow.setDeleteAccountVisible(ownActiveProfile);

            showProfileReviewResults();
            mainWindow.changePanelScreen("profile");
        }

        // Display and sort the selected user's review history
        private void showProfileReviewResults() {
            if (selectedProfile == null) {
                return;
            }

            ArrayList<ReviewDB.ReviewDetails> reviews =
                reviewController.getReviewDetailsByUserId(
                    selectedProfile.getUserId());

            String filter = mainWindow.getProfileReviewsFilter();

            if ("Date Desc".equals(filter)) {
                reviews.sort(
                    Comparator.comparing(
                        (ReviewDB.ReviewDetails d) ->
                            d.getReview().getDatePosted()
                    ).reversed()
                );
            } else if ("Date Asc".equals(filter)) {
                reviews.sort(
                    Comparator.comparing(
                        d -> d.getReview().getDatePosted()
                    )
                );
            }

            mainWindow.clearProfileReviewResults();

            for (ReviewDB.ReviewDetails d : reviews) {
                Review r = d.getReview();

                mainWindow.addProfileReviewRecord(
                    d.getGameTitle(),
                    r.getReviewText(),
                    r.getDatePosted().toString(),
                    (float) r.getRating()
                );
            }
        }
    }
}