package site.kingsfall.network;

import java.awt.Desktop;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.URI;
import java.net.URL;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpServer;

public class Shop {
    private static HttpServer server;

    public static void start() {
        URL url = Shop.class.getResource("/Shop");

        if (url == null) {
            throw new RuntimeException("Shop Website can't be loaded from resource folder");
        }

        try {
            server = HttpServer.create(new InetSocketAddress(0), 0);
            server.createContext("/", new FileHandler());
            server.start();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }


    public static void close() {
        server.stop(0);
    }


    public static void browse() {
        Desktop desktop = Desktop.getDesktop();

        try {
            desktop.browse(URI.create("http://localhost:%s".formatted(server.getAddress().getPort())));
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public static String checkRequestPath(String  requestPath ){
            if (requestPath.equals("/")) {
                requestPath = "/index.html";
                return requestPath;
            }
            else{
                return"";
            }
    }


    static class FileHandler implements HttpHandler {

        @Override
        public void handle(HttpExchange exchange) throws IOException {
            String requestPath = exchange.getRequestURI().getPath();

            requestPath=checkRequestPath(requestPath);

            InputStream is = getClass().getResourceAsStream("/Shop" + requestPath);

            if (is == null) {
                exchange.sendResponseHeaders(404, -1);
                return;
            }

            byte[] data = is.readAllBytes();
            is.close();

            exchange.sendResponseHeaders(200, data.length);

            try (OutputStream os = exchange.getResponseBody()) {
                os.write(data);
            }

        }
    }
}
