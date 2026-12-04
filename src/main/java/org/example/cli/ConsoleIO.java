package org.example.cli;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.PrintStream;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Optional;
import java.util.function.Function;
import org.example.model.exception.ValidationException;

/** Reads input and prints output of the terminal. */
public class ConsoleIO {

    private final BufferedReader in;
    private final PrintStream out;

    public ConsoleIO(InputStream input, PrintStream output) {
        this.in = new BufferedReader(new InputStreamReader(input, StandardCharsets.UTF_8));
        this.out = output;
    }

    public void println(String text) {
        out.println(text);
    }

    public void blankLine() {
        out.println();
    }

    public void error(String message) {
        out.println("Error: " + message);
    }

    public String prompt(String label) {
        out.print(label + ": ");
        out.flush();
        return readLine().trim();
    }

    public String promptWithDefault(String label, String current) {
        String shown = current == null || current.isEmpty() ? label : label + " [" + current + "]";
        String text = prompt(shown);
        return text.isEmpty() ? current : text;
    }

    public int promptInt(String label) {
        while (true) {
            try {
                return parseWholeNumber(prompt(label));
            } catch (ValidationException e) {
                error(e.getMessage());
            }
        }
    }

    public int promptIntWithDefault(String label, int current) {
        while (true) {
            try {
                return parseWholeNumber(promptWithDefault(label, String.valueOf(current)));
            } catch (ValidationException e) {
                error(e.getMessage());
            }
        }
    }

    public int parseWholeNumber(String text) {
        try {
            return Integer.parseInt(text.trim());
        } catch (NumberFormatException e) {
            throw new ValidationException("'" + text + "' is not a whole number");
        }
    }

    public boolean confirm(String question) {
        String answer = prompt(question + " (y/n)").toLowerCase();
        return answer.equals("y") || answer.equals("yes");
    }

    /** Shows a numbered list; 0 cancels. */
    public <T> Optional<T> choose(String title, List<T> items, Function<T, String> label) {
        println(title);
        if (items.isEmpty()) {
            println("(nothing to choose)");
            return Optional.empty();
        }
        for (int i = 0; i < items.size(); i++) {
            println((i + 1) + ". " + label.apply(items.get(i)));
        }
        println("0. Cancel");
        while (true) {
            int number = promptInt("Choose");
            if (number == 0) {
                return Optional.empty();
            }
            if (number >= 1 && number <= items.size()) {
                return Optional.of(items.get(number - 1));
            }
            error("Please choose a number between 0 and " + items.size());
        }
    }

    private String readLine() {
        try {
            String line = in.readLine();
            if (line == null) {
                throw new InputEndedException();
            }
            return line;
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
