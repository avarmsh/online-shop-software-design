package org.example.cli;

/** The main menu of the program; it sends the user to the other CLI classes. */
public class CliApplication {

    private final ConsoleIO io;
    private final SessionContext context = new SessionContext();
    private final AuthCli authCli;
    private final CatalogCli catalogCli;
    private final AccountCli accountCli;
    private final ShoppingCli shoppingCli;
    private final AdminCli adminCli;

    public CliApplication(ConsoleIO io, ServiceBundle services) {
        this.io = io;
        this.authCli = new AuthCli(io, services, context);
        this.catalogCli = new CatalogCli(io, services, context);
        this.accountCli = new AccountCli(io, services, context);
        this.shoppingCli = new ShoppingCli(io, services, context);
        this.adminCli = new AdminCli(io, services, context);
    }

    public void run() {
        io.println("Welcome to the Online Shop!");
        try {
            boolean keepRunning = true;
            while (keepRunning) {
                Menu menu = context.isLoggedIn() ? loggedInMenu() : guestMenu();
                keepRunning = menu.showAndRun(io);
            }
        } catch (InputEndedException e) {
            io.blankLine();
        }
        io.println("Goodbye!");
    }

    private Menu guestMenu() {
        return addCatalogEntries(new Menu("Main menu (guest)", "Exit"))
                .add("Register", authCli::register)
                .add("Login", authCli::login)
                .add("Forgot password", authCli::recoverPassword);
    }

    private Menu loggedInMenu() {
        Menu menu = addCatalogEntries(new Menu("Main menu - " + context.displayName(), "Exit"));
        menu.add("My profile", accountCli::showProfile)
                .add("Edit profile", accountCli::editProfile);
        if (context.isCustomer()) {
            menu.add("My addresses", accountCli::manageAddresses)
                    .add("My cart", shoppingCli::manageCart)
                    .add("Checkout", shoppingCli::checkout)
                    .add("My orders", shoppingCli::manageOrders)
                    .add("Write a review", shoppingCli::writeReview);
        }
        if (context.isAdmin()) {
            menu.add("Admin page", adminCli::openAdminPage);
        }
        return menu.add("Logout", authCli::logout);
    }

    private Menu addCatalogEntries(Menu menu) {
        return menu.add("Browse products", catalogCli::browseProducts)
                .add("Search products", catalogCli::searchProducts)
                .add("Filter and sort products", catalogCli::filterAndSort)
                .add("Browse categories", catalogCli::browseCategories);
    }
}
