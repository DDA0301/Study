import crypto from 'node:crypto';
import http from 'node:http';
import { performance, PerformanceObserver } from 'node:perf_hooks';
import v8 from 'node:v8';

console.log('\n=== Bảo mật và chẩn đoán hiệu năng Backend ===');

// Hash password: scrypt làm chậm và có salt; không dùng MD5/SHA-1 cho password.
const password = 'mat-khau-mau';
const salt = crypto.randomBytes(16);
const derived = crypto.scryptSync(password, salt, 64);
const stored = `${salt.toString('hex')}:${derived.toString('hex')}`;
const [storedSalt, storedHash] = stored.split(':');
const check = crypto.timingSafeEqual(
  derived,
  crypto.scryptSync(password, Buffer.from(storedSalt, 'hex'), 64),
);
console.log('Scrypt password demo: hash/chữ ký, match:', stored.slice(0, 16) + '...', check);

// Bảo vệ secret: không hard-code hoặc log secret.
console.log('Secret rule:', process.env.API_KEY ? 'API_KEY đã cấu hình' : 'API_KEY chưa cấu hình');

// CSP, CORS, headers bảo mật và validation là defense in depth.
const headers = {
  'Content-Security-Policy': "default-src 'self'",
  'Cross-Origin-Opener-Policy': 'same-origin',
  'Referrer-Policy': 'no-referrer',
  'X-Content-Type-Options': 'nosniff',
  'Strict-Transport-Security': 'max-age=31536000; includeSubDomains',
};
console.log('Security headers mẫu:', headers);

// Đừng nối input SQL; dùng prepared statement, schema validation và escape output.
console.log('SQL: dùng tham số hóa; shell: tránh exec string, dùng execFile/spawn args; HTML: escape output.');

// Performance observer đo thao tác synchronous/asynchronous.
const observer = new PerformanceObserver((list) => {
  for (const entry of list.getEntries()) console.log(`Performance: ${entry.name} ${entry.duration.toFixed(3)} ms`);
});
observer.observe({ entryTypes: ['measure', 'http'] });

performance.mark('demo-start');
for (let i = 0; i < 500_000; i++) Math.sqrt(i);
performance.mark('demo-end');
performance.measure('CPU loop', 'demo-start', 'demo-end');

// HTTP server localhost demo, chẩn đoán request/latency và đóng server bằng AbortController.
const server = http.createServer((request, response) => {
  const started = performance.now();

  Object.entries(headers).forEach(([name, value]) => response.setHeader(name, value));
  response.setHeader('Content-Type', 'application/json; charset=utf-8');

  if (request.url === '/health') {
    response.statusCode = 200;
    response.end(JSON.stringify({ status: 'ok' }));
  } else if (request.method === 'GET' && request.url === '/diagnostics') {
    response.statusCode = 200;
    response.end(JSON.stringify({
      uptime: process.uptime(),
      memory: process.memoryUsage(),
      heap: v8.getHeapStatistics(),
      pid: process.pid,
      latencyMs: Number((performance.now() - started).toFixed(3)),
    }));
  } else {
    response.statusCode = 404;
    response.end(JSON.stringify({ error: 'Not found' }));
  }
});

const port = 0;
server.listen(port, '127.0.0.1', async () => {
  const address = server.address();
  if (!address || typeof address === 'string') return;
  const base = `http://127.0.0.1:${address.port}`;
  console.log('Demo server:', base);

  try {
    const health = await fetch(base + '/health');
    console.log('/health:', health.status, await health.text());

    const diagnostics = await fetch(base + '/diagnostics');
    console.log('/diagnostics:', diagnostics.status, await diagnostics.text());
  } catch (error) {
    console.error('Fetch localhost thất bại:', error.message);
  } finally {
    server.close(() => {
      observer.disconnect();
      console.log('Server demo đã đóng an toàn');
    });
  }
});

server.on('clientError', (error, socket) => {
  socket.end('HTTP/1.1 400 Bad Request\r\n\r\n');
});
