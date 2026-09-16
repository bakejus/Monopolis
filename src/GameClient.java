import java.io.*;
import java.net.*;
import java.util.Scanner;

public class GameClient {
    private static final String SERVER_IP = "127.0.0.1";
    private static final int PORT = 8080;

    public static void main(String[] args) {
        try (Socket socket = new Socket(SERVER_IP, PORT);
             BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
             PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
             Scanner scanner = new Scanner(System.in)) {

            System.out.println("Connected to the server!");
            String serverMessage;

            while ((serverMessage = in.readLine()) != null) {
                if ("YOUR_TURN".equals(serverMessage)) {
                    System.out.print("It's your turn! Type ROLL: ");
                    String command = scanner.nextLine();
                    out.println(command);
                } else {
                    System.out.println("[SERVER]: " + serverMessage);
                }
            }
        } catch (IOException e) {
            System.err.println("Connection lost or could not connect.");
        }
    }
}