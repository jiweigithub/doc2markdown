package com.doc2markdown.converter;

import com.doc2markdown.model.*;
import java.util.List;
import java.util.stream.Collectors;

public final class MarkdownRenderer {

    private MarkdownRenderer() {}

    public static String render(List<MdElement> elements) {
        var sb = new StringBuilder();
        for (var el : elements) {
            String rendered = renderElement(el);
            if (!rendered.isEmpty()) {
                sb.append(rendered).append("\n\n");
            }
        }
        // Remove trailing newlines
        while (sb.length() > 0 && sb.charAt(sb.length() - 1) == '\n') {
            sb.setLength(sb.length() - 1);
        }
        return sb.toString();
    }

    private static String renderElement(MdElement element) {
        return switch (element) {
            case MdHeading h -> renderHeading(h);
            case MdParagraph p -> renderParagraph(p);
            case MdList l -> renderList(l);
            case MdTable t -> renderTable(t);
            case MdImage img -> renderImage(img);
            case MdHorizontalRule ignored -> "---";
        };
    }

    static String renderHeading(MdHeading heading) {
        String prefix = "#".repeat(heading.level());
        return prefix + " " + renderTextRuns(heading.runs());
    }

    static String renderParagraph(MdParagraph paragraph) {
        return renderTextRuns(paragraph.runs());
    }

    static String renderTextRuns(List<TextRun> runs) {
        return runs.stream()
                .map(MarkdownRenderer::renderTextRun)
                .collect(Collectors.joining());
    }

    static String renderTextRun(TextRun run) {
        String text = run.text();
        if (run.bold() && run.italic()) {
            return "***" + text + "***";
        } else if (run.bold()) {
            return "**" + text + "**";
        } else if (run.italic()) {
            return "*" + text + "*";
        }
        return text;
    }

    static String renderList(MdList list) {
        var sb = new StringBuilder();
        int index = 1;
        for (var item : list.items()) {
            String indent = "  ".repeat(item.indentLevel());
            String prefix = list.ordered() ? (index + ". ") : "- ";
            sb.append(indent).append(prefix).append(renderTextRuns(item.runs())).append("\n");
            index++;
        }
        return sb.toString().stripTrailing();
    }

    static String renderTable(MdTable table) {
        var normalized = table.normalized();
        var sb = new StringBuilder();

        // Header
        if (!normalized.header().isEmpty()) {
            sb.append("| ");
            for (String cell : normalized.header().getFirst()) {
                sb.append(escapePipe(cell)).append(" | ");
            }
            sb.append("\n| ");
            for (int i = 0; i < normalized.columnCount(); i++) {
                sb.append("--- | ");
            }
            sb.append("\n");
        }

        // Body rows
        for (var row : normalized.rows()) {
            sb.append("| ");
            for (String cell : row) {
                sb.append(escapePipe(cell)).append(" | ");
            }
            sb.append("\n");
        }
        return sb.toString().stripTrailing();
    }

    static String renderImage(MdImage image) {
        return "![" + image.altText() + "](" + image.filePath() + ")";
    }

    private static String escapePipe(String text) {
        return text.replace("|", "\\|");
    }
}
