package com.example.data.seed

fun weeks3To4(): List<SeedWeek> = listOf(
    SeedWeek(
        weekNumber = 3,
        title = "Generative AI and LLM Fundamentals",
        subtitle = "Transformers, tokens, prompting, Gemini/OpenAI APIs, JSON & tool calling",
        miniProjectTitle = "Python LLM Chatbot",
        miniProjectDescription = "Build a streaming CLI/API chatbot supporting system instructions, conversation history, structured JSON extraction, and tool calling.",
        days = listOf(
            SeedDay(
                dayNumber = 15,
                title = "LLM Basics & Transformer Architecture",
                summary = "Understand how attention, next-token prediction, and pretraining actually work.",
                objectives = listOf(
                    "Explain self-attention, embeddings, and decoder-only transformers",
                    "Understand pretraining vs instruction tuning vs RLHF",
                    "Distinguish hallucination causes from knowledge cutoffs"
                ),
                conceptNotes = "LLMs are probabilistic next-token predictors conditioned on context. Self-attention lets every token weigh every other token in the window—which explains both strong reasoning and quadratic compute cost on huge prompts.",
                codeLanguage = "python",
                codeSnippet = """# Conceptual token probability flow
tokens = ["SELECT", "*", "FROM", "orders", "WHERE"]
# Model outputs logits over vocabulary -> softmax -> sample next token
next_token_candidates = {"status": 0.48, "order_date": 0.34, "amount": 0.12}""",
                practiceExercise = "Diagram input text -> tokenizer -> embeddings -> attention blocks -> logits -> output text.",
                miniAssignment = "Summarize when a deterministic SQL/Python rule beats an LLM call.",
                interviewQuestions = "Why is self-attention expensive for long contexts? What causes hallucination?",
                knowledgeCheck = "Explain the difference between a base model and an instruct/chat model.",
                topics = listOf(
                    SeedTopic("Transformer mental model", "Attention, positional encoding, decoder stack", "TOPIC"),
                    SeedTopic("Training lifecycle", "Pretraining, SFT, preference alignment", "TOPIC"),
                    SeedTopic("Architecture diagram note", "Draw end-to-end inference flow", "CHECKLIST")
                )
            ),
            SeedDay(
                dayNumber = 16,
                title = "Tokens, Context Windows & Cost",
                summary = "Estimate latency, token limits, and API cost before shipping any AI pipeline.",
                objectives = listOf(
                    "Count tokens across prompts, JSON schemas, and responses",
                    "Calculate batch processing costs for 100k+ records",
                    "Trim and compact context cleanly"
                ),
                conceptNotes = "1 token averages ~4 characters in English, but JSON keys, SQL identifiers, and logs burn tokens faster. Always track input vs output tokens separately—output tokens typically cost more.",
                codeLanguage = "python",
                codeSnippet = """def estimate_cost(in_tokens: int, out_tokens: int, in_per_m: float, out_per_m: float) -> float:
    return (in_tokens / 1_000_000) * in_per_m + (out_tokens / 1_000_000) * out_per_m

print(f"Batch cost: ${'$'}{estimate_cost(2_000_000, 400_000, 0.30, 1.20):.2f}")""",
                practiceExercise = "Write a helper that truncates stack traces cleanly from the middle to stay under a token budget.",
                miniAssignment = "Estimate monthly token cost for summarizing 500 pipeline failure logs per day.",
                interviewQuestions = "What is 'lost in the middle' in long context windows? How do you control max output tokens?",
                knowledgeCheck = "Why does structured verbose JSON increase input token spend?",
                topics = listOf(
                    SeedTopic("Tokenization & budgets", "BPE intuition, context window, KV cache basics", "TOPIC"),
                    SeedTopic("Cost & latency estimation", "Input vs output pricing, batching", "TOPIC"),
                    SeedTopic("Build token budget trimmer", "Preserve log headers and final exception", "CODING")
                )
            ),
            SeedDay(
                dayNumber = 17,
                title = "Prompt Engineering & System Prompts",
                summary = "Write crisp, deterministic prompts with roles, constraints, and few-shot examples.",
                objectives = listOf(
                    "Separate system instructions from untrusted user data",
                    "Use few-shot examples for consistent formatting",
                    "Add explicit fallback instructions ('If unknown, say so')"
                ),
                conceptNotes = "Treat prompts like production code: version them in Git, separate instructions from data using clear delimiters, and test edge cases like empty or adversarial input.",
                codeLanguage = "python",
                codeSnippet = """SYSTEM_PROMPT = \"\"\"You are a senior Data Engineer assistant.
Rules:
1. Answer strictly using the provided log snippet.
2. If the root cause is unclear, respond with: INSUFFICIENT_DATA.
3. Keep diagnosis under 4 bullet points.\"\"\"

USER_TEMPLATE = \"\"\"Analyze this failure log:
<log>
{log_text}
</log>\"\"\"""",
                practiceExercise = "Rewrite a vague prompt into a delimited, constraint-driven system + user prompt pair.",
                miniAssignment = "Test 5 different pipeline failure messages and refine until formatting is 100% consistent.",
                interviewQuestions = "How do XML/markdown delimiters reduce prompt injection risk? When do few-shot examples help?",
                knowledgeCheck = "Why should untrusted user text never be placed in the system prompt?",
                topics = listOf(
                    SeedTopic("System vs user roles", "Instruction hierarchy and delimiters", "TOPIC"),
                    SeedTopic("Few-shot & grounding rules", "Refusal rules and format pinning", "TOPIC"),
                    SeedTopic("Prompt regression test set", "Evaluate 5 tricky inputs consistently", "CODING")
                )
            ),
            SeedDay(
                dayNumber = 18,
                title = "Temperature, Top-P & Sampling Params",
                summary = "Tune decoding parameters for factual extraction versus creative brainstorming.",
                objectives = listOf(
                    "Understand temperature, top_p, top_k, and stop sequences",
                    "Pick low temperature for SQL, JSON, and incident analysis",
                    "Know why even temp=0 isn't always 100% bitwise deterministic"
                ),
                conceptNotes = "Temperature scales logits before softmax. Use 0.0–0.2 for extraction, classification, and tool calls; 0.7–0.9 for brainstorming or marketing copy.",
                codeLanguage = "python",
                codeSnippet = """extraction_config = {
    "temperature": 0.0,
    "top_p": 0.9,
    "max_output_tokens": 512,
}

brainstorm_config = {
    "temperature": 0.8,
    "top_p": 0.95,
    "max_output_tokens": 800,
}""",
                practiceExercise = "Run the same classification prompt at temperature 0.0 vs 1.0 and compare variance.",
                miniAssignment = "Document recommended sampling configs for SQL gen, log triage, and Q&A.",
                interviewQuestions = "Difference between temperature and top_p? Why shouldn't you max out both randomly?",
                knowledgeCheck = "Which setting limits maximum generated length?",
                topics = listOf(
                    SeedTopic("Decoding parameters", "Temperature, top_p, top_k, max tokens", "TOPIC"),
                    SeedTopic("Task-specific tuning", "Factual extraction vs open generation", "TOPIC"),
                    SeedTopic("Compare variance experiment", "Run prompt across 3 temperatures", "CODING")
                )
            ),
            SeedDay(
                dayNumber = 19,
                title = "Gemini & OpenAI APIs + Structured JSON",
                summary = "Call frontier LLM APIs safely and parse guaranteed Pydantic JSON outputs.",
                objectives = listOf(
                    "Initialize SDK clients using environment variables",
                    "Enforce JSON schema responses mapped to Pydantic models",
                    "Handle rate limits, timeouts, and validation failures"
                ),
                conceptNotes = "Never rely on regex to scrape JSON out of markdown fences in production. Use native structured output schemas so the model emits valid JSON matching your Pydantic contract.",
                codeLanguage = "python",
                codeSnippet = """from pydantic import BaseModel
from typing import Literal

class IncidentTriage(BaseModel):
    severity: Literal["LOW", "MEDIUM", "HIGH", "CRITICAL"]
    component: str
    root_cause: str
    recommended_action: str

# Pass IncidentTriage schema as response_schema to Gemini/OpenAI API""",
                practiceExercise = "Extract IncidentTriage JSON from 3 sample Airflow error logs and validate with Pydantic.",
                miniAssignment = "Add exponential backoff retry handling for API 429 and timeout errors.",
                interviewQuestions = "How does native structured output differ from simply asking 'reply in JSON'?",
                knowledgeCheck = "Why should API keys come from environment variables rather than source code?",
                topics = listOf(
                    SeedTopic("API client fundamentals", "Env secrets, timeouts, retries, usage metadata", "TOPIC"),
                    SeedTopic("Structured JSON outputs", "Schema-constrained generation with Pydantic", "TOPIC"),
                    SeedTopic("Log-to-JSON extractor", "Parse messy errors into typed objects", "CODING")
                )
            ),
            SeedDay(
                dayNumber = 20,
                title = "Function / Tool Calling & Streaming",
                summary = "Let LLMs invoke typed Python functions and stream tokens for responsive UX.",
                objectives = listOf(
                    "Define clear tool names, descriptions, and typed parameter schemas",
                    "Execute the model -> tool_call -> tool_result -> final answer loop",
                    "Stream partial tokens to cut perceived latency"
                ),
                conceptNotes = "The LLM never executes your Python function directly—it emits structured arguments asking your runtime to run the function and feed back the result.",
                codeLanguage = "python",
                codeSnippet = """def get_table_row_count(table_name: str) -> dict:
    \"\"\"Return latest row count and freshness timestamp for a warehouse table.\"\"\"
    mock_catalog = {"gold.sales": {"rows": 148200, "updated": "2026-01-12T06:00Z"}}
    return mock_catalog.get(table_name, {"error": "table_not_found"})

# Runtime checks model's tool call -> invokes Python fn -> sends result back""",
                practiceExercise = "Build a 2-tool loop (lookup_table_stats + list_failed_jobs) and trace each message turn.",
                miniAssignment = "Stream a long technical explanation token-by-token and measure time-to-first-token (TTFT).",
                interviewQuestions = "Who actually executes a tool call—the LLM server or your app? Why validate tool arguments?",
                knowledgeCheck = "Explain why streaming improves perceived latency even if total time matches.",
                topics = listOf(
                    SeedTopic("Tool calling loop", "Schema design, argument validation, result turn", "TOPIC"),
                    SeedTopic("Token streaming", "SSE / async iterators, TTFT metric", "TOPIC"),
                    SeedTopic("Two-tool loop implementation", "Handle missing arguments safely", "CODING")
                )
            ),
            SeedDay(
                dayNumber = 21,
                title = "Week 3 Mini Project: Python LLM Chatbot",
                summary = "Build a stateful, streaming Python chatbot with memory bounds and tool calling.",
                objectives = listOf(
                    "Maintain multi-turn conversation history with token trimming",
                    "Support at least one real Python tool call",
                    "Log token usage and latency for every turn"
                ),
                conceptNotes = "Stateless LLM APIs require you to pass relevant prior messages on every request. Window or summarize older turns so conversations never crash the context limit.",
                codeLanguage = "python",
                codeSnippet = """def trim_history(messages: list[dict], max_turns: int = 10) -> list[dict]:
    system = [m for m in messages if m["role"] == "system"]
    turns = [m for m in messages if m["role"] != "system"]
    return system + turns[-(max_turns * 2):]""",
                practiceExercise = "Run a 15-turn chat session verifying old messages trim cleanly while the system prompt stays.",
                miniAssignment = "Expose your chatbot via a FastAPI /chat endpoint tested with JSON requests.",
                interviewQuestions = "How do you manage memory safely in multi-user chat services?",
                knowledgeCheck = "Confirm API keys are loaded strictly from .env and gitignored.",
                topics = listOf(
                    SeedTopic("Multi-turn chat loop", "History trimming + system prompt pinning", "CODING"),
                    SeedTopic("Integrate tool & logging", "Record latency and tokens per request", "ASSIGNMENT"),
                    SeedTopic("Week 3 completion check", "Verify streaming and error recovery", "CHECKLIST")
                )
            )
        )
    ),
    SeedWeek(
        weekNumber = 4,
        title = "Embeddings and RAG",
        subtitle = "Vector math, chunking, vector DBs, hybrid retrieval, citations & eval",
        miniProjectTitle = "PDF Q&A RAG App",
        miniProjectDescription = "Build a document Q&A pipeline that ingests PDFs, chunks with overlap, embeds into a vector DB, retrieves top-k chunks, and answers with exact page citations.",
        days = listOf(
            SeedDay(
                dayNumber = 22,
                title = "Embeddings & Semantic Search Intuition",
                summary = "Map text meaning into dense vectors and measure similarity accurately.",
                objectives = listOf(
                    "Understand embeddings as dense float vectors capturing meaning",
                    "Compute cosine similarity and L2 distance in Python",
                    "Know why keyword search fails on synonyms and vice versa"
                ),
                conceptNotes = "Two sentences using different words ('pipeline crashed' vs 'Airflow DAG failed') land close together in embedding space. Exact error codes like 'ERR_4092' still benefit from keyword/BM25 search.",
                codeLanguage = "python",
                codeSnippet = """import math

def cosine_similarity(a: list[float], b: list[float]) -> float:
    dot = sum(x * y for x, y in zip(a, b))
    norm_a = math.sqrt(sum(x * x for x in a))
    norm_b = math.sqrt(sum(y * y for y in b))
    return dot / (norm_a * norm_b) if norm_a and norm_b else 0.0""",
                practiceExercise = "Compare cosine similarity between 3 similar technical queries and 1 unrelated sentence.",
                miniAssignment = "Record embedding dimensions and max token length for two popular embedding models.",
                interviewQuestions = "Why must you use the same embedding model for indexing and querying?",
                knowledgeCheck = "When does BM25 keyword search beat pure vector search?",
                topics = listOf(
                    SeedTopic("Dense vector representations", "Dimensions, normalization, semantic closeness", "TOPIC"),
                    SeedTopic("Similarity metrics", "Cosine vs dot product vs Euclidean", "TOPIC"),
                    SeedTopic("Implement cosine similarity", "Rank candidate passages by score", "CODING")
                )
            ),
            SeedDay(
                dayNumber = 23,
                title = "Document Loading & Chunking Strategies",
                summary = "Split PDFs, CSVs, and Markdown docs so retrieval stays precise and complete.",
                objectives = listOf(
                    "Compare fixed-size, recursive, and semantic/markdown chunking",
                    "Preserve metadata: source file, page number, section title",
                    "Tune chunk size and overlap to prevent cut-off facts"
                ),
                conceptNotes = "Chunking is often the #1 lever for RAG quality. Chunks that are too small lose context; chunks that are too large dilute relevance and waste prompt tokens.",
                codeLanguage = "python",
                codeSnippet = """def chunk_text(text: str, size: int = 800, overlap: int = 120) -> list[str]:
    chunks, start = [], 0
    while start < len(text):
        end = start + size
        chunks.append(text[start:end].strip())
        start += size - overlap
    return [c for c in chunks if c]""",
                practiceExercise = "Chunk a technical PDF two ways (500 chars vs 1200 chars) and inspect boundary quality.",
                miniAssignment = "Attach {source, page, chunk_id} metadata to every produced chunk.",
                interviewQuestions = "Why does overlap matter? How should you chunk tabular CSV data differently from prose?",
                knowledgeCheck = "Verify no chunk drops critical header or table column names.",
                topics = listOf(
                    SeedTopic("Chunking trade-offs", "Fixed, recursive, heading-aware, table-aware", "TOPIC"),
                    SeedTopic("Metadata enrichment", "Filename, page, section, timestamp", "TOPIC"),
                    SeedTopic("Build overlap chunker", "Preserve metadata per chunk", "CODING")
                )
            ),
            SeedDay(
                dayNumber = 24,
                title = "Embedding Pipelines & Batching",
                summary = "Treat embedding ingestion like an incremental ETL pipeline with hashing.",
                objectives = listOf(
                    "Batch API calls to maximize throughput and cut overhead",
                    "Hash chunk content to skip re-embedding unchanged docs",
                    "Handle deleted or updated source documents cleanly"
                ),
                conceptNotes = "Think like a Data Engineer: compute a SHA-256 hash of each chunk so nightly re-indexing only pays to embed new or edited text—and delete stale chunk IDs when documents change.",
                codeLanguage = "python",
                codeSnippet = """import hashlib

def chunk_hash(source: str, content: str) -> str:
    payload = f"{source}::{content.strip()}".encode("utf-8")
    return hashlib.sha256(payload).hexdigest()[:16]""",
                practiceExercise = "Write an incremental manifest tracker skipping already-embedded chunk hashes.",
                miniAssignment = "Benchmark embedding 200 chunks individually vs in batches of 32.",
                interviewQuestions = "How do you keep a vector index synchronized when source files are edited or deleted?",
                knowledgeCheck = "Why store the embedding model version in your index metadata?",
                topics = listOf(
                    SeedTopic("Incremental vector ETL", "Content hashing, batching, tombstones", "TOPIC"),
                    SeedTopic("Rate limit & retry handling", "Backoff and partial failure resume", "TOPIC"),
                    SeedTopic("Hash-based dedup indexer", "Skip unchanged chunks on re-run", "CODING")
                )
            ),
            SeedDay(
                dayNumber = 25,
                title = "Vector Databases (ChromaDB & pgvector)",
                summary = "Store, filter, and search embeddings persistently with HNSW/IVF indexes.",
                objectives = listOf(
                    "Understand approximate nearest neighbor (ANN) indexing basics",
                    "Create persistent ChromaDB collections with metadata filters",
                    "Compare dedicated vector DBs vs PostgreSQL pgvector"
                ),
                conceptNotes = "For many Data Engineering teams, pgvector keeps metadata joins, RBAC, and transactional deletes inside PostgreSQL. ChromaDB is great for rapid local prototyping and Python RAG apps.",
                codeLanguage = "python",
                codeSnippet = """# ChromaDB persistent collection pattern
import chromadb

client = chromadb.PersistentClient(path="./chroma_store")
col = client.get_or_create_collection("engineering_docs")
col.upsert(
    ids=["doc1_p1_c0"],
    documents=["Delta Lake uses a JSON transaction log for ACID guarantees."],
    metadatas=[{"source": "delta_guide.pdf", "page": 1}]
)""",
                practiceExercise = "Upsert 15 chunks into ChromaDB and query with a metadata filter (where={\"source\": ...}).",
                miniAssignment = "Test persistence by closing Python, restarting, and re-running the query.",
                interviewQuestions = "Recall vs latency trade-off in HNSW? When would you pick pgvector over Pinecone?",
                knowledgeCheck = "Explain why metadata pre-filtering matters for multi-tenant RAG.",
                topics = listOf(
                    SeedTopic("ANN index fundamentals", "Exact scan vs HNSW vs IVF", "TOPIC"),
                    SeedTopic("ChromaDB & pgvector", "Persistence, upsert, metadata filtering", "TOPIC"),
                    SeedTopic("Persistent vector store lab", "Query with top-k + metadata filter", "CODING")
                )
            ),
            SeedDay(
                dayNumber = 26,
                title = "RAG Architecture & Retrieval Strategies",
                summary = "Combine dense search, BM25 keywords, reranking, and query rewriting.",
                objectives = listOf(
                    "Trace the full offline ingest + online retrieve-generate pipeline",
                    "Understand hybrid search (vector + keyword) and RRF fusion",
                    "Apply query expansion and cross-encoder reranking"
                ),
                conceptNotes = "Naive top-k vector search misses exact IDs, SKUs, and acronyms. Hybrid search retrieves broadly with BM25 + vectors, fuses results via Reciprocal Rank Fusion, then reranks the top 5 for the LLM.",
                codeLanguage = "python",
                codeSnippet = """def rrf_fuse(list_a: list[str], list_b: list[str], k: int = 60) -> list[str]:
    scores: dict[str, float] = {}
    for rank, doc_id in enumerate(list_a):
        scores[doc_id] = scores.get(doc_id, 0.0) + 1.0 / (k + rank + 1)
    for rank, doc_id in enumerate(list_b):
        scores[doc_id] = scores.get(doc_id, 0.0) + 1.0 / (k + rank + 1)
    return sorted(scores, key=scores.get, reverse=True)""",
                practiceExercise = "Implement Reciprocal Rank Fusion over two mock ranked ID lists.",
                miniAssignment = "Write a diagram showing query rewrite -> hybrid search -> rerank -> prompt assembly.",
                interviewQuestions = "Why does reranking beat embedding similarity alone? How does RRF avoid score scale mismatch?",
                knowledgeCheck = "Identify two reasons a RAG system returns irrelevant chunks.",
                topics = listOf(
                    SeedTopic("End-to-end RAG flow", "Ingestion pipeline vs query pipeline", "TOPIC"),
                    SeedTopic("Hybrid search & reranking", "BM25 + vector + RRF fusion", "TOPIC"),
                    SeedTopic("Implement RRF fusion helper", "Test with overlapping rankings", "CODING")
                )
            ),
            SeedDay(
                dayNumber = 27,
                title = "Source Citations & RAG Grounding",
                summary = "Force answers to cite chunk IDs, decline unsupported queries, and stay trustworthy.",
                objectives = listOf(
                    "Inject labeled context blocks ([source_file p.3]) into prompts",
                    "Require inline citations and graceful 'I do not know' refusals",
                    "Detect ungrounded claims with simple evaluation checks"
                ),
                conceptNotes = "A citation is only trustworthy if it maps back to an actual retrieved chunk. Format context with explicit IDs and render clickable/readable source snippets below the answer.",
                codeLanguage = "python",
                codeSnippet = """def build_grounded_prompt(question: str, chunks: list[dict]) -> str:
    ctx = "\\n\\n".join(
        f"[{c['source']} p.{c['page']}]\\n{c['text']}" for c in chunks
    )
    return f\"\"\"Answer ONLY from the context below. Cite sources like [file p.1].
If the context lacks the answer, reply: "Not found in uploaded documents."

CONTEXT:
{ctx}

QUESTION: {question}\"\"\"""",
                practiceExercise = "Test your grounded prompt with an out-of-scope question and verify it refuses cleanly.",
                miniAssignment = "Build a 5-question eval sheet tracking Retrieval Hit@3 and Groundedness.",
                interviewQuestions = "Difference between retrieval failure and generation failure? How do you evaluate faithfulness?",
                knowledgeCheck = "Name 3 metrics used to evaluate RAG systems.",
                topics = listOf(
                    SeedTopic("Citation prompt assembly", "Source tags, refusal instructions", "TOPIC"),
                    SeedTopic("RAG evaluation basics", "Hit rate, faithfulness, answer relevance", "TOPIC"),
                    SeedTopic("Build grounded prompt builder", "Test supported vs missing questions", "CODING")
                )
            ),
            SeedDay(
                dayNumber = 28,
                title = "Week 4 Mini Project: PDF Q&A RAG App",
                summary = "Assemble your working PDF Q&A application with ChromaDB and citations.",
                objectives = listOf(
                    "Extract text page-by-page from a real PDF",
                    "Chunk, embed, and persist into ChromaDB",
                    "Answer questions with grounded inline citations"
                ),
                conceptNotes = "Test with messy real documentation (runbooks, architecture PDFs, or SQL guides). Pay attention to headers, bullet lists, and pages where the answer spans two chunks.",
                codeLanguage = "python",
                codeSnippet = """# End-to-end RAG query flow
def answer_question(question: str, col, llm_fn, top_k: int = 4) -> dict:
    hits = col.query(query_texts=[question], n_results=top_k)
    chunks = [
        {"text": doc, **meta}
        for doc, meta in zip(hits["documents"][0], hits["metadatas"][0])
    ]
    prompt = build_grounded_prompt(question, chunks)
    return {"answer": llm_fn(prompt), "sources": chunks}""",
                practiceExercise = "Ask 5 real questions across your PDF and inspect retrieved chunks for each answer.",
                miniAssignment = "Record 2 retrieval failures you spotted and fix them by tuning chunk size or top_k.",
                interviewQuestions = "If a user says your RAG app gave a wrong answer, walk through your debugging sequence.",
                knowledgeCheck = "Confirm every response displays exact source filename and page number.",
                topics = listOf(
                    SeedTopic("PDF ingest -> ChromaDB", "Page extraction, chunking, persistent upsert", "CODING"),
                    SeedTopic("Query + citation UI/CLI", "Inspect top-k chunks and final answer", "ASSIGNMENT"),
                    SeedTopic("Week 4 completion check", "Evaluate 5 Q&A pairs for accuracy", "CHECKLIST")
                )
            ),
            SeedDay(
                dayNumber = 29,
                title = "RAG Debugging & Tuning Lab",
                summary = "Systematically diagnose chunk boundaries, bad metadata filters, and query mismatch.",
                objectives = listOf(
                    "Separate retrieval metrics from LLM synthesis errors",
                    "Apply query rewriting for short ambiguous prompts",
                    "Prepare reusable RAG modules for Capstone Project 1"
                ),
                conceptNotes = "Never tweak prompts first when answers are wrong. First inspect the retrieved chunks—over 70% of production RAG errors originate in ingestion, chunking, or retrieval.",
                codeLanguage = "python",
                codeSnippet = """def eval_hit_rate(cases: list[dict], retrieve_fn, k: int = 3) -> float:
    hits = sum(
        1 for c in cases
        if c["expected_source"] in {r["source"] for r in retrieve_fn(c["q"], k)}
    )
    return hits / len(cases) if cases else 0.0""",
                practiceExercise = "Run your mini eval harness before and after adjusting chunk overlap.",
                miniAssignment = "Refactor chunking, indexing, and retrieval into clean reusable modules for Week 7.",
                interviewQuestions = "How do you decide whether to raise top_k vs introduce a reranker?",
                knowledgeCheck = "Log retrieved chunk distances alongside every user query.",
                topics = listOf(
                    SeedTopic("Retrieval-first debugging", "Hit@k diagnostics and failure buckets", "TOPIC"),
                    SeedTopic("Query rewriting patterns", "Acronym expansion, multi-query", "TOPIC"),
                    SeedTopic("Refactor reusable RAG module", "Ready for Project 1 integration", "CODING")
                )
            ),
            SeedDay(
                dayNumber = 30,
                title = "Mid-Journey Checkpoint & Review",
                summary = "Consolidate Month 1 skills across Python, SQL, PySpark, LLMs, and RAG.",
                objectives = listOf(
                    "Audit personal progress across Weeks 1–4",
                    "Polish GitHub portfolio snippets and READMEs",
                    "Preview Month 2: Agents, LangGraph, MCP, and Capstone builds"
                ),
                conceptNotes = "Halfway milestone! You now combine 4 years of Data Engineering rigor with modern API development, LLM prompting, structured outputs, and production RAG retrieval.",
                codeLanguage = "python",
                codeSnippet = """# Month 1 Checklist
completed = [
    "Typed Python + FastAPI + Pydantic",
    "Advanced SQL + SCD2 + PySpark + Delta Lake",
    "LLM APIs + Structured JSON + Tool Calling",
    "Embeddings + ChromaDB + Grounded RAG"
]
print(f"Month 1 pillars ready: {len(completed)}/4")""",
                practiceExercise = "Review your personal notes from Days 1–29 and list your top 3 topics to revisit.",
                miniAssignment = "Back up your learning progress using the app's Export Backup (JSON) option.",
                interviewQuestions = "Practice a 90-second pitch explaining how your Data Engineering background strengthens AI systems.",
                knowledgeCheck = "Confirm Weeks 1–4 mini projects run cleanly.",
                topics = listOf(
                    SeedTopic("Month 1 knowledge audit", "Review weak spots across Python/SQL/RAG", "CHECKLIST"),
                    SeedTopic("Organize code portfolio", "Clean repos and README summaries", "ASSIGNMENT"),
                    SeedTopic("Backup app progress", "Export JSON backup from Customize sheet", "CHECKLIST")
                )
            )
        )
    )
)
