package payments;

public class Global {

    // Intro
    public static final String INTRODUCTION = "What would you like to do?";
    public static final String[] INTRODUCTION_OPTIONS = new String[] { "\t(1) create new payment",
            "\t(2) update a payment", "\t(3) delete a payment", "\t(4) print payments" };

    // PaymentFile
    public static final String PAYMENT_FILE_CONTAINS_BANNED_SYMBOLS = "input contains banned symbols (\\\\::// or $$_$$)";
    public static final String PAYMENT_FILE_PARSE_AMOUNT_ERROR = "amount should be a number";
    public static final String PAYMENT_FLIE_INVALID_DATE_INPUT = "invalid date format";

    // PAYMENT
    public static final String[] NAME_PROMPT = new String[] { "name", "What did you spend money on?" };
    public static final String[] DATE_PROMPT = new String[] { "date",
            "When did you make this purchase? (ex. 01/31/2025)" };
    public static final String[] LOCATION_PROMPT = new String[] { "location",
            "Where did you make this purchase" };
    public static final String[] AMOUNT_PROMPT = new String[] { "amount", "How much did you spend?" };
    public static final String[] TAGS_PROMPT = new String[] { "tags", "What tags are associated with purchase?" };
    public static final String[] ADDITIONAL_INFO_PROMPT = new String[] { "additionalInfo",
            "Add any additional information to add?" };
    // RECURRING
    public static final String[] SCHEDULE_PROMPT = new String[] { "schedule", "How often are these payments made? (in days)" };
    // GIFT
    public static final String[] GIFT_PROMPT = new String[] { "gift", "Who was this payment gifted to?" };

    // CREATE PAYMENT
    public static final String HANDLE_CREATE_PAYMENT = "What type of Payment was it";
    public static final String HANDLE_CREATE_PAYMENT_OPTIONS =  "\t(1) One-Time Payment\n\t(2) Recurring Payment";
    public static final String HANDLE_CREATE_PAYMENT_CANCELLED = "create payment cancelled";
    public static final String HANDLE_CREATE_PAYMENT_SUCCESS = "successfully created payment";

    // UPDATE PAYMENT
    public static final String HANDLE_UPDATE_PAYMENT = "What is the date of the payment you want to update?(ex. 01/31/2025)";
    public static final String HANDLE_UPDATE_PAYMENT_NO_PAYMENTS = "no payments to update";
    public static final String HANDLE_UPDATE_PAYMENT_INDEX_OF_PAYMENT_TO_UPDATE = "select index of payment to update: ";
    public static final String HANDLE_UPDATE_PAYMENT_INDEX_OF_PROPERTY_TO_UPDATE = "select index of property to update: \n\t(exit) to exit";
    public static final String HANDLE_UPDATE_PAYMENT_NEW_VALUE = "input new value: ";

    // DELETE PAYMENT
    public static final String HANDLE_DELETE_PAYMENT = "What is the date of the payment you want to delete?(ex. 01/31/2025)";
    public static final String HANDLE_DELETE_PAYMENT_NO_PAYMENTS = "no payments to delete";
    public static final String HANDLE_DELETE_PAYMENT_INDEX_OF_PAYMENT_TO_UPDATE = "select index of payment to delete: ";
    public static final String HANDLE_DELETE_PAYMENT_INVALID_INDEX = "select a valid index to delete ";

    // PRINT PAYMENT
    public static final String HANDLE_PRINT_PAYMENT = "what payments would you like to see";
    public static final String HANDLE_PRINT_PAYMENT_OPTIONS = "\t(1) DAY\n\t(2) RANGE";
    public static final String HANDLE_PRINT_INPUT_DAY = "input day to print (ex. 01/31/2025): ";
    public static final String HANDLE_PRINT_INPUT_RANGE_START = "input beginning of range (ex. 01/31/2025): ";
    public static final String HANDLE_PRINT_INPUT_RANGE_END = "input end of range (ex. 01/31/2025): ";

    public static enum paymentType {
        TYPE_ONE_TIME_PAYMENT,
        TYPE_RECURRING_PAYMENT
    }
}