package com.techie.springai.rag.model;

import java.util.Map;

public record RetrievedChunk(
        int rank,
        String id,
        String label,
        Double score,
        String excerpt,
        Map<String, Object> metadata
) {
}
