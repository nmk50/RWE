#!/usr/bin/env python3
"""把生成的合法存档整理成语料库，并派生损坏文件。

输入 TSV：name<TAB>path<TAB>hash。
输出 tests/saves/corpus/manifest.txt，以及截断、损坏、版本过新的文件。
"""
import pathlib
import struct
import sys

ROOT = pathlib.Path(__file__).resolve().parent.parent
CORPUS = ROOT / "tests" / "saves" / "corpus"
MANIFEST = CORPUS / "manifest.txt"
HEADER = b"rustedWarfareSave"
# DataOutputStream: 2 字节长度 + 文本，然后两个 int；第二个 int 是存档版本。
VERSION_OFFSET = 2 + len(HEADER) + 4


def write(name, data):
    path = CORPUS / name
    path.write_bytes(data)
    return path.relative_to(ROOT).as_posix()


def main():
    for stream in (sys.stdout, sys.stderr):
        try:
            stream.reconfigure(encoding="utf-8", errors="replace")
        except (AttributeError, ValueError):
            pass
    if len(sys.argv) != 2:
        print(__doc__)
        return 2
    base = []
    for line in pathlib.Path(sys.argv[1]).read_text(encoding="utf-8").splitlines():
        if not line.strip():
            continue
        name, path, digest = line.split("\t")
        base.append((name, path, digest))

    if not base:
        print("build-save-corpus: 没有合法存档", file=sys.stderr)
        return 1

    lines = ["# name<TAB>file<TAB>期望哈希或 FAIL"]
    for name, path, digest in base:
        lines.append(f"{name}\t{path}\t{digest}")

    first = pathlib.Path(base[0][1]).read_bytes()
    # 截断：头部不完整、正文只保留一半。
    lines.append(f"truncated-header\t{write('truncated-header.rwsave', first[:8])}\tFAIL")
    lines.append(f"truncated-body\t{write('truncated-body.rwsave', first[: len(first) // 2])}\tFAIL")
    # 空文件。
    lines.append(f"empty-file\t{write('empty-file.rwsave', b'')}\tFAIL")
    # 头部文本被破坏。
    corrupt = bytearray(first)
    corrupt[0:2] = b"\x00\x00"
    lines.append(f"corrupt-header\t{write('corrupt-header.rwsave', bytes(corrupt))}\tFAIL")
    # 存档版本改成 999，必须被“较新版本”保护拒绝。
    too_new = bytearray(first)
    too_new[VERSION_OFFSET:VERSION_OFFSET + 4] = struct.pack(">i", 999)
    lines.append(f"version-too-new\t{write('version-too-new.rwsave', bytes(too_new))}\tFAIL")

    MANIFEST.write_text("\n".join(lines) + "\n", encoding="utf-8", newline="\n")
    print(f"build-save-corpus: {len(base)} 个合法存档，{len(lines) - 1 - len(base)} 个损坏用例")
    return 0


if __name__ == "__main__":
    sys.exit(main())
