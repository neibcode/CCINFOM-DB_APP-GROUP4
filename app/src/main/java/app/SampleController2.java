package app;

import app.database.ReviewDB;
import app.view.CreateReviewPopup;
import app.view.CreateGamePopup;
import app.view.DatePopUp;
import app.view.WelcomeScreen;
import app.view.MainFrame;
import app.view.HomeScreen;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import app.model.*;
import app.controller.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import app.model.*;
import app.controller.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import app.database.ReportDB;

public class SampleController2 {
    private WelcomeScreen welcomeScreen;
    private HomeScreen homeScreen;
    private MainFrame gui;
    private app.view.MainWindow MainWindow;
    private CreateGamePopup newGamePopup= new CreateGamePopup(gui, true); 
    private CreateReviewPopup newReviewPopup = new CreateReviewPopup(gui, true);
    private GameController gameController;
    private ReviewController reviewController;
    private ReportController reportController;
    private UserController userController;
    private User currentUser;
    private DatePopUp newDatePopUp = new DatePopUp(gui, true);

    private Game selectedGame;
    private User selectedProfile;   //this isnt the current Logged In User, this is for the results
    private User currentLoggedInUser;

    public static void main(String[] args){
        new SampleController2();
    }
        
    public SampleController2(){
        /*
        welcomeScreen = new WelcomeScreen();
        welcomeScreen.addWelcomeListener(new WelcomeScreenListener());
        homeScreen = new HomeScreen();
        homeScreen.addHomeScreenListener(new HomeScreenListener());
        gui = new MainFrame(welcomeScreen, homeScreen);

        gui.showWelcomeScreen();
        */
        
        MainWindow = new app.view.MainWindow();
        MainWindow.setVisible(true);
        MainWindow.addActionListener(new MainFrameListener());
        newGamePopup.addActionListener(new MainFrameListener());
        newReviewPopup.addActionListener(new MainFrameListener());
        newDatePopUp.addActionListener(new MainFrameListener());

        gameController = new GameController();
        reviewController = new ReviewController();
        reportController = new ReportController();
        userController = new UserController();

        currentUser = new User("Default");
        /*
        MainWindow.addGameRecord("Streetfighter", "Capcom", "Jan 9", 4.5f);
        MainWindow.addUserRecord("JustinWongg", "Oct 9");
        MainWindow.addProfileReviewRecord("Streetfighter", "Super cool", "Jan 10", 4.5f);
        MainWindow.addRecordRecord("Streetfighter", "Capcom", "Jan 9", 4.5f);
        for(int i = 0; i < 12; i++){
            MainWindow.addGameRecord("Streetfighter", "Capcom", "Jan 9", 4.5f);
            MainWindow.addUserRecord("JustinWongg", "Oct 9");
            MainWindow.addProfileReviewRecord("Streetfighter", "Super cool", "Jan 10", 4.5f);
            MainWindow.addRecordRecord("Streetfighter", "Capcom", "Jan 9", 4.5f);
        */
    }

