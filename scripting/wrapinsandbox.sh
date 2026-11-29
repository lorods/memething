#!/bin/bash
bwrap \
  --ro-bind / / \
  --tmpfs /tmp \
  --dev /dev \
  --proc /proc \
  --bind ~/Devels/standalone-unrads/memething /tmp/tmpworkspacerepo \
  --bind /usr/lib/jvm/java-21-openjdk/bin /tmp/tmpworkspacerepo/java21openjdkbin \
  --chdir /tmp/tmpworkspacerepo \
  /bin/bash -c "agy --sandbox 2>/dev/null"
