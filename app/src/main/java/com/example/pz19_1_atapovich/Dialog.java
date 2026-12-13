package com.example.pz19_1_atapovich;

public class Dialog {
    public String dialogId;
    public String companionId;
    public String lastMessage;
    public long lastTime;

    public Dialog() { }

    public Dialog(String dialogId, String companionId, String lastMessage, long lastTime) {
        this.dialogId = dialogId;
        this.companionId = companionId;
        this.lastMessage = lastMessage;
        this.lastTime = lastTime;
    }
}