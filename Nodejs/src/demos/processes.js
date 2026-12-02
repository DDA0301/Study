import process from 'node:process';
import os from 'node:os';
import cluster from 'node:cluster';
import { Worker, isMainThread, parentPort, workerData } from 'node:worker_threads';

console.log('\n=== Lỗi, process, worker threads và đa nhân ===');

// Exception scope: try/catch không bắt async callback nếu không truyền đúng promise/callback.
try {
  throw new Error('Ví dụ lỗi đồng bộ');
} catch (error) {
  console.log('try/catch:', error.name, error.message);
}

await Promise.resolve().catch((error) => console.log(error));

// Exit code, signals, environment và uncaught handlers.
console.log('PID/PPID:', process.pid, process.ppid);
console.log('Node env:', process.env.NODE_ENV ?? 'development');
console.log('Memory:', process.memoryUsage().rss, 'bytes RSS');

process.on('warning', (warning) => console.log('Process warning:', warning.name, warning.message));

// Worker Thread chạy CPU-bound riêng khỏi event loop chính.
if (isMainThread) {
  const worker = new Worker(new URL('./processes.js', import.meta.url), {
    workerData: { limit: 2_000_000 },
  });

  worker.on('message', (sum) => console.log('Worker result:', sum));
  worker.on('error', (error) => console.error('Worker error:', error.message));
  worker.on('exit', (code) => console.log('Worker exit:', code));
} else {
  let sum = 0;
  for (let i = 0; i < workerData.limit; i++) sum += i;
  parentPort?.postMessage(sum);
}

// Cluster cung cấp nhiều tiến trình nhân, primary điều phối workers.
// Demo không fork worker tự động để tránh chạy server vô hạn; in chiến lược thay thế.
console.log('Cluster primary/worker:', cluster.isPrimary, cluster.isWorker);
console.log('CPU cores/cluster workers:', os.availableParallelism?.() ?? os.cpus().length);
console.log('Production: quản lý restart, graceful shutdown, SIGTERM/SIGINT và health check.');

// Graceful shutdown mẫu:
process.once('SIGTERM', () => {
  console.log('SIGTERM: dừng nhận request mới, đóng server, đóng pool, thoát');
});

console.log('Uncaught Exception: dùng uncaughtExceptionHandler chỉ log/cleanup rồi thoát; không tiếp tục state chưa an toàn.');
console.log('Unhandled Rejection: phải xử lý promise hoặc bật strict mode tùy deployment.');
