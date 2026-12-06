package com.distraction.crla.utils;

import java.util.ArrayList;
import java.util.List;

public class ChatMessage {
    public String name;
    public List<String> messages;

    public ChatMessage(String name, String message) {
        this.name = name;
        messages = new ArrayList<>();
        messages.add(message);
    }

    public void addMessage(String message) {
        messages.add(message);
    }

    public String getFlattenedMessage() {
        return String.join("\n\n", messages);
    }
}
