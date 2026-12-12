-- =============================================================
-- java智学 种子数据初始化脚本 (MySQL 8.0)
-- 先执行 schema.sql 建库建表，再执行本脚本。
-- 数据来源: 知识库 v0.1 种子包 + 前端 content.js
-- 纪律: 原样保留 EX-* ID, kb_version='0.1.0', 删除走 status
-- =============================================================

SET NAMES utf8mb4;
USE `java_zhixue`;

START TRANSACTION;

-- -------------------------------------------------------------
-- 1. 演示用户 (账号 demo / 密码 demo123456, BCrypt 哈希)
-- -------------------------------------------------------------
INSERT INTO `user` (username, password, nickname, email, direction, goal, status)
VALUES ('demo', '$2a$10$ZihZ4lwt.mLifQ3FFDvg0etIZiMzl2w8ncxm7fw91sV6539d1djsS', '演示用户', 'demo@java-zhixue.local', 'Java 基础', '系统掌握异常处理', 1);

-- -------------------------------------------------------------
-- 2. 知识点树 knowledge_point (56 节点)
-- -------------------------------------------------------------
INSERT INTO `knowledge_point`
  (kp_id, title, level, parent_id, sort_order, summary, keywords, difficulty, prerequisites, related, common_mistakes, status, kb_version)
