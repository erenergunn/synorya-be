package com.synorya.event;

import com.synorya.model.Issue;
import com.synorya.model.User;
import com.synorya.model.ActivityType;
import org.springframework.context.ApplicationEvent;

public class IssueActivityEvent extends ApplicationEvent {
    private final Issue issue;
    private final User actor;
    private final ActivityType activityType;
    private final String oldValue;
    private final String newValue;
    private final String details;

    public IssueActivityEvent(Object source, Issue issue, User actor, ActivityType activityType,
                             String oldValue, String newValue, String details) {
        super(source);
        this.issue = issue;
        this.actor = actor;
        this.activityType = activityType;
        this.oldValue = oldValue;
        this.newValue = newValue;
        this.details = details;
    }

    public Issue getIssue() {
        return issue;
    }

    public User getActor() {
        return actor;
    }

    public ActivityType getActivityType() {
        return activityType;
    }

    public String getOldValue() {
        return oldValue;
    }

    public String getNewValue() {
        return newValue;
    }

    public String getDetails() {
        return details;
    }
}
