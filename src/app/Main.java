package app;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import shapes.Circle;
import shapes.Figure;
import shapes.Rhombus;
import shapes.Triangle;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class Main {
    private static final Path DATA_FILE = Path.of("figures.txt");
    private static final Path PAGE = Path.of("web", "index.html");
    private static final int PORT = 8080;

    private static final List<Figure> figures = new ArrayList<>();

    public static void main(String[] args) throws IOException {
        load();
        if (figures.isEmpty()) {
            figures.add(new Triangle());
            figures.add(new Triangle(5, 5, 6));
            figures.add(new Circle());
            figures.add(new Circle(2.5));
            figures.add(new Rhombus());
            figures.add(new Rhombus(10, 4));
            save();
        }
        printAll();

        HttpServer server = HttpServer.create(new InetSocketAddress(PORT), 0);
        server.createContext("/", Main::handlePage);
        server.createContext("/api/figures", Main::handleList);
        server.createContext("/api/add", Main::handleAdd);
        server.createContext("/api/delete", Main::handleDelete);
        server.start();
        System.out.println("Відкрийте у браузері: http://localhost:" + PORT);
    }

    private static void printAll() {
        System.out.println("Фігури (" + figures.size() + "):");
        for (Figure f : figures) {
            System.out.println(f);
            f.printArea();
            f.printPerimeter();
            if (f instanceof Circle c) {
                c.printLength();
            }
            System.out.println();
        }
    }

    private static Figure create(String type, double a, double b, double c) {
        return switch (type) {
            case "triangle" -> new Triangle(a, b, c);
            case "circle" -> new Circle(a);
            case "rhombus" -> new Rhombus(a, b);
            default -> throw new IllegalArgumentException("Невідомий тип фігури");
        };
    }

    private static void load() throws IOException {
        if (!Files.exists(DATA_FILE)) {
            return;
        }
        for (String line : Files.readAllLines(DATA_FILE, StandardCharsets.UTF_8)) {
            if (line.isBlank()) {
                continue;
            }
            String[] p = line.split(";");
            double a = p.length > 1 ? Double.parseDouble(p[1]) : 0;
            double b = p.length > 2 ? Double.parseDouble(p[2]) : 0;
            double c = p.length > 3 ? Double.parseDouble(p[3]) : 0;
            try {
                figures.add(create(p[0], a, b, c));
            } catch (IllegalArgumentException e) {
                System.out.println("Пропущено рядок: " + line);
            }
        }
    }

    private static void save() throws IOException {
        List<String> lines = new ArrayList<>();
        for (Figure f : figures) {
            lines.add(f.toLine());
        }
        Files.write(DATA_FILE, lines, StandardCharsets.UTF_8);
    }

    private static void handlePage(HttpExchange ex) throws IOException {
        if (!ex.getRequestURI().getPath().equals("/")) {
            send(ex, 404, "text/plain", "Not found");
            return;
        }
        send(ex, 200, "text/html", Files.readString(PAGE, StandardCharsets.UTF_8));
    }

    private static void handleList(HttpExchange ex) throws IOException {
        StringBuilder json = new StringBuilder("[");
        for (int i = 0; i < figures.size(); i++) {
            Figure f = figures.get(i);
            if (i > 0) {
                json.append(",");
            }
            String extra = f instanceof Circle c ? String.format(Locale.US, "%.2f", c.calcLength()) : "";
            json.append(String.format(Locale.US,
                    "{\"id\":%d,\"name\":\"%s\",\"params\":\"%s\",\"area\":%.2f,\"perimeter\":%.2f,\"length\":\"%s\"}",
                    i, f.getName(), f.getParams(), f.getArea(), f.getPerimeter(), extra));
        }
        json.append("]");
        send(ex, 200, "application/json", json.toString());
    }

    private static void handleAdd(HttpExchange ex) throws IOException {
        Map<String, String> form = readForm(ex);
        try {
            Figure f = create(form.getOrDefault("type", ""),
                    num(form.get("a")), num(form.get("b")), num(form.get("c")));
            figures.add(f);
            save();
            System.out.println("Додано: " + f);
            send(ex, 200, "text/plain", "ok");
        } catch (IllegalArgumentException e) {
            send(ex, 400, "text/plain", e.getMessage());
        }
    }

    private static void handleDelete(HttpExchange ex) throws IOException {
        Map<String, String> form = readForm(ex);
        int id = (int) num(form.get("id"));
        if (id >= 0 && id < figures.size()) {
            System.out.println("Видалено: " + figures.remove(id));
            save();
        }
        send(ex, 200, "text/plain", "ok");
    }

    private static double num(String s) {
        if (s == null || s.isBlank()) {
            return 0;
        }
        try {
            return Double.parseDouble(s.trim().replace(',', '.'));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Некоректне число: " + s);
        }
    }

    private static Map<String, String> readForm(HttpExchange ex) throws IOException {
        String body = new String(ex.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
        Map<String, String> map = new HashMap<>();
        for (String pair : body.split("&")) {
            String[] kv = pair.split("=", 2);
            if (kv.length == 2) {
                map.put(URLDecoder.decode(kv[0], StandardCharsets.UTF_8), URLDecoder.decode(kv[1], StandardCharsets.UTF_8));
            }
        }
        return map;
    }

    private static void send(HttpExchange ex, int code, String type, String text) throws IOException {
        byte[] bytes = text.getBytes(StandardCharsets.UTF_8);
        ex.getResponseHeaders().set("Content-Type", type + "; charset=utf-8");
        ex.getResponseHeaders().set("Access-Control-Allow-Origin", "*");
        ex.sendResponseHeaders(code, bytes.length);
        try (OutputStream os = ex.getResponseBody()) {
            os.write(bytes);
        }
    }
}