VALUES
  ('EX-01',       '异常的概念与体系',                 1, NULL,       1, NULL, JSON_ARRAY('异常','Throwable','体系'), NULL, NULL, NULL, NULL, 1, '0.1.0'),
  ('EX-01-01',    '异常与错误的基本概念',             2, 'EX-01',    1, NULL, NULL, NULL, NULL, NULL, NULL, 1, '0.1.0'),
  ('EX-01-01-01', '什么是异常：与返回值、错误码的区别', 3, 'EX-01-01', 1, '异常中断正常控制流并沿调用栈向上传递错误信息，调用方无法忽略。', JSON_ARRAY('异常','错误码','控制流'), 1, NULL, NULL,
     JSON_ARRAY('返回魔法值（如 -1）表示错误：调用方可能忽略，程序带着错误状态继续运行。','混用异常与返回码：同一团队两种风格并存，破坏一致性。'), 1, '0.1.0'),
  ('EX-01-01-02', '异常的分类维度',                   3, 'EX-01-01', 2, NULL, JSON_ARRAY('受检','非受检','系统异常','业务异常'), 1, NULL, NULL,
     JSON_ARRAY('把「受检/非受检」当成异常等级高低，实际它只决定谁必须处理。','仅凭异常名字判断是否受检，正确做法是看它是否 Error 或 RuntimeException 的子类。'), 1, '0.1.0'),
  ('EX-01-02',    'Throwable 继承体系',               2, 'EX-01',    2, NULL, NULL, NULL, NULL, NULL, NULL, 1, '0.1.0'),
  ('EX-01-02-01', 'Throwable / Error / Exception / RuntimeException 层次', 3, 'EX-01-02', 1, 'Throwable 为根，Error 与 Exception 是直接子类，RuntimeException 继承 Exception。', JSON_ARRAY('Throwable','Error','Exception','RuntimeException'), 1, NULL, NULL,
     JSON_ARRAY('靠名字里有没有 Runtime 判断是否受检，而不是看继承关系。','把 Error 当作普通异常捕获，导致 JVM 严重问题被吞掉。'), 1, '0.1.0'),
  ('EX-01-02-02', 'Error 与 Exception 的边界',        3, 'EX-01-02', 2, NULL, JSON_ARRAY('Error','OutOfMemoryError','StackOverflowError'), 2, NULL, NULL,
     JSON_ARRAY('写 catch (Throwable t) 连 Error 一起捕获，掩盖不可恢复故障。','对 OutOfMemoryError 捕获后继续运行，期望恢复一致状态。'), 1, '0.1.0'),
  ('EX-01-03',    '受检异常与非受检异常',             2, 'EX-01',    3, NULL, NULL, NULL, NULL, NULL, NULL, 1, '0.1.0'),
  ('EX-01-03-01', '编译期检查规则（JLS 11.2）',       3, 'EX-01-03', 1, '受检异常必须被捕获或用 throws 声明，否则编译失败。', JSON_ARRAY('受检异常','编译错误','throws','JLS'), 2, NULL, NULL,
     JSON_ARRAY('以为 throws 只对方法声明有效，其实 throw new Exception() 这种直接抛出同样受检查。','误以为「写了 throws 就一定会抛」，实际上它只表示「可能抛出」。'), 1, '0.1.0'),
  ('EX-01-03-02', '什么时候该用受检异常',             3, 'EX-01-03', 2, NULL, JSON_ARRAY('受检异常','设计','恢复'), 3, NULL, NULL,
     JSON_ARRAY('滥用受检异常，让每个调用点都写一堆 catch，API 难用。','把参数校验等编程错误做成受检异常，调用方无从恢复。'), 1, '0.1.0'),
  ('EX-01-04',    '异常对象的结构',                   2, 'EX-01',    4, NULL, NULL, NULL, NULL, NULL, NULL, 1, '0.1.0'),
  ('EX-01-04-01', '类型、消息、栈轨迹三要素',         3, 'EX-01-04', 1, NULL, JSON_ARRAY('getMessage','printStackTrace','栈帧'), 2, NULL, NULL,
     JSON_ARRAY('只依赖 getMessage() 做逻辑判断，消息是给人看的，不应参与控制流。','排查时从栈轨迹末尾读起，应优先看第一行与第一个属于自己的包帧。'), 1, '0.1.0'),
  ('EX-01-04-02', 'cause 链与 suppressed 异常',       3, 'EX-01-04', 2, NULL, JSON_ARRAY('getCause','getSuppressed','异常链'), 3, NULL, NULL,
     JSON_ARRAY('包装异常时只传 e.getMessage()，导致异常链断裂、栈轨迹丢失。','把 suppressed 当成覆盖主异常的错误，实际它不覆盖主异常。'), 1, '0.1.0'),
  ('EX-01-05',    '常见内置异常',                     2, 'EX-01',    5, NULL, NULL, NULL, NULL, NULL, NULL, 1, '0.1.0'),
  ('EX-01-05-01', '运行时异常清单与触发场景',         3, 'EX-01-05', 1, NULL, JSON_ARRAY('NullPointerException','ArrayIndexOutOfBoundsException','ClassCastException','NumberFormatException'), 1, NULL, NULL,
     JSON_ARRAY('到处 try-catch 掩盖运行时异常，而不是修掉产生异常的条件。','把空指针、越界当作业务分支处理，而非代码缺陷信号。'), 1, '0.1.0'),
  ('EX-01-05-02', '受检异常清单与典型 API',           3, 'EX-01-05', 2, NULL, JSON_ARRAY('IOException','SQLException','InterruptedException'), 2, NULL, NULL,
     JSON_ARRAY('调用可能抛受检异常的 API 时忽略编译器提示，导致编译不过。','把外部环境问题用运行时异常包装，绕开编译期检查，埋下隐患。'), 1, '0.1.0'),

  ('EX-02',       '异常的捕获与处理',                 1, NULL,       2, NULL, JSON_ARRAY('try','catch','finally','资源关闭'), NULL, NULL, NULL, NULL, 1, '0.1.0'),
  ('EX-02-01',    'try-catch',                        2, 'EX-02',    1, NULL, NULL, NULL, NULL, NULL, NULL, 1, '0.1.0'),
  ('EX-02-01-01', 'try-catch 基本语法与执行流程',     3, 'EX-02-01', 1, NULL, JSON_ARRAY('try','catch','执行流程'), 1, NULL, NULL,
     JSON_ARRAY('空 catch 块吞掉异常，程序带着错误状态继续运行。','在 catch 里只打印日志不做实际处理，等同于吞异常。'), 1, '0.1.0'),
  ('EX-02-01-02', 'catch 匹配顺序与子父类规则',       3, 'EX-02-01', 2, 'catch 自上而下匹配，子类异常必须写在父类之前。', JSON_ARRAY('catch','匹配顺序','already been caught'), 2, NULL, NULL,
     JSON_ARRAY('把 catch (Exception) 写在 catch (IOException) 前面，导致编译错误。','用 catch (Exception e) 一把抓，处理逻辑没想清楚。'), 1, '0.1.0'),
  ('EX-02-01-03', '多重捕获 multi-catch',             3, 'EX-02-01', 3, NULL, JSON_ARRAY('multi-catch','Java 7','代码复用'), 2, NULL, NULL,
     JSON_ARRAY('把有继承关系的类型写进 multi-catch（如 IOException | FileNotFoundException），编译报错。','把处理逻辑不同的异常硬合并到一条 catch 里。'), 1, '0.1.0'),
  ('EX-02-02',    'finally',                          2, 'EX-02',    2, NULL, NULL, NULL, NULL, NULL, NULL, 1, '0.1.0'),
  ('EX-02-02-01', 'finally 的执行时机',               3, 'EX-02-02', 1, NULL, JSON_ARRAY('finally','执行时机','System.exit'), 2, NULL, NULL,
     JSON_ARRAY('在 finally 里写 return 或抛异常，覆盖原控制流。','误以为 finally 一定执行，忽略 System.exit / JVM 崩溃等极端情况。'), 1, '0.1.0'),
  ('EX-02-02-02', 'finally 与 return / break 的覆盖陷阱', 3, 'EX-02-02', 2, 'finally 中的 return 会覆盖已确定的返回值并吞掉异常。', JSON_ARRAY('finally','return','覆盖'), 3, NULL, NULL,
     JSON_ARRAY('在 finally 里 return / throw / break，结果难以预料。','误以为 finally 修改局部变量会改变已确定的返回值，实际 return 表达式在进 finally 前已求值。'), 1, '0.1.0'),
  ('EX-02-03',    'try-with-resources',               2, 'EX-02',    3, NULL, NULL, NULL, NULL, NULL, NULL, 1, '0.1.0'),
  ('EX-02-03-01', 'AutoCloseable 与资源声明',         3, 'EX-02-03', 1, NULL, JSON_ARRAY('AutoCloseable','Closeable','try-with-resources'), 2, NULL, NULL,
     JSON_ARRAY('资源类没实现 AutoCloseable 却放进 try 括号，编译失败。','在 try 块内重新赋值资源变量，违反隐式 final 约束。'), 1, '0.1.0'),
  ('EX-02-03-02', '关闭顺序与抑制异常',               3, 'EX-02-03', 2, '资源逆序关闭；close 抛出的异常被抑制而非覆盖主异常。', JSON_ARRAY('关闭顺序','suppressed','getSuppressed'), 3, NULL, NULL,
     JSON_ARRAY('误以为 close 的异常会覆盖 try 块的异常。','忘记用 getSuppressed() 查看关闭阶段的次要异常，漏掉问题。'), 1, '0.1.0'),
  ('EX-02-04',    '捕获后的处理动作',                 2, 'EX-02',    4, NULL, NULL, NULL, NULL, NULL, NULL, 1, '0.1.0'),
  ('EX-02-04-01', '恢复、重试、包装重抛、转换返回',   3, 'EX-02-04', 1, NULL, JSON_ARRAY('恢复','重试','包装','重抛'), 3, NULL, NULL,
     JSON_ARRAY('记个日志继续往下走，把故障静默，破坏数据一致性。','在不该处理的层硬去恢复，掩盖了真正需要上层决策的错误。'), 1, '0.1.0'),
  ('EX-02-04-02', '包装重抛时保留 cause',             3, 'EX-02-04', 2, NULL, JSON_ARRAY('cause','包装','异常链'), 2, NULL, NULL,
     JSON_ARRAY('throw new RuntimeException(e.getMessage()) 断掉异常链，排错只剩一句字符串。','包装后丢失原始异常类型，上层无法按类型做精细化处理。'), 1, '0.1.0'),

  ('EX-03',       '异常的抛出与声明',                 1, NULL,       3, NULL, JSON_ARRAY('throw','throws','传播'), NULL, NULL, NULL, NULL, 1, '0.1.0'),
  ('EX-03-01',    'throw',                            2, 'EX-03',    1, NULL, NULL, NULL, NULL, NULL, NULL, 1, '0.1.0'),
  ('EX-03-01-01', 'throw 语句与可抛类型',             3, 'EX-03-01', 1, NULL, JSON_ARRAY('throw','Throwable'), 1, NULL, NULL,
     JSON_ARRAY('throw 非 Throwable 对象，直接编译错误。','依赖 throw null 抛 NPE 的诡异行为，而不是显式判空。'), 1, '0.1.0'),
  ('EX-03-01-02', '重复抛出同一异常对象',             3, 'EX-03-01', 2, NULL, JSON_ARRAY('栈轨迹','复用异常对象'), 3, NULL, NULL,
     JSON_ARRAY('复用异常对象排错，被旧栈轨迹误导，指向第一次而非当前抛出点。','需要新栈轨迹时直接复用旧对象，而不是 new 或 fillInStackTrace()。'), 1, '0.1.0'),
  ('EX-03-02',    'throws',                           2, 'EX-03',    2, NULL, NULL, NULL, NULL, NULL, NULL, 1, '0.1.0'),
  ('EX-03-02-01', 'throws 声明与调用者责任',          3, 'EX-03-02', 1, NULL, JSON_ARRAY('throws','调用者','声明'), 2, NULL, NULL,
     JSON_ARRAY('throws 列得越宽越好，给调用者增加不必要负担。','把 throws 当作「这里一定会抛异常」，实际它只表示可能。'), 1, '0.1.0'),
  ('EX-03-02-02', '重写方法中的异常声明限制',         3, 'EX-03-02', 2, '子类重写方法不能抛出比父类更宽的受检异常。', JSON_ARRAY('重写','override','受检异常','JLS 8.4.8'), 3, NULL, NULL,
     JSON_ARRAY('重写时把受检异常扩大为更宽的父类异常，破坏里氏替换。','误以为运行时异常也受此限制，实际非受检异常不受约束。'), 1, '0.1.0'),
  ('EX-03-03',    '异常传播',                         2, 'EX-03',    3, NULL, NULL, NULL, NULL, NULL, NULL, 1, '0.1.0'),
  ('EX-03-03-01', '调用栈展开过程',                   3, 'EX-03-03', 1, '异常从抛出点逐层向上寻找匹配的 catch，途经方法帧依次出栈。', JSON_ARRAY('传播','调用栈','栈展开'), 3, NULL, NULL,
     JSON_ARRAY('误以为异常只在抛出方法内处理，忽略沿调用栈向上传播。','忽略栈展开时每一层 finally 都会执行。'), 1, '0.1.0'),
  ('EX-03-03-02', '栈轨迹阅读与根因定位',             3, 'EX-03-03', 2, NULL, JSON_ARRAY('栈轨迹','Caused by','定位'), 2, NULL, NULL,
     JSON_ARRAY('从头到尾硬看栈轨迹，而不是先定位第一个自己项目包的帧。','遇到包装异常只看外层，不继续看 Caused by 根因。'), 1, '0.1.0'),
  ('EX-03-03-03', '未捕获异常的最终去向',             3, 'EX-03-03', 3, NULL, JSON_ARRAY('UncaughtExceptionHandler','线程终止'), 3, NULL, NULL,
     JSON_ARRAY('误以为子线程崩溃会让主线程一起终止。','忘记自定义 UncaughtExceptionHandler 统一兜底记录日志。'), 1, '0.1.0'),

  ('EX-04',       '自定义异常与异常设计',             1, NULL,       4, NULL, JSON_ARRAY('自定义异常','分层','反模式'), NULL, NULL, NULL, NULL, 1, '0.1.0'),
  ('EX-04-01',    '自定义异常',                       2, 'EX-04',    1, NULL, NULL, NULL, NULL, NULL, NULL, 1, '0.1.0'),
  ('EX-04-01-01', '继承 Exception 还是 RuntimeException', 3, 'EX-04-01', 1, NULL, JSON_ARRAY('自定义异常','受检','运行时'), 2, NULL, NULL,
     JSON_ARRAY('同一项目两种风格混用，受检与非受检并存。','把参数校验等不可恢复错误做成受检异常，强制调用方处理。'), 1, '0.1.0'),
  ('EX-04-01-02', '自定义异常的实现要点',             3, 'EX-04-01', 2, NULL, JSON_ARRAY('构造器','serialVersionUID','业务字段'), 2, NULL, NULL,
     JSON_ARRAY('只写一个无参构造器，包装重抛时无法保留 cause。','为「显得规范」造一堆没语义的异常类。'), 1, '0.1.0'),
  ('EX-04-02',    '分层异常设计',                     2, 'EX-04',    2, NULL, NULL, NULL, NULL, NULL, NULL, 1, '0.1.0'),
  ('EX-04-02-01', '异常转译与分层边界',               3, 'EX-04-02', 1, NULL, JSON_ARRAY('异常转译','分层','DAO','Service'), 3, NULL, NULL,
     JSON_ARRAY('在最底层 catch 掉所有异常并吞掉，上层无从感知。','跨层直接抛底层异常，上层被迫依赖数据库细节。'), 1, '0.1.0'),
  ('EX-04-02-02', 'Spring Boot 统一异常处理',         3, 'EX-04-02', 2, NULL, JSON_ARRAY('RestControllerAdvice','ExceptionHandler','统一返回'), 3, NULL, NULL,
     JSON_ARRAY('在每个 Controller 里散落 try-catch，难以统一维护。','把 Spring 内容当作核心考点，实际它只是框架应用案例。'), 1, '0.1.0'),
  ('EX-04-02-03', '异常与统一返回码 / 事务回滚',      3, 'EX-04-02', 3, NULL, JSON_ARRAY('Transactional','rollbackFor','返回码'), 3, NULL, NULL,
     JSON_ARRAY('以为受检异常默认会回滚，实际默认只回滚 RuntimeException 与 Error。','跨层事务忘记显式声明 rollbackFor，数据被提交一半。'), 1, '0.1.0'),
  ('EX-04-03',    '日志与可观测性',                   2, 'EX-04',    3, NULL, NULL, NULL, NULL, NULL, NULL, 1, '0.1.0'),
  ('EX-04-03-01', '日志级别、上下文与堆栈打印',       3, 'EX-04-03', 1, NULL, JSON_ARRAY('日志','ERROR','上下文'), 2, NULL, NULL,
     JSON_ARRAY('日志只有堆栈没有业务上下文，事后无法复现。','异常对象没作为最后参数传入，丢失栈轨迹。'), 1, '0.1.0'),
  ('EX-04-03-02', '为什么不要只用 printStackTrace',   3, 'EX-04-03', 2, NULL, JSON_ARRAY('printStackTrace','日志框架'), 2, NULL, NULL,
     JSON_ARRAY('只用 printStackTrace，异常「消失」在控制台里毫无线索。','生产环境依赖 stderr 排查，日志系统无法采集。'), 1, '0.1.0'),
  ('EX-04-04',    '反模式与易混淆点',                 2, 'EX-04',    4, NULL, NULL, NULL, NULL, NULL, NULL, 1, '0.1.0'),
  ('EX-04-04-01', '吞异常、catch Exception、用异常控流程', 3, 'EX-04-04', 1, '空 catch、一把抓 Exception、用异常做正常分支判断都是反模式。', JSON_ARRAY('吞异常','反模式','catch Exception'), 2, NULL, NULL,
     JSON_ARRAY('空 catch 让故障静默，程序带着错误状态继续运行。','用异常做正常控制流（如越界判断数组结尾），性能极差。'), 1, '0.1.0'),
  ('EX-04-04-02', '易混淆点辨析',                     3, 'EX-04-04', 2, NULL, JSON_ARRAY('throw vs throws','final finally finalize','Error vs Exception'), 2, NULL, NULL,
     JSON_ARRAY('把 throw 与 throws 混用：签名上写 throw、方法体里写 throws。','把 finally 与 finalize 混淆，finalize 已废弃不应依赖。'), 1, '0.1.0'),
  ('EX-04-04-03', '异常的性能代价',                   3, 'EX-04-04', 3, NULL, JSON_ARRAY('性能','栈轨迹','控制流'), 3, NULL, NULL,
     JSON_ARRAY('用异常探测循环边界，每次越界都构造异常、填栈，性能极差。','把「关闭栈轨迹」当作常规优化，实际是极端手段通常不推荐。'), 1, '0.1.0');

