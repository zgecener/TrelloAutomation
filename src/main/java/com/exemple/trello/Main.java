package com.exemple.trello;

import java.util.Random;

public class Main {
    public static void main(String[] args) throws Exception {
        String apiKey = System.getenv("TRELLO_KEY");
        String token = System.getenv("TRELLO_TOKEN");

        TrelloClient client = new TrelloClient(apiKey, token);

        String boardResponse = client.createBoard("TestBoard");
        String boardId = boardResponse.split("\"id\":\"")[1].split("\"")[0];

        String listId = client.getFirstListId(boardId);

        String card1 = client.createCard(listId, "Kart 1");
        String card2 = client.createCard(listId, "Kart 2");

        String card1Id = card1.split("\"id\":\"")[1].split("\"")[0];
        String card2Id = card2.split("\"id\":\"")[1].split("\"")[0];

        Random random = new Random();
        String cardToUpdate = random.nextBoolean() ? card1Id : card2Id;
        String updateResponse = client.updateCard(cardToUpdate, "Güncellenmiş Kart");
        System.out.println("Güncellenen Kart: " + updateResponse);

        client.deleteCard(card1Id);
        client.deleteCard(card2Id);

        client.deleteBoard(boardId);

        System.out.println("Senaryo tamamlandı: Kartlar ve board silindi.");
    }
}
