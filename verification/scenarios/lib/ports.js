'use strict';

const net = require('net');
const { sleep } = require('../../real_server/server');

function assertPortFree(port, host) {
  return new Promise((resolve, reject) => {
    const probe = net.createServer();
    const onError = (error) => {
      probe.removeListener('listening', onListening);
      reject(new Error(`port ${host}:${port} unavailable: ${error.code || error.message}`));
    };
    const onListening = () => {
      probe.removeListener('error', onError);
      probe.close(() => resolve());
    };
    probe.once('error', onError);
    probe.once('listening', onListening);
    probe.listen(port, host);
  });
}

function findFreePort(host) {
  return new Promise((resolve, reject) => {
    const probe = net.createServer();
    probe.once('error', reject);
    probe.listen(0, host, () => {
      const port = probe.address().port;
      probe.close((error) => {
        if (error) {
          reject(error);
        } else {
          resolve(port);
        }
      });
    });
  });
}

async function waitForPortsFree(host, ports, attempts = 25) {
  let lastError = null;
  for (let attempt = 0; attempt < attempts; attempt += 1) {
    try {
      for (const port of ports) {
        await assertPortFree(port, host);
      }
      return;
    } catch (error) {
      lastError = error;
      await sleep(200);
    }
  }
  throw lastError || new Error(`ports unavailable on ${host}`);
}

module.exports = { assertPortFree, findFreePort, waitForPortsFree };
