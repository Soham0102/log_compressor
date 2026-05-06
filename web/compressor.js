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
  // Token format: [offset,length,charCode] using charCode avoids delimiter conflicts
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
        const nextCode = pos + bestLen < data.length ? data.charCodeAt(pos + bestLen) : -1;
        out += `[${bestOff},${bestLen},${nextCode}]`;
        pos += bestLen + 1;
      } else {
        out += `[0,0,${data.charCodeAt(pos)}]`;
        pos++;
      }
    }
    return { compressed: out, dictionary: '', algorithm: 'LZ77' };
  }

  function lz77Decompress(data) {
    let out = '', i = 0;
    while (i < data.length) {
      if (data[i] === '[') {
        i++; // skip '['
        let offStr = '';
        while (i < data.length && data[i] !== ',') offStr += data[i++];
        i++; // skip ','
        let lenStr = '';
        while (i < data.length && data[i] !== ',') lenStr += data[i++];
        i++; // skip ','
        let codeStr = '';
        while (i < data.length && data[i] !== ']') codeStr += data[i++];
        i++; // skip ']'

        const offset = parseInt(offStr);
        const length = parseInt(lenStr);
        const code   = parseInt(codeStr);

        if (length > 0) {
          const start = out.length - offset;
          for (let j = 0; j < length; j++) out += out[start + j];
        }
        if (code >= 0) out += String.fromCharCode(code);
      } else {
        out += data[i++];
      }
    }
    return out;
  }

  // ── LZ77 legacy decompressor (old <offset,length,char> format) ───────────
  function lz77DecompressLegacy(data) {
    let out = '', i = 0;
    while (i < data.length) {
      if (data[i] === '<') {
        i++;
        let offStr = '';
        while (i < data.length && data[i] !== ',') offStr += data[i++]; i++;
        let lenStr = '';
        while (i < data.length && data[i] !== ',') lenStr += data[i++]; i++;
        let nextChar = '';
        while (i < data.length && data[i] !== '>') nextChar += data[i++];
        i++; // skip '>'
        const offset = parseInt(offStr), length = parseInt(lenStr);
        if (length > 0) {
          const start = out.length - offset;
          for (let j = 0; j < length; j++) out += out[start + j];
        }
        if (nextChar !== '\0' && nextChar !== '') out += nextChar;
      } else {
        out += data[i++];
      }
    }
    return out;
  }


  // ── DICTIONARY ───────────────────────────────────────────────────────────
  // Strips the timestamp prefix so lines with different timestamps but the same
  // message (e.g. "ERROR: Database connection failed") share one dictionary entry.
  // Compressed format: @ID|timestamp_prefix  so originals are fully restored.
  function extractMessage(line) {
    const m = line.match(/^(\[?[\d\-\/]+ [\d:]+\]?\s*)(.+)$/);
    return m ? { prefix: m[1], message: m[2] } : { prefix: '', message: line };
  }

  function dictCompress(data) {
    const lines = data.split('\n');
    const dict = {}, dictLines = [];
    let id = 0, compressed = '';

    for (const line of lines) {
      if (!line.trim()) { compressed += '\n'; continue; }
      const { prefix, message } = extractMessage(line);
      if (!(message in dict)) {
        dict[message] = id;
        dictLines.push(`${id}:${message}`);
        id++;
      }
      compressed += `@${dict[message]}|${prefix}\n`;
    }
    return { compressed, dictionary: dictLines.join('\n'), algorithm: 'DICT' };
  }

  function dictDecompress(compressed, dictionary) {
    if (!dictionary || !dictionary.trim()) return compressed;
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
        const pipeIdx = trimmed.indexOf('|');
        const id      = pipeIdx >= 0 ? trimmed.substring(1, pipeIdx) : trimmed.substring(1);
        const prefix  = pipeIdx >= 0 ? trimmed.substring(pipeIdx + 1) : '';
        result.push(dictMap.has(id) ? prefix + dictMap.get(id) : line);
      } else if (trimmed.length > 0) {
        result.push(line);
      }
    }
    return result.join('\n');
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
    // Stage 1: Dictionary (repeated lines → IDs)
    const stage1 = dictCompress(data);
    // Stage 2: LZ77 (repeated substrings in dict output)
    const stage2 = lz77Compress(stage1.compressed);
    // Stage 3: RLE (remaining character runs)
    const stage3 = rleCompress(stage2.compressed);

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
      case 'RLE':    result = rleCompress(data);    break;
      case 'LZ77':   result = lz77Compress(data);   break;
      case 'DICT':   result = dictCompress(data);   break;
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

    // Always bundle algorithm tag + dictionary into the output file so decompression is self-contained
    const bundled = result.dictionary
      ? `===ALGORITHM===\n${result.algorithm}\n===DICTIONARY===\n${result.dictionary}\n===COMPRESSED===\n${result.compressed}`
      : `===ALGORITHM===\n${result.algorithm}\n===COMPRESSED===\n${result.compressed}`;

    return {
      bundled,
      compressed: result.compressed,
      dictionary: result.dictionary,
      algorithm:  result.algorithm
    };
  }

  function decompress(bundledOrCompressed) {
    if (!bundledOrCompressed || !bundledOrCompressed.trim()) return '';

    let comp = bundledOrCompressed.trim();
    let dict = '';
    let algo = '';

    // Parse algorithm tag
    if (comp.includes('===ALGORITHM===')) {
      const algoMarker = '===ALGORITHM===\n';
      const algoStart  = comp.indexOf(algoMarker) + algoMarker.length;
      const algoEnd    = comp.indexOf('\n', algoStart);
      algo = comp.substring(algoStart, algoEnd).trim();
      comp = comp.substring(algoEnd + 1);
    }

    // Parse dictionary
    if (comp.includes('===DICTIONARY===')) {
      const dictMarker = '===DICTIONARY===\n';
      const compMarker = '\n===COMPRESSED===\n';
      const dictStart  = comp.indexOf(dictMarker) + dictMarker.length;
      const compStart  = comp.indexOf(compMarker);
      dict = comp.substring(dictStart, compStart);
      comp = comp.substring(compStart + compMarker.length);
    } else if (comp.includes('===COMPRESSED===')) {
      comp = comp.substring(comp.indexOf('===COMPRESSED===\n') + '===COMPRESSED===\n'.length);
    }

    // Route decompression based on algorithm tag
    switch (algo) {
      case 'HYBRID': {
        const afterRLE  = rleDecompress(comp);
        // support both new [o,l,c] and legacy <o,l,char> token formats
        const afterLZ77 = afterRLE.includes('[') ? lz77Decompress(afterRLE) : lz77DecompressLegacy(afterRLE);
        return dictDecompress(afterLZ77, dict);
      }
      case 'DICT':
        return dictDecompress(comp, dict);
      case 'LZ77':
        return lz77Decompress(comp);
      case 'RLE':
        return rleDecompress(comp);
      default: {
        // Legacy file — no algorithm tag, best-effort detection
        if (dict.trim()) {
          // Had a dictionary — was either DICT-only or HYBRID
          // Try DICT first (just map @N tokens)
          const dictOnly = dictDecompress(comp, dict);
          // If result looks like it still has LZ77 tokens, it was HYBRID
          if (dictOnly.includes('[0,0,') || dictOnly.includes('<0,0,')) {
            const afterRLE  = rleDecompress(comp);
            const afterLZ77 = afterRLE.includes('[') ? lz77Decompress(afterRLE) : lz77DecompressLegacy(afterRLE);
            return dictDecompress(afterLZ77, dict);
          }
          return dictOnly;
        }
        if (comp.includes('[') && comp.includes(',')) return lz77Decompress(comp);
        if (comp.startsWith('<') && comp.includes(',')) return lz77DecompressLegacy(comp);
        if (comp.includes('~')) return rleDecompress(comp);
        return comp;
      }
    }
  }

  return { compress, decompress, zScore };
})();
