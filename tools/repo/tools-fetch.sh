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

# Eine Schicht aus ghcr.io verlangt auch fuer oeffentliche Images ein anonymes Token.
laden() {
	local url="$1" ziel="$2" repo token
	case "$url" in
	https://ghcr.io/v2/*/blobs/*)
		repo="${url#https://ghcr.io/v2/}"
		repo="${repo%/blobs/*}"
		token="$(curl -fsSL --retry 3 "https://ghcr.io/token?scope=repository:$repo:pull" |
			sed -n 's/.*"token":"\([^"]*\)".*/\1/p')"
		[ -n "$token" ] || return 1
		curl -fsSL --retry 3 -H "Authorization: Bearer $token" -o "$ziel" "$url"
		;;
	*) curl -fsSL --retry 3 -o "$ziel" "$url" ;;
	esac
}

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
	laden "$url" "$tmp/archiv" || die "$name: Abruf gescheitert"
	echo "$sum  $tmp/archiv" | sha256sum -c --status || die "$name: Pruefsumme passt nicht, nichts abgelegt"
	mkdir "$tmp/inhalt"
	# Die Archive mit Oberverzeichnis verlieren es; die Schicht von a-check hat keines.
	case "$name" in
	a-check) tar -xzf "$tmp/archiv" -C "$tmp/inhalt" ;;
	*) tar -xzf "$tmp/archiv" -C "$tmp/inhalt" --strip-components=1 ;;
	esac
	mv "$tmp/inhalt" "$dir"
	rm -rf "$tmp"
	tmp=""
done <"$root/tools/repo/tool-pins.txt"
