package com.doc2markdown.converter;

import com.doc2markdown.model.*;
import org.junit.jupiter.api.Test;
import java.util.List;
import static org.assertj.core.api.Assertions.assertThat;

class MarkdownRendererTest {

    @Test
    void renderPlainParagraph() {
        var para = new MdParagraph(List.of(new TextRun("Hello World", false, false)));
        String result = MarkdownRenderer.render(List.of(para));
        assertThat(result).isEqualTo("Hello World");
    }

    @Test
    void renderHeading1() {
        var heading = new MdHeading(1, List.of(new TextRun("Title", false, false)));
        String result = MarkdownRenderer.render(List.of(heading));
        assertThat(result).isEqualTo("# Title");
    }

    @Test
    void renderHeading6() {
        var heading = new MdHeading(6, List.of(new TextRun("Tiny", false, false)));
        String result = MarkdownRenderer.render(List.of(heading));
        assertThat(result).isEqualTo("###### Tiny");
    }

    @Test
    void renderBoldText() {
        var run = new TextRun("bold text", true, false);
        assertThat(MarkdownRenderer.renderTextRun(run)).isEqualTo("**bold text**");
    }

    @Test
    void renderItalicText() {
        var run = new TextRun("italic text", false, true);
        assertThat(MarkdownRenderer.renderTextRun(run)).isEqualTo("*italic text*");
    }

    @Test
    void renderBoldItalicText() {
        var run = new TextRun("bold italic", true, true);
        assertThat(MarkdownRenderer.renderTextRun(run)).isEqualTo("***bold italic***");
    }

    @Test
    void renderPlainText() {
        var run = new TextRun("plain", false, false);
        assertThat(MarkdownRenderer.renderTextRun(run)).isEqualTo("plain");
    }

    @Test
    void renderUnorderedList() {
        var list = new MdList(false, List.of(
                new MdListItem(0, List.of(new TextRun("Item 1", false, false))),
                new MdListItem(0, List.of(new TextRun("Item 2", false, false)))
        ));
        String result = MarkdownRenderer.render(List.of(list));
        assertThat(result).isEqualTo("- Item 1\n- Item 2");
    }

    @Test
    void renderOrderedList() {
        var list = new MdList(true, List.of(
                new MdListItem(0, List.of(new TextRun("First", false, false))),
                new MdListItem(0, List.of(new TextRun("Second", false, false)))
        ));
        String result = MarkdownRenderer.render(List.of(list));
        assertThat(result).isEqualTo("1. First\n2. Second");
    }

    @Test
    void renderNestedList() {
        var list = new MdList(false, List.of(
                new MdListItem(0, List.of(new TextRun("Top", false, false))),
                new MdListItem(1, List.of(new TextRun("Nested", false, false)))
        ));
        String result = MarkdownRenderer.render(List.of(list));
        assertThat(result).isEqualTo("- Top\n  - Nested");
    }

    @Test
    void renderTable() {
        var table = new MdTable(
                List.of(List.of("Name", "Age")),
                List.of(List.of("Alice", "30"), List.of("Bob", "25"))
        );
        String result = MarkdownRenderer.render(List.of(table));
        assertThat(result).contains("| Name | Age |");
        assertThat(result).contains("| --- | --- |");
        assertThat(result).contains("| Alice | 30 |");
        assertThat(result).contains("| Bob | 25 |");
    }

    @Test
    void renderTableWithPipeEscaping() {
        var table = new MdTable(
                List.of(List.of("Value")),
                List.of(List.of("A|B"))
        );
        String result = MarkdownRenderer.render(List.of(table));
        assertThat(result).contains("| A\\|B |");
    }

    @Test
    void renderImage() {
        var img = new MdImage("images/pic.png", "screenshot");
        String result = MarkdownRenderer.render(List.of(img));
        assertThat(result).isEqualTo("![screenshot](images/pic.png)");
    }

    @Test
    void renderHorizontalRule() {
        var hr = new MdHorizontalRule();
        String result = MarkdownRenderer.render(List.of(hr));
        assertThat(result).isEqualTo("---");
    }

    @Test
    void renderMultipleElements() {
        List<MdElement> elements = List.of(
                new MdHeading(1, List.of(new TextRun("Doc", false, false))),
                new MdParagraph(List.of(new TextRun("Body", false, false)))
        );
        String result = MarkdownRenderer.render(elements);
        assertThat(result).isEqualTo("# Doc\n\nBody");
    }
}
