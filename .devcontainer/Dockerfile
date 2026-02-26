FROM mcr.microsoft.com/devcontainers/base:ubuntu24.04

RUN apt-get update \
  && DEBIAN_FRONTEND=noninteractive apt-get install -y --no-install-recommends curl software-properties-common gpg-agent \
  && curl -fsSL https://download.docker.com/linux/ubuntu/gpg | apt-key add - \
  && add-apt-repository -y "deb [arch=amd64] https://download.docker.com/linux/ubuntu $(lsb_release -cs) stable" \
  && add-apt-repository -y ppa:git-core/ppa \
  && apt-get update \
  && DEBIAN_FRONTEND=noninteractive apt-get install -y --no-install-recommends git docker-ce-cli \
  && DEBIAN_FRONTEND=noninteractive apt-get install -y --no-install-recommends \
    sudo nano unzip tzdata wget ca-certificates fontconfig locales p11-kit binutils \
  && DEBIAN_FRONTEND=noninteractive apt-get install -y --no-install-recommends \
    socat patch less htop net-tools iputils-ping dnsutils bash-completion openssh-server \
  && echo "en_US.UTF-8 UTF-8" >> /etc/locale.gen && locale-gen en_US.UTF-8 \
  && DEBIAN_FRONTEND=noninteractive apt-get purge -y --auto-remove software-properties-common \
  && apt-get clean && apt-get auto-clean && rm -rf /var/lib/apt/lists/*
RUN curl -fsSL https://github.com/asdf-vm/asdf/releases/download/v0.18.0/asdf-v0.18.0-linux-amd64.tar.gz | tar zxvf - -C /usr/local/bin \
  && echo ". <(asdf completion bash)" >> /etc/bash.bashrc
