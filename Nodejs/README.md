# Node.js Core Practice

Project mẫu chạy trực tiếp trên Node.js 20+.

## Chạy project

```powershell
npm start -- architecture
npm start -- event-loop
npm start -- streams
npm start -- modules
npm start -- process
npm start -- security
```

Hoặc dùng npm script:

```powershell
npm run architecture
npm run event-loop
npm run streams
npm run modules
npm run process
npm run security
npm run check
```

## Nội dung

- `architecture.js`: V8, libuv, CPU cores, thread pool, heap và mô hình event-driven.
- `event-loop.js`: microtasks, nextTick, timers, poll/I/O, check phase và synchronous work.
- `streams.js`: Buffer, encoding, Readable/Writable/Transform, pipeline, EventEmitter và backpressure.
- `modules.js`: ES modules, dynamic import, path/URL, fetch, crypto, fs/promises và Web APIs.
- `processes.js`: error handling, process, signals, Worker Threads, Cluster và graceful shutdown.
- `security.js`: scrypt, timingSafeEqual, security headers, SQL/shell/HTML safety, local server và perf_hooks.

## Lưu ý

- Demo `processes.js` sẽ tạo một Worker Thread ngắn; không tạo Cluster server vô hạn.
- Demo `security.js` chỉ mở server trên `127.0.0.1` với port ngẫu nhiên rồi đóng ngay.
- Không đặt API key hoặc secret trong source code.
