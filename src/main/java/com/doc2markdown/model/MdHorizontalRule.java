package com.doc2markdown.model;

public record MdHorizontalRule() implements MdElement {
    @Override
    public MdElementType type() {
        return MdElementType.HR;
    }
}
