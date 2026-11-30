"""Loads a Java agent jar into a running HotSpot JVM with the JDK's attach protocol (the HMI has no JDK).

Usage, as the JVM's own user: python3 attach.py <pid> <agent.jar> [agent-args]
Prints the JVM's answer: "0 | return code: 0" when the agent loaded.
"""
import os
import signal
import socket
import sys
import time

pid = int(sys.argv[1])
jar = sys.argv[2]
opts = sys.argv[3] if len(sys.argv) > 3 else ""
sock_path = "/tmp/.java_pid%d" % pid

if not os.path.exists(sock_path):
    attach_file = "/proc/%d/cwd/.attach_pid%d" % (pid, pid)
    try:
        open(attach_file, "w").close()
    except OSError:
        attach_file = "/tmp/.attach_pid%d" % pid
        open(attach_file, "w").close()
    os.kill(pid, signal.SIGQUIT)
    deadline = time.time() + 10
    while not os.path.exists(sock_path) and time.time() < deadline:
        time.sleep(0.1)
    try:
        os.remove(attach_file)
    except OSError:
        pass
    if not os.path.exists(sock_path):
        sys.exit("the JVM %d did not open its attach socket in 10 s" % pid)

s = socket.socket(socket.AF_UNIX, socket.SOCK_STREAM)
s.settimeout(30)
s.connect(sock_path)
arg = jar + ("=" + opts if opts else "")
s.sendall(b"1\0load\0instrument\0false\0" + arg.encode() + b"\0")
answer = b""
while True:
    chunk = s.recv(4096)
    if not chunk:
        break
    answer += chunk
print(answer.decode(errors="replace").strip().replace("\n", " | "))
