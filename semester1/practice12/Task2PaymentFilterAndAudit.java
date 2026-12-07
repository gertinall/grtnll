package semester1.practice12;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Objects;

abstract class Payment {
    private final String id;
    private final String shopName;
    private final double amount;

    public Payment(String id, String shopName, double amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Сума платежу має бути більшою за 0");
        }
        this.id = id;
        this.shopName = shopName;
        this.amount = amount;
    }

    public String getId() { return id; }
    public String getShopName() { return shopName; }
    public double getAmount() { return amount; }

    public abstract double calculateFee();

    public double getNetAmount() {
        return amount - calculateFee();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Payment)) return false;
        Payment p = (Payment) o;
        return Objects.equals(id, p.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}

class CardPayment extends Payment {
    public CardPayment(String id, String shopName, double amount) {
        super(id, shopName, amount);
    }

    @Override
    public double calculateFee() {
        return getAmount() * 0.015;
    }
}

class TransferPayment extends Payment {
    public TransferPayment(String id, String shopName, double amount) {
        super(id, shopName, amount);
    }

    @Override
    public double calculateFee() {
        return getAmount() * 0.02 + 20.0;
    }
}

class PaymentProcessor {
    private ArrayList<Payment> payments = new ArrayList<>();
    private HashSet<String> blockedShops;
    private double maxLimit;

    public PaymentProcessor(HashSet<String> blockedShops, double maxLimit) {
        this.blockedShops = new HashSet<>(blockedShops);
        this.maxLimit = maxLimit;
    }

    public void addPayment(Payment p) {
        payments.add(p);
    }

    public HashSet<String> getBlockedShopsCopy() {
        return new HashSet<>(blockedShops);
    }

    public ArrayList<Payment> getPaymentsCopy() {
        return new ArrayList<>(payments);
    }

    public int cleanPayments() {
        int removed = 0;
        HashSet<String> seenIds = new HashSet<>();
        Iterator<Payment> it = payments.iterator();

        while (it.hasNext()) {
            Payment p = it.next();

            if (!seenIds.add(p.getId())) {
                System.out.println("  ❌ [ДУБЛІКАТ]      " + p.getId() + " | " + p.getShopName()
                        + " (" + round2(p.getAmount()) + " грн) - видалено!");
                it.remove();
                removed++;
            } else if (blockedShops.contains(p.getShopName())) {
                System.out.println("  ❌ [ЧОРНИЙ СПИСОК] " + p.getId() + " | " + p.getShopName()
                        + " (" + round2(p.getAmount()) + " грн) - видалено!");
                it.remove();
                removed++;
            } else if (p.getAmount() > maxLimit) {
                System.out.println("  ❌ [ПОНАД ЛІМІТ]   " + p.getId() + " | " + p.getShopName()
                        + " (" + round2(p.getAmount()) + " грн) - видалено!");
                it.remove();
                removed++;
            }
        }
        return removed;
    }

    public double getTotalGross() {
        double sum = 0;
        for (Payment p : payments) {
            sum += p.getAmount();
        }
        return sum;
    }

    public double getTotalFees() {
        double sum = 0;
        for (Payment p : payments) {
            sum += p.calculateFee();
        }
        return sum;
    }

    public HashSet<String> getApprovedShops() {
        HashSet<String> shops = new HashSet<>();
        for (Payment p : payments) {
            shops.add(p.getShopName());
        }
        return shops;
    }

    static double round2(double v) {
        return Math.round(v * 100.0) / 100.0;
    }
}

public class Task2PaymentFilterAndAudit {

    public static void main(String[] args) {
        System.out.println("================ БАНКІВСЬКИЙ ПЛАТІЖНИЙ ФІЛЬТР ================");

        HashSet<String> blocked = new HashSet<>();
        blocked.add("ScamShop");
        blocked.add("FakeStore");

        PaymentProcessor processor = new PaymentProcessor(blocked, 20000.0);

        processor.addPayment(new CardPayment("P-01", "Rozetka", 4000.0));
        processor.addPayment(new TransferPayment("P-02", "Comfy", 10000.0));
        processor.addPayment(new CardPayment("P-03", "ScamShop", 5000.0));
        processor.addPayment(new CardPayment("P-04", "LuxWatch", 25000.0));
        processor.addPayment(new CardPayment("P-01", "Rozetka", 4000.0)); // дублікат
        processor.addPayment(new CardPayment("P-05", "Rozetka", 2000.0));
        processor.addPayment(new TransferPayment("P-06", "Allo", 5000.0));

        System.out.println("Чорний список магазинів [" + blocked.size() + "]: " + blocked);
        System.out.println("Ліміт одного платежу: " + PaymentProcessor.round2(20000.0)
                + " грн | Вхідних платежів: " + processor.getPaymentsCopy().size());

        System.out.println();
        System.out.println("--- Очищення черги через Iterator.remove() ---");

        int removed = processor.cleanPayments();

        System.out.println();
        ArrayList<Payment> approved = processor.getPaymentsCopy();
        System.out.println("--- Схвалені платежі (залишилось " + approved.size() + ") ---");

        for (Payment p : approved) {
            System.out.println("  ✅ " + p.getId() + " | " + p.getShopName()
                    + " | Сума: " + PaymentProcessor.round2(p.getAmount())
                    + " | Комісія: " + PaymentProcessor.round2(p.calculateFee())
                    + " | Нетто: " + PaymentProcessor.round2(p.getNetAmount()) + " грн");
        }

        System.out.println();
        System.out.println("--- Фінансовий підсумок ---");

        double gross = processor.getTotalGross();
        double fees = processor.getTotalFees();

        System.out.println("Видалено платежів: " + removed + " | Схвалено: " + approved.size());
        System.out.println("Загальна сума (брутто): " + PaymentProcessor.round2(gross) + " грн");
        System.out.println("Загальна комісія:       " + PaymentProcessor.round2(fees) + " грн");
        System.out.println("Чиста сума (нетто):     " + PaymentProcessor.round2(gross - fees) + " грн");
        System.out.println("Унікальні магазини [" + processor.getApprovedShops().size() + "]: "
                + processor.getApprovedShops());

        System.out.println("====================================================================");
    }
}