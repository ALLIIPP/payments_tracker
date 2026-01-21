import java.io.File;
import java.io.FileWriter;
import java.util.Scanner;
import java.util.Arrays;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import payments.Global;
import java.io.PrintWriter;
import payments.pojos.OneTimePayment;
import payments.pojos.RecurringPayment;

public class PaymentFile {

    /**
     * deletes file from ./payments.txt by index
     */
    public static void deletePayment(int index, File file) {
        try {
            Scanner fileScanner = new Scanner(file);
            String[] lines = new String[0];
            int count = 0;

            while (fileScanner.hasNext()) {
                String line = fileScanner.nextLine();
                if (count != index) {
                    lines = Arrays.copyOf(lines, lines.length + 1);
                    lines[lines.length - 1] = line;
                }
                count++;
            }
            fileScanner.close();

            FileWriter fWriter = new FileWriter(file, false);
            PrintWriter outputFile = new PrintWriter(fWriter);
            for (int i = 0; i < lines.length; i++) {
                outputFile.println(lines[i]);
            }
            outputFile.close();
            System.out.println("Payment deleted successfully");
        } catch (Exception e) {
            System.out.println("error deleting payment: " + e.getMessage());
        }
    }

    /**
     * writes line to payment.txt by index (-1 == end of file)
     */
    public static void writePayment(int index, String paymentData, File file) {
        try {
            if (index == -1) {
                FileWriter fWriter = new FileWriter(file, true);
                PrintWriter outputFile = new PrintWriter(fWriter);
                outputFile.println(paymentData);
                outputFile.close();
            } else {
                Scanner fileScanner = new Scanner(file);
                String[] lines = new String[0];

                int count = 0;

                while (fileScanner.hasNextLine()) {
                    String line = fileScanner.nextLine();

                    lines = Arrays.copyOf(lines, lines.length + 1);
                    if (count == index) {
                        // eeplace with new payment data
                        lines[lines.length - 1] = paymentData;
                    } else {
                        // keeps original line
                        lines[lines.length - 1] = line;
                    }
                    count++;
                }
                fileScanner.close();

                FileWriter fWriter = new FileWriter(file, false);
                PrintWriter outputFile = new PrintWriter(fWriter);
                for (int i = 0; i < lines.length; i++) {
                    outputFile.println(lines[i]);
                }
                outputFile.close();
            }
        } catch (Exception e) {
            System.out.println("error writing payment: " + e.getMessage());
        }
    }

    /**
     * asks user input when creating payment (either one-time or recurring)
     */
    public static String inputBuilder(Global.paymentType type, Scanner scan, File file) {
        // here begin with date
        String input = "";
        while (input.equals("")) {
            System.out.print(Global.DATE_PROMPT[1]);
            String response = scan.nextLine();
            if (!isValidDate(response)) {
                System.out.println(Global.PAYMENT_FLIE_INVALID_DATE_INPUT);
            } else {
                input += formatDate(response);
            }
        }

        input += "$$_$$" + type;
        switch (type) {
            case TYPE_ONE_TIME_PAYMENT:
                input += OneTimePayment.inputBuilder(scan, file);
                break;
            case TYPE_RECURRING_PAYMENT:
                input += RecurringPayment.inputBuilder(scan, file);
                break;
            default:
                return ""; // shouldnt happen
        }
        return input;

    }

