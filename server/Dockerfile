FROM python:3.11-slim
WORKDIR /app
COPY relay_server.py .
EXPOSE 10000 60001/udp 60002/udp 60003/udp 60004/udp 60005/udp
CMD ["python3", "-u", "relay_server.py"]
