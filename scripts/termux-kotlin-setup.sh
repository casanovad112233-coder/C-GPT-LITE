#!/data/data/com.termux/files/usr/bin/bash
set -euo pipefail

if ! command -v pkg >/dev/null 2>&1; then
  echo "This script must be run inside Termux." >&2
  exit 1
fi

echo "== Update Termux package indexes =="
pkg update

echo "== Install Kotlin compiler and Jansi compatibility library =="
if ! pkg install -y kotlin libjansi; then
  echo
  echo "Kotlin package installation failed. Check the configured Termux repositories:"
  pkg search kotlin || true
  echo "Use a current Termux build and its official package repositories; do not install Debian/Ubuntu packages here."
  exit 1
fi

if ! command -v java >/dev/null 2>&1; then
  echo "Java runtime not found; installing OpenJDK 17."
  pkg install -y openjdk-17
fi

shell_name="$(basename "${SHELL:-bash}")"
case "$shell_name" in
  zsh) rc_file="$HOME/.zshrc" ;;
  *) rc_file="$HOME/.bashrc" ;;
esac

marker="# C-GPT-LITE Termux Kotlin/Jansi compatibility"
if ! grep -Fq "$marker" "$rc_file" 2>/dev/null; then
  cat >> "$rc_file" <<'EOF'

# C-GPT-LITE Termux Kotlin/Jansi compatibility
# Termux ARM64 may otherwise try to load a glibc-only Jansi native library.
kotlinc() {
  command kotlinc -J-Dlibrary.jansi.path="$PREFIX/lib/jansi" "$@"
}
EOF
fi

# Apply the compatibility function in this setup process as well.
kotlinc() {
  command kotlinc -J-Dlibrary.jansi.path="$PREFIX/lib/jansi" "$@"
}

echo
echo "== Tool versions =="
java -version
kotlinc -version

echo
echo "== Compile and run a Kotlin smoke test =="
tmp_dir="$(mktemp -d)"
trap 'rm -rf "$tmp_dir"' EXIT
cat > "$tmp_dir/Hello.kt" <<'EOF'
fun main() {
    println("C~GPT-LITE Kotlin toolchain is ready.")
}
EOF
kotlinc "$tmp_dir/Hello.kt" -include-runtime -d "$tmp_dir/hello.jar"
java -jar "$tmp_dir/hello.jar"

echo
echo "Success. Restart Termux or run: source $rc_file"
echo "This installs the Kotlin/JVM compiler, not the Android SDK or Android Gradle build tools."
