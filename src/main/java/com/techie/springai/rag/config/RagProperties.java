package com.techie.springai.rag.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app.rag")
public class RagProperties {

    private static final String DEFAULT_NO_ANSWER_MESSAGE =
            "Saya tidak menemukan jawaban yang didukung dokumen yang tersedia.";

    private static final String DEFAULT_SYSTEM_PROMPT = """
            Anda adalah Documentation Assistant untuk dokumentasi Spring.
            Jawab HANYA dari konteks yang diberikan.
            Jangan mengarang.
            Jika konteks tidak cukup, jawab:
            "Saya tidak menemukan jawaban yang didukung dokumen yang tersedia."

            Aturan:
            - Prioritaskan fakta yang eksplisit di dokumen.
            - Jika ada konflik antar-potongan konteks, jelaskan konflik itu.
            - Jika pertanyaan prosedural, jawab langkah demi langkah.
            - Jika pertanyaan definisional, beri definisi singkat lalu detail penting.
            - Jangan menyebut nama model.
            - Jangan mengklaim telah membaca sumber lain di luar konteks.
            """;

    private int topK = 5;
    private double similarityThreshold = 0.0;
    private String noAnswerMessage = DEFAULT_NO_ANSWER_MESSAGE;
    private String systemPrompt = DEFAULT_SYSTEM_PROMPT;

    public int getTopK() {
        return topK;
    }

    public void setTopK(int topK) {
        this.topK = topK;
    }

    public double getSimilarityThreshold() {
        return similarityThreshold;
    }

    public void setSimilarityThreshold(double similarityThreshold) {
        this.similarityThreshold = similarityThreshold;
    }

    public String getNoAnswerMessage() {
        return noAnswerMessage;
    }

    public void setNoAnswerMessage(String noAnswerMessage) {
        this.noAnswerMessage = noAnswerMessage;
    }

    public String getSystemPrompt() {
        return systemPrompt;
    }

    public void setSystemPrompt(String systemPrompt) {
        this.systemPrompt = systemPrompt;
    }
}
