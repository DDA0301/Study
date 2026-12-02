import { readdir } from 'node:fs/promises';
import { spawnSync } from 'node:child_process';
import path from 'node:path';

const demosDirectory = path.resolve('src/demos');
const files = (await readdir(demosDirectory)).filter((file) => file.endsWith('.js'));

for (const file of files) {
  const fullPath = path.join(demosDirectory, file);
  const result = spawnSync(process.execPath, ['--check', fullPath], { stdio: 'inherit' });
  if (result.status !== 0) process.exit(result.status ?? 1);
  console.log(`Syntax OK: ${fullPath}`);
}
