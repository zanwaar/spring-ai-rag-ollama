# Riset Mendalam untuk Spring Boot RAG Documentation Assistant

## Ringkasan eksekutif

Untuk MVP **Spring Boot Reference Documentation Assistant** dengan **Training Studio**, kombinasi paling masuk akal adalah memakai entity["organization","Spring","software company"] `Spring AI` sebagai abstraction layer, entity["organization","Ollama","local ai runtime"] untuk inference lokal, dan `PgVectorStore` di atas entity["organization","GitHub","software platform"]-hosted `pgvector`/Postgres sebagai vector store. Alasan utamanya praktis: dokumentasi resmi `Spring AI` sudah menyediakan integrasi native untuk chat model, embedding model, RAG advisor, evaluators, `PgVectorStore`, `Docker Compose`, dan `Testcontainers`; `Ollama` menyediakan endpoint lokal stabil di `http://localhost:11434/api`; dan `pgvector` memberi exact search, HNSW, IVFFlat, plus filtering SQL yang sangat cocok untuk aplikasi dokumentasi teknis. citeturn10search5turn33view1turn33view2turn33view3turn8view0turn36view1

Dari sisi starter code, repo yang paling bernilai bukan satu repo tunggal, melainkan **kombinasi referensi**: repo course milik entity["people","Siva Prasad Reddy","spring developer educator"] untuk jalur belajar bertahap; repo milik entity["people","Thomas Vitale","spring ai educator"] untuk pola ingestion, RAG flow, observability, dan use case yang lebih matang; serta repo milik entity["people","Dan Vega","spring developer advocate"] sebagai nenek moyang konseptual “Spring Boot docs assistant”. Untuk starter yang paling dekat dengan stack yang Anda minta, repo `spring-ai-rag-ollama` paling cepat diadaptasi karena sudah memakai Spring AI + Ollama + PGVector + PDF ingestion untuk dokumentasi Spring Boot. citeturn18view0turn25view4turn22view0turn18view3turn30search0

Keputusan teknis paling penting untuk MVP ada tiga. Pertama, **pilih embedding dimension yang aman untuk HNSW pada `vector` biasa**, yaitu `<= 2000`, karena dokumentasi `Spring AI` dan `pgvector` sama-sama menegaskan limit HNSW untuk tipe `vector`; akibatnya model embedding berdimensi 2560 atau 4096 tidak cocok untuk schema default `PgVectorStore` tanpa custom schema atau `halfvec`. Kedua, **jangan mengandalkan auto-pull model di production**, karena dokumentasi `Spring AI` untuk Ollama menyebut auto-pull dapat memperlambat startup dan memang tidak direkomendasikan untuk production. Ketiga, **mulai retrieval tanpa threshold agresif**, log distribusi skor di Training Studio, lalu baru kalibrasi `topK` dan `similarityThreshold` berdasarkan dataset Anda sendiri. citeturn8view0turn36view0turn33view0turn32search1turn32search4

Untuk corpus dokumentasi Spring Boot yang dominan berbahasa Inggris, pilihan embedding yang paling aman untuk MVP adalah `nomic-embed-text` atau `embeddinggemma`; bila Anda butuh multilingual yang lebih kuat dan dimensi yang bisa diatur, `Qwen3-Embedding-0.6B` menarik, tetapi jangan langsung lompat ke varian `4B/8B` bila Anda masih memakai schema default `PgVectorStore`. Ada satu nuansa penting: dokumentasi Nomic menyebut `nomic-embed-text-v1.5` mendukung konteks 8192 token, tetapi halaman model `Ollama` untuk `nomic-embed-text` yang saya temukan menampilkan jendela konteks 2K. Untuk deployment berbasis Ollama, anggap **window yang diumumkan oleh Ollama** sebagai batas operasional sampai Anda membuktikan konfigurasi yang lebih besar secara lokal. citeturn34view2turn33view5turn34view4turn34view3

## Repositori GitHub prioritas

Repositori di bawah saya prioritaskan berdasarkan tiga kriteria: kedekatan dengan stack target Anda, nilai belajar untuk tim Java/Spring, dan kematangan pola desain yang bisa diangkat langsung ke MVP. citeturn18view0turn18view1turn18view2turn18view3turn22view0turn23view0

