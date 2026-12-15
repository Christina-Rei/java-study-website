---
source_id: SRC-JDKAPI-01
title: JDK 17 API — java.lang.Throwable / Exception / AutoCloseable
author: Oracle
url: https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/lang/Throwable.html
fetched_at: 2026-12-03
license: Oracle 文档，学习用途；本文为方法语义摘录
raw_file: 原始数据/SRC-JDKAPI-01.md
---

# 采集摘录：JDK 17 API 关键类与方法语义

> 用途：确认"方法到底做什么"，避免只凭印象写片段。

## java.lang.Throwable

| 方法 | 语义 |
|---|---|
| `getMessage()` | 返回构造时传入的 detail message，可能为 `null` |
| `getLocalizedMessage()` | 本地化消息，默认等价于 getMessage |
| `toString()` | 返回"类名: 消息"形式的字符串 |
| `printStackTrace()` | 打印到标准错误流，返回 void |
| `getStackTrace()` | 返回 `StackTraceElement[]`，[0] 为抛出点 |
| `fillInStackTrace()` | 重新填充栈轨迹，返回 this；可重写以关闭轨迹收集 |
| `getCause()` | 返回原因异常，没有则为 null |
| `initCause(Throwable)` | 设置 cause，每个对象只能调用一次 |
| `addSuppressed(Throwable)` | 添加抑制异常，忽略 null 与自身 |
| `getSuppressed()` | 返回抑制异常数组 |

## java.lang.Exception / RuntimeException / Error

- `Exception`：所有受检异常的共同父类（`RuntimeException` 除外）。
- `RuntimeException`：非受检异常，编译器不强制处理。
- `Error`：JVM 级严重问题，应用不应捕获。

## 常见运行时异常（类文档要点）

- `NullPointerException`：对 null 的引用调用实例方法、访问字段、取数组长度、自动拆箱、`throw null`。
- `ArrayIndexOutOfBoundsException`：数组下标越界。
- `ClassCastException`：向下转型类型不匹配。
- `NumberFormatException`：字符串无法解析为数字。
- `ArithmeticException`：算术错误，如整数除以零。
- `IllegalArgumentException`：方法参数不合法。
- `IllegalStateException`：对象状态不允许该操作。
- `UnsupportedOperationException`：调用了未实现的操作。

## java.lang.AutoCloseable / java.io.Closeable

- `AutoCloseable.close()` 声明 `throws Exception`。
- `Closeable` 是其子接口，`close()` 声明 `throws IOException`。
- try-with-resources 依赖该接口。

## 采集备注

- 方法表适合直接转成"字段说明"型片段。
- 注意 `getMessage()` 可能为 null，这是很多 NPE 的源头。
