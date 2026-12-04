package org.example.cli;

import java.util.ArrayList;
import java.util.List;
import org.example.model.exception.DomainException;

/** A reusable numbered menu; domain errors of an action are shown as messages. */
public class Menu {

    private record Entry(String label, Runnable action) {
    }

    private final String title;
    private final String exitLabel;
    private final List<Entry> entries = new ArrayList<>();

    public Menu(String title, String exitLabel) {
        this.title = title;
        this.exitLabel = exitLabel;
    }

    public Menu add(String label, Runnable action) {
        entries.add(new Entry(label, action));
        return this;
    }

    /** Shows the menu once and runs the chosen action; returns false when the user exits. */
    public boolean showAndRun(ConsoleIO io) {
        io.blankLine();
        io.println("== " + title + " ==");
        for (int i = 0; i < entries.size(); i++) {
            io.println((i + 1) + ". " + entries.get(i).label());
        }
        io.println("0. " + exitLabel);
        int choice = io.promptInt("Your choice");
        if (choice == 0) {
            return false;
        }
        if (choice < 0 || choice > entries.size()) {
            io.error("Invalid choice.");
            return true;
        }
        try {
            entries.get(choice - 1).action().run();
        } catch (DomainException e) {
            io.error(e.getMessage());
        }
        return true;
    }

    public void runLoop(ConsoleIO io) {
        while (showAndRun(io)) {
            // keep showing the menu until the user exits
        }
    }
}