| Prioritas | Repository | Deskripsi singkat | Kelebihan utama | Kekurangan utama | Modul / file yang paling relevan | Lisensi | Bukti |
|---|---|---|---|---|---|---|---|
| Sangat tinggi | `spring-projects/spring-ai-examples` | Kumpulan contoh **resmi** untuk `Spring AI`; berguna sebagai referensi API, advisor, prompt patterns, MCP, dan testing. | Sumber paling dekat dengan API resmi; struktur contoh luas; ada folder `advisors`, `integration-testing`, `prompt-engineering`, `model-context-protocol`; aktivitas repo menunjukkan CI dengan layanan `pgvector` dan `Ollama`. | Bukan starter repo tunggal untuk “docs assistant”; perlu merakit beberapa contoh. | `advisors/`, `integration-testing/`, `prompt-engineering/prompt-engineering-patterns`, `model-context-protocol/` | Berkas-berkas proyek memuat header Apache 2.0; verifikasi lisensi repo tetap disarankan sebelum forking internal. | citeturn18view1turn19search4turn27search0 |
| Sangat tinggi | `ThomasVitale/llm-apps-java-spring-ai` | Reference repo paling lengkap untuk Java + Spring AI, termasuk ingestion, RAG, memory, observability, dan use cases berbasis Ollama + PGVector. | Sangat kaya pola nyata; ada `rag-naive`, `rag-advanced`, document readers, splitters, observability vector store, dan use case `question-answering`. | Lebih “lab/workshop style” daripada starter CRUD sederhana; butuh seleksi modul. | `data-ingestion:document-readers:*`, `data-ingestion:document-transformers:*`, `rag:rag-sequential:rag-naive`, `rag:rag-sequential:rag-advanced`, `patterns:memory:memory-jdbc`, `observability:vector-stores:observability-vector-stores-pgvector`, `use-cases:question-answering` | Apache-2.0 | citeturn25view4turn20view0 |
| Sangat tinggi | `sivaprasadreddy/sivalabs-spring-ai-course` | Repo course yang berjenjang dari chat dasar sampai RAG, tool calling, memory, dan MCP. | Kurva belajar sangat ramah; modulnya terpisah jelas; mudah dipakai untuk latihan tim atau studio internal. | Tidak fokus penuh pada “documentation assistant”; Anda tetap perlu menambahkan evaluation & feedback loop sendiri. | `03-chat-ollama`, `05-prompt-templates`, `07-chat-memory`, `08-rag-vector-store`, `09-tool-calling`, `compose.yml`, `db.sql`, `http-requests.http` | Apache-2.0 | citeturn18view0turn19search3 |
| Tinggi | `SaiUpadhyayula/spring-ai-rag-ollama` | Starter tercepat yang paling dekat dengan stack target: Spring AI + Ollama + PGVector + PDF Spring Boot docs. | Hampir 1:1 dengan target Anda; sudah punya `ChatController`, `DocumentIngestionService`, `application.properties`, `compose.yml`, dan alur ingest otomatis. | Bergantung pada versi milestone yang lebih lama; belum tampak lapisan evaluasi, feedback, atau training studio. | `ChatController`, `DocumentIngestionService`, `application.properties`, `compose.yml` | Lisensi tidak tampak pada halaman repo yang saya akses; cek sebelum reuse. | citeturn18view3turn30search0 |
| Tinggi | `danvega/sbdocs` | Demo “Spring Boot Reference Documentation Assistant” berbasis RAG; sangat dekat secara konsep dengan target produk Anda. | Nama dan problem statement sama; bagus untuk memahami pengalaman pengguna akhir dan alur assistant dokumentasi. | Menggunakan OpenAI, bukan Ollama; starter lama dan tipis. | `src/`, `compose.yaml`, `pom.xml` | Lisensi tidak tampak pada halaman repo yang saya akses; cek sebelum reuse. | citeturn22view0 |
| Menengah-tinggi | `spring-projects/spring-ai` | Source framework utama; penting untuk membaca API, builder, evaluator, vector store, serta compatibility matrix. | Sumber kebenaran untuk API dan perilaku framework; repo menyatakan cabang `1.1.x` untuk Spring Boot `3.5.x` dan `2.x.x` main branch untuk Spring Boot `4.x`. | Bukan starter repo aplikasi. | kelas / modul framework terkait `PgVectorStore`, advisors, evaluators, embeddings, docs & tests | Apache-style project; gunakan terutama sebagai source-of-truth API | citeturn16search3turn8view0 |
| Menengah | `spring-petclinic/spring-petclinic-ai` | Contoh aplikasi Spring lengkap dengan chatbot AI, UI, docker-compose, dan bahkan `k8s/`. | Sangat berguna untuk pola aplikasi produksi: UX, packaging, ops, lokal dev, dan integrasi chatbot ke aplikasi nyata. | Tidak memakai Ollama/pgvector sebagai jalur utama; lebih cocok untuk pola aplikasi, bukan starter RAG docs persis. | `src/`, `docker-compose.yml`, `k8s/`, `build.gradle`, `pom.xml` | Apache-2.0 | citeturn23view0turn25view6 |
| Menengah | `senoritadeveloper01/nils-spring-ai` | Sample dengan RAG, advisors, stateful chat, function calling, dan structured output. | Berguna sebagai referensi fitur “studio” dan orchestration lebih kaya dari starter minimal. | Versi framework lebih tua; repo kecil; bukan docs assistant murni. | folder `postman`, referensi proyek di README, fitur advisor/memory/tool-output | MIT | citeturn18view4turn25view2 |

Dua repo tambahan yang layak sebagai “cadangan referensi” adalah `benayat/rag-with-spring-ai` karena eksplisit menyebut stack `nomic + mistral + pgvector + ollama`, dan repo `pgvector/pgvector` sendiri karena README-nya adalah sumber primer terbaik untuk tuning index, scan behavior, dan operator distance. Namun saya menempatkan keduanya di luar delapan besar karena yang pertama terlalu tipis dari sisi maturity, dan yang kedua bukan starter aplikasi Spring. citeturn18view5turn36view1

**Rekomendasi praktis:** untuk membangun MVP, mulai dari **struktur belajar** repo Siva, **angkat pola RAG/ingestion/observability** dari repo Thomas, lalu **copy problem framing** dari `sbdocs` dan starter Ollama-PGVector dari `spring-ai-rag-ollama`. Itu memberi keseimbangan terbaik antara kecepatan, kualitas desain, dan kesesuaian stack. citeturn18view0turn25view4turn22view0turn30search0

## Dokumentasi resmi yang wajib dijadikan baseline

Jika Anda ingin tim bergerak cepat tanpa berdebat soal “best practice versi blog”, gunakan tabel berikut sebagai baseline reading order. Setiap item di bawah adalah sumber primer atau dokumentasi resmi yang paling langsung relevan dengan solusi Anda. citeturn10search5turn33view3turn36view1turn35view0

