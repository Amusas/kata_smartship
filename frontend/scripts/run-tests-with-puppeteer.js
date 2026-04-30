const { spawn } = require('child_process');
const puppeteer = require('puppeteer');

(async () => {
  try {
    const browser = await puppeteer.launch({ headless: "new" });
    const execPath = browser.process().spawnfile || browser._process.spawnfile || browser._process.execPath || browser.process().execPath;
    // More reliable: use puppeteer.executablePath()
    const chromiumPath = puppeteer.executablePath();
    await browser.close();

    process.env.CHROME_BIN = chromiumPath;

    const cmd = process.platform === 'win32' ? 'npx.cmd' : 'npx';
    const args = ['ng', 'test', '--watch=false', '--browsers=ChromeHeadless', '--code-coverage=true'];

    const proc = spawn(cmd, args, { stdio: 'inherit', env: process.env });
    proc.on('close', code => process.exit(code));
  } catch (e) {
    console.error('Failed to launch puppeteer:', e);
    process.exit(1);
  }
})();
