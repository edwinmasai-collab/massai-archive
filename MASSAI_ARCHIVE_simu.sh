#!/data/data/com.termux/files/usr/bin/bash
# MASSAI ARCHIVE PRO - kuifungua kwenye simu kupitia Termux (kama app)
# Edwin Brown Massai, Copyright (c) 2026. All rights reserved. Haters make us perfect
SRC="$(cd "$(dirname "$0")" && pwd)"; APP="$HOME/massai-archive"
command -v python >/dev/null || pkg install -y python
mkdir -p "$APP" && cp -r "$SRC"/index.html "$SRC"/sw.js "$SRC"/version.json "$SRC"/manifest.webmanifest "$SRC"/assets "$APP"/
cat > "$PREFIX/bin/archive" <<'EOS'
#!/data/data/com.termux/files/usr/bin/bash
if ! curl -s -m 2 http://127.0.0.1:8095/ >/dev/null 2>&1; then
  cd "$HOME/massai-archive" && nohup python -m http.server 8095 --bind 127.0.0.1 >/dev/null 2>&1 &
  sleep 1
fi
termux-open-url "http://127.0.0.1:8095/index.html"
EOS
chmod +x "$PREFIX/bin/archive"
grep -q "MASSAI-ARCHIVE" "$HOME/.bashrc" 2>/dev/null || printf '\n# MASSAI-ARCHIVE\n[ -z "$ARCHIVE_STARTED" ] && export ARCHIVE_STARTED=1 && archive\n' >> "$HOME/.bashrc"
echo "IMEKAMILIKA! MASSAI ARCHIVE PRO inafunguka. Kwenye Chrome: menyu (⋮) > Add to Home screen."
archive
