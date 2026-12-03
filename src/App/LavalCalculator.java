package App;

public class LavalCalculator {
    public static double[] calculate(double mass, double intensity, double pMagistral, double temp) {

        //const adiabata gazovaya g
        double k = 1.4;
        double R = 26.5;
        double g = 9.8;

        double p1 = 0.85 * pMagistral;

        double wcrit = Math.sqrt(2 * g * (k / (k + 1)) * R * temp);
        double pcrit = p1 * Math.pow((2.0 / (k + 1)), (k / (k -1)));
        double tcrit = temp * (2.0 / (k + 1));

        double rocrit = (pcrit / (R * tcrit)) * Math.pow(10, 4);

        double mSopel = 4;
        double fcrit = (intensity * mass * 1.43) / (0.95 * 60.0 * rocrit * wcrit);

        double dcritMetr = Math.sqrt((4 * fcrit) / Math.PI) * Math.pow(10, -4);
        double dcritmm = dcritMetr * 1000;

        double p2 = 1.4;
        double t2 = temp * Math.pow((p2 / p1), 0.286);
        double ro2 = (p2 / (R * t2)) * Math.pow(10, 4);

        double w2 = 0.98 * Math.sqrt(2 * g * (k / (k - 1)) * R * temp * (1 - Math.pow((p2 / p1), ((k - 1) / k))));

        double f2 = (intensity * mass * 1.43) / (0.95 * 60.0 * mSopel * ro2 * w2);
        double d2Meters = Math.sqrt((4 * f2) / Math.PI) * Math.pow(10, -4);
        double d2mm = d2Meters * 1000;

        double alpha = 4.9;
        double l2mm = (d2mm - dcritmm) / (2 * Math.tan(Math.toRadians(alpha)));

        return  new double[]{dcritmm, d2mm, w2, l2mm};
    }
}
