import java.util.Scanner;
import java.io.File;
import java.io.IOException;
import payments.Global;

public class Main{
    /**
     * 
     * SUPERCLASS + SUBCLASS
     * Payments is a super class: (file: [./payments/pojos/Payments.java])
     *      - OneTimePayment is subclass of Payment (file: [./payments/pojos/OneTimePayment.java])
     *      - RecurringPayment is subclass of Payment (file: [./payments/pojos/RecurringPayments.java])
     * 
     * INTERFACE
     * FileActions.java is an Interface: (file: [./payments/FileActions.java])
     *      - OneTimePayment implements FileActions (file: [./payments/pojos/OneTimePayment.java])
     *      - RecurringPayment implements FileActions (file: [./payments/pojos/RecurringPayment.java])
     *      - the interface has 4 abstract methods
     *          - (1) public void prettyPrintWithIndex();
                - (2) public boolean editPaymentByCMDInput(int index, String value);
                - (3) public String stringify();
                - (4) public String prettyPrintSimple();
     * 
     * OVERRIDING
     * OneTimePayment overrides superclass Payments toString Method (file: [./payments/pojos/OneTimePayment.java] // lines: [22-31])
     * RecurringPayment overloads superclass Payments toString Method (file: [./payments/pojos/RecurringPayment.java] // lines: [79-92])
     * 
     * STATIC METHOD
     * Payment.java has several static methods (file:[./payments/pojos/Payment.java] // lines:[78-118])
     * 
     * POLYMORPHISM
     * in InputHandler.java (lines 166-184) the array IndexedPayment[] payments = new IndexedPayment[0]; is used to collect both 
     * OneTimePayment Objects and RecurringPayment Objects (both implement the FIleActions interface) 
     * 
     * OVERLOADING
     * the following functions in the PaymentFile class (./PaymentFile.java) are overloaded
     *      1.) public static String[][] fetchPayments(String day, File file) {} (lines: [176])
     *             - this function returns the payments in payments.txt that match a specific date
     *      2.)  public static String[][] fetchPayments(String start, String end, File file) {} (lines: [201])
     *              - this function returns the payments in payments.txt that are within a given date range
     * 
     * AGGREGATION
     * - the class IndexedPayment() (./payments/pojos/IndexedPayments.java) accepts an integer (representing a payments position in payments.txt) and
     * an object that implements FileActions
     * - this class is used to attach a payment to its index in the payments.txt file
     * 
     * 
     * 
     *
     * How to run
     * 
     *  1. compile
     *  2. run 
     *  3. follow instruction on screen 
     *  4. can type "exit" anywhere to go back up one level
     * 
     * 
     * Notes 
     * 
     * projects.txt is pre-populated with sample data, so you can run print, delete, update, functions on data from 11/1/2025 to 12/31/2025
     * 
     */

    public static void main(String args []){
        Scanner scan = new Scanner(System.in);

        File paymentsFile = new File("payments.txt");
        if(!paymentsFile.exists()){
            try{
                paymentsFile.createNewFile();
            }catch(IOException exception){
                System.out.println("could not create payments.txt file");
            }
        }

        while(true){
            System.out.println(Global.INTRODUCTION);
            for(int i = 0; i< Global.INTRODUCTION_OPTIONS.length; i++){
                System.out.println(Global.INTRODUCTION_OPTIONS[i]);
            }
            System.out.print(">> ");
            String input = scan.nextLine();
            switch(input){
                case "1":{
                    InputHandler.handleCreatePayment(scan, paymentsFile);
                    break;
                }
                case "2":{
                    InputHandler.handleUpdatePayment(scan, paymentsFile);
                    break;
                }
                case "3":{
                    InputHandler.handleDeletePayment(scan, paymentsFile);
                    break;
                }
                case "4":{
                    InputHandler.handlePrintPayment(scan, paymentsFile);
                    break;
                }
                case "exit":{
                    return;
                }
                default:
                    System.out.println("command \""+input+"\" not recognized");
            }
        }
    }
}

//javac *.java payments\*.java payments\pojos\*.java