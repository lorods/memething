#!/bin/bash
bwrap \
  --ro-bind / / \
  --tmpfs /tmpworkspacerepo \
  --dev /dev \
  --proc /proc \
  --bind ~/Devels/standalone-unrads/memething /tmpworkspacerepo \
  --bind /usr/lib/jvm/java-21-openjdk/bin /tmpworkspacerepo/java21openjdkbin \
  --chdir /tmpworkspacerepo \
  /bin/bash -c "agy --sandbox"
