const app = document.getElementById("app");

const knowledgeTopics = [
  ["异常基础概念","异常是程序运行中发生的非正常情况，可以被捕获和处理。异常与错误的本质区别是可控性和处理目标。"],
  ["异常体系","Java 异常体系以 Throwable 为根，分为 Error 和 Exception 两大分支。"],
  ["异常类型","检查异常必须显式处理，非检查异常通常表示编程逻辑问题。"],
  ["异常处理机制","try 包裹可能发生异常的代码，catch 捕获指定异常，finally 用于资源清理。"],
  ["异常抛出","throw 用于抛出一个异常对象，throws 用于声明方法可能抛出的异常类型。"],
  ["异常传播","异常沿方法调用链向上传播，直到被匹配的 catch 捕获或到达程序入口。"],
  ["自定义异常","通过继承 Exception 或 RuntimeException 创建符合业务语义的异常类型。"],
  ["异常处理设计","优先捕获具体异常，避免空 catch，并只在真正能处理异常时进行捕获。"]
];

function pageShell(title, subtitle, rightHtml = "") {
  return `<div class="page-title-row"><div><h1>${title}</h1><p>${subtitle}</p></div>${rightHtml}</div>`;
}

function renderHome() {
  app.innerHTML = `
    ${pageShell("学习首页", "今天是 2026年11月22日，继续你的 Java 异常学习之旅", `<div class="date-chip">▣ 本周学习 5/7 天</div>`)}
    <section class="welcome-card">
      <h2>欢迎回来，李明</h2>
      <p>今天继续学习「异常传播机制」，巩固方法调用链中的异常流转。</p>
      <button class="mini-link" data-page="knowledge">查看今日学习内容 →</button>
    </section>
    <section class="knowledge-category-section">
      <div class="section-heading"><h3>知识分类</h3><button class="text-button" data-page="knowledge">查看全部知识 →</button></div>
      <div class="category-grid">
        <button class="category-card featured" data-category="异常的概念与体系"><span class="category-icon">⚡</span><strong>异常的概念与体系</strong><small>异常基础、Throwable 体系、受检与非受检、常见异常</small><b>10 个知识点 ›</b></button>
        <button class="category-card" data-category="异常的捕获与处理"><span class="category-icon blue">try</span><strong>异常的捕获与处理</strong><small>try-catch、finally 与 try-with-resources</small><b>9 个知识点 ›</b></button>
        <button class="category-card" data-category="异常的抛出与声明"><span class="category-icon orange">↑</span><strong>异常的抛出与声明</strong><small>throw、throws 与异常传播</small><b>7 个知识点 ›</b></button>
        <button class="category-card" data-category="自定义异常与异常设计"><span class="category-icon green">✦</span><strong>自定义异常与异常设计</strong><small>自定义异常、分层设计、日志与反模式</small><b>10 个知识点 ›</b></button>
      </div>
    </section>
    <section class="dashboard-bottom">
      <article class="card section-card">
        <div class="section-heading"><h3>继续学习</h3><button class="text-button" data-page="knowledge">知识学习 →</button></div>
        <div class="continue-card">
          <div class="continue-icon">⌁</div><div class="continue-copy"><strong>异常传播机制</strong><small>已学习 72% · 上次学习于今天</small><div class="progress-track" style="width:180px;margin-top:8px"><span style="width:72%"></span></div></div>
          <button class="primary-button" data-page="knowledge">继续学习</button>
        </div>
      </article>
      <article class="card section-card">
        <div class="section-heading"><h3>推荐练习</h3><button class="text-button" data-page="practice">进入题库 →</button></div>
        <div class="recommend-list">
          <button class="recommend-item" data-page="practice"><span class="recommend-index">01</span><span><strong>补全 try-catch-finally 代码</strong><small>异常处理机制 · 简单</small></span><b>开始 ›</b></button>
          <button class="recommend-item" data-page="practice"><span class="recommend-index">02</span><span><strong>补全异常传播处理代码</strong><small>异常传播 · 中等</small></span><b>开始 ›</b></button>
          <button class="recommend-item" data-page="practice"><span class="recommend-index">03</span><span><strong>补全自定义异常类代码</strong><small>自定义异常与设计 · 困难</small></span><b>开始 ›</b></button>
        </div>
      </article>
    </section>`;
}

const knowledgeCategories = [
  {name:"异常的概念与体系", children:["什么是异常：与返回值、错误码的区别","异常的分类维度","Throwable / Error / Exception / RuntimeException 层次","Error 与 Exception 的边界","编译期检查规则（JLS 11.2）","什么时候该用受检异常","类型、消息、栈轨迹三要素","cause 链与 suppressed 异常","运行时异常清单与触发场景","受检异常清单与典型 API"]},
  {name:"异常的捕获与处理", children:["try-catch 基本语法与执行流程","catch 匹配顺序与子父类规则","多重捕获 multi-catch","finally 的执行时机","finally 与 return / break 的覆盖陷阱","AutoCloseable 与资源声明","关闭顺序与抑制异常","恢复、重试、包装重抛、转换返回","包装重抛时保留 cause"]},
  {name:"异常的抛出与声明", children:["throw 语句与可抛类型","重复抛出同一异常对象","throws 声明与调用者责任","重写方法中的异常声明限制","调用栈展开过程","栈轨迹阅读与根因定位","未捕获异常的最终去向"]},
  {name:"自定义异常与异常设计", children:["继承 Exception 还是 RuntimeException","自定义异常的实现要点","异常转译与分层边界","Spring Boot 统一异常处理","异常与统一返回码 / 事务回滚","日志级别、上下文与堆栈打印","为什么不要只用 printStackTrace","吞异常、catch Exception、用异常控流程","易混淆点辨析","异常的性能代价"]}
];