-- -------------------------------------------------------------
-- 3. 叶子知识点详解 knowledge_content (36 条, 对应前端 content.js)
-- -------------------------------------------------------------
INSERT INTO `knowledge_content` (kp_id, overview, core_concepts, syntax_rules, app_notes, code, output, example_question, example_answer, example_analysis) VALUES
('EX-01-01-01','异常是方法无法正常完成时，中断正常控制流并沿调用栈向上传递错误信息的机制；相比返回错误码，它更难被调用方忽略。','异常是方法无法正常完成时，中断正常控制流并把错误信息沿调用栈向上传递的机制。相比返回错误码，异常不能被调用方「忘记检查」，且自带类型与栈轨迹，能跨多层传播。','抛出：用 throw 抛出一个 Throwable 实例；处理：调用方用 try-catch 捕获，或继续用 throws 声明，把处理责任继续上抛。','异常适合「出错后一般无法继续」的场景；返回错误码适合高频、可预期的分支。混用会破坏一致性，团队内应约定统一风格。','public int divide(int a, int b) {\n    if (b == 0) {\n        throw new IllegalArgumentException("除数不能为0");\n    }\n    return a / b;\n}','当 b 为 0 时抛出 IllegalArgumentException，程序中断并携带类型、消息与栈轨迹；调用方若不捕获，异常继续沿调用栈向上传播。','为什么推荐用异常而不是返回 -1 表示除零错误？','返回 -1 可能被调用方忽略，程序带着错误值继续运行；异常会强制中断流程，并携带类型、消息与栈轨迹，问题更早暴露。','这段代码在进入除法前先检查除数：b 为 0 时抛 IllegalArgumentException，而不是返回一个魔法值。两者本质区别在于「失败能否被忽略」——返回 -1 只是约定，调用方完全可以不检查；异常则会中断执行，直到有人捕获。用异常把「出错了」和「正常结果」分开表达，能让错误更早暴露、更难被静默吞掉。'),
('EX-01-01-02','异常可按「编译器是否检查」分为受检/非受检，也可按来源分为 JVM 错误、程序缺陷、外部环境与业务规则异常。','异常可按编译器是否检查分为受检/非受检；也可按来源分为 JVM 层错误（Error）、程序缺陷（RuntimeException）、外部环境问题（受检异常）、业务规则异常（自定义异常）。','受检异常必须捕获或声明（throws）；非受检异常（Error 与 RuntimeException 及其子类）不强制处理，编译器不做检查。','分类决定的是「谁必须处理」，而不是把异常划成三六九等；判断一个异常是否受检，只看它是不是 Error 或 RuntimeException 的子类。','// 受检异常：必须处理\nvoid read() throws IOException { }\n\n// 非受检异常：可处理也可不处理\nvoid parse() { throw new IllegalArgumentException(); }','read() 因声明 throws IOException 而编译通过；parse() 抛 IllegalArgumentException 无需声明，因为它属于 RuntimeException 子类。','IOException 和 NullPointerException 分别属于哪一类？','IOException 是受检异常（必须捕获或声明）；NullPointerException 是 RuntimeException 的子类，属于非受检异常。','上面两段代码展示了分类的差异：read() 声明 throws IOException，因为 IOException 是受检异常，不声明就编译不过；parse() 抛 IllegalArgumentException 却无需任何声明，因为它是 RuntimeException 子类。分类的实用价值在于编译期约束——受检异常强迫调用方思考「这里失败了该怎么办」，非受检异常则把责任交给代码正确性本身。'),
('EX-01-02-01','所有可抛出对象都继承 Throwable；它下分 Error 与 Exception 两大分支，RuntimeException 继承 Exception 且非受检。','所有可抛出对象都继承 java.lang.Throwable。Throwable 有两个直接子类：Error 与 Exception；RuntimeException 继承 Exception，属非受检异常。','受检异常 = Exception 中排除 RuntimeException 及其子类之后的部分；Error 与 RuntimeException 都是非受检异常。','判断某个异常是否受检，只看它是不是 Error 或 RuntimeException 的子类型，不要靠「名字里有没有 Runtime」去猜。','Throwable\n├── Error          // JVM 严重问题，不应捕获\n└── Exception\n    ├── RuntimeException  // 非受检\n    └── IOException 等     // 受检','该结构图为层次关系示意，受检异常 = Exception 中排除 RuntimeException 及子类之后的部分。','RuntimeException 是受检异常还是非受检异常？','非受检异常。它是 Exception 的子类，但编译器不强制捕获或声明。','这张树图是理解整个异常体系的关键：Throwable 之下分 Error 和 Exception 两支。Error 表示 JVM 层面的严重问题，Exception 表示程序可处理的问题；Exception 再分出 RuntimeException（非受检）和其余受检异常。记住「Error 和 RuntimeException 都免检」，就抓住了编译期检查规则的全部要点。'),
('EX-01-02-02','Error 表示 JVM 层不可恢复问题（OOM、栈溢出），业务代码不应捕获；Exception 才是程序可处理的问题。','Error 表示 JVM 资源耗尽、链接失败等不可恢复问题（如 OutOfMemoryError、StackOverflowError），业务代码不应捕获；Exception 表示程序可以处理的问题。','捕获 Throwable 会连 Error 一起兜住，通常是不合理的写法；应只捕获具体的 Exception 类型。','不要写 catch (Throwable t) 去吞 Error；内存、栈溢出等问题应让其暴露并终止，而不是「捕获后继续跑」。','// 不推荐：连 Error 一起捕获\ntry { run(); }\ncatch (Throwable t) { /* 危险 */ }','捕获 Throwable 会把 Error 一起兜住；一旦内存耗尽，继续运行通常立即再次崩溃。','捕获 OutOfMemoryError 再继续运行，为什么通常没有意义？','OOM 表示堆已耗尽，捕获后程序很难恢复一致状态，继续运行可能立刻再次崩溃，应让它终止并排查根因。','catch (Throwable t) 会把 Error 也捕获进来，但 Error 代表的是 JVM 层面的不可恢复故障——比如内存耗尽、栈溢出。这类问题发生时进程往往已处于不稳定状态，强行「抢救」只会掩盖问题。正确边界是：Exception 可以处理，Error 应当放行、让它终止并留下现场，再去排查根因。'),
('EX-01-03-01','方法体中可能抛出的受检异常，必须被 catch 捕获或写进 throws 子句，否则编译失败；非受检异常无此要求。','方法体中可能抛出的受检异常，必须被 catch 捕获或写进 throws 子句，否则编译失败；非受检异常无此要求。','编译器典型报错：unreported exception; must be caught or declared to be thrown；构造器和方法遵循同一规则。','throws 只表示「可能抛出」，不代表每次调用都发生；throw new Exception() 这种直接抛 Exception 的写法同样受检查。','// 编译错误：IOException 未被捕获或声明\nvoid read() {\n    new FileInputStream("a.txt");\n}\n\n// 正确：声明或捕获\nvoid read() throws IOException {\n    new FileInputStream("a.txt");\n}','第一段因未捕获/声明 IOException 报 unreported exception；第二段加 throws 后编译通过。','下面代码为什么编译不过？void f() { throw new Exception(); }','Exception 是受检异常，方法既没捕获也没在签名上声明 throws，违反 JLS 11.2 的编译期检查规则。','第一段代码里 new FileInputStream 会抛 FileNotFoundException（IOException 的子类），既没捕获也没声明，于是编译器报 unreported exception。第二段加上 throws IOException 后，处理责任被上抛给调用者，编译通过。这条规则的目的是把「可能失败」显式写进契约，让调用方无法忽略。'),
('EX-01-03-02','调用方能够且应该恢复/决策时用受检异常；编程错误、参数非法用非受检异常。','调用方能够且应该恢复/决策时用受检异常（如文件不存在→上层决定重试或提示）；编程错误、参数非法用非受检异常。','判断标准：业务可恢复 → 受检异常；编程缺陷 → 非受检异常；拿不准时优先选择非受检异常，减少调用点负担。','滥用受检异常会让每个调用点都写一堆 catch，API 变得难用；关键问题是「调用方能否合理处理」。','// 可恢复：文件不存在由调用方决策\nString readConfig() throws IOException { ... }\n\n// 编程错误：参数非法\nvoid setAge(int age) {\n    if (age < 0) throw new IllegalArgumentException();\n}','readConfig() 声明 throws IOException 强制调用方处理；setAge() 参数非法直接抛 IllegalArgumentException。','「用户名重复」这种业务错误用受检还是非受检异常？','若调用方需要据此提示用户换名字，属于可恢复的业务规则，可用受检异常或返回业务结果；纯粹编程校验用非受检异常。','选择受检还是非受检，看的是「调用方有没有办法处理」。文件不存在，调用方可以重试或提示用户，所以 IOException 用受检异常强制处理；年龄传负数属于代码写错了，调用方无法补救，用 IllegalArgumentException 直接暴露即可。把受检异常留给真正可恢复的场景，API 才会清爽。'),
('EX-01-04-01','异常对象三要素——类型回答「哪类问题」、消息回答「什么问题」、栈轨迹回答「在哪里发生」。','异常对象三要素：类型（getClass().getName()）回答「哪类问题」，消息（getMessage()）回答「什么问题」，栈轨迹（getStackTrace()/printStackTrace()）回答「在哪里发生」。','e.getMessage() 取消息；e.getStackTrace() 返回 StackTraceElement 数组；printStackTrace() 直接打印到标准错误流。','排查时先看类型和栈轨迹第一行，再沿 at 帧定位；消息是给人看的，不要依赖它做逻辑判断。','catch (IOException e) {\n    System.out.println(e.getClass().getName()); // java.io.FileNotFoundException\n    System.out.println(e.getMessage());         // 文件不存在\n    e.printStackTrace();                        // 栈轨迹\n}','依次打印异常类名、消息与栈轨迹；排查时先看类型和栈轨迹第一帧。','一条异常日志里，「哪类问题 / 什么问题 / 在哪里发生」分别对应什么？','类型回答哪类问题，消息回答什么问题，栈轨迹回答在哪里发生。','一个异常对象携带三样信息：类型（如 FileNotFoundException）告诉你问题类别；消息（如「文件不存在」）说明具体是什么问题；栈轨迹（一串 at 行）指出发生在哪个类的哪一行。排查时通常先看类型判断方向，再看栈轨迹定位代码，最后用消息确认细节。三要素各司其职，缺一不可。'),
('EX-01-04-02','cause 形成 Caused by 链表示「由哪个底层异常引起」；suppressed 用于 try-with-resources 中 close 抛出的次要异常。','cause 表示「由哪个底层异常引起」，形成 Caused by 链；suppressed 用于 try-with-resources 中 close 抛出的次要异常。','构造器传入 cause：throw new ServiceException(msg, e)；读取根因：getCause()；被抑制异常用 getSuppressed()。','包装异常时务必保留 cause，否则排错只剩一句字符串；suppressed 不覆盖主异常，但日志里要一并查看。','try {\n    read();\n} catch (IOException e) {\n    throw new ServiceException("读取失败", e); // 保留 cause\n}','包装 ServiceException 时保留 cause，日志打印完整 Caused by 链；suppressed 异常用 getSuppressed() 读取。','Caused by 段和 Suppressed 段分别表示什么？','Caused by 是异常链中的根因（底层异常）；Suppressed 是 try-with-resources 中资源关闭时被抑制的次要异常。','包装异常时把原始异常作为第二个参数传入构造器，就形成了异常链：外层 ServiceException 的 getCause() 指向内层 IOException，日志里打印为 Caused by。这保证了根因不丢失。而 suppressed 是另一回事——TWR 关闭资源时若 close 也失败，该异常被「抑制」挂到主异常上，既不让它覆盖主异常，又保留了完整现场。'),
('EX-01-05-01','运行时异常是 RuntimeException 子类，由程序缺陷引起，编译器不强制处理。','运行时异常是 RuntimeException 子类，由程序缺陷引起，编译器不强制处理。','常见触发：NullPointerException 对 null 调用方法或拆箱；ArrayIndexOutOfBoundsException 数组下标越界；ClassCastException 向下转型类型不匹配；NumberFormatException 字符串转数字失败；ArithmeticException 整数除零；IllegalArgumentException 参数不合法；IllegalStateException 对象状态不允许；UnsupportedOperationException 调用未实现的操作。','运行时异常是「代码写错了」的信号，优先修代码而不是到处 try-catch 掩盖。','String s = null;\nint n = s.length();          // NullPointerException\nint x = Integer.parseInt("x"); // NumberFormatException\nint y = 10 / 0;              // ArithmeticException','三行代码分别触发 NullPointerException、NumberFormatException、ArithmeticException。','对 null 引用调用方法会抛出哪个运行时异常？','NullPointerException。','这些运行时异常几乎都源于同一件事——代码本身的缺陷：对 null 调用方法、把非数字字符串转数字、整数除零。它们不被编译器强制处理，所以一旦出现往往直接中断程序。应对方式是修掉产生异常的条件（判空、校验格式、先判断再除），而不是在调用处层层捕获。'),
('EX-01-05-02','受检异常是 Exception 中排除 RuntimeException 后的部分，代表外部环境问题，调用方必须处理。','受检异常是 Exception 中排除 RuntimeException 后的部分，代表外部环境问题，调用方必须处理。','常见受检异常：IOException（含 FileNotFoundException）、SQLException、InterruptedException、ClassNotFoundException、CloneNotSupportedException。','涉及 I/O、数据库、线程中断、反射/克隆等 API 时，先查方法签名是否需要 throws 处理，编译器会替你兜底。','new FileInputStream("a.txt");     // FileNotFoundException\nThread.sleep(1000);            // InterruptedException\nClass.forName("com.Demo");     // ClassNotFoundException','三行代码分别要求处理 FileNotFoundException、InterruptedException、ClassNotFoundException。','Thread.sleep 为什么要求处理 InterruptedException？','因为 sleep 会抛出受检异常 InterruptedException，表示线程被中断，调用方需要处理或声明。','这三行各自对应一类受检异常：文件不存在抛 FileNotFoundException，线程休眠被中断抛 InterruptedException，反射加载类失败抛 ClassNotFoundException。它们都源于「外部环境不可控」，所以编译器要求调用方显式处理。调用这些 API 时，IDE 会直接提示需要 try-catch 或 throws，跟着提示补上即可。'),
('EX-02-01-01','try 包裹可能异常的代码；匹配到 catch 后执行该块，再执行 try-catch 之后的语句。','try 包裹可能异常的代码；匹配到 catch 后执行该块，再执行 try-catch 之后的语句；没有匹配则向上传播。','try 中异常点之后的语句不再执行；catch 可有多个；finally 无论是否异常都会执行。','catch 里要有实际处理动作，空 catch 等于吞异常。','try {\n    int r = 10 / 0;        // 抛异常，后面的语句不执行\n    System.out.println("不会执行");\n} catch (ArithmeticException e) {\n    System.out.println("除数不能为0");\n}\nSystem.out.println("继续执行");','输出「除数不能为0」，随后输出「继续执行」；try 中异常点之后的语句不执行。','try 中抛出异常后，异常点之后的语句还会执行吗？','不会。控制流直接跳到匹配的 catch 块，异常点之后的语句被跳过。','执行到 10/0 时抛 ArithmeticException，try 中后面的打印被跳过，控制流直接进入 catch，输出「除数不能为0」，随后继续执行 try-catch 之后的「继续执行」。关键在于：异常一旦抛出，try 剩余语句就作废，程序跳到第一个匹配的 catch，处理完再回到正常流程。'),
('EX-02-01-02','多个 catch 自上而下匹配，第一个匹配的生效；子类异常必须写在父类之前。','多个 catch 自上而下匹配，第一个匹配的生效，后面的跳过；子类异常必须写在父类之前。','catch (Exception) 在 catch (IOException) 之前会编译报错：exception IOException has already been caught。','catch (Exception e) 连受检带非受检一网打尽，通常意味着处理逻辑没想清楚。','try { read(); }\ncatch (FileNotFoundException e) { }  // 子类在前\ncatch (IOException e) { }            // 父类在后','FileNotFoundException 写在前、IOException 写在后，编译通过；反之报 already been caught。','把 catch (Exception) 写在 catch (IOException) 前面会怎样？','编译错误：IOException 已经被 Exception 捕获，属于 unreachable catch。','catch 按书写顺序自上而下匹配，第一个匹配的就生效。FileNotFoundException 是 IOException 的子类，所以必须写在前面；若把更宽的 IOException 或 Exception 写在前，后面的子类 catch 就永远够不着，编译器直接报「already been caught」。这强迫你把具体异常放前面、宽泛异常放后面兜底。'),
('EX-02-01-03','Java 7+ 用一条 catch 捕获多个无继承关系的异常，减少重复代码。','Java 7+ 用一条 catch 捕获多个无继承关系的异常，减少重复代码。','写法：catch (IOException | SQLException e)；参数隐式 final，不能重新赋值。','并列类型之间不能有继承关系；两个异常的处理逻辑要一致才适合合并。','try {\n    doWork();\n} catch (IOException | SQLException e) {\n    log.error("操作失败", e);\n}','doWork() 抛 IOException 或 SQLException 时统一记录日志；参数隐式 final。','catch (IOException | FileNotFoundException e) 为什么编译报错？','FileNotFoundException 是 IOException 的子类，multi-catch 中并列类型不能有继承关系。','multi-catch 用竖线把多个异常类型并列在同一条 catch 里，前提是这些类型互不继承。FileNotFoundException 是 IOException 的子类，它已经被 IOException 覆盖，再并列就是冗余，编译器会报错。当多种异常需要做同一件事（比如都记录日志）时，multi-catch 能消除重复的 catch 块。'),
('EX-02-02-01','finally 在 try 正常结束、抛异常、执行 return/break/continue 时都会执行；只有 System.exit、JVM 崩溃等不执行。','finally 在 try 正常结束、抛异常、执行 return/break/continue 时都会执行；只有 System.exit、JVM 崩溃等不执行。','语法：try { } finally { }（可以没有 catch）；finally 用于释放资源、恢复状态。','不要在 finally 里写 return 或抛异常，否则会覆盖原控制流。','try {\n    return;\n} finally {\n    System.out.println("仍会执行");\n}','try 中直接 return，finally 仍打印「仍会执行」；System.exit、JVM 崩溃时不执行。','哪些情况下 finally 不会执行？','System.exit()、JVM 崩溃、进程被强制终止等极端情况。','finally 的意义在于「无论如何都要收尾」——正常返回、抛异常、甚至 return 提前退出，finally 都会执行。上面代码即使 try 里直接 return，finally 里的打印依然会输出。唯一的例外是 System.exit() 或 JVM 崩溃这类进程被直接终止的情况，此时连 finally 都来不及执行。'),
('EX-02-02-02','finally 中的 return 会覆盖 try/catch 已确定的返回值，并能吞掉正在传播的异常。','finally 中的 return 会覆盖 try/catch 已确定的返回值，并能吞掉正在传播的异常。','return 表达式在进入 finally 之前已求值；finally 改基本类型局部变量不影响已确定的返回值。','避免在 finally 里 return / throw / break / continue，否则结果难以预料。','static int f() {\n    try { return 1; }\n    finally { return 2; }   // 覆盖为 2\n}\nSystem.out.println(f());   // 输出 2','f() 输出 2；try 的 return 1 被 finally 的 return 2 覆盖。','try 里 return 1、finally 里 return 2，方法返回几？','返回 2，finally 中的 return 覆盖了 try 的返回值。','这个方法最后返回 2 而不是 1：try 里的 return 1 先确定了返回值，但 finally 里的 return 2 又把它覆盖了。同理，finally 里抛异常会覆盖正在传播的异常。另一个细节是，return 后面的表达式在进 finally 之前就已求值，所以 finally 里修改局部变量并不影响那个已经算好的返回值。'),
('EX-02-03-01','try-with-resources（TWR）自动关闭资源，资源类必须实现 AutoCloseable（Closeable 是其子接口）。','try-with-resources（TWR）自动关闭资源，资源类必须实现 AutoCloseable（Closeable 是其子接口）。','写法：try (资源声明) { }；括号内可声明多个资源；Java 9+ 可用 effectively final 变量。','资源变量在 try 块内隐式 final，不能重新赋值；关闭顺序是声明顺序的逆序。','try (FileInputStream in = new FileInputStream("a.txt");\n     FileOutputStream out = new FileOutputStream("b.txt")) {\n    copy(in, out);\n} // 自动按逆序关闭 out、in','try 块结束后按声明顺序的逆序自动关闭 out、in，无需手写 finally。','TWR 要求资源类实现哪个接口？','AutoCloseable（Closeable 是其子接口，close() 抛出 IOException）。','把资源声明写在 try 后面的括号里，Java 会在块结束时自动调用 close() 释放资源，不用再手写 finally。这里声明了两个资源 in 和 out，块结束后会按声明顺序的逆序自动关闭 out、in。资源类必须实现 AutoCloseable，这是 TWR 的硬性前提。'),
('EX-02-03-02','多个资源按声明顺序的逆序关闭；try 块与 close 同时抛异常时，try 的异常继续传播，close 的异常被标记为 suppressed。','多个资源按声明顺序的逆序关闭；try 块与 close 同时抛异常时，try 的异常继续传播，close 的异常被标记为 suppressed。','用 Throwable.getSuppressed() 读取被抑制的异常；关闭顺序为后声明的先关闭。','被抑制异常不覆盖主异常，但日志里要一并查看，别漏掉关闭阶段的问题。','try (A a = new A(); B b = new B()) {\n    throw new RuntimeException("body");\n} // close 抛的异常进 getSuppressed()','输出 main: body failed，再输出 suppressed: B close failed；close 异常不覆盖主异常。','try 块和 close() 同时抛异常，哪个会被抑制？','close() 抛出的异常被抑制（suppressed），try 块的异常继续向外传播。','当 try 块先抛异常、随后 close() 也抛异常时，两个异常不能同时传播。Java 规定主异常（try 块的）继续向外抛，close() 的异常被挂到主异常上标记为 suppressed。这样既保住了「业务上真正的错误」，又没有丢资源关闭阶段的异常——用 getSuppressed() 就能把它取出来看。'),
('EX-02-04-01','捕获后做什么取决于当前层是否具备处理能力：能恢复就恢复/重试，不能就包装后重抛。','捕获后做什么取决于当前层是否具备处理能力：能恢复就恢复/重试，不能就包装后重抛。','常用动作：恢复默认值、有限次数重试、包装成业务异常重抛、转换为返回码。','不能「记个日志继续往下走」，这会把故障静默，破坏数据一致性。','try {\n    save(order);\n} catch (SQLException e) {\n    throw new ServiceException("保存订单失败", e); // 包装重抛\n}','save(order) 失败时包装成 ServiceException 并保留 cause 重抛，由上层决策。','当前层无法处理异常时，正确的做法是什么？','包装成更合适的异常并重抛，同时保留原始异常作为 cause。','捕获异常后有四类常见动作：恢复（给默认值）、重试（有限次数）、包装重抛（转成上层能理解的异常）、转换返回（把异常转成返回值）。关键判断是「当前层能不能处理」——能就处理，不能就包装重抛，绝不「记个日志继续往下走」，否则错误状态会悄悄蔓延。'),
('EX-02-04-02','包装异常时保留根因：throw new ServiceException("保存用户失败", e)。','包装异常时保留根因：throw new ServiceException("保存用户失败", e)。','错误写法 throw new RuntimeException(e.getMessage()) 会断掉异常链。','保留 cause 才能让上层看到完整 Caused by 链，定位真正的根因。','catch (IOException e) {\n    // 正确：保留 cause\n    throw new ServiceException("读取失败", e);\n}','正确写法保留完整 Caused by 链；只传 getMessage() 会丢失原始异常和栈轨迹。','throw new RuntimeException(e.getMessage()) 有什么问题？','只保留了消息字符串，丢失了原始异常对象和栈轨迹，异常链断裂，排错困难。','包装重抛时要把原始异常作为第二个参数传进构造器，这样新的 ServiceException 内部保存了 cause，日志里能看到完整的 Caused by 链。若只传 e.getMessage()，就只剩一句字符串，原始栈轨迹和异常类型全部丢失，上层根本定位不到真正的出错位置。'),
('EX-03-01-01','throw 后必须是 Throwable 实例；throw null 会抛 NPE。','throw 后必须是 Throwable 实例；throw null 会抛 NPE。','写法：throw new XxxException("消息")；抛受检异常同样受「捕获或声明」约束。','不要 throw 非 Throwable 对象（编译错误）；不要依赖 throw null 的诡异行为。','void check(int x) {\n    if (x < 0) throw new IllegalArgumentException("x 不能为负");\n}','x 为负时抛出 IllegalArgumentException；抛受检异常同样受「捕获或声明」约束。','throw null 会发生什么？','抛出 NullPointerException。','throw 后面必须跟一个 Throwable 实例，new IllegalArgumentException("x 不能为负") 就是构造并抛出一个异常对象。如果写 throw null，运行时会抛出 NullPointerException——因为 Java 内部会对抛出对象做非空校验。受检异常被 throw 后，同样要满足「捕获或声明」。'),
('EX-03-01-02','异常对象可以复用，但栈轨迹是创建时填充的，重复 throw 会让栈轨迹指向旧位置。','异常对象可以复用，但栈轨迹是创建时填充的，重复 throw 会让栈轨迹指向旧位置。','栈轨迹在异常构造时填充，重新 throw 不刷新；需要新栈轨迹时 new 新异常或调 fillInStackTrace()。','排错时旧栈轨迹会误导人，指向第一次抛出而非当前抛出点。','Exception e = new Exception("a");\ntry { throw e; } catch (Exception ex) { }\ntry { throw e; } catch (Exception ex) { ex.printStackTrace(); } // 仍是旧栈','同一个对象抛两次，printStackTrace 仍显示第一次抛出点。','同一个异常对象抛两次，栈轨迹会更新吗？','不会，栈轨迹在创建时填充，重复抛出仍指向旧位置。','异常对象的栈轨迹在它被 new 出来的那一刻就固定了。同一个对象第一次 throw 后，栈轨迹记录的是第一次的抛出点；第二次再 throw 同一个对象，栈轨迹并不会刷新，仍指向旧位置。排错时这会严重误导人——所以需要新栈轨迹时，要么 new 新异常，要么调 fillInStackTrace() 重填。'),
('EX-03-02-01','throws 把处理责任转移给调用者；声明的是「可能抛出」。','throws 把处理责任转移给调用者；声明的是「可能抛出」。','main 也可以 throws，此时交给 JVM 打印栈并终止。','throws 列得越宽，调用者负担越重；只声明真正可能抛出的异常。','void load() throws IOException {\n    new FileInputStream("a.txt");\n}\n// 调用者必须处理或继续 throws','load() 声明 throws IOException，调用者必须 try-catch 或继续 throws 上抛。','方法声明 throws IOException 后，调用者有哪些选择？','调用者可以 try-catch 捕获，也可以继续在签名上 throws 声明，把责任再上抛。','方法声明 throws IOException，表示「我可能抛这个异常，但我不处理，交给调用者」。调用者拿到责任后有两个选择：自己 try-catch 捕获处理，或者继续在自己的签名上写 throws，把责任再往上抛。责任一层层上抛，最终要么有人捕获，要么抛到 main 交给 JVM 打印栈并终止。'),
('EX-03-02-02','子类重写方法不能抛出比父类更宽泛的受检异常，可以不抛或抛更窄的；对非受检异常无限制。','子类重写方法不能抛出比父类更宽泛的受检异常，可以不抛或抛更窄的；对非受检异常无限制。','父类 throws IOException，子类可 throws FileNotFoundException，但不能 throws Exception。','该规则保证里氏替换：调用方按父类契约准备即可；接口实现同理。','class P { void f() throws IOException { } }\nclass C extends P {\n    @Override void f() throws FileNotFoundException { } // 合法（更窄）\n}','父类 throws IOException，子类 throws FileNotFoundException 合法；throws Exception 编译错误。','父类方法 throws IOException，子类重写时声明 throws Exception 合法吗？','不合法，编译错误：不能抛出比父类更宽泛的受检异常。','父类 f() 声明 throws IOException，调用方只需要准备处理 IOException。子类重写时若声明 throws Exception，等于扩大了契约——调用方按父类类型使用子类对象时，会突然冒出一个没准备的异常。为保证里氏替换，重写方法只能缩小或不扩大受检异常范围：throws FileNotFoundException 合法，throws Exception 编译错误。'),
('EX-03-03-01','异常从抛出点开始，逐层向上寻找匹配的 catch，途经的每个方法帧依次出栈；出栈过程中 finally 会执行。','异常从抛出点开始，逐层向上寻找匹配的 catch，途经的每个方法帧依次出栈；出栈过程中 finally 会执行。','匹配规则：从最内层 catch 开始，找不到就继续向调用者传播；每一层的 finally 都会执行。','理解栈展开是定位异常的关键：异常在哪一层被捕获，哪一层 finally 执行。','void a() { b(); }\nvoid b() { c(); }\nvoid c() { throw new RuntimeException(); }\n// 异常从 c 抛出，沿 b、a 向上找 catch','异常从 c 抛出，沿 c→b→a 向上找 catch，各层 finally 依次执行。','异常在方法 c 抛出、方法 a 才捕获，传播路径是什么？','c → b → a，逐层向上寻找匹配的 catch，途经方法的 finally 依次执行。','异常在 c 中抛出后，JVM 先在 c 里找匹配的 catch，找不到就退出 c 的栈帧、进入 b，再找不到进入 a……这个过程叫「栈展开」。每退出一层，该层的 finally 都会先执行。直到某层有匹配的 catch 才停下处理，否则一直展开到 main，最终交给 JVM 终止线程。'),
('EX-03-03-02','栈轨迹第一行是异常类型+消息；at 行自上而下是「抛出点→入口」；先找第一个属于自己项目包的帧。','栈轨迹第一行是异常类型+消息；at 行自上而下是「抛出点→入口」；先找第一个属于自己项目包的帧。','格式：类名.方法名(文件名:行号)；Caused by 段才是根因。','遇到 InvocationTargetException、UndeclaredThrowableException 等包装异常，必须继续看 cause。','Exception in thread "main" java.lang.NullPointerException\n    at com.demo.User.getName(User.java:42)  // 先看这行\n    at com.demo.Main.main(Main.java:10)','先看 User.getName(User.java:42) 这一帧，通常就是真正出错位置；Caused by 段才是根因。','阅读栈轨迹时，优先看哪一帧？','第一个属于自己项目包名的帧，那一行通常就是真正出问题的地方。','读栈轨迹别从头到尾硬看。第一行是异常类型和消息，at 行按「抛出点到入口」的顺序排列。真正的技巧是：先找到第一个属于你自己项目包名（如 com.demo）的帧——这一行通常就是出错代码。它上面的帧多是框架调用，下面的帧是 main 或线程入口。若有 Caused by 段，最底层的才是根因。'),
('EX-03-03-03','线程出现未捕获异常时，交给 Thread.UncaughtExceptionHandler；默认实现打印栈并终止该线程（不是整个 JVM）。','线程出现未捕获异常时，交给 Thread.UncaughtExceptionHandler；默认实现打印栈并终止该线程（不是整个 JVM）。','可自定义：Thread.setDefaultUncaughtExceptionHandler()。','子线程崩溃不影响主线程；主线程异常才会导致程序结束。','Thread t = new Thread(() -> { throw new RuntimeException(); });\nt.setUncaughtExceptionHandler((th, e) -> log.error("线程异常", e));\nt.start();','子线程抛出未捕获异常，主线程继续运行；主线程异常才导致程序结束。','子线程抛出未捕获异常，主线程会跟着终止吗？','不会，默认只终止抛出异常的该线程；主线程异常才会导致程序结束。','异常一路传播到线程最外层仍没人捕获时，就交给该线程的 UncaughtExceptionHandler 处理。默认处理器只打印栈并终止「当前线程」，其它线程照常运行——所以子线程崩了，主线程并不会跟着挂。若要统一兜底，可以用 setDefaultUncaughtExceptionHandler 注册一个全局处理器记录日志。'),
('EX-04-01-01','业务上可恢复、要求调用方显式处理 → 继承 Exception；编程错误、调用方无法处理 → 继承 RuntimeException。','业务上可恢复、要求调用方显式处理 → 继承 Exception；编程错误、调用方无法处理 → 继承 RuntimeException。','class XxxException extends Exception（受检）或 extends RuntimeException（非受检）。','团队内要统一，不能同一项目两种风格混用。','public class BusinessException extends Exception { }        // 受检\npublic class IllegalParamException extends RuntimeException { } // 非受检','BusinessException 受检、IllegalParamException 非受检，决定各自是否强制处理。','参数校验失败应该继承哪个异常类？','属于编程错误、调用方无法恢复，继承 RuntimeException（或直接抛 IllegalArgumentException）。','自定义异常继承哪个父类，决定了它受不受编译期检查。可恢复的业务错误（如余额不足）继承 Exception，强迫调用方处理；编程错误（如参数非法）继承 RuntimeException，让它自然暴露。判断标准依旧是「调用方能否合理处理」——参数校验失败调用方无法补救，所以选非受检。'),
('EX-04-01-02','至少提供 (String message) 与 (String message, Throwable cause) 两个构造器；类名以 Exception 结尾。','至少提供 (String message) 与 (String message, Throwable cause) 两个构造器；类名以 Exception 结尾。','实现 Serializable 时建议写 serialVersionUID；需要业务字段（错误码、订单号）时加字段与 getter。','不要为了「显得规范」造一堆没语义的异常，每个异常都应对应一类真实错误。','public class OrderException extends RuntimeException {\n    public OrderException(String msg) { super(msg); }\n    public OrderException(String msg, Throwable cause) { super(msg, cause); }\n}','OrderException 提供两个构造器，包装重抛时可保留 cause。','自定义异常至少需要提供哪两个构造器？','(String message) 和 (String message, Throwable cause)。','一个合格的自定义异常至少要能传消息、能传根因，所以提供 (String message) 和 (String message, Throwable cause) 两个构造器是标配——后者用于包装重抛时保留 cause。若还要携带错误码、订单号等业务信息，再加对应字段和 getter。类名以 Exception 结尾，一眼可辨。'),
('EX-04-02-01','DAO 层把 SQLException 转译为数据访问异常，Service 层转译为业务异常，Controller 层统一转成响应。','DAO 层把 SQLException 转译为数据访问异常，Service 层转译为业务异常，Controller 层统一转成响应。','每层只处理「这一层能处理」的异常，其余包装后上抛；转译时保留 cause。','不要在最底层就 catch 掉所有异常并吞掉；分层转译要保留 cause。','// DAO 层\ntry { query(); } catch (SQLException e) {\n    throw new DataAccessException("查询失败", e);\n}','DAO 层捕获 SQLException 包装为 DataAccessException 上抛，保留 cause。','SQLException 应该在 DAO 层还是 Controller 层处理？','在 DAO 层转译为数据访问异常，Controller 层只处理业务异常，各层各司其职。','分层架构里，每一层只说自己的「语言」：DAO 层接触 SQLException，就把它转译成 DataAccessException 再上抛；Service 层再转译成 BusinessException；Controller 层统一转成响应体。这样上层不用关心底层的数据库细节。转译时保留 cause，根因才不会丢。'),
('EX-04-02-02','@RestControllerAdvice + @ExceptionHandler 集中处理异常，配合统一返回体；业务异常里带 code 直接映射。','@RestControllerAdvice + @ExceptionHandler 集中处理异常，配合统一返回体；业务异常里带 code 直接映射。','@ExceptionHandler(BusinessException.class) 方法返回统一响应体。','Spring 相关内容只作应用案例，核心考点仍是 Java 异常本身。','@RestControllerAdvice\npublic class GlobalExceptionHandler {\n    @ExceptionHandler(BusinessException.class)\n    public Result handle(BusinessException e) {\n        return Result.fail(e.getCode(), e.getMessage());\n    }\n}','BusinessException 被集中拦截，返回 Result.fail(code, message)。','Spring 中集中处理 Controller 抛出的异常用哪个注解？','@RestControllerAdvice 配合 @ExceptionHandler。','用 @RestControllerAdvice 定义一个全局异常处理器，再用 @ExceptionHandler 指定要拦截的异常类型，就能把散落在各 Controller 的 try-catch 收拢到一处，统一返回 Result.fail(code, message)。业务异常里带上 code，就能直接映射成接口返回码，前端据此统一处理。这是 Java 异常在框架层的典型应用。'),
('EX-04-02-03','@Transactional 默认只对 RuntimeException 与 Error 回滚，抛受检异常需 rollbackFor = Exception.class。','@Transactional 默认只对 RuntimeException 与 Error 回滚，抛受检异常需 rollbackFor = Exception.class。','接口层统一 code/message；事务回滚按异常类型决定。','受检异常默认不回滚是常见坑，跨层事务场景务必显式声明 rollbackFor。','@Transactional(rollbackFor = Exception.class)\npublic void save() throws IOException { ... }','显式声明 rollbackFor = Exception.class 后，受检异常也触发回滚。','@Transactional 默认对受检异常会回滚吗？','不会，默认只对 RuntimeException 和 Error 回滚，受检异常需显式 rollbackFor。','Spring 事务默认只在遇到 RuntimeException 或 Error 时回滚——这是很多人踩过的坑：方法抛了受检异常，事务却不回滚，数据被提交了一半。要让受检异常也触发回滚，必须显式写 @Transactional(rollbackFor = Exception.class)。理解这一点，才能在跨层事务里避免「以为回滚了其实没有」的问题。'),
('EX-04-03-01','ERROR 记异常对象与关键业务参数，WARN 记可恢复问题，DEBUG 记细节；一条合格日志要能回答「谁、做什么、什么参数、什么异常」。','ERROR 记异常对象与关键业务参数，WARN 记可恢复问题，DEBUG 记细节；一条合格日志要能回答「谁、做什么、什么参数、什么异常」。','写法：log.error("保存订单失败, orderId={}", id, e)；把异常对象作为最后参数。','日志要带上业务上下文（用户 ID、订单号），否则只有堆栈无法复现问题。','catch (SQLException e) {\n    log.error("保存订单失败, orderId={}", order.getId(), e);\n}','log.error("保存订单失败, orderId={}", id, e) 记录上下文并打印完整栈。','一条合格的 ERROR 日志应包含哪些信息？','谁、做了什么、关键参数、异常对象（含栈轨迹）。','日志不是越少越好，也不是越多越好。ERROR 级别要记异常对象和关键业务参数——比如「哪个订单保存失败了」；把异常对象 e 作为最后一个参数传给 log.error，日志框架会自动打印完整栈轨迹。有了「谁、做什么、什么参数、什么异常」这四要素，事后才能复现和定位。'),
('EX-04-03-02','printStackTrace 输出到 stderr，没有时间/级别/上下文，生产环境常被丢弃、无法被日志系统采集。','printStackTrace 输出到 stderr，没有时间/级别/上下文，生产环境常被丢弃、无法被日志系统采集。','应传异常对象给日志框架：log.error("msg", e)。','只 printStackTrace 会让异常「消失」在控制台里，排查时毫无线索。','// 反例\ncatch (Exception e) { e.printStackTrace(); }\n// 正确\ncatch (Exception e) { log.error("操作失败", e); }','反例只打 stderr；正确做法 log.error("操作失败", e) 保留时间、级别与可检索性。','printStackTrace 相比日志框架差在哪？','无时间、级别、上下文，输出到 stderr 且不被日志系统采集。','printStackTrace 只是把栈打到标准错误流，没有时间戳、没有级别、没有业务上下文，生产环境里往往被重定向或丢弃，也没法被日志平台采集检索。正确做法是把异常对象交给日志框架（log.error("操作失败", e)），这样既保留了栈，又带上了时间、级别和可检索性。'),
('EX-04-04-01','空 catch、只 printStackTrace、catch (Exception e) 一把抓、用异常做正常分支、catch 后 return null 掩盖失败，都是反模式。','空 catch、只 printStackTrace、catch (Exception e) 一把抓、用异常做正常分支、catch 后 return null 掩盖失败，都是反模式。','正确做法：捕获具体异常、记录日志、必要时包装重抛。','吞异常会让故障静默，程序带着错误状态继续运行。','// 反例\ntry { save(order); } catch (Exception e) { }\n// 正确\ntry { save(order); } catch (SQLException e) {\n    log.error("保存失败", e);\n    throw new ServiceException("保存失败", e);\n}','反例空 catch 吞掉异常；正确写法捕获具体 SQLException、记录上下文并包装重抛。','空 catch 块的主要危害是什么？','故障被静默，程序带着错误状态继续运行，排查时毫无线索。','左边反例的空 catch 把异常吞掉，程序当作什么都没发生继续跑，错误状态一路蔓延，等出问题时已无从排查。右边的正确写法是：捕获具体的 SQLException，记录关键上下文，再包装成 ServiceException 上抛。异常处理的底线是「要么处理掉，要么把信息传出去」，绝不能无声吞掉。'),
('EX-04-04-02','常见易混点：throw vs throws、final/finally/finalize、Error vs Exception、受检 vs 运行时、catch 与 finally 的执行顺序。','常见易混点：throw vs throws、final/finally/finalize、Error vs Exception、受检 vs 运行时、catch 与 finally 的执行顺序。','throw 抛异常（方法体内）；throws 声明异常（方法签名上）；final 修饰符；finally 清理块；finalize 已废弃。','记住「throws 在方法签名上，throw 在方法体内」，其余易混点逐个对比记忆。','void f() throws IOException {   // throws 声明\n    throw new IOException();      // throw 抛出\n}','throws 声明在方法签名、throw 抛出在方法体；final/finally/finalize 各司其职。','throw 和 throws 的区别是什么？','throw 是语句，用于抛出异常对象；throws 是方法声明，表示该方法可能抛出的异常类型。','throw 和 throws 只差一个 s，却完全是两回事：throw 出现在方法体里，后面跟一个异常对象，动作是「抛出」；throws 出现在方法签名上，后面跟异常类型，作用是「声明可能抛出」。final 是修饰符、finally 是清理块、finalize 是已废弃的回收回调，也常被混为一谈，需要对照记忆。'),
('EX-04-04-03','构造异常会填充栈轨迹，代价远高于普通分支；不要在高频循环里用异常控制流程。','构造异常会填充栈轨迹，代价远高于普通分支；不要在高频循环里用异常控制流程。','用异常做正常控制流是反模式；「关栈轨迹」是极端优化，通常不推荐。','异常只在真正「异常」时抛出；正常分支用条件判断。','// 反例：用异常控制流程\nfor (int i = 0; ; i++) {\n    try { arr[i] = ...; } catch (ArrayIndexOutOfBoundsException e) { break; }\n}\n// 正确：用长度判断\nfor (int i = 0; i < arr.length; i++) { ... }','反例每次越界都构造异常填栈；正确用 arr.length 判断，零额外开销。','为什么不要用异常来控制正常循环流程？','构造异常要填充栈轨迹，代价远高于普通判断，高频场景会严重拖慢性能。','new 一个异常对象时，JVM 要填充整条栈轨迹，这个开销比一次普通的 if 判断大得多。左边反例用 ArrayIndexOutOfBoundsException 来「探测」数组结尾，每次越界都要构造异常、填栈，性能极差；右边直接用 arr.length 判断，零开销。异常只该留给真正的异常情况，正常流程用条件判断。');

