import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;

public class Server {
    public static void main(String[] args) {

        try (ServerSocket serverSocket = new ServerSocket(4500)) {

            System.out.println("Server started on port 4500");
            MessageBroker messageBroker = new MessageBroker();
            while (true) {
                System.out.println("Waiting for clients...");
                Socket socket = serverSocket.accept();
                System.out.println("Client connected.");
                ClientHandler clientHandler = new ClientHandler(socket, messageBroker);
                Thread thread = new Thread(clientHandler);
                thread.start();
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }


//        ServerSocket serverSocket = new ServerSocket(4500);
//        System.out.println("Server started on port 4500");
//
//
//        while (true) {
//            System.out.println("Waiting for clients...");
//            Socket socket = serverSocket.accept();
//            System.out.println("Client connected.");


//            PrintWriter writer = new PrintWriter(socket.getOutputStream(), true);
//            BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(socket.getInputStream()));
//            String clientRole = bufferedReader.readLine();
//
//            if (clientRole == null) {
//                socket.close();
//                continue;
//            }
//
//            Role selectedRole = Role.valueOf(clientRole);
//            if (selectedRole == Role.PUBLISHER) {
//                System.out.println("Publisher connected!");
//            } else if (selectedRole == Role.CONSUMER) {
//                System.out.println("Consumer connected!");
//            }
//
//            while (true) {
//                String message = bufferedReader.readLine();
//                if (message == null) {
//                    break;
//                }
//                System.out.println(message);
//                writer.println("ok");
//            }
//            socket.close();
//        }

    }

}

