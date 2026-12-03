package client;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import com.google.gson.Gson;

public class ServerFacade {

    private final String serverUrl;
    private final HttpClient httpClient;

    public ServerFacade(int port) {
        serverUrl = "http://localhost:" + port;
        httpClient = HttpClient.newHttpClient();
    }

    public RegisterResult register(String username, String password, String email) {
        var requestbody = new RegisterRequest(username, password, email);
        String json = new Gson().toJson(requestbody);
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(serverUrl + "/user"))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(json))
                .build();
        try {
            HttpResponse<String> response = httpClient.send(
                    request,
                    HttpResponse.BodyHandlers.ofString()
            );
            if(response.statusCode() == 400) {
                throw new RuntimeException("Please provide a valid username, password, and email");
            }
            if(response.statusCode() == 403) {
                throw new RuntimeException("That username is already taken");
            }
            if(response.statusCode() != 200) {
                throw new RuntimeException("Registration failed. Please try again.");
            }
            return new Gson().fromJson(response.body(), RegisterResult.class);
        } catch (java.io.IOException | InterruptedException e) {
            throw new RuntimeException("Unable to communicate with the server" , e);
        }
    }

    public LoginResult login(String username, String password) {
        var requestBody = new LoginRequest(username, password);
        String json = new Gson().toJson(requestBody);
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(serverUrl + "/session"))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(json))
                .build();
        try {
            HttpResponse<String> response = httpClient.send(
                    request,
                    HttpResponse.BodyHandlers.ofString()
            );
            if(response.statusCode() == 400){
                throw new RuntimeException("Please provide a username and password.");
            }
            if(response.statusCode() == 401) {
                throw new RuntimeException("Incorrect username or password.");
            }
            if(response.statusCode() != 200) {
                throw new RuntimeException("Login failed. Please try again.");
            }
            return new Gson().fromJson(response.body(), LoginResult.class);

        } catch (java.io.IOException | InterruptedException e) {
            throw new RuntimeException("unable to communicate with the server", e);
        }
    }

    public void logout(String authToken) {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(serverUrl + "/session"))
                .header("Authorization", authToken)
                .DELETE()
                .build();
        try {
            HttpResponse<String> response = httpClient.send(
                    request,
                    HttpResponse.BodyHandlers.ofString()
            );
            if(response.statusCode() == 401) {
                throw new RuntimeException(("Invalid or expired session."));
            }
            if(response.statusCode() != 200) {
                throw new RuntimeException("Logout failed. Please try again.");
            }
        } catch (java.io.IOException | InterruptedException e) {
            throw new RuntimeException("Unable to communicate with the server", e);
        }
    }

    public CreateGameResult createGame(String authToken, String gameName) {
        var requestBody = new CreateGameRequest(gameName);
        String json = new Gson().toJson(requestBody);
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(serverUrl + "/game"))
                .header("Content-Type", "application/json")
                .header("Authorization", authToken)
                .POST(HttpRequest.BodyPublishers.ofString(json))
                .build();
        try {
            HttpResponse<String> response = httpClient.send(
                    request,
                    HttpResponse.BodyHandlers.ofString()
            );
            if (response.statusCode() == 400) {
                throw new RuntimeException("Please provide a valid game name.");
            }

            if (response.statusCode() == 401) {
                throw new RuntimeException("Invalid or expired session.");
            }

            if (response.statusCode() != 200) {
                throw new RuntimeException("Failed to create game. Please try again.");
            }
            return new Gson().fromJson(response.body(), CreateGameResult.class);
        } catch(java.io.IOException | InterruptedException e) {
            throw new RuntimeException("Unable to communicate with the server", e);
        }
    }

    public ListGamesResult listGames(String authToken) {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(serverUrl + "/game"))
                .header("Authorization", authToken)
                .GET()
                .build();
        try {
            HttpResponse<String> response = httpClient.send(
                    request,
                    HttpResponse.BodyHandlers.ofString()
            );
            if (response.statusCode() == 401) {
                throw new RuntimeException("Invalid or expired session.");
            }

            if (response.statusCode() != 200) {
                throw new RuntimeException("Failed to retrieve games. Please try again.");
            }
            return new Gson().fromJson(response.body(), ListGamesResult.class);
        } catch (java.io.IOException | InterruptedException e) {
            throw new RuntimeException("Unable to communicate with the server", e);
        }
    }

    public void joinGame(String authToken, int gameID, String playerColor) {
        var requestBody = new JoinGameRequest(playerColor, gameID);
        String json = new Gson().toJson(requestBody);
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(serverUrl + "/game"))
                .header("Content-Type", "application/json")
                .header("Authorization", authToken)
                .PUT(HttpRequest.BodyPublishers.ofString(json))
                .build();
        try {
            HttpResponse<String> response = httpClient.send(
                    request,
                    HttpResponse.BodyHandlers.ofString()
            );
            if (response.statusCode() == 400) {
                throw new RuntimeException("Invalid game or player color.");
            }

            if (response.statusCode() == 401) {
                throw new RuntimeException("Invalid or expired session.");
            }

            if (response.statusCode() == 403) {
                throw new RuntimeException("That player position is already taken.");
            }

            if (response.statusCode() != 200) {
                throw new RuntimeException("Failed to join game. Please try again.");
            }

        } catch (java.io.IOException | InterruptedException e) {
            throw new RuntimeException("Unable to communicate with the server", e);
        }
    }
}