package com.chat.client.service;

import com.chat.common.dto.*;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import okhttp3.*;
import java.io.IOException;
import java.util.Collections;
import java.util.List;

public class AuthService {
    private final String authUrl = "http://localhost:8081";
    private final String chatUrl = "http://localhost:8082";
    private final OkHttpClient client = new OkHttpClient();
    private final ObjectMapper mapper = new ObjectMapper();

    public AuthService(String ignored) { this.mapper.registerModule(new JavaTimeModule()); }

    public AuthResponse login(AuthRequest req) throws IOException { return execAuth("/api/auth/login", req); }
    public AuthResponse register(AuthRequest req) throws IOException { return execAuth("/api/auth/register", req); }

    private AuthResponse execAuth(String path, Object req) throws IOException {
        String json = mapper.writeValueAsString(req);
        RequestBody body = RequestBody.create(json, MediaType.parse("application/json"));
        Request request = new Request.Builder().url(authUrl + path).post(body).build();
        try (Response response = client.newCall(request).execute()) {
            if (!response.isSuccessful()) throw new IOException("Auth error: " + response.code());
            return mapper.readValue(response.body().string(), AuthResponse.class);
        }
    }

    public List<ChatDto> getMyChats(String token) throws IOException {
        Request request = new Request.Builder().url(chatUrl + "/api/chats")
                .addHeader("Authorization", "Bearer " + token).build();
        try (Response response = client.newCall(request).execute()) {
            if (!response.isSuccessful()) return Collections.emptyList();
            return mapper.readValue(response.body().string(), new TypeReference<List<ChatDto>>() {});
        }
    }

    public List<MessageDto> getMessages(String token, String chatId) throws IOException {
        Request request = new Request.Builder().url(chatUrl + "/api/chats/" + chatId + "/messages")
                .addHeader("Authorization", "Bearer " + token).build();
        try (Response response = client.newCall(request).execute()) {
            if (!response.isSuccessful()) return Collections.emptyList();
            JsonNode root = mapper.readTree(response.body().string());
            return mapper.readValue(root.get("content").toString(), new TypeReference<List<MessageDto>>() {});
        }
    }
}