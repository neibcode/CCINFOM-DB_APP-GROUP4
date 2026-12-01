package app.controller;

import app.database.ReportDB;
import app.database.ReportDB.TopGameDetails;

import java.time.LocalDate;
import java.util.ArrayList;

public class ReportController {
    private final ReportDB reportDB = new ReportDB();

    // Generate the Top Games Report
    public ArrayList<TopGameDetails> getTopGamesReport(LocalDate startDate, LocalDate endDate, int topN, String genre, String publisher) {
        if (!validateReport(startDate, endDate, topN)) {
            return new ArrayList<>();
        }

        return reportDB.getTopGamesReport(
                startDate, endDate, topN, genre, publisher);
    }

    // Validate the report parameters
    private boolean validateReport(LocalDate startDate, LocalDate endDate, int topN) {
        if (startDate == null || endDate == null) {
            System.out.println("Start and end dates are required.");
            return false;
        }

        if (endDate.isBefore(startDate)) {
            System.out.println("End date cannot be before start date.");
            return false;
        }

        if (topN <= 0) {
            System.out.println("Number of games must be greater than zero.");
            return false;
        }

        return true;
    }
}