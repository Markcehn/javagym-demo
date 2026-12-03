public class Solution {

    public static void main(String[] args) {
        Driver wang = new Driver("王芳", true);
        Bus bus = new Bus("37");
        bus.assignDriver(wang);
        System.out.println(bus.describe()); // 37 路：王芳
    }
}

class Bus {
    private String line;
    // Association with multiplicity 0..1 on the Driver end
    private Driver driver;

    public Bus(String line) {
        this.line = line;
    }

    public String getLine() {
        return line;
    }

    public Driver getDriver() {
        return driver;
    }

    public void assignDriver(Driver d) {
        driver = d;
    }

    public boolean canDepart() {
        if (driver == null) {
            return false;
        }
        return driver.hasLicense();
    }

    public String describe() {
        if (driver == null) {
            return line + " 路：无司机";
        }
        return line + " 路：" + driver.getName();
    }
}

class Driver {
    private String name;
    private boolean licensed;

    public Driver(String name, boolean licensed) {
        this.name = name;
        this.licensed = licensed;
    }

    public String getName() {
        return name;
    }

    public boolean hasLicense() {
        return licensed;
    }
}
