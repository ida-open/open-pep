#!/usr/bin/env bash
# tools-fetch.sh — legt die Werkzeuge aus tools/repo/tool-pins.txt unter .harness/state/tools/<name>-<version> ab.
# Zusage: Ein Verzeichnis entsteht nur aus einem Archiv, dessen SHA-256 zum Pin passt; es erscheint erst vollstaendig.
# Grenze: Ein vorhandenes Verzeichnis gilt als abgelegt; seine gemeldete Version prueft `make environment-check`.
# Der Systempfad und andere Ablagen am Rechner bleiben unberuehrt. Braucht Netz, curl und tar.
set -euo pipefail

root="$(cd -P "${BASH_SOURCE[0]%/*}/../.." && pwd)"
home="$root/.harness/state/tools"
tmp=""
trap '[ -z "$tmp" ] || rm -rf "$tmp"' EXIT

die() {
	echo "tools-fetch: $*" >&2
	exit 1
}

[ "$(uname -sm)" = "Linux x86_64" ] || die "die Pins gelten fuer Linux x86_64, hier: $(uname -sm)"
mkdir -p "$home"
while IFS='|' read -r name version url sum; do
	case "$name" in '' | '#'*) continue ;; esac
	dir="$home/$name-$version"
	if [ -d "$dir" ]; then
		echo "tools-fetch: $name $version vorhanden"
		continue
	fi
	tmp="$(mktemp -d "$home/.tmp.XXXXXX")"
	echo "tools-fetch: $name $version laden"
	curl -fsSL --retry 3 -o "$tmp/archiv" "$url" || die "$name: Abruf gescheitert"
	echo "$sum  $tmp/archiv" | sha256sum -c --status || die "$name: Pruefsumme passt nicht, nichts abgelegt"
	mkdir "$tmp/inhalt"
	tar -xzf "$tmp/archiv" -C "$tmp/inhalt" --strip-components=1
	mv "$tmp/inhalt" "$dir"
	rm -rf "$tmp"
	tmp=""
done <"$root/tools/repo/tool-pins.txt"
