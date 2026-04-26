package com.techie.springai.rag;

import org.junit.jupiter.api.Test;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;

@SpringBootTest(properties = {
        "spring.autoconfigure.exclude=org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration,org.springframework.ai.autoconfigure.vectorstore.pgvector.PgVectorStoreAutoConfiguration,org.springframework.ai.autoconfigure.ollama.OllamaAutoConfiguration,org.springframework.ai.autoconfigure.openai.OpenAiAutoConfiguration",
        "app.ingestion.enabled=false"
})
class SpringAiRagTutorialApplicationTests {

    @MockBean
    ChatModel chatModel;

    @MockBean
    VectorStore vectorStore;

    @Test
    void contextLoads() {
    }

}
