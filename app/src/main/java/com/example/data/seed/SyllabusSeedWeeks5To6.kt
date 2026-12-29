package com.example.data.seed

fun weeks5To6(): List<SeedWeek> = listOf(
    SeedWeek(
        weekNumber = 5,
        title = "Agentic AI and LangGraph",
        subtitle = "Workflows vs agents, tool loops, state, memory, routing & HITL",
        miniProjectTitle = "Multi-Tool AI Agent",
        miniProjectDescription = "Build a stateful LangGraph agent that routes requests across SQL lookup, log parsing, and summary tools with human-in-the-loop approval.",
        days = listOf(
            SeedDay(
                dayNumber = 31,
                title = "Chatbots vs Workflows vs AI Agents",
                summary = "Know when to use deterministic chains versus autonomous agent loops.",
                objectives = listOf(
                    "Distinguish single LLM calls, fixed workflows, and agents",
                    "Identify reliability, latency, and cost risks of open loops",
                    "Design clear step budgets and termination conditions"
                ),
                conceptNotes = "Best production systems use the simplest pattern that works. Start with deterministic workflows (DAGs you already know from Airflow!), and introduce agentic routing only where decisions depend dynamically on intermediate tool output.",
                codeLanguage = "python",
                codeSnippet = """# Simple bounded agent loop
MAX_STEPS = 5
for step in range(MAX_STEPS):
    action = llm_decide(state)
    if action.type == "FINAL_ANSWER":
        return action.content
    result = execute_tool(action.tool, action.args)
    state.observations.append(result)
raise RuntimeError("Exceeded max agent steps")""",
                practiceExercise = "Classify 5 real DE tasks as either fixed workflow or dynamic agent.",
                miniAssignment = "Sketch safety guardrails (max steps, timeout, tool allowlist) for an incident triage agent.",
                interviewQuestions = "When does an agent hurt reliability compared to a deterministic pipeline?",
                knowledgeCheck = "Why is MAX_STEPS mandatory in every agent loop?",
                topics = listOf(
                    SeedTopic("Agent vs workflow spectrum", "Router, orchestrator, evaluator-optimizer", "TOPIC"),
                    SeedTopic("Guardrails & termination", "Max iterations, cost caps, fallback answers", "TOPIC"),
                    SeedTopic("Bounded agent loop sketch", "Trace state across 3 tool turns", "CODING")
                )
            ),
            SeedDay(
                dayNumber = 32,
                title = "Tool Design & Safe Execution",
                summary = "Design narrow, unambiguous, read-only-first tools that LLMs call accurately.",
                objectives = listOf(
                    "Write crisp docstrings and strict parameter validation",
                    "Return actionable error messages so agents self-correct",
                    "Restrict mutating actions behind confirmation"
                ),
                conceptNotes = "Every tool error message is feedback the LLM reads. Instead of crashing with a raw stack trace, return {\"error\": \"Unknown table. Valid options: orders, customers\"}.",
                codeLanguage = "python",
                codeSnippet = """ALLOWED_TABLES = {"bronze.events", "silver.orders", "gold.revenue"}

def inspect_schema(table: str) -> dict:
    if table not in ALLOWED_TABLES:
        return {"error": f"Invalid table '{table}'. Allowed: {sorted(ALLOWED_TABLES)}"}
    return {"table": table, "columns": ["id", "updated_at", "amount"]}""",
                practiceExercise = "Create 3 read-only Data Engineering tools with explicit allowlists and helpful errors.",
                miniAssignment = "Audit one tool to verify it cannot run arbitrary SQL DELETE/DROP commands.",
                interviewQuestions = "How do you prevent SQL injection or destructive calls from an LLM tool?",
                knowledgeCheck = "Why are fewer, focused tools better than dumping 40 tools into context?",
                topics = listOf(
                    SeedTopic("Agent tool ergonomics", "Docstrings, enums, narrow responsibility", "TOPIC"),
                    SeedTopic("Defensive tool execution", "Allowlists, read-only DB roles, timeouts", "TOPIC"),
                    SeedTopic("Build 3 safe DE tools", "Schema lookup, log fetch, job status", "CODING")
                )
            ),
            SeedDay(
                dayNumber = 33,
                title = "Agent State & Short/Long-Term Memory",
                summary = "Design typed shared state schemas and checkpointed persistence.",
                objectives = listOf(
                    "Separate ephemeral scratchpad state from durable user memory",
                    "Use TypedDict/Pydantic state schemas with reducers",
                    "Understand checkpointing for crash recovery and resume"
                ),
                conceptNotes = "Think of agent state like a Spark/Airflow execution context passed cleanly between nodes. Checkpointers persist snapshots after every step so long runs survive restarts and human pauses.",
                codeLanguage = "python",
                codeSnippet = """from typing import TypedDict, Annotated
import operator

class AgentState(TypedDict):
    incident_id: str
    raw_log: str
    findings: Annotated[list[str], operator.add]
    diagnosis: str
    approved: bool""",
                practiceExercise = "Design the typed AgentState for an automated pipeline incident investigator.",
                miniAssignment = "Decide which fields belong in short-term thread state vs long-term Postgres memory.",
                interviewQuestions = "Why use reducers (like operator.add) on list fields in graph state?",
                knowledgeCheck = "Difference between thread-level checkpoints and cross-session semantic memory?",
                topics = listOf(
                    SeedTopic("Typed state schemas", "Reducers, immutable updates, minimal bloat", "TOPIC"),
                    SeedTopic("Memory tiers", "Working state, checkpoints, long-term store", "TOPIC"),
                    SeedTopic("Design Incident AgentState", "Include audit fields and approval flag", "CODING")
                )
            ),
            SeedDay(
                dayNumber = 34,
                title = "LangGraph Basics: Nodes & Edges",
                summary = "Model AI reasoning explicitly as directed graphs with testable Python nodes.",
                objectives = listOf(
                    "Define StateGraph, nodes, START, END, and standard edges",
                    "Keep each node focused on a single testable responsibility",
                    "Compile and invoke the graph with initial state"
                ),
                conceptNotes = "A LangGraph node is just a Python function: take state in, return partial state updates out. This makes unit-testing individual steps painless compared to opaque prompt chains.",
                codeLanguage = "python",
                codeSnippet = """from langgraph.graph import StateGraph, START, END

builder = StateGraph(AgentState)
builder.add_node("parse_log", parse_log_node)
builder.add_node("diagnose", diagnose_node)
builder.add_edge(START, "parse_log")
builder.add_edge("parse_log", "diagnose")
builder.add_edge("diagnose", END)
graph = builder.compile()""",
                practiceExercise = "Write a 3-node linear graph (ingest -> analyze -> format_report) and unit test each node.",
                miniAssignment = "Render the graph structure to ASCII/Mermaid and verify transitions.",
                interviewQuestions = "How is LangGraph conceptually similar to Apache Airflow DAGs—and how does it differ?",
                knowledgeCheck = "What does returning {\"diagnosis\": \"OOM\"} from a node do to other state fields?",
                topics = listOf(
                    SeedTopic("StateGraph primitives", "Nodes, edges, START/END, compile()", "TOPIC"),
                    SeedTopic("Unit testing graph nodes", "Pure state-in/state-out functions", "TOPIC"),
                    SeedTopic("Build 3-node LangGraph", "Run end-to-end with sample log", "CODING")
                )
            ),
            SeedDay(
                dayNumber = 35,
                title = "Conditional Routing & Cycles",
                summary = "Route dynamically between retries, tool lookups, escalation, and final output.",
                objectives = listOf(
                    "Implement add_conditional_edges with explicit routing functions",
                    "Handle self-correction loops with strict retry counters",
                    "Route low-confidence cases cleanly to fallback/human review"
                ),
                conceptNotes = "Unlike Airflow DAGs (strictly acyclic), LangGraph supports controlled cycles—for instance, validating generated SQL and looping back to fix syntax errors up to 2 times.",
                codeLanguage = "python",
                codeSnippet = """def route_after_check(state: dict) -> str:
    if state.get("sql_valid"):
        return "execute"
    if state.get("attempts", 0) < 2:
        return "repair_sql"
    return "escalate"

# builder.add_conditional_edges("validate_sql", route_after_check)""",
                practiceExercise = "Add a conditional branch that skips metadata lookup when the log already contains the error.",
                miniAssignment = "Simulate a validation failure twice and verify the router exits cleanly to 'escalate'.",
                interviewQuestions = "How do you prevent infinite cycles in conditional LangGraph routers?",
                knowledgeCheck = "Always include an explicit retry counter in state!",
                topics = listOf(
                    SeedTopic("Conditional edge routers", "Dynamic branching on typed state", "TOPIC"),
                    SeedTopic("Safe self-repair loops", "Bounded retries and escalation branch", "TOPIC"),
                    SeedTopic("Add validation loop", "Test pass, retry-success, and max-retry exit", "CODING")
                )
            ),
            SeedDay(
                dayNumber = 36,
                title = "Human-in-the-Loop (HITL) Patterns",
                summary = "Pause graph execution cleanly before sensitive actions or incident remediation.",
                objectives = listOf(
                    "Design approval gates using interrupts/checkpoints",
                    "Resume execution cleanly after approve/reject/edit decisions",
                    "Log approver identity and timestamp for audit trails"
                ),
                conceptNotes = "Autonomous agents should diagnose and propose; humans should approve risky writes, job restarts, or schema changes until trust and eval metrics prove reliability.",
                codeLanguage = "python",
                codeSnippet = """# Pattern: propose remediation -> checkpoint pause -> human approves -> execute
def should_execute(state: AgentState) -> str:
    if state.get("approved") is True:
        return "apply_fix"
    return "save_report_only\"""",
                practiceExercise = "Add an approval gate node returning 'save_report_only' when approved=False.",
                miniAssignment = "Design a clean JSON approval payload (incident_id, proposed_action, risk_level).",
                interviewQuestions = "Why are checkpoints required to implement reliable human-in-the-loop approvals?",
                knowledgeCheck = "List 3 Data Engineering actions that should always require human approval.",
                topics = listOf(
                    SeedTopic("HITL checkpoint interrupts", "Pause, inspect state, resume/reject", "TOPIC"),
                    SeedTopic("Audit trail design", "Who approved, when, what changed", "TOPIC"),
                    SeedTopic("Implement approval gate", "Test approve vs reject branches", "CODING")
                )
            ),
            SeedDay(
                dayNumber = 37,
                title = "Week 5 Mini Project: Multi-Tool Agent",
                summary = "Ship a stateful LangGraph agent coordinating tools, routing, and human review.",
                objectives = listOf(
                    "Connect log-parser and metadata-lookup tools to a LangGraph graph",
                    "Route conditionally based on failure severity",
                    "Add trace logging for every node transition"
                ),
                conceptNotes = "Tracing node inputs, outputs, and tool arguments makes debugging non-deterministic agents straightforward—just like inspecting task logs in Spark or Airflow.",
                codeLanguage = "python",
                codeSnippet = """def trace_node(name: str, fn):
    def wrapped(state: dict) -> dict:
        print(f"[NODE ENTER] {name} | keys={list(state.keys())}")
        out = fn(state)
        print(f"[NODE EXIT]  {name} | updates={list(out.keys())}")
        return out
    return wrapped""",
                practiceExercise = "Run your agent on 3 realistic pipeline failures (OOM, SchemaMismatch, Timeout).",
                miniAssignment = "Document node graph, tool contracts, and failure handling in README.",
                interviewQuestions = "Walk through how you'd debug an agent stuck looping on the same tool call.",
                knowledgeCheck = "Verify step limits and safe error fallbacks trigger cleanly.",
                topics = listOf(
                    SeedTopic("Assemble LangGraph agent", "Wire tools, router, and HITL gate", "CODING"),
                    SeedTopic("Run 3 failure scenarios", "OOM, schema drift, API timeout", "ASSIGNMENT"),
                    SeedTopic("Week 5 completion check", "Verify traces and max-step safety", "CHECKLIST")
                )
            )
        )
    ),
    SeedWeek(
        weekNumber = 6,
        title = "MCP and Production Fundamentals",
        subtitle = "Model Context Protocol, servers/clients, Docker, FastAPI, evals & security",
        miniProjectTitle = "Database Lookup MCP Server",
        miniProjectDescription = "Build a secure read-only MCP server exposing schema inspection and parameterized lookup tools, then connect it to an agent client.",
        days = listOf(
            SeedDay(
                dayNumber = 38,
                title = "MCP Architecture: Clients, Servers & Transports",
                summary = "Understand the universal protocol connecting AI hosts to data sources and tools.",
                objectives = listOf(
                    "Explain Host, Client, and Server roles in MCP",
                    "Compare stdio (local) vs Streamable HTTP (remote) transports",
                    "Distinguish MCP Tools, Resources, and Prompts"
                ),
                conceptNotes = "MCP is like USB-C for AI tools: instead of writing custom glue code for every LLM app and database, expose one typed MCP server that any compatible agent or IDE can discover and call.",
                codeLanguage = "python",
                codeSnippet = """# MCP Primitives
# Tools     -> Executable functions with typed inputs (e.g., query_table_stats)
# Resources -> Read-only context URIs (e.g., schema://gold/orders)
# Prompts   -> Reusable parameterized templates (e.g., incident_report_prompt)""",
                practiceExercise = "Map your existing Data Engineering services to MCP Tools vs Resources.",
                miniAssignment = "Compare direct Python function calling vs exposing tools via an MCP server.",
                interviewQuestions = "When does MCP add real value over plain Python functions? Stdio vs HTTP transport?",
                knowledgeCheck = "Explain the difference between an MCP Resource and an MCP Tool.",
                topics = listOf(
                    SeedTopic("MCP core concepts", "Host, client, server, discovery handshake", "TOPIC"),
                    SeedTopic("Primitives & transports", "Tools, resources, prompts, stdio vs HTTP", "TOPIC"),
                    SeedTopic("Map DE tools to MCP", "Classify read vs action interfaces", "CHECKLIST")
                )
            ),
            SeedDay(
                dayNumber = 39,
                title = "Build Your First MCP Server",
                summary = "Expose typed, validated read-only metadata tools using FastMCP.",
                objectives = listOf(
                    "Scaffold an MCP server with typed tool signatures",
                    "Enforce parameterized SQL queries and strict row caps",
                    "Test tool discovery and invocation locally"
                ),
                conceptNotes = "Never expose a raw 'run_any_sql(query: str)' MCP tool without strict read-only permissions, AST validation, and LIMIT caps. Prefer narrow domain tools like get_table_freshness(table_name).",
                codeLanguage = "python",
                codeSnippet = """from mcp.server.fastmcp import FastMCP

mcp = FastMCP("warehouse-metadata")

@mcp.tool()
def get_job_last_run(job_name: str) -> dict:
    \"\"\"Return status, duration, and error summary for the latest run of a job.\"\"\"
    return {"job": job_name, "status": "FAILED", "duration_sec": 412, "error": "OOM on stage 4"}

if __name__ == "__main__":
    mcp.run()""",
                practiceExercise = "Add a second @mcp.tool() for listing recent pipeline failures with a limit parameter (max 20).",
                miniAssignment = "Add an @mcp.resource() returning table lineage documentation.",
                interviewQuestions = "How do clear docstrings and Pydantic/type hints affect MCP tool selection accuracy?",
                knowledgeCheck = "Verify tool errors return structured JSON instead of crashing the server.",
                topics = listOf(
                    SeedTopic("FastMCP tool creation", "Decorators, typed args, docstrings", "TOPIC"),
                    SeedTopic("Safe DB access", "Read-only creds, parameterized SQL, row cap", "TOPIC"),
                    SeedTopic("Build metadata MCP server", "2 tools + 1 schema resource", "CODING")
                )
            ),
            SeedDay(
                dayNumber = 40,
                title = "Connect Agents to MCP Tools",
                summary = "Discover remote MCP tools dynamically and wire them into LangGraph.",
                objectives = listOf(
                    "Connect an MCP client to your local server",
                    "Convert MCP tool definitions into agent-callable wrappers",
                    "Handle server disconnect and timeout errors gracefully"
                ),
                conceptNotes = "Dynamic tool discovery decouples agent releases from tool releases. Data platform teams can maintain their own MCP server while AI app teams consume it via a clean versioned contract.",
                codeLanguage = "python",
                codeSnippet = """# Conceptual MCP client discovery flow
async def discover_and_call(session, tool_name: str, args: dict):
    tools = await session.list_tools()
    names = {t.name for t in tools.tools}
    if tool_name not in names:
        raise ValueError(f"Tool {tool_name} not exposed by MCP server")
    return await session.call_tool(tool_name, arguments=args)""",
                practiceExercise = "Verify your client lists tools dynamically and executes get_job_last_run.",
                miniAssignment = "Disconnect the server and confirm the agent returns a graceful degraded message.",
                interviewQuestions = "What happens when an MCP server evolves a tool schema?",
                knowledgeCheck = "Why add timeouts around every external MCP tool call?",
                topics = listOf(
                    SeedTopic("MCP client lifecycle", "Session init, list_tools, call_tool", "TOPIC"),
                    SeedTopic("Agent integration & errors", "Timeouts, fallback messages, retries", "TOPIC"),
                    SeedTopic("Wire MCP into LangGraph", "Run end-to-end tool call test", "CODING")
                )
            ),
            SeedDay(
                dayNumber = 41,
                title = "FastAPI Integration for AI Backends",
                summary = "Wrap RAG pipelines and LangGraph agents in clean, async FastAPI endpoints.",
                objectives = listOf(
                    "Separate API router, service layer, and AI graph modules",
                    "Return typed response DTOs including latency and sources",
                    "Support clean health/readiness probes and CORS"
                ),
                conceptNotes = "Keep FastAPI routes thin: validate input, call the service layer, handle domain errors, and return clean JSON. This makes swapping LLM providers or vector stores effortless.",
                codeLanguage = "python",
                codeSnippet = """from fastapi import FastAPI
from pydantic import BaseModel

app = FastAPI()

class AskRequest(BaseModel):
    question: str
    top_k: int = 4

class AskResponse(BaseModel):
    answer: str
    sources: list[dict]
    latency_ms: int""",
                practiceExercise = "Expose /ask and /health endpoints wired to a mock or real service layer.",
                miniAssignment = "Write an integration test using FastAPI TestClient validating 200 and 422 responses.",
                interviewQuestions = "Why keep request/response models separate from internal DB/LangGraph state?",
                knowledgeCheck = "Verify invalid payloads return HTTP 422 automatically.",
                topics = listOf(
                    SeedTopic("Layered AI API architecture", "Routes -> services -> graph/RAG core", "TOPIC"),
                    SeedTopic("Response contracts & timing", "Include citations, trace_id, latency_ms", "TOPIC"),
                    SeedTopic("Build /ask FastAPI service", "Verify with TestClient", "CODING")
                )
            ),
            SeedDay(
                dayNumber = 42,
                title = "Dockerizing AI Services",
                summary = "Package Python, dependencies, and FastAPI cleanly with slim multi-stage containers.",
                objectives = listOf(
                    "Write a clean slim Dockerfile running as non-root user",
                    "Use .dockerignore to exclude .env, venv, and local data",
                    "Orchestrate FastAPI + PostgreSQL/Chroma with docker-compose"
                ),
                conceptNotes = "Never bake API keys into Docker images via COPY .env or ENV secrets. Inject them strictly at runtime via environment variables or secret managers.",
                codeLanguage = "dockerfile",
                codeSnippet = """FROM python:3.11-slim
WORKDIR /app
COPY requirements.txt .
RUN pip install --no-cache-dir -r requirements.txt
COPY src/ ./src/
RUN useradd -m appuser && chown -R appuser /app
USER appuser
EXPOSE 8000
CMD ["uvicorn", "src.main:app", "--host", "0.0.0.0", "--port", "8000"]""",
                practiceExercise = "Create a Dockerfile and .dockerignore for your FastAPI AI backend.",
                miniAssignment = "Draft a docker-compose.yml linking your API container to PostgreSQL with a healthcheck.",
                interviewQuestions = "Why copy requirements.txt before source code? Why run containers as non-root?",
                knowledgeCheck = "Confirm .env and chroma_store/ are listed in .dockerignore.",
                topics = listOf(
                    SeedTopic("Production Dockerfile hygiene", "Layer caching, slim base, non-root user", "TOPIC"),
                    SeedTopic("Compose & volumes", "App + Postgres + persistent vector volume", "TOPIC"),
                    SeedTopic("Write Dockerfile & .dockerignore", "Verify secret safety", "CODING")
                )
            ),
            SeedDay(
                dayNumber = 43,
                title = "Observability, Evals & AI Security",
                summary = "Monitor token usage, prompt injection, PII leaks, and answer quality continuously.",
                objectives = listOf(
                    "Log correlation trace_id, latency, token count, and tool calls",
                    "Redact sensitive PII/secrets before sending prompts externally",
                    "Defend against prompt injection and indirect doc injection"
                ),
                conceptNotes = "AI apps fail silently with plausible-sounding wrong answers. Pair structured tracing with automated regression evals and strict input/output guardrails.",
                codeLanguage = "python",
                codeSnippet = """import re

def redact_secrets(text: str) -> str:
    text = re.sub(r"(?i)(api[_-]?key|password|token)\\s*[=:]\\s*\\S+", r"\\1=[REDACTED]", text)
    text = re.sub(r"\\b[\\w.-]+@[\\w.-]+\\.\\w+\\b", "[EMAIL_REDACTED]", text)
    return text""",
                practiceExercise = "Add a regex secret/email redactor before sending pipeline logs to an LLM.",
                miniAssignment = "Write a 1-page threat checklist covering prompt injection, excess tool rights, and PII.",
                interviewQuestions = "What is indirect prompt injection in RAG? How do you evaluate an agent reliably?",
                knowledgeCheck = "Verify no raw API keys or passwords ever appear in logs.",
                topics = listOf(
                    SeedTopic("AI observability", "Trace IDs, latency percentiles, cost tracking", "TOPIC"),
                    SeedTopic("Security & guardrails", "PII redaction, least-privilege tools, injection", "TOPIC"),
                    SeedTopic("Implement log secret redactor", "Test with sample dirty logs", "CODING")
                )
            ),
            SeedDay(
                dayNumber = 44,
                title = "Week 6 Mini Project: DB Lookup MCP Server",
                summary = "Ship a tested, containerized read-only MCP server connected to an AI client.",
                objectives = listOf(
                    "Expose parameterized DB lookup tools over MCP",
                    "Add secret redaction, logging, and row limits",
                    "Test end-to-end tool calls from an agent client"
                ),
                conceptNotes = "This MCP server becomes a core building block of Capstone Project 2 (AI Data Engineering Copilot) in Week 8.",
                codeLanguage = "python",
                codeSnippet = """# Safe parameterized lookup pattern
def lookup_table(conn, table_name: str, allowed: set[str]) -> list[dict]:
    if table_name not in allowed:
        raise ValueError("Table not permitted")
    cur = conn.execute(
        "SELECT column_name, data_type FROM information_schema.columns WHERE table_name = ?",
        (table_name,)
    )
    return [{"column": r[0], "type": r[1]} for r in cur.fetchall()]""",
                practiceExercise = "Attempt to pass an unapproved table name and verify graceful rejection.",
                miniAssignment = "Write clear setup & tool contract documentation for reuse in Week 8.",
                interviewQuestions = "How do you safely expose enterprise warehouse metadata to an LLM agent?",
                knowledgeCheck = "Confirm all SQL queries use bound parameters.",
                topics = listOf(
                    SeedTopic("Parameterized MCP DB server", "Metadata & failure history lookup tools", "CODING"),
                    SeedTopic("Test security boundaries", "Blocked tables, row caps, secret redaction", "ASSIGNMENT"),
                    SeedTopic("Week 6 completion check", "Ready for Capstone Projects 1 & 2", "CHECKLIST")
                )
            )
        )
    )
)
