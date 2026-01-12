package com.chat.chatservice.thread;

import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.concurrent.*;

@Component
public class ChatWorkerManager {

    private final ConcurrentHashMap<String, ExecutorService> executors = new ConcurrentHashMap<>();

    public void submit(String chatId, Runnable task) {
        ExecutorService ex = executors.computeIfAbsent(chatId, id ->
                Executors.newSingleThreadExecutor(r -> {
                    Thread t = new Thread(r);
                    t.setName("chat-" + id);
                    t.setDaemon(true);
                    return t;
                })
        );
        ex.submit(task);
    }


    public int getActiveThreadCount() {
        return executors.size();
    }

    public Map<String, ExecutorService> getActiveThreads() {
        return executors;
    }
}