    class MainFrameListener implements ActionListener{
        public void actionPerformed(ActionEvent e){
            String[] parts = e.getActionCommand().split(":", 2);
            String action = parts[0];

            switch (action) {
                case "LOGIN":
                    System.out.println(MainWindow.getPassword());
                    User loggedInUser = userController.login(MainWindow.getUsername(), MainWindow.getPassword());

                    if (loggedInUser == null) {
                        System.out.println("Invalid username/password");
                    }
                    else {
                        currentUser = loggedInUser;
                        System.out.println("Logged in\nUsername: " + MainWindow.getUsername() + "\nPassword: " + MainWindow.getPassword());
                        MainWindow.changeWindowScreen("home");
                    }

                    break;
                case "SIGNUP":
                    boolean success = userController.registerUser(MainWindow.getUsername(), MainWindow.getPassword());
                    if (success) {
                        System.out.println("Signed up\nUsername: " + MainWindow.getUsername() + "\nPassword: " + MainWindow.getPassword());
                    }
                    else {
                        System.out.println("Invalid username!");
                    }
                    break;
                case "search":
                    String searchFilter = MainWindow.getSearchFilter();
                    switch (searchFilter){
                        case "in Games":
                            System.out.println("Searching for \"" + MainWindow.getSearchField() + "\" " + searchFilter);
                            showGameResults();
                            MainWindow.changePanelScreen("gameResults");
                           break;
                        case "in Users":
                            System.out.println("Searching for \"" + MainWindow.getSearchField() + "\" " + searchFilter);
                            MainWindow.changePanelScreen("userResults");
                            break;
                        default:
                            break;
                    }
                    break;
                case "GameResultsFilterChanged":
                    System.out.println(MainWindow.getGameRecordFilter());
                    showGameResults();
                    break;
                case "UserResultsFilterChanged":
                    System.out.println(MainWindow.getUserRecordFilter());
                    break;
                case "records":
                    System.out.println("Reports");
                    newDatePopUp.resetInput();
                    newDatePopUp.setVisible(true);
                    break;
                case "submitDate":
                    MainWindow.changePanelScreen("recordResults");
                    ArrayList<ReportDB.TopGameDetails> reportGames = reportController.getTopGamesReport(LocalDate.parse(newDatePopUp.getStartDate()),LocalDate.parse(newDatePopUp.getEndDate()), 10, "", "");
                    System.out.println("Size: " + reportGames.size());
                    for(ReportDB.TopGameDetails topGame: reportGames){
                        MainWindow.addRecordRecord(topGame.getGameTitle(), topGame.getPublisher(), gameController.getGameById(topGame.getGameId()).getReleaseDate().toString(), (float)topGame.getAverageRating(), topGame.getGameId());
                    }
                case "cancelDate":
                    newDatePopUp.setVisible(false);
                    newDatePopUp.resetInput();
                    break;
                case "profile":
                    System.out.println("Profile");
                    MainWindow.changePanelScreen("profile");
                    MainWindow.setProfileText(currentUser.getUsername(), currentUser.getDateJoined().toString());

                    ArrayList<Review> reviews = reviewController.getReviewsByUserId(currentUser.getUserId());

                    for (Review review : reviews)
                    {
                        Game gameDetail = gameController.getGameById(review.getGameId());
                        MainWindow.addProfileReviewRecord(gameDetail.getGameTitle(), gameDetail.getPublisher(), review.getDatePosted().toString(), (float) review.getRating());
                    }
                    break;

                case "archive":
                    gameController.archiveGame(selectedGame.getGameId());
                    System.out.println("Archive/unarchive game.");
                    break;

                //Opening each record
                case "game":
                    if (parts.length > 1) {
                        MainWindow.clearReviewRecords();
                        MainWindow.changePanelScreen("game");
                        selectedGame = gameController.getGameById(Integer.parseInt(parts[1]));
                        MainWindow.setGameText(selectedGame.getGameTitle(), selectedGame.getPublisher(), selectedGame.getReleaseDate().toString(), selectedGame.getDescription(), selectedGame.getGenre(), (float)reviewController.getAverageRating(selectedGame.getGameId()));

                        ArrayList<Review> gameReviews = reviewController.getReviewsByGameId(selectedGame.getGameId());
                        for(Review review: gameReviews){
                            MainWindow.addGameReviewRecord(userController.getUserById(review.getUserId()).getUsername(), review.getReviewText(), review.getDatePosted().toString(), (float)review.getRating());
                        }
                    }
                    break;

                case "user":
                    if (parts.length > 1) {
                        MainWindow.clearUserResults();
                        MainWindow.changePanelScreen("profile");
                        selectedProfile = userController.getUserById((Integer.parseInt(parts[1])));
                        if(selectedProfile.getAccountStatus().equals("Deleted")){   //CHECK whatever accountStatus val is
                            MainWindow.setProfileText("Deleted", selectedProfile.getDateJoined().toString());
                        }else{
                            MainWindow.setProfileText(selectedProfile.getUsername(), selectedProfile.getDateJoined().toString());
                        }

                        ArrayList<Review> profileReviews = reviewController.getReviewsByUserId(selectedProfile.getUserId());
                        for(Review review: profileReviews){
                            MainWindow.addProfileReviewRecord(gameController.getGameById(review.getGameId()).getGameTitle(), review.getReviewText(),review.getDatePosted().toString(), (float)review.getRating());
                        }
                    }
                    break;
                    
                // Create game popup events
                case "addGame":
                    System.out.println("Open Create Game popup.");
                    newGamePopup.setVisible(true);
                    break;
                case "cancelGame":
                    System.out.println("Cancel adding game.");
                    newGamePopup.resetInput();
                    newGamePopup.setVisible(false);
                    break;
                case "submitGame":  //Adds newGame to the DB
                    System.out.println("Submitted Game.");
                    Game newGame = new Game(newGamePopup.getGameTitle(), newGamePopup.getDescription(), newGamePopup.getGenre(), newGamePopup.getPublisher(), LocalDate.parse(newGamePopup.getDate()), false);
                    System.out.println(gameController.addGame(newGame));
                    newGamePopup.setVisible(false);
                    newGamePopup.resetInput();
                    break;
                
                // Create review popup events
                case "addReview":
                    System.out.println("Open Create Review popup.");
                    newReviewPopup.setVisible(true);
                    break;
                case "cancelReview":
                    System.out.println("Cancel adding review.");
                    newReviewPopup.resetInput();
                    newReviewPopup.setVisible(false);
                    break;
                case "submitReview":    
                    System.out.println("Submitted review.");
                    reviewController.addReview(currentLoggedInUser, selectedGame.getGameId(), Double.parseDouble(newReviewPopup.getRating()), newReviewPopup.getReview());
                    MainWindow.addGameReviewRecord(currentLoggedInUser.getUsername(), newReviewPopup.getReview(), LocalDate.now().toString(), Float.parseFloat(newReviewPopup.getRating()));
                    newReviewPopup.setVisible(false);
                    newReviewPopup.resetInput();
                    break;
                    
                // delete account
                case "Delete Account":
                    userController.deleteUser(currentUser.getUserId());
                    System.out.println("Delete account.");
                    System.exit(0);
                    
                default:
                    break;
            }


        }

