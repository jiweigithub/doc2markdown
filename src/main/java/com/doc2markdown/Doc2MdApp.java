package com.doc2markdown;

import com.doc2markdown.config.ConversionConfig;
import com.doc2markdown.converter.DocConverter;
import com.doc2markdown.converter.MarkdownRenderer;
import com.doc2markdown.util.FilenameUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import picocli.CommandLine;
import picocli.CommandLine.Command;
import picocli.CommandLine.Option;
import picocli.CommandLine.Parameters;

import java.io.IOException;
import java.nio.charset.Charset;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.concurrent.Callable;

@Command(name = "doc2markdown",
        mixinStandardHelpOptions = true,
        version = "doc2markdown 1.0.0",
        description = "Convert old Word (.doc) binary files to Markdown (.md)")
public class Doc2MdApp implements Callable<Integer> {
    private static final Logger log = LoggerFactory.getLogger(Doc2MdApp.class);

    @Parameters(index = "0", description = "Input .doc file")
    private Path inputFile;

    @Option(names = {"-o", "--output"}, description = "Output .md path (default: <input>.md)")
    private Path outputFile;

    @Option(names = {"-d", "--output-dir"}, description = "Output directory (default: input file directory)")
    private Path outputDir;

    @Option(names = "--image-dir", description = "Image subdirectory name (default: <filename>_images)")
    private String imageDirName;

    @Option(names = "--encoding", description = "Character encoding (default: auto-detect)")
    private String encoding;

    @Option(names = "--heading-h1", description = "H1 minimum font size in half-points (default: 44 = 22pt)")
    private Integer headingH1;

    @Option(names = "--heading-step", description = "Heading size decrement per level in half-points (default: 4 = 2pt)")
    private Integer headingStep;

    @Option(names = "--no-images", description = "Skip image extraction")
    private boolean noImages;

    @Option(names = "--flatten", description = "Save images in the same directory as the .md file")
    private boolean flatten;

    @Option(names = {"-v", "--verbose"}, description = "Verbose logging")
    private boolean verbose;

    public static void main(String[] args) {
        int exitCode = new CommandLine(new Doc2MdApp()).execute(args);
        System.exit(exitCode);
    }

    @Override
    public Integer call() {
        if (verbose) {
            setLogLevelDebug();
        }

        // Validate input
        if (!Files.exists(inputFile)) {
            System.err.println("Error: File not found: " + inputFile);
            return 1;
        }
        if (!isDocFile(inputFile)) {
            System.err.println("Error: Not a .doc file: " + inputFile);
            return 1;
        }

        try {
            // Resolve output path
            Path resolvedOutput = resolveOutputPath();
            Path resolvedImageDir = resolveImageDir(resolvedOutput);

            var configBuilder = ConversionConfig.builder()
                    .inputFile(inputFile)
                    .outputFile(resolvedOutput)
                    .imageDir(resolvedImageDir)
                    .extractImages(!noImages)
                    .flattenImages(flatten)
                    .verbose(verbose);

            if (encoding != null && !encoding.isBlank()) {
                configBuilder.encoding(Charset.forName(encoding));
            }
            if (headingH1 != null) {
                configBuilder.headingH1Min(headingH1);
            }
            if (headingStep != null) {
                configBuilder.headingStep(headingStep);
            }

            ConversionConfig config = configBuilder.build();

            log.info("Converting: {} → {}", inputFile, resolvedOutput);

            DocConverter converter = new DocConverter(config);
            var result = converter.convert(inputFile);

            String markdown = MarkdownRenderer.render(result.elements());
            Files.writeString(resolvedOutput, markdown, config.encoding());

            log.info("Conversion complete: {} ({} elements)", resolvedOutput, result.elements().size());
            return 0;

        } catch (IOException e) {
            System.err.println("Error: " + e.getMessage());
            return 1;
        } catch (IllegalArgumentException e) {
            System.err.println("Error: " + e.getMessage());
            return 1;
        }
    }

    private Path resolveOutputPath() {
        if (outputFile != null) {
            return outputFile;
        }
        if (outputDir != null) {
            return outputDir.resolve(FilenameUtils.replaceExtensionToMd(inputFile).getFileName());
        }
        return FilenameUtils.replaceExtensionToMd(inputFile);
    }

    private Path resolveImageDir(Path output) {
        if (noImages) return null;
        String dirName = (imageDirName != null) ? imageDirName
                : FilenameUtils.baseName(output) + "_images";
        if (flatten) {
            return output.getParent();
        }
        return output.resolveSibling(dirName);
    }

    private static boolean isDocFile(Path path) {
        String name = path.getFileName().toString().toLowerCase();
        return name.endsWith(".doc");
    }

    private static void setLogLevelDebug() {
        ch.qos.logback.classic.Logger root =
                (ch.qos.logback.classic.Logger) LoggerFactory.getLogger(Logger.ROOT_LOGGER_NAME);
        root.setLevel(ch.qos.logback.classic.Level.DEBUG);
    }
}
