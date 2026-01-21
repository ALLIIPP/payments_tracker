import java.util.Scanner;

import payments.pojos.IndexedPayment;
import payments.pojos.OneTimePayment;
import payments.pojos.RecurringPayment;
import java.io.File;
import payments.Global;
import java.util.Arrays;

public class InputHandler {

    /**
     * handles creation of new payment
     */
    public static void handleCreatePayment(Scanner scan, File file) {
        String type = "";
        String paymentData = "";
        try {
            System.out.println(Global.HANDLE_CREATE_PAYMENT);
            System.out.println(Global.HANDLE_CREATE_PAYMENT_OPTIONS);
            System.out.print(">> ");

            while (type.equals("")) {
                type = scan.nextLine();
                switch (type) {
                    case "1":
                        paymentData = PaymentFile.inputBuilder(Global.paymentType.TYPE_ONE_TIME_PAYMENT, scan, file);
                        break;
                    case "2":
                        paymentData = PaymentFile.inputBuilder(Global.paymentType.TYPE_RECURRING_PAYMENT, scan, file);
                        break;
                    case "exit":
                        break;
                }
            }
            if (paymentData.equals("")) {
                System.out.println(Global.HANDLE_CREATE_PAYMENT_CANCELLED);
            } else {
                PaymentFile.writePayment(-1, paymentData, file);
                System.out.println(Global.HANDLE_CREATE_PAYMENT_SUCCESS);
            }

        } catch (Exception e) {
            System.out.println("error creating payment: " + e.getMessage());
        }
    }

    /**
     * handles update of payments
     */
    public static void handleUpdatePayment(Scanner scan, File file) {
        // get date first
        System.out.print(Global.HANDLE_UPDATE_PAYMENT + ": ");
        String date = "";
        while (date.equals("")) {
            String response = scan.nextLine();
            if (response.equals("exit")) {
                return;
            }
            if (PaymentFile.isValidDate(response)) {
                date = PaymentFile.formatDate(response);
            } else {
                System.out.println(Global.PAYMENT_FLIE_INVALID_DATE_INPUT);
            }
        }

        // fetch all lines matching that date
        String[][] dailyPayments = PaymentFile.fetchPayments(date, file);
        IndexedPayment[] payments = new IndexedPayment[0];

        for (int i = 0; i < dailyPayments.length; i++) {
            switch (PaymentFile.getPaymentTypeFromLine(dailyPayments[i][1])) {
                case Global.paymentType.TYPE_ONE_TIME_PAYMENT: {
                    payments = Arrays.copyOf(payments, payments.length + 1);
                    payments[payments.length - 1] = new IndexedPayment(i,
                            OneTimePayment.parseFromFile(dailyPayments[i][1]));
                    break;
                }
                case Global.paymentType.TYPE_RECURRING_PAYMENT: {
                    payments = Arrays.copyOf(payments, payments.length + 1);
                    payments[payments.length - 1] = new IndexedPayment(i,
                            RecurringPayment.parseFromFile(dailyPayments[i][1]));
                    break;
                }
                default: {
                    System.out.println("eror");
                }
            }
        }

        // return if no payments on that date
        if (payments.length == 0) {
            System.out.println(Global.HANDLE_UPDATE_PAYMENT_NO_PAYMENTS);
            return;
        }

        // print all dates
        for (int i = 0; i < payments.length; i++) {
            System.out.println("\t(" + i + ") " + payments[i].getLine().toString());
        }
        System.out.print(Global.HANDLE_UPDATE_PAYMENT_INDEX_OF_PAYMENT_TO_UPDATE);

        // decide which to edit
        int indexToUpdate = scan.nextInt();
        // clear pipe
        scan.nextLine();

        while (indexToUpdate < 0 || indexToUpdate >= payments.length) {
            try {
                System.out.println("invalid response");
                System.out.print(Global.HANDLE_UPDATE_PAYMENT_INDEX_OF_PAYMENT_TO_UPDATE);
                indexToUpdate = scan.nextInt();
                // clear pipe
                scan.nextLine();

            } catch (Exception e) {
                continue;
            }
        }

        // do this until theyre done
        while (true) {
            try {
                System.out.println(Global.HANDLE_UPDATE_PAYMENT_INDEX_OF_PROPERTY_TO_UPDATE);
                payments[indexToUpdate].getLine().prettyPrintWithIndex();
                System.out.print(">> ");
                String input = scan.nextLine();
                if (input.equals("exit")) {
                    return;
                }

                int index = Integer.parseInt(input);

                System.out.print(Global.HANDLE_UPDATE_PAYMENT_NEW_VALUE);
                String newValue = scan.nextLine();
                if (payments[indexToUpdate].getLine().editPaymentByCMDInput(index, newValue)) {
                    System.out.println("UPDATED PAYMENT: " + payments[indexToUpdate].getLine().toString());
                    PaymentFile.writePayment(payments[indexToUpdate].getIndex(),
                            payments[indexToUpdate].getLine().stringify(), file);
                } else {
                    System.out.println("FAILED TO UPDATE PAYMENT: invalid value");
                }
            } catch (Exception e) {
                continue;
            }
        }
    }

