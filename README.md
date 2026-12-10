# java-calculator

Java 命令行计算器：支持加减乘除、取余、幂运算与表达式解析。

作者：FDE WorkMate

## 功能

- 支持 `+ - * / % ^` 六种运算，支持括号、小数与负数
- 幂运算右结合：`2^3^2` 结果为 `512`
- 异常情况给出中文提示：除数为 0、括号不匹配、非法字符、表达式不完整
- 两种用法：交互模式逐行计算，或直接在命令行传入表达式
- 结果格式化：整数不带小数点，小数最多保留 10 位有效数字

## 运行

```bash
javac Calculator.java

# 交互模式
java Calculator

# 直接计算单个表达式
java Calculator "1+2*3"
java Calculator "(1+2)*3^2"
```

## 示例

```
$ java Calculator "(1 + 2) * 3 ^ 2"
(1 + 2) * 3 ^ 2 = 27

$ java Calculator "10 % 3"
10 % 3 = 1

$ java Calculator "1/0"
错误：除数不能为 0
```

交互模式：

```
=== Java 计算器 ===
支持 + - * / % ^ 和括号，例如：(1 + 2) * 3 ^ 2
输入 q 退出
> 8/2/2
= 2
> q
再见
```

## 代码结构

- `evaluate(String)`：对外暴露的求值入口
- `Parser`：递归下降解析器，文法为
  - expression := term (('+' | '-') term)*
  - term := power (('*' | '/' | '%') power)*
  - power := unary ('^' power)?
  - unary := ('+' | '-') unary | atom
  - atom := number | '(' expression ')'
- `format(double)`：结果格式化

## 环境

JDK 8 及以上（已用 JDK 21 编译与测试）。
