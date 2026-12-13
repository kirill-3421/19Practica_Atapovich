package com.example.pz19_1_atapovich;

public class Message {
    public String senderId;
    public String text;
    public long time;

    public Message() { }

    public Message(String senderId, String text, long time) {
        this.senderId = senderId;
        this.text = text;
        this.time = time;
    }
}