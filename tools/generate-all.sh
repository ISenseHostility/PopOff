#!/bin/sh
# generate-all.sh <folder>: rewrites every heads.json. For every version, the folder has dumps/<version>.json (made with
# dump/dump.gradle), <version>.jar (the client of the game) and mods/<version>/ (the jars of the other mods).
cd "$(dirname "$0")" || exit 1
for pair in 1.20.1:1.20.1/heads 1.21.1:1.21.1/heads 26.1:26.x/heads/26.1 26.2:26.x/heads/26.2 26.3:26.x/heads/26.3 26.4.1:26.x/heads/26.4; do
	version="${pair%%:*}"
	python3 -B generate.py "$1/dumps/$version.json" "$1/$version.jar" "$1/mods/$version" "../${pair#*:}.json" || exit 1
done
