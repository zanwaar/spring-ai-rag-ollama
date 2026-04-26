package com.techie.springai.rag.ingestion;

import com.techie.springai.rag.config.IngestionProperties;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.document.Document;
import org.springframework.ai.reader.tika.TikaDocumentReader;
import org.springframework.ai.transformer.splitter.TextSplitter;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.IntStream;

@Service
@ConditionalOnProperty(name = "app.ingestion.enabled", havingValue = "true", matchIfMissing = true)
public class DocumentIngestionService implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DocumentIngestionService.class);

    private final IngestionProperties ingestionProperties;
    private final VectorStore vectorStore;

    public DocumentIngestionService(IngestionProperties ingestionProperties, VectorStore vectorStore) {
        this.ingestionProperties = ingestionProperties;
        this.vectorStore = vectorStore;
    }

    @Override
    public void run(String... args) {
        TikaDocumentReader reader = new TikaDocumentReader(ingestionProperties.getResource());
        TextSplitter textSplitter = new TokenTextSplitter();
        List<Document> documents = textSplitter.split(reader.read());
        List<Document> enrichedDocuments = IntStream.range(0, documents.size())
                .mapToObj(index -> enrichDocument(documents.get(index), index))
                .toList();

        log.info("Ingesting {} chunks from {}", enrichedDocuments.size(), ingestionProperties.getResource().getFilename());
        vectorStore.accept(enrichedDocuments);
        log.info("Completed ingesting {}", ingestionProperties.getDocumentTitle());
    }

    private Document enrichDocument(Document document, int index) {
        Map<String, Object> metadata = new LinkedHashMap<>(document.getMetadata());
        metadata.put("documentTitle", ingestionProperties.getDocumentTitle());
        metadata.put("filename", ingestionProperties.getResource().getFilename());
        metadata.put("source", ingestionProperties.getResource().getDescription());
        metadata.put("product", ingestionProperties.getProduct());
        metadata.put("version", ingestionProperties.getVersion());
        metadata.put("language", ingestionProperties.getLanguage());
        metadata.put("chunkIndex", index + 1);

        return document.mutate()
                .metadata(metadata)
                .build();
    }
}
