#!/usr/bin/env bash
# usage: fetch.sh <folder>, writes the latest Phigros++ release's libphigrospp.so, discord's sdk (libdiscord_partner_sdk.so
# and discord.dex, which releases before it lack) and GAMES there, once its manifest (phigrospp.installer, see
# Release.java) is signed by the key of release.pub and the files are the ones it names
set -euo pipefail
HERE=$(dirname "$(dirname "$(realpath "$0")")")
OUT=${1:?usage: fetch.sh <folder>}
DOWNLOAD=https://github.com/ggmolly/PhigrosPlusPlus/releases/latest/download
mkdir -p "$OUT"
curl -fsSL -o "$OUT/phigrospp.installer" "$DOWNLOAD/phigrospp.installer"
rm -f "$OUT/libdiscord_partner_sdk.so" "$OUT/discord.dex"
curl -fsSL -o "$OUT/libphigrospp.so" "$DOWNLOAD/libphigrospp.so"
if grep -aq '^sdk ' "$OUT/phigrospp.installer"; then
  curl -fsSL -o "$OUT/libdiscord_partner_sdk.so" "$DOWNLOAD/libdiscord_partner_sdk.so"
  curl -fsSL -o "$OUT/discord.dex" "$DOWNLOAD/discord.dex"
fi
node -e '
  const crypto = require("crypto"), fs = require("fs");
  const [trusted, out] = process.argv.slice(1);
  const signed = fs.readFileSync(`${out}/phigrospp.installer`);
  const spki = Buffer.concat([Buffer.from("302a300506032b6570032100", "hex"), Buffer.from(fs.readFileSync(trusted, "ascii").trim(), "hex")]);
  const key = crypto.createPublicKey({ key: spki, format: "der", type: "spki" });
  if (!crypto.verify(null, signed.subarray(64), key, signed.subarray(0, 64))) throw new Error("the release isnt signed by release.pub");
  const fields = Object.fromEntries(signed.subarray(64).toString().trim().split("\n").map((l) => [l.slice(0, l.indexOf(" ")), l.slice(l.indexOf(" ") + 1)]));
  const check = (name, field) => {
    const [hash, size] = field.split(" "), data = fs.readFileSync(`${out}/${name}`);
    if (data.length !== Number(size) || crypto.createHash("sha256").update(data).digest("hex") !== hash) throw new Error(`${name} isnt the release one`);
  };
  check("libphigrospp.so", fields.lib);
  if (fields.sdk) {
    check("libdiscord_partner_sdk.so", fields.sdk);
    check("discord.dex", fields.dex);
  }
  fs.writeFileSync(`${out}/GAMES`, fields.games.split(" ").join("\n") + "\n");
  console.log(`release patch: Phigros++ ${fields.version} for Phigros ${fields.games}`);
' "$HERE/release.pub" "$OUT"