| Komponen | Dokumen resmi yang harus dibaca | Fokus utama | Sumber |
|---|---|---|---|
| Spring AI core | Reference docs `Introduction`, `Chat Client API`, `Prompts`, `Advisors`, `RAG`, `ETL Pipeline`, `Testing/Evaluation` | API dasar, advisors, template prompt, evaluators, ETL, portability provider | citeturn10search5turn9view4turn9view3turn9view5turn9view0turn9view1turn9view2 |
| Spring AI + Ollama | `Ollama Chat` dan `Ollama Embeddings` | dependency, `base-url`, model options, context window, auto-pull, embedding integration | citeturn33view1turn33view2turn33view0 |
| Spring AI + pgvector | `PGvector` reference | schema init, dimensions, HNSW/IVFFlat, distance type, batching, filter expression | citeturn8view0 |
| Ollama docs | `API Introduction`, `Embeddings`, `CLI`, `Pull a model`, model library pages | endpoint lokal, embed API, model pull, daftar model, operational defaults | citeturn33view3turn33view4turn6search3turn6search9turn33view5turn33view6 |
| `nomic-embed-text` | Nomic text embedding docs + Ollama model page | dimensi, context length upstream, task types, perbedaan operational window di Ollama | citeturn34view2turn33view5 |
| Apache Tika | Home, supported formats, configuration | dukungan banyak format, parser/detector, custom parser selection | citeturn35view0turn35view1turn35view2 |
| Spring Boot ops/dev | Docker Compose, Development-time Services, Testcontainers | local dev dependencies, compose-based startup, integration tests | citeturn31search0turn31search2turn31search5turn31search7turn31search3 |

Catatan versioning yang penting: repo `spring-projects/spring-ai` menyatakan bahwa cabang `Spring AI 1.1.x` selaras dengan Spring Boot `3.5.x`, sedangkan main branch `2.x.x` ditujukan ke Spring Boot `4.x`. Untuk MVP yang fokus eksekusi, saya menyarankan memakai **versi stabil 1.1.x** dan menghindari pindah ke jalur major berikutnya terlalu awal. citeturn16search3turn8view0

## Praktik terbaik ingestion, embedding, pgvector, dan retrieval

### Strategi ingestion yang paling aman

Untuk corpus dokumentasi, prioritas utama adalah **menjaga struktur dokumen** sebanyak mungkin sebelum embedding. Dokumentasi `Spring AI` memberi beberapa reader yang tepat: `MarkdownDocumentReader` mempertahankan header sebagai metadata dan bisa memisah konten dengan horizontal rules, `PagePdfDocumentReader` memecah PDF per halaman, `ParagraphPdfDocumentReader` memanfaatkan katalog/TOC PDF bila tersedia, sedangkan `TikaDocumentReader` membuka jalan ke format umum seperti PDF, DOCX, PPTX, dan HTML. Di sisi lain, `Apache Tika` sendiri menegaskan bahwa toolkit ini bisa mendeteksi dan mengekstrak teks/metadata dari lebih dari seribu jenis file. citeturn37view0turn35view0

Dari situ, praktik MVP yang paling rasional adalah: **pakai sumber paling terstruktur yang Anda miliki**. Bila dokumentasi tersedia dalam Markdown/HTML/Asciidoc, ingest itu lebih dulu. Bila hanya tersedia PDF, mulai dengan `ParagraphPdfDocumentReader` untuk dokumen yang punya catalog/TOC; bila hasilnya buruk, fallback ke page-based PDF reader atau Tika. Untuk Training Studio, simpan juga hash dokumen, versi dokumen, filename, page/section, dan timestamp ingest agar Anda bisa membandingkan hasil sebelum dan sesudah re-ingestion. Rekomendasi ini merupakan inferensi langsung dari perilaku reader resmi `Spring AI` dan kemampuan metadata extraction Tika. citeturn37view0turn35view2

Struktur metadata minimum yang saya sarankan untuk setiap chunk adalah:

- `doc_id`
- `source_uri`
- `filename`
- `doc_type`
- `product`
- `version`
- `section_title`
- `heading_path`
- `page_number`
- `language`
- `content_hash`
- `ingestion_job_id`

Alasannya sederhana: `PgVectorStore` mendukung metadata filtering lintas backend, dan dokumentasi `Spring AI` menunjukkan filter expression dapat dipakai langsung saat similarity search. Semakin baik metadata Anda, semakin mudah membangun query yang presisi dan evaluasi yang dapat diaudit. citeturn8view0turn32search4

### Chunking yang cocok untuk dokumentasi teknis

Dokumentasi `Spring AI` menyebut `TokenTextSplitter` memakai encoding `CL100K_BASE`, merekomendasikan builder pattern, dan secara default memiliki `chunkSize=800`, `minChunkSizeChars=350`, `minChunkLengthToEmbed=5`, serta memelihara metadata dari dokumen asal ke semua chunk turunannya. Splitter ini juga berusaha memecah pada batas tanda baca agar chunk tetap semantik, bukan sekadar potong kasar berdasarkan token. citeturn37view0

Untuk **dokumentasi referensi teknis**, saya menyarankan pola chunking dua tahap:

1. **Structural split dulu** berdasarkan heading / paragraph / page.
2. **Token split kedua** hanya bila unit struktural tadi masih terlalu panjang.

Mulailah dengan target sekitar **600–1000 token** per chunk untuk dokumen referensi, lalu bandingkan perilaku retrieval terhadap tiga tipe pertanyaan: definisional, prosedural, dan troubleshooting. Bila jawaban sering kehilangan konteks, chunk terlalu kecil; bila retrieval sering membawa paragraf campur-aduk dari beberapa topik, chunk terlalu besar. Nilai awal paling aman tetap default `TokenTextSplitter` resmi, lalu kalibrasi pakai dataset evaluasi Anda. citeturn37view0

### Perbandingan model embedding untuk MVP

Tabel di bawah menyorot model yang paling masuk akal untuk stack Ollama/Spring AI saat ini.

