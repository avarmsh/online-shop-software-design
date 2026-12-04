package org.example.cli;

/** The terminal input has ended (used for a clean exit). */
public class InputEndedException extends RuntimeException {

    public InputEndedException() {
        super("Input ended");
    }
}
