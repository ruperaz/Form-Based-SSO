package com.example.gateway.service;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

@Service
public class ProxyService {

    @Value("${gateway.targets.other-site.base-url}")
    String base;

    public ResponseEntity<byte[]> forward(
            String method,
            String path,
            String query,
            byte[] body,
            String cookie,
            Map<String, String> headers
    ) throws Exception {
        HttpRequest.Builder builder = HttpRequest.newBuilder(
                        URI.create(base + path + (query == null ? "" : "?" + query)))
                .header("Cookie", cookie);

        if ("POST".equalsIgnoreCase(method)) {
            builder.POST(HttpRequest.BodyPublishers.ofByteArray(body == null ? new byte[0] : body));
        } else {
            builder.GET();
        }

        HttpResponse<byte[]> response = HttpClient.newHttpClient()
                .send(builder.build(), HttpResponse.BodyHandlers.ofByteArray());

        return ResponseEntity.status(response.statusCode()).body(response.body());
    }
}
