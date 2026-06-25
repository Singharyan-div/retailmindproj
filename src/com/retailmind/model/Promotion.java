package com.retailmind.model;

public class Promotion {
    private String name;
    private int startHour;
    private int endHour;
    private double expectedProfit;

    public Promotion(String name, int startHour, int endHour, double expectedProfit) {
        this.name = name;
        this.startHour = startHour;
        this.endHour = endHour;
        this.expectedProfit = expectedProfit;
    }

    public String getName() { return name; }
    public int getStartHour() { return startHour; }
    public int getEndHour() { return endHour; }
    public double getExpectedProfit() { return expectedProfit; }

    @Override
    public String toString() {
        return String.format("Promotion['%s', Time=%d:00-%d:00, ExpectedProfit=$%.2f]",
                name, startHour, endHour, expectedProfit);
    }
}