-- -------------------------------------------------------------
-- 4. 知识片段 chunk (9 条)
-- -------------------------------------------------------------
INSERT INTO `chunk` (chunk_id, kb_version, title, type, difficulty, text, code_language, code, code_expected_output, source_id, source_title, source_url, source_locator, source_license, keywords, min_jdk, status, updated_at) VALUES
('EX-CH-0001','0.1.0','Throwable 继承体系：Error、Exception 与 RuntimeException','concept',1,'Java 中所有能被 throw 的对象都继承自 java.lang.Throwable。Throwable 有两个直接子类：Error 与 Exception。Error 表示 JVM 层面的严重问题，例如 OutOfMemoryError 和 StackOverflowError，应用程序通常不应该捕获；Exception 表示程序可以处理的问题。Exception 下面最重要的分支是 RuntimeException 及其子类，它们属于非受检异常，编译器不强制处理；Exception 的其余子类，例如 IOException、SQLException，属于受检异常，必须被 catch 捕获，或者在方法上使用 throws 声明。判断一个具体异常是否受检，只需要看它的类型是不是 Error 或 RuntimeException 的子类型。',NULL,NULL,NULL,'SRC-ORACLE-01','The Java Tutorials — Exceptions','https://docs.oracle.com/javase/tutorial/essential/exceptions/','The Java Tutorials › Essential Java Classes › Exceptions › What Is an Exception?','Oracle 文档，学习用途注明出处',JSON_ARRAY('Throwable','Error','Exception','RuntimeException','继承体系'),8,'active','2026-11-21'),
('EX-CH-0002','0.1.0','受检异常的编译期检查规则：捕获或声明，否则编译失败','syntax',2,'受检异常的编译期检查规则来自 Java 语言规范第 11.2 节：如果一个方法或构造器的 throws 子句没有声明某个受检异常，那么这个受检异常不允许从方法体中抛出——要么在方法体内用 try-catch 捕获，要么把它写进 throws 子句交给调用者处理。非受检异常，即 Error、RuntimeException 及其子类，不受这条规则约束。两个容易被忽略的点：第一，throw new Exception() 这种直接抛 Exception 的写法同样受检查；第二，方法签名上写了 throws 只表示可能抛出，不代表每次调用都会真的发生。编译器给出的典型提示是 unreported exception; must be caught or declared to be thrown。',NULL,NULL,NULL,'SRC-JLS-01','Java Language Specification SE 17, Chapter 11: Exceptions','https://docs.oracle.com/javase/specs/jls/se17/html/jls-11.html','§11.2 Compile-Time Checking of Exceptions','规范文本，引用条款',JSON_ARRAY('受检异常','编译错误','throws','unreported exception','JLS 11.2'),8,'active','2026-11-21'),
('EX-CH-0003','0.1.0','catch 从上到下匹配，子类异常必须写在父类之前','syntax',2,'一个 try 可以跟多个 catch，JVM 从上到下依次匹配，只有第一个匹配成功的 catch 会被执行，后面的 catch 直接跳过。正因为如此，子类异常必须写在父类异常之前；如果把 catch (Exception e) 写在前面，后面再写 catch (IOException e)，编译器会报错 exception IOException has already been caught。反过来说，如果所有 catch 都没有匹配上，这个异常会继续向调用者传播，但 finally 仍然会执行。catch (Exception e) 能同时捕获受检异常和运行时异常，通常说明处理逻辑没有想清楚，应当尽量捕获具体的异常类型。',NULL,NULL,NULL,'SRC-ORACLE-01','The Java Tutorials — Exceptions','https://docs.oracle.com/javase/tutorial/essential/exceptions/','The Java Tutorials › Exceptions › Catching and Handling Exceptions › The catch Blocks','Oracle 文档，学习用途注明出处',JSON_ARRAY('catch','匹配顺序','already been caught','子类父类'),8,'active','2026-11-21'),
('EX-CH-0004','0.1.0','finally 中的 return 会覆盖 try 的返回值','output',3,'finally 块在 try 或 catch 结束之前一定会执行，包括 try 中已经执行了 return 的情况。如果 finally 里也写了 return，这个 return 会覆盖 try 中已经确定的返回值，方法最终返回 finally 里的值；同样的道理，finally 中抛出异常会覆盖原本正在传播的异常。另一个常见细节是：return 后面的表达式在进入 finally 之前就已经求值完成，所以 finally 中修改基本类型局部变量并不会改变已经确定的返回值。finally 不执行的情形只有 System.exit、JVM 崩溃等极端情况。','java','public class FinallyReturn {\n    static int f() {\n        try {\n            return 1;\n        } finally {\n            return 2;\n        }\n    }\n\n    public static void main(String[] args) {\n        System.out.println(f());\n    }\n}','2','SRC-ORACLE-01','The Java Tutorials — Exceptions','https://docs.oracle.com/javase/tutorial/essential/exceptions/','The Java Tutorials › Exceptions › The finally Block','Oracle 文档，学习用途注明出处',JSON_ARRAY('finally','return','覆盖','输出预测'),8,'active','2026-11-21'),
('EX-CH-0005','0.1.0','try-with-resources 的关闭顺序与抑制异常','output',3,'try-with-resources 的多个资源按声明顺序的逆序关闭，也就是后声明的先关闭，这一点和嵌套 try-finally 的语义一致。如果 try 块抛出了异常，随后 close() 也抛出了异常，那么 try 块的异常会继续向外传播，close() 抛出的异常会被标记为抑制异常（suppressed），不会覆盖主异常。可以通过 Throwable.getSuppressed() 拿到这些被抑制的异常，日志框架也会把它们打印在 Suppressed 段落下。try 括号中声明的资源变量隐式带有 final 语义，不能在 try 块内重新赋值。','java','public class SuppressedDemo {\n    static class R implements AutoCloseable {\n        private final String name;\n        R(String name) { this.name = name; }\n        public void close() {\n            throw new IllegalStateException(name + " close failed");\n        }\n    }\n\n    public static void main(String[] args) {\n        try (R a = new R("A"); R b = new R("B")) {\n            throw new RuntimeException("body failed");\n        } catch (RuntimeException e) {\n            System.out.println("main: " + e.getMessage());\n            System.out.println("suppressed: " + e.getSuppressed()[0].getMessage());\n        }\n    }\n}','main: body failed\nsuppressed: B close failed','SRC-JDKAPI-01','JDK 17 API — java.lang.Throwable / AutoCloseable','https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/lang/Throwable.html','AutoCloseable.close() / Throwable.getSuppressed()','Oracle 文档，学习用途',JSON_ARRAY('try-with-resources','关闭顺序','suppressed','getSuppressed','AutoCloseable'),7,'active','2026-11-21'),
('EX-CH-0006','0.1.0','怎么读栈轨迹：先找第一个属于自己项目包的帧','faq',2,'阅读 Java 栈轨迹的方法是：第一行给出异常的全限定类名和消息；随后每一行以 at 开头，格式是 类名.方法名(文件名:行号)，自上而下表示从抛出点一直到调用入口。定位时不要从头读，先找第一个属于自己项目包名的帧，那一行通常就是真正出问题的地方；它上面的帧多是框架调用，下面的帧是 main 或线程入口。如果看到 Caused by 段落，说明这是异常链，最底层的 Caused by 往往才是根因。遇到 InvocationTargetException 或 UndeclaredThrowableException 这类包装异常时，必须继续看 cause。',NULL,NULL,NULL,'SRC-JLS-01','Java Language Specification SE 17, Chapter 11: Exceptions','https://docs.oracle.com/javase/specs/jls/se17/html/jls-11.html','§11.2 与 java.lang.Throwable#printStackTrace 行为','规范文本，引用条款',JSON_ARRAY('栈轨迹','stack trace','Caused by','定位','排错'),8,'active','2026-11-21'),
('EX-CH-0007','0.1.0','反模式：空 catch 与只打印栈轨迹','mistake',2,'最常见的异常处理反模式是吞异常：catch 块里什么都不写，或者只写一句 e.printStackTrace()。前者的后果是故障被静默，程序带着错误状态继续运行，排查时毫无线索；后者在生产环境中通常输出到标准错误流，没有时间、级别和业务上下文，也不被日志系统采集。正确的做法是捕获具体的异常类型，用日志框架记录异常对象和关键业务参数，例如用户 ID、订单号；如果当前层无法处理，就包装成更合适的异常重新抛出，并保留原始异常作为 cause，例如 throw new ServiceException("保存订单失败", e)。','java','// 反例\ntry {\n    save(order);\n} catch (Exception e) {\n    e.printStackTrace();\n}\n\n// 正确写法\ntry {\n    save(order);\n} catch (SQLException e) {\n    log.error("保存订单失败, orderId={}", order.getId(), e);\n    throw new ServiceException("保存订单失败", e);\n}',NULL,'SRC-ORACLE-01','The Java Tutorials — Exceptions','https://docs.oracle.com/javase/tutorial/essential/exceptions/','The Java Tutorials › Exceptions › Advantages of Exceptions（配合 Effective Java 条目 77）','Oracle 文档，学习用途注明出处',JSON_ARRAY('吞异常','printStackTrace','反模式','cause','日志'),8,'active','2026-11-21'),
('EX-CH-0008','0.1.0','常见运行时异常与触发场景对照','concept',1,'运行时异常是 RuntimeException 的子类，由程序缺陷引起，编译器不强制处理。常见的有：NullPointerException，对 null 引用调用方法、访问字段或自动拆箱时抛出；ArrayIndexOutOfBoundsException，数组下标越界；ClassCastException，向下转型时类型不匹配；NumberFormatException，把非数字字符串传给 Integer.parseInt 等方法；ArithmeticException，整数除以零；IllegalArgumentException，方法参数不合法；IllegalStateException，对象当前状态不允许该操作；UnsupportedOperationException，调用了未实现的操作，例如对 Arrays.asList 的结果做增删。',NULL,NULL,NULL,'SRC-JDKAPI-01','JDK 17 API — java.lang.Throwable / AutoCloseable','https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/lang/Throwable.html','java.lang 包各异常类的类文档','Oracle 文档，学习用途',JSON_ARRAY('NullPointerException','ArrayIndexOutOfBoundsException','ClassCastException','NumberFormatException','运行时异常'),8,'active','2026-11-21'),
('EX-CH-0009','0.1.0','重写方法不能抛出比父类更宽的受检异常','syntax',3,'Java 规定，子类重写父类方法时，重写方法声明的受检异常不能比父类方法更宽泛：可以不抛、可以抛更窄的子类异常，也可以抛父类声明过的异常，但不能新增父类没有声明的受检异常。例如父类方法声明 throws IOException，子类可以声明 throws FileNotFoundException，因为后者是前者的子类；反过来，父类声明 throws IOException，子类声明 throws Exception 就是编译错误。这条限制对非受检异常不适用，运行时异常可以随意增加。实现接口方法时遵循同样的规则。规则的目的是保证里氏替换：用父类引用调用时，调用方按父类的 throws 契约做准备就足够了。',NULL,NULL,NULL,'SRC-JLS-01','Java Language Specification SE 17, Chapter 11: Exceptions','https://docs.oracle.com/javase/specs/jls/se17/html/jls-11.html','§8.4.8.3 Requirements in Overriding and Hiding','规范文本，引用条款',JSON_ARRAY('重写','override','受检异常','里氏替换','throws'),8,'active','2026-11-21');

