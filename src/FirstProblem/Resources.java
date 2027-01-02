package FirstProblem;

public class Resources {
    int teams, fuel, medicine, food;
    Resources(int teams, int fuel, int medicine, int food) {
        this.teams = teams; this.fuel = fuel; this.medicine = medicine; this.food = food;
    }
    boolean covers(Resources r) {
        return teams >= r.teams && fuel >= r.fuel && medicine >= r.medicine && food >= r.food;
    }

    void add(Resources r) {
        teams += r.teams; fuel += r.fuel; medicine += r.medicine; food += r.food;
    }

    void subtract(Resources r) {
        teams -= r.teams; fuel -= r.fuel; medicine -= r.medicine; food -= r.food;
    }

    Resources copy() { return new Resources(teams, fuel, medicine, food); }
}