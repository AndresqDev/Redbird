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

module.exports = { overrideScalar, summarizeKitsYaml };