-- -------------------------------------------------------------
-- 5. 片段-知识点关联 chunk_kp (9 条)
-- -------------------------------------------------------------
INSERT INTO `chunk_kp` (chunk_id, kp_id) VALUES
('EX-CH-0001','EX-01-02-01'),
('EX-CH-0002','EX-01-03-01'),
('EX-CH-0003','EX-02-01-02'),
('EX-CH-0004','EX-02-02-02'),
('EX-CH-0005','EX-02-03-02'),
('EX-CH-0006','EX-03-03-02'),
('EX-CH-0007','EX-04-04-01'),
('EX-CH-0008','EX-01-05-01'),
('EX-CH-0009','EX-03-02-02');

-- -------------------------------------------------------------
-- 6. 题目 question (8 条)
-- -------------------------------------------------------------
INSERT INTO `question` (question_id, type, difficulty, stem, code, options, answer, explanation, common_wrong, score, tags, status, kb_version) VALUES
('EX-Q-0001','single',1,'下列哪一个异常属于受检异常（checked exception）？',NULL,
 JSON_ARRAY(JSON_OBJECT('key','A','text','NullPointerException'),JSON_OBJECT('key','B','text','IOException'),JSON_OBJECT('key','C','text','IllegalArgumentException'),JSON_OBJECT('key','D','text','ArithmeticException')),
 JSON_ARRAY('B'),
 '受检异常指 Exception 中除 RuntimeException 及其子类以外的部分。IOException 直接继承 Exception，属于受检异常，必须捕获或声明；NullPointerException、IllegalArgumentException、ArithmeticException 都继承 RuntimeException，属于非受检异常，编译器不强制处理。',
 JSON_OBJECT('A','把「很常见的异常」误当成受检异常，实际上 NPE 是运行时异常。','C','IllegalArgumentException 名字像受检异常，但它继承 RuntimeException。'),
 2, JSON_ARRAY('受检异常','异常分类'), 1, '0.1.0'),
