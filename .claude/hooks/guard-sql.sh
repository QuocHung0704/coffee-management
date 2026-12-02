#!/usr/bin/env bash
# PreToolUse hook (Bash): chặn sqlcmd chạy câu lệnh làm thay đổi dữ liệu/cấu trúc trực tiếp bằng -Q.
# Muốn đổi DB: viết file docs/sql/NNN_*.sql rồi chạy bằng -i (Claude Code sẽ hỏi người dùng trước).

input=$(cat)

if ! echo "$input" | grep -qi 'sqlcmd'; then
  exit 0
fi

if echo "$input" | grep -qiE '\b(DROP|DELETE|TRUNCATE|UPDATE|INSERT|ALTER|CREATE|EXEC|MERGE)\b' \
   && ! echo "$input" | grep -qiE '\-i[[:space:]]+"?docs/sql/'; then
  echo "Bị chặn: không chạy SQL thay đổi dữ liệu trực tiếp. Hãy viết migration vào docs/sql/NNN_mo_ta.sql để người dùng duyệt, rồi chạy bằng sqlcmd -i." >&2
  exit 2
fi

exit 0