const knowledgeContent = {
  "什么是异常：与返回值、错误码的区别": {
    concept: '异常是方法无法正常完成时，中断正常控制流并把错误信息沿调用栈向上传递的机制。相比返回错误码，异常不能被调用方"忘记检查"，且自带类型与栈轨迹，能跨多层传播。',
    syntax: '抛出：用 throw 抛出一个 Throwable 实例；处理：调用方用 try-catch 捕获，或继续用 throws 声明，把处理责任继续上抛。',
    attention: '异常适合"出错后一般无法继续"的场景；返回错误码适合高频、可预期的分支。混用会破坏一致性，团队内应约定统一风格。',
    code: `public int divide(int a, int b) {
    if (b == 0) {
        throw new IllegalArgumentException("除数不能为0");
    }
    return a / b;
}`,
    q: '为什么推荐用异常而不是返回 -1 表示除零错误？',
    a: '返回 -1 可能被调用方忽略，程序带着错误值继续运行；异常会强制中断流程，并携带类型、消息与栈轨迹，问题更早暴露。',
    analysis: '这段代码在进入除法前先检查除数：b 为 0 时抛 IllegalArgumentException，而不是返回一个魔法值。两者本质区别在于"失败能否被忽略"——返回 -1 只是约定，调用方完全可以不检查；异常则会中断执行，直到有人捕获。用异常把"出错了"和"正常结果"分开表达，能让错误更早暴露、更难被静默吞掉。'
  },
  "异常的分类维度": {
    concept: '异常可按编译器是否检查分为受检/非受检；也可按来源分为 JVM 层错误（Error）、程序缺陷（RuntimeException）、外部环境问题（受检异常）、业务规则异常（自定义异常）。',
    syntax: '受检异常必须捕获或声明（throws）；非受检异常（Error 与 RuntimeException 及其子类）不强制处理，编译器不做检查。',
    attention: '分类决定的是"谁必须处理"，而不是把异常划成三六九等；判断一个异常是否受检，只看它是不是 Error 或 RuntimeException 的子类。',
    code: `// 受检异常：必须处理
void read() throws IOException { }

// 非受检异常：可处理也可不处理
void parse() { throw new IllegalArgumentException(); }`,
    q: 'IOException 和 NullPointerException 分别属于哪一类？',
    a: 'IOException 是受检异常（必须捕获或声明）；NullPointerException 是 RuntimeException 的子类，属于非受检异常。',
    analysis: '上面两段代码展示了分类的差异：read() 声明 throws IOException，因为 IOException 是受检异常，不声明就编译不过；parse() 抛 IllegalArgumentException 却无需任何声明，因为它是 RuntimeException 子类。分类的实用价值在于编译期约束——受检异常强迫调用方思考"这里失败了该怎么办"，非受检异常则把责任交给代码正确性本身。'
  },
  "Throwable / Error / Exception / RuntimeException 层次": {
    concept: '所有可抛出对象都继承 java.lang.Throwable。Throwable 有两个直接子类：Error 与 Exception；RuntimeException 继承 Exception，属非受检异常。',
    syntax: '受检异常 = Exception 中排除 RuntimeException 及其子类之后的部分；Error 与 RuntimeException 都是非受检异常。',
    attention: '判断某个异常是否受检，只看它是不是 Error 或 RuntimeException 的子类型，不要靠"名字里有没有 Runtime"去猜。',
    code: `Throwable
├── Error          // JVM 严重问题，不应捕获
└── Exception
    ├── RuntimeException  // 非受检
    └── IOException 等     // 受检`,
    q: 'RuntimeException 是受检异常还是非受检异常？',
    a: '非受检异常。它是 Exception 的子类，但编译器不强制捕获或声明。',
    analysis: '这张树图是理解整个异常体系的关键：Throwable 之下分 Error 和 Exception 两支。Error 表示 JVM 层面的严重问题，Exception 表示程序可处理的问题；Exception 再分出 RuntimeException（非受检）和其余受检异常。记住"Error 和 RuntimeException 都免检"，就抓住了编译期检查规则的全部要点。'
  },
  "Error 与 Exception 的边界": {
    concept: 'Error 表示 JVM 资源耗尽、链接失败等不可恢复问题（如 OutOfMemoryError、StackOverflowError），业务代码不应捕获；Exception 表示程序可以处理的问题。',
    syntax: '捕获 Throwable 会连 Error 一起兜住，通常是不合理的写法；应只捕获具体的 Exception 类型。',
    attention: '不要写 catch (Throwable t) 去吞 Error；内存、栈溢出等问题应让其暴露并终止，而不是"捕获后继续跑"。',
    code: `// 不推荐：连 Error 一起捕获
try { run(); }
catch (Throwable t) { /* 危险 */ }`,
    q: '捕获 OutOfMemoryError 再继续运行，为什么通常没有意义？',
    a: 'OOM 表示堆已耗尽，捕获后程序很难恢复一致状态，继续运行可能立刻再次崩溃，应让它终止并排查根因。',
    analysis: 'catch (Throwable t) 会把 Error 也捕获进来，但 Error 代表的是 JVM 层面的不可恢复故障——比如内存耗尽、栈溢出。这类问题发生时进程往往已处于不稳定状态，强行"抢救"只会掩盖问题。正确边界是：Exception 可以处理，Error 应当放行、让它终止并留下现场，再去排查根因。'
  },
  "编译期检查规则（JLS 11.2）": {
    concept: '方法体中可能抛出的受检异常，必须被 catch 捕获或写进 throws 子句，否则编译失败；非受检异常无此要求。',
    syntax: '编译器典型报错：unreported exception; must be caught or declared to be thrown；构造器和方法遵循同一规则。',
    attention: 'throws 只表示"可能抛出"，不代表每次调用都发生；throw new Exception() 这种直接抛 Exception 的写法同样受检查。',
    code: `// 编译错误：IOException 未被捕获或声明
void read() {
    new FileInputStream("a.txt");
}

// 正确：声明或捕获
void read() throws IOException {
    new FileInputStream("a.txt");
}`,
    q: '下面代码为什么编译不过？void f() { throw new Exception(); }',
    a: 'Exception 是受检异常，方法既没捕获也没在签名上声明 throws，违反 JLS 11.2 的编译期检查规则。',
    analysis: '第一段代码里 new FileInputStream 会抛 FileNotFoundException（IOException 的子类），既没捕获也没声明，于是编译器报 unreported exception。第二段加上 throws IOException 后，处理责任被上抛给调用者，编译通过。这条规则的目的是把"可能失败"显式写进契约，让调用方无法忽略。'
  },
  "什么时候该用受检异常": {
    concept: '调用方能够且应该恢复/决策时用受检异常（如文件不存在→上层决定重试或提示）；编程错误、参数非法用非受检异常。',
    syntax: '判断标准：业务可恢复 → 受检异常；编程缺陷 → 非受检异常；拿不准时优先选择非受检异常，减少调用点负担。',
    attention: '滥用受检异常会让每个调用点都写一堆 catch，API 变得难用；关键问题是"调用方能否合理处理"。',
    code: `// 可恢复：文件不存在由调用方决策
String readConfig() throws IOException { ... }

// 编程错误：参数非法
void setAge(int age) {
    if (age < 0) throw new IllegalArgumentException();
}`,
    q: '"用户名重复"这种业务错误用受检还是非受检异常？',
    a: '若调用方需要据此提示用户换名字，属于可恢复的业务规则，可用受检异常或返回业务结果；纯粹编程校验用非受检异常。',
    analysis: '选择受检还是非受检，看的是"调用方有没有办法处理"。文件不存在，调用方可以重试或提示用户，所以 IOException 用受检异常强制处理；年龄传负数属于代码写错了，调用方无法补救，用 IllegalArgumentException 直接暴露即可。把受检异常留给真正可恢复的场景，API 才会清爽。'
  },
  "类型、消息、栈轨迹三要素": {
    concept: '异常对象三要素：类型（getClass().getName()）回答"哪类问题"，消息（getMessage()）回答"什么问题"，栈轨迹（getStackTrace()/printStackTrace()）回答"在哪里发生"。',
    syntax: 'e.getMessage() 取消息；e.getStackTrace() 返回 StackTraceElement 数组；printStackTrace() 直接打印到标准错误流。',
    attention: '排查时先看类型和栈轨迹第一行，再沿 at 帧定位；消息是给人看的，不要依赖它做逻辑判断。',
    code: `catch (IOException e) {
    System.out.println(e.getClass().getName()); // java.io.FileNotFoundException
    System.out.println(e.getMessage());         // 文件不存在
    e.printStackTrace();                        // 栈轨迹
}`,
    q: '一条异常日志里，"哪类问题 / 什么问题 / 在哪里发生"分别对应什么？',
    a: '类型回答哪类问题，消息回答什么问题，栈轨迹回答在哪里发生。',
    analysis: '一个异常对象携带三样信息：类型（如 FileNotFoundException）告诉你问题类别；消息（如"文件不存在"）说明具体是什么问题；栈轨迹（一串 at 行）指出发生在哪个类的哪一行。排查时通常先看类型判断方向，再看栈轨迹定位代码，最后用消息确认细节。三要素各司其职，缺一不可。'
  },
  "cause 链与 suppressed 异常": {
    concept: 'cause 表示"由哪个底层异常引起"，形成 Caused by 链；suppressed 用于 try-with-resources 中 close 抛出的次要异常。',
    syntax: '构造器传入 cause：throw new ServiceException(msg, e)；读取根因：getCause()；被抑制异常用 getSuppressed()。',
    attention: '包装异常时务必保留 cause，否则排错只剩一句字符串；suppressed 不覆盖主异常，但日志里要一并查看。',
    code: `try {
    read();
} catch (IOException e) {
    throw new ServiceException("读取失败", e); // 保留 cause
}`,
    q: 'Caused by 段和 Suppressed 段分别表示什么？',
    a: 'Caused by 是异常链中的根因（底层异常）；Suppressed 是 try-with-resources 中资源关闭时被抑制的次要异常。',
    analysis: '包装异常时把原始异常作为第二个参数传入构造器，就形成了异常链：外层 ServiceException 的 getCause() 指向内层 IOException，日志里打印为 Caused by。这保证了根因不丢失。而 suppressed 是另一回事——TWR 关闭资源时若 close 也失败，该异常被"抑制"挂到主异常上，既不让它覆盖主异常，又保留了完整现场。'
  },
  "运行时异常清单与触发场景": {
    concept: '运行时异常是 RuntimeException 子类，由程序缺陷引起，编译器不强制处理。',
    syntax: '常见触发：NullPointerException 对 null 调用方法或拆箱；ArrayIndexOutOfBoundsException 数组下标越界；ClassCastException 向下转型类型不匹配；NumberFormatException 字符串转数字失败；ArithmeticException 整数除零；IllegalArgumentException 参数不合法；IllegalStateException 对象状态不允许；UnsupportedOperationException 调用未实现的操作。',
    attention: '运行时异常是"代码写错了"的信号，优先修代码而不是到处 try-catch 掩盖。',
    code: `String s = null;
int n = s.length();          // NullPointerException
int x = Integer.parseInt("x"); // NumberFormatException
int y = 10 / 0;              // ArithmeticException`,
    q: '对 null 引用调用方法会抛出哪个运行时异常？',
    a: 'NullPointerException。',
    analysis: '这些运行时异常几乎都源于同一件事——代码本身的缺陷：对 null 调用方法、把非数字字符串转数字、整数除零。它们不被编译器强制处理，所以一旦出现往往直接中断程序。应对方式是修掉产生异常的条件（判空、校验格式、先判断再除），而不是在调用处层层捕获。'
  },
  "受检异常清单与典型 API": {
    concept: '受检异常是 Exception 中排除 RuntimeException 后的部分，代表外部环境问题，调用方必须处理。',
    syntax: '常见受检异常：IOException（含 FileNotFoundException）、SQLException、InterruptedException、ClassNotFoundException、CloneNotSupportedException。',
    attention: '涉及 I/O、数据库、线程中断、反射/克隆等 API 时，先查方法签名是否需要 throws 处理，编译器会替你兜底。',
    code: `new FileInputStream("a.txt");     // FileNotFoundException
Thread.sleep(1000);            // InterruptedException
Class.forName("com.Demo");     // ClassNotFoundException`,
    q: 'Thread.sleep 为什么要求处理 InterruptedException？',
    a: '因为 sleep 会抛出受检异常 InterruptedException，表示线程被中断，调用方需要处理或声明。',
    analysis: '这三行各自对应一类受检异常：文件不存在抛 FileNotFoundException，线程休眠被中断抛 InterruptedException，反射加载类失败抛 ClassNotFoundException。它们都源于"外部环境不可控"，所以编译器要求调用方显式处理。调用这些 API 时，IDE 会直接提示需要 try-catch 或 throws，跟着提示补上即可。'
  },
  "try-catch 基本语法与执行流程": {
    concept: 'try 包裹可能异常的代码；匹配到 catch 后执行该块，再执行 try-catch 之后的语句；没有匹配则向上传播。',
    syntax: 'try 中异常点之后的语句不再执行；catch 可有多个；finally 无论是否异常都会执行。',
    attention: 'catch 里要有实际处理动作，空 catch 等于吞异常。',
    code: `try {
    int r = 10 / 0;        // 抛异常，后面的语句不执行
    System.out.println("不会执行");
} catch (ArithmeticException e) {
    System.out.println("除数不能为0");
}
System.out.println("继续执行");`,
    q: 'try 中抛出异常后，异常点之后的语句还会执行吗？',
    a: '不会。控制流直接跳到匹配的 catch 块，异常点之后的语句被跳过。',
    analysis: '执行到 10/0 时抛 ArithmeticException，try 中后面的打印被跳过，控制流直接进入 catch，输出"除数不能为0"，随后继续执行 try-catch 之后的"继续执行"。关键在于：异常一旦抛出，try 剩余语句就作废，程序跳到第一个匹配的 catch，处理完再回到正常流程。'
  },
  "catch 匹配顺序与子父类规则": {
    concept: '多个 catch 自上而下匹配，第一个匹配的生效，后面的跳过；子类异常必须写在父类之前。',
    syntax: 'catch (Exception) 在 catch (IOException) 之前会编译报错：exception IOException has already been caught。',
    attention: 'catch (Exception e) 连受检带非受检一网打尽，通常意味着处理逻辑没想清楚。',
    code: `try { read(); }
catch (FileNotFoundException e) { }  // 子类在前
catch (IOException e) { }            // 父类在后`,
    q: '把 catch (Exception) 写在 catch (IOException) 前面会怎样？',
    a: '编译错误：IOException 已经被 Exception 捕获，属于 unreachable catch。',
    analysis: 'catch 按书写顺序自上而下匹配，第一个匹配的就生效。FileNotFoundException 是 IOException 的子类，所以必须写在前面；若把更宽的 IOException 或 Exception 写在前，后面的子类 catch 就永远够不着，编译器直接报"already been caught"。这强迫你把具体异常放前面、宽泛异常放后面兜底。'
  },
  "多重捕获 multi-catch": {
    concept: 'Java 7+ 用一条 catch 捕获多个无继承关系的异常，减少重复代码。',
    syntax: '写法：catch (IOException | SQLException e)；参数隐式 final，不能重新赋值。',
    attention: '并列类型之间不能有继承关系；两个异常的处理逻辑要一致才适合合并。',
    code: `try {
    doWork();
} catch (IOException | SQLException e) {
    log.error("操作失败", e);
}`,
    q: 'catch (IOException | FileNotFoundException e) 为什么编译报错？',
    a: 'FileNotFoundException 是 IOException 的子类，multi-catch 中并列类型不能有继承关系。',
    analysis: 'multi-catch 用竖线把多个异常类型并列在同一条 catch 里，前提是这些类型互不继承。FileNotFoundException 是 IOException 的子类，它已经被 IOException 覆盖，再并列就是冗余，编译器会报错。当多种异常需要做同一件事（比如都记录日志）时，multi-catch 能消除重复的 catch 块。'
  },
  "finally 的执行时机": {
    concept: 'finally 在 try 正常结束、抛异常、执行 return/break/continue 时都会执行；只有 System.exit、JVM 崩溃等不执行。',
    syntax: '语法：try { } finally { }（可以没有 catch）；finally 用于释放资源、恢复状态。',
    attention: '不要在 finally 里写 return 或抛异常，否则会覆盖原控制流。',
    code: `try {
    return;
} finally {
    System.out.println("仍会执行");
}`,
    q: '哪些情况下 finally 不会执行？',
    a: 'System.exit()、JVM 崩溃、进程被强制终止等极端情况。',
    analysis: 'finally 的意义在于"无论如何都要收尾"——正常返回、抛异常、甚至 return 提前退出，finally 都会执行。上面代码即使 try 里直接 return，finally 里的打印依然会输出。唯一的例外是 System.exit() 或 JVM 崩溃这类进程被直接终止的情况，此时连 finally 都来不及执行。'
  },
  "finally 与 return / break 的覆盖陷阱": {
    concept: 'finally 中的 return 会覆盖 try/catch 已确定的返回值，并能吞掉正在传播的异常。',
    syntax: 'return 表达式在进入 finally 之前已求值；finally 改基本类型局部变量不影响已确定的返回值。',
    attention: '避免在 finally 里 return / throw / break / continue，否则结果难以预料。',
    code: `static int f() {
    try { return 1; }
    finally { return 2; }   // 覆盖为 2
}
System.out.println(f());   // 输出 2`,
    q: 'try 里 return 1、finally 里 return 2，方法返回几？',
    a: '返回 2，finally 中的 return 覆盖了 try 的返回值。',
    analysis: '这个方法最后返回 2 而不是 1：try 里的 return 1 先确定了返回值，但 finally 里的 return 2 又把它覆盖了。同理，finally 里抛异常会覆盖正在传播的异常。另一个细节是，return 后面的表达式在进 finally 之前就已求值，所以 finally 里修改局部变量并不影响那个已经算好的返回值。'
  },
  "AutoCloseable 与资源声明": {
    concept: 'try-with-resources（TWR）自动关闭资源，资源类必须实现 AutoCloseable（Closeable 是其子接口）。',
    syntax: '写法：try (资源声明) { }；括号内可声明多个资源；Java 9+ 可用 effectively final 变量。',
    attention: '资源变量在 try 块内隐式 final，不能重新赋值；关闭顺序是声明顺序的逆序。',
    code: `try (FileInputStream in = new FileInputStream("a.txt");
     FileOutputStream out = new FileOutputStream("b.txt")) {
    copy(in, out);
} // 自动按逆序关闭 out、in`,
    q: 'TWR 要求资源类实现哪个接口？',
    a: 'AutoCloseable（Closeable 是其子接口，close() 抛出 IOException）。',
    analysis: '把资源声明写在 try 后面的括号里，Java 会在块结束时自动调用 close() 释放资源，不用再手写 finally。这里声明了两个资源 in 和 out，块结束后会按声明顺序的逆序自动关闭 out、in。资源类必须实现 AutoCloseable，这是 TWR 的硬性前提。'
  },
  "关闭顺序与抑制异常": {
    concept: '多个资源按声明顺序的逆序关闭；try 块与 close 同时抛异常时，try 的异常继续传播，close 的异常被标记为 suppressed。',
    syntax: '用 Throwable.getSuppressed() 读取被抑制的异常；关闭顺序为后声明的先关闭。',
    attention: '被抑制异常不覆盖主异常，但日志里要一并查看，别漏掉关闭阶段的问题。',
    code: `try (A a = new A(); B b = new B()) {
    throw new RuntimeException("body");
} // close 抛的异常进 getSuppressed()`,
    q: 'try 块和 close() 同时抛异常，哪个会被抑制？',
    a: 'close() 抛出的异常被抑制（suppressed），try 块的异常继续向外传播。',
    analysis: '当 try 块先抛异常、随后 close() 也抛异常时，两个异常不能同时传播。Java 规定主异常（try 块的）继续向外抛，close() 的异常被挂到主异常上标记为 suppressed。这样既保住了"业务上真正的错误"，又没有丢资源关闭阶段的异常——用 getSuppressed() 就能把它取出来看。'
  },
  "恢复、重试、包装重抛、转换返回": {
    concept: '捕获后做什么取决于当前层是否具备处理能力：能恢复就恢复/重试，不能就包装后重抛。',
    syntax: '常用动作：恢复默认值、有限次数重试、包装成业务异常重抛、转换为返回码。',
    attention: '不能"记个日志继续往下走"，这会把故障静默，破坏数据一致性。',
    code: `try {
    save(order);
} catch (SQLException e) {
    throw new ServiceException("保存订单失败", e); // 包装重抛
}`,
    q: '当前层无法处理异常时，正确的做法是什么？',
    a: '包装成更合适的异常并重抛，同时保留原始异常作为 cause。',
    analysis: '捕获异常后有四类常见动作：恢复（给默认值）、重试（有限次数）、包装重抛（转成上层能理解的异常）、转换返回（把异常转成返回值）。关键判断是"当前层能不能处理"——能就处理，不能就包装重抛，绝不"记个日志继续往下走"，否则错误状态会悄悄蔓延。'
  },
  "包装重抛时保留 cause": {
    concept: '包装异常时保留根因：throw new ServiceException("保存用户失败", e)。',
    syntax: '错误写法 throw new RuntimeException(e.getMessage()) 会断掉异常链。',
    attention: '保留 cause 才能让上层看到完整 Caused by 链，定位真正的根因。',
    code: `catch (IOException e) {
    // 正确：保留 cause
    throw new ServiceException("读取失败", e);
}`,
    q: 'throw new RuntimeException(e.getMessage()) 有什么问题？',
    a: '只保留了消息字符串，丢失了原始异常对象和栈轨迹，异常链断裂，排错困难。',
    analysis: '包装重抛时要把原始异常作为第二个参数传进构造器，这样新的 ServiceException 内部保存了 cause，日志里能看到完整的 Caused by 链。若只传 e.getMessage()，就只剩一句字符串，原始栈轨迹和异常类型全部丢失，上层根本定位不到真正的出错位置。'
  },
  "throw 语句与可抛类型": {
    concept: 'throw 后必须是 Throwable 实例；throw null 会抛 NPE。',
    syntax: '写法：throw new XxxException("消息")；抛受检异常同样受"捕获或声明"约束。',
    attention: '不要 throw 非 Throwable 对象（编译错误）；不要依赖 throw null 的诡异行为。',
    code: `void check(int x) {
    if (x < 0) throw new IllegalArgumentException("x 不能为负");
}`,
    q: 'throw null 会发生什么？',
    a: '抛出 NullPointerException。',
    analysis: 'throw 后面必须跟一个 Throwable 实例，new IllegalArgumentException("x 不能为负") 就是构造并抛出一个异常对象。如果写 throw null，运行时会抛出 NullPointerException——因为 Java 内部会对抛出对象做非空校验。受检异常被 throw 后，同样要满足"捕获或声明"。'
  },
  "重复抛出同一异常对象": {
    concept: '异常对象可以复用，但栈轨迹是创建时填充的，重复 throw 会让栈轨迹指向旧位置。',
    syntax: '栈轨迹在异常构造时填充，重新 throw 不刷新；需要新栈轨迹时 new 新异常或调 fillInStackTrace()。',
    attention: '排错时旧栈轨迹会误导人，指向第一次抛出而非当前抛出点。',
    code: `Exception e = new Exception("a");
try { throw e; } catch (Exception ex) { }
try { throw e; } catch (Exception ex) { ex.printStackTrace(); } // 仍是旧栈`,
    q: '同一个异常对象抛两次，栈轨迹会更新吗？',
    a: '不会，栈轨迹在创建时填充，重复抛出仍指向旧位置。',
    analysis: '异常对象的栈轨迹在它被 new 出来的那一刻就固定了。同一个对象第一次 throw 后，栈轨迹记录的是第一次的抛出点；第二次再 throw 同一个对象，栈轨迹并不会刷新，仍指向旧位置。排错时这会严重误导人——所以需要新栈轨迹时，要么 new 新异常，要么调 fillInStackTrace() 重填。'
  },
  "throws 声明与调用者责任": {
    concept: 'throws 把处理责任转移给调用者；声明的是"可能抛出"。',
    syntax: 'main 也可以 throws，此时交给 JVM 打印栈并终止。',
    attention: 'throws 列得越宽，调用者负担越重；只声明真正可能抛出的异常。',
    code: `void load() throws IOException {
    new FileInputStream("a.txt");
}
// 调用者必须处理或继续 throws`,
    q: '方法声明 throws IOException 后，调用者有哪些选择？',
    a: '调用者可以 try-catch 捕获，也可以继续在签名上 throws 声明，把责任再上抛。',
    analysis: '方法声明 throws IOException，表示"我可能抛这个异常，但我不处理，交给调用者"。调用者拿到责任后有两个选择：自己 try-catch 捕获处理，或者继续在自己的签名上写 throws，把责任再往上抛。责任一层层上抛，最终要么有人捕获，要么抛到 main 交给 JVM 打印栈并终止。'
  },
  "重写方法中的异常声明限制": {
    concept: '子类重写方法不能抛出比父类更宽泛的受检异常，可以不抛或抛更窄的；对非受检异常无限制。',
    syntax: '父类 throws IOException，子类可 throws FileNotFoundException，但不能 throws Exception。',
    attention: '该规则保证里氏替换：调用方按父类契约准备即可；接口实现同理。',
    code: `class P { void f() throws IOException { } }
class C extends P {
    @Override void f() throws FileNotFoundException { } // 合法（更窄）
}`,
    q: '父类方法 throws IOException，子类重写时声明 throws Exception 合法吗？',
    a: '不合法，编译错误：不能抛出比父类更宽泛的受检异常。',
    analysis: '父类 f() 声明 throws IOException，调用方只需要准备处理 IOException。子类重写时若声明 throws Exception，等于扩大了契约——调用方按父类类型使用子类对象时，会突然冒出一个没准备的异常。为保证里氏替换，重写方法只能缩小或不扩大受检异常范围：throws FileNotFoundException 合法，throws Exception 编译错误。'
  },
  "调用栈展开过程": {
    concept: '异常从抛出点开始，逐层向上寻找匹配的 catch，途经的每个方法帧依次出栈；出栈过程中 finally 会执行。',
    syntax: '匹配规则：从最内层 catch 开始，找不到就继续向调用者传播；每一层的 finally 都会执行。',
    attention: '理解栈展开是定位异常的关键：异常在哪一层被捕获，哪一层 finally 执行。',
    code: `void a() { b(); }
void b() { c(); }
void c() { throw new RuntimeException(); }
// 异常从 c 抛出，沿 b、a 向上找 catch`,
    q: '异常在方法 c 抛出、方法 a 才捕获，传播路径是什么？',
    a: 'c → b → a，逐层向上寻找匹配的 catch，途经方法的 finally 依次执行。',
    analysis: '异常在 c 中抛出后，JVM 先在 c 里找匹配的 catch，找不到就退出 c 的栈帧、进入 b，再找不到进入 a……这个过程叫"栈展开"。每退出一层，该层的 finally 都会先执行。直到某层有匹配的 catch 才停下处理，否则一直展开到 main，最终交给 JVM 终止线程。'
  },
  "栈轨迹阅读与根因定位": {
    concept: '栈轨迹第一行是异常类型+消息；at 行自上而下是"抛出点→入口"；先找第一个属于自己项目包的帧。',
    syntax: '格式：类名.方法名(文件名:行号)；Caused by 段才是根因。',
    attention: '遇到 InvocationTargetException、UndeclaredThrowableException 等包装异常，必须继续看 cause。',
    code: `Exception in thread "main" java.lang.NullPointerException
    at com.demo.User.getName(User.java:42)  // 先看这行
    at com.demo.Main.main(Main.java:10)`,
    q: '阅读栈轨迹时，优先看哪一帧？',
    a: '第一个属于自己项目包名的帧，那一行通常就是真正出问题的地方。',
    analysis: '读栈轨迹别从头到尾硬看。第一行是异常类型和消息，at 行按"抛出点到入口"的顺序排列。真正的技巧是：先找到第一个属于你自己项目包名（如 com.demo）的帧——这一行通常就是出错代码。它上面的帧多是框架调用，下面的帧是 main 或线程入口。若有 Caused by 段，最底层的才是根因。'
  },
  "未捕获异常的最终去向": {
    concept: '线程出现未捕获异常时，交给 Thread.UncaughtExceptionHandler；默认实现打印栈并终止该线程（不是整个 JVM）。',
    syntax: '可自定义：Thread.setDefaultUncaughtExceptionHandler()。',
    attention: '子线程崩溃不影响主线程；主线程异常才会导致程序结束。',
    code: `Thread t = new Thread(() -> { throw new RuntimeException(); });
t.setUncaughtExceptionHandler((th, e) -> log.error("线程异常", e));
t.start();`,
    q: '子线程抛出未捕获异常，主线程会跟着终止吗？',
    a: '不会，默认只终止抛出异常的该线程；主线程异常才会导致程序结束。',
    analysis: '异常一路传播到线程最外层仍没人捕获时，就交给该线程的 UncaughtExceptionHandler 处理。默认处理器只打印栈并终止"当前线程"，其它线程照常运行——所以子线程崩了，主线程并不会跟着挂。若要统一兜底，可以用 setDefaultUncaughtExceptionHandler 注册一个全局处理器记录日志。'
  },
  "继承 Exception 还是 RuntimeException": {
    concept: '业务上可恢复、要求调用方显式处理 → 继承 Exception；编程错误、调用方无法处理 → 继承 RuntimeException。',
    syntax: 'class XxxException extends Exception（受检）或 extends RuntimeException（非受检）。',
    attention: '团队内要统一，不能同一项目两种风格混用。',
    code: `public class BusinessException extends Exception { }        // 受检
public class IllegalParamException extends RuntimeException { } // 非受检`,
    q: '参数校验失败应该继承哪个异常类？',
    a: '属于编程错误、调用方无法恢复，继承 RuntimeException（或直接抛 IllegalArgumentException）。',
    analysis: '自定义异常继承哪个父类，决定了它受不受编译期检查。可恢复的业务错误（如余额不足）继承 Exception，强迫调用方处理；编程错误（如参数非法）继承 RuntimeException，让它自然暴露。判断标准依旧是"调用方能否合理处理"——参数校验失败调用方无法补救，所以选非受检。'
  },
  "自定义异常的实现要点": {
    concept: '至少提供 (String message) 与 (String message, Throwable cause) 两个构造器；类名以 Exception 结尾。',
    syntax: '实现 Serializable 时建议写 serialVersionUID；需要业务字段（错误码、订单号）时加字段与 getter。',
    attention: '不要为了"显得规范"造一堆没语义的异常，每个异常都应对应一类真实错误。',
    code: `public class OrderException extends RuntimeException {
    public OrderException(String msg) { super(msg); }
    public OrderException(String msg, Throwable cause) { super(msg, cause); }
}`,
    q: '自定义异常至少需要提供哪两个构造器？',
    a: '(String message) 和 (String message, Throwable cause)。',
    analysis: '一个合格的自定义异常至少要能传消息、能传根因，所以提供 (String message) 和 (String message, Throwable cause) 两个构造器是标配——后者用于包装重抛时保留 cause。若还要携带错误码、订单号等业务信息，再加对应字段和 getter。类名以 Exception 结尾，一眼可辨。'
  },
  "异常转译与分层边界": {
    concept: 'DAO 层把 SQLException 转译为数据访问异常，Service 层转译为业务异常，Controller 层统一转成响应。',
    syntax: '每层只处理"这一层能处理"的异常，其余包装后上抛；转译时保留 cause。',
    attention: '不要在最底层就 catch 掉所有异常并吞掉；分层转译要保留 cause。',
    code: `// DAO 层
try { query(); } catch (SQLException e) {
    throw new DataAccessException("查询失败", e);
}`,
    q: 'SQLException 应该在 DAO 层还是 Controller 层处理？',
    a: '在 DAO 层转译为数据访问异常，Controller 层只处理业务异常，各层各司其职。',
    analysis: '分层架构里，每一层只说自己的"语言"：DAO 层接触 SQLException，就把它转译成 DataAccessException 再上抛；Service 层再转译成 BusinessException；Controller 层统一转成响应体。这样上层不用关心底层的数据库细节。转译时保留 cause，根因才不会丢。'
  },
  "Spring Boot 统一异常处理": {
    concept: '@RestControllerAdvice + @ExceptionHandler 集中处理异常，配合统一返回体；业务异常里带 code 直接映射。',
    syntax: '@ExceptionHandler(BusinessException.class) 方法返回统一响应体。',
    attention: 'Spring 相关内容只作应用案例，核心考点仍是 Java 异常本身。',
    code: `@RestControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(BusinessException.class)
    public Result handle(BusinessException e) {
        return Result.fail(e.getCode(), e.getMessage());
    }
}`,
    q: 'Spring 中集中处理 Controller 抛出的异常用哪个注解？',
    a: '@RestControllerAdvice 配合 @ExceptionHandler。',
    analysis: '用 @RestControllerAdvice 定义一个全局异常处理器，再用 @ExceptionHandler 指定要拦截的异常类型，就能把散落在各 Controller 的 try-catch 收拢到一处，统一返回 Result.fail(code, message)。业务异常里带上 code，就能直接映射成接口返回码，前端据此统一处理。这是 Java 异常在框架层的典型应用。'
  },
  "异常与统一返回码 / 事务回滚": {
    concept: '@Transactional 默认只对 RuntimeException 与 Error 回滚，抛受检异常需 rollbackFor = Exception.class。',
    syntax: '接口层统一 code/message；事务回滚按异常类型决定。',
    attention: '受检异常默认不回滚是常见坑，跨层事务场景务必显式声明 rollbackFor。',
    code: `@Transactional(rollbackFor = Exception.class)
public void save() throws IOException { ... }`,
    q: '@Transactional 默认对受检异常会回滚吗？',
    a: '不会，默认只对 RuntimeException 和 Error 回滚，受检异常需显式 rollbackFor。',
    analysis: 'Spring 事务默认只在遇到 RuntimeException 或 Error 时回滚——这是很多人踩过的坑：方法抛了受检异常，事务却不回滚，数据被提交了一半。要让受检异常也触发回滚，必须显式写 @Transactional(rollbackFor = Exception.class)。理解这一点，才能在跨层事务里避免"以为回滚了其实没有"的问题。'
  },
  "日志级别、上下文与堆栈打印": {
    concept: 'ERROR 记异常对象与关键业务参数，WARN 记可恢复问题，DEBUG 记细节；一条合格日志要能回答"谁、做什么、什么参数、什么异常"。',
    syntax: '写法：log.error("保存订单失败, orderId={}", id, e)；把异常对象作为最后参数。',
    attention: '日志要带上业务上下文（用户 ID、订单号），否则只有堆栈无法复现问题。',
    code: `catch (SQLException e) {
    log.error("保存订单失败, orderId={}", order.getId(), e);
}`,
    q: '一条合格的 ERROR 日志应包含哪些信息？',
    a: '谁、做了什么、关键参数、异常对象（含栈轨迹）。',
    analysis: '日志不是越少越好，也不是越多越好。ERROR 级别要记异常对象和关键业务参数——比如"哪个订单保存失败了"；把异常对象 e 作为最后一个参数传给 log.error，日志框架会自动打印完整栈轨迹。有了"谁、做什么、什么参数、什么异常"这四要素，事后才能复现和定位。'
  },
  "为什么不要只用 printStackTrace": {
    concept: 'printStackTrace 输出到 stderr，没有时间/级别/上下文，生产环境常被丢弃、无法被日志系统采集。',
    syntax: '应传异常对象给日志框架：log.error("msg", e)。',
    attention: '只 printStackTrace 会让异常"消失"在控制台里，排查时毫无线索。',
    code: `// 反例
catch (Exception e) { e.printStackTrace(); }
// 正确
catch (Exception e) { log.error("操作失败", e); }`,
    q: 'printStackTrace 相比日志框架差在哪？',
    a: '无时间、级别、上下文，输出到 stderr 且不被日志系统采集。',
    analysis: 'printStackTrace 只是把栈打到标准错误流，没有时间戳、没有级别、没有业务上下文，生产环境里往往被重定向或丢弃，也没法被日志平台采集检索。正确做法是把异常对象交给日志框架（log.error("操作失败", e)），这样既保留了栈，又带上了时间、级别和可检索性。'
  },
  "吞异常、catch Exception、用异常控流程": {
    concept: '空 catch、只 printStackTrace、catch (Exception e) 一把抓、用异常做正常分支、catch 后 return null 掩盖失败，都是反模式。',
    syntax: '正确做法：捕获具体异常、记录日志、必要时包装重抛。',
    attention: '吞异常会让故障静默，程序带着错误状态继续运行。',
    code: `// 反例
try { save(order); } catch (Exception e) { }
// 正确
try { save(order); } catch (SQLException e) {
    log.error("保存失败", e);
    throw new ServiceException("保存失败", e);
}`,
    q: '空 catch 块的主要危害是什么？',
    a: '故障被静默，程序带着错误状态继续运行，排查时毫无线索。',
    analysis: '左边反例的空 catch 把异常吞掉，程序当作什么都没发生继续跑，错误状态一路蔓延，等出问题时已无从排查。右边的正确写法是：捕获具体的 SQLException，记录关键上下文，再包装成 ServiceException 上抛。异常处理的底线是"要么处理掉，要么把信息传出去"，绝不能无声吞掉。'
  },
  "易混淆点辨析": {
    concept: '常见易混点：throw vs throws、final/finally/finalize、Error vs Exception、受检 vs 运行时、catch 与 finally 的执行顺序。',
    syntax: 'throw 抛异常（方法体内）；throws 声明异常（方法签名上）；final 修饰符；finally 清理块；finalize 已废弃。',
    attention: '记住"throws 在方法签名上，throw 在方法体内"，其余易混点逐个对比记忆。',
    code: `void f() throws IOException {   // throws 声明
    throw new IOException();      // throw 抛出
}`,
    q: 'throw 和 throws 的区别是什么？',
    a: 'throw 是语句，用于抛出异常对象；throws 是方法声明，表示该方法可能抛出的异常类型。',
    analysis: 'throw 和 throws 只差一个 s，却完全是两回事：throw 出现在方法体里，后面跟一个异常对象，动作是"抛出"；throws 出现在方法签名上，后面跟异常类型，作用是"声明可能抛出"。final 是修饰符、finally 是清理块、finalize 是已废弃的回收回调，也常被混为一谈，需要对照记忆。'
  },
  "异常的性能代价": {
    concept: '构造异常会填充栈轨迹，代价远高于普通分支；不要在高频循环里用异常控制流程。',
    syntax: '用异常做正常控制流是反模式；"关栈轨迹"是极端优化，通常不推荐。',
    attention: '异常只在真正"异常"时抛出；正常分支用条件判断。',
    code: `// 反例：用异常控制流程
for (int i = 0; ; i++) {
    try { arr[i] = ...; } catch (ArrayIndexOutOfBoundsException e) { break; }
}
// 正确：用长度判断
for (int i = 0; i < arr.length; i++) { ... }`,
    q: '为什么不要用异常来控制正常循环流程？',
    a: '构造异常要填充栈轨迹，代价远高于普通判断，高频场景会严重拖慢性能。',
    analysis: 'new 一个异常对象时，JVM 要填充整条栈轨迹，这个开销比一次普通的 if 判断大得多。左边反例用 ArrayIndexOutOfBoundsException 来"探测"数组结尾，每次越界都要构造异常、填栈，性能极差；右边直接用 arr.length 判断，零开销。异常只该留给真正的异常情况，正常流程用条件判断。'
  }
};

