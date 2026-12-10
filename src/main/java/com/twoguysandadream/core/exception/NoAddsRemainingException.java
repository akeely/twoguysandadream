package com.twoguysandadream.core.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(code = HttpStatus.BAD_REQUEST)
public class NoAddsRemainingException extends BidException {

    public NoAddsRemainingException(String teamName) {
        super("Team " + teamName + " does not have any adds available.");
    }
}
