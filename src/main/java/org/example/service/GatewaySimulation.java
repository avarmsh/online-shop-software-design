package org.example.service;

import java.util.List;

/** Lets the terminal choose the next answer of a simulated payment gateway. */
public interface GatewaySimulation {

    /** The names of the answers that can be chosen, in the order they are shown. */
    List<String> scenarios();

    /** Chooses the next answer; an unknown name throws ValidationException and changes nothing. */
    void selectScenario(String name);
}