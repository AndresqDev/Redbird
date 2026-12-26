'use strict';

function formatScalar(value) {
  if (Array.isArray(value)) {
    return `[${value.map((entry) => formatScalar(entry)).join(', ')}]`;
  }
  if (typeof value === 'boolean') {
    return value ? 'true' : 'false';
  }
  if (typeof value === 'number') {
    return String(value);
  }
  return JSON.stringify(String(value));
}

function overrideScalar(text, dottedPath, value) {
  const parts = dottedPath.split('.');
  const lines = text.split('\n');
  const stack = [];
  let found = false;
  for (let index = 0; index < lines.length; index += 1) {
    const line = lines[index];
    const trimmed = line.trim();
    if (trimmed.length === 0 || trimmed.startsWith('#')) {
      continue;
    }
    const indent = line.match(/^(\s*)/)[1].length;
    while (stack.length > 0 && stack[stack.length - 1].indent >= indent) {
      stack.pop();
    }
    if (trimmed.startsWith('-')) {
      continue;
    }
    const match = trimmed.match(/^([^:#][^:]*):(?:\s*(.*))?$/);
    if (!match) {
      continue;
    }
    const key = match[1].trim();
    const fullPath = stack.map((entry) => entry.key).concat(key);
    const matches = fullPath.length === parts.length && parts.every((part, pathIndex) => fullPath[pathIndex] === part);
    if (matches) {
      lines[index] = `${' '.repeat(indent)}${key}: ${formatScalar(value)}`;
      if (Array.isArray(value)) {
        while (index + 1 < lines.length) {
          const next = lines[index + 1];
          const nextTrim = next.trim();
          if (!nextTrim.startsWith('-')) {
            break;
          }
          const nextIndent = next.match(/^(\s*)/)[1].length;
          if (nextIndent < indent) {
            break;
          }
          lines.splice(index + 1, 1);
        }
      }
      found = true;
      continue;
    }
    stack.push({ indent, key });
  }
  if (!found) {
    throw new Error(`yaml key not found: ${dottedPath}`);
  }
  return lines.join('\n');
}

function summarizeKitsYaml(text) {
  const kits = [];
  let current = null;
  const lines = text.replace(/\r\n/g, '\n').split('\n');
  for (const line of lines) {
    const trimmed = line.trim();
    if (trimmed.length === 0 || trimmed.startsWith('#')) {
      continue;
    }
    const indent = line.match(/^(\s*)/)[1].length;
    if (indent === 0 && trimmed.endsWith(':')) {
      current = { name: trimmed.slice(0, -1), type: null, delay: null };
      kits.push(current);
      continue;
    }
    if (current && indent > 0) {
      const match = trimmed.match(/^(type|delay):\s*(.*)$/);
      if (match) {
        if (match[1] === 'delay') {
          const parsed = Number(match[2]);
          current.delay = Number.isNaN(parsed) ? match[2] : parsed;
        } else {
          current.type = match[2];
        }
      }
    }
  }
  return kits;
}

function splitMappingLine(text) {
  let quote = null;
  for (let index = 0; index < text.length; index += 1) {
    const character = text[index];
    if (quote !== null) {
      if (character === quote) {
        if (quote === "'" && text[index + 1] === "'") {
          index += 1;
        } else {
          quote = null;
        }
      }
      continue;
    }
    if (character === '"' || character === "'") {
      quote = character;
      continue;
    }
    if (character === ':' && (index + 1 === text.length || /\s/.test(text[index + 1]))) {
      return [text.slice(0, index).trim(), text.slice(index + 1).trim()];
    }
  }
  return null;
}

function stripYamlComment(text) {
  let quote = null;
  for (let index = 0; index < text.length; index += 1) {
    const character = text[index];
    if (quote !== null) {
      if (character === quote) {
        if (quote === "'" && text[index + 1] === "'") {
          index += 1;
        } else {
          quote = null;
        }
      }
      continue;
    }
    if (character === '"' || character === "'") {
      quote = character;
      continue;
    }
    if (character === '#' && (index === 0 || /\s/.test(text[index - 1]))) {
      return text.slice(0, index).trim();
    }
  }
  return text.trim();
}

function unquoteYamlString(text) {
  const value = text.trim();
  if (value.length >= 2 && value.startsWith("'") && value.endsWith("'")) {
    return value.slice(1, -1).replace(/''/g, "'");
  }
  if (value.length >= 2 && value.startsWith('"') && value.endsWith('"')) {
    const inner = value.slice(1, -1);
    try {
      return JSON.parse(value);
    } catch (error) {
      return inner.replace(/\\"/g, '"').replace(/\\\\/g, '\\');
    }
  }
  return value;
}

function parseYamlScalar(raw) {
  const value = raw.trim();
  if (value.length >= 2 && ((value.startsWith("'") && value.endsWith("'"))
    || (value.startsWith('"') && value.endsWith('"')))) {
    return unquoteYamlString(value);
  }
  const lowered = value.toLowerCase();
  if (lowered === 'null' || lowered === '~') {
    return null;
  }
  if (lowered === 'true') {
    return true;
  }
  if (lowered === 'false') {
    return false;
  }
  if (/^[+-]?(?:\d+\.?\d*|\.\d+)(?:[eE][+-]?\d+)?$/.test(value)) {
    return Number(value);
  }
  return value;
}

function parseTimersYaml(text) {
  const fileName = 'timers.yml';
  const normalized = String(text == null ? '' : text)
    .replace(/^\uFEFF/, '')
    .replace(/\r\n/g, '\n')
    .replace(/\r/g, '\n');
  if (normalized.trim().length === 0) {
    return {};
  }
  const lines = [];
  normalized.split('\n').forEach((rawLine, index) => {
    const trimmed = rawLine.trim();
    if (trimmed.length === 0 || trimmed.startsWith('#') || trimmed === '---' || trimmed === '...') {
      return;
    }
    const indentMatch = rawLine.match(/^(\s*)/);
    if (indentMatch[1].includes('\t')) {
      throw new Error(`${fileName} line ${index + 1}: tabs are not allowed`);
    }
    lines.push({
      indent: indentMatch[1].length,
      text: rawLine.slice(indentMatch[1].length),
      lineNumber: index + 1
    });
  });
  if (lines.length === 0) {
    return {};
  }
  if (lines[0].indent !== 0) {
    throw new Error(`${fileName} line ${lines[0].lineNumber}: unexpected indentation`);
  }
  let position = 0;
  function parseMapping(indent) {
    const map = {};
    while (position < lines.length) {
      const line = lines[position];
      if (line.indent < indent) {
        break;
      }
      if (line.indent > indent) {
        throw new Error(`${fileName} line ${line.lineNumber}: unexpected indentation`);
      }
      if (line.text.startsWith('-')) {
        throw new Error(`${fileName} line ${line.lineNumber}: lists are not supported`);
      }
      const pair = splitMappingLine(line.text);
      if (pair === null) {
        throw new Error(`${fileName} line ${line.lineNumber}: expected key: value`);
      }
      const key = unquoteYamlString(pair[0]);
      if (key.length === 0) {
        throw new Error(`${fileName} line ${line.lineNumber}: empty key`);
      }
      const rawValue = stripYamlComment(pair[1]);
      position += 1;
      if (rawValue.length === 0) {
        if (position < lines.length && lines[position].indent > indent) {
          map[key] = parseMapping(lines[position].indent);
        } else {
          map[key] = null;
        }
      } else if (rawValue === '{}') {
        map[key] = {};
      } else if (rawValue === '[]') {
        map[key] = [];
      } else if (rawValue.startsWith('{') || rawValue.startsWith('[')) {
        throw new Error(`${fileName} line ${line.lineNumber}: unsupported flow collection`);
      } else {
        map[key] = parseYamlScalar(rawValue);
      }
    }
    return map;
  }
  const root = parseMapping(0);
  if (position < lines.length) {
    throw new Error(`${fileName} line ${lines[position].lineNumber}: unexpected content`);
  }
  return root;
}

module.exports = { overrideScalar, summarizeKitsYaml, parseTimersYaml };