('EX-Q-0002','code-reading',2,'下面代码的输出是什么？',
 'public class FinallyReturn {\n    static int f() {\n        try {\n            return 1;\n        } finally {\n            return 2;\n        }\n    }\n\n    public static void main(String[] args) {\n        System.out.println(f());\n    }\n}',
 JSON_ARRAY(JSON_OBJECT('key','A','text','1'),JSON_OBJECT('key','B','text','2'),JSON_OBJECT('key','C','text','先输出 1 再输出 2'),JSON_OBJECT('key','D','text','编译错误')),
 JSON_ARRAY('B'),
 'try 中的 return 1 会先确定返回值，然后进入 finally 执行；finally 中的 return 2 覆盖了这个返回值，所以 f() 返回 2。如果 finally 中只是打印而不 return，则输出 1。',
 JSON_OBJECT('A','忽略了 finally 中的 return 会覆盖 try 的返回值。','C','误以为两次 return 都会输出，但 return 只是返回值，不会打印。'),
 2, JSON_ARRAY('finally','return'), 1, '0.1.0'),
('EX-Q-0003','judge',1,'非受检异常即使既不捕获也不声明，程序仍然可以通过编译。',NULL,
 JSON_ARRAY(JSON_OBJECT('key','A','text','正确'),JSON_OBJECT('key','B','text','错误')),
 JSON_ARRAY('A'),
 '编译期检查只针对受检异常。非受检异常（Error、RuntimeException 及其子类）不需要捕获或声明，编译器不会报错，但运行时可能抛出并导致线程终止。',
 NULL,
 2, JSON_ARRAY('非受检异常','编译期检查'), 1, '0.1.0'),