        private void showGameResults(){
                ArrayList<Game> gameResponses;
                switch (MainWindow.getGameRecordFilter()){
                    case "Title" -> {
                        MainWindow.clearGameResults();
                        gameResponses = gameController.filterGames(MainWindow.getSearchField(), null, null, null, null);
                        for(Game game: gameResponses){
                            MainWindow.addGameRecord(game.getGameTitle(), game.getReleaseDate().toString(), game.getPublisher(), (float) reviewController.getAverageRating(game.getGameId()));
                        }
                    }
                    case "Publisher" -> {
                        MainWindow.clearGameResults();
                        gameResponses = gameController.filterGames(null, null, MainWindow.getSearchField(), null, null);
                        for(Game game: gameResponses){
                            MainWindow.addGameRecord(game.getGameTitle(), game.getReleaseDate().toString(), game.getPublisher(), (float) reviewController.getAverageRating(game.getGameId()), game.getGameId());
                        }
                    }
                    case "Rating Desc" -> {
                        MainWindow.clearGameResults();
                        gameResponses = gameController.filterGames(MainWindow.getSearchField(), null, null, null, null);

                        // Sort gameResponses directly from highest rating to lowest
                        gameResponses.sort(
                            Comparator.comparingDouble((Game game) -> reviewController.getAverageRating(game.getGameId()))
                                      .reversed()
                        );

                        for (Game game : gameResponses) {
                            MainWindow.addGameRecord(
                                game.getGameTitle(),
                                game.getReleaseDate().toString(),
                                game.getPublisher(),
                                (float) reviewController.getAverageRating(game.getGameId()),
                                game.getGameId()
                            );
                        }
                    }

                    case "Date Desc" -> {
                        MainWindow.clearGameResults();
                        gameResponses = gameController.filterGames(MainWindow.getSearchField(), null, null, null, null);

                        gameResponses.sort(Comparator.comparing(Game::getReleaseDate).reversed());

                        for (Game game : gameResponses) {
                            MainWindow.addGameRecord(game.getGameTitle(), game.getReleaseDate().toString(),game.getPublisher(), (float) reviewController.getAverageRating(game.getGameId()), game.getGameId());
                        }
                    }

                    case "Date Asc" -> {
                        MainWindow.clearGameResults();
                        gameResponses = gameController.filterGames(MainWindow.getSearchField(), null, null, null, null);

                        gameResponses.sort(Comparator.comparing(Game::getReleaseDate));

                        for (Game game : gameResponses) {
                            MainWindow.addGameRecord(game.getGameTitle(), game.getReleaseDate().toString(),game.getPublisher(), (float) reviewController.getAverageRating(game.getGameId()), game.getGameId());
                        }
                    }

                    case "Rating Asc" -> {
                        MainWindow.clearGameResults();
                        gameResponses = gameController.filterGames(MainWindow.getSearchField(), null, null, null, null);

                        // Sort gameResponses directly from highest rating to lowest
                        gameResponses.sort(
                            Comparator.comparingDouble((Game game) -> reviewController.getAverageRating(game.getGameId()))
                        );

                        for (Game game : gameResponses) {
                            MainWindow.addGameRecord(game.getGameTitle(), game.getReleaseDate().toString(),game.getPublisher(), (float) reviewController.getAverageRating(game.getGameId()), game.getGameId());
                        }
                    }

                    case "Genre" -> {
                        MainWindow.clearGameResults();
                        gameResponses = gameController.filterGames(null, MainWindow.getSearchField(), null, null, null);
                        for(Game game: gameResponses){
                            MainWindow.addGameRecord(game.getGameTitle(), game.getReleaseDate().toString(), game.getPublisher(), (float) reviewController.getAverageRating(game.getGameId()), game.getGameId());
                        }
                    }
                    case "Archived" -> {
                        MainWindow.clearGameResults();
                        gameResponses = gameController.filterGames(MainWindow.getSearchField(), null, null, null, true);
                        for(Game game: gameResponses){
                            MainWindow.addGameRecord(game.getGameTitle(), game.getReleaseDate().toString(), game.getPublisher(), (float) reviewController.getAverageRating(game.getGameId()), game.getGameId());
                        }
                    }
                }
            }

