package com.example.myapp;

public class TimelineItem {
    private String time;
    private String category; // "食事" や "運動"
    private String content;

    public TimelineItem(String time, String category, String content) {
        this.time = time;
        this.category = category;
        this.content = content;
    }

    public String getTime() {
        return time;
    }

    public String getCategory() {
        return category;
    }

    public String getContent() {
        return content;
    }
}