| Model | Dimensi / window | Karakter utama | Kelebihan | Risiko / catatan | Rekomendasi MVP | Sumber |
|---|---|---|---|---|---|---|
| `nomic-embed-text-v1.5` | Upstream: 768 default, bisa 512/256/128/64; upstream context 8192. Di Ollama page yang saya akses: 274MB, context 2K. | Fokus retrieval/similarity/classification. | Sangat cocok untuk corpus English docs; dimensi aman untuk `pgvector` HNSW default; footprint kecil di Ollama. | Ada perbedaan antara context window upstream Nomic dan yang diumumkan Ollama; treat Ollama as operational truth sampai tervalidasi. | **Pilihan default terbaik** untuk MVP docs assistant berbasis English corpus. | citeturn34view2turn33view5 |
| `embeddinggemma-300m` | 768 default; 512/256/128 via MRL; context 2048 | Model embedding ringan dari Google, multilingual. | Ringan, fleksibel, cocok untuk perangkat lebih terbatas; multilingual. | Context lebih pendek dari Nomic upstream/Qwen3; ekosistem retrieval prompt tidak sejelas mxbai. | Pilihan baik bila Anda butuh footprint ringan + multilingual. | citeturn34view4turn33view4 |
| `Qwen3-Embedding-0.6B` | Hingga 1024 dim; output custom 32–1024; context 32K | Multilingual 100+ bahasa, instruction-aware, MRL support. | Sangat fleksibel; bagus untuk roadmap multi-bahasa dan query instructions. | Lebih berat dari MiniLM/Nomic; perlu disiplin mengatur dimensi agar tetap sederhana di schema default. | Pilihan bagus bila Anda ingin **jalur naik kelas** tanpa mengganti keluarga model. | citeturn34view3turn14search0 |
| `all-MiniLM-L6-v2` | 384 dim; truncation default >256 word pieces | Sentence transformer ringan untuk semantic search. | Paling hemat untuk CPU/dev box; dimensi kecil sekali. | Window pendek; kurang ideal untuk chunk panjang dan dokumen teknis besar. | Pilihan fallback untuk laptop sangat terbatas. | citeturn34view1turn33view4 |
| `mxbai-embed-large` | Model card menunjukkan dukungan `truncate_dim` dan retrieval prompt khusus query | Kuat untuk retrieval English. | Kinerja bagus; cocok untuk retrieval prompt-query style. | Anda perlu disiplin prompt query (“Represent this sentence…”), dan tentukan dimensi deployment dengan jelas. | Bagus untuk eksperimen lanjutan setelah MVP stabil. | citeturn33view6turn34view0 |

**Kesimpulan embedding:** untuk MVP Anda, saya akan memilih **`nomic-embed-text`** dulu jika fokusnya dokumentasi Spring Boot / Spring AI berbahasa Inggris. Jika sejak awal Anda ingin corpus multilingual, `Qwen3-Embedding-0.6B` adalah upgrade path paling menarik asalkan Anda batasi output dimensi ke nilai yang masih ramah `pgvector`. citeturn34view2turn34view3turn33view5

### Schema dan indexing `pgvector`

Dokumentasi `Spring AI` untuk `PgVectorStore` menunjukkan schema minimal yang membuat `vector_store(id, content, metadata, embedding)` dan index HNSW dengan `vector_cosine_ops`; dokumentasi itu juga menegaskan bahwa Anda harus mengganti `1536` dengan dimensi embedding yang sebenarnya, dan bahwa HNSW pada `pgvector` mendukung maksimum **2000 dimensi** untuk tipe `vector`. README `pgvector` menambahkan bahwa HNSW memberi trade-off query performance yang lebih baik daripada IVFFlat, tapi build time lebih lambat dan memory lebih besar; sebaliknya IVFFlat lebih cepat dibangun dan lebih hemat memori, tetapi recall/speed trade-off biasanya kalah dari HNSW. citeturn8view0turn36view0

Implikasinya sangat praktis:

- Jika Anda ingin **MVP paling sederhana**, pakai **HNSW + cosine**.
- Pastikan embedding dimension `<= 2000`.
- Jika Anda tergoda memakai model 2560/4096 dimensi, **jangan** mengandalkan schema default `PgVectorStore`; pilih model berdimensi lebih kecil, lakukan truncation/MRL, atau pindah ke `halfvec` dengan custom SQL/native client. citeturn8view0turn36view0

Contoh schema awal yang rasional untuk Training Studio:

```sql
create extension if not exists vector;
create extension if not exists hstore;
create extension if not exists "uuid-ossp";

create table if not exists document_chunks (
  id uuid primary key default uuid_generate_v4(),
  doc_id uuid not null,
  source_uri text,
  filename text,
  product text,
  version text,
  section_title text,
  heading_path text,
  page_number int,
  language text,
  content text not null,
  metadata jsonb not null,
  embedding vector(768),
  created_at timestamptz not null default now()
);

create index if not exists idx_document_chunks_embedding_hnsw
  on document_chunks using hnsw (embedding vector_cosine_ops);

create index if not exists idx_document_chunks_product_version
  on document_chunks(product, version);
```

Schema di atas adalah adaptasi praktis dari schema minimal `Spring AI` + praktik filter `pgvector`; untuk produksi, saya lebih suka migration tool seperti Flyway/Liquibase daripada `initialize-schema=true` jangka panjang. `Spring AI` sendiri menegaskan bahwa schema initialization kini **opt-in**, bukan default. citeturn8view0

### Tuning retrieval

`SearchRequest` di `Spring AI` mendukung `topK`, `similarityThreshold`, dan metadata filter. Dokumentasi API menyatakan threshold berada pada skala `0.0–1.0`, dengan `0.0` berarti menerima semua skor dan `1.0` berarti exact match; yang sangat penting, threshold ini diterapkan sebagai **post-processing di sisi client**. Dokumentasi `pgvector` juga menambahkan bahwa untuk approximate index + filter, Anda mungkin harus menaikkan `hnsw.ef_search` atau memakai partial/exact indexes di kolom filter agar hasil tidak “habis tersaring” setelah scan ANN. citeturn32search1turn32search8turn36view0

Nilai awal yang saya sarankan:

