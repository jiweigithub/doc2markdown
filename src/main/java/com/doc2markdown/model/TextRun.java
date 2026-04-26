package com.doc2markdown.model;

public record TextRun(String text, boolean bold, boolean italic) {
    public boolean isEmpty() {
        return text == null || text.isBlank();
    }
}
