package pk.edu.uni.fitttrack;

public class BmiResult {
    public static final int UNDER = 0, NORMAL = 1, OVER = 2, OBESE = 3;

    public final double bmi, minWeight, maxWeight, water;
    public final int type;
    public final String category;

    public BmiResult(double heightCm, double weightKg) {
        double m = heightCm / 100.0;
        bmi = weightKg / (m * m);
        minWeight = 18.5 * m * m;
        maxWeight = 24.9 * m * m;
        water = weightKg * 0.03;   // litres per day

        if (bmi < 18.5) {
            type = UNDER;
            category = "Underweight";
        } else if (bmi < 25) {
            type = NORMAL;
            category = "Normal Weight";
        } else if (bmi < 30) {
            type = OVER;
            category = "Overweight";
        } else {
            type = OBESE;
            category = "Obese";
        }
    }
}
