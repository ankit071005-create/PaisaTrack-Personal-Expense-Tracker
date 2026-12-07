package com.paisatrack.model;

/**
 * Application preferences persisted to CSV.
 */
public class AppSettings {

    private String userName;
    private String currencySymbol;
    private double monthlySavingsGoal;

    public AppSettings() {
        this.userName = "Student User";
        this.currencySymbol = "₹";
        this.monthlySavingsGoal = 5000.0;
    }

    public AppSettings(String userName, String currencySymbol, double monthlySavingsGoal) {
        this.userName = (userName == null || userName.isBlank()) ? "Student User" : userName.trim();
        this.currencySymbol = (currencySymbol == null || currencySymbol.isBlank()) ? "₹" : currencySymbol.trim();
        this.monthlySavingsGoal = Math.max(0.0, monthlySavingsGoal);
    }

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = (userName == null || userName.isBlank()) ? "Student User" : userName.trim();
    }

    public String getCurrencySymbol() {
        return currencySymbol;
    }

    public void setCurrencySymbol(String currencySymbol) {
        this.currencySymbol = (currencySymbol == null || currencySymbol.isBlank()) ? "₹" : currencySymbol.trim();
    }

    public double getMonthlySavingsGoal() {
        return monthlySavingsGoal;
    }

    public void setMonthlySavingsGoal(double monthlySavingsGoal) {
        this.monthlySavingsGoal = Math.max(0.0, monthlySavingsGoal);
    }
}
