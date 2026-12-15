#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""知识库数据校验器。

用法：
    python validate_kb.py                      # 校验本 kit 里的示例数据
    python validate_kb.py --dir 你的知识库目录   # 校验目录下的 chunks.jsonl 等
    python validate_kb.py --dir . --strict     # 警告也视为失败

检查项：JSON 合法性、必填字段、ID 唯一、知识点树结构、引用完整性、
        片段长度、代码类型片段是否带代码、题目答案与选项是否匹配、覆盖率。
退出码：0 通过；1 存在错误（或 --strict 下有警告）。
"""

import argparse
import json
import pathlib
import sys

KIT = pathlib.Path(__file__).resolve().parent.parent
DEMO = KIT / "02_示例数据"

CHUNK_TYPES = {"concept", "syntax", "code", "output", "mistake", "faq", "best-practice"}
QUESTION_TYPES = {"single", "multiple", "judge", "fill", "code-reading", "code-completion"}
RT_CATEGORIES = {"concept", "syntax", "code-output", "debug", "confusable", "no-answer"}

errors, warnings = [], []


def err(msg):
    errors.append(msg)


def warn(msg):
    warnings.append(msg)


def load_jsonl(path):
    rows = []
    with path.open("r", encoding="utf-8-sig") as f:
        for no, line in enumerate(f, 1):
            line = line.strip()
            if not line:
                continue
            try:
                rows.append(json.loads(line))
            except json.JSONDecodeError as e:
                err(f"{path.name}:{no} JSON 解析失败：{e}")
    return rows


def load_json(path):
    try:
        with path.open("r", encoding="utf-8-sig") as f:
            return json.load(f)
    except json.JSONDecodeError as e:
        err(f"{path.name} JSON 解析失败：{e}")
        return []


def check_chunks(chunks, kp_ids):
    seen = {}
    for i, c in enumerate(chunks, 1):
        cid = c.get("chunk_id", f"<第{i}条>")
        for field in ("chunk_id", "kb_version", "kp_ids", "title", "type", "difficulty",
                      "text", "source", "keywords", "updated_at"):
            if field not in c or c[field] in (None, "", []):
                err(f"{cid}: 缺少必填字段 {field}")

        if cid in seen:
            err(f"{cid}: chunk_id 重复")
        seen[cid] = True

        if c.get("type") not in CHUNK_TYPES:
            err(f"{cid}: type 非法 -> {c.get('type')}")

        d = c.get("difficulty")
        if not isinstance(d, int) or not 1 <= d <= 3:
            err(f"{cid}: difficulty 必须是 1/2/3")

        text = c.get("text") or ""
        if isinstance(text, str):
            n = len(text)
            if n < 80:
                warn(f"{cid}: text 只有 {n} 字符，可能信息量不足")
            if n > 1200:
                warn(f"{cid}: text 有 {n} 字符，超长，建议拆分")
        else:
            err(f"{cid}: text 必须是字符串")

        if c.get("type") in {"code", "output"} and not c.get("code"):
            warn(f"{cid}: type={c.get('type')} 但没有 code 字段")

        code = c.get("code")
        if code:
            if not isinstance(code, dict) or "code" not in code:
                err(f"{cid}: code 必须是包含 code 字段的对象")
            elif "expected_output" not in code:
                warn(f"{cid}: code 缺少 expected_output（建议写实测输出）")

        s = c.get("source")
        if isinstance(s, dict):
            for field in ("id", "title", "url", "locator"):
                if not s.get(field):
                    warn(f"{cid}: source.{field} 为空")
        elif s is not None:
            err(f"{cid}: source 必须是对象")

        for kp in c.get("kp_ids") or []:
            if kp not in kp_ids:
                err(f"{cid}: kp_ids 引用了不存在的知识点 {kp}")

        for kw in c.get("keywords") or []:
            if not isinstance(kw, str) or not kw.strip():
                err(f"{cid}: keywords 含空值")


def check_kps(kps):
    ids = {}
    for k in kps:
        kid = k.get("kp_id", "<无 id>")
        if kid in ids:
            err(f"{kid}: kp_id 重复")
        ids[kid] = k

    by_id = {k.get("kp_id"): k for k in kps}
    for k in kps:
        kid = k.get("kp_id", "<无 id>")
        for field in ("kp_id", "title", "level", "parent_id", "order"):
            if field not in k:
                err(f"{kid}: 缺少必填字段 {field}")
        lv = k.get("level")
        if lv not in (1, 2, 3):
            err(f"{kid}: level 必须是 1/2/3")
            continue
        if lv == 1 and k.get("parent_id") is not None:
            err(f"{kid}: 一级节点的 parent_id 必须为 null")
        if lv in (2, 3):
            p = k.get("parent_id")
            if not p:
                err(f"{kid}: {lv} 级节点缺少 parent_id")
            elif p not in by_id:
                err(f"{kid}: parent_id 指向不存在的节点 {p}")
            elif by_id[p].get("level") != lv - 1:
                err(f"{kid}: parent 的 level 应为 {lv - 1}")

    # 同级 order 唯一
    groups = {}
    for k in kps:
        groups.setdefault((k.get("parent_id"), k.get("level")), []).append(k)
    for (parent, _lv), items in groups.items():
        orders = [x.get("order") for x in items]
        if len(orders) != len(set(orders)):
            warn(f"父节点 {parent} 下 order 有重复：{orders}")
    return set(ids)


def check_questions(qs, chunk_ids, kp_ids):
    seen = set()
    for i, q in enumerate(qs, 1):
        qid = q.get("question_id", f"<第{i}题>")
        for field in ("question_id", "kp_ids", "type", "difficulty", "stem", "answer",
                      "explanation", "source_chunk_ids"):
            if field not in q or q[field] in (None, "", []):
                err(f"{qid}: 缺少必填字段 {field}")
        if qid in seen:
            err(f"{qid}: question_id 重复")
        seen.add(qid)

        t = q.get("type")
        if t not in QUESTION_TYPES:
            err(f"{qid}: type 非法 -> {t}")

        opts = q.get("options") or []
        keys = [o.get("key") for o in opts]
        ans = q.get("answer") or []
        if t in {"single", "multiple", "judge", "code-reading", "code-completion"} and not opts:
            err(f"{qid}: type={t} 必须有 options")
        if t == "single" and len(ans) != 1:
            err(f"{qid}: 单选题 answer 必须只有 1 项")
        if t == "multiple" and len(ans) < 2:
            err(f"{qid}: 多选题 answer 至少 2 项")
        if t == "judge" and len(opts) != 2:
            err(f"{qid}: 判断题必须恰好 2 个选项")
        for a in ans:
            if t != "fill" and a not in keys:
                err(f"{qid}: answer 中的 {a} 不在 options 里")
        if t in {"code-reading", "code-completion"} and not q.get("code"):
            warn(f"{qid}: {t} 没有 code 字段")

        for cid in q.get("source_chunk_ids") or []:
            if cid not in chunk_ids:
                err(f"{qid}: source_chunk_ids 引用了不存在的片段 {cid}")
        for kp in q.get("kp_ids") or []:
            if kp not in kp_ids:
                err(f"{qid}: kp_ids 引用了不存在的知识点 {kp}")


def check_rt(cases, chunk_ids):
    seen = set()
    for i, r in enumerate(cases, 1):
        rid = r.get("case_id", f"<第{i}条>")
        for field in ("case_id", "query", "category"):
            if not r.get(field):
                err(f"{rid}: 缺少必填字段 {field}")
        if rid in seen:
            err(f"{rid}: case_id 重复")
        seen.add(rid)
        if r.get("category") not in RT_CATEGORIES:
            err(f"{rid}: category 非法 -> {r.get('category')}")
        if r.get("category") == "no-answer":
            if r.get("expected_chunk_ids"):
                warn(f"{rid}: 超纲用例通常不应有 expected_chunk_ids")
        elif not r.get("expected_chunk_ids"):
            err(f"{rid}: 非超纲用例必须有 expected_chunk_ids")
        for cid in r.get("expected_chunk_ids") or []:
            if cid not in chunk_ids:
                err(f"{rid}: expected_chunk_ids 引用了不存在的片段 {cid}")


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("--dir", help="知识库数据目录；缺省校验 kit 自带示例")
    ap.add_argument("--chunks")
    ap.add_argument("--kps")
    ap.add_argument("--questions")
    ap.add_argument("--tests")
    ap.add_argument("--strict", action="store_true", help="把警告也当作失败")
    args = ap.parse_args()

    if args.dir:
        d = pathlib.Path(args.dir)
        files = {
            "chunks": pathlib.Path(args.chunks) if args.chunks else d / "chunks.jsonl",
            "kps": pathlib.Path(args.kps) if args.kps else d / "knowledge_points.json",
            "questions": pathlib.Path(args.questions) if args.questions else d / "questions.json",
            "tests": pathlib.Path(args.tests) if args.tests else d / "retrieval_test.jsonl",
        }
    else:
        files = {
            "chunks": pathlib.Path(args.chunks) if args.chunks else DEMO / "chunks.sample.jsonl",
            "kps": pathlib.Path(args.kps) if args.kps else DEMO / "knowledge_points.sample.json",
            "questions": pathlib.Path(args.questions) if args.questions else DEMO / "questions.sample.json",
            "tests": pathlib.Path(args.tests) if args.tests else DEMO / "retrieval_test.sample.jsonl",
        }

    for name, p in files.items():
        if not p.exists():
            err(f"找不到文件 {name}: {p}")
    if errors:
        for e in errors:
            print("[ERROR]", e)
        return 1

    chunks = load_jsonl(files["chunks"])
    kps = load_json(files["kps"])
    questions = load_json(files["questions"])
    tests = load_jsonl(files["tests"])

    kp_ids = check_kps(kps)
    check_chunks(chunks, kp_ids)
    chunk_ids = {c.get("chunk_id") for c in chunks}
    check_questions(questions, chunk_ids, kp_ids)
    check_rt(tests, chunk_ids)

    # ---------- 统计 ----------
    print("=" * 64)
    print("知识库数据校验报告")
    print("=" * 64)
    print(f"知识点节点 : {len(kps)} 个（L1 {sum(1 for k in kps if k.get('level') == 1)}"
          f" / L2 {sum(1 for k in kps if k.get('level') == 2)}"
          f" / L3 {sum(1 for k in kps if k.get('level') == 3)}）")
    print(f"知识片段   : {len(chunks)} 条")
    print(f"题目       : {len(questions)} 道")
    print(f"检索用例   : {len(tests)} 条")

    if chunks:
        avg = sum(len(c.get("text") or "") for c in chunks) / len(chunks)
        print(f"片段平均长度: {avg:.0f} 字符")
        by_type = {}
        for c in chunks:
            by_type[c.get("type")] = by_type.get(c.get("type"), 0) + 1
        print("片段类型分布: " + "，".join(f"{k} {v}" for k, v in sorted(by_type.items())))
        by_diff = {}
        for c in chunks:
            by_diff[c.get("difficulty")] = by_diff.get(c.get("difficulty"), 0) + 1
        print("难度分布   : " + "，".join(f"L{k} {v}" for k, v in sorted(by_diff.items())))

    covered = set()
    for c in chunks:
        covered.update(c.get("kp_ids") or [])
    leaves = [k.get("kp_id") for k in kps if k.get("level") == 3]
    if leaves:
        miss = [x for x in leaves if x not in covered]
        print(f"叶子知识点覆盖率: {len(leaves) - len(miss)}/{len(leaves)}"
              f" = {(len(leaves) - len(miss)) / len(leaves) * 100:.0f}%")
        if miss:
            warn(f"以下叶子知识点还没有片段（{len(miss)} 个）：{', '.join(miss[:8])}"
                 + (" ..." if len(miss) > 8 else ""))

    q_leaf = set()
    for q in questions:
        q_leaf.update(q.get("kp_ids") or [])
    if leaves:
        no_q = [x for x in leaves if x not in q_leaf]
        if no_q:
            warn(f"以下知识点还没有题目（{len(no_q)} 个）：{', '.join(no_q[:8])}"
                 + (" ..." if len(no_q) > 8 else ""))

    print("-" * 64)
    if warnings:
        for w in warnings:
            print("[WARN]", w)
    if errors:
        for e in errors:
            print("[ERROR]", e)
    print("-" * 64)
    if errors or (args.strict and warnings):
        print(f"结果：不通过（错误 {len(errors)}，警告 {len(warnings)}）")
        return 1
    print(f"结果：通过（警告 {len(warnings)}）")
    return 0


if __name__ == "__main__":
    sys.exit(main())
