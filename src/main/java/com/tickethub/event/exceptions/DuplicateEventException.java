package com.tickethub.event.exceptions;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

import java.time.LocalDateTime;

@ResponseStatus(HttpStatus.CONFLICT)
public class DuplicateEventException extends RuntimeException {

    public DuplicateEventException(String title, LocalDateTime startsAt) {
        super("An event named '" + title + "' already exists at " + startsAt);
    }

}
