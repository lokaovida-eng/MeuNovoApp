#!/usr/bin/env python3
"""
Rádio PTT Nextel Pro - Servidor WebSocket de Voz PTT Global (Render 24/7)
Rotas por canal: /ch1, /ch2, /ch3, /ch4, /ch5
Servidor escuta em 0.0.0.0:$PORT e transmite quadros binários de voz PCM entre os operadores.
"""

import asyncio
import os
import websockets

CHANNEL_ROUTES = {
    "/ch1": "CH-01 MILITAR",
    "/ch2": "CH-02 TÁTICO",
    "/ch3": "CH-03 OPERAÇÕES",
    "/ch4": "CH-04 COMANDO",
    "/ch5": "CH-05 VIP 🔒"
}

# Clientes conectados agrupados por rota
connected_clients = {route: set() for route in CHANNEL_ROUTES.keys()}

async def handler(websocket):
    route = websocket.request.path.rstrip("/")
    if not route or route not in CHANNEL_ROUTES:
        route = "/ch1"

    channel_name = CHANNEL_ROUTES.get(route, "CH-01 MILITAR")
    connected_clients[route].add(websocket)
    print(f"[+] Novo operador conectado em [{channel_name}] (Rota: {route}) | Conectados: {len(connected_clients[route])}")

    try:
        async for message in websocket:
            # Retransmite áudio/mensagens binárias de voz para todos no mesmo canal (exceto o próprio remetente)
            listeners = list(connected_clients[route])
            for target in listeners:
                if target != websocket:
                    try:
                        await target.send(message)
                    except Exception:
                        connected_clients[route].discard(target)
    except websockets.exceptions.ConnectionClosed:
        pass
    finally:
        connected_clients[route].discard(websocket)
        print(f"[-] Operador desconectado de [{channel_name}] (Rota: {route})")

async def main():
    port = int(os.environ.get("PORT", 10000))
    print("==================================================")
    print("📻 RÁDIO PTT NEXTEL PRO - SERVIDOR WEBSOCKET GLOBAL 24/7")
    print("==================================================")
    print(f"[*] Servidor WebSocket escutando na porta {port}...")

    async with websockets.serve(handler, "0.0.0.0", port):
        await asyncio.Future()  # Executa para sempre

if __name__ == "__main__":
    asyncio.run(main())
