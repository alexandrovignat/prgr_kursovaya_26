package App;

public class FurmaCalculator {
    public static double[] calculate(double massM, double intensityQ, double thetaDegrees) {
        double denominator = 1.168 - (9.42 * massM * Math.pow(10, -4));
        //число сопел
        double mRaw = (intensityQ / denominator) + 1;

        double m = Math.round(mRaw);

        double thetaRad = Math.toRadians(thetaDegrees);

        double numerator = Math.tan(thetaRad / 2.0);

        double sinpi = Math.sin(Math.toRadians(180.0 / m));

        double gammaRad = Math.asin(numerator / sinpi);

        double gammaDegrees = Math.toDegrees(gammaRad);

        return new double[]{m, gammaDegrees};
    }
}
