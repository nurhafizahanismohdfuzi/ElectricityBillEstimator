package com.uitm.ict602.electricitybill;

public class BillCalculator {

    public static double calculateTotalCharges(double units) {
        double totalCharges = 0.0;

        if (units <= 200) {
            totalCharges = units * 0.218;
        } else if (units <= 300) {
            totalCharges = (200 * 0.218) + ((units - 200) * 0.334);
        } else if (units <= 600) {
            totalCharges = (200 * 0.218) + (100 * 0.334) + ((units - 300) * 0.516);
        } else {
            totalCharges = (200 * 0.218) + (100 * 0.334) + (300 * 0.516) + ((units - 600) * 0.546);
        }
        return totalCharges;
    }

    /**
     * Calculates final cost after deducting rebate percentage (0% - 5%).
     * Formula: Final cost = Total charges - (Total charges * (rebatePercent / 100.0))
     */
    public static double calculateFinalCost(double totalCharges, double rebatePercent) {
        return totalCharges - (totalCharges * (rebatePercent / 100.0));
    }

    /**
     * Returns a formatted breakdown string for user transparency.
     */
    public static String getBreakdownText(double units) {
        StringBuilder sb = new StringBuilder();
        if (units <= 200) {
            sb.append(String.format("• Block 1 (%.0f kWh × RM 0.218) = RM %.2f", units, units * 0.218));
        } else if (units <= 300) {
            sb.append(String.format("• Block 1 (200 kWh × RM 0.218) = RM %.2f\n", 200 * 0.218));
            sb.append(String.format("• Block 2 (%.0f kWh × RM 0.334) = RM %.2f", (units - 200), (units - 200) * 0.334));
        } else if (units <= 600) {
            sb.append(String.format("• Block 1 (200 kWh × RM 0.218) = RM %.2f\n", 200 * 0.218));
            sb.append(String.format("• Block 2 (100 kWh × RM 0.334) = RM %.2f\n", 100 * 0.334));
            sb.append(String.format("• Block 3 (%.0f kWh × RM 0.516) = RM %.2f", (units - 300), (units - 300) * 0.516));
        } else {
            sb.append(String.format("• Block 1 (200 kWh × RM 0.218) = RM %.2f\n", 200 * 0.218));
            sb.append(String.format("• Block 2 (100 kWh × RM 0.334) = RM %.2f\n", 100 * 0.334));
            sb.append(String.format("• Block 3 (300 kWh × RM 0.516) = RM %.2f\n", 300 * 0.516));
            sb.append(String.format("• Block 4 (%.0f kWh × RM 0.546) = RM %.2f", (units - 600), (units - 600) * 0.546));
        }
        return sb.toString();
    }
}
