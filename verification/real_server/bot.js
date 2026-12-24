'use strict';

const EventEmitter = require('events');
const minecraftProtocol = require('minecraft-protocol');

function normalizeVersion(version) {
  if (version === '1.7.10' || version === '1.7') {
    return '1.7';
  }
  return version;
}

function stripFormatting(text) {
  return text.replace(/\u00a7[0-9a-fk-or]/gi, '');
}

function extractText(message) {
  if (message == null) {
    return '';
  }
  if (typeof message === 'string') {
    const trimmed = message.trim();
    if (trimmed.startsWith('{') || trimmed.startsWith('[') || trimmed.startsWith('"')) {
      try {
        return extractText(JSON.parse(trimmed));
      } catch (error) {
        return stripFormatting(message);
      }
    }
    return stripFormatting(message);
  }
  if (Array.isArray(message)) {
    return message.map(extractText).join('');
  }
  if (typeof message === 'object') {
    let output = typeof message.text === 'string' ? message.text : '';
    if (typeof message.translate === 'string') {
      output = message.translate + output;
    }
    if (Array.isArray(message.extra)) {
      output += message.extra.map(extractText).join('');
    }
    return stripFormatting(output);
  }
  return stripFormatting(String(message));
}

class PlayerBot extends EventEmitter {
  constructor(options) {
    super();
    this.options = options;
    this.host = options.host || '127.0.0.1';
    this.port = options.port || 25565;
    this.username = options.username || 'HarnessBot';
    this.version = normalizeVersion(options.version || '1.8.8');
    this.timeoutMs = options.timeoutMs || 15000;
    this.messages = [];
    this.sent = [];
    this.login = null;
    this.client = null;
  }

  connect() {
    return new Promise((resolve, reject) => {
      const client = minecraftProtocol.createClient({
        host: this.host,
        port: this.port,
        username: this.username,
        version: this.version,
        auth: 'offline',
        hideErrors: true
      });
      this.client = client;
      let settled = false;
      const timer = setTimeout(() => {
        if (!settled) {
          settled = true;
          reject(new Error(`login timeout after ${this.timeoutMs} ms`));
        }
      }, this.timeoutMs);
      const finish = (error) => {
        if (settled) {
          return;
        }
        settled = true;
        clearTimeout(timer);
        if (error) {
          reject(error);
        } else {
          resolve(this);
        }
      };
      client.on('login', (packet) => {
        this.login = packet;
        this.emit('login', packet);
        finish();
      });
      client.on('packet', (data, meta) => {
        if (!meta || meta.state !== 'play') {
          return;
        }
        if (meta.name === 'chat') {
          const text = extractText(data.message);
          const entry = {
            timestamp: new Date().toISOString(),
            raw: data.message,
            text,
            position: data.position,
            sender: data.sender
          };
          this.messages.push(entry);
          this.emit('chat', entry);
        }
        if (meta.name === 'kick_disconnect') {
          const reason = extractText(data.reason);
          this.emit('kick', reason);
          this.emit('disconnectReason', reason);
        }
      });
      client.on('error', (error) => {
        this.emit('error', error);
        finish(error);
      });
      client.on('end', (reason) => {
        this.emit('end', reason);
        finish(new Error(`connection ended before login: ${reason}`));
      });
    });
  }

  sendChat(message) {
    this.sent.push({ timestamp: new Date().toISOString(), message });
    this.client.write('chat', { message });
    return message;
  }

  waitForChat(predicate, timeoutMs, startIndex = 0) {
    const matches = (entry) => predicate(entry);
    for (let index = startIndex; index < this.messages.length; index += 1) {
      if (matches(this.messages[index])) {
        return Promise.resolve(this.messages[index]);
      }
    }
    return new Promise((resolve, reject) => {
      const timer = setTimeout(() => {
        this.removeListener('chat', listener);
        reject(new Error(`chat timeout after ${timeoutMs} ms`));
      }, timeoutMs);
      const listener = (entry) => {
        if (this.messages.indexOf(entry) < startIndex) {
          return;
        }
        if (matches(entry)) {
          clearTimeout(timer);
          this.removeListener('chat', listener);
          resolve(entry);
        }
      };
      this.on('chat', listener);
    });
  }

  disconnect(reason = 'harness disconnect') {
    if (!this.client) {
      return Promise.resolve();
    }
    return new Promise((resolve) => {
      const client = this.client;
      if (client.ended) {
        resolve();
        return;
      }
      const timer = setTimeout(() => {
        resolve();
      }, 2000);
      client.once('end', () => {
        clearTimeout(timer);
        resolve();
      });
      client.end(reason);
    });
  }
}

module.exports = { PlayerBot, extractText, normalizeVersion, stripFormatting };
