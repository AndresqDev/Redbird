'use strict';

const fs = require('fs');
const path = require('path');
const { PlayerBot } = require('./bot');
const { sleep } = require('./server');
const { RconClient } = require('./rcon');

function parseArgs(argv) {
  const options = {
    host: '127.0.0.1',
    port: 25570,
    username: 'HarnessBot',
    version: '1.8.8',
    commands: [],
    rconCommands: [],
    rconPort: 25575,
    rconPassword: 'redbird',
    settleMs: 500,
    timeoutMs: 10000,
    stopServer: false,
    tracePath: null
  };
  const args = argv.slice();
  while (args.length > 0) {
    const key = args.shift();
    const value = () => {
      if (args.length === 0) {
        throw new Error(`missing value for ${key}`);
      }
      return args.shift();
    };
    switch (key) {
      case '--host':
        options.host = value();
        break;
      case '--port':
        options.port = Number(value());
        break;
      case '--username':
        options.username = value();
        break;
      case '--version':
        options.version = value();
        break;
      case '--command':
        options.commands.push(value());
        break;
      case '--rcon-command':
        options.rconCommands.push(value());
        break;
      case '--rcon-port':
        options.rconPort = Number(value());
        break;
      case '--rcon-password':
        options.rconPassword = value();
        break;
      case '--settle-ms':
        options.settleMs = Number(value());
        break;
      case '--timeout-ms':
        options.timeoutMs = Number(value());
        break;
      case '--stop-server':
        options.stopServer = true;
        break;
      case '--trace':
        options.tracePath = path.resolve(value());
        break;
      default:
        throw new Error(`unknown option ${key}`);
    }
  }
  return options;
}

async function main() {
  const options = parseArgs(process.argv.slice(2));
  const bot = new PlayerBot({
    host: options.host,
    port: options.port,
    username: options.username,
    version: options.version,
    timeoutMs: options.timeoutMs
  });
  const trace = {
    runtime: {
      node: process.version,
      minecraftProtocol: require('minecraft-protocol/package.json').version
    },
    options,
    login: null,
    commands: [],
    messages: [],
    rconResponses: {}
  };
  let failure = null;
  try {
    await bot.connect();
    await sleep(options.settleMs);
    trace.login = bot.login;
    const predicate = (entry) => entry.text.trim().length > 0 && !entry.text.includes(`<${options.username}>`);
    for (const command of options.commands) {
      const startIndex = bot.messages.length;
      bot.sendChat(command);
      try {
        await bot.waitForChat(predicate, options.timeoutMs, startIndex);
      } catch (error) {
        await sleep(0);
      }
      await sleep(options.settleMs);
      const responses = bot.messages.slice(startIndex).filter(predicate).map((entry) => entry.text);
      trace.commands.push({
        command,
        responded: responses.length > 0,
        response: responses.join('\n'),
        responses
      });
    }
    await sleep(options.settleMs);
    await bot.disconnect();
  } catch (error) {
    failure = error;
  } finally {
    await bot.disconnect('harness cleanup').catch(() => {});
  }
  if (options.rconCommands.length > 0 || options.stopServer) {
    const rcon = await RconClient.connect({
      host: options.host,
      port: options.rconPort,
      password: options.rconPassword,
      timeoutMs: options.timeoutMs
    });
    try {
      for (const command of options.rconCommands) {
        trace.rconResponses[command] = await rcon.command(command);
      }
      if (options.stopServer) {
        trace.rconResponses.stop = await rcon.command('stop').catch((error) => error.message);
      }
    } finally {
      rcon.close();
    }
  }
  trace.sent = bot.sent;
  trace.messages = bot.messages;
  if (options.tracePath) {
    fs.mkdirSync(path.dirname(options.tracePath), { recursive: true });
    fs.writeFileSync(options.tracePath, JSON.stringify(trace, null, 2));
  }
  console.log(JSON.stringify(trace, null, 2));
  if (failure) {
    console.error(failure.message);
    process.exitCode = 1;
  }
}

main().catch((error) => {
  console.error(error.stack || error.message);
  process.exitCode = 1;
});
