package com.techie.springai.rag;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

import com.techie.springai.rag.config.IngestionProperties;
import com.techie.springai.rag.config.RagProperties;

@SpringBootApplication
@EnableConfigurationProperties({RagProperties.class, IngestionProperties.class})
public class SpringAiRagTutorialApplication {

    public static void main(String[] args) {
        SpringApplication.run(SpringAiRagTutorialApplication.class, args);
    }
}