function renderKnowledge(categoryName = "异常的概念与体系", topicName = "") {
  const category = knowledgeCategories.find(c=>c.name===categoryName) || knowledgeCategories[0];
  const topic = topicName || category.children[0];
  const kb = knowledgeContent[topic] || knowledgeContent[category.children[0]];
  const catIndex = knowledgeCategories.findIndex(c=>c.name===category.name);
  const topicIndex = category.children.indexOf(topic);
  const next = topicIndex < category.children.length-1 ? {cat: category.name, topic: category.children[topicIndex+1]} : (catIndex < knowledgeCategories.length-1 ? {cat: knowledgeCategories[catIndex+1].name, topic: knowledgeCategories[catIndex+1].children[0]} : null);
  app.innerHTML = `
    ${pageShell("知识学习", "按知识分类系统学习 Java 异常处理", `<button class="secondary-button" data-page="practice">进入题库 ›</button>`)}
    <section class="knowledge-layout">
      <aside class="knowledge-sidebar">
        <h3>知识分类</h3>
        ${knowledgeCategories.map(c=>`
          <button class="category-toc ${c.name===category.name?"open":""}" data-category="${c.name}">
            <span>${c.name}</span><b>${c.name===category.name?"⌄":"›"}</b>
          </button>
          ${c.name===category.name?`<div class="subtopic-list">${c.children.map(t=>`<button class="subtopic-item ${t===topic?"active":""}" data-subtopic="${t}" data-category="${c.name}">${t}</button>`).join("")}</div>`:""}
        `).join("")}
      </aside>
      <article class="knowledge-main">
        <div class="breadcrumb">知识学习 / ${category.name} / ${topic}</div>
        <h2>${topic}</h2>
        <p class="knowledge-lead">本节介绍 ${topic} 的核心概念、语法规则与实际应用。先理解异常对象和调用流程，再通过例题观察异常的处理结果。</p>
        <section class="knowledge-section">
          <h3>知识讲解</h3>
          <div class="concept-grid">
            <div class="concept-box"><strong>核心概念</strong><p>${kb.concept}</p></div>
            <div class="concept-box kb-syntax"><strong>语法规则</strong><p>${kb.syntax}</p></div>
            <div class="concept-box kb-attention"><strong>应用注意</strong><p>${kb.attention}</p></div>
          </div>
        </section>
        <section class="knowledge-section">
          <h3>代码与例题</h3>
          <div class="code-block">
            <div class="code-header"><span>${topic}.java</span><button class="copy-button" data-copy="javacode">复制</button></div>
<pre class="code-content">${kb.code}</pre>
          </div>
          <div class="example-merged">
            <div class="example-q"><strong>例题</strong><p>${kb.q}</p></div>
            <div class="example-a"><strong>答案</strong><p>${kb.a}</p></div>
            <div class="example-analysis"><strong>解析</strong><p>${kb.analysis}</p></div>
          </div>
        </section>
        <div class="kb-actions">
          <button class="kb-btn kb-primary" data-page="practice">练习本节题目 ›</button>
          ${next?`<button class="kb-btn kb-next" data-category="${next.cat}" data-topic="${next.topic}">下一节：${next.topic} ›</button>`:""}
        </div>
      </article>
      <aside class="knowledge-aside">
        <div class="aside-card"><h4>关联知识</h4><div class="aside-links"><button data-category="异常的抛出与声明" data-topic="调用栈展开过程">异常传播 ›</button><button data-category="异常的捕获与处理" data-topic="try-catch 基本语法与执行流程">try-catch 语法 ›</button><button data-category="异常的抛出与声明" data-topic="throw 语句与可抛类型">throw 与 throws ›</button></div></div>
      </aside>
    </section>`;
}

