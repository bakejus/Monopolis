import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import static java.lang.Thread.sleep;

public class GameServer {
    private static final int PORT = 8080;

    public static void main(String[] args) {
        try (ServerSocket serverSocket = new ServerSocket(PORT)) {
            System.out.println("Starting game server on port " + PORT);

            List<Socket> clients = new ArrayList<>();
            List<PrintWriter> clientWriters = new ArrayList<>();
            List<BufferedReader> clientReaders = new ArrayList<>();
            int clientCount = 0;

            while (true) {
                Socket client = serverSocket.accept();
                clients.add(client);
                clientCount++;
                clientWriters.add(new PrintWriter(client.getOutputStream(), true));
                clientReaders.add(new BufferedReader(new InputStreamReader(client.getInputStream())));
                System.out.println("Client connected: " + client.getInetAddress().getHostAddress() + " (Total: " + clientCount + ")");

                if (clientCount >= 2) {
                    System.out.println("Two clients connected. Starting game...");
                    break;
                }
                sleep(1000);
            }
            Random dice = new Random();
            List<Integer> scores = new ArrayList<>(List.of(0, 0));
            int turn = 0;

            while (true) {
                int currentPlayer = turn % 2;
                PrintWriter currentWriter = clientWriters.get(currentPlayer);
                BufferedReader currentReader = clientReaders.get(currentPlayer);

                currentWriter.println("YOUR_TURN");

                String input = currentReader.readLine();
                if ("roll".equalsIgnoreCase(input)) {
                    int roll = dice.nextInt(6) + 1;

                    int currentTotal = scores.get(currentPlayer) + roll;
                    scores.set(currentPlayer, currentTotal);

                    currentWriter.println("You rolled a " + roll + ". Your total score is " + currentTotal);

                    for (int i = 0; i < clientWriters.size(); i++) {
                        if (i != currentPlayer) {
                            clientWriters.get(i).println("Player " + (currentPlayer + 1) + " rolled a " + roll + ". Their total score is " + currentTotal);
                        }
                    }
                    turn++;
                } else {
                    currentWriter.println("Invalid input. Please type 'roll' to roll the dice.");
                }

                for (int i = 0; i < scores.size(); i++) {
                    if (scores.get(i) >= 20) {
                        for (PrintWriter writer : clientWriters) {
                            writer.println("Player " + (i + 1) + " wins with a score of " + scores.get(i) + "!");
                        }
                        System.out.println("Player " + (i + 1) + " wins with a score of " + scores.get(i) + "!");
                        for (Socket client : clients) {
                            client.close();
                        }
                        return;
                    }
                }
            }

    } catch (Exception e) {
            e.printStackTrace();

        }
    }
}
