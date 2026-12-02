import { spawn } from 'node:child_process';

// Entry point điều hướng đến từng demo bằng tên chủ đề.
const topics = {
  architecture: 'src/demos/architecture.js',
  'event-loop': 'src/demos/event-loop.js',
  streams: 'src/demos/streams.js',
  modules: 'src/demos/modules.js',
  process: 'src/demos/processes.js',
  security: 'src/demos/security.js',
};

const topic = process.argv[2];

if (!topic) {
  console.log('Cách dùng: npm start -- <chủ đề>');
  console.log('Chủ đề:', Object.keys(topics).join(', '));
  process.exit(0);
}

if (!topics[topic]) {
  console.error(`Không tìm thấy chủ đề: ${topic}`);
  process.exitCode = 1;
} else {
  const child = spawn(process.execPath, [topics[topic]], { stdio: 'inherit' });
  child.on('exit', (code) => { process.exitCode = code ?? 1; });
}
