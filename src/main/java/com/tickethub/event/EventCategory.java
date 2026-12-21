package com.tickethub.event;

public enum EventCategory {

    CONCERT("Concert"),
    SPORT("Sport"),
    CONFERENCE("Conference"),
    THEATRE("Theatre");

    private final String label;
    EventCategory(String label ) {
        this.label = label;
    }

    public String label() {
        return label;
    }
}
