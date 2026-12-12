package pl.edu.pwr.hyartsev.jp.client.service;

public class HydroClientException extends Exception {

    public HydroClientException(String message) {
        super(message);
    }

    public HydroClientException(String message, Throwable cause) {
        super(message, cause);
    }
}