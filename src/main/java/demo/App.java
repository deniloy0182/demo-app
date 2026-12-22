package demo;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

public class App {

    public static void main(String[] args) throws IOException {
        start(8080);
        System.out.println("Transaction service started on 8080");
    }

    public static HttpServer start(int port) throws IOException {
        TransactionStore store = new TransactionStore();
        HttpServer server = HttpServer.create(new InetSocketAddress(port), 0);
        server.createContext("/transactions", ex -> {
            try {
                switch (ex.getRequestMethod()) {
                    case "GET" -> send(ex, 200, store.all().stream()
                            .map(App::toJson).collect(Collectors.joining(",", "[", "]")));
                    case "POST" -> {
                        String body = new String(ex.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
                        try {
                            var t = store.add(field(body, "description"),
                                    Double.parseDouble(field(body, "amount")));
                            send(ex, 201, toJson(t));
                        } catch (IllegalArgumentException e) {
                            send(ex, 400, "{\"error\":\"" + e.getMessage().replace("\"", "'") + "\"}");
                        }
                    }
                    default -> send(ex, 405, "{}");
                }
            } finally {
                ex.close();
            }
        });
        server.start();
        return server;
    }

    private static String field(String json, String name) {
        Matcher m = Pattern.compile("\"" + name + "\"\\s*:\\s*\"?([^\",}]*)\"?").matcher(json);
        if (!m.find()) throw new IllegalArgumentException("Missing " + name);
        return m.group(1).trim();
    }

    private static String toJson(TransactionStore.Transaction t) {
        return String.format(Locale.ROOT, "{\"id\":%d,\"description\":\"%s\",\"amount\":%.2f}",
                t.id(), t.description(), t.amount());
    }

    private static void send(HttpExchange ex, int status, String body) throws IOException {
        byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
        ex.getResponseHeaders().add("Content-Type", "application/json");
        ex.sendResponseHeaders(status, bytes.length);
        ex.getResponseBody().write(bytes);
    }
}