    /**
     * handles deletion of payment
     */
    public static void handleDeletePayment(Scanner scan, File file) {
        // get date
        System.out.print(Global.HANDLE_DELETE_PAYMENT + ": ");
        String date = "";
        while (date.equals("")) {
            String response = scan.nextLine();
            if (PaymentFile.isValidDate(response)) {
                date = PaymentFile.formatDate(response);
            }
        }

        // fetch all lines matching that date
        String[][] dailyPayments = PaymentFile.fetchPayments(date, file);
        IndexedPayment[] payments = new IndexedPayment[0];
        for (int i = 0; i < dailyPayments.length; i++) {
            switch (PaymentFile.getPaymentTypeFromLine(dailyPayments[i][1])) {
                case Global.paymentType.TYPE_ONE_TIME_PAYMENT: {
                    payments = Arrays.copyOf(payments, payments.length + 1);
                    payments[payments.length - 1] = new IndexedPayment(i,
                            OneTimePayment.parseFromFile(dailyPayments[i][1]));
                    break;
                }
                case Global.paymentType.TYPE_RECURRING_PAYMENT: {
                    payments = Arrays.copyOf(payments, payments.length + 1);
                    payments[payments.length - 1] = new IndexedPayment(i,
                            RecurringPayment.parseFromFile(dailyPayments[i][1]));
                    break;
                }
                default: {
                    System.out.println("eror");
                }
            }
        }

        // return if no payments on that date
        if (payments.length == 0) {
            System.out.println(Global.HANDLE_DELETE_PAYMENT_NO_PAYMENTS);
            return;
        }

        // print all dates
        for (int i = 0; i < payments.length; i++) {
            System.out.println("\t(" + i + ") " + payments[i].getLine().toString());
        }
        // decide which to delete
        while (true) {
            try {
                System.out.print(Global.HANDLE_DELETE_PAYMENT_INDEX_OF_PAYMENT_TO_UPDATE);
                String response = scan.nextLine();
                if (response.equals("exit")) {
                    return;
                }

                int index = payments[Integer.parseInt(response)].getIndex();

                PaymentFile.deletePayment(index, file);
            } catch (Exception e) {
                continue;
            }
        }
    }

    /**
     * handles printing of payments
     */
    public static void handlePrintPayment(Scanner scan, File file) {

        while (true) {
            try {
                System.out.println(Global.HANDLE_PRINT_PAYMENT);
                System.out.println(Global.HANDLE_PRINT_PAYMENT_OPTIONS);
                System.out.print(">> ");

                String printMode = scan.nextLine();

                if (printMode.equals("exit")) {
                    return;
                }

                String[][] payments = null;
                double total = 0;
                switch (printMode) {
                    case "1":
                        // need to ask for day
                        System.out.print(Global.HANDLE_PRINT_INPUT_DAY);
                        String day = scan.nextLine();
                        System.out.println("_________________________________________________________________");
                        System.out.println("|                           " + day + "                            |");
                        payments = PaymentFile.fetchPayments(PaymentFile.formatDate(day), file);
                        break;
                    case "2":
                        // how to show monthly
                        System.out.print(Global.HANDLE_PRINT_INPUT_RANGE_START);
                        String rangeStart = scan.nextLine();
                        System.out.print(Global.HANDLE_PRINT_INPUT_RANGE_END);
                        String rangeEnd = scan.nextLine();
                        System.out.println("_________________________________________________________________");
                        System.out.println(
                                "|                       " + rangeStart + "-" + rangeEnd + "                        |");

                        payments = PaymentFile.fetchPayments(PaymentFile.formatDate(rangeStart),
                                PaymentFile.formatDate(rangeEnd), file);
                        break;
                    default:
                        break;
                }

                for (int i = 0; i < payments.length; i++) {
                    switch (PaymentFile.getPaymentTypeFromLine(payments[i][1])) {
                        case Global.paymentType.TYPE_ONE_TIME_PAYMENT: {
                            OneTimePayment payment = OneTimePayment.parseFromFile(payments[i][1]);
                            System.out.println(payment.prettyPrintSimple());
                            total += payment.getAmount();
                            break;
                        }
                        case Global.paymentType.TYPE_RECURRING_PAYMENT: {
                            RecurringPayment payment = RecurringPayment.parseFromFile(payments[i][1]);
                            System.out.println(payment.prettyPrintSimple());
                            total += payment.getAmount();
                            break;
                        }
                        default: {
                            System.out.println("error parsing payment");
                        }
                    }
                }
                System.out.println("_________________________________________________________________");
                System.out.println("\t\t\t\tTOTAL: $" + total + "");
                System.out.println("");

            } catch (Exception e) {
                continue;
            }
        }

    }

}