('EX-Q-0004','code-reading',2,'下面代码的输出顺序是什么？',
 'public class Demo {\n    static void a() { b(); }\n    static void b() { throw new IllegalStateException("boom"); }\n\n    public static void main(String[] args) {\n        try {\n            a();\n        } catch (IllegalStateException e) {\n            System.out.println("caught: " + e.getMessage());\n        } finally {\n            System.out.println("done");\n        }\n        System.out.println("after");\n    }\n}',
 JSON_ARRAY(JSON_OBJECT('key','A','text','caught: boom / done / after'),JSON_OBJECT('key','B','text','caught: boom / after / done'),JSON_OBJECT('key','C','text','done / caught: boom / after'),JSON_OBJECT('key','D','text','程序直接终止，什么也不输出')),
 JSON_ARRAY('A'),
 'b() 抛出的异常沿调用栈传到 a()，a() 没有 catch，继续传到 main 的 try-catch 被捕获，所以先输出 caught: boom；随后执行 finally 输出 done；最后执行 try-catch-finally 之后的语句输出 after。整个过程体现了异常沿调用栈向上传播、并在每一层出栈时执行 finally 的顺序。',
 NULL,
 2, JSON_ARRAY('异常传播','finally','执行顺序'), 1, '0.1.0'),
('EX-Q-0005','fill',1,'受检异常必须被 ______（填一个关键字或动作），或者在方法签名上用 throws 声明，否则无法通过编译。',NULL,
 NULL,
 JSON_ARRAY('捕获','catch','try-catch'),
 '受检异常的处理只有两条路：在当前方法内用 try-catch 捕获，或者用 throws 声明把责任交给调用者。两者都没有时，编译器报 unreported exception。',
 NULL,
 2, JSON_ARRAY('受检异常','try-catch','throws'), 1, '0.1.0'),
