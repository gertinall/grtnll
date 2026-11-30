package semester1.practice09;

public class Task2WorkstationConfigurator {

    public static void main(String[] args) {
        System.out.println("================ КОНФІГУРАТОР РОБОЧОЇ СТАНЦІЇ (КОМПОЗИЦІЯ) ================");

        Motherboard board = new Motherboard("ASUS ROG B650", "AM5", 4);
        PowerSupplyUnit psu = new PowerSupplyUnit("Seasonics 750W Gold", 750, 0.90);
        WorkstationPC pc = new WorkstationPC("DeepLearning-Rig", board, psu);

        ProcessorUnit wrongCpu = new ProcessorUnit("Intel Core i9", 21000, "LGA1700", 24, 5.8, 125);
        ProcessorUnit cpu = new ProcessorUnit("AMD Ryzen 9 7950X", 24500, "AM5", 16, 5.7, 170);
        GraphicsAccelerator gpu = new GraphicsAccelerator("NVIDIA RTX 4080 Super", 46900, 16, 552, 320);

        int[] samples = {7450, 7400, 7500};
        NvmeSsdDrive ssd = new NvmeSsdDrive("Samsung 990 Pro 2TB", 7500, 2000, 7450, samples);
        samples[0] = 1;
        int[] leaked = ssd.getSpeedSamples();
        leaked[1] = 0;

        System.out.println("[ПЕРЕВІРКА СУМІСНОСТІ]:");
        pc.installComponent(wrongCpu);
        pc.installComponent(cpu);
        pc.installComponent(gpu);
        pc.installComponent(ssd);

        System.out.println();
        System.out.print(pc);
        System.out.println("===========================================================================");
    }
}

    class PcText {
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
}

class Motherboard {
    private final String model;
    private final String socketType;
    private final int maxExpansionSlots;

    public Motherboard(String model, String socketType, int maxExpansionSlots) {
        if (maxExpansionSlots < 1 || maxExpansionSlots > 8) {
            throw new IllegalArgumentException("Кількість слотів повинна бути від 1 до 8");
        }
        this.model = model;
        this.socketType = socketType;
        this.maxExpansionSlots = maxExpansionSlots;
    }

    public String getModel() {
        return model;
    }

    public String getSocketType() {
        return socketType;
    }

    public int getMaxExpansionSlots() {
        return maxExpansionSlots;
    }

    public boolean isSocketCompatible(String cpuSocket) {
        return socketType.equalsIgnoreCase(cpuSocket);
    }
}

class PowerSupplyUnit {
    private final String model;
    private final int maxOutputWatts;
    private final double efficiencyCoefficient;

    public PowerSupplyUnit(String model, int maxOutputWatts, double efficiencyCoefficient) {
        if (maxOutputWatts <= 0) {
            throw new IllegalArgumentException("Потужність БЖ повинна бути додатною");
        }
        if (efficiencyCoefficient < 0.80 || efficiencyCoefficient > 0.96) {
            throw new IllegalArgumentException("ККД повинен бути в межах [0.80; 0.96]");
        }
        this.model = model;
        this.maxOutputWatts = maxOutputWatts;
        this.efficiencyCoefficient = efficiencyCoefficient;
    }

    public String getModel() {
        return model;
    }

    public int getMaxOutputWatts() {
        return maxOutputWatts;
    }

    public double getEfficiencyCoefficient() {
        return efficiencyCoefficient;
    }

    public int getSafeContinuousWatts() {
        return (int) (maxOutputWatts * 0.85);
    }

    public double calculateWallPowerDraw(int internalLoadWatts) {
        return internalLoadWatts / efficiencyCoefficient;
    }
}

abstract class AbstractHardwareComponent {
    private final String modelName;
    private final double priceUah;

    public AbstractHardwareComponent(String modelName, double priceUah) {
        if (priceUah < 0) {
            throw new IllegalArgumentException("Ціна не може бути від'ємною");
        }
        this.modelName = modelName;
        this.priceUah = priceUah;
    }

    public String getModelName() {
        return modelName;
    }

    public double getPriceUah() {
        return priceUah;
    }

    public abstract int getPowerWatts();

    public abstract double getBenchmarkScore();

    public abstract String getCategory();

    @Override
    public String toString() {
        return "[" + getCategory() + "] " + modelName + " (" + getPowerWatts() + " Вт | Score: "
                + PcText.fix(getBenchmarkScore(), 1) + ")";
    }
}

class ProcessorUnit extends AbstractHardwareComponent {
    private final String socket;
    private final int cores;
    private final double boostClockGhz;
    private final int tdpWatts;

    public ProcessorUnit(String modelName, double priceUah, String socket, int cores, double boostClockGhz, int tdpWatts) {
        super(modelName, priceUah);
        this.socket = socket;
        this.cores = cores;
        this.boostClockGhz = boostClockGhz;
        this.tdpWatts = tdpWatts;
    }

    public String getSocket() {
        return socket;
    }

    @Override
    public int getPowerWatts() {
        return tdpWatts;
    }

    @Override
    public double getBenchmarkScore() {
        return cores * boostClockGhz * 120.0;
    }

    @Override
    public String getCategory() {
        return "CPU";
    }
}

class GraphicsAccelerator extends AbstractHardwareComponent {
    private final int vramGb;
    private final int tensorCores;
    private final int boardPowerWatts;