| Parameter | Start value | Kapan diubah |
|---|---:|---|
| `topK` untuk answer generation | 5 | Naikkan ke 8–10 jika jawaban sering “kurang konteks” |
| `topK` untuk Training Studio diagnostics | 10–20 | Turunkan jika UI terlalu bising |
| `similarityThreshold` | 0.0 dulu | Set ke 0.70–0.85 hanya setelah Anda melihat distribusi skor nyata |
| `distanceType` | `COSINE_DISTANCE` | Ganti hanya jika embedding Anda dinormalisasi dan Anda ingin optimasi khusus |
| `indexType` | `HNSW` | Ganti ke `IVFFlat` jika corpus sangat besar dan Anda perlu build time lebih cepat |

Nilai `0.70–0.85` di atas adalah **heuristik operasional**, bukan angka resmi vendor; justru karena threshold client-side dan perilaku skor bergantung pada model + corpus, kalibrasi terbaik harus dilakukan lewat eval set Anda sendiri. citeturn8view0turn32search1turn36view0

## Template prompt dan aturan safety

Dokumentasi RAG `Spring AI` menunjukkan bahwa custom prompt untuk `QuestionAnswerAdvisor` harus memuat placeholder `query` dan `question_answer_context`, dan contoh resmi juga sudah menekankan dua aturan dasar: jika jawaban tidak ada di konteks, katakan tidak tahu; dan hindari frasa seperti “berdasarkan konteks yang diberikan”. Dokumentasi prompt `Spring AI` sendiri menjelaskan bahwa `PromptTemplate` memakai `TemplateRenderer` dan dapat disesuaikan delimiting syntax-nya bila Anda ingin menghindari konflik dengan JSON. Sementara itu guide prompt engineering `Spring AI` menegaskan bahwa suhu rendah (`temperature` rendah) lebih baik untuk keluaran yang deterministik dan faktual. citeturn9view0turn9view3turn11view0

Template system prompt yang saya rekomendasikan untuk MVP:

```text
SYSTEM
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
```

Template RAG user/context yang saya rekomendasikan:

```text
{query}

Konteks dokumentasi:
---------------------
{question_answer_context}
---------------------

Instruksi jawaban:
- Gunakan hanya konteks di atas.
- Jika jawaban tidak ada, katakan tidak tahu.
- Sertakan daftar sumber memakai format:
  Sumber:
  - [doc_id#chunk_id] judul/section
- Jika ada beberapa kemungkinan jawaban, urutkan dari yang paling kuat dukungannya.
```

Untuk pertanyaan dokumentasi, saya akan menetapkan `temperature` rendah, misalnya `0.1–0.2`, dan membatasi output menjadi format yang konsisten. Bila Anda ingin output tipe-safe untuk Studio atau API, dokumentasi `Spring AI` menyarankan memanfaatkan `.entity()` dan structured output agar respons bisa diparsing langsung ke DTO Java. citeturn11view0turn9view4

Aturan safety dan consistency yang sebaiknya dibakukan di prompt contract:

- **No-answer contract** yang eksplisit.
- **Citation contract**: setiap jawaban harus menyebut chunk/sumber internal.
- **Conflict contract**: jika dua chunk bertentangan, model tidak boleh “merata-ratakan”.
- **Grounding contract**: jangan menjawab di luar retrieved context untuk mode factual QA.
- **Tool contract**: bila nanti Anda menambah tools, ingat bahwa model hanya meminta tool; aplikasi Anda yang mengeksekusi. Ini penting untuk keamanan dan audit. citeturn10search8turn9view0

## Pola Training Studio dan loop evaluasi

### Kenapa Training Studio perlu berdiri sendiri

Kalau Anda hanya membuat endpoint `/chat`, Anda akan cepat bisa demo, tetapi lambat belajar. Dokumentasi evaluasi `Spring AI` menyediakan `RelevancyEvaluator` dan `FactCheckingEvaluator`, dan guide `LLM-as-a-Judge` Spring menjelaskan bahwa metrik tradisional seperti BLEU/ROUGE tidak cukup untuk respons LLM yang bernuansa dan kontekstual. Di sisi lain, `MLflow` sekarang punya kemampuan resmi untuk evaluasi dan monitoring LLM/agent serta custom scorers. Artinya, Training Studio Anda sebaiknya menjadi tempat untuk merekam **retrieval set, prompt version, model version, feedback manusia, dan hasil evaluasi otomatis** dalam satu jejak yang sama. citeturn9view2turn10search4turn38search3turn38search11

### Schema basis data yang saya sarankan

Di luar tabel chunk/vector, buat tabel berikut:

- `documents`
- `document_chunks`
- `ingestion_jobs`
- `chat_sessions`
- `chat_turns`
- `retrieval_traces`
- `feedback_items`
- `prompt_versions`
- `eval_datasets`
- `eval_cases`
- `eval_runs`
- `eval_results`

Bentuk ringkasnya:

