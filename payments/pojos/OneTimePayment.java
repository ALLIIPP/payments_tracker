package payments.pojos;

import payments.FileActions;
import payments.Global;
import java.io.File;
import java.util.Date;
import java.util.Scanner;

public class OneTimePayment extends Payment implements FileActions {

    public static final String[][] QUESTIONAIRRE = new String[][] { Global.NAME_PROMPT, Global.LOCATION_PROMPT,
            Global.AMOUNT_PROMPT, Global.TAGS_PROMPT, Global.ADDITIONAL_INFO_PROMPT };

    public OneTimePayment(String name, long date, String location, double amount, String[] tags,
            String additionalInfo) {
        super(name, date, location, amount, tags, additionalInfo);
    }

    /**
     * returns string for displaying object to user
     */
    public String toString() {
        Date printableDate = new java.util.Date(date * 86_400 * 1000);
        String result = "DATE: " + printableDate + "\tNAME: " + name + "\tLOCATION " + location + "\tAMOUNT: " + amount
                + "\tTAGS: [";
        for (int i = 0; i < tags.length; i++) {
            result += tags[i] + ",";
        }
        result += "]" + "\tADDITIONALINFO: " + additionalInfo;
        return result;
    }

    /**
     * returns string for writing object to file
     */
    @Override
    public String stringify() {
        String tags = "";
        for (int i = 0; i < this.tags.length; i++) {
            tags += this.tags[i];
            if (i < this.tags.length - 1) {
                tags += ",";
            }
        }

        return date + "$$_$$TYPE_ONE_TIME_PAYMENT" +
                "$$_$$name\\\\:://" + name +
                "$$_$$location\\\\:://" + location +
                "$$_$$amount\\\\:://" + amount +
                "$$_$$tags\\\\:://" + tags +
                "$$_$$additionalInfo\\\\:://" + additionalInfo;
    }

    /**
     * prints object in [field, value] pairs to be editted by user
     */
    @Override
    public void prettyPrintWithIndex() {
        for (int i = 0; i < QUESTIONAIRRE.length; i++) {
            System.out.println("\t(" + i + ")" + QUESTIONAIRRE[i][0]);
        }
    }

    /**
     * prints name and amount formatted with consistant length in console
     */
    @Override
    public String prettyPrintSimple() {
        String output = "|" + name;
        for (int i = 0; i < 63 - (name.length() + String.valueOf(amount).length()); i++) {
            output += " ";
        }
        output += "$" + amount + "|";
        return output;
    }

    /**
     * validates changes to payment object during user update
     */
    @Override
    public boolean editPaymentByCMDInput(int index, String value) {
        switch (QUESTIONAIRRE[index][0]) {
            case "name":
                if (!Payment.validateName(value)) {
                    return false;
                }
                name = value;
                break;
            case "location":
                if (!Payment.validateLocation(value)) {
                    return false;
                }
                location = value;
                break;
            case "amount":
                if (!Payment.validateAmount(value)) {
                    return false;
                }
                amount = Double.parseDouble(value);
                break;
            case "tags":
                if (!Payment.validateTags(value)) {
                    return false;
                }
                if (value.endsWith(",")) {
                    value = value.substring(0, value.length() - 2);
                }
                tags = value.isEmpty() ? new String[0] : value.split(",");
                break;
            case "additionalInfo":
                additionalInfo = value;
                break;
        }
        return true;
    }

    /**
     * build payment from user input while validating inputs
     */
    public static String inputBuilder(Scanner scan, File file) {
        String input = "";
        for (int i = 0; i < QUESTIONAIRRE.length; i++) {
            String response = null;
            while (response == null) {
                try {
                    System.out.print(QUESTIONAIRRE[i][1] + ": ");
                    String temp = scan.nextLine().trim();

                    // check for banned symbols
                    if (temp.contains("\\\\:://") || temp.contains("$$_$$")) {
                        System.out.println(Global.PAYMENT_FILE_CONTAINS_BANNED_SYMBOLS);
                        continue;
                    }

                    // validate based on field type
                    boolean valid = false;
                    switch (QUESTIONAIRRE[i][0]) {
                        case "name":
                            valid = Payment.validateName(temp);
                            break;
                        case "location":
                            valid = Payment.validateLocation(temp);
                            break;
                        case "amount":
                            valid = Payment.validateAmount(temp);
                            if (!valid)
                                System.out.println(Global.PAYMENT_FILE_PARSE_AMOUNT_ERROR);
                            break;
                        case "tags":
                            valid = Payment.validateTags(temp);
                            if (valid) {
                                if (temp.endsWith(",")) {
                                    temp = temp.substring(0, temp.length() - 2);
                                }
                            }
                            break;
                        case "additionalInfo":
                            valid = true;
                            break;
                    }

                    if (valid) {
                        response = temp;
                    }
                } catch (Exception e) {
                    System.out.println("error could not proccess input: " + e.getMessage());
                }
            }
            input += "$$_$$" + QUESTIONAIRRE[i][0] + "\\\\:://" + response;
        }
        return input;
    }

    /**
     * parses OneTimePayment object from file string
     */
    public static OneTimePayment parseFromFile(String line) {
        try {
            // split by $$_$$
            String[] segments = line.split("\\$\\$_\\$\\$");

            long date = Long.parseLong(segments[0]);

            // parse remaining field-value pairs
            String name = "";
            String location = "";
            double amount = 0.0;
            String[] tags = new String[0];
            String additionalInfo = "";

            for (int i = 1; i < segments.length; i++) {
                String[] fieldValue = segments[i].split("\\\\\\\\:://"); // field:value split by \\:://
                if (fieldValue.length == 2) {
                    String field = fieldValue[0];
                    String value = fieldValue[1];
                    switch (field) {
                        case "name":
                            name = value;
                            break;
                        case "location":
                            location = value;
                            break;
                        case "amount":
                            amount = Double.parseDouble(value);
                            break;
                        case "tags":
                            tags = value.isEmpty() ? new String[0] : value.split(",");
                            break;
                        case "additionalInfo":
                            additionalInfo = value;
                            break;
                    }
                }
            }

            return new OneTimePayment(name, date, location, amount, tags, additionalInfo);
        } catch (Exception e) {
            System.out.println("Error parsing OneTimePayment: " + e.getMessage());
            return null;
        }
    }
}
