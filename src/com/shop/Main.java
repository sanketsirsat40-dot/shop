
package com.shop;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.shop.dao.ProductDAO;
import com.shop.model.Product;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public class Main {

    private static final int PORT = 8080;

    private static final ObjectMapper mapper = new ObjectMapper();

    private static final ProductDAO productDAO = new ProductDAO();

    // Correct frontend folder location
    private static final Path STATIC_FOLDER =
            Path.of("src", "main", "resources", "static")
                    .toAbsolutePath()
                    .normalize();

    public static void main(String[] args) {

        try {

            // Check frontend folder
            System.out.println("Frontend folder: " + STATIC_FOLDER);

            if (!Files.isDirectory(STATIC_FOLDER)) {
                System.out.println("ERROR: Static folder not found!");
                System.out.println("Please check your project folder structure.");
                return;
            }

            HttpServer server = HttpServer.create(
                    new InetSocketAddress(PORT), 0);

            // Product API
            server.createContext("/api/products", Main::handleProducts);

            // Frontend
            server.createContext("/", Main::handleStaticFiles);

            server.setExecutor(null);

            server.start();

            System.out.println("-----------------------------------");
            System.out.println("SHOP INVENTORY SERVER STARTED");
            System.out.println("Website: http://localhost:" + PORT);
            System.out.println("Product API: http://localhost:" + PORT + "/api/products");
            System.out.println("-----------------------------------");

        } catch (IOException e) {

            System.out.println("Server could not start!");
            e.printStackTrace();
        }
    }

    // Product API handler
    private static void handleProducts(HttpExchange exchange)
            throws IOException {

        String method = exchange.getRequestMethod();

        try {

            if (!exchange.getRequestURI().getPath().equals("/api/products")) {
                sendJson(exchange, 404,
                        "{\"error\":\"API endpoint not found\"}");
                return;
            }

            // GET: Retrieve products
            if (method.equalsIgnoreCase("GET")) {

                List<Product> products = productDAO.getAllProducts();

                sendJson(exchange, 200,
                        mapper.writeValueAsString(products));
            }

            // POST: Add product
            else if (method.equalsIgnoreCase("POST")) {

                Product product = mapper.readValue(
                        exchange.getRequestBody(), Product.class);

                if (product.getProductName() == null ||
                        product.getProductName().isBlank() ||
                        product.getCategory() == null ||
                        product.getCategory().isBlank() ||
                        !Double.isFinite(product.getPurchasePrice()) ||
                        !Double.isFinite(product.getSellingPrice()) ||
                        product.getPurchasePrice() < 0 ||
                        product.getSellingPrice() < 0 ||
                        product.getQuantity() < 0 ||
                        product.getMinimumStockLevel() < 0) {

                    sendJson(exchange, 400,
                            "{\"error\":\"Invalid product details\"}");
                    return;
                }

                boolean saved = productDAO.addProduct(product);

                if (saved) {

                    sendJson(exchange, 201,
                            "{\"message\":\"Product added successfully\"}");

                } else {

                    sendJson(exchange, 500,
                            "{\"error\":\"Unable to save product\"}");
                }
            }

            // Unsupported method
            else {

                exchange.getResponseHeaders().set("Allow", "GET, POST");

                sendJson(exchange, 405,
                        "{\"error\":\"Method not allowed\"}");
            }

        } catch (com.fasterxml.jackson.core.JsonProcessingException e) {

            sendJson(exchange, 400,
                    "{\"error\":\"Invalid JSON data\"}");

        } catch (Exception e) {

            e.printStackTrace();

            sendJson(exchange, 500,
                    "{\"error\":\"Internal server error\"}");
        }
    }

    // Serve HTML, CSS and JavaScript
    private static void handleStaticFiles(HttpExchange exchange)
            throws IOException {

        String method = exchange.getRequestMethod();

        if (!method.equalsIgnoreCase("GET") &&
                !method.equalsIgnoreCase("HEAD")) {

            sendText(exchange, 405, "Method not allowed");
            return;
        }

        String requestPath = exchange.getRequestURI().getPath();

        if (requestPath.equals("/")) {
            requestPath = "/index.html";
        }

        Path file = STATIC_FOLDER.resolve(
                requestPath.substring(1)).normalize();

        // Security check
        if (!file.startsWith(STATIC_FOLDER)) {
            sendText(exchange, 403, "Access denied");
            return;
        }

        // Check file existence
        if (!Files.exists(file) || !Files.isRegularFile(file)) {

            sendText(exchange, 404,
                    "File not found: " + requestPath);

            return;
        }

        String contentType = getContentType(file);

        exchange.getResponseHeaders().set(
                "Content-Type", contentType);

        byte[] content = Files.readAllBytes(file);

        if (method.equalsIgnoreCase("HEAD")) {

            exchange.getResponseHeaders().set(
                    "Content-Length", String.valueOf(content.length));

            exchange.sendResponseHeaders(200, -1);
            exchange.close();
            return;
        }

        exchange.sendResponseHeaders(200, content.length);

        try (var output = exchange.getResponseBody()) {
            output.write(content);
        }
    }

    // JSON response
    private static void sendJson(
            HttpExchange exchange,
            int status,
            String response) throws IOException {

        byte[] bytes = response.getBytes(StandardCharsets.UTF_8);

        exchange.getResponseHeaders().set(
                "Content-Type", "application/json; charset=UTF-8");

        exchange.sendResponseHeaders(status, bytes.length);

        try (var output = exchange.getResponseBody()) {
            output.write(bytes);
        }
    }

    // Text response
    private static void sendText(
            HttpExchange exchange,
            int status,
            String response) throws IOException {

        byte[] bytes = response.getBytes(StandardCharsets.UTF_8);

        exchange.getResponseHeaders().set(
                "Content-Type", "text/plain; charset=UTF-8");

        exchange.sendResponseHeaders(status, bytes.length);

        try (var output = exchange.getResponseBody()) {
            output.write(bytes);
        }
    }

    // File content type
    private static String getContentType(Path file) {

        String name = file.getFileName().toString();

        if (name.endsWith(".html")) {
            return "text/html; charset=UTF-8";
        }

        if (name.endsWith(".css")) {
            return "text/css; charset=UTF-8";
        }

        if (name.endsWith(".js")) {
            return "application/javascript; charset=UTF-8";
        }

        if (name.endsWith(".json")) {
            return "application/json; charset=UTF-8";
        }

        return "application/octet-stream";
    }
}
