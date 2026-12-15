#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""知识库检索评测（BM25 基线，无第三方依赖）。

用途：
    1. 在没有大模型 / 嵌入模型的情况下，给出可复现的检索命中率；
    2. 作为智能体侧向量检索的对照基线。

用法：
    python retrieval_eval.py
    python retrieval_eval.py --kb 路径/知识库数据 --topk 3 --verbose

指标：Top-1 命中率、Top-3 命中率、MRR；超纲用例单独统计 top1 得分。
"""

import argparse
import json
import math
import pathlib
import re
import sys

CJK = re.compile(r"[\u4e00-\u9fff]+")
# 疑问词与填充词：不携带知识信息，去掉可显著提升代码输出类查询的排序
STOPWORDS = {"怎么", "么样", "什么", "么意", "哪些", "哪个", "回事", "为什", "有什",
             "到底", "一下", "怎样", "如何", "可以", "能否"}
ASCII_WORD = re.compile(r"[a-zA-Z_][a-zA-Z0-9_]*|\d+")


def tokenize(text):
    """中英混合的简易分词：英文按标识符切，中文切单字 + 二元组。"""
    text = text or ""
    tokens = [m.group().lower() for m in ASCII_WORD.finditer(text)]
    for run in CJK.findall(text):
        for i, ch in enumerate(run):
            tokens.append(ch)
            if i + 1 < len(run):
                tokens.append(run[i:i + 2])
    return [t for t in tokens if t not in STOPWORDS]


class BM25:
    def __init__(self, docs, k1=1.5, b=0.75):
        self.docs = docs
        self.k1 = k1
        self.b = b
        self.doc_tokens = [tokenize(d["_index_text"]) for d in docs]
        self.doc_len = [len(t) for t in self.doc_tokens]
        self.avg_len = sum(self.doc_len) / max(len(self.doc_len), 1)
        self.df = {}
        for toks in self.doc_tokens:
            for t in set(toks):
                self.df[t] = self.df.get(t, 0) + 1
        self.N = len(docs)
        self.tf = []
        for toks in self.doc_tokens:
            counter = {}
            for t in toks:
                counter[t] = counter.get(t, 0) + 1
            self.tf.append(counter)

    def idf(self, term):
        df = self.df.get(term, 0)
        return math.log(1 + (self.N - df + 0.5) / (df + 0.5))

    def score(self, query, i):
        s = 0.0
        tf = self.tf[i]
        dl = self.doc_len[i]
        for term in tokenize(query):
            f = tf.get(term)
            if not f:
                continue
            denom = f + self.k1 * (1 - self.b + self.b * dl / self.avg_len)
            s += self.idf(term) * f * (self.k1 + 1) / denom
        return s

    def search(self, query, topk=3):
        scored = [(self.score(query, i), i) for i in range(self.N)]
        scored.sort(reverse=True)
        return scored[:topk]


def build_index_text(chunk):
    """标题 ×2、关键词 ×2 加权，代码一并纳入，提升召回。"""
    parts = []
    parts.extend([chunk.get("title", "")] * 2)
    parts.extend((chunk.get("keywords") or []) * 2)
    parts.append(chunk.get("text", ""))
    code = chunk.get("code") or {}
    if code.get("code"):
        parts.append(code["code"])
    return " ".join(parts)


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("--kb", default=str(pathlib.Path(__file__).resolve().parent.parent / "知识库数据"))
    ap.add_argument("--topk", type=int, default=3)
    ap.add_argument("--verbose", action="store_true")
    args = ap.parse_args()

    kb = pathlib.Path(args.kb)
    chunks = [json.loads(l) for l in (kb / "chunks.jsonl").read_text(encoding="utf-8").splitlines() if l.strip()]
    cases = [json.loads(l) for l in (kb / "retrieval_test.jsonl").read_text(encoding="utf-8").splitlines() if l.strip()]
    for c in chunks:
        c["_index_text"] = build_index_text(c)

    engine = BM25(chunks)
    id2idx = {c["chunk_id"]: i for i, c in enumerate(chunks)}

    hit1 = hit3 = 0
    mrr = 0.0
    answerable = 0
    no_answer_scores = []
    misses = []
    answerable_top1 = []

    print(f"片段 {len(chunks)} 条，用例 {len(cases)} 条，topK={args.topk}\n")
    for case in cases:
        results = engine.search(case["query"], args.topk)
        ranked = [chunks[i]["chunk_id"] for _, i in results]
        top_score = results[0][0] if results else 0.0

        if case.get("expect_refusal"):
            no_answer_scores.append((case["case_id"], top_score, ranked[0] if ranked else None))
            if args.verbose:
                print(f"[超纲] {case['case_id']} {case['query']}  top1={ranked[0]}({top_score:.2f})")
            continue

        answerable += 1
        answerable_top1.append(top_score)
        expected = set(case["expected_chunk_ids"])
        if ranked and ranked[0] in expected:
            hit1 += 1
        if expected & set(ranked):
            hit3 += 1
            rank = min(ranked.index(cid) + 1 for cid in expected if cid in ranked)
            mrr += 1.0 / rank
        else:
            misses.append((case["case_id"], case["query"], ranked[:3], sorted(expected)))

        if args.verbose:
            mark = "✓" if expected & set(ranked) else "✗"
            print(f"[{mark}] {case['case_id']} {case['query'][:28]:<30} top1={ranked[0] if ranked else '-'}"
                  f"({top_score:.2f})  期望={','.join(sorted(expected))}")

    print("-" * 72)
    print(f"可答案例: {answerable}")
    print(f"Top-1 命中率: {hit1}/{answerable} = {hit1 / answerable * 100:.1f}%")
    print(f"Top-{args.topk} 命中率: {hit3}/{answerable} = {hit3 / answerable * 100:.1f}%")
    print(f"MRR: {mrr / answerable:.3f}")
    if no_answer_scores:
        print("\n超纲用例 top1 得分:")
        for cid, score, top in no_answer_scores:
            print(f"  {cid}  top1={top}  得分={score:.2f}")
        if answerable_top1:
            answerable_top1.sort()
            p25 = answerable_top1[len(answerable_top1) // 4]
            print(f"  可答案例 top1 得分 25 分位数 = {p25:.2f}")

    if misses:
        print("\n未命中明细:")
        for cid, q, got, exp in misses:
            print(f"  {cid} {q}")
            print(f"    实际: {got}")
            print(f"    期望: {exp}")

    return 0 if answerable and hit3 / answerable >= 0.85 else 1


if __name__ == "__main__":
    sys.exit(main())


