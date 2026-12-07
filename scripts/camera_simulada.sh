#!/bin/sh
# Càmera simulada: imatge de prova amb l'hora real (ms) sobreimpresa, per mesurar el retard.
URL=${1:?ús: camera_simulada.sh rtsp://IP:8554/prova [taxa, p.ex. 3M]}
TAXA=${2:-3M}
# segons des de mitjanit (hora local) que cal restar a l'hora Unix: l'hora del vídeo és la del rellotge
OFF=$(( $(date +%s) - $(date -d "$(date +%F) 00:00:00" +%s) - $(date +%s) ))
case "$URL" in srt://*) FMT="-f mpegts" ;; rtmp://*) FMT="-f flv" ;; *) FMT="-f rtsp -rtsp_transport ${RTSP_TRANSPORT:-udp} -pkt_size 1200" ;; esac
exec ffmpeg -hide_banner -loglevel error -re -readrate_initial_burst 0 \
  -f lavfi -i testsrc2=size=1280x720:rate=30 \
  -vf "settb=1/1000,setpts='RTCTIME/1000',drawtext=text='%{pts\:hms\:$OFF}':fontsize=72:fontcolor=white:box=1:boxcolor=black@0.7:x=40:y=40" \
  -c:v libx264 -preset veryfast -tune zerolatency -b:v "$TAXA" -maxrate "$TAXA" -bufsize "$TAXA" -g 30 $FMT "$URL"
