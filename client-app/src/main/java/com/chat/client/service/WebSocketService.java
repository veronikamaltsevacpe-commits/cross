package com.chat.client.service;

import com.chat.common.dto.MessageDto;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.springframework.messaging.converter.MappingJackson2MessageConverter;
import org.springframework.messaging.simp.stomp.*;
import org.springframework.web.socket.client.standard.StandardWebSocketClient;
import org.springframework.web.socket.messaging.WebSocketStompClient;
import org.springframework.web.socket.WebSocketHttpHeaders;
import java.lang.reflect.Type;
import java.util.function.Consumer;

public class WebSocketService {
    private final String url;
    private StompSession session;

    public WebSocketService(String url) { this.url = url; }

    public void connect(String token, Consumer<MessageDto> handler) {
        WebSocketStompClient client = new WebSocketStompClient(new StandardWebSocketClient());
        MappingJackson2MessageConverter conv = new MappingJackson2MessageConverter();
        ObjectMapper mapper = new ObjectMapper();
        mapper.registerModule(new JavaTimeModule());
        conv.setObjectMapper(mapper);
        client.setMessageConverter(conv);

        StompHeaders connectHeaders = new StompHeaders();
        connectHeaders.add("Authorization", "Bearer " + token);

        client.connectAsync(url, new WebSocketHttpHeaders(), connectHeaders, new StompSessionHandlerAdapter() {
            @Override
            public void afterConnected(StompSession s, StompHeaders h) {
                session = s;
                session.subscribe("/user/queue/messages", new StompFrameHandler() {
                    @Override
                    public Type getPayloadType(StompHeaders h) { return MessageDto.class; }
                    @Override
                    public void handleFrame(StompHeaders h, Object p) {
                        if (p instanceof MessageDto) handler.accept((MessageDto) p);
                    }
                });
            }
        });
    }

    public void sendPrivateMessage(MessageDto msg) {
        if (session != null && session.isConnected()) session.send("/app/private-message", msg);
    }
}