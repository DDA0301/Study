import { Buffer } from 'node:buffer';
import { Readable, Writable, Transform, pipeline } from 'node:stream';
import { EventEmitter } from 'node:events';
import { promisify } from 'node:util';

console.log('\n=== Buffer, Stream và EventEmitter ===');

// Buffer lưu byte; encoding và byte length khác nhau đối với Unicode.
const utf8 = Buffer.from('Xin chào Việt Nam', 'utf8');
console.log('Buffer:', utf8);
console.log('Hex:', utf8.toString('hex'));
console.log('UTF-8 length/JS length:', utf8.length, 'Xin chào Việt Nam'.length);

const emitter = new EventEmitter();
emitter.on('ready', (message) => console.log('EventEmitter:', message));
emitter.once('ready', () => console.log('once listener chỉ chạy một lần'));
emitter.emit('ready', 'event đã phát');

// Readable.from sinh chunk lazy; highWaterMark ngưỡng backpressure là hướng dẫn, không phải giới hạn cứng.
const source = Readable.from(['A', 'B', 'C'], { encoding: 'utf8', objectMode: false });

const upper = new Transform({
  transform(chunk, encoding, callback) {
    callback(null, String(chunk).toUpperCase() + '|');
  },
});

let destinationOutput = '';
const destination = new Writable({
  write(chunk, encoding, callback) {
    destinationOutput += chunk.toString();
    callback();
  },
  final(callback) {
    console.log('Writable output:', destinationOutput);
    callback();
  },
});

const pipe = promisify(pipeline);
await pipe(source, upper, destination);

// Demo backpressure: drain cho biết destination có thể nhận thêm data.
const backpressureStream = new Writable({
  highWaterMark: 16,
  write(chunk, encoding, callback) {
    setTimeout(callback, 10);
  },
});

let rejected = 0;
for (let i = 0; i < 100; i++) {
  if (!backpressureStream.write(Buffer.alloc(100, i))) rejected++;
}
backpressureStream.end();
await new Promise((resolve) => backpressureStream.once('finish', resolve));
console.log('Ví dụ backpressure: write() false', rejected, 'lần; cần chờ "drain" trước write tiếp');
