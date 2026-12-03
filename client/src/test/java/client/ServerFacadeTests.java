package client;

import org.junit.jupiter.api.*;
import server.Server;
import dataaccess.DataAccessException;
import dataaccess.sql.SQLUserDAO;
import dataaccess.sql.SQLAuthDAO;
import dataaccess.sql.SQLGameDAO;



public class ServerFacadeTests {

    private static ServerFacade facade;
    private static Server server;

    @BeforeAll
    public static void init() {
        server = new Server();
        var port = server.run(0);
        facade = new ServerFacade(port);
        System.out.println("Started test HTTP server on " + port);
    }

    @BeforeEach
    public void clearDatabase() throws DataAccessException {
        new SQLAuthDAO().clear();
        new SQLGameDAO().clear();
        new SQLUserDAO().clear();
    }

    @AfterAll
    static void stopServer() {
        server.stop();
    }


    @Test
    public void sampleTest() {
        Assertions.assertTrue(true);
    }

    @Test
    public void registerSuccess() {
        RegisterResult result = facade.register(
                "player1",
                "password123",
                "player1@email.com"
        );
        Assertions.assertNotNull(result);
        Assertions.assertEquals("player1", result.username());
        Assertions.assertNotNull(result.authToken());
        Assertions.assertFalse(result.authToken().isBlank());
    }

    @Test
    public void registerDuplicateusername(){
        facade.register(
                "player1",
                "password123",
                "player1@email.com"
        );
        Assertions.assertThrows(RuntimeException.class, () -> {
            facade.register(
                    "player1",
                    "differentPassword",
                    "another@email.com"
            );
        });
    }

    @Test
    public void loginSuccess() {
        facade.register(
                "player1",
                "password123",
                "player1@email.com"
        );
        LoginResult result = facade.login(
                "player1",
                "password123"
        );

        Assertions.assertNotNull(result);
        Assertions.assertEquals("player1", result.username());
        Assertions.assertNotNull(result.authToken());
        Assertions.assertFalse(result.authToken().isBlank());
    }

    @Test
    public void loginIncorrectPassword() {
        facade.register(
                "player1",
                "password123",
                "player1@email.com"
        );

        RuntimeException exception = Assertions.assertThrows(
                RuntimeException.class,
                () -> facade.login("player1", "wrongPassword")
        );

        Assertions.assertEquals(
                "Incorrect username or password.",
                exception.getMessage()
        );
    }

    @Test
    public void logoutSuccess() {
        RegisterResult registered = facade.register(
                "player1",
                "password123",
                "player1@email.com"
        );

        String authToken = registered.authToken();

        facade.logout(authToken);

        Assertions.assertThrows(RuntimeException.class, () -> {
            facade.logout(authToken);
        });
    }

    @Test
    public void logoutInvalidToken() {
        RuntimeException exception = Assertions.assertThrows(
                RuntimeException.class,
                () -> facade.logout("invalid-token")
        );

        Assertions.assertEquals(
                "Invalid or expired session.",
                exception.getMessage()
        );
    }

    @Test
    public void createGameSuccess() {
        RegisterResult registered = facade.register(
                "player1",
                "password123",
                "player1@email.com"
        );

        CreateGameResult result = facade.createGame(
                registered.authToken(),
                "My Chess Game"
        );

        Assertions.assertNotNull(result);
        Assertions.assertTrue(result.gameID() > 0);
    }

    @Test
    public void createGameInvalidToken() {
        RuntimeException exception = Assertions.assertThrows(
                RuntimeException.class,
                () -> facade.createGame("invalid-token", "My Chess Game")
        );

        Assertions.assertEquals(
                "Invalid or expired session.",
                exception.getMessage()
        );
    }

    @Test
    public void listGamesSuccess() {
        RegisterResult registered = facade.register(
                "player1",
                "password123",
                "player1@email.com"
        );

        String token = registered.authToken();

        facade.createGame(token, "First Game");
        facade.createGame(token, "Second Game");

        ListGamesResult result = facade.listGames(token);

        Assertions.assertNotNull(result);
        Assertions.assertNotNull(result.games());
        Assertions.assertEquals(2, result.games().size());

        Assertions.assertTrue(result.games().stream()
                .anyMatch(game -> game.gameName().equals("First Game")));

        Assertions.assertTrue(result.games().stream()
                .anyMatch(game -> game.gameName().equals("Second Game")));
    }

    @Test
    public void listGamesInvalidToken() {
        RuntimeException exception = Assertions.assertThrows(
                RuntimeException.class,
                () -> facade.listGames("invalid-token")
        );

        Assertions.assertEquals(
                "Invalid or expired session.",
                exception.getMessage()
        );
    }

    @Test
    public void listGamesEmpty() {
        RegisterResult registered = facade.register(
                "player1",
                "password123",
                "player1@email.com"
        );

        ListGamesResult result = facade.listGames(registered.authToken());

        Assertions.assertNotNull(result);
        Assertions.assertNotNull(result.games());
        Assertions.assertTrue(result.games().isEmpty());
    }
}
