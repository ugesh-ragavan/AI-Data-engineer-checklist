package com.example.data.seed

import com.example.data.entity.CertificationEntity
import com.example.data.entity.CertificationTrack

fun seedCertifications(): List<CertificationEntity> =
    aiCertificates() + dataCertificates()

private fun aiCert(
    providerAndCourse: String,
    credentialAndCost: String,
    timeNeeded: String,
    bestFor: String,
    sortOrder: Int
) = CertificationEntity(
    trackKey = CertificationTrack.AI.key,
    providerAndCourse = providerAndCourse,
    credentialAndCost = credentialAndCost,
    timeNeeded = timeNeeded,
    bestFor = bestFor,
    isCompleted = false,
    sortOrder = sortOrder
)

private fun dataCert(
    providerAndCourse: String,
    credentialAndCost: String,
    timeNeeded: String,
    bestFor: String,
    sortOrder: Int
) = CertificationEntity(
    trackKey = CertificationTrack.DATA.key,
    providerAndCourse = providerAndCourse,
    credentialAndCost = credentialAndCost,
    timeNeeded = timeNeeded,
    bestFor = bestFor,
    isCompleted = false,
    sortOrder = sortOrder
)

private fun aiCertificates(): List<CertificationEntity> = listOf(
    aiCert(
        "Anthropic Academy (Building with the Claude API, Claude Code in Action, Model Context Protocol / MCP)",
        "Free • Official completion certificate (Skilljar)",
        "1–4 hrs each",
        "AI App Developers, Prompt & Agent Engineers",
        0
    ),
    aiCert(
        "Hugging Face (AI Agents Course)",
        "Free • Two-tier verified certificate",
        "5–8 hrs",
        "Agentic AI / Python AI Engineers",
        1
    ),
    aiCert(
        "Google Cloud Skills Boost (Intro to Generative AI, Intro to LLMs, Responsible AI)",
        "Free • Official Google Cloud Skill Badges",
        "~2–3 hrs total",
        "Cloud Developers, Data Analysts, AI Product Roles",
        2
    ),
    aiCert(
        "AWS Educate / Skill Builder (GenAI Foundations / Intro)",
        "Free • AWS Credly Badge (prep for paid AIF-C01 exam is also free)",
        "2–20 hrs",
        "Cloud & Solutions Architects",
        3
    ),
    aiCert(
        "IBM SkillsBuild (AI Fundamentals & Agentic AI)",
        "Free • Verifiable Credly digital badge",
        "3–10 hrs",
        "Enterprise IT, Software Engineers, Analysts",
        4
    ),
    aiCert(
        "Microsoft Learn (AI-900/AI-901 prep & AI Concepts for Developers)",
        "Free • Learning path trophy/badge (proctored exam is paid)",
        "8–12 hrs",
        "Azure AI / .NET / Enterprise Dev roles",
        5
    ),
    aiCert(
        "NVIDIA DLI (Selected GenAI & RAG courses)",
        "Free for selected courses (or via .edu academic program; exam is paid)",
        "2–8 hrs",
        "Deep Learning, RAG & LLM Engineers",
        6
    ),
    aiCert(
        "Harvard CS50's Intro to AI with Python",
        "Free • Free CS50 certificate upon completing projects",
        "60–100 hrs",
        "Core AI/ML Engineering (high recruiter respect)",
        7
    )
)

private fun dataCertificates(): List<CertificationEntity> = listOf(
    dataCert(
        "DataTalks.Club (Data Engineering Zoomcamp)",
        "Free • Certificate upon completing homework & capstone project (2027 cohort starts Jan 18, 2027; self-paced anytime)",
        "~12 weeks",
        "Strongest free portfolio builders (Python, SQL, DuckDB, dbt Core, Docker, Iceberg, Parquet, optional Spark/Kafka/Terraform)",
        0
    ),
    dataCert(
        "Databricks (Databricks Fundamentals)",
        "Free • Shareable Lakehouse digital badge (on-demand training)",
        "~2–4 hrs",
        "Lakehouse, Spark & modern Data Platform roles (paid Associate/Pro exams build on this)",
        1
    ),
    dataCert(
        "Microsoft Learn (Fabric Data Engineer & DP-900 Azure Data Fundamentals paths)",
        "Free • Learning path trophies & badges (proctored exam is paid)",
        "Self-paced",
        "Azure Data Engineers & Microsoft Fabric roles",
        2
    ),
    dataCert(
        "Kaggle (SQL with Google BigQuery & Python)",
        "Free • Official Kaggle certificates",
        "~5–10 hrs",
        "Hands-on SQL & BigQuery foundations",
        3
    ),
    dataCert(
        "IBM (SQL & Relational Databases / Python for Data Science)",
        "Free • IBM digital badges",
        "~3–6 hrs each",
        "Entry-level SQL, Python & ETL foundations",
        4
    ),
    dataCert(
        "DataExpert.io (Free Data Engineering Boot Camp)",
        "Free • Open bootcamp curriculum (by Zach Wilson)",
        "Self-paced",
        "Intermediate pipeline & distributed systems prep",
        5
    ),
    dataCert(
        "Great Learning (Data Engineering)",
        "Free • Completion certificate",
        "~3 hrs",
        "Quick beginner overview (ETL/ELT, schemas, Airflow, Spark concepts)",
        6
    )
)
