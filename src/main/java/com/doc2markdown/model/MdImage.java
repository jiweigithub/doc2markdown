package com.doc2markdown.model;

public record MdImage(String filePath, String altText) implements MdElement {
    @Override
    public MdElementType type() {
        return MdElementType.IMAGE;
    }
}
