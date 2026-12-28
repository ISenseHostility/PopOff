#!/bin/sh
# generate-all.sh <folder with dumps/<version>.json and <version>.jar>: rewrites every heads.json.
cd "$(dirname "$0")" || exit 1
for pair in 1.20.1:1.20.1/heads 1.21.1:1.21.1/heads 26.1:26.x/heads/26.1 26.2:26.x/heads/26.2 26.3:26.x/heads/26.3 26.4.1:26.x/heads/26.4; do
	python3 -B generate.py "$1/dumps/${pair%%:*}.json" "$1/${pair%%:*}.jar" "../${pair#*:}.json" || exit 1
done