const steps = [
  {status:"normal",label:"正常执行",method:2,current:true,explain:"程序从 main() 开始执行，准备调用 divide() 方法。"},
  {status:"normal",label:"正常执行",method:1,current:true,explain:"divide() 方法接收参数，并进入 try 区域。"},
  {status:"error",label:"异常发生",method:1,current:true,explain:"执行除数为 0 的运算，抛出 ArithmeticException。"},
  {status:"error",label:"向上传播",method:0,current:true,explain:"divide() 中没有匹配的 catch，异常沿调用栈返回 main()。"},
  {status:"normal",label:"已捕获",method:0,current:true,explain:"main() 的 catch 捕获异常，执行兜底处理并输出提示。"},
  {status:"normal",label:"正常结束",method:-1,current:false,explain:"异常已处理，程序继续执行 finally 和后续正常流程。"}
];
let currentStep = 0, autoTimer = null;

function renderExperiment() {
  app.innerHTML = `
    ${pageShell("异常传播可视化实验", "观察异常发生、捕获及在方法调用链中传播的完整过程", `<button class="secondary-button" id="resetExperiment">重置</button>`)}
    <section class="experiment-layout">
      <article class="code-block experiment-code">
        <div class="code-header"><span>ExceptionFlow.java <b style="color:#7e9ed0">· 模拟执行</b></span><button class="copy-button" data-copy="experiment">复制</button></div>
        <pre class="code-content" id="experimentCode">
<span class="code-line ${currentStep<=0?'current':''}" data-line="1"><span class="line-num">1</span><span class="keyword">public static void</span> main(String[] args) {</span>
<span class="code-line ${currentStep===0?'current':''}" data-line="2"><span class="line-num">2</span>  <span class="keyword">try</span> {</span>
<span class="code-line ${currentStep===1?'current':''}" data-line="3"><span class="line-num">3</span>    divide(10, 0);</span>
<span class="code-line ${currentStep===2?'current':''}" data-line="4"><span class="line-num">4</span>  } <span class="keyword">catch</span> (<span class="type">ArithmeticException</span> e) {</span>
<span class="code-line ${currentStep===4?'current':''}" data-line="5"><span class="line-num">5</span>    System.out.println(<span class="string">"除数不能为0"</span>);</span>
<span class="code-line ${currentStep===5?'current':''}" data-line="6"><span class="line-num">6</span>  } <span class="keyword">finally</span> {</span>
<span class="code-line ${currentStep===5?'current':''}" data-line="7"><span class="line-num">7</span>    System.out.println(<span class="string">"执行结束"</span>);</span>
<span class="code-line" data-line="8"><span class="line-num">8</span>}</span>
<span class="code-line ${currentStep>=1&&currentStep<=3?'current':''}" data-line="10"><span class="line-num">10</span><span class="keyword">static int</span> divide(<span class="keyword">int</span> a, <span class="keyword">int</span> b) {</span>
<span class="code-line ${currentStep===2?'current':''}" data-line="11"><span class="line-num">11</span>  <span class="keyword">return</span> a / b; <span class="comment">// 异常发生位置</span></span>
<span class="code-line" data-line="12"><span class="line-num">12</span>}</span></pre>
      </article>
      <article class="card experiment-flow" id="experimentFlow"></article>
    </section>
    <section class="experiment-controls">
      <div class="control-buttons">
        <button id="prevStep">‹ 上一步</button><button class="primary-control" id="nextStep">下一步 ›</button><button id="autoPlay">▶ 自动播放</button>
      </div>
      <div class="step-explanation" id="stepExplanation"></div>
      <div class="step-count" id="stepCount"></div>
    </section>`;
  updateExperiment();
  document.getElementById("prevStep").onclick=()=>{currentStep=Math.max(0,currentStep-1);stopAuto();updateExperiment()};
  document.getElementById("nextStep").onclick=()=>{currentStep=Math.min(steps.length-1,currentStep+1);updateExperiment()};
  document.getElementById("resetExperiment").onclick=()=>{currentStep=0;stopAuto();renderExperiment()};
  document.getElementById("autoPlay").onclick=toggleAuto;
}