        /*
        GameReviews - GameResultsFilterChanged
        None
        Date Desc
        Date Asc
        Rating Desc
        Rating Asc
        private void showGameReviewResults(){
                ArrayList<Game> gameResponses;
                switch (MainWindow.getGameRecordFilter()){
                    case "None" -> {
                        MainWindow.clearGameResults();
                        gameResponses = gameController.filterGames(MainWindow.getSearchField(), null, null, null, null);
                        for(Game game: gameResponses){
                            MainWindow.addGameRecord(game.getGameTitle(), game.getReleaseDate().toString(), game.getPublisher(), (float) reviewController.getAverageRating(game.getGameId()), game.getGameId());
                        }
                    }
                    case "Publisher" -> {
                        MainWindow.clearGameResults();
                        gameResponses = gameController.filterGames(null, null, MainWindow.getSearchField(), null, null);
                        for(Game game: gameResponses){
                            MainWindow.addGameRecord(game.getGameTitle(), game.getReleaseDate().toString(), game.getPublisher(), (float) reviewController.getAverageRating(game.getGameId()), game.getGameId());
                        }
                    }
                    case "Rating Desc" -> {
                        MainWindow.clearGameResults();
                        gameResponses = gameController.filterGames(MainWindow.getSearchField(), null, null, null, null);

                        // Sort gameResponses directly from highest rating to lowest
                        gameResponses.sort(
                            Comparator.comparingDouble((Game game) -> reviewController.getAverageRating(game.getGameId()))
                                      .reversed()
                        );

                        for (Game game : gameResponses) {
                            MainWindow.addGameRecord(
                                game.getGameTitle(),
                                game.getReleaseDate().toString(),
                                game.getPublisher(),
                                (float) reviewController.getAverageRating(game.getGameId()),
                                game.getGameId()
                            );
                        }
                    }

                    case "Date Desc" -> {
                        MainWindow.clearGameResults();
                        gameResponses = gameController.filterGames(MainWindow.getSearchField(), null, null, null, null);

                        gameResponses.sort(Comparator.comparing(Game::getReleaseDate).reversed());

                        for (Game game : gameResponses) {
                            MainWindow.addGameRecord(game.getGameTitle(), game.getReleaseDate().toString(),game.getPublisher(), (float) reviewController.getAverageRating(game.getGameId()), game.getGameId());
                        }
                    }

                    case "Date Asc" -> {
                        MainWindow.clearGameResults();
                        gameResponses = gameController.filterGames(MainWindow.getSearchField(), null, null, null, null);

                        gameResponses.sort(Comparator.comparing(Game::getReleaseDate));

                        for (Game game : gameResponses) {
                            MainWindow.addGameRecord(game.getGameTitle(), game.getReleaseDate().toString(),game.getPublisher(), (float) reviewController.getAverageRating(game.getGameId()), game.getGameId());
                        }
                    }

                    case "Rating Asc" -> {
                        MainWindow.clearGameResults();
                        gameResponses = gameController.filterGames(MainWindow.getSearchField(), null, null, null, null);

                        // Sort gameResponses directly from highest rating to lowest
                        gameResponses.sort(
                            Comparator.comparingDouble((Game game) -> reviewController.getAverageRating(game.getGameId()))
                        );

                        for (Game game : gameResponses) {
                            MainWindow.addGameRecord(game.getGameTitle(), game.getReleaseDate().toString(),game.getPublisher(), (float) reviewController.getAverageRating(game.getGameId()), game.getGameId());
                        }
                    }

                    case "Genre" -> {
                        MainWindow.clearGameResults();
                        gameResponses = gameController.filterGames(null, MainWindow.getSearchField(), null, null, null);
                        for(Game game: gameResponses){
                            MainWindow.addGameRecord(game.getGameTitle(), game.getReleaseDate().toString(), game.getPublisher(), (float) reviewController.getAverageRating(game.getGameId()), game.getGameId());
                        }
                    }
                    case "Archived" -> {
                        MainWindow.clearGameResults();
                        gameResponses = gameController.filterGames(MainWindow.getSearchField(), null, null, null, true);
                        for(Game game: gameResponses){
                            MainWindow.addGameRecord(game.getGameTitle(), game.getReleaseDate().toString(), game.getPublisher(), (float) reviewController.getAverageRating(game.getGameId()), game.getGameId());
                        }
                    }
                }
            }

        */
    }
}
