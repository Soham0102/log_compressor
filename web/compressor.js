/**
 * Client-side JavaScript implementation of all compression algorithms
 * Mirrors the Java backend logic for in-browser compression
 */
const HybridCompressor = (() => {

  // ── RLE ──────────────────────────────────────────────────────────────────
  function rleCompress(data) {
    if (!data) return { compressed: '', dictionary: '', algorithm: 'RLE' };
    let out = '', i = 0;
    while (i < data.length) {
      let count = 1;
      while (i + count < data.length && data[i + count] === data[i] && count < 9999) count++;
      if (count > 3) out += '~' + count + data[i];
      else out += data[i].repeat(count);
      i += count;
    }
    return { compressed: out, dictionary: '', algorithm: 'RLE' };
  }

  function rleDecompress(data) {
    let out = '', i = 0;
    while (i < data.length) {
      if (data[i] === '~') {
        i++;
        let numStr = '';
        while (i < data.length && data[i] >= '0' && data[i] <= '9') { numStr += data[i]; i++; }
        out += data[i].repeat(parseInt(numStr));
        i++;
      } else {
        out += data[i++];
      }
    }
    return out;
  }

  // ── LZ77 ─────────────────────────────────────────────────────────────────
  function lz77Compress(data) {
    const WINDOW = 256, LOOKAHEAD = 18;
    let out = '', pos = 0;

    while (pos < data.length) {
      const winStart = Math.max(0, pos - WINDOW);
      let bestLen = 0, bestOff = 0;

      for (let i = winStart; i < pos; i++) {
        let len = 0;
        while (len < LOOKAHEAD && pos + len < data.length && data[i + len] === data[pos + len]) len++;
        if (len > bestLen) { bestLen = len; bestOff = pos - i; }
      }

      if (bestLen > 2) {
        const next = pos + bestLen < data.length ? data[pos + bestLen] : '\0';
        out += `<${bestOff},${bestLen},${next}>`;
        pos += bestLen + 1;
      } else {
        out += `<0,0,${data[pos]}>`;
        pos++;
      }
    }
    return { compressed: out, dictionary: '', algorithm: 'LZ77' };
  }

  function lz77Decompress(data) {
    let out = '', i = 0;
    while (i < data.length) {
      if (data[i] === '<') {
        i++;
        let offStr = '';
        while (data[i] !== ',') offStr += data[i++]; i++;
        let lenStr = '';
        while (data[i] !== ',') lenStr += data[i++]; i++;
        const nextChar = data[i]; i += 2;
        const offset = parseInt(offStr), length = parseInt(lenStr);
        if (length > 0) {
          const start = out.length - offset;
          for (let j = 0; j < length; j++) out += out[start + j];
        }
        if (nextChar !== '\0') out += nextChar;
      } else i++;
    }
    return out;
  }

  // ── DICTIONARY ───────────────────────────────────────────────────────────
  function dictCompress(data) {
    const lines = data.split('\n');
    const dict = {}, dictLines = [];
    let id = 0, compressed = '';

    for (const line of lines) {
      if (!(line in dict)) {
        dict[line] = id;
        dictLines.push(`${id}:${line}`);
        id++;
      }
      compressed += `@${dict[line]}\n`;
    }
    return { compressed, dictionary: dictLines.join('\n'), algorithm: 'DICT' };
  }

  function dictDecompress(compressed, dictionary) {
    if (!dictionary || !dictionary.trim()) {
      return compressed;
    }
    const dictMap = new Map();
    for (const line of dictionary.split('\n')) {
      const colonIndex = line.indexOf(':');
      if (colonIndex >= 0) {
        dictMap.set(line.substring(0, colonIndex), line.substring(colonIndex + 1));
      }
    }
    const result = [];
    for (const line of compressed.split('\n')) {
      const trimmed = line.trim();
      if (trimmed.startsWith('@')) {
        const id = trimmed.substring(1);
        result.push(dictMap.has(id) ? dictMap.get(id) : line);
      } else if (trimmed.length > 0) {
        result.push(line);
      }
    }
    return result.join('\n');
  }

  // ── BUNDLE: pack compressed + dictionary into one file ───────────────────
  function bundle(compressed, dictionary) {
    return `===DICTIONARY===\n${dictionary}\n===COMPRESSED===\n${compressed}`;
  }

  function unbundle(bundled) {
    const dictMarker = '===DICTIONARY===\n';
    const compMarker = '\n===COMPRESSED===\n';
    const dictStart = bundled.indexOf(dictMarker);
    const compStart = bundled.indexOf(compMarker);

    if (dictStart === -1 || compStart === -1) {
      // Old format or plain compressed — no dictionary embedded
      return { compressed: bundled, dictionary: '' };
    }

    const dictionary = bundled.substring(dictStart + dictMarker.length, compStart);
    const compressed = bundled.substring(compStart + compMarker.length);
    return { compressed, dictionary };
  }

  // ── Z-ALGORITHM (for analysis) ───────────────────────────────────────────
  function zScore(str) {
    const s = str.substring(0, Math.min(str.length, 500));
    const n = s.length;
    const z = new Array(n).fill(0);
    z[0] = n;
    let l = 0, r = 0, score = 0;
    for (let i = 1; i < n; i++) {
      if (i > r) {
        l = r = i;
        while (r < n && s[r - l] === s[r]) r++;
        z[i] = r - l; r--;
      } else {
        const k = i - l;
        if (z[k] < r - i + 1) z[i] = z[k];
        else {
          l = i;
          while (r < n && s[r - l] === s[r]) r++;
          z[i] = r - l; r--;
        }
      }
      if (z[i] > 5) score += z[i];
    }
    return score;
  }

  // ── ADAPTIVE DECISION ENGINE ─────────────────────────────────────────────
  function selectAlgorithm(data) {
    const lines = data.split('\n').filter(l => l.trim());
    const unique = new Set(lines).size;
    const lineRepRatio = (lines.length - unique) / Math.max(lines.length, 1);

    let consec = 0;
    for (let i = 1; i < data.length; i++) if (data[i] === data[i-1]) consec++;
    const charRepRatio = consec / Math.max(data.length, 1);

    const repScore = zScore(data);

    if (charRepRatio > 0.3) return 'RLE';
    if (lineRepRatio > 0.5) return 'DICT';
    if (repScore > 100)     return 'LZ77';
    return 'HYBRID';
  }

  // ── HYBRID PIPELINE ──────────────────────────────────────────────────────
  function hybridCompress(data) {
    const s1 = dictCompress(data);
    const s2 = lz77Compress(s1.compressed);
    const s3 = rleCompress(s2.compressed);
    // Bundle dictionary into the compressed output
    return {
      compressed: bundle(s3.compressed, s1.dictionary),
      dictionary: s1.dictionary,
      algorithm: 'HYBRID'
    };
  }

  // ── HYBRID PIPELINE ──────────────────────────────────────────────────────
  function hybridCompress(data) {
    // Stage 1: Dictionary compression (for repeated lines)
    const stage1 = dictCompress(data);
    
    // Stage 2: LZ77 on the dictionary-compressed output
    const stage2 = lz77Compress(stage1.compressed);
    
    // Stage 3: RLE on the LZ77 output
    const stage3 = rleCompress(stage2.compressed);
    
    // Return the final compressed data with original dictionary
    return {
      compressed: stage3.compressed,
      dictionary: stage1.dictionary,
      algorithm: 'HYBRID'
    };
  }

  // ── PUBLIC API ───────────────────────────────────────────────────────────
  function compress(data, algo) {
    let result;
    
    switch (algo) {
      case 'RLE':    result = rleCompress(data); break;
      case 'LZ77':   result = lz77Compress(data); break;
      case 'DICT':   result = dictCompress(data); break;
      case 'HYBRID': result = hybridCompress(data); break;
      default: {
        // Auto-select: try all and pick smallest
        const candidates = [
          rleCompress(data),
          lz77Compress(data),
          dictCompress(data),
          hybridCompress(data)
        ];
        result = candidates.reduce((a, b) =>
          a.compressed.length <= b.compressed.length ? a : b
        );
      }
    }

    // Bundle into one file
    const bundled = result.dictionary
      ? `===DICTIONARY===\n${result.dictionary}\n===COMPRESSED===\n${result.compressed}`
      : result.compressed;

    return {
      bundled,
      compressed: result.compressed,
      dictionary: result.dictionary,
      algorithm:  result.algorithm
    };
  }

  function decompress(bundledOrCompressed, dictionary) {
    if (!bundledOrCompressed || !bundledOrCompressed.trim()) return '';

    let comp = bundledOrCompressed;
    let dict = dictionary || '';

    // Extract embedded dictionary if present
    if (bundledOrCompressed.includes('===DICTIONARY===')) {
      const dictStart = bundledOrCompressed.indexOf('===DICTIONARY===\n') + '===DICTIONARY===\n'.length;
      const compMarker = '\n===COMPRESSED===\n';
      const compStart  = bundledOrCompressed.indexOf(compMarker);
      dict = bundledOrCompressed.substring(dictStart, compStart);
      comp = bundledOrCompressed.substring(compStart + compMarker.length);
    }

    // Detect format and decompress (reverse order for hybrid)
    // Hybrid: RLE -> LZ77 -> Dictionary (reverse of compression)
    if (comp.includes('<') && comp.includes('~') && dict.trim()) {
      // Full hybrid pipeline detected
      const afterRLE  = rleDecompress(comp);
      const afterLZ77 = lz77Decompress(afterRLE);
      return dictDecompress(afterLZ77, dict);
    }
    
    // Single algorithm formats
    if (comp.includes('@') && dict.trim()) return dictDecompress(comp, dict);
    if (comp.includes('<') && comp.includes(',')) return lz77Decompress(comp);
    if (comp.includes('~')) return rleDecompress(comp);
    return comp;
  }

  return { compress, decompress, zScore };
})();
