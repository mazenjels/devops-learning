#!/bin/sh

exec bash -c 'echo > /dev/tcp/127.0.0.1/8080' 2>/dev/null
