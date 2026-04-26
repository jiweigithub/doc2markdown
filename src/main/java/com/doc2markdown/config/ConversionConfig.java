package com.doc2markdown.config;

import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;

public record ConversionConfig(
        Path inputFile,
        Path outputFile,
        Path imageDir,
        boolean extractImages,
        boolean flattenImages,
        Charset encoding,
        int headingH1Min,
        int headingStep,
        boolean verbose
) {
    public static Builder builder() {
        return new Builder();
    }

    public static final class Builder {
        private Path inputFile;
        private Path outputFile;
        private Path imageDir;
        private boolean extractImages = true;
        private boolean flattenImages = false;
        private Charset encoding = StandardCharsets.UTF_8;
        private int headingH1Min = 44;
        private int headingStep = 4;
        private boolean verbose = false;

        private Builder() {}

        public Builder inputFile(Path inputFile) { this.inputFile = inputFile; return this; }
        public Builder outputFile(Path outputFile) { this.outputFile = outputFile; return this; }
        public Builder imageDir(Path imageDir) { this.imageDir = imageDir; return this; }
        public Builder extractImages(boolean extractImages) { this.extractImages = extractImages; return this; }
        public Builder flattenImages(boolean flattenImages) { this.flattenImages = flattenImages; return this; }
        public Builder encoding(Charset encoding) { this.encoding = encoding; return this; }
        public Builder headingH1Min(int headingH1Min) { this.headingH1Min = headingH1Min; return this; }
        public Builder headingStep(int headingStep) { this.headingStep = headingStep; return this; }
        public Builder verbose(boolean verbose) { this.verbose = verbose; return this; }

        public ConversionConfig build() {
            if (inputFile == null) {
                throw new IllegalArgumentException("inputFile is required");
            }
            return new ConversionConfig(inputFile, outputFile, imageDir, extractImages, flattenImages,
                    encoding, headingH1Min, headingStep, verbose);
        }
    }
}
