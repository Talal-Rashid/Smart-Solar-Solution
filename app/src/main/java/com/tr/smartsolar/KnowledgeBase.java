package com.tr.smartsolar;

public class KnowledgeBase {
    public String title, content, type, imageUrl;

    public KnowledgeBase() {} // Needed for Firestore

    public KnowledgeBase(String title, String content, String type) {
        this.title = title;
        this.content = content;
        this.type = type;
    }
}