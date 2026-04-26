package com.doc2markdown.converter;

import com.doc2markdown.classifier.ParagraphClassifier;
import com.doc2markdown.config.ConversionConfig;
import com.doc2markdown.extractor.ImageExtractor;
import com.doc2markdown.extractor.ListExtractor;
import com.doc2markdown.extractor.TableExtractor;
import com.doc2markdown.model.*;
import org.apache.poi.hwpf.HWPFDocument;
import org.apache.poi.hwpf.usermodel.Paragraph;
import org.apache.poi.hwpf.usermodel.Range;
import org.apache.poi.hwpf.usermodel.Table;
import org.apache.poi.hwpf.usermodel.TableIterator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;

public class DocConverter {
    private static final Logger log = LoggerFactory.getLogger(DocConverter.class);

    private final ConversionConfig config;
    private final ParagraphClassifier classifier;

    public DocConverter(ConversionConfig config) {
        this.config = config;
        this.classifier = new ParagraphClassifier(config);
    }

    /**
     * Converts a .doc file to a list of MdElement objects.
     */
    public ConversionResult convert(Path inputPath) throws IOException {
        if (!Files.exists(inputPath)) {
            throw new IOException("File not found: " + inputPath);
        }

        try (InputStream is = Files.newInputStream(inputPath);
             HWPFDocument document = new HWPFDocument(is)) {

            Range range = document.getRange();
            int totalParagraphs = range.numParagraphs();

            // Preprocess: find all table paragraph ranges
            var tableRanges = findTableRanges(range);

            // Process paragraphs
            var elements = processParagraphs(range, totalParagraphs, tableRanges);

            // Extract images
            if (config.extractImages()) {
                Path outputDir = config.outputFile().getParent();
                Path imageDir = config.flattenImages() ? outputDir : config.imageDir();
                List<MdImage> images = ImageExtractor.extractImages(document, imageDir, outputDir);
                if (!images.isEmpty()) {
                    elements.addAll(images);
                }
            }

            return new ConversionResult(elements, config.outputFile());
        }
    }

    private List<MdElement> processParagraphs(Range range, int totalParagraphs,
                                                Set<Integer> tableRanges) {
        var elements = new ArrayList<MdElement>();
        Map<Integer, List<Paragraph>> listGroups = new LinkedHashMap<>();
        int listGroupId = 0;
        boolean inList = false;

        for (int i = 0; i < totalParagraphs; i++) {
            Paragraph paragraph = range.getParagraph(i);

            // Skip table paragraphs (handled separately)
            if (tableRanges.contains(i)) {
                flushList(elements, listGroups, inList, listGroupId);
                inList = false;
                if (isTableStart(range, i, tableRanges)) {
                    MdTable table = extractTableAt(range, i);
                    if (table != null) {
                        elements.add(table);
                    }
                }
                continue;
            }

            // Handle list items
            if (ListExtractor.isListItem(paragraph)) {
                if (!inList) {
                    listGroupId++;
                    inList = true;
                }
                listGroups.computeIfAbsent(listGroupId, k -> new ArrayList<>()).add(paragraph);
                continue;
            } else {
                flushList(elements, listGroups, inList, listGroupId);
                inList = false;
            }

            // Normal paragraph classification
            MdElement element = classifier.classify(paragraph);
            if (element != null) {
                elements.add(element);
            }
        }

        // Flush any remaining list
        flushList(elements, listGroups, inList, listGroupId);

        return elements;
    }

    private void flushList(List<MdElement> elements, Map<Integer, List<Paragraph>> listGroups,
                           boolean inList, int groupId) {
        if (!inList) return;
        var paragraphs = listGroups.get(groupId);
        if (paragraphs == null || paragraphs.isEmpty()) return;

        boolean ordered = ListExtractor.isOrdered(paragraphs.getFirst());
        var items = ListExtractor.extractItems(paragraphs);
        elements.add(new MdList(ordered, items));
    }

    /**
     * Preprocesses to find all paragraph indices that belong to tables.
     * Returns a set of paragraph indices that are part of tables.
     */
    static Set<Integer> findTableRanges(Range range) {
        var tableIndices = new HashSet<Integer>();
        var tableIterator = new TableIterator(range);
        while (tableIterator.hasNext()) {
            Table table = tableIterator.next();
            int start = table.getStartOffset();
            int end = table.getEndOffset();
            for (int i = 0; i < range.numParagraphs(); i++) {
                Paragraph p = range.getParagraph(i);
                int pStart = p.getStartOffset();
                if (pStart >= start && pStart < end) {
                    tableIndices.add(i);
                }
            }
        }
        return tableIndices;
    }

    private static boolean isTableStart(Range range, int paraIndex, Set<Integer> tableRanges) {
        if (!tableRanges.contains(paraIndex)) return false;
        // It's a table start if the previous paragraph is not in any table range
        return paraIndex == 0 || !tableRanges.contains(paraIndex - 1);
    }

    private static MdTable extractTableAt(Range range, int paraIndex) {
        var tableIterator = new TableIterator(range);
        while (tableIterator.hasNext()) {
            Table table = tableIterator.next();
            int start = table.getStartOffset();
            if (range.getParagraph(paraIndex).getStartOffset() == start) {
                return TableExtractor.extractTable(table);
            }
        }
        return null;
    }

    public record ConversionResult(List<MdElement> elements, Path outputPath) {}
}
