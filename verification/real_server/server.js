'use strict';

const fs = require('fs');
const path = require('path');
const childProcess = require('child_process');
const { RconClient } = require('./rcon');

const sleep = (milliseconds) => new Promise((resolve) => setTimeout(resolve, milliseconds));

function readTail(filePath, maxLength = 4000) {
  try {
    const text = fs.readFileSync(filePath, 'utf8');
    return text.slice(-maxLength);
  } catch (error) {
    return '';
  }
}

class MinecraftServer {
  constructor(options) {
    this.options = options;
    this.serverDir = path.resolve(options.serverDir);
    this.javaHome = options.javaHome || '/home/andresq/.local/toolchains/jdk8';
    this.host = options.host || '127.0.0.1';
    this.rconPort = options.rconPort || 25575;
    this.rconPassword = options.rconPassword || 'redbird';
    this.timeoutMs = options.timeoutMs || 90000;
    this.shutdownTimeoutMs = options.shutdownTimeoutMs || 15000;
    this.logPath = path.resolve(options.logPath);
    this.process = null;
    this.rcon = null;
    this.logStream = null;
    this.spawnError = null;
  }

  buildCommand() {
    const java = path.join(this.javaHome, 'bin', 'java');
    const extras = (this.options.classpathExtra || []).map((entry) => path.resolve(this.serverDir, entry));
    if (extras.length > 0) {
      const classpath = ['server.jar', ...extras].join(':');
      const mainClass = this.options.mainClass || 'org.bukkit.craftbukkit.Main';
      return [java, '-Xms256M', '-Xmx1G', '-cp', classpath, mainClass, 'nogui'];
    }
    return [java, '-Xms256M', '-Xmx1G', '-jar', 'server.jar', 'nogui'];
  }

  async start() {
    fs.mkdirSync(path.dirname(this.logPath), { recursive: true });
    this.logStream = fs.createWriteStream(this.logPath, { flags: 'w' });
    const command = this.buildCommand();
    this.process = childProcess.spawn(command[0], command.slice(1), {
      cwd: this.serverDir,
      stdio: ['pipe', 'pipe', 'pipe']
    });
    this.process.on('error', (error) => {
      this.spawnError = error;
    });
    this.process.stdout.pipe(this.logStream);
    this.process.stderr.pipe(this.logStream);
    try {
      this.rcon = await this.waitForRcon();
    } catch (error) {
      await this.kill();
      throw error;
    }
    return this;
  }

  async waitForRcon() {
    const deadline = Date.now() + this.timeoutMs;
    let lastError = null;
    while (Date.now() < deadline) {
      if (this.spawnError) {
        throw new Error(`server spawn failed: ${this.spawnError.message}`);
      }
      if (this.process.exitCode !== null) {
        throw new Error(`server exited during startup with code ${this.process.exitCode}\n${readTail(this.logPath)}`);
      }
      try {
        return await RconClient.connect({
          host: this.host,
          port: this.rconPort,
          password: this.rconPassword,
          timeoutMs: 3000
        });
      } catch (error) {
        lastError = error;
        await sleep(200);
      }
    }
    throw new Error(`rcon did not become ready: ${lastError ? lastError.message : 'timeout'}`);
  }

  command(text) {
    return this.rcon.command(text);
  }

  async stop() {
    if (!this.process) {
      return { exitCode: null };
    }
    if (this.rcon) {
      try {
        await this.rcon.command('stop').catch(() => '');
      } finally {
        this.rcon.close();
        this.rcon = null;
      }
    }
    let exitCode = await this.waitForExit(this.shutdownTimeoutMs);
    if (exitCode === null) {
      this.process.kill('SIGKILL');
      exitCode = await this.waitForExit(5000);
    }
    this.endLogStream();
    return { exitCode: this.process.exitCode };
  }

  async kill() {
    if (!this.process) {
      return { exitCode: null };
    }
    if (this.rcon) {
      this.rcon.close();
      this.rcon = null;
    }
    this.process.stdin.end();
    if (this.process.exitCode === null) {
      this.process.kill('SIGKILL');
      await this.waitForExit(5000);
    }
    this.endLogStream();
    return { exitCode: this.process.exitCode };
  }

  endLogStream() {
    if (this.logStream) {
      this.logStream.end();
      this.logStream = null;
    }
  }

  waitForExit(timeoutMs) {
    if (this.process.exitCode !== null) {
      return Promise.resolve(this.process.exitCode);
    }
    return new Promise((resolve) => {
      const onExit = (code) => {
        clearTimeout(timer);
        resolve(code);
      };
      const timer = setTimeout(() => {
        this.process.removeListener('exit', onExit);
        resolve(null);
      }, timeoutMs);
      this.process.once('exit', onExit);
    });
  }
}

module.exports = { MinecraftServer, sleep, readTail };
