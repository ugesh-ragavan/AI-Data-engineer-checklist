package com.example.data.seed

fun weeks1To2(): List<SeedWeek> = listOf(
    SeedWeek(
        weekNumber = 1,
        title = "Python and API Fundamentals",
        subtitle = "Production Python, typing, OOP, REST APIs, FastAPI & Pydantic",
        miniProjectTitle = "API Data Ingestion App",
        miniProjectDescription = "Build a Python app that fetches external REST API data, validates it with Pydantic, handles retries, and stores records in a database.",
        days = listOf(
            SeedDay(
                dayNumber = 1,
                title = "Python Engineering Fundamentals",
                summary = "Write clean, typed, memory-efficient Python beyond notebook scripts.",
                objectives = listOf(
                    "Choose the right built-in data structures for lookup, ordering, and deduplication",
                    "Use comprehensions, generators, and type hints for pipeline code",
                    "Profile list vs generator memory footprint"
                ),
                conceptNotes = "In AI Data Engineering, Python glues together ingestion APIs, chunking jobs, and LLM calls. Prefer dicts/sets for O(1) lookups, dataclasses for structured payloads, and generators when streaming large files or API pages so memory stays bounded.",
                codeLanguage = "python",
                codeSnippet = """from dataclasses import dataclass
from typing import Iterator

@dataclass(frozen=True)
class PipelineEvent:
    source: str
    table: str
    rows: int

def stream_valid(events: list[dict]) -> Iterator[PipelineEvent]:
    for e in events:
        if e.get("rows", 0) > 0:
            yield PipelineEvent(e["source"], e["table"], e["rows"])""",
                practiceExercise = "Convert a list-based JSON log filter into a typed generator function that deduplicates by event_id using a set.",
                miniAssignment = "Write a script that reads a 10,000-row sample CSV lazily and prints row counts per source.",
                interviewQuestions = "When should you choose a generator over a list? How do sets achieve O(1) average lookup?",
                knowledgeCheck = "Can you explain the difference between shallow and deep copy in nested JSON dicts?",
                topics = listOf(
                    SeedTopic("Data structures for pipelines", "Lists, tuples, dicts, sets, defaultdict, Counter", "TOPIC"),
                    SeedTopic("Type hints & dataclasses", "Optional, TypedDict, frozen dataclasses", "TOPIC"),
                    SeedTopic("Build lazy log stream filter", "Refactor eager loop to generator", "CODING"),
                    SeedTopic("Complete Day 1 checklist", "Verify script runs cleanly with zero warnings", "CHECKLIST")
                )
            ),
            SeedDay(
                dayNumber = 2,
                title = "Functions, Decorators & OOP",
                summary = "Structure reusable connectors and retry wrappers using functions and classes.",
                objectives = listOf(
                    "Write composable functions with explicit inputs and outputs",
                    "Build a retry/timing decorator for flaky API calls",
                    "Apply composition over deep inheritance"
                ),
                conceptNotes = "API clients and LLM gateways fail intermittently. Wrapping calls with decorators keeps retry, logging, and rate-limit logic separate from business logic.",
                codeLanguage = "python",
                codeSnippet = """import time
from functools import wraps

def retry(max_attempts: int = 3, delay: float = 1.0):
    def decorator(fn):
        @wraps(fn)
        def wrapper(*args, **kwargs):
            for attempt in range(1, max_attempts + 1):
                try:
                    return fn(*args, **kwargs)
                except RuntimeError:
                    if attempt == max_attempts:
                        raise
                    time.sleep(delay * attempt)
        return wrapper
    return decorator""",
                practiceExercise = "Create a BaseConnector class and a RestConnector subclass with configurable timeout and retry.",
                miniAssignment = "Add structured timing logs to two simulated pipeline functions via a custom decorator.",
                interviewQuestions = "Why is @wraps(fn) important in decorators? When is composition better than inheritance?",
                knowledgeCheck = "Trace execution order of stacked decorators.",
                topics = listOf(
                    SeedTopic("Functions & closures", "First-class functions, *args, **kwargs, functools.wraps", "TOPIC"),
                    SeedTopic("OOP for data connectors", "Abstract base classes, composition, dunder methods", "TOPIC"),
                    SeedTopic("Implement exponential backoff decorator", "Test with simulated transient errors", "CODING")
                )
            ),
            SeedDay(
                dayNumber = 3,
                title = "Exception Handling, Logging & JSON",
                summary = "Replace print debugging with resilient error handling and structured JSON logs.",
                objectives = listOf(
                    "Define custom exception hierarchies for ingestion stages",
                    "Configure Python logging with timestamps and levels",
                    "Safely serialize and validate nested JSON"
                ),
                conceptNotes = "Silent except blocks hide corrupted records. Catch specific exceptions, preserve stack context with 'raise ... from err', and emit JSON-friendly log fields for downstream observability.",
                codeLanguage = "python",
                codeSnippet = """import json, logging

logging.basicConfig(level=logging.INFO, format="%(asctime)s %(levelname)s %(message)s")
log = logging.getLogger("ingest")

class SchemaError(ValueError):
    pass

def parse_payload(raw: str) -> dict:
    try:
        data = json.loads(raw)
        if "id" not in data:
            raise SchemaError("Missing required field: id")
        return data
    except json.JSONDecodeError as err:
        log.error("Invalid JSON payload: %s", err)
        raise""",
                practiceExercise = "Write a parser that routes bad JSON rows to a dead-letter list while processing valid rows.",
                miniAssignment = "Configure rotating file logging and emit summary counts at pipeline end.",
                interviewQuestions = "Difference between catch-all Exception and domain exceptions? How do you handle poison-pill JSON records?",
                knowledgeCheck = "Why does json.dumps fail on datetime objects and how do you fix it?",
                topics = listOf(
                    SeedTopic("Custom exception hierarchy", "try/except/else/finally, exception chaining", "TOPIC"),
                    SeedTopic("Structured logging", "Levels, handlers, formatters, avoiding secrets in logs", "TOPIC"),
                    SeedTopic("Dead-letter JSON parser", "Parse mixed batch and isolate malformed rows", "CODING")
                )
            ),
            SeedDay(
                dayNumber = 4,
                title = "REST APIs, HTTP & Requests",
                summary = "Consume paginated external APIs reliably with sessions, timeouts, and headers.",
                objectives = listOf(
                    "Master HTTP methods, status codes, headers, and query params",
                    "Reuse TCP connections with requests.Session",
                    "Implement cursor and page-based pagination"
                ),
                conceptNotes = "Never call requests.get without a timeout. Distinguish retryable status codes (429, 502, 503, 504) from permanent client errors (400, 401, 404).",
                codeLanguage = "python",
                codeSnippet = """import requests

def fetch_all_pages(base_url: str, token: str) -> list[dict]:
    session = requests.Session()
    session.headers["Authorization"] = f"Bearer {token}"
    results, page = [], 1
    while True:
        resp = session.get(base_url, params={"page": page, "limit": 50}, timeout=10)
        resp.raise_for_status()
        batch = resp.json().get("items", [])
        if not batch:
            break
        results.extend(batch)
        page += 1
    return results""",
                practiceExercise = "Fetch a public REST API (e.g., GitHub repos or Open-Meteo weather) with timeout and status checks.",
                miniAssignment = "Write a paginated API fetcher that saves raw JSON pages into a local bronze folder.",
                interviewQuestions = "Difference between PUT and PATCH? How do you respect Retry-After on HTTP 429?",
                knowledgeCheck = "List HTTP status codes you should retry vs fail fast.",
                topics = listOf(
                    SeedTopic("HTTP protocol essentials", "GET, POST, PUT, PATCH, DELETE, idempotency", "TOPIC"),
                    SeedTopic("Requests session & timeouts", "Auth headers, query params, raise_for_status", "TOPIC"),
                    SeedTopic("Paginated API extractor", "Handle cursor/page loops and 429 backoff", "CODING")
                )
            ),
            SeedDay(
                dayNumber = 5,
                title = "Pydantic Data Validation",
                summary = "Enforce strict runtime schemas for API inputs, configs, and LLM structured outputs.",
                objectives = listOf(
                    "Model nested schemas with Pydantic v2 BaseModel",
                    "Write custom field validators and sensible defaults",
                    "Load environment settings cleanly with BaseSettings"
                ),
                conceptNotes = "Pydantic is the backbone of FastAPI and modern LLM structured output pipelines. Defining clear field descriptions also doubles as schema guidance for function calling.",
                codeLanguage = "python",
                codeSnippet = """from pydantic import BaseModel, Field, field_validator

class JobStatus(BaseModel):
    job_id: str = Field(..., min_length=3)
    rows_written: int = Field(ge=0)
    status: str

    @field_validator("status")
    @classmethod
    def check_status(cls, v: str) -> str:
        allowed = {"SUCCESS", "FAILED", "RUNNING"}
        if v.upper() not in allowed:
            raise ValueError(f"status must be in {allowed}")
        return v.upper()""",
                practiceExercise = "Create Pydantic models for a pipeline run event containing nested stage metrics.",
                miniAssignment = "Validate a batch of 20 messy JSON records and print clean validation error summaries.",
                interviewQuestions = "How does Pydantic differ from Python dataclasses? Why is it critical for LLM JSON outputs?",
                knowledgeCheck = "What does model_dump() vs model_dump_json() return?",
                topics = listOf(
                    SeedTopic("Pydantic v2 models", "BaseModel, Field constraints, nested schemas", "TOPIC"),
                    SeedTopic("Validators & JSON Schema", "field_validator, model_validate, model_json_schema", "TOPIC"),
                    SeedTopic("Schema validation exercise", "Validate API payloads and reject bad rows", "CODING")
                )
            ),
            SeedDay(
                dayNumber = 6,
                title = "FastAPI Service Foundations",
                summary = "Expose Python pipelines and AI tools as fast, self-documented HTTP services.",
                objectives = listOf(
                    "Create GET/POST endpoints with path, query, and body models",
                    "Use HTTPException and health checks cleanly",
                    "Test endpoints interactively via OpenAPI /docs"
                ),
                conceptNotes = "FastAPI pairs async Python with Pydantic validation and automatic Swagger docs. It will serve as the API gateway for both Capstone Project 1 and Project 2.",
                codeLanguage = "python",
                codeSnippet = """from fastapi import FastAPI, HTTPException
from pydantic import BaseModel

app = FastAPI(title="Pipeline Service")

class TriggerRequest(BaseModel):
    pipeline_name: str
    full_refresh: bool = False

@app.get("/health")
def health():
    return {"status": "ok"}

@app.post("/jobs/trigger")
def trigger_job(req: TriggerRequest):
    if not req.pipeline_name.strip():
        raise HTTPException(status_code=400, detail="pipeline_name required")
    return {"queued": req.pipeline_name, "full_refresh": req.full_refresh}""",
                practiceExercise = "Build a FastAPI app with /health, /items, and /items/{id} endpoints backed by an in-memory dict.",
                miniAssignment = "Add request logging middleware and verify error status codes with curl or TestClient.",
                interviewQuestions = "When should a FastAPI endpoint be async def vs def? How does dependency injection work?",
                knowledgeCheck = "Where does FastAPI serve auto-generated OpenAPI docs?",
                topics = listOf(
                    SeedTopic("Routing & models", "GET, POST, path/query params, response_model", "TOPIC"),
                    SeedTopic("Errors & middleware", "HTTPException, status codes, CORS", "TOPIC"),
                    SeedTopic("Build CRUD FastAPI service", "Add health check and TestClient tests", "CODING")
                )
            ),
            SeedDay(
                dayNumber = 7,
                title = "Week 1 Mini Project: API to DB",
                summary = "Combine Requests, Pydantic, logging, and SQLite/PostgreSQL into a reliable ingestion app.",
                objectives = listOf(
                    "Fetch data from a public REST API with retry logic",
                    "Validate every record via Pydantic before insertion",
                    "Persist idempotently using upsert/primary keys"
                ),
                conceptNotes = "Real ingestion jobs must be safe to re-run. Design tables with natural primary keys and use INSERT OR REPLACE / ON CONFLICT DO UPDATE so retries never duplicate rows.",
                codeLanguage = "python",
                codeSnippet = """import sqlite3

def upsert_weather(conn: sqlite3.Connection, row: tuple):
    conn.execute(
        \"\"\"INSERT INTO weather (city, ts, temp_c)
           VALUES (?, ?, ?)
           ON CONFLICT(city, ts) DO UPDATE SET temp_c = excluded.temp_c\"\"\",
        row
    )
    conn.commit()""",
                practiceExercise = "Run your ingestion app twice and verify the row count stays identical.",
                miniAssignment = "Write a concise README explaining setup, schema, retry behavior, and sample output.",
                interviewQuestions = "How do you guarantee idempotency in an API ingestion job?",
                knowledgeCheck = "Verify logs capture fetched count, valid count, and rejected count.",
                topics = listOf(
                    SeedTopic("API fetch + Pydantic validation", "Wire retry decorator and structured logging", "ASSIGNMENT"),
                    SeedTopic("Idempotent DB upsert", "Store validated records in SQLite or Postgres", "CODING"),
                    SeedTopic("Week 1 review & README", "Document architecture and failure handling", "CHECKLIST")
                )
            )
        )
    ),
    SeedWeek(
        weekNumber = 2,
        title = "Advanced Data Engineering",
        subtitle = "SQL tuning, CDC, SCD1/2, PySpark internals, Delta Lake & Medallion",
        miniProjectTitle = "Bronze-Silver-Gold Pipeline",
        miniProjectDescription = "Build an incremental Medallion lakehouse pipeline in PySpark and Delta Lake with schema enforcement, MERGE upserts, and aggregated Gold metrics.",
        days = listOf(
            SeedDay(
                dayNumber = 8,
                title = "Advanced SQL: Joins & Window Functions",
                summary = "Solve analytical ranking, deduplication, and running total problems in SQL.",
                objectives = listOf(
                    "Use ROW_NUMBER, RANK, DENSE_RANK, LAG, and LEAD accurately",
                    "Write clean window frames for moving averages",
                    "Deduplicate CDC streams cleanly with QUALIFY / CTE"
                ),
                conceptNotes = "Window functions compute metrics across related rows without collapsing granularity. Pairing ROW_NUMBER() with ORDER BY updated_at DESC is the cleanest deduplication pattern before Delta MERGE.",
                codeLanguage = "sql",
                codeSnippet = """WITH ranked AS (
    SELECT
        customer_id, email, updated_at,
        ROW_NUMBER() OVER (
            PARTITION BY customer_id
            ORDER BY updated_at DESC
        ) AS rn
    FROM raw_customers
)
SELECT customer_id, email, updated_at
FROM ranked
WHERE rn = 1;""",
                practiceExercise = "Write SQL to compute 7-day rolling revenue and day-over-day growth percentage.",
                miniAssignment = "Identify users with 3+ consecutive failed logins using LAG/LEAD.",
                interviewQuestions = "RANK vs DENSE_RANK vs ROW_NUMBER? Difference between ROWS and RANGE window frames?",
                knowledgeCheck = "Explain why filtering a window function requires a CTE or subquery (or QUALIFY).",
                topics = listOf(
                    SeedTopic("Window function mechanics", "PARTITION BY, ORDER BY, frames", "TOPIC"),
                    SeedTopic("Deduplication & sessionization", "ROW_NUMBER, LAG/LEAD patterns", "TOPIC"),
                    SeedTopic("SQL analytics drills", "Rolling sums and gap-and-island query", "CODING")
                )
            ),
            SeedDay(
                dayNumber = 9,
                title = "CTEs & SQL Query Optimization",
                summary = "Read execution plans and eliminate scans, shuffles, and correlated subqueries.",
                objectives = listOf(
                    "Interpret EXPLAIN plans for seq scans, hash joins, and spills",
                    "Push predicates early and prune unnecessary columns",
                    "Choose CTEs vs temp tables/indexes wisely"
                ),
                conceptNotes = "The fastest data is the data you never scan. Always project only required columns, apply partition filters in WHERE, and avoid wrapping indexed columns in functions like YEAR(dt) = 2026.",
                codeLanguage = "sql",
                codeSnippet = """-- SARGable date filter allows partition/index pruning
SELECT order_id, total_amount
FROM fact_orders
WHERE order_date >= '2026-01-01'
  AND order_date <  '2026-02-01'
  AND status = 'COMPLETED';""",
                practiceExercise = "Refactor a slow correlated subquery into a single-pass window or hash join.",
                miniAssignment = "Compare EXPLAIN output before and after adding a composite index or SARGable filter.",
                interviewQuestions = "What makes a predicate SARGable? When do hash joins beat nested loops?",
                knowledgeCheck = "Spot why DISTINCT is often a symptom of a missing join condition.",
                topics = listOf(
                    SeedTopic("Reading EXPLAIN plans", "Scan cost, join strategy, memory spill", "TOPIC"),
                    SeedTopic("Predicate pushdown & pruning", "SARGable filters, column projection", "TOPIC"),
                    SeedTopic("Optimize 3 slow SQL queries", "Document before/after plans", "CODING")
                )
            ),
            SeedDay(
                dayNumber = 10,
                title = "Incremental Loading & CDC",
                summary = "Move only changed rows using watermarks, tombstones, and CDC feeds.",
                objectives = listOf(
                    "Compare full reload, timestamp watermark, and log-based CDC",
                    "Handle late-arriving events and soft deletes",
                    "Maintain durable watermark state tables"
                ),
                conceptNotes = "Log-based CDC (Debezium, ADF CDC, Delta CDF) captures inserts, updates, and deletes accurately without missing hard deletes that plain updated_at polling cannot detect.",
                codeLanguage = "sql",
                codeSnippet = """-- Fetch incremental slice using lookback buffer for late data
SELECT *
FROM source_orders
WHERE updated_at >= (
    SELECT last_watermark - INTERVAL '15 minutes'
    FROM etl_watermarks
    WHERE pipeline_name = 'orders_silver'
);""",
                practiceExercise = "Design a watermark metadata table tracking last_success_ts, row_count, and status.",
                miniAssignment = "Simulate a CDC batch with INSERT, UPDATE, and DELETE flags and apply it idempotently.",
                interviewQuestions = "How do you handle hard deletes with timestamp-based loading? What is lookback overlap?",
                knowledgeCheck = "Why must the watermark update happen only after the sink commit succeeds?",
                topics = listOf(
                    SeedTopic("Incremental patterns", "Watermark vs snapshot diff vs log-based CDC", "TOPIC"),
                    SeedTopic("Late data & deletes", "Lookback window, tombstones, replay safety", "TOPIC"),
                    SeedTopic("CDC watermark state design", "Write incremental extract query", "CODING")
                )
            ),
            SeedDay(
                dayNumber = 11,
                title = "SCD Type 1 & Type 2 Design",
                summary = "Preserve historical dimension accuracy cleanly in analytics and AI feature tables.",
                objectives = listOf(
                    "Differentiate SCD Type 0, 1, 2, and 3 use cases",
                    "Implement hash-based change detection for SCD Type 2",
                    "Query point-in-time historical state reliably"
                ),
                conceptNotes = "SCD Type 2 tracks effective_from, effective_to, and is_current flags so historical metrics never mutate retroactively when a customer moves tiers or regions.",
                codeLanguage = "sql",
                codeSnippet = """-- Point-in-time join to SCD Type 2 dimension
SELECT f.order_id, d.customer_tier, f.amount
FROM fact_orders f
JOIN dim_customer_scd2 d
  ON f.customer_id = d.customer_id
 AND f.order_ts >= d.effective_from
 AND f.order_ts <  COALESCE(d.effective_to, TIMESTAMP '9999-12-31');""",
                practiceExercise = "Compute a SHA-256 row hash across tracked columns to detect real attribute changes.",
                miniAssignment = "Write the two-step MERGE logic to expire changed active rows and insert new versions.",
                interviewQuestions = "Why use surrogate keys in SCD2? How do you avoid duplicate active rows?",
                knowledgeCheck = "Draw timeline rows for a customer who upgrades from Free to Pro and back.",
                topics = listOf(
                    SeedTopic("SCD Type 1 vs Type 2", "Surrogate keys, effective dates, is_current", "TOPIC"),
                    SeedTopic("Hash-based change detection", "sha2 / concat_ws handling NULLs safely", "TOPIC"),
                    SeedTopic("Implement SCD2 merge logic", "Expire old version and insert new row", "CODING")
                )
            ),
            SeedDay(
                dayNumber = 12,
                title = "PySpark Transformations & Partitioning",
                summary = "Master Spark lazy evaluation, wide vs narrow dependencies, and partition sizing.",
                objectives = listOf(
                    "Distinguish narrow transformations from shuffle-inducing wide ones",
                    "Use repartition vs coalesce appropriately",
                    "Avoid Python UDF serialization bottlenecks"
                ),
                conceptNotes = "Every shuffle writes intermediate data to disk and ships it across the network. Stick to built-in pyspark.sql.functions so Catalyst and Photon optimize execution natively.",
                codeLanguage = "python",
                codeSnippet = """from pyspark.sql import functions as F

df_clean = (
    df_raw
    .filter(F.col("event_date") >= "2026-01-01")
    .withColumn("email_norm", F.lower(F.trim(F.col("email"))))
    .dropDuplicates(["event_id"])
    .repartition(16, "event_date")
)""",
                practiceExercise = "Replace a Python UDF string normalizer with native F.regexp_replace / F.lower calls.",
                miniAssignment = "Inspect df.explain(True) and identify every Exchange (shuffle) stage.",
                interviewQuestions = "repartition vs coalesce? Why are Pandas/vectorized UDFs faster than regular Python UDFs?",
                knowledgeCheck = "Name three actions that trigger Spark job execution.",
                topics = listOf(
                    SeedTopic("Lazy evaluation & DAGs", "Jobs, stages, tasks, shuffles", "TOPIC"),
                    SeedTopic("Partitioning strategy", "Target 128MB-256MB files, avoid small files", "TOPIC"),
                    SeedTopic("PySpark optimization drill", "Eliminate Python UDF and excess shuffles", "CODING")
                )
            ),
            SeedDay(
                dayNumber = 13,
                title = "Broadcast Joins, Data Skew & Delta Lake",
                summary = "Fix straggler tasks and guarantee ACID merges in Databricks lakehouse tables.",
                objectives = listOf(
                    "Apply broadcast() safely for small dimension tables",
                    "Detect and mitigate skew with AQE or salting",
                    "Run Delta Lake MERGE, OPTIMIZE, and Z-ORDER"
                ),
                conceptNotes = "When one key holds 60% of rows, a single Spark task stalls the entire stage. Enable Adaptive Query Execution (AQE) skew join handling, and use Delta OPTIMIZE + Liquid Clustering/Z-ORDER to keep file reads fast.",
                codeLanguage = "python",
                codeSnippet = """from delta.tables import DeltaTable
from pyspark.sql import functions as F

delta_tbl = DeltaTable.forName(spark, "silver.customers")
(delta_tbl.alias("t")
 .merge(updates_df.alias("s"), "t.customer_id = s.customer_id")
 .whenMatchedUpdateAll(condition="s.updated_at > t.updated_at")
 .whenNotMatchedInsertAll()
 .execute())""",
                practiceExercise = "Write a Delta MERGE with conditional update and schema evolution check.",
                miniAssignment = "Document a checklist for diagnosing a skewed Spark stage in the Spark UI.",
                interviewQuestions = "What causes OOM during broadcast join? How does Delta time travel work via _delta_log?",
                knowledgeCheck = "Explain why VACUUM retention protects concurrent readers.",
                topics = listOf(
                    SeedTopic("Broadcast joins & skew", "AQE, salting, broadcast threshold", "TOPIC"),
                    SeedTopic("Delta Lake ACID & MERGE", "Transaction log, time travel, schema enforcement", "TOPIC"),
                    SeedTopic("Databricks tuning checklist", "OPTIMIZE, Liquid Clustering, VACUUM", "CODING")
                )
            ),
            SeedDay(
                dayNumber = 14,
                title = "Week 2 Mini Project: Medallion Pipeline",
                summary = "Assemble an end-to-end Bronze-Silver-Gold pipeline ready to feed AI retrieval jobs.",
                objectives = listOf(
                    "Ingest raw immutable files into Bronze with ingestion metadata",
                    "Clean, deduplicate, and MERGE records into Silver",
                    "Aggregate business KPIs into Gold and validate row counts"
                ),
                conceptNotes = "Clean Silver/Gold tables are the foundation of enterprise RAG and AI copilots. Garbage in the lakehouse produces confident hallucinations in downstream LLMs.",
                codeLanguage = "python",
                codeSnippet = """gold_df = (
    spark.read.table("silver.orders")
    .groupBy("order_date", "region")
    .agg(
        F.count("*").alias("order_count"),
        F.sum("amount").alias("gross_revenue")
    )
)
gold_df.write.format("delta").mode("overwrite").saveAsTable("gold.daily_region_sales")""",
                practiceExercise = "Add data quality assertions (not-null keys, positive amounts, fresh timestamp).",
                miniAssignment = "Sketch how the Gold table will later power a RAG assistant or SQL agent.",
                interviewQuestions = "How do you enforce data contracts between Bronze, Silver, and Gold?",
                knowledgeCheck = "Verify the pipeline handles re-runs without duplicating rows.",
                topics = listOf(
                    SeedTopic("Bronze & Silver layers", "Raw append + deduplicated Delta MERGE", "CODING"),
                    SeedTopic("Gold aggregations & DQ checks", "Revenue KPIs and null/range validation", "ASSIGNMENT"),
                    SeedTopic("Week 2 completion check", "Review Spark UI plan and pipeline README", "CHECKLIST")
                )
            )
        )
    )
)
