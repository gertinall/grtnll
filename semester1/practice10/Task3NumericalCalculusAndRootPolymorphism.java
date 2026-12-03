package semester1.practice10;

import java.util.Arrays;

public class Task3NumericalCalculusAndRootPolymorphism {

    public static void main(String[] args) {
        System.out.println("================ ЧИСЕЛЬНИЙ АНАЛІЗ: ІНТЕРФЕЙСИ ТА ПОЛІМОРФІЗМ ================");

        double[] coefficients = {-5, -2, 0, 1};
        AbstractMathFunction[] functions = {
                new PolynomialFunction(coefficients),
                new DampedHarmonyFunction(4.0, 0.5, 2.0),
                new StepHeavisideFunction(1.5, 2.0, 5.0)
        };

        int[] simpsonSteps = {100, 100, 1000};
        double[] derivativePoints = {2.0, 1.0, 0.0};
        double[] startGuesses = {2.0, 0.7, 0.0};

        double a = 0.0;
        double b = 3.0;
        double exactPolynomialIntegral = -3.75;

        coefficients[0] = 999;

        System.out.println("Дослідження поліморфного масиву AbstractMathFunction[" + functions.length + "] на відрізку ["
                + NumText.fix(a, 2) + "; " + NumText.fix(b, 2) + "]:");
        System.out.println();

        for (int i = 0; i < functions.length; i++) {
            AbstractMathFunction fn = functions[i];

            String tag = (fn instanceof PolynomialFunction)
                    ? "final PolynomialFunction"
                    : fn.getClass().getSimpleName();

            System.out.println((i + 1) + ". Функція: " + fn.getFormulaTitle() + " [" + tag + "]");

            String integralLine = "   -> Інтеграл Сімпсона на [" + NumText.fix(a, 1) + "; " + NumText.fix(b, 1)
                    + "] (N=" + simpsonSteps[i] + "): "
                    + NumText.fix(fn.integrateSimpson(a, b, simpsonSteps[i]), 6);

            if (fn instanceof PolynomialFunction) {
                integralLine += " (Точне значення: " + NumText.fix(exactPolynomialIntegral, 6) + ")";
            }

            System.out.println(integralLine);

            if (fn instanceof Differentiable1D df) {
                double point = derivativePoints[i];
                String letter = fn.getFormulaTitle().substring(0, 1);

                System.out.println("   -> [Differentiable1D] Похідна " + letter + "'(" + NumText.fix(point, 1)
                        + "): аналітична = " + NumText.fix(df.derivative(point), 6)
                        + " | чисельна = " + NumText.fix(df.numericalDerivative(point), 6));
            }

            if (fn instanceof NewtonRootFindable rf) {
                double start = startGuesses[i];
                double root = rf.findRootNewton(start, 50);
                String letter = fn.getFormulaTitle().substring(0, 1);

                String check = (fn instanceof PolynomialFunction)
                        ? "(Перевірка " + letter + "(x*) = " + NumText.sci(fn.evaluate(root)) + ")"
                        : "(pi/4 = " + NumText.fix(Math.PI / 4, 7) + ")";

                System.out.println("   -> [NewtonRootFindable] Корінь " + letter + "(x) = 0 (старт x0="
                        + NumText.fix(start, 1) + "): x* = " + NumText.fix(root, 7) + " " + check);
            }

            if (!(fn instanceof Differentiable1D)) {
                System.out.println("   -> [Info] Функція розривна (не реалізує Differentiable1D / NewtonRootFindable) — пошук дотичних пропущено.");
            }

            if (i < functions.length - 1) {
                System.out.println();
            }
        }

        System.out.println("==============================================================================");
    }
}

class NumText {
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

interface Evaluable1D {
    double EPSILON = 1e-7;

