package com.example.demo.core.exception;

import lombok.Getter;
import org.springframework.context.ApplicationEvent;

@Getter
public class AppExceptionEvent extends ApplicationEvent {

    private final Exception exception;

    public AppExceptionEvent(Exception exception) {
        super(exception.getMessage());
        this.exception = exception;
    }
}
