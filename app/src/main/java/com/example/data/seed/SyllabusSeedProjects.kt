package com.example.data.seed

fun seedProjects(): List<SeedProject> = listOf(
    SeedProject(
        projectNumber = 1,
        title = "AI Data Assistant",
        description = "Upload PDF, CSV, or TXT files, chunk and embed documents into ChromaDB, retrieve relevant context, and answer questions with grounded LLM responses and source citations via a clean chat UI.",
        techStack = "Python, FastAPI, Gemini/OpenAI API, LangChain, ChromaDB, Streamlit",
        weekNumber = 7,
        milestones = listOf(
            "Scaffold FastAPI backend and file upload endpoint",
            "Build PDF, CSV, and TXT extraction & chunking pipeline",
            "Generate embeddings and persist vectors in ChromaDB",
            "Implement hybrid retrieval with source citation metadata",
            "Wire LLM answer synthesis with strict grounding prompt",
            "Build Streamlit chat UI with document switcher & citations",
            "Add error handling, logging, and Docker deployment"
        )
    ),
    SeedProject(
        projectNumber = 2,
        title = "AI Data Engineering Copilot",
        description = "An agentic copilot that reads PySpark and Airflow pipeline logs, analyzes failures, identifies root causes, queries metadata via MCP tools, and generates incident reports with human-in-the-loop approval.",
        techStack = "Python, PySpark, FastAPI, LangGraph, MCP, LLM API, PostgreSQL",
        weekNumber = 8,
        milestones = listOf(
            "Set up PostgreSQL metadata & incident log schema",
            "Build log parser tool for PySpark & Airflow failure traces",
            "Expose metadata lookup and history queries as an MCP server",
            "Design LangGraph state machine with conditional routing",
            "Implement root-cause diagnosis & fix suggestion nodes",
            "Add human-in-the-loop approval gate before remediation",
            "Generate structured incident report & serve via FastAPI dashboard"
        )
    )
)