    /**
     * checks if input date is valid or not (MM/DD/YYY)
     */
    public static boolean isValidDate(String dateInput) {
        String[] input = dateInput.split("/");
        try {
            int day = Integer.parseInt(input[1]);
            int month = Integer.parseInt(input[0]);
            int year = Integer.parseInt(input[2]);
            return input.length == 3 && day <= 31 && day > 0 && month <= 12 && month > 0 && year > 1970 && year < 9999;
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * converts string dateInput (12/6/2025 || 12/06/2025) to days since unix start
     * (01/01/1970)
     */
    public static String formatDate(String dateInput) {
        try {
            // need to append leading zeros
            String[] dates = dateInput.split("/");
            String validatedInput = "";
            if (Integer.parseInt(dates[0]) < 10 && dates[0].length() == 1) {
                validatedInput += "0" + dates[0] + "/";
            } else {
                validatedInput += dates[0] + "/";
            }

            if (Integer.parseInt(dates[1]) < 10 && dates[1].length() == 1) {
                validatedInput += "0" + dates[1] + "/";
            } else {
                validatedInput += dates[1] + "/";
            }
            validatedInput += dates[2];

            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MM/dd/yyyy");
            LocalDate date = LocalDate.parse(validatedInput, formatter);

            long unixSeconds = date.atStartOfDay(ZoneId.of("UTC")).toEpochSecond();

            int daysSince = (int) Math.floor(unixSeconds / 86_400);

            return String.valueOf(daysSince);

        } catch (Exception e) {
            System.out.println(e);
            return "";
        }
    }

    /**
     * returns list of all payments matching a date input (includes index in
     * payments.txt file for updating and deleting)
     */
    public static String[][] fetchPayments(String day, File file) {
        try {
            Scanner fileScanner = new Scanner(file);
            String[][] samedayPayment = new String[0][0];
            int count = 0;
            while (fileScanner.hasNext()) {
                String line = fileScanner.nextLine();
                // parse day from line
                if (line.split("\\$\\$_\\$\\$")[0].equals(day)) {
                    samedayPayment = Arrays.copyOf(samedayPayment, samedayPayment.length + 1);
                    samedayPayment[samedayPayment.length - 1] = new String[] { String.valueOf(count), line };
                }
                count++;
            }
            fileScanner.close();
            return samedayPayment;
        } catch (Exception e) {
            System.out.println(e);
            return new String[0][0];
        }
    }

    /**
     * returns list of all payments within a given date range
     */
    public static String[][] fetchPayments(String start, String end, File file) {
        try {
            long rangeStart = Long.parseLong(start);
            long rangeEnd = Long.parseLong(end);
            Scanner fileScanner = new Scanner(file);
            String[][] paymentsInRange = new String[0][0];
            int count = 0;
            while (fileScanner.hasNext()) {
                String line = fileScanner.nextLine();
                int occurrenceCount = 0;

                // Get payment type
                Global.paymentType type = getPaymentTypeFromLine(line);
                switch (type) {
                    case TYPE_ONE_TIME_PAYMENT:
                        // one-time payments = check if date is in range
                        long paymentDate = Long.parseLong(line.split("\\$\\$_\\$\\$")[0]);
                        if (paymentDate >= rangeStart && paymentDate <= rangeEnd) {
                            occurrenceCount = 1;
                        }
                        break;
                    case TYPE_RECURRING_PAYMENT:
                        //recurring payments = count occurrences in range
                        RecurringPayment payment = RecurringPayment.parseFromFile(line);
                        if (payment != null) {
                            occurrenceCount = payment.occursInRange(rangeStart, rangeEnd);
                        }
                        break;
                    default:
                        break; //shouldnt happen
                }

                if (occurrenceCount > 0) {
                    for (int i = 0; i < occurrenceCount; i++) {
                        paymentsInRange = Arrays.copyOf(paymentsInRange, paymentsInRange.length + 1);
                        paymentsInRange[paymentsInRange.length - 1] = new String[] {
                                String.valueOf(count),
                                line,
                        };
                    }
                }
                count++;
            }
            fileScanner.close();
            return paymentsInRange;
        } catch (Exception e) {
            System.out.println(e);
            return new String[0][0];
        }
    }

    /**
     * gets payment type from a line in payments.txt
     */
    public static Global.paymentType getPaymentTypeFromLine(String line) {
        try {
            String[] segments = line.split("\\$\\$_\\$\\$");
            Global.paymentType type = Global.paymentType.valueOf(segments[1]);
            return type;
        } catch (IllegalArgumentException e) {
            System.out.println("Invalid payment type found");
            return null;
        }
    }

}
