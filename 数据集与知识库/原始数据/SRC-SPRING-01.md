---
source_id: SRC-SPRING-01
title: Spring Framework Reference — Exception Handling / Transaction Management
author: Spring
url: https://docs.spring.io/spring-framework/reference/web/webmvc/mvc-controller/ann-exceptionhandler.html
fetched_at: 2026-12-03
license: Spring 文档，学习用途，注明出处；本文为要点摘录
raw_file: 原始数据/SRC-SPRING-01.md
---

# 采集摘录：Spring 异常处理与事务回滚

> 用途：作为"异常处理在框架中的应用案例"，**不作为核心考点**（课程要求不把框架作为选题）。

## 1. @ExceptionHandler

- 标注在方法上，声明该方法处理哪一类异常。
- 可指定多个异常类型：`@ExceptionHandler({A.class, B.class})`。
- 方法返回值按正常 Controller 返回值处理（可返回视图或 @ResponseBody 的 JSON）。

## 2. @ControllerAdvice / @RestControllerAdvice

- 全局异常处理：把多个 Controller 共用的 `@ExceptionHandler` 集中到一个类。
- `@RestControllerAdvice` = `@ControllerAdvice` + `@ResponseBody`。
- 匹配优先级：更具体的异常类型优先；同一异常在局部 Controller 与全局 Advice 都存在时，局部优先。

## 3. 与统一返回体的配合

- 常见做法是返回 `{code, message, data}`，业务异常直接映射 code，系统异常统一 500。

## 4. @Transactional 的默认回滚规则

- 默认只在抛出 `RuntimeException` 或 `Error` 时回滚。
- 受检异常默认**不回滚**，需显式 `@Transactional(rollbackFor = Exception.class)`。
- 异常被 catch 住未继续抛出时，事务拦截器感知不到，不会回滚。

## 5. 实践注意

- Filter 中的异常不经过 DispatcherServlet 的异常解析链，`@RestControllerAdvice` 处理不到。
- 异步线程中的异常不会传播到调用方线程。

## 采集备注

- 这部分内容用于 EX-04-02 的三个片段，标注为"框架应用案例"。
- 代码片段依赖 Spring 上下文，不能独立编译，片段需注明。
