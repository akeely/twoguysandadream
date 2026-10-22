package com.twoguysandadream.core.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

/**
 * The auction changed (e.g. another bid was accepted) while this bid was being processed.
 */
@ResponseStatus(code = HttpStatus.CONFLICT)
public class BidConflictException extends BidException {

    public BidConflictException(long playerId) {
        super("Bid failed for player " + playerId + ". The auction changed while the bid was processed. Please try "
            + "again.");
    }
}
