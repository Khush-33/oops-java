package com.ipl.auction.exception;

/**
 * NEW CLASS (Custom Exception)
 * A base exception for all custom, checked exceptions in this application.
 */
public class AuctionException extends Exception {
    
    public AuctionException(String message) {
        super(message);
    }
    
    public AuctionException(String message, Throwable cause) {
        super(message, cause);
    }
}