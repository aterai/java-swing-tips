#!/bin/sh
# PostToolUse hook: compile + static analysis for edited Java files.
# Runs: ant clean compile pmd checkstyle -Dbasedir=examples/<FOLDER>

input=$(cat)
file=$(printf '%s' "$input" | jq -r '.tool_input.file_path // .tool_response.filePath // empty')

case "$file" in
  *.java) ;;
  *) exit 0 ;;
esac

# Normalize Windows separators, then pick the directory just under examples/
path=$(printf '%s' "$file" | tr '\134' '/')
case "$path" in
  */examples/*) ;;
  *) exit 0 ;;
esac
folder=${path##*/examples/}
folder=${folder%%/*}
[ -n "$folder" ] || exit 0

root=${CLAUDE_PROJECT_DIR:-.}
cd "$root" || exit 0

out=$(ant clean compile pmd checkstyle "-Dbasedir=examples/$folder" 2>&1)
if [ $? -ne 0 ]; then
  # exit code 2 feeds stderr back to Claude so it can fix the code
  printf 'ant failed for examples/%s\n%s\n' "$folder" "$out" >&2
  exit 2
fi
printf 'ant OK: examples/%s\n' "$folder"
exit 0