```sql
create table documents (
  id uuid primary key,
  source_uri text not null,
  filename text,
  product text,
  version text,
  checksum text,
  status text not null,
  created_at timestamptz not null,
  updated_at timestamptz not null
);

create table ingestion_jobs (
  id uuid primary key,
  document_id uuid references documents(id),
  status text not null,
  reader_type text not null,
  chunk_count int,
  error_message text,
  started_at timestamptz,
  finished_at timestamptz
);

create table chat_sessions (
  id uuid primary key,
  user_id text,
  started_at timestamptz not null
);

create table chat_turns (
  id uuid primary key,
  session_id uuid references chat_sessions(id),
  question text not null,
  answer text,
  model_name text,
  embedding_model text,
  prompt_version text,
  temperature numeric,
  top_k int,
  threshold numeric,
  latency_ms int,
  created_at timestamptz not null
);

create table retrieval_traces (
  id uuid primary key,
  chat_turn_id uuid references chat_turns(id),
  chunk_id uuid not null,
  rank int not null,
  score numeric,
  distance numeric,
  metadata jsonb
);

create table feedback_items (
  id uuid primary key,
  chat_turn_id uuid references chat_turns(id),
  rating smallint,
  label text,
  comment text,
  corrected_answer text,
  created_at timestamptz not null
);

create table eval_datasets (
  id uuid primary key,
  name text not null,
  description text,
  created_at timestamptz not null
);

create table eval_cases (
  id uuid primary key,
  dataset_id uuid references eval_datasets(id),
  question text not null,
  expected_answer text,
  expected_sources jsonb,
  tags jsonb
);

create table eval_runs (
  id uuid primary key,
  dataset_id uuid references eval_datasets(id),
  model_name text,
  embedding_model text,
  prompt_version text,
  started_at timestamptz,
  finished_at timestamptz,
  summary jsonb
);

create table eval_results (
  id uuid primary key,
  eval_run_id uuid references eval_runs(id),
  eval_case_id uuid references eval_cases(id),
  em numeric,
  f1 numeric,
  bleu numeric,
  rouge_l numeric,
  relevancy_pass boolean,
  fact_check_pass boolean,
  judge_score numeric,
  raw_result jsonb
);
```

Walau `Spring AI` menyediakan JDBC chat memory repository sendiri, untuk Training Studio saya tetap menyarankan tabel khusus seperti di atas karena kebutuhan Anda bukan sekadar memory, melainkan **audit, comparison, feedback loop, dan experiment tracking**. Anda boleh tetap memanfaatkan repository memory bawaan `Spring AI` untuk conversation continuity, lalu menyimpan trace lengkap di tabel kustom. citeturn7search6turn9view2

### Endpoint yang saya sarankan

Endpoint minimum yang “benar” untuk MVP + Studio:

| Endpoint | Fungsi |
|---|---|
| `POST /api/v1/ingestion/jobs` | submit dokumen / source baru untuk di-parse dan di-embed |
| `GET /api/v1/ingestion/jobs/{id}` | lihat status ingestion |
| `POST /api/v1/chat/answers` | kirim pertanyaan, kembalikan jawaban + citations + trace id |
| `GET /api/v1/chat/turns/{id}` | detail jawaban, prompt version, retrieval hits |
| `POST /api/v1/feedback` | simpan rating, label, komentar, koreksi |
| `POST /api/v1/evals/runs` | jalankan evaluasi batch pada dataset |
| `GET /api/v1/evals/runs/{id}` | lihat skor agregat dan per-case |
| `GET /api/v1/docs/search` | semantic search untuk debugging retrieval |
| `GET /api/v1/admin/chunks/{id}` | inspeksi isi chunk tertentu |
| `GET /api/v1/admin/prompts` / `POST` | versioning prompt system/user template |

Untuk endpoint answer, gunakan `ChatClientResponse` atau `ChatResponse` agar Anda bisa menangkap metadata advisor/retrieval context untuk disimpan ke `retrieval_traces`. Dokumentasi `Spring AI` menegaskan `ChatClientResponse` memberi akses ke execution context tambahan, dan evaluator contoh resmi juga mengambil `DOCUMENT_CONTEXT` dari metadata response untuk validasi RAG flow. citeturn9view4turn9view2

### Metrik evaluasi yang layak dipakai

| Metrik | Mengukur apa | Kapan berguna | Keterbatasan | Putusan untuk MVP | Sumber |
|---|---|---|---|---|---|
| Exact Match | Kecocokan jawaban persis dengan reference | QA factoid yang jawaban pendek dan deterministik | Terlalu keras untuk jawaban parafrastik | Pakai untuk subset QA pendek | citeturn38search14turn38search6 |
| F1 token overlap | Overlap token antara prediksi dan reference | QA pendek-menengah | Masih berbasis lexical overlap | Pakai bersama EM | citeturn38search14turn38search2 |
| BLEU | Overlap n-gram, umum di MT | Berguna bila output Anda sangat formulaic | Sensitif tokenization; mudah disalahgunakan | Sekunder saja | citeturn38search8turn38search0 |
| ROUGE | Overlap lexical untuk summarization | Ringkasan dokumentasi / abstraksi | Lemah pada parafrase; bukan pengganti penilaian grounding | Sekunder saja | citeturn38search9turn38search1 |
| RelevancyEvaluator | Relevansi jawaban terhadap query + context | Validasi RAG flow | Tetap model-based, bukan ground truth absolut | **Wajib** | citeturn9view2 |
| FactCheckingEvaluator | Dukungan factual dari context terhadap jawaban | Cegah halusinasi | Juga bergantung pada judge model dan kualitas context | **Wajib** | citeturn9view2 |
| LLM-as-a-Judge score | Correctness/relevance/safety yang lebih kaya | Pairwise A/B dan regression test prompt/model | Perlu governance judge model | **Sangat disarankan** | citeturn10search4turn24search2turn38search11 |
| Custom business metrics | citation coverage, source correctness, answer latency, edit distance to human correction | Menyesuaikan kebutuhan produk | Harus Anda definisikan sendiri | **Harus ada** | citeturn38search3turn38search7 |

Pipeline evaluasi otomatis yang paling efektif biasanya seperti ini:

1. simpan **gold dataset** pertanyaan + jawaban rujukan + sumber rujukan;
2. jalankan batch terhadap kombinasi prompt/model/index setting;
3. hitung EM/F1 untuk subset jawaban pendek;
4. hitung `RelevancyEvaluator` dan `FactCheckingEvaluator`;
5. jika perlu, tambahkan judge scorer via `MLflow`;
6. tampilkan diff antar-run di Training Studio. citeturn9view2turn10search4turn38search3turn38search11

## Arsitektur, deployment, dan struktur starter repo

