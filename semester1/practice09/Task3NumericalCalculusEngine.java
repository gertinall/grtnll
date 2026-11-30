package semester1.practice09;

public class Task3NumericalCalculusEngine {

    public static void main(String[] args) {
        System.out.println("================ ЛАБОРАТОРІЯ ЧИСЕЛЬНОГО АНАЛІЗУ ================");

        double[] coefficients = {1, 0, 1};
        PolynomialFunction g = new PolynomialFunction(coefficients);
        coefficients[0] = 999;
        double[] leaked = g.getCoefficients();
        leaked[2] = -999;

        SineWaveFunction f = new SineWaveFunction(2.0, 1.0, 0.0);
        CompositeFunction1D h = new CompositeFunction1D(f, g);

        System.out.println("1. Многочлен g(x) = " + g.getExpressionName());
        System.out.println("   Значення g(2.0) = " + CalcText.fix(g.evaluate(2.0), 2));
        System.out.println("   Аналітична похідна g'(2.0) = " + CalcText.fix(g.analyticDerivative(2.0), 6)
                + " | Чисельна = " + CalcText.fix(g.numericalDerivative(2.0), 6)
                + " (Похибка: " + CalcText.sci(g.getDerivativeError(2.0)) + ")");
        System.out.println("   Інтеграл на [0.00; 3.00] (метод трапецій, N=1000): "
                + CalcText.fix(g.integrateTrapezoidal(0, 3, 1000), 4) + " (Точне значення: 12.0)");
        System.out.println();

        System.out.println("2. Гармонічна функція f(x) = " + f.getExpressionName());
        System.out.println("   Інтеграл на [0.00; " + CalcText.fix(Math.PI, 4) + "] (N=1000): "
                + CalcText.fix(f.integrateTrapezoidal(0, Math.PI, 1000), 4));
        System.out.println();

        double x = 1.5;
        double inner = g.evaluate(x);

        System.out.println("3. Суперпозиція (Композиція об'єктів) H(x) = f(g(x)) = 2*sin(x^2 + 1):");
        System.out.println("   Точка x = " + CalcText.fix(x, 2) + ":");
        System.out.println("   -> H(" + CalcText.fix(x, 2) + ") = 2 * sin(" + CalcText.fix(inner, 2) + ") = "
                + CalcText.fix(h.evaluate(x), 6));
        System.out.println("   -> Аналітична похідна H'(" + CalcText.fix(x, 2) + ") за правилом ланцюга: "
                + CalcText.fix(h.analyticDerivative(x), 6));
        System.out.println("   -> Чисельна похідна H'(" + CalcText.fix(x, 2) + ") через кінцеву різницю: "
                + CalcText.fix(h.numericalDerivative(x), 6));

        double error = h.getDerivativeError(x);
        String verdict = (error < 1e-9) ? "ІДЕАЛЬНИЙ ЗБІГ!" : "ЗАНАДТО ВЕЛИКА ПОХИБКА!";

        System.out.println("   -> Розбіжність між формулами: " + CalcText.sci(error) + " (" + verdict + ")");
        System.out.println("================================================================");
    }
}

class CalcText {
    public static String fix(double value, int digits) {
        long power = 1;
        for (int i = 0; i < digits; i++) {
            power *= 10;
        }
        long scaled = Math.round(Math.abs(value) * power);
        String sign = (value < 0 && scaled != 0) ? "-" : "";
        if (digits == 0) {
            return sign + scaled;
        }
        String fraction = "" + (scaled % power);
        while (fraction.length() < digits) {
            fraction = "0" + fraction;
        }
        return sign + (scaled / power) + "." + fraction;
    }

    public static String sci(double value) {
        double absolute = Math.abs(value);
        if (absolute == 0) {
            return "0.00e+00";
        }
        int exponent = (int) Math.floor(Math.log10(absolute));
        double mantissa = absolute / Math.pow(10, exponent);
        if (Math.round(mantissa * 100) >= 1000) {
            mantissa /= 10;
            exponent++;
        }
        String exponentText = "" + Math.abs(exponent);
        if (exponentText.length() < 2) {
            exponentText = "0" + exponentText;
        }
        return fix(mantissa, 2) + "e" + (exponent < 0 ? "-" : "+") + exponentText;
    }
}

