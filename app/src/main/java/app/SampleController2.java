package app;

import app.view.CreateReviewPopup;
import app.view.CreateGamePopup;
import app.view.WelcomeScreen;
import app.view.MainFrame;
import app.view.HomeScreen;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class SampleController2 {
    private WelcomeScreen welcomeScreen;
    private HomeScreen homeScreen;
    private MainFrame gui;
    private app.view.MainWindow MainWindow;
    private CreateGamePopup newGamePopup= new CreateGamePopup(gui, true); 
    private CreateReviewPopup newReviewPopup = new CreateReviewPopup(gui, true);
    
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
        
        MainWindow.addGameRecord("Streetfighter", "Capcom", "Jan 9", 4.5f);
        MainWindow.addUserRecord("JustinWongg", "Oct 9");
        MainWindow.addProfileReviewRecord("Streetfighter", "Super cool", "Jan 10", 4.5f);
        MainWindow.addRecordRecord("Streetfighter", "Capcom", "Jan 9", 4.5f);
        for(int i = 0; i < 12; i++){
            MainWindow.addGameRecord("Streetfighter", "Capcom", "Jan 9", 4.5f);
            MainWindow.addUserRecord("JustinWongg", "Oct 9");
            MainWindow.addProfileReviewRecord("Streetfighter", "Super cool", "Jan 10", 4.5f);
            MainWindow.addRecordRecord("Streetfighter", "Capcom", "Jan 9", 4.5f);
        }
    }

    class MainFrameListener implements ActionListener{
        public void actionPerformed(ActionEvent e){
            switch (e.getActionCommand()) {
                case "LOGIN":
                    System.out.println("Logged in\nUsername: " + MainWindow.getUsername() + "\nPassword: " + MainWindow.getPassword());
                    MainWindow.changeWindowScreen("home");
                    break;
                case "SIGNUP":
                    System.out.println("Signed up\nUsername: " + MainWindow.getUsername() + "\nPassword: " + MainWindow.getPassword());
                    MainWindow.changeWindowScreen("home");
                    break;
                case "search":
                    String searchFilter = MainWindow.getSearchFilter();
                    switch (searchFilter){
                        case "in Games":
                            System.out.println("Searching for \"" + MainWindow.getSearchField() + "\" " + searchFilter);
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
                    break;
                case "UserResultsFilterChanged":
                    System.out.println(MainWindow.getUserRecordFilter());
                    break;
                case "records":
                    System.out.println("Records");
                    MainWindow.changePanelScreen("recordResults");
                    break;
                case "profile":
                    System.out.println("Profile");
                    MainWindow.changePanelScreen("profile");
                    break;
                case "Streetfighter":
                    System.out.println("Opened Streetfighter");
                    MainWindow.changePanelScreen("game");
                    MainWindow.setGameText("Streetfighter", "Capcom", "Jan 9", "Cool", "Fighting", 4.5f);
                    break;
                case "JustinWongg":
                    System.out.println("Opened JustinWongg");
                    MainWindow.changePanelScreen("profile");
                    MainWindow.setProfileText("JustinWongg", "Jan 20, 2020");
                    break;
                    
                case "archive":
                    System.out.println("Archive/unarchive game.");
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
                case "submitGame":
                    System.out.println("Submitted Game.");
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
                    break;
                    
                // delete account
                case "Delete Account":
                    System.out.println("Delete account.");
                    System.exit(0);
                    
                default:
                    break;
            }
        }
    }
}