Secara arsitektural, desain yang paling aman adalah memisahkan **ingestion**, **retrieval-generation**, dan **training/evaluation** secara logis walau masih berada dalam satu aplikasi Spring Boot pada fase MVP. `Spring AI` memang dirancang untuk portability lintas provider, tetapi keunggulan nyata untuk proyek Anda justru datang dari pemisahan concern: ingestion yang bisa diulang, answer service yang stabil, dan studio yang menyimpan trace serta evaluasi. citeturn10search5turn9view5turn9view4

Diagram arsitektur MVP yang saya rekomendasikan:

```mermaid
flowchart LR
    U[User / Training Studio UI] --> A[Spring Boot API]
    A --> C[Chat Service]
    A --> I[Ingestion Service]
    A --> E[Evaluation Service]

    C --> VS[(PostgreSQL + pgvector)]
    C --> O[Ollama Chat Model - Mistral]

    I --> R[Readers: Markdown / PDF / Tika]
    I --> S[Splitter + Metadata Enricher]
    S --> EM[Ollama Embedding Model]
    EM --> VS

    E --> VS
    E --> O
    E --> M[(Eval tables / feedback tables)]
    C --> M
    I --> M
```

Alur operasionalnya idealnya seperti ini:

```mermaid
sequenceDiagram
    participant User
    participant API as Spring Boot API
    participant VS as pgvector
    participant Ollama as Ollama
    participant Studio as Training Studio DB

    User->>API: tanya pertanyaan
    API->>VS: similarity search(topK, filters)
    VS-->>API: chunk + metadata + score
    API->>Ollama: prompt(query + retrieved context)
    Ollama-->>API: answer
    API->>Studio: simpan answer, sources, scores, latency
    API-->>User: answer + citations

    User->>API: feedback / correction
    API->>Studio: simpan feedback

    API->>API: batch eval terjadwal
    API->>Ollama: judge / fact-check / relevancy
    API->>Studio: simpan eval result
```

Dua rekomendasi deployment paling praktis adalah sebagai berikut.

**Mode lokal untuk MVP/dev**  
Cocok bila prioritas Anda adalah privasi, biaya rendah, dan iterasi cepat. Dokumentasi `Ollama` menyatakan API lokal default tersedia di `http://localhost:11434/api`, sementara `Spring AI` untuk Ollama dan `PgVectorStore` bisa dihubungkan lewat properti Spring Boot biasa. Dukungan `Docker Compose` dan `Testcontainers` di `Spring Boot` dan `Spring AI` mempercepat setup development-time services. citeturn33view3turn33view1turn8view0turn31search2turn31search3turn31search5turn31search7

**Mode hosted/remote untuk team use**  
Cocok bila Anda butuh startup yang stabil, warm model yang tidak berubah-ubah, dan environment CI yang konsisten. Dokumentasi `Spring AI` secara eksplisit mengingatkan bahwa auto-pulling model tidak direkomendasikan untuk production karena bisa menunda startup; maka pada mode ini model harus dipre-load dan versi model dipin. citeturn33view0

Perkiraan kebutuhan resource sebaiknya Anda perlakukan sebagai **planning heuristic**, bukan angka vendor resmi. Embedding model yang Anda pertimbangkan sangat bervariasi ukurannya: `nomic-embed-text` di halaman Ollama yang saya akses berukuran 274MB, `embeddinggemma` adalah model 300M, sedangkan `qwen3-embedding:latest` di Ollama tercatat sekitar 4.7GB dengan 40K context. Artinya kapasitas mesin lokal akan sangat dipengaruhi pilihan model, terutama bila Anda menjalankan chat model dan PostgreSQL di mesin yang sama. Untuk itu saya menyarankan MVP awal memakai embedding yang relatif kecil dan corpus yang dibatasi dulu. citeturn33view5turn14search1turn34view4turn14search7

Contoh `docker-compose.yml` minimum untuk DB:

```yaml
services:
  postgres:
    image: pgvector/pgvector
    ports:
      - "5432:5432"
    environment:
      POSTGRES_DB: ragdb
      POSTGRES_USER: rag
      POSTGRES_PASSWORD: rag
    volumes:
      - pgdata:/var/lib/postgresql/data

volumes:
  pgdata:
```

Untuk MVP pertama, saya justru akan **menjalankan Ollama di host lokal** saja dan hanya meng-compose PostgreSQL. Alasannya: dependency Spring Boot untuk Docker Compose sudah cukup bagus untuk local services, tetapi memisahkan Ollama dari compose awal membuat debugging model lebih sederhana. Setelah flow stabil, baru Anda bisa memindahkan Ollama ke node terdedikasi atau host remote yang diakses lewat `spring.ai.ollama.base-url`. citeturn31search0turn31search3turn33view1

### Struktur starter repo yang saya sarankan

Struktur minimum yang menurut saya paling sehat untuk proyek ini:

```text
src/main/java/com/example/docassist/
  config/
    AiConfig.java
    VectorStoreConfig.java
    PromptConfig.java
  ingestion/
    IngestionController.java
    IngestionService.java
    DocumentReaderFactory.java
    ChunkingService.java
    MetadataEnrichmentService.java
  rag/
    ChatController.java
    ChatService.java
    RetrievalService.java
    CitationFormatter.java
  training/
    FeedbackController.java
    FeedbackService.java
    EvalController.java
    EvalService.java
    TraceService.java
  persistence/
    entity/
    repository/
  dto/
  support/

src/main/resources/
  prompts/
    system-rag.st
    answer-rag.st
    judge-relevancy.st
    judge-factcheck.st
  db/migration/
    V1__base.sql
    V2__training_studio.sql
  application.yml
  application-dev.yml
  application-local-ollama.yml
```

File path dan modul yang paling layak Anda “pinjam” dulu dari repo referensi adalah:

| Dari repo | Ambil ide / adaptasi dari | Nilai praktis | Sumber |
|---|---|---|---|
| `sivalabs-spring-ai-course` | `03-chat-ollama`, `05-prompt-templates`, `07-chat-memory`, `08-rag-vector-store`, `09-tool-calling` | jalur belajar dan baseline implementasi per fitur | citeturn18view0turn19search3 |
| `llm-apps-java-spring-ai` | `data-ingestion:document-readers:*`, `document-transformers:*`, `rag-sequential:rag-naive`, `rag-sequential:rag-advanced`, `memory-jdbc`, `use-cases:question-answering` | source terbaik untuk memecah ingestion, retrieval, observability, dan QA flow | citeturn20view0turn25view4 |
| `spring-ai-rag-ollama` | `ChatController`, `DocumentIngestionService`, `application.properties`, `compose.yml` | starter paling dekat dengan target stack | citeturn30search0 |
| `sbdocs` | `src/`, `compose.yaml`, `pom.xml` | problem framing dan UX “documentation assistant” | citeturn22view0 |
| `spring-petclinic-ai` | `src/`, `docker-compose.yml`, `k8s/` | pola aplikasi produksi, packaging, lokal dev, dan deployment | citeturn23view0 |

Contoh bean config Java yang paling minimal untuk diadaptasi dari dokumentasi resmi:

```java
@Bean
VectorStore vectorStore(JdbcTemplate jdbcTemplate, EmbeddingModel embeddingModel) {
    return PgVectorStore.builder(jdbcTemplate, embeddingModel)
            .distanceType(PgVectorStore.PgDistanceType.COSINE_DISTANCE)
            .indexType(PgVectorStore.PgIndexType.HNSW)
            .initializeSchema(true)
            .dimensions(768)
            .vectorTableName("document_chunks")
            .build();
}
```

```java
@Bean
ChatClient chatClient(ChatModel chatModel, VectorStore vectorStore) {
    PromptTemplate ragTemplate = PromptTemplate.builder()
            .template("""
                    {query}

                    Konteks:
                    ---------------------
                    {question_answer_context}
                    ---------------------

                    Gunakan hanya konteks di atas.
                    Jika jawaban tidak ada, katakan tidak tahu.
                    """)
            .build();

    QuestionAnswerAdvisor qaAdvisor = QuestionAnswerAdvisor.builder(vectorStore)
            .promptTemplate(ragTemplate)
            .searchRequest(SearchRequest.builder()
                    .topK(5)
                    .similarityThreshold(0.0)
                    .build())
            .build();

    return ChatClient.builder(chatModel)
            .defaultAdvisors(qaAdvisor)
            .build();
}
```

Contoh di atas langsung mengikuti pola builder dan placeholder yang dinyatakan dalam dokumentasi resmi `Spring AI` untuk `PgVectorStore`, `QuestionAnswerAdvisor`, `PromptTemplate`, dan `SearchRequest`. citeturn8view0turn9view0turn9view3turn32search1

## Checklist MVP dan keterbatasan terbuka

Urutan eksekusi MVP yang paling efektif menurut saya adalah:

1. **Pin versi teknis**: Spring Boot 3.5.x + Spring AI 1.1.x + PostgreSQL/pgvector + Ollama lokal dengan model chat `mistral` dan embedding `nomic-embed-text`. citeturn16search3turn33view1turn33view5
2. **Bangun ingestion sederhana dulu**: PDF/Markdown/Tika reader → token split → metadata enrich → simpan ke `document_chunks`. citeturn37view0turn35view0
3. **Buat endpoint `/chat/answers`** dengan `QuestionAnswerAdvisor`, `topK=5`, `threshold=0.0`, HNSW + cosine. citeturn9view0turn8view0turn32search1
4. **Simpan retrieval traces** untuk setiap jawaban: chunk id, rank, score, metadata, prompt version, latency. citeturn9view4turn9view2
5. **Tambahkan feedback endpoint** dan UI Studio paling sederhana: thumbs up/down, komentar, corrected answer.
6. **Bangun eval dataset kecil** berisi 30–50 pertanyaan representatif: definisi, langkah, troubleshooting, config property.
7. **Otomatiskan evaluasi** dengan `RelevancyEvaluator`, `FactCheckingEvaluator`, lalu tambah judge/custom scorer via MLflow ketika flow dasar sudah stabil. citeturn9view2turn10search4turn38search3turn38search11
8. **Kalibrasi retrieval** dari trace nyata, bukan intuisi: score histogram, no-answer rate, citation correctness, latency, answer acceptance rate. citeturn32search1turn36view0
9. **Baru setelah itu** tambah fitur yang lebih canggih: chat memory, tool calling, reranker, multi-product corpora, atau provider failover. citeturn9view5turn10search8

Keterbatasan dan pertanyaan terbuka yang masih perlu Anda validasi saat implementasi:

- Halaman model `Ollama` untuk `nomic-embed-text` yang saya akses menampilkan **2K context**, sementara dokumentasi Nomic menampilkan **8192**. Sebelum Anda mengandalkan chunk panjang, verifikasi window efektif langsung di runtime Ollama Anda. citeturn33view5turn34view2
- Beberapa repo komunitas yang cukup relevan tidak menampilkan lisensi secara jelas pada halaman yang saya akses; untuk reuse internal/komersial, cek file lisensi repo secara manual sebelum menyalin kode. citeturn25view0turn25view1turn25view3
- Jika Anda nanti ingin embedding >2000 dimensi dengan HNSW, Anda hampir pasti perlu **schema kustom** atau strategi dimensi lain; schema default `PgVectorStore` tidak sebaiknya dipaksa untuk kasus itu. citeturn8view0turn36view0
- BLEU/ROUGE boleh dipakai sebagai sinyal sekunder, tetapi **jangan** dijadikan gerbang utama kualitas RAG assistant; evaluator berbasis context dan judge model lebih cocok untuk aplikasi dokumentasi. citeturn10search4turn9view2turn38search8turn38search9