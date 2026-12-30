package com.example.data.seed

import com.example.data.entity.RoadmapItemEntity
import com.example.data.entity.RoadmapTrack

/**
 * Minimal, timeline-free roadmap checklists for the 2 tracks:
 * 1) Better as Data Engineer (merged cleanly from both user checklists)
 * 2) Get started with AI to build a complete AI product
 */
fun seedRoadmapItems(): List<RoadmapItemEntity> =
    dataEngineerRoadmap() + aiProductRoadmap() + seedDeJobSwitchProRoadmap()

private fun deItem(
    sectionNumber: Int,
    sectionTitle: String,
    title: String,
    subtopics: List<String>,
    resourceNote: String,
    sortOrder: Int
) = RoadmapItemEntity(
    trackKey = RoadmapTrack.DATA_ENGINEER.key,
    sectionNumber = sectionNumber,
    sectionTitle = sectionTitle,
    title = title,
    subtopicsText = subtopics.joinToString("\n"),
    resourceNote = resourceNote,
    isCompleted = false,
    sortOrder = sortOrder
)

private fun aiItem(
    sectionNumber: Int,
    sectionTitle: String,
    title: String,
    subtopics: List<String>,
    resourceNote: String,
    sortOrder: Int
) = RoadmapItemEntity(
    trackKey = RoadmapTrack.AI_PRODUCT.key,
    sectionNumber = sectionNumber,
    sectionTitle = sectionTitle,
    title = title,
    subtopicsText = subtopics.joinToString("\n"),
    resourceNote = resourceNote,
    isCompleted = false,
    sortOrder = sortOrder
)

