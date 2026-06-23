package ru.course.employmentbureau.controller;

import ru.course.employmentbureau.model.ActivityType;
import ru.course.employmentbureau.model.User;
import ru.course.employmentbureau.service.ActivityTypeResult;
import ru.course.employmentbureau.service.ActivityTypeService;

import java.util.List;

public class ActivityTypeController {
    private final ActivityTypeService activityTypeService;

    public ActivityTypeController(User currentUser) {
        activityTypeService = new ActivityTypeService(currentUser);
    }

    public List<ActivityType> findAll() {
        return activityTypeService.findAll();
    }

    public ActivityTypeResult create(String activityName) {
        return activityTypeService.create(activityName);
    }

    public ActivityTypeResult update(ActivityType activityType, String activityName) {
        return activityTypeService.update(activityType, activityName);
    }

    public ActivityTypeResult delete(ActivityType activityType) {
        return activityTypeService.delete(activityType);
    }
}
