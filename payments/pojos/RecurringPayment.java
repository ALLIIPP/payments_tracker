package payments.pojos;

import java.io.File;
import java.util.Date;
import java.util.Scanner;
import payments.FileActions;
import payments.Global;

public class RecurringPayment extends Payment implements FileActions {

    public static final String[][] QUESTIONAIRRE = new String[][] { Global.NAME_PROMPT, Global.LOCATION_PROMPT,
            Global.AMOUNT_PROMPT, Global.TAGS_PROMPT, Global.SCHEDULE_PROMPT, Global.ADDITIONAL_INFO_PROMPT };

    private long schedule;

    public RecurringPayment(String name, long date, String location, double amount, String[] tags,
            String additionalInfo, long schedule) {
        super(name, date, location, amount, tags, additionalInfo);
        this.schedule = schedule;
    }

    public long getSchedule() {
        return schedule;
    }

    public void setSchedule(long schedule) {
        this.schedule = schedule;
    }

    /**
     * returns how many times recurring payment occurs within given range
     */
    public int occursInRange(long rangeStart, long rangeEnd) {
        // payment starts after range ends so no occurrences
        if (this.date > rangeEnd) {
            return 0;
        }

        long scheduleInDays = this.schedule / 86_400;

        // find first occurrence on or after rangeStart
        long firstOccurrence;
        if (this.date >= rangeStart) {
            firstOccurrence = this.date;
        } else {
            long daysSinceStart = rangeStart - this.date;
            long occurrencesSinceStart = (daysSinceStart + scheduleInDays - 1) / scheduleInDays;
            firstOccurrence = this.date + (occurrencesSinceStart * scheduleInDays);
        }

        // first occurrence is after range end = no occurrences
        if (firstOccurrence > rangeEnd) {
            return 0;
        }

        // calculate how many occurrences fit in the range
        long daysInRange = rangeEnd - firstOccurrence;
        int occurrences = (int) (daysInRange / scheduleInDays) + 1;

        return occurrences;
    }

    /**
     * return whether or not schedule is valid (>1 day)
     */
    public static boolean validateSchedule(String value) {
        try {
            long schedule = Long.parseLong(value);
            return schedule >= 1;
        } catch (Exception e) {
            return false;
        }

    }

    /**
     * returns string for displaying object to user
     */
    public String toString() {

        Date printableDate = new java.util.Date(date * 86_400 * 1000);

        String result = "DATE: " + printableDate + "\tNAME: " + name + "\tLOCATION " + location + "\tAMOUNT: " + amount
                + "\tTAGS: [";
        for (int i = 0; i < tags.length; i++) {
            if (i < tags.length - 1) {
                result += tags[i] + ",";
            }
        }
        result += "]" + "\tSCHEDULE: every " + schedule / (86_400) + " days" + "\tADDITIONALINFO: " + additionalInfo;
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

        return date + "$$_$$TYPE_RECURRING_PAYMENT" +
                "$$_$$name\\\\:://" + name +
                "$$_$$location\\\\:://" + location +
                "$$_$$amount\\\\:://" + amount +
                "$$_$$tags\\\\:://" + tags +
                "$$_$$schedule\\\\:://" + schedule +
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
        String output = "|(R)" + name;
        for (int i = 0; i < 60 - (name.length() + String.valueOf(amount).length()); i++) {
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
            case "schedule":
                if (!validateSchedule(value)) {
                    return false;
                }
                schedule = Long.parseLong(value) * 86_400;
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
                                    temp = temp.substring(0, temp.length() - 1);
                                }
                            }
                            break;
                        case "additionalInfo":
                            valid = true;
                            break;
                        case "schedule":
                            valid = validateSchedule(temp);
                            if (valid) {
                                temp = String.valueOf(Long.parseLong(temp) * 86_400);
                            }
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
     * parses RecurringPayment object from file string
     */
    public static RecurringPayment parseFromFile(String line) {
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
            long schedule = 0;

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
                        case "schedule":
                            schedule = Long.parseLong(value);
                            break;
                    }
                }
            }

            return new RecurringPayment(name, date, location, amount, tags, additionalInfo, schedule);
        } catch (Exception e) {
            System.out.println("Error parsing Recurring Payment: " + e.getMessage());
            return null;
        }
    }

}