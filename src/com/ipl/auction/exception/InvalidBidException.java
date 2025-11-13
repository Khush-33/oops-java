package com.ipl.auction.exception;

/**
 * NEW CLASS (Custom Exception)
 * A specific exception for when a bid is invalid (e.g., too low).
 */
public class InvalidBidException extends AuctionException {
    
    public InvalidBidException(String message) {
        super(message);
    }
}