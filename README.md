# Movie/Book Recommendation System

> Java 21 Portfolio Project — by **Nikhil Kumar** | [GitHub](https://github.com/nikhil938112)

## Overview

Implements collaborative filtering (cosine similarity) and content-based filtering — the same algorithms used by Netflix and Spotify. Great differentiator for junior SWE roles.

## Tech Stack

- **Language:** Java 21, Cosine Similarity, PriorityQueue, HashMap, Streams

## Project Structure

```
16-movie-recommendation/
├── src/                  # Java source files
│   └── com/nikhil/...
├── frontend/
│   └── index.html        # Web UI (open in browser)
└── README.md
```

## How to Run

### Java Backend (CLI)
```bash
# Compile
javac -d out -sourcepath src (Get-ChildItem -Recurse src -Filter *.java).FullName

# Run
java -cp out com.nikhil.recommendation.Main
```

### Web Frontend
Simply open `frontend/index.html` in any modern browser — no server needed!

## Key Concepts Demonstrated

- Cosine Similarity algorithm for user similarity
- Collaborative filtering (user-based)
- Content-based filtering (genre-based)
- PriorityQueue for top-N recommendation sorting

---

*Part of Nikhil Kumar's Java portfolio — demonstrating Java 21 skills.*
