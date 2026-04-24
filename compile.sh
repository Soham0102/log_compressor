#!/bin/bash
# Compile all Java source files

echo "Compiling Hybrid Log Compression System..."

mkdir -p out

javac -d out \
  src/model/LogEntry.java \
  src/model/CompressionResult.java \
  src/utils/Metrics.java \
  src/utils/FileUtils.java \
  src/algorithms/KMP.java \
  src/algorithms/ZAlgorithm.java \
  src/compressor/RLECompressor.java \
  src/compressor/LZCompressor.java \
  src/compressor/DictionaryCompressor.java \
  src/compressor/HybridCompressor.java \
  src/decompressor/HybridDecompressor.java \
  src/analytics/PerformanceAnalyzer.java \
  src/realtime/StreamingCompressor.java \
  src/main/Main.java \
  src/test/TestCompression.java

if [ $? -eq 0 ]; then
  echo "✓ Compilation successful! Output in ./out/"
else
  echo "✗ Compilation failed."
fi