function updateExperiment() {
  const step=steps[currentStep];
  document.querySelectorAll(".code-line").forEach(l=>l.classList.remove("current"));
  if(currentStep===0) document.querySelector('[data-line="2"]').classList.add("current");
  if(currentStep===1) document.querySelector('[data-line="3"]').classList.add("current");
  if(currentStep===2) document.querySelector('[data-line="11"]').classList.add("current");
  if(currentStep===3) document.querySelector('[data-line="10"]').classList.add("current");
  if(currentStep===4) document.querySelector('[data-line="5"]').classList.add("current");
  if(currentStep===5) document.querySelector('[data-line="7"]').classList.add("current");
  document.getElementById("experimentFlow").innerHTML=`
    <div class="flow-title"><h3>方法调用层级</h3><span class="status-badge ${step.status==='error'?'error':'normal'}">${step.label}</span></div>
    <div class="method-stack">
      <div class="method-card ${currentStep===0?'active':''}"><strong>main()</strong><small>调用者</small></div>
      <div class="flow-arrow">${currentStep>=3?'↑ 异常传播':'↓ 方法调用'}</div>
      <div class="method-card ${currentStep>=1&&currentStep<=3?'active':''} ${currentStep===2?'exception':''}"><strong>divide()</strong><small>${currentStep===2?'异常发生':'执行中'}</small></div>
      <div class="flow-arrow">↓</div>
      <div class="method-card"><strong>JVM 运算</strong><small>${currentStep>=2?'异常对象':'准备执行'}</small></div>
    </div>`;
  document.getElementById("stepExplanation").innerHTML=`<strong>步骤 ${currentStep+1}：${step.label}</strong><p>${step.explain}</p>`;
  document.getElementById("stepCount").textContent=`${currentStep+1} / ${steps.length}`;
}
function toggleAuto(){
  if(autoTimer){stopAuto();return}
  const btn=document.getElementById("autoPlay");btn.textContent="Ⅱ 暂停";
  autoTimer=setInterval(()=>{if(currentStep>=steps.length-1){stopAuto();return}currentStep++;updateExperiment()},1300);
}
function stopAuto(){if(autoTimer)clearInterval(autoTimer);autoTimer=null;const b=document.getElementById("autoPlay");if(b)b.textContent="▶ 自动播放"}

