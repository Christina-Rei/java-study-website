---
source_id: SRC-JLS-01
title: Java Language Specification SE 17, Chapter 11: Exceptions
author: Oracle
url: https://docs.oracle.com/javase/specs/jls/se17/html/jls-11.html
fetched_at: 2026-12-03
license: 规范文本，引用条款号；本文为条款要点摘录
raw_file: 原始数据/SRC-JLS-01.md
---

# 采集摘录：JLS SE 17 第 11 章（Exceptions）

> 规范是"受检异常"等规则类断言的**唯一依据**。以下按条款号摘录要点，原文表述见链接。

## §11.1.1 The Kinds of Exceptions and Their Handling

- 异常类层次：`Throwable` 的直系子类为 `Error` 与 `Exception`。
- 关键定义：**受检异常（checked exception）**指除 `Error`、`RuntimeException` 及其子类以外的 `Throwable` 子类。
- 非受检异常：`Error`、`RuntimeException` 及其子类，编译器不要求处理。

## §11.2 Compile-Time Checking of Exceptions

- 方法体或构造器体中可能抛出的受检异常，若未被 `throws` 子句声明，则必须被捕获，否则编译期错误。
- 例外情形：`try` 语句可捕获、`finally` 不影响检查、`catch` 参数类型必须可赋值。
- §11.2.2 Exception Analysis of Statements：语句可能抛出的异常集合按表达式与方法调用推导。

## §11.3 Handling of an Exception

- 异常沿调用栈传播：当前方法无匹配 catch 时，栈帧出栈，控制权交给调用者。
- 若到达线程入口仍未捕获，由线程的 uncaught exception handler 处理。

## §11.5 The Exception Hierarchy

- `Throwable` 提供 `getMessage`、`printStackTrace`、`getStackTrace`、`getCause`、`addSuppressed` 等方法。

## §14.20 The try statement

- try-catch-finally 的语义与执行顺序。
- §14.20.2 Execution of try-catch-finally：finally 在 try/catch 退出时执行；finally 中 return 会覆盖控制流。
- §14.20.3 try-with-resources：资源按逆序关闭；§14.20.3.1 描述抑制异常的产生。

## §8.4.8.3 Requirements in Overriding and Hiding

- 重写方法的 `throws` 子句中的受检异常类型，必须是父类方法声明类型的子类型（或更少）。
- 即：**子类不能抛出比父类更宽的受检异常**；非受检异常不受限制。

## §8.4.6 Method Throws

- throws 子句列出方法可能抛出的受检异常类型。

## 采集备注

- 规范文本以条款为最小单位，适合按条款切分片段。
- 引用时统一写"JLS SE 17 §x.y"，便于答辩时溯源。
