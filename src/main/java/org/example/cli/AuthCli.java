package org.example.cli;

import java.util.List;
import org.example.model.entity.Session;
import org.example.model.entity.User;

/** Pages for register, login, logout and password recovery. */
public class AuthCli {

    private final ConsoleIO io;
    private final ServiceBundle services;
    private final SessionContext context;

    public AuthCli(ConsoleIO io, ServiceBundle services, SessionContext context) {
        this.io = io;
        this.services = services;
        this.context = context;
    }

    public void register() {
        String fullName = io.prompt("Full name");
        String email = io.prompt("Email (leave empty to skip)");
        String phone = io.prompt("Mobile number (leave empty to skip)");
        String password = io.prompt("Password (at least 8 characters)");
        services.users().registerCustomer(fullName, email, phone, password);
        io.println("Your account was created. You can log in now.");
    }

    public void login() {
        String identifier = io.prompt("Email or mobile number");
        String password = io.prompt("Password");
        Session session = services.auth().login(identifier, password);
        User user = services.access().requireLoggedIn(session.getId());
        context.start(session.getId(), user.getFullName(), user.getRole());
        io.println("Welcome, " + user.getFullName() + "!");
    }

    public void logout() {
        services.auth().logout(context.sessionId());
        context.clear();
        io.println("You are logged out.");
    }

    public void recoverPassword() {
        String identifier = io.prompt("Email or mobile number of your account");
        services.passwordReset().requestPasswordReset(identifier);
        List<String> messages = services.messageLog().sentMessages();
        io.println("A reset link was sent (simulated): " + messages.get(messages.size() - 1));
        String token = io.prompt("Enter the token from the link");
        String newPassword = io.prompt("New password (at least 8 characters)");
        services.passwordReset().resetPassword(token, newPassword);
        io.println("Your password was changed. You can log in now.");
    }
}