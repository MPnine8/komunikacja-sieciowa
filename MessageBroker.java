import java.util.*;
import java.util.function.Consumer;

public class MessageBroker {

    private final List<ClientHandler> consumers = new ArrayList<>();
    private final Queue<String> pendingMessages = new ArrayDeque<>();

    public synchronized boolean addConsumer(ClientHandler consumer) {
        if (consumer == null || consumers.contains(consumer)) {
            return false;
        }
        consumers.add(consumer);
        while (!pendingMessages.isEmpty()) {
            String message = pendingMessages.peek(); // peek pobieram bez usuwania
            if (consumer.sendMessage(message)) {
                pendingMessages.poll(); // pool pobieram i usuwam
            } else {
                consumers.remove(consumer);
                return false;
            }
        }
        return true;
    }

    public synchronized boolean removeConsumer(ClientHandler consumer) {
        return consumers.remove(consumer);
    }

    public synchronized int countConsumers() {
        return consumers.size();
    }

    public synchronized void publish(String message) {
        if (message == null || message.isEmpty()) {
            return;
        }

        if (consumers.isEmpty()) {
            pendingMessages.offer(message);
            return;
        }

        Iterator<ClientHandler> it = consumers.iterator();

        while (it.hasNext()) {
            ClientHandler consumer = it.next();
            if (!consumer.sendMessage(message)) {
                it.remove();
            }
        }
        if (consumers.isEmpty()) {
            pendingMessages.offer(message);
            return;
        }
    }

}