let selectedOption=null;
const questionBank = [
  {id:"EX-Q-0001",kind:"例题",difficulty:"示例",title:"补全 try-catch 代码，使程序捕获除零异常",meta:"异常处理机制",code:"public class Demo {\n  public static void main(String[] args) {\n    try {\n      int result = 10 / 0;\n    } ______ (ArithmeticException e) {\n      System.out.println(\"除数不能为 0\");\n    }\n  }\n}",answer:"catch"},
  {id:"EX-Q-0002",kind:"练习题",difficulty:"简单",title:"补全代码，声明并处理一个 Exception",meta:"异常体系",code:"try {\n  throw new Exception(\"error\");\n} ______ (Exception e) {\n  System.out.println(e.getMessage());\n}",answer:"catch"},
  {id:"EX-Q-0003",kind:"练习题",difficulty:"中等",title:"补全方法声明，声明该方法可能抛出异常",meta:"异常抛出与传播",code:"static void readFile() ______ IOException {\n  // 读取文件\n}",answer:"throws"}
];

const questionById=Object.fromEntries(questionBank.map(q=>[q.id,q]));
let wrongIds=new Set(JSON.parse(localStorage.getItem("zhixue-wrong")||"[]"));
function saveWrong(){try{localStorage.setItem("zhixue-wrong",JSON.stringify([...wrongIds]))}catch(e){}}
function addWrong(id){if(!wrongIds.has(id)){wrongIds.add(id);saveWrong()}}
let currentQuestion=null;

