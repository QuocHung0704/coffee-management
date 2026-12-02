#!/usr/bin/env bash
# Stop hook: khi Claude định kết thúc lượt, compile dự án nếu có thay đổi trong src/ hoặc pom.xml.
# Compile lỗi -> exit 2 + in lỗi ra stderr -> Claude nhận lỗi và phải sửa tiếp.

input=$(cat)

# Tránh vòng lặp vô hạn: nếu Claude đang tiếp tục do chính hook này thì cho dừng.
if echo "$input" | grep -qE '"stop_hook_active"[[:space:]]*:[[:space:]]*true'; then
  exit 0
fi

cd "${CLAUDE_PROJECT_DIR:-.}" || exit 0

if [ -z "$(git status --porcelain -- src pom.xml 2>/dev/null)" ]; then
  exit 0
fi

if ! out=$(./mvnw -q compile 2>&1); then
  {
    echo "Compile THẤT BẠI. Sửa các lỗi sau trước khi kết thúc:"
    echo "$out" | grep -E "\[ERROR\]|error:" | head -20
  } >&2
  exit 2
fi

exit 0
