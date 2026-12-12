// 知识树：4 一级模块 / 16 二级分组 / 36 叶子知识点（共 56 节点）
// 与知识库 knowledge_points.json 严格对应
export const knowledgeTree = [
  { id: 'EX-01', title: '异常的概念与体系', icon: '⚡', color: 'blue',
    desc: '异常基础、Throwable 体系、受检与非受检、常见异常',
    groups: [
      { id: 'EX-01-01', title: '异常与错误的基本概念', leaves: [
        { id: 'EX-01-01-01', title: '什么是异常：与返回值、错误码的区别', difficulty: 1 },
        { id: 'EX-01-01-02', title: '异常的分类维度', difficulty: 1 } ] },
      { id: 'EX-01-02', title: 'Throwable 继承体系', leaves: [
        { id: 'EX-01-02-01', title: 'Throwable / Error / Exception / RuntimeException 层次', difficulty: 1 },
        { id: 'EX-01-02-02', title: 'Error 与 Exception 的边界', difficulty: 2 } ] },
      { id: 'EX-01-03', title: '受检异常与非受检异常', leaves: [
        { id: 'EX-01-03-01', title: '编译期检查规则（JLS 11.2）', difficulty: 2 },
        { id: 'EX-01-03-02', title: '什么时候该用受检异常', difficulty: 3 } ] },
      { id: 'EX-01-04', title: '异常对象的结构', leaves: [
        { id: 'EX-01-04-01', title: '类型、消息、栈轨迹三要素', difficulty: 2 },
        { id: 'EX-01-04-02', title: 'cause 链与 suppressed 异常', difficulty: 3 } ] },
      { id: 'EX-01-05', title: '常见内置异常', leaves: [
        { id: 'EX-01-05-01', title: '运行时异常清单与触发场景', difficulty: 1 },
        { id: 'EX-01-05-02', title: '受检异常清单与典型 API', difficulty: 2 } ] }
    ] },
  { id: 'EX-02', title: '异常的捕获与处理', icon: 'try', color: 'blue',
    desc: 'try-catch、finally 与 try-with-resources',
    groups: [
      { id: 'EX-02-01', title: 'try-catch', leaves: [
        { id: 'EX-02-01-01', title: 'try-catch 基本语法与执行流程', difficulty: 1 },
        { id: 'EX-02-01-02', title: 'catch 匹配顺序与子父类规则', difficulty: 2 },
        { id: 'EX-02-01-03', title: '多重捕获 multi-catch', difficulty: 2 } ] },
      { id: 'EX-02-02', title: 'finally', leaves: [
        { id: 'EX-02-02-01', title: 'finally 的执行时机', difficulty: 2 },
        { id: 'EX-02-02-02', title: 'finally 与 return / break 的覆盖陷阱', difficulty: 3 } ] },
      { id: 'EX-02-03', title: 'try-with-resources', leaves: [
        { id: 'EX-02-03-01', title: 'AutoCloseable 与资源声明', difficulty: 2 },
        { id: 'EX-02-03-02', title: '关闭顺序与抑制异常', difficulty: 3 } ] },
      { id: 'EX-02-04', title: '捕获后的处理动作', leaves: [
        { id: 'EX-02-04-01', title: '恢复、重试、包装重抛、转换返回', difficulty: 3 },
        { id: 'EX-02-04-02', title: '包装重抛时保留 cause', difficulty: 2 } ] }
    ] },
  { id: 'EX-03', title: '异常的抛出与声明', icon: '↑', color: 'orange',
    desc: 'throw、throws 与异常传播',
    groups: [
      { id: 'EX-03-01', title: 'throw', leaves: [
        { id: 'EX-03-01-01', title: 'throw 语句与可抛类型', difficulty: 1 },
        { id: 'EX-03-01-02', title: '重复抛出同一异常对象', difficulty: 3 } ] },
      { id: 'EX-03-02', title: 'throws', leaves: [
        { id: 'EX-03-02-01', title: 'throws 声明与调用者责任', difficulty: 2 },
        { id: 'EX-03-02-02', title: '重写方法中的异常声明限制', difficulty: 3 } ] },
      { id: 'EX-03-03', title: '异常传播', leaves: [
        { id: 'EX-03-03-01', title: '调用栈展开过程', difficulty: 3 },
        { id: 'EX-03-03-02', title: '栈轨迹阅读与根因定位', difficulty: 2 },
        { id: 'EX-03-03-03', title: '未捕获异常的最终去向', difficulty: 3 } ] }
    ] },
  { id: 'EX-04', title: '自定义异常与异常设计', icon: '✦', color: 'green',
    desc: '自定义异常、分层设计、日志与反模式',
    groups: [
      { id: 'EX-04-01', title: '自定义异常', leaves: [
        { id: 'EX-04-01-01', title: '继承 Exception 还是 RuntimeException', difficulty: 2 },
        { id: 'EX-04-01-02', title: '自定义异常的实现要点', difficulty: 2 } ] },
      { id: 'EX-04-02', title: '分层异常设计', leaves: [
        { id: 'EX-04-02-01', title: '异常转译与分层边界', difficulty: 3 },
        { id: 'EX-04-02-02', title: 'Spring Boot 统一异常处理', difficulty: 3 },
        { id: 'EX-04-02-03', title: '异常与统一返回码 / 事务回滚', difficulty: 3 } ] },
      { id: 'EX-04-03', title: '日志与可观测性', leaves: [
        { id: 'EX-04-03-01', title: '日志级别、上下文与堆栈打印', difficulty: 2 },
        { id: 'EX-04-03-02', title: '为什么不要只用 printStackTrace', difficulty: 2 } ] },
      { id: 'EX-04-04', title: '反模式与易混淆点', leaves: [
        { id: 'EX-04-04-01', title: '吞异常、catch Exception、用异常控流程', difficulty: 2 },
        { id: 'EX-04-04-02', title: '易混淆点辨析', difficulty: 2 },
        { id: 'EX-04-04-03', title: '异常的性能代价', difficulty: 3 } ] }
    ] }
]