private fun dataEngineerRoadmap(): List<RoadmapItemEntity> = listOf(
    // 1. CORE & FOUNDATIONS
    deItem(
        1, "Core & Foundations",
        "SQL: joins & window functions",
        listOf("INNER, LEFT, FULL & CROSS joins", "ROW_NUMBER, RANK & DENSE_RANK", "LAG, LEAD & running totals", "CTEs & deduplication patterns"),
        "Azure / Databricks SQL",
        0
    ),
    deItem(
        1, "Core & Foundations",
        "SQL: query plans & tuning",
        listOf("Reading EXPLAIN plans", "Filter early & partition pruning", "Indexing trade-offs & avoiding SELECT *"),
        "Databricks Query Profile",
        1
    ),
    deItem(
        1, "Core & Foundations",
        "Python: clean code, testing & packaging",
        listOf("Modular functions & type hints", "Unit tests with pytest", "Packaging, virtualenvs & linting"),
        "Python / pytest",
        2
    ),

    // 2. DATA MODELLING
    deItem(
        2, "Data Modelling",
        "Dimensional modelling: facts, dimensions & SCDs",
        listOf("Star schema & grain definition", "SCD Type 1 vs Type 2 design", "Surrogate keys & hash diffs"),
        "Warehouse design",
        0
    ),
    deItem(
        2, "Data Modelling",
        "Lakehouse: medallion architecture & data contracts",
        listOf("Bronze, Silver & Gold layers", "Schema enforcement & data contracts", "Raw immutability & Silver dedup"),
        "Azure Lakehouse",
        1
    ),

    // 3. SPARK
    deItem(
        3, "Spark",
        "Partitions, shuffles & execution",
        listOf("Narrow vs wide transformations", "repartition vs coalesce", "Memory & caching levels"),
        "PySpark",
        0
    ),
    deItem(
        3, "Spark",
        "Joins & data skew",
        listOf("Broadcast join thresholds", "Spotting hot keys & skew", "Salting & Adaptive Query Execution"),
        "Databricks PySpark",
        1
    ),
    deItem(
        3, "Spark",
        "Reading the Spark UI",
        listOf("Stages, tasks & DAG graph", "Memory vs disk spill checks", "Identifying stragglers & GC pauses"),
        "Spark UI diagnostics",
        2
    ),

    // 4. DELTA LAKE
    deItem(
        4, "Delta Lake",
        "Merge, upserts & reliability",
        listOf("Idempotent MERGE patterns", "Schema evolution & enforcement", "Time travel & _delta_log"),
        "Delta Lake",
        0
    ),
    deItem(
        4, "Delta Lake",
        "Optimise, file layout & clustering",
        listOf("Small-files compaction (OPTIMIZE)", "Liquid clustering vs ZORDER", "VACUUM & retention hygiene"),
        "Databricks Delta",
        1
    ),

    // 5. PIPELINES & STREAMING
    deItem(
        5, "Pipelines & Streaming",
        "Batch & incremental loads",
        listOf("Watermark-based ingestion", "CDC log processing", "Idempotent backfills & reprocessing"),
        "Azure Data Factory / Auto Loader",
        0
    ),
    deItem(
        5, "Pipelines & Streaming",
        "Streaming: Kafka, Structured Streaming & late data",
        listOf("Event-time vs processing-time", "Watermarks & late-arriving events", "Checkpointing & fault tolerance"),
        "Structured Streaming",
        1
    ),
    deItem(
        5, "Pipelines & Streaming",
        "Orchestration, retries & backfills",
        listOf("Databricks Workflows & ADF triggers", "Retry policies & timeout guards", "Parameterized backfill runs"),
        "Databricks Workflows / ADF",
        2
    ),
    deItem(
        5, "Pipelines & Streaming",
        "Reliability: data quality & alerting",
        listOf("Null, uniqueness & freshness checks", "Quarantine tables & dead-lettering", "SLA alerts & recovery runbooks"),
        "Production reliability",
        3
    ),

    // 6. PLATFORM & PRODUCTION
    deItem(
        6, "Platform & Production",
        "Governance: Unity Catalog, access & lineage",
        listOf("Catalog, schema & table hierarchy", "Access grants & row/column masks", "Column lineage & audit logs"),
        "Unity Catalog",
        0
    ),
    deItem(
        6, "Platform & Production",
        "DevOps: Git, CI/CD & Terraform",
        listOf("Branching, PR reviews & checks", "CI/CD & Databricks Asset Bundles", "Infrastructure as code (Terraform)"),
        "GitHub Actions / Terraform",
        1
    ),
    deItem(
        6, "Platform & Production",
        "Cost control & cluster sizing",
        listOf("Job vs all-purpose clusters", "Autoscaling, Photon & spot nodes", "Monitoring spend & tagging"),
        "FinOps on Azure / Databricks",
        2
    ),

    // 7. DESIGN
    deItem(
        7, "Design",
        "Build one end-to-end pipeline",
        listOf("Ingest -> Bronze -> Silver -> Gold", "Orchestration, tests & DQ gates", "Deploy cleanly on Azure / Databricks"),
        "Capstone build",
        0
    ),
    deItem(
        7, "Design",
        "System design, trade-offs & failure handling",
        listOf("Batch vs streaming trade-offs", "Recovery, idempotency & SLAs", "Explain architecture clearly"),
        "Architecture review",
        1
    )
)

/**
 * Public helper so existing installs can overwrite only the AI Product track atomically.
 */
fun seedAiProductRoadmap(): List<RoadmapItemEntity> = aiProductRoadmap()

