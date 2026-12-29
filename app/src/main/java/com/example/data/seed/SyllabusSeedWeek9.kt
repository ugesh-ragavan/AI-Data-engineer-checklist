package com.example.data.seed

fun week9InterviewPrep(): SeedWeek = SeedWeek(
    weekNumber = 9,
    title = "Interview Prep & Revision",
    subtitle = "Review core DE, GenAI, RAG, LangGraph, MCP & run mock interviews",
    miniProjectTitle = "Interview Readiness Pack",
    miniProjectDescription = "One-page architecture cheat sheet, 2-minute pitches for Project 1 & Project 2, and crisp answers to top DE + AI engineering interview questions.",
    days = listOf(
        SeedDay(
            dayNumber = 61,
            title = "Python, OOP & FastAPI Brush-Up",
            summary = "Refresh core Python fluency, clean Pydantic modeling, and FastAPI patterns tested in technical screens.",
            objectives = listOf(
                "Explain time complexity of common Python collections cleanly",
                "Write concise dataclasses, Pydantic models, and custom exception retries",
                "Compare sync vs async FastAPI routes and dependency injection"
            ),
            conceptNotes = "In DE + AI interviews, Python questions test clarity and safety: knowing when to stream with generators, validate boundaries with Pydantic, and avoid mutable default arguments wins instant confidence.",
            codeLanguage = "python",
            codeSnippet = """from pydantic import BaseModel, Field

class JobPayload(BaseModel):
    job_id: str
    records: int = Field(ge=0)
    tags: list[str] = Field(default_factory=list)

def stream_batches(items: list[str], size: int):
    for i in range(0, len(items), size):
        yield items[i:i + size]""",
            practiceExercise = "Implement a generator that chunks 100k log lines into batches of 500 without loading duplicates.",
            miniAssignment = "Write 5 rapid-fire FastAPI + Pydantic flashcards in your personal notes.",
            interviewQuestions = "Why use generators over lists in ETL scripts? When does async actually speed up a FastAPI endpoint?",
            knowledgeCheck = "Verify you can explain O(1) dict lookup, mutable default traps, and HTTP 422 vs 500 clearly.",
            topics = listOf(
                SeedTopic(
                    title = "Python data structures & complexity",
                    subtopics = "Dict/Set vs List lookup (O(1) vs O(n))\nGenerators & lazy iteration\nList & Dict comprehensions\nShallow vs deep copy",
                    taskType = "CODING"
                ),
                SeedTopic(
                    title = "OOP, typing & exception handling",
                    subtopics = "Classes vs Dataclasses\nCustom exceptions & retry patterns\nType hints & Pydantic validation\nContext managers (with)",
                    taskType = "TOPIC"
                ),
                SeedTopic(
                    title = "REST APIs & FastAPI interview drill",
                    subtopics = "GET/POST/PUT/DELETE & status codes\nAsync vs sync endpoints\nDependency injection (Depends)\nPydantic request/response schemas",
                    taskType = "CHECKLIST"
                )
            )
        ),
        SeedDay(
            dayNumber = 62,
            title = "Advanced SQL & Query Tuning Revision",
            summary = "Sharpen window functions, incremental CDC/SCD patterns, and execution-plan debugging.",
            objectives = listOf(
                "Solve ranking, deduplication, and delta queries with window functions",
                "Design SCD Type 2 tables and idempotent MERGE pipelines on a whiteboard",
                "Spot common SQL bottlenecks from execution plans"
            ),
            conceptNotes = "Most DE coding rounds hinge on one clean window-function query plus one data modeling follow-up (SCD2, idempotency, or late-arriving records). Practice thinking out loud before writing SQL.",
            codeLanguage = "sql",
            codeSnippet = """WITH ranked AS (
    SELECT
        user_id,
        event_ts,
        amount,
        ROW_NUMBER() OVER (
            PARTITION BY user_id
            ORDER BY event_ts DESC
        ) AS rn
    FROM orders
)
SELECT user_id, event_ts, amount
FROM ranked
WHERE rn = 1;""",
            practiceExercise = "Write a query finding each customer's latest order and the gap in days from their previous order using LAG().",
            miniAssignment = "Sketch SCD Type 2 columns (effective_from, effective_to, is_current, hash_diff) and explain upsert logic.",
            interviewQuestions = "Difference between RANK, DENSE_RANK, and ROW_NUMBER? How do you make a daily batch SQL pipeline idempotent?",
            knowledgeCheck = "Confirm you can explain INNER vs LEFT join filtering traps inside WHERE vs ON.",
            topics = listOf(
                SeedTopic(
                    title = "Joins, CTEs & window functions",
                    subtopics = "INNER/LEFT/FULL/CROSS edge cases\nROW_NUMBER vs RANK vs DENSE_RANK\nLAG/LEAD for trend deltas\nRunning totals & moving averages",
                    taskType = "CODING"
                ),
                SeedTopic(
                    title = "SCD, CDC & incremental patterns",
                    subtopics = "SCD Type 1 vs Type 2 design\nWatermark vs CDC log ingestion\nIdempotent MERGE / upsert logic\nBackfill & late-arriving data handling",
                    taskType = "TOPIC"
                ),
                SeedTopic(
                    title = "SQL optimization & execution plans",
                    subtopics = "Reading EXPLAIN query plans\nFiltering early before joins\nComposite indexing trade-offs\nAvoiding SELECT * and correlated subqueries",
                    taskType = "CHECKLIST"
                )
            )
        ),
        SeedDay(
            dayNumber = 63,
            title = "PySpark, Delta Lake & Databricks Review",
            summary = "Consolidate Spark execution internals, skew handling, and Delta Lake optimization answers.",
            objectives = listOf(
                "Trace narrow vs wide transformations and explain shuffle cost",
                "Diagnose and fix data skew, small files, and OOM errors",
                "Explain Delta transaction log, MERGE, OPTIMIZE, ZORDER, and VACUUM"
            ),
            conceptNotes = "Interviewers love concrete war stories! Tie each Spark/Delta concept to one real slowdown or failure you solved (e.g., broadcast join cut runtime from 45m to 6m).",
            codeLanguage = "python",
            codeSnippet = """from pyspark.sql import functions as F

result = (
    events_df
    .filter(F.col("event_date") >= "2026-01-01")
    .join(F.broadcast(dim_country_df), "country_code", "left")
    .groupBy("region")
    .agg(F.count("*").alias("event_count"))
)""",
            practiceExercise = "Explain aloud how you'd fix a skewed join where 80% of rows share a NULL or hot tenant_id.",
            miniAssignment = "List 3 Databricks cost/perf wins: broadcast join, Photon/ZORDER, and partition pruning.",
            interviewQuestions = "repartition vs coalesce? What happens under the hood during a Delta Lake MERGE and time travel?",
            knowledgeCheck = "Verify you know the difference between driver OOM and executor OOM.",
            topics = listOf(
                SeedTopic(
                    title = "Spark internals & performance",
                    subtopics = "Transformations vs actions & lazy eval\nNarrow vs wide shuffles\nBroadcast joins & threshold tuning\nHandling data skew & salting",
                    taskType = "CODING"
                ),
                SeedTopic(
                    title = "Partitioning, caching & OOM fixes",
                    subtopics = "repartition vs coalesce\nFile sizing & small-files problem\nPersist & cache storage levels\nDiagnosing executor vs driver OOM",
                    taskType = "TOPIC"
                ),
                SeedTopic(
                    title = "Delta Lake & Medallion architecture",
                    subtopics = "ACID transaction log (_delta_log)\nMERGE & schema evolution\nOPTIMIZE / ZORDER / VACUUM\nBronze-Silver-Gold quality gates",
                    taskType = "CHECKLIST"
                )
            )
        ),
        SeedDay(
            dayNumber = 64,
            title = "LLM Fundamentals & Prompting Brush-Up",
            summary = "Revise transformer basics, structured JSON outputs, streaming, and reliable tool calling.",
            objectives = listOf(
                "Explain tokens, attention, context limits, and temperature clearly",
                "Contrast free-text prompting vs validated Pydantic structured outputs",
                "Describe safe tool-calling loops with validation and retries"
            ),
            conceptNotes = "Strong AI engineers focus less on prompt magic and more on deterministic engineering: schemas, token budgets, low temperature for extraction, and graceful retries.",
            codeLanguage = "python",
            codeSnippet = """from pydantic import BaseModel

class IncidentClass(BaseModel):
    severity: str
    category: str
    needs_escalation: bool

# Always validate model JSON before downstream DB or tool calls.""",
            practiceExercise = "Compare temperature=0.0 vs 0.7 for SQL/JSON generation and summarize when to use each.",
            miniAssignment = "Write a concise explanation of how you estimate monthly LLM API cost from token counts.",
            interviewQuestions = "Why do LLMs hallucinate? How do you guarantee strict JSON output in production pipelines?",
            knowledgeCheck = "Confirm you can explain system vs user prompts and parallel tool calling.",
            topics = listOf(
                SeedTopic(
                    title = "Transformers, tokens & parameters",
                    subtopics = "Attention & context window intuition\nTokenization & cost estimation\nTemperature / top-p / max tokens\nHallucinations & grounding basics",
                    taskType = "TOPIC"
                ),
                SeedTopic(
                    title = "Prompt engineering & structured outputs",
                    subtopics = "System vs user role hierarchy\nFew-shot & step-by-step prompting\nPydantic JSON schema outputs\nStreaming UX & timeout retries",
                    taskType = "CODING"
                ),
                SeedTopic(
                    title = "Function & tool calling trade-offs",
                    subtopics = "Single vs parallel tool calls\nValidating model tool arguments\nError recovery & fallback prompts\nModel selection (latency vs cost)",
                    taskType = "CHECKLIST"
                )
            )
        ),
        SeedDay(
            dayNumber = 65,
            title = "Embeddings, Vector DBs & RAG Deep Dive",
            summary = "Master the end-to-end RAG story: chunking, hybrid retrieval, citations, and evaluation.",
            objectives = listOf(
                "Defend your chunk size, overlap, and metadata design decisions",
                "Explain when hybrid search + reranking beats naive vector search",
                "Measure retrieval quality separately from answer generation quality"
            ),
            conceptNotes = "When asked 'How would you improve a failing RAG system?', always split the diagnosis in two: Retrieval (did the right chunk appear in top-k?) vs Generation (did the LLM cite it accurately?).",
            codeLanguage = "python",
            codeSnippet = """def recall_at_k(expected_doc: str, retrieved_docs: list[str], k: int = 5) -> float:
    return 1.0 if expected_doc in retrieved_docs[:k] else 0.0

# Separate retrieval eval (Recall@k) from generation faithfulness.""",
            practiceExercise = "Walk through 3 common RAG failure modes (bad chunking, synonym mismatch, missing refusal rule) and their fixes.",
            miniAssignment = "Outline your trade-off table: ChromaDB vs pgvector vs managed vector DB.",
            interviewQuestions = "Why can naive cosine similarity miss exact error codes or SKU numbers? How do you enforce citations?",
            knowledgeCheck = "Confirm you know how document content hashing prevents duplicate vector indexing.",
            topics = listOf(
                SeedTopic(
                    title = "Chunking & embedding strategy",
                    subtopics = "Fixed vs recursive vs semantic chunking\nChunk size & overlap trade-offs\nCosine vs dot product similarity\nMetadata enrichment & doc hashing",
                    taskType = "TOPIC"
                ),
                SeedTopic(
                    title = "Retrieval & RAG pipeline design",
                    subtopics = "Dense vs BM25 keyword vs hybrid search\nReranking & top-k tuning\nStrict grounded citations & refusal rules\nChromaDB vs pgvector vs managed stores",
                    taskType = "CODING"
                ),
                SeedTopic(
                    title = "RAG evaluation & debugging",
                    subtopics = "Hit rate & Recall@k metrics\nFaithfulness vs answer relevance\nBad retrieval vs bad synthesis diagnosis\nBuilding a golden test set",
                    taskType = "CHECKLIST"
                )
            )
        ),
        SeedDay(
            dayNumber = 66,
            title = "Agents, LangGraph, MCP & Production Security",
            summary = "Review deterministic agent orchestration, MCP server boundaries, and production guardrails.",
            objectives = listOf(
                "Explain when to use a fixed workflow vs an autonomous agent loop",
                "Draw LangGraph state, nodes, conditional edges, and HITL gates",
                "Defend MCP read-only security, injection defense, and observability"
            ),
            conceptNotes = "In production engineering interviews, restraint scores big points: explain why bounded LangGraph state machines with human approval beat unconstrained 'do everything' agents.",
            codeLanguage = "python",
            codeSnippet = """def should_escalate(state: dict) -> str:
    if state.get("confidence", 0.0) < 0.7:
        return "human_review"
    if state.get("steps", 0) >= 5:
        return "stop_safely"
    return "draft_report\"""",
            practiceExercise = "Diagram your Project 2 MCP + LangGraph flow on paper in under 90 seconds.",
            miniAssignment = "List 4 guardrails: parameterized SQL, secret redaction, max-step cap, and prompt-injection tests.",
            interviewQuestions = "What problem does MCP solve compared to custom REST tool wrappers? How do you stop infinite agent loops?",
            knowledgeCheck = "Verify you can explain Host/Client/Server in MCP and Tools vs Resources.",
            topics = listOf(
                SeedTopic(
                    title = "Agent workflows & LangGraph",
                    subtopics = "Chatbots vs workflows vs agents\nState schema & reducer functions\nConditional edges & loop guards\nCheckpointing & human-in-the-loop",
                    taskType = "TOPIC"
                ),
                SeedTopic(
                    title = "MCP architecture & tool servers",
                    subtopics = "Host vs client vs server roles\nTools vs resources vs prompts\nRead-only DB tools & parameterized SQL\nStdio vs Streamable HTTP transport",
                    taskType = "CODING"
                ),
                SeedTopic(
                    title = "Production readiness & AI security",
                    subtopics = "Prompt & log-injection defense\nSecret redaction & least-privilege roles\nStructured logging & cost tracing\nDocker healthchecks & rollback plan",
                    taskType = "CHECKLIST"
                )
            )
        ),
        SeedDay(
            dayNumber = 67,
            title = "System Design, Capstone Pitches & Mock Interview",
            summary = "Run a full dress rehearsal combining system design, capstone storytelling, and behavioral answers.",
            objectives = listOf(
                "Deliver tight 2-minute pitches for Project 1 and Project 2",
                "Structure an AI Data platform system design cleanly under time pressure",
                "Polish STAR behavioral stories and target-company questions"
            ),
            conceptNotes = "Always open system design answers by clarifying requirements (volume, latency SLA, freshness, security, budget), then build from ingestion -> storage -> retrieval/orchestration -> serving -> monitoring.",
            codeLanguage = "text",
            codeSnippet = """2-Minute Capstone Pitch Template:
1. Problem: Who wastes time today & why?
2. Architecture: Key pipeline + RAG / LangGraph / MCP pieces
3. Trade-off: One hard decision & what you rejected
4. Result: Eval score, latency, or manual effort saved
5. Next step: Auth, RBAC, tracing, scaling""",
            practiceExercise = "Record yourself answering: 'Design a company-wide internal docs + pipeline failure copilot.'",
            miniAssignment = "Do a 30-minute timed mock round: 1 SQL query, 1 Spark question, 1 RAG/agent design.",
            interviewQuestions = "What's the hardest data or AI reliability bug you've handled? What do you inspect first in production?",
            knowledgeCheck = "Review all unchecked Week 9 subtopics and export a fresh JSON backup!",
            topics = listOf(
                SeedTopic(
                    title = "End-to-end AI Data system design",
                    subtopics = "Clarify scale / SLA / latency first\nIngestion + Medallion + vector indexing\nOnline serving + caching + fallbacks\nMonitoring drift / cost / accuracy",
                    taskType = "ASSIGNMENT"
                ),
                SeedTopic(
                    title = "Project 1 & Project 2 walkthroughs",
                    subtopics = "2-min Problem -> Architecture -> Result pitch\nKey trade-offs & bottlenecks solved\nConcrete eval score & latency metrics\nNext-step enterprise upgrades",
                    taskType = "ASSIGNMENT"
                ),
                SeedTopic(
                    title = "Final mock interview checklist",
                    subtopics = "Explain SQL/PySpark + RAG live clearly\nAsk clarifying questions before coding\nReview weak topics & personal notes\nPrepare behavioral STAR stories",
                    taskType = "CHECKLIST"
                )
            )
        )
    )
)
