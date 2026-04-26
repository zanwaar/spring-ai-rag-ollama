# Spring Boot Documentation RAG with Ollama and PGVector

Proyek ini sekarang diarahkan mengikuti baseline di `riset.md`: `Spring AI` sebagai abstraction layer, `Ollama` untuk chat dan embedding lokal, dan `PGVector` untuk retrieval. Fokusnya adalah assistant dokumentasi Spring Boot yang grounded ke dokumen, bukan jawaban generatif bebas.

Provider chat bisa diganti lewat Spring profile:
- `ollama`: chat + embedding lokal di Ollama
- `deepseek`: chat di DeepSeek, embedding lokal di Ollama

## Features

- `Spring AI + Ollama + PGVector`
- Retrieval manual dengan `topK` dan `similarityThreshold` yang bisa dikonfigurasi
- Prompt grounding dengan no-answer contract
- Ingestion PDF dengan metadata chunk untuk sumber/citation
- Endpoint debug untuk melihat chunk hasil retrieval
- Default corpus: `spring-boot-reference.pdf`

## Architecture

### RAG Architecture
![RAG Architecture](screenshots/rag_architecture.png)

### Document Ingestion Pipeline
![Document Ingestion Pipeline](screenshots/document_ingestion_pipeline.png)

## Prerequisites

- Java 21
- Docker and Docker Compose
- Ollama
- Maven

## Setup Instructions

1. **Start PGVector**
   ```bash
   docker compose up -d
   ```

2. **Pull Ollama models manually**
   ```bash
   ollama pull qwen2.5:7b-instruct
   ollama pull nomic-embed-text
   ```
   Auto-pull sengaja tidak dipakai saat startup aplikasi.

3. **Untuk mode DeepSeek, export API key**
   ```bash
   export DEEPSEEK_API_KEY=your-deepseek-key
   ```

4. **Build**
   ```bash
   ./mvnw clean install
   ```

## Running the Application

1. **Run dengan Ollama**
   ```bash
   ./mvnw spring-boot:run
   ```

2. **Run dengan DeepSeek**
   ```bash
   ./mvnw spring-boot:run -Dspring-boot.run.profiles=deepseek
   ```

   Default embedding untuk profile ini:
   - `OLLAMA_EMBEDDING_MODEL=nomic-embed-text`
   - `OLLAMA_EMBEDDING_DIMENSIONS=768`

   Kalau ingin ganti model embedding Ollama:
   ```bash
   export OLLAMA_EMBEDDING_MODEL=nomic-embed-text
   export OLLAMA_EMBEDDING_DIMENSIONS=768
   ```

3. Saat startup aplikasi akan:
   - Menginisialisasi schema PGVector
   - Membaca `src/main/resources/pdf/spring-boot-reference.pdf`
   - Memecah dokumen menjadi chunk dan menyimpannya ke vector store

## Usage

Tanya assistant:

```bash
curl -X POST http://localhost:8080/api/chat \
     -H "Content-Type: text/plain" \
     -d "What is Spring Boot?"
```

Lihat retrieval debug:

```bash
curl -X POST http://localhost:8080/api/chat/debug \
     -H "Content-Type: text/plain" \
     -d "What is Spring Boot?"
```

## Technical Details

- Chat model default: `qwen2.5:7b-instruct`
- Embedding model default: `nomic-embed-text`
- Profile default: `ollama`
- Profile alternatif: `deepseek`
- Embedding profile `deepseek` default: `nomic-embed-text`
- Vector index default: `hnsw`
- Distance metric default: `cosine-distance`
- Embedding dimension default: `768`
- Retrieval default: `topK=5`, `similarityThreshold=0.0`

## Project Structure

- `ChatController`: endpoint chat dan debug retrieval
- `RagService`: retrieval + prompt grounding + answer generation
- `DocumentIngestionService`: ingest PDF dan enrich metadata chunk
- `application.properties`: konfigurasi Ollama, PGVector, ingestion, dan RAG
- `riset.md`: baseline keputusan teknis proyek

## Troubleshooting

1. Pastikan Ollama aktif di `http://localhost:11434`
2. Pastikan model `qwen2.5:7b-instruct` dan `nomic-embed-text` sudah dipull
3. Untuk profile `deepseek`, pastikan `DEEPSEEK_API_KEY` tersedia di shell
4. Untuk profile `deepseek`, jika mengganti `OLLAMA_EMBEDDING_MODEL` atau `OLLAMA_EMBEDDING_DIMENSIONS`, reset data PGVector lalu ingest ulang
5. Jika ingest ulang dokumen berkali-kali, database lama sebaiknya dibersihkan agar chunk tidak dobel

Reset cepat tanpa hapus volume Docker:
```bash
APP_VECTORSTORE_RESET=true ./mvnw spring-boot:run -Dspring-boot.run.profiles=deepseek
```
Jalankan sekali saja, lalu start normal lagi tanpa `APP_VECTORSTORE_RESET`.

## Dependencies

- Spring Boot 3.4.3
- Spring AI 1.0.0-M6
- Ollama Spring Boot Starter
- PGVector
- Apache Tika
