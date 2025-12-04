package com.exemple.trello;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

public class TrelloClient {

    private final String apiKey;
    private final String token;

    public TrelloClient(String apiKey, String token) {
        this.apiKey = apiKey;
        this.token = token;
    }

    public String createBoard(String boardName) throws IOException {
        String encodedName = URLEncoder.encode(boardName, StandardCharsets.UTF_8);
        String url = String.format(
                "https://api.trello.com/1/boards/?name=%s&key=%s&token=%s",
                encodedName, apiKey, token
        );
        String response = sendRequest("POST", url, null);
        System.out.println(boardName + "Adında board oluşturuldu.");
        return response;
    }

    public String getBoardLists(String boardId) throws IOException {
        String url = String.format(
                "https://api.trello.com/1/boards/%s/lists?key=%s&token=%s",
                boardId, apiKey, token
        );
        return sendRequest("GET", url, null);
    }

    public String createCard(String listId, String cardName) throws IOException {
        String encodedCardName = URLEncoder.encode(cardName, StandardCharsets.UTF_8);
        String url = String.format(
                "https://api.trello.com/1/cards?name=%s&idList=%s&key=%s&token=%s",
                encodedCardName, listId, apiKey, token
        );
        System.out.println(cardName + "Kartı oluşturuldu.");
        return sendRequest("POST", url, null);
    }

    public String deleteCard(String cardId) throws IOException {
        String url = String.format(
                "https://api.trello.com/1/cards/%s?key=%s&token=%s",
                cardId, apiKey, token
        );
        System.out.println(cardId + "Kartı silindi.");
        return sendRequest("DELETE", url, null);
    }

    public String getFirstListId(String boardId) throws IOException {
        String listsResponse = getBoardLists(boardId);
        return listsResponse.split("\"id\":\"")[1].split("\"")[0];
    }

    public String updateCard(String cardId, String newName) throws IOException {
        String encodedName = URLEncoder.encode(newName, StandardCharsets.UTF_8);
        String url = String.format(
                "https://api.trello.com/1/cards/%s?name=%s&key=%s&token=%s",
                cardId, encodedName, apiKey, token
        );
        System.out.println(cardId + "Kartı güncellendi.");
        return sendRequest("PUT", url, null);
    }


    public String deleteBoard(String boardId) throws IOException {
        String url = String.format(
                "https://api.trello.com/1/boards/%s?key=%s&token=%s",
                boardId, apiKey, token
        );
        System.out.println(boardId + "Board silindi.");
        return sendRequest("DELETE", url, null);
    }

    private String sendRequest(String method, String urlString, String body) throws IOException {
        URL url = new URL(urlString);
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestMethod(method);
        conn.setRequestProperty("Content-Type", "application/json");

        if (body != null && !body.isEmpty()) {
            conn.setDoOutput(true);
            try (OutputStream os = conn.getOutputStream()) {
                byte[] input = body.getBytes(StandardCharsets.UTF_8);
                os.write(input);
            }
        }

        int status = conn.getResponseCode();
        BufferedReader reader;
        if (status > 299) {
            reader = new BufferedReader(new InputStreamReader(conn.getErrorStream()));
        } else {
            reader = new BufferedReader(new InputStreamReader(conn.getInputStream()));
        }

        StringBuilder response = new StringBuilder();
        String line;
        while ((line = reader.readLine()) != null) {
            response.append(line);
        }
        reader.close();
        conn.disconnect();

        return response.toString();
    }
}