    double evaluate(double x);
}

interface Integrable1D extends Evaluable1D {
    default double integrateSimpson(double a, double b, int n) {
        int steps = n;
        if (steps < 2) {
            steps = 100;
        }
        if (steps % 2 != 0) {
            steps++;
        }
        double h = (b - a) / steps;
        double sum = evaluate(a) + evaluate(b);
        for (int i = 1; i < steps; i++) {
            double weight = (i % 2 != 0) ? 4 : 2;
            sum += weight * evaluate(a + i * h);
        }
        return sum * h / 3;
    }
}

interface Differentiable1D extends Evaluable1D {
    double derivative(double x);

    default double numericalDerivative(double x) {
        double h = 1e-5;
        return (evaluate(x + h) - evaluate(x - h)) / (2 * h);
    }
}

interface NewtonRootFindable extends Differentiable1D {
    default double findRootNewton(double x0, int maxIter) {
        double x = x0;
        for (int i = 0; i < maxIter && Math.abs(evaluate(x)) > EPSILON; i++) {
            double slope = derivative(x);
            if (Math.abs(slope) < 1e-12) {
                break;
            }
            x = x - evaluate(x) / slope;
        }
        return x;
    }
}

abstract class AbstractMathFunction implements Integrable1D {
    private final String formulaTitle;

    public AbstractMathFunction(String formulaTitle) {
        this.formulaTitle = formulaTitle;
    }

    public final String getFormulaTitle() {
        return formulaTitle;
    }
}

final class PolynomialFunction extends AbstractMathFunction implements NewtonRootFindable {
    private final double[] coeffs;

    public PolynomialFunction(double[] coeffs) {
        super(buildTitle(coeffs));
        this.coeffs = Arrays.copyOf(coeffs, coeffs.length);
    }

    private static String buildTitle(double[] coeffs) {
        if (coeffs == null || coeffs.length == 0) {
            throw new IllegalArgumentException("Коефіцієнти многочлена не можуть бути порожніми");
        }
        String title = "P(x) = " + NumText.fix(coeffs[0], 2);
        for (int i = 1; i < coeffs.length; i++) {
            String sign = (coeffs[i] < 0) ? " - " : " + ";
            String power = (i == 1) ? "x" : "x^" + i;
            title += sign + NumText.fix(Math.abs(coeffs[i]), 2) + "*" + power;
        }
        return title;
    }

    public double[] getCoefficients() {
        return Arrays.copyOf(coeffs, coeffs.length);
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
    public double derivative(double x) {
        double sum = 0;
        double power = 1;
        for (int i = 1; i < coeffs.length; i++) {
            sum += i * coeffs[i] * power;
            power *= x;
        }
        return sum;
    }
}

class DampedHarmonyFunction extends AbstractMathFunction implements NewtonRootFindable {
    private final double amplitude;
    private final double decayRate;
    private final double omega;

    public DampedHarmonyFunction(double amplitude, double decayRate, double omega) {
        super("D(x) = " + NumText.fix(amplitude, 2) + " * exp(-" + NumText.fix(decayRate, 2) + "*x) * cos("
                + NumText.fix(omega, 2) + "*x)");
        this.amplitude = amplitude;
        this.decayRate = decayRate;
        this.omega = omega;
    }

    @Override
    public double evaluate(double x) {
        return amplitude * Math.exp(-decayRate * x) * Math.cos(omega * x);
    }

    @Override
    public double derivative(double x) {
        return -amplitude * Math.exp(-decayRate * x) * (decayRate * Math.cos(omega * x) + omega * Math.sin(omega * x));
    }
}

class StepHeavisideFunction extends AbstractMathFunction {
    private final double threshold;
    private final double lowValue;
    private final double highValue;

    public StepHeavisideFunction(double threshold, double lowValue, double highValue) {
        super("Step(x) = {" + NumText.fix(lowValue, 1) + " при x < " + NumText.fix(threshold, 1) + "; "
                + NumText.fix(highValue, 1) + " при x >= " + NumText.fix(threshold, 1) + "}");
        this.threshold = threshold;
        this.lowValue = lowValue;
        this.highValue = highValue;
    }

    @Override
    public double evaluate(double x) {
        return (x < threshold) ? lowValue : highValue;
    }
}