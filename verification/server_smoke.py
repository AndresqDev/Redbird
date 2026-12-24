#!/usr/bin/env python3
import argparse
import pathlib
import shutil
import socket
import struct
import subprocess
import sys
import time


class RconClient:
    def __init__(self, host, port, password, timeout=20.0):
        self.sock = socket.create_connection((host, port), timeout=3.0)
        self.sock.settimeout(timeout)
        self.request_id = 0
        self._send(3, password)
        response_id, response_type, _ = self._read()
        if response_type != 2 or response_id == -1:
            raise RuntimeError("rcon authentication failed")

    def close(self):
        self.sock.close()

    def command(self, command):
        self.request_id += 1
        request_id = self.request_id
        self._send(2, command)
        chunks = []
        while True:
            response_id, _, body = self._read()
            chunks.append(body)
            if response_id == request_id:
                return "".join(chunks)

    def _send(self, packet_type, body):
        payload = struct.pack("<ii", self.request_id, packet_type) + body.encode("utf-8") + b"\x00\x00"
        self.sock.sendall(struct.pack("<i", len(payload)) + payload)

    def _read_exact(self, size):
        data = b""
        while len(data) < size:
            chunk = self.sock.recv(size - len(data))
            if not chunk:
                raise ConnectionError("rcon connection closed")
            data += chunk
        return data

    def _read(self):
        size = struct.unpack("<i", self._read_exact(4))[0]
        payload = self._read_exact(size)
        response_id, response_type = struct.unpack("<ii", payload[:8])
        return response_id, response_type, payload[8:-2].decode("utf-8", errors="replace")


def wait_for_rcon(host, port, password, process, timeout):
    deadline = time.monotonic() + timeout
    last_error = None
    while time.monotonic() < deadline:
        if process.poll() is not None:
            raise RuntimeError(f"server exited during startup with code {process.returncode}")
        try:
            return RconClient(host, port, password)
        except (OSError, ConnectionError, RuntimeError) as error:
            last_error = error
            time.sleep(0.5)
    raise RuntimeError(f"rcon did not become ready: {last_error}")


def run(args):
    server_dir = pathlib.Path(args.server_dir).resolve()
    plugin_jar = pathlib.Path(args.plugin_jar).resolve()
    plugins_dir = server_dir / "plugins"
    plugins_dir.mkdir(parents=True, exist_ok=True)
    if args.clean:
        shutil.rmtree(plugins_dir / "Lazarus", ignore_errors=True)
    shutil.copy2(plugin_jar, plugins_dir / plugin_jar.name)
    log_path = server_dir / args.log_name
    java = str(pathlib.Path(args.java_home) / "bin" / "java")
    extras = [str(pathlib.Path(extra).resolve()) for extra in args.classpath_extra]
    if extras:
        classpath = ":".join(["server.jar"] + extras)
        main_class = args.server_main_class or "org.bukkit.craftbukkit.Main"
        command = [java, "-Xms256M", "-Xmx1G", "-cp", classpath, main_class, "nogui"]
    else:
        command = [java, "-Xms256M", "-Xmx1G", "-jar", "server.jar", "nogui"]
    with log_path.open("wb") as log_file:
        process = subprocess.Popen(command, cwd=server_dir, stdin=subprocess.PIPE, stdout=log_file, stderr=subprocess.STDOUT)
        rcon = None
        responses = {}
        try:
            rcon = wait_for_rcon(args.host, args.rcon_port, args.rcon_password, process, args.timeout)
            for name, text in args.commands:
                responses[name] = rcon.command(text)
            time.sleep(args.settle_seconds)
            rcon.command("stop")
            process.wait(timeout=args.timeout)
        finally:
            if rcon is not None:
                rcon.close()
            if process.poll() is None:
                process.kill()
                process.wait(timeout=10)
    log_text = log_path.read_text(encoding="utf-8", errors="replace")
    enabled = "Enabled. Took" in log_text or "enabled. Took" in log_text
    print(log_text[-3000:])
    for name, text in responses.items():
        print(f"--- {name} ---")
        print(text.strip())
    if not enabled:
        print("plugin enabled marker not found", file=sys.stderr)
        return 1
    if process.returncode != 0:
        print(f"server exited with code {process.returncode}", file=sys.stderr)
        return 1
    return 0


def parse_command(value):
    name, separator, text = value.partition("=")
    if not separator:
        raise argparse.ArgumentTypeError("command must use name=text")
    return name, text


def main():
    parser = argparse.ArgumentParser()
    parser.add_argument("--server-dir", required=True)
    parser.add_argument("--plugin-jar", required=True)
    parser.add_argument("--java-home", default="/home/andresq/.local/toolchains/jdk8")
    parser.add_argument("--host", default="127.0.0.1")
    parser.add_argument("--rcon-port", type=int, default=25575)
    parser.add_argument("--rcon-password", default="redbird")
    parser.add_argument("--timeout", type=float, default=90.0)
    parser.add_argument("--settle-seconds", type=float, default=1.0)
    parser.add_argument("--log-name", default="smoke.log")
    parser.add_argument("--classpath-extra", action="append", default=[])
    parser.add_argument("--server-main-class")
    parser.add_argument("--clean", action="store_true")
    parser.add_argument("--command", dest="commands", action="append", type=parse_command, default=[])
    return run(parser.parse_args())


if __name__ == "__main__":
    raise SystemExit(main())
