package app.controller;

import app.database.ReviewDB;
import app.database.UserDB;
import app.database.GameDB;

import app.model.Review;
import app.model.User;
import app.model.Game;

import java.time.LocalDate;
import java.util.ArrayList;

public class ReviewController {

    private final ReviewDB reviewDB = new ReviewDB();
    private final UserDB userDB = new UserDB();
    private final GameDB gameDB = new GameDB();

    // submit a new review
    public boolean addReview(User loggedInUser, int gameId, double rating, String reviewText) {

        if (loggedInUser == null || loggedInUser.getUserId() <= 0) {
            System.out.println("You must be logged in to submit a review.");
            return false;
        }

        // check if the user exists and is active
        User user = userDB.getUserById(loggedInUser.getUserId());

        if (user == null || !user.getAccountStatus().equals("Active")) {
            System.out.println("User account is not active.");
            return false;
        }

        // check if the game exists
        Game game = gameDB.getGameById(gameId);

        if (game == null) {
            System.out.println("Game does not exist.");
            return false;
        }

        // prevent reviews on archived games
        if (game.isArchived()) {
            System.out.println("Cannot review an archived game.");
            return false;
        }

        // validate rating
        if (!Double.isFinite(rating) || rating < 1 || rating > 5) {
            System.out.println("Rating must be between 1 and 5.");
            return false;
        }

        // validate review text
        if (reviewText == null || reviewText.isBlank()) {
            System.out.println("Review text cannot be empty.");
            return false;
        }

        // prevent duplicate reviews
        if (reviewDB.reviewExists(user.getUserId(), gameId)) {
            System.out.println("You have already reviewed this game.");
            return false;
        }

        // create the review using the authenticated userID
        Review review = new Review(user.getUserId(), gameId, rating, reviewText.trim());

        return reviewDB.addReview(review);
    }

    // retrieve a review using its ID
    public Review getReviewById(int reviewId) {
        if (reviewId <= 0) {
            System.out.println("Invalid review ID.");
            return null;
        }

        return reviewDB.getReviewById(reviewId);
    }

    // retrieve reviews for a specific gameID
    public ArrayList<Review> getReviewsByGameId(int gameId) {
        if (gameId <= 0) {
            System.out.println("Invalid game ID.");
            return new ArrayList<>();
        }

        return reviewDB.getReviewsByGameId(gameId);
    }

    // retrieve reviews written by a specific user
    public ArrayList<Review> getReviewsByUserId(int userId) {
        if (userId <= 0) {
            System.out.println("Invalid user ID.");
            return new ArrayList<>();
        }

        return reviewDB.getReviewsByUserId(userId);
    }

    // retrieve all reviews
    public ArrayList<Review> getAllReviews() {
        return reviewDB.getAllReviews();
    }

    // Filter and sort reviews
    public ArrayList<Review> filterReviews(String gameTitle, String reviewer, Double rating, LocalDate datePosted, String sortBy, boolean ascending) {
        if (!validateFilters(rating, sortBy)) {
            return new ArrayList<>();
        }

        return reviewDB.filterReviews(gameTitle, reviewer, rating, datePosted, sortBy, ascending);
    }

    // retrieve a review with its username and game title
    public ReviewDB.ReviewDetails getReviewDetailsById(int reviewId) {
        if (reviewId <= 0) {
            System.out.println("Invalid review ID.");
            return null;
        }

        return reviewDB.getReviewDetailsById(reviewId);
    }

    // retrieve all reviews with usernames and game titles
    public ArrayList<ReviewDB.ReviewDetails> getAllReviewDetails() {
        return reviewDB.getAllReviewDetails();
    }

    // Filter and sort reviews with usernames and game titles
    public ArrayList<ReviewDB.ReviewDetails> filterReviewDetails(String gameTitle, String reviewer, Double rating, LocalDate datePosted, String sortBy, boolean ascending) {
        if (!validateFilters(rating, sortBy)) {
            return new ArrayList<>();
        }

        return reviewDB.filterReviewDetails(gameTitle, reviewer, rating, datePosted, sortBy, ascending);
    }

    // Validate the review filter parameters
    private boolean validateFilters(Double rating, String sortBy) {
        if (rating != null &&
                (!Double.isFinite(rating) || rating < 1 || rating > 5)) {
            System.out.println("Rating must be between 1 and 5.");
            return false;
        }

        if (sortBy != null &&
                !sortBy.equals("rating") &&
                !sortBy.equals("date_posted")) {
            System.out.println("Sort by rating or date_posted only.");
            return false;
        }

        return true;
    }

    // EXTRA FUNCTIONS FOR FRONT-END DETAILS
    // Get the average rating of a game
    public double getAverageRating(int gameId) {
        if (gameId <= 0) {
            throw new IllegalArgumentException("Invalid game ID.");
        }

        return reviewDB.getAverageRating(gameId);
    }

    // Get the total number of reviews of a game
    public int getReviewCount(int gameId) {
        if (gameId <= 0) {
            throw new IllegalArgumentException("Invalid game ID.");
        }

        return reviewDB.getReviewCount(gameId);
    }

    // Get all reviews for a specific game with usernames
    public ArrayList<ReviewDB.ReviewDetails> getReviewDetailsByGameId(int gameId) {
        if (gameId <= 0) {
            throw new IllegalArgumentException("Invalid game ID.");
        }

        return reviewDB.getReviewDetailsByGameId(gameId);
    }

    // Get all reviews written by a specific user with game titles
    public ArrayList<ReviewDB.ReviewDetails> getReviewDetailsByUserId(int userId) {
        if (userId <= 0) {
            throw new IllegalArgumentException("Invalid user ID.");
        }

        return reviewDB.getReviewDetailsByUserId(userId);
    }
}