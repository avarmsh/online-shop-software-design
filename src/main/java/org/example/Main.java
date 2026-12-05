package org.example;

import org.example.cli.CliApplication;
import org.example.cli.ConsoleIO;
import org.example.cli.ServiceBundle;

/** Entry point: builds the services (AppFactory), loads sample data and runs the program. */
public final class Main {

    private Main() {
    }

    public static void main(String[] args) {
        ServiceBundle services = AppFactory.createServices(true);
        ConsoleIO io = new ConsoleIO(System.in, System.out);
        io.println("Sample accounts: " + SampleData.ADMIN_ID_HINT + " / Admin12345 (admin), "
                + SampleData.CUSTOMER_ID_HINT + " / Customer123 (customer)");
        new CliApplication(io, services).run();
    }
}