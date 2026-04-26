package com.techie.springai.rag.model;

import java.util.List;

public record RagResponse(String question, String answer, boolean grounded, List<RetrievedChunk> sources) {
}