('EX-Q-0006','multiple',3,'关于 try-with-resources，下列说法正确的有？',NULL,
 JSON_ARRAY(JSON_OBJECT('key','A','text','资源类必须实现 AutoCloseable 接口'),JSON_OBJECT('key','B','text','多个资源按声明顺序依次关闭'),JSON_OBJECT('key','C','text','try 块与 close() 同时抛异常时，close() 的异常被抑制'),JSON_OBJECT('key','D','text','可以通过 getSuppressed() 获取被抑制的异常')),
 JSON_ARRAY('A','C','D'),
 'try-with-resources 要求资源实现 AutoCloseable（Closeable 是其子接口）。多个资源按声明顺序的逆序关闭，所以 B 错。try 块抛出异常后 close() 也抛出异常时，主异常继续传播，close() 的异常被标记为 suppressed，可通过 Throwable.getSuppressed() 读取，因此 C、D 正确。',
 JSON_OBJECT('B','记成了「按声明顺序关闭」，实际是逆序。','C','误以为 close 的异常会覆盖主异常，那是手写 finally 时才会出现的问题。'),
 3, JSON_ARRAY('try-with-resources','suppressed','关闭顺序'), 1, '0.1.0'),
('EX-Q-0007','single',2,'下面代码的运行结果是？',
 'public class CatchOrder {\n    public static void main(String[] args) {\n        try {\n            throw new java.io.IOException("io");\n        } catch (Exception e) {\n            System.out.println("A");\n        } catch (java.io.IOException e) {\n            System.out.println("B");\n        }\n    }\n}',
 JSON_ARRAY(JSON_OBJECT('key','A','text','输出 A'),JSON_OBJECT('key','B','text','输出 B'),JSON_OBJECT('key','C','text','编译错误'),JSON_OBJECT('key','D','text','运行时抛出 IOException')),
 JSON_ARRAY('C'),
 'catch 从上到下匹配，Exception 是 IOException 的父类，写在前面会让后面的 catch (IOException) 永远不可达，编译器直接报错 exception IOException has already been caught，程序根本无法编译。正确写法是把子类 IOException 放在父类 Exception 之前。',
 JSON_OBJECT('A','只看到「Exception 能接住所有异常」就选了 A，忽略了编译期就会报错。'),
 2, JSON_ARRAY('catch','匹配顺序','编译错误'), 1, '0.1.0'),
('EX-Q-0008','judge',3,'子类重写父类方法时，可以把父类方法声明的受检异常替换成更宽泛的受检异常。',NULL,
 JSON_ARRAY(JSON_OBJECT('key','A','text','正确'),JSON_OBJECT('key','B','text','错误')),
 JSON_ARRAY('B'),
 '重写方法的受检异常声明不能比父类更宽：可以不抛、可以抛更窄的子类异常，但不能新增父类没有声明的受检异常。例如父类 throws IOException，子类改抛 Exception 会编译失败。这样规定是为了保证里氏替换——用父类引用调用时，调用方按父类的异常契约准备就足够了。',
 NULL,
 3, JSON_ARRAY('重写','受检异常','throws'), 1, '0.1.0');

-- -------------------------------------------------------------
-- 7. 题目-知识点关联 question_kp (8 条)
-- -------------------------------------------------------------
INSERT INTO `question_kp` (question_id, kp_id) VALUES
('EX-Q-0001','EX-01-03-01'),
('EX-Q-0002','EX-02-02-02'),
('EX-Q-0003','EX-01-03-01'),
('EX-Q-0004','EX-03-03-01'),
('EX-Q-0005','EX-01-03-01'),
('EX-Q-0006','EX-02-03-02'),
('EX-Q-0007','EX-02-01-02'),
('EX-Q-0008','EX-03-02-02');

-- -------------------------------------------------------------
-- 8. 题目-片段关联 question_chunk (8 条, 对应 source_chunk_ids)
-- -------------------------------------------------------------
INSERT INTO `question_chunk` (question_id, chunk_id) VALUES
('EX-Q-0001','EX-CH-0002'),
('EX-Q-0002','EX-CH-0004'),
('EX-Q-0003','EX-CH-0002'),
('EX-Q-0004','EX-CH-0006'),
('EX-Q-0005','EX-CH-0002'),
('EX-Q-0006','EX-CH-0005'),
('EX-Q-0007','EX-CH-0003'),
('EX-Q-0008','EX-CH-0009');

COMMIT;
