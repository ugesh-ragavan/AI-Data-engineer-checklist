package com.example.data.seed

import com.example.data.entity.RoadmapItemEntity
import com.example.data.entity.RoadmapTrack

/**
 * Full 60-day "DE job switch pro" roadmap imported from DE_ROADMAP_azure_fa8f6e8a.csv.
 * Every row's Practice Task and URLs/notes are encoded cleanly in [RoadmapItemEntity.resourceNote]
 * so the UI can display expandable practice tasks and clickable link chips.
 */
fun seedDeJobSwitchProRoadmap(): List<RoadmapItemEntity> = listOf(
    // 1. SQL MASTERY (DAYS 1–8)
    proItem(
        1, "SQL Mastery (Days 1–8)", 0,
        "Day 1 • SQL Basics & Filtering",
        listOf("WHERE, ORDER BY, LIMIT, DISTINCT", "All SQL functions & use cases"),
        "Task: Solve 5–10 SQL queries daily; maintain an error log and re-solve missed problems after 1 week.",
        listOf(
            "https://www.w3schools.com/sql/",
            "https://www.geeksforgeeks.org/sql/sql-tutorial/",
            "https://leetcode.com/problems/recyclable-and-low-fat-products/",
            "https://leetcode.com/problems/find-customer-referee/",
            "https://leetcode.com/problems/big-countries/",
            "https://leetcode.com/problems/article-views-i/",
            "https://leetcode.com/problems/invalid-tweets/",
            "https://leetcode.com/problems/not-boring-movies/",
            "https://leetcode.com/problems/customer-placing-the-largest-number-of-orders/",
            "https://leetcode.com/problems/customers-who-never-order/",
            "https://leetcode.com/problems/classes-more-than-5-students/",
            "https://leetcode.com/problems/average-selling-price/"
        )
    ),
    proItem(
        1, "SQL Mastery (Days 1–8)", 1,
        "Day 2 • SQL Aggregation",
        listOf("COUNT, SUM, AVG, MIN, MAX", "LAG, LEAD"),
        "Task: Aggregation practice queries.",
        listOf(
            "https://leetcode.com/problems/average-time-of-process-per-machine/",
            "https://leetcode.com/problems/confirmation-rate/",
            "https://leetcode.com/problems/queries-quality-and-percentage/",
            "https://leetcode.com/problems/percentage-of-users-attended-a-contest/",
            "https://leetcode.com/problems/monthly-transactions-i/"
        )
    ),
    proItem(
        1, "SQL Mastery (Days 1–8)", 2,
        "Day 3 • GROUP BY",
        listOf("GROUP BY, HAVING"),
        "Task: Solve grouped queries.",
        listOf(
            "https://leetcode.com/problems/managers-with-at-least-5-direct-reports/",
            "https://leetcode.com/problems/product-sales-analysis-iii/",
            "https://leetcode.com/problems/immediate-food-delivery-ii/",
            "https://leetcode.com/problems/game-play-analysis-iv/",
            "https://leetcode.com/problems/monthly-transactions-i/"
        )
    ),
    proItem(
        1, "SQL Mastery (Days 1–8)", 3,
        "Day 4 • Joins",
        listOf("INNER JOIN, LEFT JOIN", "RIGHT JOIN, FULL JOIN"),
        "Task: Join practice.",
        listOf(
            "https://leetcode.com/problems/combine-two-tables/",
            "https://leetcode.com/problems/replace-employee-id-with-the-unique-identifier/",
            "https://leetcode.com/problems/product-sales-analysis-i/",
            "https://leetcode.com/problems/customer-who-visited-but-did-not-make-any-transactions/",
            "https://leetcode.com/problems/rising-temperature/",
            "https://leetcode.com/problems/employees-earning-more-than-their-managers/",
            "https://leetcode.com/problems/sales-person/",
            "https://leetcode.com/problems/actors-and-directors-who-cooperated-at-least-three-times/",
            "https://leetcode.com/problems/tree-node/",
            "https://leetcode.com/problems/exchange-seats/",
            "https://leetcode.com/problems/duplicate-emails/",
            "https://leetcode.com/problems/friend-requests-i-overall-acceptance-rate/",
            "https://leetcode.com/problems/consecutive-numbers/",
            "https://leetcode.com/problems/human-traffic-of-stadium/"
        )
    ),
    proItem(
        1, "SQL Mastery (Days 1–8)", 4,
        "Day 5 • Self Joins",
        listOf("Self joins & aliases"),
        "Task: Employee hierarchy queries.",
        listOf(
            "https://leetcode.com/problems/duplicate-emails/",
            "https://leetcode.com/problems/employees-earning-more-than-their-managers/",
            "https://leetcode.com/problems/friend-requests-i-overall-acceptance-rate/",
            "https://leetcode.com/problems/consecutive-numbers/",
            "https://leetcode.com/problems/human-traffic-of-stadium/"
        )
    ),
    proItem(
        1, "SQL Mastery (Days 1–8)", 5,
        "Day 6 • Subqueries",
        listOf("Nested queries"),
        "Task: Solve subquery problems.",
        listOf(
            "https://leetcode.com/problems/customers-who-never-order/",
            "https://leetcode.com/problems/second-highest-salary/",
            "https://leetcode.com/problems/nth-highest-salary/",
            "https://leetcode.com/problems/department-highest-salary/",
            "https://leetcode.com/problems/product-price-at-a-given-date/"
        )
    ),
    proItem(
        1, "SQL Mastery (Days 1–8)", 6,
        "Day 7 • CTEs",
        listOf("Common Table Expressions", "Recursive & normal CTEs"),
        "Task: Recursive CTE and Date Table creation is a must.",
        listOf(
            "https://leetcode.com/problems/rank-scores/",
            "https://leetcode.com/problems/department-top-three-salaries/",
            "https://leetcode.com/problems/last-person-to-fit-in-the-bus/",
            "https://leetcode.com/problems/count-salary-categories/",
            "https://leetcode.com/problems/employees-whose-manager-left-the-company/"
        )
    ),
    proItem(
        1, "SQL Mastery (Days 1–8)", 7,
        "Day 8 • Window Functions",
        listOf("ROW_NUMBER, RANK, DENSE_RANK"),
        "Task: Ranking problems.",
        listOf(
            "https://leetcode.com/problems/rank-scores/",
            "https://leetcode.com/problems/department-top-three-salaries/",
            "https://leetcode.com/problems/human-traffic-of-stadium/",
            "https://leetcode.com/problems/exchange-seats/",
            "https://leetcode.com/problems/consecutive-numbers/"
        )
    ),
    proItem(
        1, "SQL Mastery (Days 1–8)", 8,
        "Bonus • Production-level SQL concepts",
        listOf("Execution plans: EXPLAIN & EXPLAIN ANALYZE", "Indexing strategies", "Join optimization", "Transaction controls"),
        "Task: Understand first, then grill yourself with follow-up interview questions.",
        listOf("https://builtin.com/data-science/advanced-sql")
    ),

    // 2. PYTHON & APIs (DAYS 9–18)
    proItem(
        2, "Python & APIs (Days 9–18)", 0,
        "Day 9 • Python Basics",
        listOf(
            "Variables & data types (int, float, str, bool, list, tuple, dict, set)",
            "Type conversion, I/O & operators (arithmetic, comparison, logical, membership)",
            "String basics, slicing & methods (split, join, replace, strip, lower, upper)",
            "Type checking: type(), isinstance()"
        ),
        "Task: Build calculator, reverse string, count vowels, palindrome checker, number guessing game.",
        listOf(
            "https://www.geeksforgeeks.org/data-science/data-science-with-python-tutorial/",
            "https://leetcode.com/problems/two-sum/",
            "https://leetcode.com/problems/palindrome-number/",
            "https://leetcode.com/problems/fizz-buzz/",
            "https://leetcode.com/problems/richest-customer-wealth/",
            "https://leetcode.com/problems/remove-element/"
        )
    ),
    proItem(
        2, "Python & APIs (Days 9–18)", 1,
        "Day 10 • Python Loops & Conditions",
        listOf("if-else, nested if, for & while loops", "break, continue, pass, ternary operator", "range(), enumerate(), zip(), list comprehension basics", "Nested loops & pattern printing"),
        "Task: Star patterns, multiplication table, prime checker, Armstrong number, Fibonacci series.",
        listOf(
            "https://leetcode.com/problems/contains-duplicate/",
            "https://leetcode.com/problems/valid-anagram/",
            "https://leetcode.com/problems/running-sum-of-1d-array/",
            "https://leetcode.com/problems/find-numbers-with-even-number-of-digits/",
            "https://leetcode.com/problems/maximum-number-of-words-found-in-sentences/",
            "https://youtu.be/ZvU7lupoXQE?si=FyVk53vD4oWeNuKB"
        )
    ),
    proItem(
        2, "Python & APIs (Days 9–18)", 2,
        "Day 11 • Functions & Modules",
        listOf("Parameters, return, positional/keyword/default args", "*args, **kwargs, lambda & recursion basics", "Scope (local/global) & importing modules", "Built-in modules: math, os, datetime, random"),
        "Task: Calculator using functions, recursive factorial, recursive Fibonacci, custom utility module.",
        listOf(
            "https://leetcode.com/problems/shuffle-the-array/",
            "https://leetcode.com/problems/concatenation-of-array/",
            "https://leetcode.com/problems/build-array-from-permutation/",
            "https://leetcode.com/problems/number-of-good-pairs/",
            "https://leetcode.com/problems/final-value-of-variable-after-performing-operations/"
        )
    ),
    proItem(
        2, "Python & APIs (Days 9–18)", 3,
        "Day 12 • Data Structures & Algorithms",
        listOf("Lists, tuples, dicts, sets & comprehensions", "Nested lists, set operations & sorting", "Counter, defaultdict, deque", "Stack using List & Queue using deque"),
        "Task: Frequency counter, remove duplicates, top occurring elements, stack & queue, student management system.",
        listOf(
            "https://leetcode.com/problems/contains-duplicate/",
            "https://leetcode.com/problems/intersection-of-two-arrays/",
            "https://leetcode.com/problems/majority-element/",
            "https://leetcode.com/problems/top-k-frequent-elements/",
            "https://leetcode.com/problems/group-anagrams/"
        )
    ),
    proItem(
        2, "Python & APIs (Days 9–18)", 4,
        "Day 13 • File Handling & String Manipulation",
        listOf("File modes (r, w, a, r+), open/read/readline/readlines/write/append", "with statement & try-except-finally", "CSV basics, working with logs & os paths"),
        "Task: Read CSV, count words in text file, build log parser, write report, create CSV writer.",
        listOf(
            "https://leetcode.com/problems/valid-parentheses/",
            "https://leetcode.com/problems/reverse-string/",
            "https://leetcode.com/problems/length-of-last-word/",
            "https://leetcode.com/problems/first-unique-character-in-a-string/",
            "https://leetcode.com/problems/excel-sheet-column-number/"
        )
    ),
    proItem(
        2, "Python & APIs (Days 9–18)", 5,
        "Day 14 • JSON Parsing",
        listOf("json.load(), loads(), dump(), dumps()", "Nested JSON traversal & extracting attributes", "API responses, JSON <-> dict conversion"),
        "Task: Parse employee JSON, API response parser, JSON to CSV converter, nested JSON extractor.",
        listOf(
            "https://leetcode.com/problems/roman-to-integer/",
            "https://leetcode.com/problems/valid-palindrome/",
            "https://leetcode.com/problems/isomorphic-strings/",
            "https://leetcode.com/problems/word-pattern/",
            "https://leetcode.com/problems/ransom-note/",
            "https://leetcode.com/problems/group-anagrams/",
            "https://leetcode.com/problems/top-k-frequent-elements/"
        )
    ),
    proItem(
        2, "Python & APIs (Days 9–18)", 6,
        "Day 15 • Regex Basics",
        listOf("Character classes, quantifiers (*, +, ?), anchors (^, $)", "Capturing groups, lookahead/lookbehind", "re module: search, match, findall, sub"),
        "Task: Extract emails, phone numbers, URLs, and parse logs.",
        listOf(
            "https://regexone.com/",
            "https://leetcode.com/problems/valid-palindrome/",
            "https://leetcode.com/problems/detect-capital/",
            "https://leetcode.com/problems/valid-word-abbreviation/",
            "https://www.youtube.com/watch?v=sHw5hLYFaIw"
        )
    ),
    proItem(
        2, "Python & APIs (Days 9–18)", 7,
        "Day 16 • APIs",
        listOf("REST APIs & HTTP methods (GET, POST, PUT, DELETE)", "Status codes, headers & authentication", "requests library & JSON responses"),
        "Task: Consume public Weather API, GitHub API, and REST Countries API.",
        listOf(
            "https://requests.readthedocs.io/en/latest/",
            "https://leetcode.com/problems/design-hashmap/",
            "https://leetcode.com/problems/logger-rate-limiter/"
        )
    ),
    proItem(
        2, "Python & APIs (Days 9–18)", 8,
        "★ BUILD: Day 18 • Mini Project (JSON → CSV Converter)",
        listOf("JSON parsing, CSV writing & file handling", "Exception handling, modular coding & Git basics"),
        "Task: Build JSON → CSV converter and upload to GitHub.",
        listOf("https://www.youtube.com/watch?v=mKSWAlvXSmw")
    ),

    // 3. DATA MODELLING, ETL & PIPELINES (DAYS 19–23)
    proItem(
        3, "Data Modelling & Pipelines (Days 19–23)", 0,
        "Day 19 • Data Modelling",
        listOf("PostgreSQL: CREATE TABLE, constraints, indexes, EXPLAIN", "Transactions, views & stored procedures", "Normalization (1NF, 2NF, 3NF) & ER diagrams", "Primary/foreign keys, 1:N & M:N relationships"),
        "Task: Master data modelling and data warehousing concepts.",
        listOf("https://www.youtube.com/watch?v=K7C1sWKQU-o&t=8s")
    ),
    proItem(
        3, "Data Modelling & Pipelines (Days 19–23)", 1,
        "Day 19 • ETL Concepts",
        listOf("ETL vs ELT & source systems", "Ingestion, transformation, validation & loading", "CDC concepts & Batch ETL"),
        "Task: Draw ETL architecture and explain each stage.",
        listOf(
            "https://www.ibm.com/topics/etl",
            "https://www.integrate.io/blog/etl-vs-elt/"
        )
    ),
    proItem(
        3, "Data Modelling & Pipelines (Days 19–23)", 2,
        "Day 20 • Data Pipelines",
        listOf(
            "Batch vs streaming, full vs incremental load, idempotency, backfills",
            "Orchestration, DAG concepts, monitoring & scheduling",
            "Apache Airflow: DAGs, tasks, operators, XComs, retries, sensors, connections",
            "dbt: models, sources, refs, tests, seeds, snapshots, materializations, Jinja",
            "Data Quality: null checks, schema validation, row counts, freshness, Great Expectations"
        ),
        "Task: Design pipeline from API → CSV → Database.",
        listOf(
            "https://airflow.apache.org/docs/",
            "https://learn.microsoft.com/en-us/azure/data-factory/",
            "https://youtu.be/Y_vQyMljDsE?si=3LGRgPqwRUfylU8f"
        )
    ),
    proItem(
        3, "Data Modelling & Pipelines (Days 19–23)", 3,
        "Day 21 • Data Warehousing",
        listOf("OLTP vs OLAP", "Facts, dimensions & surrogate keys", "Slowly Changing Dimensions (SCD) & data marts"),
        "Task: Design warehouse for an e-commerce company.",
        listOf(
            "https://www.snowflake.com/guides/data-warehouse/",
            "https://leetcode.com/problems/customers-who-never-order/",
            "https://youtu.be/HKcEyHF1U00?si=PP9fyR7PAHSuaL6h"
        )
    ),
    proItem(
        3, "Data Modelling & Pipelines (Days 19–23)", 4,
        "Day 22 • Schema Design",
        listOf("Star Schema vs Snowflake Schema", "Fact tables, dimension tables & grain definition", "Surrogate keys"),
        "Task: Create a sales warehouse schema diagram.",
        listOf(
            "https://www.geeksforgeeks.org/star-schema/",
            "https://www.geeksforgeeks.org/snowflake-schema/"
        )
    ),
    proItem(
        3, "Data Modelling & Pipelines (Days 19–23)", 5,
        "Day 23 • SQL Revision",
        listOf("Joins, subqueries, CTEs & window functions", "Ranking functions, aggregates & CASE statements"),
        "Task: Solve 10 SQL interview problems.",
        listOf(
            "https://leetcode.com/problemset/database/",
            "https://leetcode.com/problems/department-highest-salary/",
            "https://leetcode.com/problems/rank-scores/",
            "https://leetcode.com/problems/consecutive-numbers/"
        )
    ),

    // 4. PYSPARK & OPTIMIZATION (DAYS 24–33)
    proItem(
        4, "PySpark & Optimization (Days 24–33)", 0,
        "Day 24 • PySpark Introduction",
        listOf("Spark architecture: Driver, Executor, Cluster Manager", "SparkSession & RDD vs DataFrame"),
        "Task: Install PySpark and create your first DataFrame.",
        listOf(
            "https://spark.apache.org/docs/latest/api/python/",
            "https://spark.apache.org/docs/latest/quick-start.html"
        )
    ),
    proItem(
        4, "PySpark & Optimization (Days 24–33)", 1,
        "Day 25 • DataFrames",
        listOf("Create DataFrame & read CSV/JSON", "Schema inference, show(), printSchema()", "select(), describe()"),
        "Task: Read employee CSV and perform analysis.",
        listOf("https://spark.apache.org/docs/latest/sql-programming-guide.html")
    ),
    proItem(
        4, "PySpark & Optimization (Days 24–33)", 2,
        "Day 26 • Transformations",
        listOf("select(), filter(), where(), withColumn()", "alias(), drop(), distinct(), union(), join()"),
        "Task: Apply transformations on sample sales data.",
        listOf("Spark Docs + Kaggle datasets")
    ),
    proItem(
        4, "PySpark & Optimization (Days 24–33)", 3,
        "Day 27 • Actions",
        listOf("collect(), count(), show(), take()", "first(), foreach(), reduce()"),
        "Task: Compare lazy evaluation and execution.",
        listOf("Spark Documentation")
    ),
    proItem(
        4, "PySpark & Optimization (Days 24–33)", 4,
        "Day 28 • Spark SQL",
        listOf("createOrReplaceTempView() & SQL queries", "Aggregations, joins & window functions"),
        "Task: Query DataFrames using SQL syntax.",
        listOf("https://spark.apache.org/docs/latest/sql-programming-guide.html")
    ),
    proItem(
        4, "PySpark & Optimization (Days 24–33)", 5,
        "Day 29 • File Handling in Spark",
        listOf("Read/write CSV, JSON, Parquet & ORC", "Schema management & partitioned files"),
        "Task: Convert CSV → Parquet.",
        listOf("https://spark.apache.org/docs/latest/sql-data-sources.html")
    ),
    proItem(
        4, "PySpark & Optimization (Days 24–33)", 6,
        "Day 30 • Partitioning",
        listOf("repartition() vs coalesce()", "Partition pruning, skew handling & strategy"),
        "Task: Optimize large dataset partitioning.",
        listOf(
            "Spark Performance Docs",
            "https://youtu.be/CY_WaxCxJco?si=O88Fli_-cfEVxtBt"
        )
    ),
    proItem(
        4, "PySpark & Optimization (Days 24–33)", 7,
        "Day 31 • Performance Optimization",
        listOf("cache(), persist() & broadcast join", "Predicate pushdown, Catalyst Optimizer & shuffles"),
        "Task: Tune a slow Spark job.",
        listOf("https://www.youtube.com/watch?v=KnUXztKueMU&list=PLWAuYt0wgRcLCtWzUxNg4BjnYlCZNEVth")
    ),
    proItem(
        4, "PySpark & Optimization (Days 24–33)", 8,
        "★ BUILD: Day 32 • Mini ETL Project (CSV → Parquet)",
        listOf("Read source files, transformations & cleansing", "Loading target file"),
        "Task: Build CSV → Parquet ETL Pipeline.",
        listOf("GitHub Project")
    ),
    proItem(
        4, "PySpark & Optimization (Days 24–33)", 9,
        "Day 33 • PySpark Revision",
        listOf("Spark architecture, DataFrames, transformations, actions", "Spark SQL & performance optimization"),
        "Task: Practice PySpark interview questions.",
        listOf("Spark Exercises + Mock Interviews")
    ),

    // 5. CLOUD, AZURE & DATABRICKS (DAYS 34–38)
    proItem(
        5, "Cloud, Azure & Databricks (Days 34–38)", 0,
        "Day 34 • Cloud Basics",
        listOf("IaaS, PaaS, SaaS", "Regions & Availability Zones", "Storage & Compute"),
        "Task: Compare AWS and Azure services.",
        listOf("AWS & Azure documentation")
    ),
    proItem(
        5, "Cloud, Azure & Databricks (Days 34–38)", 1,
        "Day 35 • AWS Track",
        listOf("S3, IAM, EC2, Glue, Athena", "Redshift basics & security concepts"),
        "Task: Create S3 bucket and upload files.",
        listOf(
            "https://aws.amazon.com/getting-started/",
            "https://docs.aws.amazon.com/glue/",
            "https://youtu.be/Ae3xyW2Ef0c?si=cfxnlj6swnHpBTu-",
            "https://youtu.be/X8Fin2zMKK4?si=8U16G13TZwidhv-p",
            "https://www.youtube.com/watch?v=QPcvAM1OAlQ&list=PLOlK8ytA0MgjYGVrz0hS4w3UPQ1-VV2uX"
        )
    ),
    proItem(
        5, "Cloud, Azure & Databricks (Days 34–38)", 2,
        "Day 36 • Azure Track",
        listOf("ADLS Gen2, Azure Data Factory & Azure SQL", "Synapse basics & Managed Identity"),
        "Task: Create Storage Account and upload data.",
        listOf(
            "https://learn.microsoft.com/en-us/azure/",
            "https://learn.microsoft.com/en-us/azure/data-factory/",
            "https://youtu.be/bSx3DbJNQk4?si=dhS0kN0iupX6nW1q",
            "https://www.youtube.com/watch?v=MD2ZwGtKE5M&list=PLOlK8ytA0MggTm3pkGSfupleGB1cgcuZt"
        )
    ),
    proItem(
        5, "Cloud, Azure & Databricks (Days 34–38)", 3,
        "Databricks",
        listOf("Workspace, Clusters, Notebooks, DBFS & Jobs", "Delta Lake basics, Unity Catalog & Time Travel"),
        "Task: Run notebooks and create a Delta table.",
        listOf(
            "https://community.databricks.com/",
            "https://docs.databricks.com/",
            "https://youtu.be/7pee6_Sq3VY?si=BFQ6wAcEcoFviRcc"
        )
    ),
    proItem(
        5, "Cloud, Azure & Databricks (Days 34–38)", 4,
        "Microsoft Fabric",
        listOf("Azure platform — unified analytics solution"),
        "",
        listOf(
            "https://youtu.be/a7UZ9WKj9yo?si=n4Y16zdh9rKKnI_S",
            "https://youtu.be/jTDSP7KBavI?si=IDQNM0pFVUy_AlNl"
        )
    ),
    proItem(
        5, "Cloud, Azure & Databricks (Days 34–38)", 5,
        "Day 37 • Cloud Integration",
        listOf("Spark with ADLS/S3", "Secrets management, mount points & cloud access"),
        "Task: Read cloud files using Spark.",
        listOf("Azure + AWS Spark integration tutorials")
    ),
    proItem(
        5, "Cloud, Azure & Databricks (Days 34–38)", 6,
        "Day 38 • YouTube Learning Channels (Azure/AWS)",
        listOf(
            "Ansh Lamba (Azure, Databricks, ADF)",
            "Darshil Parmar (end-to-end projects)",
            "Data with Marc (Airflow, Spark, Docker)",
            "CodeBasics (SQL, data warehousing)",
            "TechTFQ (SQL interviews)",
            "Seattle Data Guy (career + architecture)",
            "Krish Naik (Python & DE concepts)",
            "Learn By Doing It (interview-focused)"
        ),
        "Task: Clean raw dataset and prepare staging layer (Medallion Architecture).",
        listOf("These channels alone are enough to build 3–5 strong DE projects and prep for SQL, Python, Spark, Azure & ETL interviews.")
    ),

    // 6. PROJECTS & PORTFOLIO (DAYS 39–51)
    proItem(
        6, "Projects & Portfolio (Days 39–51)", 0,
        "Day 39 • Project Work (DB & Upserts)",
        listOf("Database loading & incremental loads", "Upsert logic & data validation"),
        "Task: Load transformed data into PostgreSQL/MySQL.",
        listOf("Darshil Parmar YouTube • Search: \"Spotify ETL Pipeline\" • GitHub projects")
    ),
    proItem(
        6, "Projects & Portfolio (Days 39–51)", 1,
        "Day 40 • Project Work (Scheduling)",
        listOf("Scheduling basics, Cron jobs & Airflow DAGs", "Retries & monitoring"),
        "Task: Automate ETL using a scheduler.",
        listOf("https://youtu.be/0GTZ-12hYtU?si=GvQFbB9E90GIbCIK")
    ),
    proItem(
        6, "Projects & Portfolio (Days 39–51)", 2,
        "Day 42 • Project Completion",
        listOf("Documentation, architecture diagram & README creation"),
        "Task: Publish project to GitHub.",
        listOf("Draw.io Diagram Tool • GitHub Docs")
    ),
    proItem(
        6, "Projects & Portfolio (Days 39–51)", 3,
        "★ BUILD: Day 43 • Project 2 Start (PySpark ETL)",
        listOf("PySpark pipeline design, SparkSession & ETL architecture"),
        "Task: Create Spark ETL project structure.",
        listOf("https://youtu.be/94w6hPk7nkM?si=VX6p6lT13hTRF9Ai")
    ),
    proItem(
        6, "Projects & Portfolio (Days 39–51)", 4,
        "Day 44 • Cloud Storage Integration",
        listOf("ADLS Gen2, S3, Blob Storage & authentication"),
        "Task: Integrate Spark with S3/ADLS.",
        listOf("AWS Getting Started • Azure Learn Data Factory")
    ),
    proItem(
        6, "Projects & Portfolio (Days 39–51)", 5,
        "Day 45 • Pipeline Optimization",
        listOf("repartition, coalesce, cache, persist & broadcast join"),
        "Task: Optimize Spark pipeline performance.",
        listOf("https://youtu.be/94w6hPk7nkM?si=VX6p6lT13hTRF9Ai")
    ),
    proItem(
        6, "Projects & Portfolio (Days 39–51)", 6,
        "Day 46 • Dashboard Basics",
        listOf("Power BI basics, KPI design & data modeling"),
        "Task: Create dashboard for ETL output.",
        listOf("Microsoft Power BI Learning")
    ),
    proItem(
        6, "Projects & Portfolio (Days 39–51)", 7,
        "Day 47 • Finalize Projects",
        listOf("Documentation, screenshots & architecture diagrams"),
        "Task: Upload all projects to GitHub.",
        listOf("GitHub Portfolio Guide")
    ),
    proItem(
        6, "Projects & Portfolio (Days 39–51)", 8,
        "Day 48 • Resume Building",
        listOf("ATS resume structure, keywords, metrics & projects"),
        "Task: Update resume with projects.",
        listOf("Overleaf Resume Templates • Canva Resume Templates")
    ),
    proItem(
        6, "Projects & Portfolio (Days 39–51)", 9,
        "Day 49 • LinkedIn Optimization",
        listOf("Headline, About, Featured section & skills"),
        "Task: Update LinkedIn profile.",
        listOf("https://youtu.be/xS2gks_c6G8?si=mQxnSdzxXNMI8Pjl")
    ),
    proItem(
        6, "Projects & Portfolio (Days 39–51)", 10,
        "Day 50 • GitHub, Linux/CLI & Git Cleanup",
        listOf(
            "Repository structure, README & folder standards",
            "Linux/CLI: cd, ls, grep, cat, pipe, chmod, cron, ssh",
            "Git: init, add, commit, push, pull, branch, merge, .gitignore"
        ),
        "Task: Organize repositories cleanly.",
        listOf("GitHub Docs")
    ),
    proItem(
        6, "Projects & Portfolio (Days 39–51)", 11,
        "Day 51 • Networking",
        listOf("Recruiter outreach, referrals & community participation"),
        "Task: Connect with recruiters.",
        listOf("LinkedIn • Reddit Data Engineering Community")
    ),

    // 7. INTERVIEWS, CERTS & AI DE (DAYS 52–60)
    proItem(
        7, "Interviews, Certs & AI DE (Days 52–60)", 0,
        "Day 52 • SQL Interview Prep",
        listOf("Window functions, CTEs & ranking functions"),
        "Task: Solve SQL interview questions.",
        listOf(
            "LeetCode Database Problems • StrataScratch",
            "https://www.geeksforgeeks.org/data-engineering/data-engineer-interview-questions/",
            "https://www.geeksforgeeks.org/sql/sql-interview-questions/"
        )
    ),
    proItem(
        7, "Interviews, Certs & AI DE (Days 52–60)", 1,
        "Day 53 • Python Interview Prep",
        listOf("Parsing, dictionaries, sets, file handling & APIs"),
        "Task: Solve Python coding questions.",
        listOf(
            "LeetCode Hash Table Problems • NeetCode Roadmap",
            "https://www.geeksforgeeks.org/python/python-interview-questions/"
        )
    ),
    proItem(
        7, "Interviews, Certs & AI DE (Days 52–60)", 2,
        "Data Modelling & Warehousing Interview Prep",
        listOf("Schema design, architecture & system design"),
        "Task: Study interview-focused questions.",
        listOf(
            "https://www.ambitionbox.com/skills/data-modeling-interview-questions",
            "https://www.datacamp.com/blog/data-warehouse-interview-questions",
            "https://www.geeksforgeeks.org/gate/database-design-modeling-interview-questions/"
        )
    ),
    proItem(
        7, "Interviews, Certs & AI DE (Days 52–60)", 3,
        "Day 54 • PySpark Interview Revision",
        listOf("DataFrames, joins, window functions & optimization"),
        "Task: Revise Spark concepts.",
        listOf(
            "Apache Spark Documentation",
            "https://www.geeksforgeeks.org/python/python-interview-questions/"
        )
    ),
    proItem(
        7, "Interviews, Certs & AI DE (Days 52–60)", 4,
        "Day 55 • Mock Interviews",
        listOf("SQL, Python, Spark & project explanation"),
        "Task: Conduct mock interviews.",
        listOf("Pramp • Interviewing.io")
    ),
    proItem(
        7, "Interviews, Certs & AI DE (Days 52–60)", 5,
        "Day 56 • Job Applications",
        listOf("ATS keywords & resume customization"),
        "Task: Apply to 10–15 jobs daily.",
        listOf("LinkedIn Jobs • Naukri • Indeed Jobs")
    ),
    proItem(
        7, "Interviews, Certs & AI DE (Days 52–60)", 6,
        "Day 58 • AWS Certification (Entry)",
        listOf("Entry-level AWS certification"),
        "Task: Complete entry-level AWS certification prep.",
        listOf("https://www.youtube.com/watch?v=NhDYbskXRgc")
    ),
    proItem(
        7, "Interviews, Certs & AI DE (Days 52–60)", 7,
        "Day 59 • DE Certification (Advanced)",
        listOf("Data Engineering aligned advanced certification"),
        "Task: Practice question bank & review weak areas.",
        listOf(
            "https://www.youtube.com/watch?v=nHxsm6j1AvU&list=PLVhESdqFWd1mGx9BfdZQxDyYORtAiRHjG",
            "https://www.youtube.com/watch?v=6G0bLDIcO7Y"
        )
    ),
    proItem(
        7, "Interviews, Certs & AI DE (Days 52–60)", 8,
        "Day 60 • AI Data Engineer",
        listOf("RAG & vector databases", "LLMs, LangGraph & Agentic AI"),
        "Task: Study this to stay future-proof with AI.",
        listOf(
            "https://www.youtube.com/watch?v=rV3HJ4LEZ7k",
            "https://www.youtube.com/watch?v=kHq77-I1ZjE"
        )
    )
)

private fun proItem(
    sectionNumber: Int,
    sectionTitle: String,
    sortOrder: Int,
    title: String,
    subtopics: List<String>,
    practiceTask: String,
    resources: List<String>
): RoadmapItemEntity {
    val lines = buildList {
        if (practiceTask.isNotBlank()) add(practiceTask.trim())
        resources.forEach { r ->
            val clean = r.trim()
            if (clean.isNotEmpty()) add(clean)
        }
    }
    return RoadmapItemEntity(
        trackKey = RoadmapTrack.DE_JOB_SWITCH_PRO.key,
        sectionNumber = sectionNumber,
        sectionTitle = sectionTitle,
        title = title,
        subtopicsText = subtopics.joinToString("\n"),
        resourceNote = lines.joinToString("\n"),
        isCompleted = false,
        sortOrder = sortOrder
    )
}
