package semester1.practice13;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

class Product {

    private String sku;
    private String name;
    private double price;

    public Product(String sku, String name, double price) {
        this.sku = sku;
        this.name = name;
        if (price > 0) {
            this.price = price;
        }
    }

    public String getSku() {
        return sku;
    }

    public String getName() {
        return name;
    }

    public double getPrice() {
        return price;
    }

    @Override
    public String toString() {
        return name + " (" + sku + ") - " + price + " грн";
    }
}

class Warehouse {

    private HashMap<String, Product> catalog = new HashMap<>();
    private HashMap<String, Integer> stock = new HashMap<>();

    public boolean addProduct(Product p, int initialQty) {
        if (p == null || initialQty < 0) {
            return false;
        }
        if (catalog.containsKey(p.getSku())) {
            return false;
        }
        catalog.put(p.getSku(), p);
        stock.put(p.getSku(), initialQty);
        return true;
    }

    public boolean restock(String sku, int amount) {
        if (!catalog.containsKey(sku) || amount <= 0) {
            return false;
        }
        int current = stock.getOrDefault(sku, 0);
        stock.put(sku, current + amount);
        return true;
    }

    public boolean sell(String sku, int qty) {
        if (qty <= 0) {
            return false;
        }
        int current = stock.getOrDefault(sku, 0);
        if (current < qty) {
            return false;
        }
        stock.put(sku, current - qty);
        return true;
    }

    public int removeOutOfStock() {
        int removed = 0;
        Iterator<Map.Entry<String, Integer>> it = stock.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<String, Integer> entry = it.next();
            if (entry.getValue() == 0) {
                catalog.remove(entry.getKey());
                it.remove();
                removed++;
            }
        }
        return removed;
    }

    public double getTotalInventoryValue() {
        double total = 0;
        for (Map.Entry<String, Integer> entry : stock.entrySet()) {
            Product p = catalog.get(entry.getKey());
            if (p != null) {
                total += p.getPrice() * entry.getValue();
            }
        }
        return total;
    }

    public HashMap<String, Integer> getStockCopy() {
        return new HashMap<>(stock);
    }

    public HashMap<String, Product> getCatalog() {
        return catalog;
    }

    public HashMap<String, Integer> getStock() {
        return stock;
    }
}

public class Task2WarehouseInventory {

    public static void main(String[] args) {
        System.out.println("================ СКЛАД ТОВАРІВ (WAREHOUSE) ================");

        Warehouse wh = new Warehouse();

        wh.addProduct(new Product("SKU-1", "Ноутбук Lenovo", 28000.0), 3);
        wh.addProduct(new Product("SKU-2", "Мишка Logitech", 1200.0), 5);
        wh.addProduct(new Product("SKU-3", "Клавіатура Keychron", 3500.0), 2);
        wh.addProduct(new Product("SKU-4", "Кабель USB-C", 250.0), 4);

        System.out.println("Початкова вартість складу (4 позиції): " + wh.getTotalInventoryValue() + " грн");

        System.out.println();
        System.out.println("--- Операції руху товарів ---");

        wh.restock("SKU-2", 3);
        System.out.println("Поповнення SKU-2 (+3 шт.) -> залишок: " + wh.getStock().get("SKU-2"));

        wh.sell("SKU-1", 1);
        System.out.println("Продаж SKU-1 (-1 шт.) -> залишок: " + wh.getStock().get("SKU-1"));

        wh.sell("SKU-3", 2);
        System.out.println("Продаж SKU-3 (-2 шт.) -> залишок: " + wh.getStock().get("SKU-3"));

        boolean sold = wh.sell("SKU-4", 10);
        if (!sold) {
            System.out.println("Відхилено продаж SKU-4 (10 шт.) - на складі лише "
                    + wh.getStock().get("SKU-4") + " шт.");
        }

        wh.sell("SKU-4", 4);
        System.out.println("Продаж SKU-4 (-4 шт.) -> залишок: " + wh.getStock().get("SKU-4"));

        System.out.println();
        System.out.println("--- Очищення нульових залишків через Iterator ---");
        int removed = wh.removeOutOfStock();
        System.out.println("Видалено позицій із залишком 0: " + removed);
        System.out.println("Активних позицій залишилось: " + wh.getStock().size());

        for (Map.Entry<String, Integer> entry : wh.getStock().entrySet()) {
            Product p = wh.getCatalog().get(entry.getKey());
            System.out.println("SKU " + entry.getKey() + " (" + p.getName() + "): "
                    + entry.getValue() + " шт. x " + p.getPrice() + " = "
                    + (p.getPrice() * entry.getValue()) + " грн");
        }

        System.out.println("Підсумкова вартість складу: " + wh.getTotalInventoryValue() + " грн");
        System.out.println("==============================================================");
    }
}