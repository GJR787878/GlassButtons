#!/usr/bin/env python3
"""列出 :liquid-compose 的公开 API，供 AI / 人快速核对接口面。

用法:
    python3 tools/api_surface.py            # 打印全部公开符号
    python3 tools/api_surface.py --check    # 只统计数量，用于 CI 里防误删

扫描规则（刻意保持简单、可预期）:
- 只看 liquid-compose/.../component 下的 .kt（内部实现包 liquid/ animation/ 不算接入面）
- 收集顶层 public 声明: fun / suspend 扩展 fun / data class / class / sealed / enum / val / const val
- 跳过 private / internal / 缩进在文件内部的成员（这里只关心顶层与类级公开成员）
"""
import pathlib
import re
import sys

ROOT = pathlib.Path(__file__).resolve().parents[1]
SRC = ROOT / "liquid-compose/src/main/java/com/gjr/liquid/component"

PATTERNS = [
    re.compile(r"^(?:@\w+\s*)?(?:data |sealed |enum |abstract )?(?:class|interface|object)\s+(\w+)"),
    # suspend 扩展函数（如 ScrollState.smoothScrollTo）也是接入面，别漏
    re.compile(r"^(?:@\w+\s*)?(?:suspend\s+)?fun\s+(?:[\w.<>]+\.)?(\w+)\s*\("),
    re.compile(r"^(?:const\s+)?val\s+(\w+)"),
]

PRIVATE = re.compile(r"^\s*(private|internal)\b")
COMPOSABLE = re.compile(r"^@Composable\s*$")


def main() -> int:
    entries = []
    for path in sorted(SRC.glob("*.kt")):
        lines = path.read_text(encoding="utf-8").splitlines()
        last_annotations = []
        for i, line in enumerate(lines):
            stripped = line.strip()
            if stripped.startswith("@"):
                last_annotations.append(stripped)
                continue
            # 只认顶层声明：嵌套成员（缩进行）和 private/internal 都跳过
            if not stripped or PRIVATE.match(line) or line[:1] in (" ", "\t"):
                last_annotations = []
                continue
            for pattern in PATTERNS:
                match = pattern.match(stripped)
                if match:
                    name = match.group(1)
                    kind = "composable" if any("@Composable" in a for a in last_annotations) else "api"
                    entries.append((str(path.relative_to(ROOT)), i + 1, kind, name))
                    break
            last_annotations = []

    for file, line, kind, name in entries:
        print(f"{file}:{line}\t{kind}\t{name}")

    print(f"\ntotal: {len(entries)} public symbols", file=sys.stderr)
    if "--check" in sys.argv and len(entries) < 30:
        print("API surface shrank unexpectedly (expected >= 30 symbols)", file=sys.stderr)
        return 1
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
