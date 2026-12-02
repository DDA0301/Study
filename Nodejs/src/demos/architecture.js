// Kiến trúc Node.js: V8 compile JS, libuv quản lý I/O thread pool/event loop,
// bindings nối JS với native code, Event Loop điều phối callback/promise.
import os from 'node:os';
import process from 'node:process';

console.log('\n=== Kiến trúc Node.js, V8 và libuv ===');
console.log('Node.js:', process.version);
console.log('V8:', process.versions.v8);
console.log('libuv:', process.versions.libuv);
console.log('Nền tảng/kiến trúc:', process.platform, process.arch);
console.log('CPU logical cores:', os.availableParallelism?.() ?? os.cpus().length);
console.log('libuv thread pool mặc định:', process.env.UV_THREADPOOL_SIZE ?? '4');
console.log('Memory process:', process.memoryUsage());
console.log('Heap limit:', v8HeapLimit());

// --trace-event/opcode không bắt buộc; lấy heap limit qua getHeapStatistics.
import { getHeapStatistics } from 'node:v8';
function v8HeapLimit() {
  return getHeapStatistics().heap_size_limit;
}

// V8 JIT ưu tiên hàm chạy nóng; duy trì shape object ổn định để tối ưu.
function hotFunction(value) {
  let sum = 0;
  for (let i = 0; i < 100_000; i++) sum += value + i;
  return sum;
}

console.time('V8 hot function');
console.log('Hot function result:', hotFunction(42));
console.timeEnd('V8 hot function');

// libuv native I/O không tạo một OS thread cho mỗi connection.
const activeConnections = 10_000;
console.log(`Mô hình event-driven có thể phục vụ nhiều connection (ví dụ): ${activeConnections}`);
console.log('Nguyên tắc: tránh CPU-heavy sync trong main thread; dùng worker hay native async.');