abstract class AbstractFunction1D {
    private final String expressionName;

    public AbstractFunction1D(String expressionName) {
        this.expressionName = expressionName;
    }

    public String getExpressionName() {
        return expressionName;
    }

    public abstract double evaluate(double x);

    public abstract double analyticDerivative(double x);

    public final double numericalDerivative(double x) {
        double h = 1e-5;
        return (evaluate(x + h) - evaluate(x - h)) / (2 * h);
    }

    public final double getDerivativeError(double x) {
        return Math.abs(analyticDerivative(x) - numericalDerivative(x));
    }

    public final double integrateTrapezoidal(double a, double b, int intervals) {
        int n = (intervals <= 0) ? 1000 : intervals;
        double step = (b - a) / n;
        double sum = (evaluate(a) + evaluate(b)) / 2;
        for (int i = 1; i < n; i++) {
            sum += evaluate(a + i * step);
        }
        return sum * step;
    }

    @Override
    public String toString() {
        return getClass().getSimpleName() + "[" + expressionName + "]";
    }
}

class PolynomialFunction extends AbstractFunction1D {
    private final double[] coeffs;

    public PolynomialFunction(double[] coeffs) {
        super(buildName(coeffs));
        this.coeffs = new double[coeffs.length];
        for (int i = 0; i < coeffs.length; i++) {
            this.coeffs[i] = coeffs[i];
        }
    }

    private static String buildName(double[] coeffs) {
        if (coeffs == null || coeffs.length == 0) {
            throw new IllegalArgumentException("Коефіцієнти многочлена не можуть бути порожніми");
        }
        String name = CalcText.fix(coeffs[0], 2);
        for (int i = 1; i < coeffs.length; i++) {
            String sign = (coeffs[i] < 0) ? " - " : " + ";
            String power = (i == 1) ? "x" : "x^" + i;
            name += sign + CalcText.fix(Math.abs(coeffs[i]), 2) + "*" + power;
        }
        return name;
    }

    public double[] getCoefficients() {
        double[] copy = new double[coeffs.length];
        for (int i = 0; i < coeffs.length; i++) {
            copy[i] = coeffs[i];
        }
        return copy;
    }

    @Override
    public double evaluate(double x) {
        double sum = 0;
        double power = 1;
        for (int i = 0; i < coeffs.length; i++) {
            sum += coeffs[i] * power;
            power *= x;
        }
        return sum;
    }

    @Override
    public double analyticDerivative(double x) {
        double sum = 0;
        double power = 1;
        for (int i = 1; i < coeffs.length; i++) {
            sum += i * coeffs[i] * power;
            power *= x;
        }
        return sum;
    }
}

class SineWaveFunction extends AbstractFunction1D {
    private final double amplitude;
    private final double omega;
    private final double phase;

    public SineWaveFunction(double amplitude, double omega, double phase) {
        super(CalcText.fix(amplitude, 2) + "*sin(" + CalcText.fix(omega, 2) + "*x + " + CalcText.fix(phase, 2) + ")");
        this.amplitude = amplitude;
        this.omega = omega;
        this.phase = phase;
    }

    @Override
    public double evaluate(double x) {
        return amplitude * Math.sin(omega * x + phase);
    }

    @Override
    public double analyticDerivative(double x) {
        return amplitude * omega * Math.cos(omega * x + phase);
    }
}

class CompositeFunction1D extends AbstractFunction1D {
    private final AbstractFunction1D outer;
    private final AbstractFunction1D inner;

    public CompositeFunction1D(AbstractFunction1D outer, AbstractFunction1D inner) {
        super("(" + outer.getExpressionName() + " ∘ " + inner.getExpressionName() + ")");
        this.outer = outer;
        this.inner = inner;
    }

    @Override
    public double evaluate(double x) {
        return outer.evaluate(inner.evaluate(x));
    }

    @Override
    public double analyticDerivative(double x) {
        return outer.analyticDerivative(inner.evaluate(x)) * inner.analyticDerivative(x);
    }
}