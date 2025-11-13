package com.ipl.auction.exception;

/**
 * NEW CLASS (Custom Exception)
 * A specific exception to be thrown when a team's budget is too low.
 */
public class InsufficientFundsException extends AuctionException {

    public InsufficientFundsException(String message) {
        super(message);
    }
}