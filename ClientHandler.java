import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;

public class ClientHandler implements Runnable {

    private final Socket socket;
    private final MessageBroker messageBroker;
    private PrintWriter printWriter;

    public ClientHandler(Socket socket, MessageBroker messageBroker) {
        this.socket = socket;
        this.messageBroker = messageBroker;
    }

    public boolean sendMessage(String message) {
        printWriter.println(message);
        return !printWriter.checkError();
    }

    @Override
    public void run() {

        try (Socket connection = socket) {
            BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(connection.getInputStream()));
            String clientRole = bufferedReader.readLine();
            printWriter = new PrintWriter(connection.getOutputStream(), true);

            if (clientRole == null) {
                return;
            }

            Role selectedRole = Role.valueOf(clientRole);
            if (selectedRole == Role.PUBLISHER) {
                System.out.println("Publisher connected");
            } else if (selectedRole == Role.CONSUMER) {
                if (!messageBroker.addConsumer(this)) {
                    System.out.println("Registration failed!");
                    return;
                }
                System.out.println("Consumer connected");
                System.out.println("Active consumers: " + messageBroker.countConsumers());

            }

            while (true) {
                String message = bufferedReader.readLine();
                if (message == null) {
                    break;
                }
                if (selectedRole == Role.PUBLISHER) {
                    messageBroker.publish(message);
                    printWriter.println("ok");
                }
            }

        } catch (IOException e) {
            System.out.println("Connection error: " + e.getMessage());
        } finally {
            if (messageBroker.removeConsumer(this)) {
                System.out.println("Active consumers: " + messageBroker.countConsumers());
            }
        }

    }

    public Socket getSocket() {
        return socket;
    }


}
