import path from 'node:path';
import url from 'node:url';
import fs from 'node:fs/promises';
import crypto from 'node:crypto';

console.log('\n=== Hệ thống Module và tính năng Node.js hiện đại ===');

// ESM: import/export, import.meta.url, top-level await, rõ ràng và async-first.
console.log('ESM module URL:', import.meta.url);
console.log('__dirname ESM thay thế:', path.dirname(url.fileURLToPath(import.meta.url)));

const absolute = path.resolve('src', 'demos', 'modules.js');
console.log('path:', absolute, '=>', path.basename(absolute), path.extname(absolute));

// Dynamic import chỉ tải module khi cần.
const os = await import('node:os');
console.log('Dynamic import:', os.default.platform(), os.default.availableParallelism());

// Modern Web APIs: fetch, FormData, Headers, URL, URLSearchParams.
const params = new URLSearchParams({ page: '1', limit: '10' });
console.log('URL:', new URL('/api/items?' + params, 'https://example.com').href);

const headers = new Headers({ 'Content-Type': 'application/json' });
console.log('Headers:', [...headers.entries()]);

// Fetch có thể timeout bằng AbortController để tránh treo request.
const controller = new AbortController();
const timeout = setTimeout(() => controller.abort(), 150);
try {
  const response = await fetch('https://example.com', { signal: controller.signal });
  console.log('Fetch demo: status', response.status, 'bodyUsed', response.bodyUsed);
  await response.arrayBuffer();
  console.log('Fetch body đã được đọc:', response.bodyUsed);
} catch (error) {
  console.log('Fetch demo:', error.name, error.message);
} finally {
  clearTimeout(timeout);
}

// Built-in APIs: crypto, fs/promises, TextEncoder/TextDecoder.
const digest = crypto.createHash('sha256').update('Node.js').digest('hex');
console.log('Crypto SHA-256:', digest);

const tempFile = new URL('../../.node-modules-demo.txt', import.meta.url);
await fs.writeFile(tempFile, 'UTF-8 demo', 'utf8');
console.log('fs/promises:', await fs.readFile(tempFile, 'utf8'));
await fs.rm(tempFile, { force: true });

const encoder = new TextEncoder();
const bytes = encoder.encode('Xin chào');
console.log('TextEncoder:', bytes, new TextDecoder().decode(bytes));