function renderPractice(activeCategory = "异常的概念与体系", activeSubtopic = "什么是异常：与返回值、错误码的区别") {
  const category = knowledgeCategories.find(c=>c.name===activeCategory) || knowledgeCategories[0];
  const selectedQuestions = questionBank.map(q=>({...q, meta:activeSubtopic}));
  app.innerHTML=`
    ${pageShell("题库", "按知识分类练习，从例题到高难度题目循序渐进", `<button class="secondary-button" data-page="records">错题本 ›</button>`)}
    <nav class="bank-category-tabs">
      ${knowledgeCategories.map(c=>`<button class="${c.name===category.name?"active":""}" data-bank-category="${c.name}">${c.name}</button>`).join("")}
    </nav>
    <section class="bank-layout">
      <aside class="bank-sidebar card">
        <h3>知识点</h3>
        ${category.children.map(t=>`<button class="bank-subtopic ${activeSubtopic===t?"active":""}" data-bank-subtopic="${t}" data-bank-category="${category.name}"><span>${t}</span><small>3题</small></button>`).join("")}
      </aside>
      <article class="bank-main card">
        <div class="bank-toolbar">
          <div><strong>${category.name}</strong><small>知识点：${activeSubtopic} · 3 道代码补全题</small></div>
          <span class="bank-progress">代码补全题</span>
        </div>
        <div class="question-list">
          ${selectedQuestions.map((q,i)=>`
            <button class="question-row" data-question-index="${i}">
              <span class="question-number">${i+1}</span>
              <span class="question-copy"><small>${q.kind} · ${q.meta}</small><strong>${q.title}</strong></span>
              <span class="difficulty ${q.difficulty==="示例"?"example":q.difficulty==="简单"?"easy":q.difficulty==="中等"?"medium":"hard"}">${q.difficulty}</span>
              <span class="question-arrow">›</span>
            </button>`).join("")}
        </div>
      </article>
    </section>`;
  document.querySelectorAll("[data-bank-category]").forEach(el=>{el.onclick=()=>renderPractice(el.dataset.bankCategory,knowledgeCategories.find(c=>c.name===el.dataset.bankCategory).children[0])});
  document.querySelectorAll("[data-bank-subtopic]").forEach(el=>{el.onclick=()=>renderPractice(el.dataset.bankCategory,el.dataset.bankSubtopic)});
  document.querySelectorAll("[data-question-index]").forEach(el=>{el.onclick=()=>renderQuestionDetail(selectedQuestions[Number(el.dataset.questionIndex)])});
}

function renderQuestionDetail(question) {
  currentQuestion=question;
  app.innerHTML=`
    ${pageShell("题库练习", `${question.meta} · ${question.difficulty}`, `<button class="secondary-button" id="backToBank">返回题库</button>`)}
    <section class="practice-layout">
      <article class="card question-card">
        <div class="question-meta"><span class="tag blue">${question.kind}</span><span class="tag orange">${question.difficulty}</span><span class="question-progress">${question.meta}</span></div>
        <h2>${question.title}</h2>
        <p class="code-editor-tip">请在下方代码编辑区补全横线部分，然后提交代码。</p>
        <div class="code-editor"><div class="code-editor-header"><span>CodeEditor.java</span><span>Java</span></div><textarea id="codeAnswer" spellcheck="false">${question.code}</textarea></div>
        <div class="result-feedback" id="resultFeedback"></div>
        <div class="question-actions"><button class="primary-button" id="submitAnswer">提交答案</button></div>
      </article>
      <aside class="practice-side">
        <article class="card side-panel"><h3>题目解析</h3><p style="color:#7d8899;font-size:11px;line-height:1.8">提交答案后查看正确结果、知识讲解与关联知识点。</p></article>
        <article class="card side-panel"><h3>关联知识</h3><button class="text-button" data-category="异常的概念与体系" data-topic="Throwable / Error / Exception / RuntimeException 层次">查看异常体系 ›</button></article>
      </aside>
    </section>`;
  document.getElementById("backToBank").onclick=()=>renderPractice();
  document.getElementById("submitAnswer").onclick=submitAnswer;
}
function submitAnswer(){
  const input=document.getElementById("codeAnswer");
  if(!input){showToast("请先打开一道题","!");return}
  const feedback=document.getElementById("resultFeedback");
  const typed=input.value.match(/\b(catch|throws)\b/)?.[0] || "";
  const expected=currentQuestion?.answer || "catch";
  if(typed===expected){
    feedback.className="result-feedback show";feedback.innerHTML=`<strong>✓ 代码补全正确</strong><p>关键字填写正确，代码结构符合 Java 异常处理语法。</p>`;
  }else{
    feedback.className="result-feedback show error";feedback.innerHTML=`<strong>× 代码还需要调整</strong><p>请检查横线位置应填写的关键字，并确认代码块结构完整。</p>`;
    if(currentQuestion)addWrong(currentQuestion.id);
  }
  showToast(typed===expected?"代码补全正确，继续加油！":"已加入错题本，可查看解析");
}

