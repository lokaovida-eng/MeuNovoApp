#!/usr/bin/env python3
"""
Rádio PTT Nextel Pro - Servidor de Relay de Voz PTT Global (UDP Relay + Render Health Check)
Este servidor recebe pacotes de voz PCM 16kHz dos operadores (3G/4G/5G/Wi-Fi)
e os retransmite instantaneamente para todos no mesmo canal tático.

Canais UDP:
  Porta 60001: CH-01 MILITAR
  Porta 60002: CH-02 TÁTICO
  Porta 60003: CH-03 OPERAÇÕES
  Porta 60004: CH-04 COMANDO
  Porta 60005: CH-05 VIP 🔒

HTTP Health Check:
  Porta $PORT (Padrão Render 10000) -> 200 OK
"""

import os
import socket
import threading
from http.server import HTTPServer, BaseHTTPRequestHandler

HOST = '0.0.0.0'
CHANNEL_PORTS = {
    "CH-01 MILITAR": 60001,
    "CH-02 TÁTICO": 60002,
    "CH-03 OPERAÇÕES": 60003,
    "CH-04 COMANDO": 60004,
    "CH-05 VIP 🔒": 60005
}

class HealthCheckHandler(BaseHTTPRequestHandler):
    def do_GET(self):
        self.send_response(200)
        self.send_header('Content-type', 'text/plain; charset=utf-8')
        self.end_headers()
        self.wfile.write(b"R\xc3\xa1dio PTT Nextel Pro Relay Server 24/7 LIVE OK")

    def log_message(self, format, *args):
        pass

class GlobalPttRelayServer:
    def __init__(self, host=HOST):
        self.host = host

    def start_http_health_check(self):
        port = int(os.environ.get("PORT", 10000))
        try:
            httpd = HTTPServer((self.host, port), HealthCheckHandler)
            print(f"[✓] Render HTTP Health Check ativo na porta {port}")
            httpd.serve_forever()
        except Exception as e:
            print(f"[!] Erro no HTTP Health Check (Porta {port}): {e}")

    def start_channel_server(self, channel_name, port):
        sock = socket.socket(socket.AF_INET, socket.SOCK_DGRAM)
        sock.setsockopt(socket.SOL_SOCKET, socket.SO_REUSEADDR, 1)
        sock.bind((self.host, port))
        print(f"[*] Canal [{channel_name}] ativo na porta UDP {port}")

        clients = set()

        while True:
            try:
                data, addr = sock.recvfrom(4096)
                if addr not in clients:
                    clients.add(addr)
                    print(f"[+] Operador PTT conectado em [{channel_name}] (Porta {port}): {addr}")

                # Retransmite voz PTT em tempo real para todos os outros operadores no canal
                for client in list(clients):
                    if client != addr:
                        try:
                            sock.sendto(data, client)
                        except Exception:
                            clients.remove(client)
            except Exception as e:
                print(f"[!] Erro no canal {channel_name} ({port}): {e}")

    def run(self):
        print("==================================================")
        print("📻 RÁDIO PTT NEXTEL PRO - SERVIDOR DE RELAY GLOBAL")
        print("==================================================")
        threads = []

        # Thread HTTP para aprovação no Render.com
        t_http = threading.Thread(target=self.start_http_health_check, daemon=True)
        t_http.start()

        # Threads UDP para os 5 canais táticos
        for channel_name, port in CHANNEL_PORTS.items():
            t = threading.Thread(target=self.start_channel_server, args=(channel_name, port), daemon=True)
            t.start()
            threads.append(t)

        print("[✓] Todos os 5 canais táticos e o Health Check foram ativados!")
        for t in threads:
            t.join()

if __name__ == '__main__':
    server = GlobalPttRelayServer()
    server.run()
