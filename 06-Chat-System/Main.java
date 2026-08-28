import com.sun.net.httpserver.HttpServer;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpExchange;

import java.io.IOException;
import java.io.OutputStream;
import java.io.InputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.LinkedBlockingQueue;

public class Main {

    // Message represents the data structure
    public static class Message {
        private final String sender;
        private final String recipient;
        private final String content;

        public Message(String sender, String recipient, String content) {
            this.sender = sender;
            this.recipient = recipient;
            this.content = content;
        }

        public String getSender() { return sender; }
        public String getRecipient() { return recipient; }
        public String getContent() { return content; }

        public static Message fromJson(String json) {
            String sender = extractValue(json, "sender");
            String recipient = extractValue(json, "recipient");
            String content = extractValue(json, "content");
            return new Message(sender, recipient, content);
        }

        private static String extractValue(String json, String key) {
            int keyIdx = json.indexOf("\"" + key + "\"");
            if (keyIdx == -1) return "";
            int colonIdx = json.indexOf(":", keyIdx + key.length() + 2);
            if (colonIdx == -1) return "";
            int startQuote = json.indexOf("\"", colonIdx);
            if (startQuote == -1) return "";
            int endQuote = json.indexOf("\"", startQuote + 1);
            if (endQuote == -1) return "";
            return json.substring(startQuote + 1, endQuote);
        }
    }

    // Create a buffered queue to act as the message queue
    // It holds up to 100 messages before blocking/dropping the sender
    private static final LinkedBlockingQueue<Message> messageQueue = new LinkedBlockingQueue<>(100);

    public static class SendMessageHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            if (!"POST".equalsIgnoreCase(exchange.getRequestMethod())) {
                byte[] response = "Method not allowed".getBytes(StandardCharsets.UTF_8);
                exchange.sendResponseHeaders(405, response.length);
                try (OutputStream os = exchange.getResponseBody()) {
                    os.write(response);
                }
                return;
            }

            try (InputStream is = exchange.getRequestBody()) {
                String body = new String(is.readAllBytes(), StandardCharsets.UTF_8);
                Message msg = Message.fromJson(body);
                if (msg.getSender().isEmpty() || msg.getRecipient().isEmpty() || msg.getContent().isEmpty()) {
                    byte[] response = "Invalid request payload".getBytes(StandardCharsets.UTF_8);
                    exchange.sendResponseHeaders(400, response.length);
                    try (OutputStream os = exchange.getResponseBody()) {
                        os.write(response);
                    }
                    return;
                }

                // Push the message into the queue (non-blocking if queue is not full)
                if (messageQueue.offer(msg)) {
                    String jsonResponse = String.format(
                        "{\"status\":\"queued\",\"message\":\"Message received and queued for %s\"}",
                        msg.getRecipient()
                    );
                    byte[] responseBytes = jsonResponse.getBytes(StandardCharsets.UTF_8);
                    exchange.getResponseHeaders().set("Content-Type", "application/json");
                    exchange.sendResponseHeaders(202, responseBytes.length); // 202 Accepted
                    try (OutputStream os = exchange.getResponseBody()) {
                        os.write(responseBytes);
                    }
                } else {
                    // Queue is full
                    byte[] response = "Server busy, queue full".getBytes(StandardCharsets.UTF_8);
                    exchange.sendResponseHeaders(503, response.length); // 503 Service Unavailable
                    try (OutputStream os = exchange.getResponseBody()) {
                        os.write(response);
                    }
                }
            } catch (Exception e) {
                byte[] response = "Internal Server Error".getBytes(StandardCharsets.UTF_8);
                exchange.sendResponseHeaders(500, response.length);
                try (OutputStream os = exchange.getResponseBody()) {
                    os.write(response);
                }
            }
        }
    }

    public static void main(String[] args) throws IOException {
        // Start 3 background worker threads to process the queue asynchronously
        for (int i = 1; i <= 3; i++) {
            final int workerId = i;
            Thread workerThread = new Thread(() -> {
                try {
                    while (true) {
                        Message msg = messageQueue.take();
                        // Simulate network latency or processing time
                        Thread.sleep(1000);
                        System.out.printf("[Worker %d] Delivered: [%s] -> [%s]: %s\n",
                                workerId, msg.getSender(), msg.getRecipient(), msg.getContent());
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            });
            workerThread.setDaemon(true);
            workerThread.start();
        }

        HttpServer server = HttpServer.create(new InetSocketAddress(8080), 0);
        server.createContext("/send", new SendMessageHandler());
        server.setExecutor(null);

        System.out.println("Server starting with Message Queue on :8080...");
        server.start();
    }
}
