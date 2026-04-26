package com.techie.springai.rag.service;

import com.techie.springai.rag.config.RagProperties;
import com.techie.springai.rag.model.RagResponse;
import com.techie.springai.rag.model.RetrievedChunk;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.IntStream;

@Service
public class RagService {

    private static final String USER_PROMPT_TEMPLATE = """
            Pertanyaan:
            %s

            Konteks dokumentasi:
            ---------------------
            %s
            ---------------------

            Instruksi jawaban:
            - Gunakan hanya konteks di atas.
            - Jika jawaban tidak ada, katakan: "%s"
            - Akhiri dengan bagian "Sumber:".
            - Untuk setiap sumber, pakai label chunk yang sudah tersedia, misalnya [chunk-001].
            - Jika ada beberapa kemungkinan jawaban, utamakan yang paling kuat dukungannya dari konteks.
            """;

    private final ChatClient chatClient;
    private final VectorStore vectorStore;
    private final RagProperties ragProperties;

    public RagService(ChatModel chatModel, VectorStore vectorStore, RagProperties ragProperties) {
        this.chatClient = ChatClient.create(chatModel);
        this.vectorStore = vectorStore;
        this.ragProperties = ragProperties;
    }

    public RagResponse answer(String question) {
        List<Document> documents = retrieve(question);
        List<RetrievedChunk> retrievedChunks = IntStream.range(0, documents.size())
                .mapToObj(index -> toRetrievedChunk(index, documents.get(index)))
                .toList();

        if (retrievedChunks.isEmpty()) {
            return new RagResponse(question, ragProperties.getNoAnswerMessage(), false, List.of());
        }

        String answer = chatClient.prompt()
                .system(ragProperties.getSystemPrompt())
                .user(buildUserPrompt(question, documents, retrievedChunks))
                .call()
                .content();

        return new RagResponse(question, answer, true, retrievedChunks);
    }

    private List<Document> retrieve(String question) {
        SearchRequest searchRequest = SearchRequest.builder()
                .query(question)
                .topK(ragProperties.getTopK())
                .similarityThreshold(ragProperties.getSimilarityThreshold())
                .build();

        return vectorStore.similaritySearch(searchRequest);
    }

    private String buildUserPrompt(String question, List<Document> documents, List<RetrievedChunk> chunks) {
        String context = IntStream.range(0, documents.size())
                .mapToObj(index -> formatContextBlock(chunks.get(index), documents.get(index)))
                .reduce((left, right) -> left + "\n\n" + right)
                .orElse("");

        return USER_PROMPT_TEMPLATE.formatted(question, context, ragProperties.getNoAnswerMessage());
    }

    private String formatContextBlock(RetrievedChunk chunk, Document document) {
        return """
                [%s]
                label: %s
                score: %s
                metadata: %s
                content:
                %s
                """.formatted(
                chunk.id(),
                chunk.label(),
                formatScore(chunk.score()),
                formatMetadata(chunk.metadata()),
                document.getText()
        );
    }

    private RetrievedChunk toRetrievedChunk(int index, Document document) {
        Map<String, Object> metadata = new LinkedHashMap<>(document.getMetadata());
        String chunkId = "chunk-%03d".formatted(index + 1);
        String label = buildLabel(metadata, chunkId);
        return new RetrievedChunk(
                index + 1,
                chunkId,
                label,
                document.getScore(),
                abbreviate(document.getText(), 320),
                metadata
        );
    }

    private String buildLabel(Map<String, Object> metadata, String chunkId) {
        String documentTitle = stringValue(metadata.get("documentTitle"));
        String filename = stringValue(metadata.get("filename"));
        Object chunkIndex = metadata.get("chunkIndex");

        String title = !documentTitle.isBlank() ? documentTitle : filename;
        if (title.isBlank()) {
            title = "document";
        }

        if (chunkIndex != null) {
            return "%s %s (chunk %s)".formatted(chunkId, title, chunkIndex);
        }

        return "%s %s".formatted(chunkId, title);
    }

    private String formatMetadata(Map<String, Object> metadata) {
        if (metadata.isEmpty()) {
            return "-";
        }

        return metadata.entrySet().stream()
                .map(entry -> entry.getKey() + "=" + entry.getValue())
                .reduce((left, right) -> left + ", " + right)
                .orElse("-");
    }

    private String formatScore(Double score) {
        return score == null ? "-" : "%.4f".formatted(score);
    }

    private String abbreviate(String value, int maxLength) {
        if (value == null || value.length() <= maxLength) {
            return value;
        }
        return value.substring(0, maxLength) + "...";
    }

    private String stringValue(Object value) {
        return value == null ? "" : value.toString();
    }
}
