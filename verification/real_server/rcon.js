'use strict';

const net = require('net');

const AUTH_PACKET = 3;
const COMMAND_PACKET = 2;
const RESPONSE_PACKET = 0;
const DRAIN_TIMEOUT = 100;

function encodePacket(requestId, packetType, body) {
  const payloadLength = 10 + Buffer.byteLength(body, 'utf8');
  const buffer = Buffer.alloc(4 + payloadLength);
  buffer.writeInt32LE(payloadLength, 0);
  buffer.writeInt32LE(requestId, 4);
  buffer.writeInt32LE(packetType, 8);
  buffer.write(body, 12, 'utf8');
  buffer.writeUInt16LE(0, 12 + Buffer.byteLength(body, 'utf8'));
  return buffer;
}

class RconClient {
  constructor(socket, timeoutMs) {
    this.socket = socket;
    this.timeoutMs = timeoutMs;
    this.requestId = 0;
    this.pending = Buffer.alloc(0);
    this.frames = [];
    this.waiters = [];
    this.closed = false;
    this.closeError = null;
    socket.on('data', (chunk) => this.handleData(chunk));
    socket.on('error', (error) => this.handleClose(error));
    socket.on('close', () => this.handleClose(new Error('rcon connection closed')));
  }

  static connect(options) {
    const { host, port, password, timeoutMs = 20000 } = options;
    return new Promise((resolve, reject) => {
      const socket = net.createConnection({ host, port });
      const connectTimer = setTimeout(() => {
        socket.destroy();
        reject(new Error(`rcon connect timeout on ${host}:${port}`));
      }, timeoutMs);
      socket.once('connect', () => {
        clearTimeout(connectTimer);
        const client = new RconClient(socket, timeoutMs);
        client.authenticate(password).then(() => resolve(client), (error) => {
          socket.destroy();
          reject(error);
        });
      });
      socket.once('error', (error) => {
        clearTimeout(connectTimer);
        reject(error);
      });
    });
  }

  authenticate(password) {
    const requestId = ++this.requestId;
    this.write(requestId, AUTH_PACKET, password);
    return this.readFrame().then((frame) => {
      if (frame === null) {
        throw new Error('rcon authentication timeout');
      }
      if (frame.requestId === -1 || frame.packetType !== 2) {
        throw new Error('rcon authentication failed');
      }
      return frame;
    });
  }

  async command(text) {
    const requestId = ++this.requestId;
    this.write(requestId, COMMAND_PACKET, text);
    const chunks = [];
    let frame = await this.readFrame(this.timeoutMs);
    if (frame === null) {
      throw new Error('rcon response timeout');
    }
    while (frame.requestId !== requestId && frame.requestId !== -1) {
      frame = await this.readFrame(this.timeoutMs);
      if (frame === null) {
        throw new Error('rcon response timeout');
      }
    }
    if (frame.requestId === -1) {
      throw new Error('rcon authentication rejected');
    }
    chunks.push(frame.body);
    while (true) {
      let next = null;
      try {
        next = await this.readFrame(DRAIN_TIMEOUT);
      } catch (error) {
        if (this.closed) {
          break;
        }
        throw error;
      }
      if (next === null) {
        break;
      }
      if (next.requestId !== requestId) {
        if (next.requestId !== -1) {
          this.frames.unshift(next);
        }
        break;
      }
      chunks.push(next.body);
    }
    return chunks.join('');
  }

  close() {
    if (!this.socket.destroyed) {
      this.socket.destroy();
    }
  }

  write(requestId, packetType, body) {
    this.socket.write(encodePacket(requestId, packetType, body));
  }

  readFrame(timeoutMs = this.timeoutMs) {
    if (this.frames.length > 0) {
      return Promise.resolve(this.frames.shift());
    }
    if (this.closed) {
      return Promise.reject(this.closeError || new Error('rcon connection closed'));
    }
    return new Promise((resolve, reject) => {
      const timer = setTimeout(() => {
        this.removeWaiter(waiter);
        resolve(null);
      }, timeoutMs);
      const waiter = { resolve, reject, timer };
      this.waiters.push(waiter);
    });
  }

  removeWaiter(waiter) {
    const index = this.waiters.indexOf(waiter);
    if (index >= 0) {
      this.waiters.splice(index, 1);
    }
  }

  handleData(chunk) {
    this.pending = Buffer.concat([this.pending, chunk]);
    while (this.pending.length >= 4) {
      const size = this.pending.readInt32LE(0);
      if (size < 10 || size > 65536) {
        this.handleClose(new Error(`invalid rcon frame size ${size}`));
        return;
      }
      if (this.pending.length < 4 + size) {
        return;
      }
      const payload = this.pending.subarray(4, 4 + size);
      this.pending = this.pending.subarray(4 + size);
      const frame = {
        requestId: payload.readInt32LE(0),
        packetType: payload.readInt32LE(4),
        body: payload.subarray(8, size - 2).toString('utf8')
      };
      if (this.waiters.length > 0) {
        const waiter = this.waiters.shift();
        clearTimeout(waiter.timer);
        waiter.resolve(frame);
      } else {
        this.frames.push(frame);
      }
    }
  }

  handleClose(error) {
    if (this.closed) {
      return;
    }
    this.closed = true;
    this.closeError = error;
    while (this.waiters.length > 0) {
      const waiter = this.waiters.shift();
      clearTimeout(waiter.timer);
      waiter.reject(error);
    }
  }
}

module.exports = { RconClient };
