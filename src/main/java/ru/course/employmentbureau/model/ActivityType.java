package ru.course.employmentbureau.model;

public class ActivityType {
    private int idActivityType;
    private String activityName;

    public ActivityType() {
    }

    public ActivityType(int idActivityType, String activityName) {
        this.idActivityType = idActivityType;
        this.activityName = activityName;
    }

    public int getIdActivityType() {
        return idActivityType;
    }

    public void setIdActivityType(int idActivityType) {
        this.idActivityType = idActivityType;
    }

    public String getActivityName() {
        return activityName;
    }

    public void setActivityName(String activityName) {
        this.activityName = activityName;
    }
}