    public GraphicsAccelerator(String modelName, double priceUah, int vramGb, int tensorCores, int boardPowerWatts) {
        super(modelName, priceUah);
        this.vramGb = vramGb;
        this.tensorCores = tensorCores;
        this.boardPowerWatts = boardPowerWatts;
    }

    @Override
    public int getPowerWatts() {
        return boardPowerWatts;
    }

    @Override
    public double getBenchmarkScore() {
        return vramGb * 250.0 + tensorCores * 1.5;
    }

    @Override
    public String getCategory() {
        return "GPU";
    }
}

class NvmeSsdDrive extends AbstractHardwareComponent {
    private final int capacityGb;
    private final int readSpeedMbSec;
    private final int[] speedSamples;

    public NvmeSsdDrive(String modelName, double priceUah, int capacityGb, int readSpeedMbSec, int[] speedSamples) {
        super(modelName, priceUah);
        this.capacityGb = capacityGb;
        this.readSpeedMbSec = readSpeedMbSec;
        int length = (speedSamples != null) ? speedSamples.length : 0;
        this.speedSamples = new int[length];
        for (int i = 0; i < length; i++) {
            this.speedSamples[i] = speedSamples[i];
        }
    }

    public int[] getSpeedSamples() {
        int[] copy = new int[speedSamples.length];
        for (int i = 0; i < speedSamples.length; i++) {
            copy[i] = speedSamples[i];
        }
        return copy;
    }

    @Override
    public int getPowerWatts() {
        return 12;
    }

    @Override
    public double getBenchmarkScore() {
        return readSpeedMbSec * 0.25;
    }

    @Override
    public String getCategory() {
        return "NVMe SSD";
    }
}

class WorkstationPC {
    private final String buildName;
    private final Motherboard motherboard;
    private final PowerSupplyUnit psu;
    private final AbstractHardwareComponent[] components;
    private int componentCount = 0;

    public WorkstationPC(String buildName, Motherboard motherboard, PowerSupplyUnit psu) {
        if (motherboard == null || psu == null) {
            throw new IllegalArgumentException("Плата та блок живлення обов'язкові");
        }
        this.buildName = buildName;
        this.motherboard = motherboard;
        this.psu = psu;
        this.components = new AbstractHardwareComponent[motherboard.getMaxExpansionSlots()];
    }

    public boolean installComponent(AbstractHardwareComponent comp) {
        if (comp == null) {
            System.out.println("❌ Відмова: компонент не вказано");
            return false;
        }
        if (componentCount >= motherboard.getMaxExpansionSlots()) {
            System.out.println("❌ Відмова: немає вільних слотів для " + comp.getModelName());
            return false;
        }
        if (comp instanceof ProcessorUnit) {
            ProcessorUnit cpu = (ProcessorUnit) comp;
            if (!motherboard.isSocketCompatible(cpu.getSocket())) {
                System.out.println("❌ Відмова: Процесор " + cpu.getModelName() + " (" + cpu.getSocket()
                        + ") несумісний із платою " + motherboard.getModel() + " (Сокет " + motherboard.getSocketType() + ")!");
                return false;
            }
        }
        int newLoad = getTotalPowerWatts() + comp.getPowerWatts();
        if (newLoad > psu.getSafeContinuousWatts()) {
            System.out.println("❌ Відмова: " + comp.getModelName() + " перевантажить БЖ (" + newLoad
                    + " Вт > безпечного ліміту " + psu.getSafeContinuousWatts() + " Вт)!");
            return false;
        }
        components[componentCount++] = comp;
        System.out.println("✅ Встановлено: " + comp);
        return true;
    }

    public int getTotalPowerWatts() {
        int sum = 0;
        for (int i = 0; i < componentCount; i++) {
            sum += components[i].getPowerWatts();
        }
        return sum;
    }

    public double getTotalSystemScore() {
        double sum = 0;
        for (int i = 0; i < componentCount; i++) {
            sum += components[i].getBenchmarkScore();
        }
        return sum;
    }

    public double getTotalBuildPrice() {
        double sum = 0;
        for (int i = 0; i < componentCount; i++) {
            sum += components[i].getPriceUah();
        }
        return sum;
    }

    @Override
    public String toString() {
        int load = getTotalPowerWatts();
        String status = (load <= psu.getSafeContinuousWatts()) ? "СТАБІЛЬНО!" : "ПЕРЕВАНТАЖЕННЯ!";
        String result = "[ПАСПОРТ ЗБІРКИ '" + buildName + "']:\n";
        result += "  Материнська плата: " + motherboard.getModel() + " (Socket: " + motherboard.getSocketType()
                + ", Слотів: " + componentCount + "/" + motherboard.getMaxExpansionSlots() + ")\n";
        result += "  Блок живлення:     " + psu.getModel() + " (Безпечний ліміт 85%: " + psu.getSafeContinuousWatts()
                + " Вт, ККД: " + (int) Math.round(psu.getEfficiencyCoefficient() * 100) + "%)\n";
        result += "  Внутрішнє споживання: " + load + " Вт (З розетки з урахуванням ККД: "
                + PcText.fix(psu.calculateWallPowerDraw(load), 2) + " Вт) -> " + status + "\n";
        result += "  Сумарний індекс продуктивності: " + PcText.fix(getTotalSystemScore(), 2) + " балів\n";
        result += "  Загальна вартість конфігурації: " + PcText.fix(getTotalBuildPrice(), 2) + " грн\n";
        return result;
    }
}