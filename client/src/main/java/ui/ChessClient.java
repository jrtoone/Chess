package ui;

import client.ServerFacade;
import client.State;
import java.util.Scanner;
import model.GameData;
import java.util.ArrayList;
import java.util.List;
import chess.ChessGame;

public class ChessClient {

    private final ServerFacade facade;
    private final Scanner scanner;
    private State state;
    private String authToken;
    private String username;
    private List<GameData> displayedGames = new ArrayList<>();

    public ChessClient(ServerFacade facade) {
        this.facade = facade;
        this.scanner = new Scanner(System.in);
        this.state = State.SIGNED_OUT;
    }

    public void run() {
        System.out.println("Welcome to Chess! Type 'help' to get started.");

        while (state != State.QUIT) {
            System.out.print("[" + state + "] >>> ");

            if (!scanner.hasNextLine()) {
                state = State.QUIT;
                break;
            }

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
            displayedGames.clear();

            System.out.println("Successfully logged out.");
        } catch (RuntimeException e) {
            System.out.println("Logout failed: " + e.getMessage());
        }
    }

    private void createGame() {
        System.out.print("Game name: ");
        String gameName = scanner.nextLine().trim();

        try {
            facade.createGame(authToken, gameName);
            System.out.println("Successfully created game: " + gameName);
            displayedGames.clear();
        } catch (RuntimeException e) {
            System.out.println("Failed to create game: " + e.getMessage());
        }
    }

    private void listGames() {
        try {
            var result = facade.listGames(authToken);
            displayedGames = new ArrayList<>(result.games());
            if (result.games().isEmpty()) {
                System.out.println("No games available.");
                return;
            }

            int number = 1;

            for (var game : displayedGames) {
                String white = game.whiteUsername() == null
                        ? "Available" : game.whiteUsername();

                String black = game.blackUsername() == null
                        ? "Available" : game.blackUsername();

                System.out.printf(
                        "%d. %s | White: %s | Black: %s%n",
                        number, game.gameName(), white, black
                );

                number++;
            }
        } catch (RuntimeException e) {
            System.out.println("Failed to list games: " + e.getMessage());
        }
    }

    private GameData selectGame() {
        if (displayedGames.isEmpty()) {
            System.out.println("No games listed. Use 'list' first.");
            return null;
        }

        System.out.print("Game number: ");
        String input = scanner.nextLine().trim();

        try {
            int number = Integer.parseInt(input);

            if (number < 1 || number > displayedGames.size()) {
                System.out.println("Invalid game number.");
                return null;
            }

            return displayedGames.get(number - 1);

        } catch (NumberFormatException e) {
            System.out.println("Please enter a valid number.");
            return null;
        }
    }

    private void playGame() {
        GameData game = selectGame();

        if (game == null) {
            return;
        }

        System.out.print("Choose a color (WHITE/BLACK): ");
        String color = scanner.nextLine().trim().toUpperCase();

        if (!color.equals("WHITE") && !color.equals("BLACK")) {
            System.out.println("Invalid color. Please choose WHITE or BLACK.");
            return;
        }

        try {
            facade.joinGame(authToken, game.gameID(), color);
            System.out.println("Successfully joined " + game.gameName()
                    + " as " + color + "!");
            ChessGame chessGame = new ChessGame();
            ChessBoardRenderer renderer = new ChessBoardRenderer();

            renderer.drawBoard(
                    chessGame.getBoard(),
                    color.equals("WHITE")
            );
        } catch (RuntimeException e) {
            System.out.println("Failed to join game: " + e.getMessage());
        }
    }

    private void observeGame() {
        GameData game = selectGame();

        if (game == null) {
            return;
        }

        System.out.println("Observing game: " + game.gameName());
        ChessBoardRenderer renderer = new ChessBoardRenderer();

        ChessGame chessGame = new ChessGame();

        renderer.drawBoard(
                chessGame.getBoard(),
                true
        );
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
            case "create":
                createGame();
                break;
            case "list":
                listGames();
                break;
            case "play":
                playGame();
                break;
            case "observe":
                observeGame();
                break;
            default:
                System.out.println("Unknown command. Type 'help' for options.");
        }
    }
}