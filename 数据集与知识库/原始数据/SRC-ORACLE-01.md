---
source_id: SRC-ORACLE-01
title: The Java Tutorials — Exceptions（异常专题）
author: Oracle
url: https://docs.oracle.com/javase/tutorial/essential/exceptions/
fetched_at: 2026-12-03
license: Oracle 文档，学习用途，注明出处；本文为要点摘录，非全文转载
raw_file: 原始数据/SRC-ORACLE-01.md
---

# 采集摘录：Oracle Java Tutorials — Exceptions

> 说明：以下为依据原文整理的**要点摘录**（含少量短句引用），用于后续清洗与切分，不是原文全文。各节标题保留英文原名，便于回溯。

## 1. What Is an Exception?

- 定义：an exception is an event that occurs during the execution of a program that disrupts the normal flow of instructions.
- 异常对象携带的信息：类型、消息、栈轨迹（发生位置与调用链）。
- 与错误码对比：异常把"错误检测"和"错误处理"分离，调用方不必逐层返回码。
- 原文提到的三类"异常的好处"：分离错误处理代码、沿调用栈传播、对错误分类分组。

## 2. The Catch or Specify Requirement

- 受检异常必须满足二者之一：用 try-catch 捕获，或用 throws 声明。
- 三类不受此要求约束：Error、RuntimeException 及其子类。
- 原文提示：把 `Exception` 直接写在 throws 里是"偷懒"，应尽量具体。

## 3. Catching and Handling Exceptions

- try 块：放置可能抛异常的业务代码。
- catch 块：按类型捕获，多个 catch 自上而下匹配。
- finally 块：无论是否异常都执行，用于清理。
- try-with-resources：Java 7 引入，资源自动关闭。

## 4. The catch Blocks

- 一个 try 可以有多个 catch，只有第一个匹配的执行。
- catch 参数是异常对象，可用 getMessage()、getClass() 等。
- 原文示例：catch (Exception e) 之后不能再捕获其子类。

## 5. The finally Block

- finally 在 try 退出时执行，包括 return、break、continue 的情况。
- 原文警告：不要在 finally 里写 return，会丢弃 try 中的返回值与异常。
- finally 中抛出的异常会覆盖原来的异常。

## 6. The try-with-resources Statement

- 资源类必须实现 `java.lang.AutoCloseable`。
- 多个资源用分号分隔，按声明的**逆序**关闭。
- close 抛出的异常会被抑制（suppressed），不覆盖 try 中的异常。

## 7. Specifying the Exceptions Thrown by a Method

- throws 声明方法可能抛出的受检异常，责任转移给调用者。
- 声明的是"可能"，不是"一定"。

## 8. How to Throw Exceptions / The throw Statement

- throw 后必须是 Throwable 实例。
- 可抛受检异常时，方法需满足捕获或声明要求。

## 9. Creating Exception Classes

- 自定义异常通常继承 Exception（受检）或 RuntimeException（非受检）。
- 至少提供带 message 与带 message+cause 的构造器。

## 10. Chained Exceptions

- 通过构造器传入 cause，或调用 initCause 建立异常链。
- 打印时表现为 `Caused by:` 段落。

## 11. Advantages of Exceptions

- 优点：错误处理与业务逻辑分离、按类型分类错误、沿调用栈传播。
- 原文提到：异常有性能代价，不应替代普通控制流。

## 12. Unchecked Exceptions — The Controversy

- 争论焦点：受检异常是否让 API 更难用。
- 原文观点：能用受检异常就用，但不要为了"强制处理"而滥用。

## 采集备注

- 页面结构稳定，导航可整段剔除。
- 代码示例为 Java 8 风格，`try-with-resources` 部分未涉及 Java 9 的变量复用写法，后续用 JDK 文档补充。
