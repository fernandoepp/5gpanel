FROM debian:bookworm
RUN apt-get update && apt-get install -y --no-install-recommends baresip-core libasound2-plugins && apt-get clean
RUN printf 'pcm.!default { type pulse }\nctl.!default { type pulse }\n' > /etc/asound.conf