private fun aiProductRoadmap(): List<RoadmapItemEntity> = listOf(
    // STAGE 1: FOUNDATIONS
    aiItem(
        1, "Foundations",
        "Python",
        listOf("Syntax, functions, classes", "APIs, JSON, async", "Git"),
        "",
        0
    ),
    aiItem(
        1, "Foundations",
        "Machine learning",
        listOf("Data, training, testing", "Overfitting, metrics"),
        "",
        1
    ),
    aiItem(
        1, "Foundations",
        "Deep learning",
        listOf("Neural networks, backpropagation", "Attention, transformers"),
        "",
        2
    ),
    aiItem(
        1, "Foundations",
        "★ BUILD: a simple text classifier",
        emptyList(),
        "Build milestone",
        3
    ),

    // STAGE 2: LLMs
    aiItem(
        2, "LLMs",
        "Tokens, context window, sampling",
        emptyList(),
        "",
        0
    ),
    aiItem(
        2, "LLMs",
        "Model APIs, structured output",
        emptyList(),
        "",
        1
    ),
    aiItem(
        2, "LLMs",
        "Choosing models: quality, cost, speed",
        emptyList(),
        "",
        2
    ),
    aiItem(
        2, "LLMs",
        "Prompting",
        emptyList(),
        "",
        3
    ),
    aiItem(
        2, "LLMs",
        "Context engineering",
        emptyList(),
        "",
        4
    ),
    aiItem(
        2, "LLMs",
        "★ BUILD: a chatbot",
        emptyList(),
        "Build milestone",
        5
    ),

    // STAGE 3: RAG
    aiItem(
        3, "RAG",
        "Embeddings, vector databases",
        emptyList(),
        "",
        0
    ),
    aiItem(
        3, "RAG",
        "Loading and chunking documents",
        emptyList(),
        "",
        1
    ),
    aiItem(
        3, "RAG",
        "Retrieval, reranking",
        emptyList(),
        "",
        2
    ),
    aiItem(
        3, "RAG",
        "Answers with citations",
        emptyList(),
        "",
        3
    ),
    aiItem(
        3, "RAG",
        "★ BUILD: chat with your documents",
        emptyList(),
        "Build milestone",
        4
    ),

    // STAGE 4: AGENTS
    aiItem(
        4, "Agents",
        "Agent loop: think, act, observe",
        emptyList(),
        "",
        0
    ),
    aiItem(
        4, "Agents",
        "Tool calling",
        emptyList(),
        "",
        1
    ),
    aiItem(
        4, "Agents",
        "Memory and state",
        emptyList(),
        "",
        2
    ),
    aiItem(
        4, "Agents",
        "MCP",
        emptyList(),
        "",
        3
    ),
    aiItem(
        4, "Agents",
        "One framework (LangGraph)",
        emptyList(),
        "",
        4
    ),
    aiItem(
        4, "Agents",
        "Multi-agent: when it's worth it",
        emptyList(),
        "",
        5
    ),
    aiItem(
        4, "Agents",
        "★ BUILD: an agent that completes a real task",
        emptyList(),
        "Build milestone",
        6
    ),

    // STAGE 5: RELIABILITY
    aiItem(
        5, "Reliability",
        "Test sets and evals",
        emptyList(),
        "",
        0
    ),
    aiItem(
        5, "Reliability",
        "Tracing and debugging",
        emptyList(),
        "",
        1
    ),
    aiItem(
        5, "Reliability",
        "Prompt injection, guardrails",
        emptyList(),
        "",
        2
    ),
    aiItem(
        5, "Reliability",
        "Human approval for risky actions",
        emptyList(),
        "",
        3
    ),

    // STAGE 6: PRODUCT
    aiItem(
        6, "Product",
        "One user, one painful problem",
        emptyList(),
        "",
        0
    ),
    aiItem(
        6, "Product",
        "Smallest useful version",
        emptyList(),
        "",
        1
    ),
    aiItem(
        6, "Product",
        "Backend, database, login",
        emptyList(),
        "",
        2
    ),
    aiItem(
        6, "Product",
        "Simple UI",
        emptyList(),
        "",
        3
    ),
    aiItem(
        6, "Product",
        "Docker, cloud deployment",
        emptyList(),
        "",
        4
    ),
    aiItem(
        6, "Product",
        "Monitoring and cost limits",
        emptyList(),
        "",
        5
    ),
    aiItem(
        6, "Product",
        "★ BUILD: launch to real users and improve",
        emptyList(),
        "Build milestone",
        6
    ),

    // LATER, ONLY IF NEEDED
    aiItem(
        7, "Later, only if needed",
        "Fine-tuning",
        emptyList(),
        "",
        0
    ),
    aiItem(
        7, "Later, only if needed",
        "Running open models",
        emptyList(),
        "",
        1
    ),
    aiItem(
        7, "Later, only if needed",
        "Voice and image models",
        emptyList(),
        "",
        2
    )
)
