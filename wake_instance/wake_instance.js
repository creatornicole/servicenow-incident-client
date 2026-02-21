const { chromium } = require('playwright');

(async () => {
  const instanceUrl = `https://${process.env.MAX_SN_INSTANCE}.service-now.com`;

  const wakeTriggerUrl = `https://clabs.service-now.com/sp/?id=wake_instance&sysparm_instance=${instanceUrl.replace('https://', '')}`;

  const browser = await chromium.launch({ headless: true, slowMo: 100 });
  const page = await browser.newPage();

  try {
    console.log(`Goto Wake URL...`);
    await page.goto(wakeTriggerUrl, { waitUntil: 'domcontentloaded', timeout: 60000 });

    await page.waitForTimeout(10000);

    const maxWaitMs = 1000 * 60 * 60; // 60 Minuten
    const pollIntervalMs = 1000 * 60 * 2;     // alle 2min prüfen
    const start = Date.now();

    let isAwake = false;

    while (!isAwake) {
      if (Date.now() - start > maxWaitMs) {
        throw new Error('Instance didnt wake up in time');
      }

      try {
        const response = await page.goto(instanceUrl, {
          waitUntil: 'domcontentloaded',
          timeout: 30000
        });

        const status = response?.status() || 0;
        const body = await page.content();

        if (
          status === 200 &&
          !body.includes('Your instance is hibernating')
        ) {
          isAwake = true;
          console.log('Instance is akwake!');
          break;
        }

        console.log('Instance is still sleeping...');
      } catch (err) {
        console.log('Instance is still not responding...');
      }

      await page.waitForTimeout(pollIntervalMs);
    }
  } catch (error) {
    console.error('error', error);
  } finally {
    await browser.close();
  }
})();
