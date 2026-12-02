import fs from 'node:fs';

console.log('\n=== Event Loop trong Node.js ===');

// Thứ tự không hoàn toàn đồng nhất với mọi implementation, nhưng ví dụ minh họa queues.
console.log('1. synchronous: bắt đầu');

queueMicrotask(() => console.log('4. queueMicrotask'));
Promise.resolve().then(() => console.log('3. Promise microtask'));

process.nextTick(() => console.log('2. process.nextTick'));

setImmediate(() => console.log('7. setImmediate (check phase)'));

setTimeout(() => console.log('6. setTimeout (timers phase)'), 0);

fs.readFile(new URL('../../package.json', import.meta.url), 'utf8', (error, data) => {
  // Callback I/O thuộc poll phase; promise.resolve sau đó là microtask.
  console.log('8. fs callback:', error ? error.code : `${JSON.parse(data).name}`);
  Promise.resolve().then(() => console.log('9. promise after fs callback'));
  setImmediate(() => console.log('10. setImmediate after fs callback'));
});

// Blocking function: không nên gọi với dữ liệu lớn trong server hot path.
const start = process.hrtime.bigint();
let blocked = 0;
for (let i = 0; i < 2_000_000; i++) blocked += i;
const elapsed = Number(process.hrtime.bigint() - start) / 1e6;
console.log('5. synchronous work:', blocked, `(${elapsed.toFixed(3)} ms)`);

// Không đoán thứ tự bằng sleep; các demo nên kiểm tra theo từng phase.
console.log('Kết thúc synchronous block');