function renderRecords(){
  const wrongs=[...wrongIds].map(id=>questionById[id]).filter(Boolean);
  app.innerHTML=`
    ${pageShell("学习记录", "查看知识分类掌握情况、题库练习与薄弱知识点", `<button class="secondary-button" data-page="practice">错题重练 ›</button>`)}
    <div class="record-stat-row">
      <article class="card record-stat"><small>知识分类完成数</small><strong>3 <span style="font-size:11px">/ 4</span></strong><span style="color:var(--green);font-size:10px">已有 1 个分类深入学习</span></article>
      <article class="card record-stat"><small>题库完成率</small><strong>76%</strong><div class="progress-track"><span style="width:76%"></span></div></article>
      <article class="card record-stat"><small>题库平均正确率</small><strong>82%</strong><span style="color:var(--green);font-size:10px">较上周提升 5%</span></article>
    </div>
    <section class="records-layout">
      <article class="card section-card"><div class="section-heading"><h3>知识分类掌握情况</h3><button class="text-button" data-page="knowledge">查看知识学习</button></div>
        ${[["异常处理与异常体系",88],["异常处理机制",82],["异常抛出与传播",68],["自定义异常与设计",54]].map(r=>`<div class="mastery-row"><span>${r[0]}</span><div class="progress-track"><span style="width:${r[1]}%;background:${r[1]<60?"#e89b2d":"#3478f6"}"></span></div><b>${r[1]}%</b></div>`).join("")}
      </article>
      <article class="card section-card"><div class="section-heading"><h3>最近题库练习</h3><button class="text-button" data-page="practice">进入题库</button></div>
        <div class="history-list">
          <div class="history-item"><div class="history-icon">✓</div><div><strong>异常传播机制练习</strong><small>今天 14:32 · 10题</small></div><span class="history-score">80%</span></div>
          <div class="history-item"><div class="history-icon">✓</div><div><strong>异常体系基础测试</strong><small>昨天 16:08 · 8题</small></div><span class="history-score">75%</span></div>
          <div class="history-item"><div class="history-icon">✓</div><div><strong>try-catch-finally 练习</strong><small>2026-11-20 · 12题</small></div><span class="history-score">91%</span></div>
        </div>
      </article>
    </section>
    <section class="card section-card wrongbook">
      <div class="section-heading"><h3>错题本</h3><small>共 ${wrongs.length} 题</small></div>
      ${wrongs.length ? wrongs.map((q,i)=>`<button class="wrong-item" data-wrong-id="${q.id}"><span class="wrong-num">${i+1}</span><span class="wrong-copy"><strong>${q.title}</strong><small>${q.kind} · ${q.difficulty} · ${q.meta}</small></span><b>重新练习 ›</b></button>`).join("") : `<div class="wrong-empty"><strong>暂无错题</strong><small>去题库练习，答错的题会自动收录到这里。</small></div>`}
    </section>`;
  document.querySelectorAll("[data-wrong-id]").forEach(el=>{el.onclick=()=>renderQuestionDetail(questionById[el.dataset.wrongId])});
}

function renderProfile(){
  app.innerHTML=`
    ${pageShell("个人中心", "管理个人资料与账户设置")}
    <section class="profile-layout">
      <article class="card profile-card"><div class="large-avatar">李</div><h2>李明</h2><p>liming@example.com</p><p style="margin-top:12px">初级学习者 · 加入 32 天</p></article>
      <article class="card profile-info"><div class="section-heading"><h3>基本资料</h3><button class="primary-button" id="saveProfile">保存修改</button></div>
        <div class="form-grid"><div class="field"><label>昵称</label><input value="李明"></div><div class="field"><label>邮箱</label><input value="liming@example.com"></div><div class="field"><label>学习方向</label><input value="Java 基础与异常处理"></div><div class="field"><label>学习目标</label><input value="掌握 Java 异常体系"></div></div>
      </article>
    </section>`;
  document.getElementById("saveProfile").onclick=()=>showToast("个人资料已保存");
}

function escapeHtml(text){const d=document.createElement("div");d.textContent=text;return d.innerHTML}
function showToast(text,icon="✓"){const toast=document.getElementById("toast");document.getElementById("toastText").textContent=text;document.getElementById("toastIcon").textContent=icon;toast.classList.add("show");setTimeout(()=>toast.classList.remove("show"),2200)}

function navigate(page){
  stopAuto();
  document.querySelectorAll(".nav-item").forEach(n=>n.classList.toggle("active",n.dataset.page===page));
  const routes={home:renderHome,knowledge:()=>renderKnowledge(),experiment:renderExperiment,practice:renderPractice,records:renderRecords,profile:renderProfile};
  (routes[page]||renderHome)();
  const aiContext=document.getElementById("aiContextTitle");
  if(aiContext){
    const contextNames={home:"学习首页推荐内容",knowledge:"知识学习",practice:"题库代码补全题",records:"学习记录",profile:"个人中心"};
    aiContext.textContent=contextNames[page]||"Java 异常学习";
  }
  window.scrollTo({top:0,behavior:"smooth"});
}

document.addEventListener("click",e=>{
  const pageEl=e.target.closest("[data-page]");
  if(pageEl){navigate(pageEl.dataset.page)}
  const categoryEl=e.target.closest("[data-category]");
  if(categoryEl){
    const topic=categoryEl.dataset.topic;
    renderKnowledge(categoryEl.dataset.category,topic||"");
  }
  const subtopicEl=e.target.closest("[data-subtopic]");
  if(subtopicEl){renderKnowledge(subtopicEl.dataset.category,subtopicEl.dataset.subtopic)}
  const topicEl=e.target.closest("[data-topic]");
  if(topicEl && !categoryEl){renderKnowledge("异常的概念与体系",topicEl.dataset.topic)}
  const copy=e.target.closest("[data-copy]");
  if(copy){showToast("代码已复制到剪贴板","✓")}
});

const modal=document.getElementById("searchModal");
document.getElementById("searchButton").onclick=()=>{modal.classList.add("open");modal.setAttribute("aria-hidden","false");setTimeout(()=>document.getElementById("globalSearch").focus(),50)};
document.getElementById("closeSearch").onclick=()=>{modal.classList.remove("open");modal.setAttribute("aria-hidden","true")};
document.querySelector(".modal-backdrop").onclick=()=>document.getElementById("closeSearch").click();
document.querySelectorAll("[data-open-knowledge]").forEach(b=>b.onclick=()=>{document.getElementById("closeSearch").click();renderKnowledge(b.dataset.openKnowledge)});
document.addEventListener("keydown",e=>{
  if((e.metaKey||e.ctrlKey)&&e.key==="k"){e.preventDefault();document.getElementById("searchButton").click()}
  if(e.key==="Escape"&&modal.classList.contains("open"))document.getElementById("closeSearch").click();
  if(e.key==="Escape"&&aiDrawer.classList.contains("open"))document.getElementById("closeAiDrawer").click();
});

const aiDrawer=document.getElementById("aiDrawer");
const appShell=document.querySelector(".app-shell");
document.getElementById("openAiDrawer").onclick=()=>{
  aiDrawer.classList.add("open");
  appShell.classList.add("ai-open");
  aiDrawer.setAttribute("aria-hidden","false");
  setTimeout(()=>document.getElementById("aiDrawerInput").focus(),180);
};
document.getElementById("closeAiDrawer").onclick=()=>{
  aiDrawer.classList.remove("open");
  appShell.classList.remove("ai-open");
  aiDrawer.setAttribute("aria-hidden","true");
};
document.querySelectorAll("[data-ai-prompt]").forEach(button=>{
  button.onclick=()=>{document.getElementById("aiDrawerInput").value=button.dataset.aiPrompt};
});
document.getElementById("sendAiDrawer").onclick=sendAiDrawer;
document.getElementById("aiDrawerInput").onkeydown=e=>{
  if(e.key==="Enter"&&!e.shiftKey){e.preventDefault();sendAiDrawer()}
};
function sendAiDrawer(){
  const input=document.getElementById("aiDrawerInput");
  const text=input.value.trim();
  if(!text)return;
  const messages=document.getElementById("aiDrawerMessages");
  messages.insertAdjacentHTML("beforeend",`<div class="drawer-message user">${escapeHtml(text)}</div>`);
  input.value="";
  messages.scrollTop=messages.scrollHeight;
  setTimeout(()=>{
    messages.insertAdjacentHTML("beforeend",`<div class="drawer-message ai"><strong>分析建议</strong><br>异常传播时，异常对象会沿调用栈向上传递，直到遇到匹配的 catch；finally 中的代码无论是否捕获异常都会执行。建议结合题目代码检查关键字和代码块位置。</div>`);
    messages.scrollTop=messages.scrollHeight;
  },700);
}

// 明亮 / 深色主题切换
const themeToggle = document.getElementById("themeToggle");
function applyTheme(theme){
  document.documentElement.dataset.theme = theme;
  if(themeToggle) themeToggle.textContent = theme === "dark" ? "☀" : "☾";
  try{ localStorage.setItem("zhixue-theme", theme); }catch(e){}
}
applyTheme(document.documentElement.dataset.theme === "dark" ? "dark" : "light");
if(themeToggle) themeToggle.onclick = () => applyTheme(document.documentElement.dataset.theme === "dark" ? "light" : "dark");

navigate("home");