package com.doc2markdown.extractor;

import com.doc2markdown.model.MdImage;
import org.apache.poi.hwpf.HWPFDocument;
import org.apache.poi.hwpf.usermodel.CharacterRun;
import org.apache.poi.hwpf.usermodel.Picture;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public final class ImageExtractor {
    private static final Logger log = LoggerFactory.getLogger(ImageExtractor.class);

    private ImageExtractor() {}

    /**
     * Extracts all images from a HWPFDocument and saves them to the given directory.
     * Returns a list of MdImage references with file paths relative to the output directory.
     */
    public static List<MdImage> extractImages(HWPFDocument document, Path imageDir, Path outputDir) {
        var images = new ArrayList<MdImage>();
        var picsTable = document.getPicturesTable();
        int imageIndex = 0;

        try {
            Files.createDirectories(imageDir);
        } catch (IOException e) {
            log.warn("Cannot create image directory: {}", imageDir, e);
            return List.of();
        }

        var range = document.getRange();
        for (int i = 0; i < range.numParagraphs(); i++) {
            var para = range.getParagraph(i);
            for (int j = 0; j < para.numCharacterRuns(); j++) {
                CharacterRun cr = para.getCharacterRun(j);
                if (picsTable.hasPicture(cr)) {
                    try {
                        Picture pic = picsTable.extractPicture(cr, true);
                        imageIndex++;
                        String ext = sanitizeExtension(pic.suggestFileExtension());
                        String fileName = String.format("image_%04d.%s", imageIndex, ext);
                        Path filePath = imageDir.resolve(fileName);
                        Files.write(filePath, pic.getContent());

                        Path relativePath;
                        try {
                            relativePath = outputDir.relativize(filePath);
                        } catch (IllegalArgumentException e) {
                            relativePath = filePath.getFileName();
                        }

                        String altText = "image_" + imageIndex + "_" + ext;
                        images.add(new MdImage(relativePath.toString().replace('\\', '/'), altText));
                    } catch (Exception e) {
                        log.warn("Failed to extract image at paragraph {}: {}", i, e.getMessage());
                    }
                }
            }
        }
        return images;
    }

    private static String sanitizeExtension(String ext) {
        if (ext == null || ext.isBlank()) return "png";
        return switch (ext.toLowerCase()) {
            case "wmf", "emf" -> {
                log.warn("WMF/EMF image format detected, saving as-is: .{}", ext);
                yield ext;
            }
            case "jpg", "jpeg" -> "jpg";
            case "png", "gif", "bmp", "tiff", "tif" -> ext;
            default -> ext;
        };
    }
}
