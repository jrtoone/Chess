package ui;

import client.ServerFacade;
import client.State;
import java.util.Scanner;

public class ChessClient {

    private final ServerFacade facade;
    private final Scanner scanner;
    private State state;
    private String authToken;
    private String username;

    public ChessClient(ServerFacade facade) {
        this.facade = facade;
        this.scanner = new Scanner(System.in);
        this.state = State.SIGNED_OUT;
    }
    public void run() {
        System.out.println("Welcome to Chess! Type 'help' to get started.");

        while (state != State.QUIT) {
            System.out.print("[" + state + "] >>> ");

            String input = scanner.nextLine().trim();

            if (state == State.SIGNED_OUT) {
                handlePreLogin(input);
            } else if (state == State.SIGNED_IN) {
                handlePostLogin(input);
            }
        }

        System.out.println("Thanks for playing Chess!");
    }

    private void handlePreLogin(String input) {
        switch (input.toLowerCase()) {
            case "quit":
                state = State.QUIT;
                break;
            case "help":
                System.out.println("Available commands:");
                System.out.println("  help     - Display this menu");
                System.out.println("  register - Create a new account");
                System.out.println("  login    - Sign into your account");
                System.out.println("  quit     - Exit Chess");
                break;
            case "register":
                register();
                break;
            case "login":
                login();
                break;
            default:
                System.out.println("Unknown command. Type 'help' for options.");
        }
    }

    private void register() {
        try{
            System.out.print("Username: ");
            String username = scanner.nextLine().trim();

            System.out.print("Password: ");
            String password = scanner.nextLine();

            System.out.print("Email: ");
            String email = scanner.nextLine().trim();

            var result = facade.register(username, password, email);
            this.authToken = result.authToken();
            this.username = result.username();
            this.state = State.SIGNED_IN;
            System.out.println("Successfully registered as " + result.username());
        } catch (RuntimeException e) {
            System.out.println("Registration failed: " + e.getMessage());
        }
    }

    private void login() {
        System.out.print("Username: ");
        String username = scanner.nextLine().trim();

        System.out.print("Password: ");
        String password = scanner.nextLine();

        try {
            var result = facade.login(username, password);

            this.authToken = result.authToken();
            this.username = result.username();
            this.state = State.SIGNED_IN;

            System.out.println("Successfully logged in as " + result.username());
        } catch (RuntimeException e) {
            System.out.println("Login failed: " + e.getMessage());
        }
    }

    private void logout() {
        try {
            facade.logout(authToken);

            authToken = null;
            username = null;
            state = State.SIGNED_OUT;

            System.out.println("Successfully logged out.");
        } catch (RuntimeException e) {
            System.out.println("Logout failed: " + e.getMessage());
        }
    }

    private void handlePostLogin(String input) {
        switch (input.toLowerCase()) {
            case "help":
                System.out.println("Available commands:");
                System.out.println("  help        - Display this menu");
                System.out.println("  create      - Create a chess game");
                System.out.println("  list        - List available games");
                System.out.println("  play        - Join a chess game");
                System.out.println("  observe     - Observe a chess game");
                System.out.println("  logout      - Sign out of your account");
                System.out.println("  quit        - Exit Chess");
                break;
            case "quit":
                state = State.QUIT;
                break;
            case "logout":
                logout();
                break;
            default:
                System.out.println("Unknown command. Type 'help' for options.");
        }
    }
}