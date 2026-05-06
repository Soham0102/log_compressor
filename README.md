# 🗜️ Hybrid Log Compressor

A high-performance, lossless log compression system that combines multiple string algorithms into an adaptive engine. Includes a full-featured **web UI** and a **Java CLI backend**.

---

## 📋 Table of Contents
- [Overview](#overview)
- [Web UI](#web-ui)
- [Algorithms](#algorithms)
- [Project Structure](#project-structure)
- [Setup & Run](#setup--run)
- [Usage Examples](#usage-examples)
- [Performance Results](#performance-results)
- [Technical Details](#technical-details)
- [Testing](#testing)

---

## 🎯 Overview

This system implements a lossless log compression engine that:

- Compresses large log files using a hybrid multi-stage pipeline
- Automatically selects the best algorithm based on input patterns
- Supports full decompression with 100% accuracy
- Provides real-time streaming compression simulation
- Includes pattern analytics and algorithm benchmarking
- Ships with an interactive browser-based UI — no server required

### Why Hybrid?

Different log patterns compress best with different strategies:

| Pattern Type | Best Algorithm |
|---|---|
| Consecutive repeated characters | RLE |
| Repeated substrings | LZ77 |
| Repeated full log lines | Dictionary Encoding |
| Mixed / general logs | Hybrid Pipeline |

---

## 🌐 Web UI

Open `web/index.html` directly in any modern browser — no build step, no server.

### Tabs

| Tab | Description |
|---|---|
| 🗜️ Compress | Upload or paste logs, choose algorithm, download output |
| 📂 Decompress | Upload compressed file, recover original logs |
| 📊 Analytics | Pattern frequency, KMP error detection, duplication rate |
| ⚡ Benchmark | Side-by-side comparison of all algorithms on your data |
| 🔄 Streaming | Real-time batch compression simulation with live feed |

### Algorithm Badges

Click any algorithm badge in the hero section to open a detailed info panel covering:
- How the algorithm works
- Time complexity and properties
- Before/after compression example

### Compare Algorithms

Click **📊 Compare Algorithms** in the navbar for a full side-by-side table of all six algorithms — compression level, speed, complexity, and best use case.

---

## 🧠 Algorithms

### 1. Run-Length Encoding (RLE)
Replaces runs of repeated characters with `~count + char`.
- Complexity: O(n)
- Best for: character-level repetition
- Example: `AAAAAA` → `~6A`

### 2. LZ77 Compression
Sliding-window algorithm that encodes repeated substrings as `<offset, length, next_char>` tokens.
- Complexity: O(n · w), window = 256, lookahead = 18
- Best for: substring repetition

### 3. Dictionary Encoding
Replaces repeated log lines with short numeric IDs. Dictionary is bundled into the output file.
- Complexity: O(n)
- Best for: logs with many duplicate lines
- Example: `[10:01] ERROR: DB failed` → `@0`

### 4. KMP (Knuth-Morris-Pratt)
Linear-time pattern search using a failure function. Used in the analytics engine to count occurrences of ERROR, WARN, FATAL, etc.
- Complexity: O(n + m)

### 5. Z-Algorithm
Computes a Z-array to score substring repetition. Drives the adaptive algorithm selector in the Hybrid engine.
- Complexity: O(n)

### 6. Hybrid — Adaptive Engine
Chains all three compression stages and uses Z-score + line-repetition heuristics to auto-select the optimal approach.

```
Input
  ↓
[Z-score + line rep analysis]
  ↓
[Decision: RLE / DICT / LZ77 / Full Pipeline]
  ↓
Stage 1: Dictionary  →  Stage 2: LZ77  →  Stage 3: RLE
  ↓
Compressed Output + Embedded Dictionary
```

---

## 📁 Project Structure

```
├── web/
│   ├── index.html          # Full web UI (single file, no dependencies)
│   ├── compressor.js       # All algorithms implemented in JavaScript
│   ├── dictionary.txt      # Sample dictionary output
│   └── test.html           # Browser-based tests
│
├── src/
│   ├── main/Main.java                        # CLI entry point
│   ├── compressor/
│   │   ├── HybridCompressor.java             # Adaptive engine
│   │   ├── RLECompressor.java
│   │   ├── LZCompressor.java
│   │   └── DictionaryCompressor.java
│   ├── decompressor/HybridDecompressor.java
│   ├── algorithms/
│   │   ├── KMP.java
│   │   └── ZAlgorithm.java
│   ├── analytics/PerformanceAnalyzer.java
│   ├── realtime/StreamingCompressor.java
│   ├── model/
│   │   ├── LogEntry.java
│   │   └── CompressionResult.java
│   ├── utils/
│   │   ├── FileUtils.java
│   │   └── Metrics.java
│   └── test/TestCompression.java
│
├── resources/
│   ├── sample_logs.txt
│   ├── compressed_logs.txt
│   └── dictionary.txt
│
├── compile.sh / compile.bat
├── run.sh / run.bat
└── test.sh / test.bat
```

---

## 🛠️ Setup & Run

### Web UI

No setup needed. Just open:

```
web/index.html
```

in any modern browser (Chrome, Firefox, Edge).

### Java CLI

**Prerequisites:** Java JDK 11+

**Compile:**

```bash
# Linux / Mac
chmod +x compile.sh && ./compile.sh

# Windows
compile.bat
```

**Run:**

```bash
# Linux / Mac
./run.sh

# Windows
run.bat
```

**Test:**

```bash
# Linux / Mac
./test.sh

# Windows
test.bat
```

---

## 💡 Usage Examples

### CLI Menu

```
┌─────────────────────────────────────┐
│             MAIN MENU               │
├─────────────────────────────────────┤
│  1. Compress Logs                   │
│  2. Decompress Logs                 │
│  3. Show Analytics                  │
│  4. Run Performance Benchmark       │
│  5. Real-Time Streaming             │
│  6. Exit                            │
└─────────────────────────────────────┘
```

### Compress

```
Input:  resources/sample_logs.txt  (1,234 bytes)
Output: resources/compressed_logs.txt

Algorithm Used:    HYBRID
Compressed Size:   398 bytes
Compression Ratio: 67.75%
Execution Time:    11.34 ms
```

### Analytics

```
Top Patterns:
  1. [12×] ERROR: DB failed
  2. [ 5×] INFO: Retry
  3. [ 3×] INFO: Request processed successfully

KMP Error Detection:
  ERROR  → 15 occurrences
  WARN   →  3 occurrences
  FATAL  →  1 occurrence

Duplication Rate: 66.7%
Z-Repetition Score: 245
```

### Benchmark

```
Algorithm    Compressed    Ratio     Time
─────────────────────────────────────────
RLE          1,156 B       6.3%      2.5ms
LZ77           789 B      36.1%      8.9ms
Dictionary     456 B      63.1%      3.2ms
Hybrid ✓       398 B      67.8%     11.3ms
```

---

## 📈 Performance Results

Tested on a 30-line log file with ~67% duplicate lines:

| Algorithm | Output Size | Ratio | Time |
|---|---|---|---|
| RLE | 1,156 B | 6.3% | 2.5ms |
| LZ77 | 789 B | 36.1% | 8.9ms |
| Dictionary | 456 B | 63.1% | 3.2ms |
| **Hybrid** | **398 B** | **67.8%** | **11.3ms** |

Hybrid achieves the best ratio by chaining all three stages. Dictionary alone is fastest for highly repetitive logs.

---

## 🔧 Technical Details

### Algorithm Selection Heuristics

```java
if (charRepetitionRatio > 0.3)   → RLE
if (lineRepetitionRatio > 0.5)   → Dictionary
if (zRepetitionScore > 100)      → LZ77
else                             → Full Hybrid Pipeline
```

### Decompression (reverse pipeline)

```
Compressed file
  ↓ unbundle dictionary
  ↓ reverse RLE
  ↓ reverse LZ77
  ↓ reverse Dictionary
Original logs (100% lossless)
```

### Web UI — compressor.js

The browser UI is fully self-contained. `compressor.js` mirrors the Java logic in JavaScript, so all compression runs client-side with no backend or network calls.

---

## 🧪 Testing

```bash
./test.sh   # or test.bat
```

Covers:
- KMP pattern matching
- Z-Algorithm computation
- RLE encode / decode roundtrip
- LZ77 encode / decode roundtrip
- Dictionary encode / decode roundtrip
- Hybrid full pipeline roundtrip
- Edge cases: empty input, single character, no repetition

---

## 🎓 Concepts Demonstrated

- String algorithms: KMP, Z-Algorithm, LZ77
- Lossless compression: RLE, Dictionary Encoding
- Adaptive algorithm selection using heuristics
- Multi-stage compression pipelines
- Real-time streaming with buffering
- Clean OOP design with separation of concerns
- Dual implementation: Java backend + JavaScript frontend

---

## 🚀 Possible Extensions

- Huffman encoding as an additional stage
- Multi-threaded batch compression
- WebSocket-based live log ingestion
- Export benchmark results as CSV
- Dark mode + compression history in the web UI
- Machine learning-based algorithm selector

---

## 📄 License

Open-source, available for educational and personal use.
