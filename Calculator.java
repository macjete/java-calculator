/**
 * Calculator：命令行计算器
 * 支持 + - * / % ^ 运算、括号与小数，也支持直接输入表达式求值。
 * 作者：FDE WorkMate
 */
public class Calculator {

    /** 命令行交互入口：无参数时进入交互模式，有参数时直接计算表达式。 */
    public static void main(String[] args) {
        if (args.length > 0) {
            String expr = String.join(" ", args);
            try {
                System.out.println(expr + " = " + format(evaluate(expr)));
            } catch (RuntimeException e) {
                System.err.println("错误：" + e.getMessage());
                System.exit(1);
            }
            return;
        }

        System.out.println("=== Java 计算器 ===");
        System.out.println("支持 + - * / % ^ 和括号，例如：(1 + 2) * 3 ^ 2");
        System.out.println("输入 q 退出");

        try (java.util.Scanner in = new java.util.Scanner(System.in)) {
            while (true) {
                System.out.print("> ");
                if (!in.hasNextLine()) {
                    break;
                }
                String line = in.nextLine().trim();
                if (line.isEmpty()) {
                    continue;
                }
                if (line.equalsIgnoreCase("q") || line.equalsIgnoreCase("quit") || line.equalsIgnoreCase("exit")) {
                    System.out.println("再见");
                    break;
                }
                try {
                    System.out.println("= " + format(evaluate(line)));
                } catch (RuntimeException e) {
                    System.out.println("错误：" + e.getMessage());
                }
            }
        }
    }

    /** 计算表达式并返回结果。 */
    public static double evaluate(String expression) {
        if (expression == null) {
            throw new IllegalArgumentException("表达式为空");
        }
        Parser parser = new Parser(expression);
        double value = parser.parseExpression();
        parser.skipSpaces();
        if (!parser.atEnd()) {
            throw new IllegalArgumentException("无法解析的字符：" + parser.peek());
        }
        return value;
    }

    /** 结果格式化：整数不显示小数位，其余保留最多 10 位有效小数。 */
    public static String format(double value) {
        if (Double.isNaN(value) || Double.isInfinite(value)) {
            return String.valueOf(value);
        }
        if (value == Math.rint(value) && Math.abs(value) < 1e15) {
            return String.valueOf((long) value);
        }
        return new java.math.BigDecimal(value)
                .round(new java.math.MathContext(10))
                .stripTrailingZeros()
                .toPlainString();
    }

    /** 递归下降解析器：expression := term (('+'|'-') term)*, term := power (('*'|'/'|'%') power)* */
    private static final class Parser {
        private final String src;
        private int pos;

        Parser(String src) {
            this.src = src;
        }

        boolean atEnd() {
            return pos >= src.length();
        }

        char peek() {
            return src.charAt(pos);
        }

        void skipSpaces() {
            while (pos < src.length() && Character.isWhitespace(src.charAt(pos))) {
                pos++;
            }
        }

        double parseExpression() {
            double value = parseTerm();
            while (true) {
                skipSpaces();
                if (atEnd()) {
                    return value;
                }
                char op = peek();
                if (op != '+' && op != '-') {
                    return value;
                }
                pos++;
                double right = parseTerm();
                value = op == '+' ? value + right : value - right;
            }
        }

        private double parseTerm() {
            double value = parsePower();
            while (true) {
                skipSpaces();
                if (atEnd()) {
                    return value;
                }
                char op = peek();
                if (op != '*' && op != '/' && op != '%') {
                    return value;
                }
                pos++;
                double right = parsePower();
                if (op == '*') {
                    value *= right;
                } else if (op == '/') {
                    if (right == 0) {
                        throw new ArithmeticException("除数不能为 0");
                    }
                    value /= right;
                } else {
                    if (right == 0) {
                        throw new ArithmeticException("取余的除数不能为 0");
                    }
                    value %= right;
                }
            }
        }

        /** 幂运算右结合：2 ^ 3 ^ 2 等于 2 ^ (3 ^ 2)。 */
        private double parsePower() {
            double base = parseUnary();
            skipSpaces();
            if (!atEnd() && peek() == '^') {
                pos++;
                double exponent = parsePower();
                return Math.pow(base, exponent);
            }
            return base;
        }

        private double parseUnary() {
            skipSpaces();
            if (atEnd()) {
                throw new IllegalArgumentException("表达式不完整");
            }
            char c = peek();
            if (c == '-') {
                pos++;
                return -parseUnary();
            }
            if (c == '+') {
                pos++;
                return parseUnary();
            }
            return parseAtom();
        }

        private double parseAtom() {
            skipSpaces();
            if (atEnd()) {
                throw new IllegalArgumentException("表达式不完整");
            }
            char c = peek();
            if (c == '(') {
                pos++;
                double value = parseExpression();
                skipSpaces();
                if (atEnd() || peek() != ')') {
                    throw new IllegalArgumentException("括号不匹配");
                }
                pos++;
                return value;
            }
            int start = pos;
            while (!atEnd() && (Character.isDigit(peek()) || peek() == '.')) {
                pos++;
            }
            if (start == pos) {
                throw new IllegalArgumentException("无法解析的字符：" + c);
            }
            String number = src.substring(start, pos);
            try {
                return Double.parseDouble(number);
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException("非法数字：" + number);
            }
        }
    }
}
