package payments.pojos;

import java.util.Date;

// SUPERCLASS
public class Payment {

    protected String name;
    protected long date;
    protected String location;
    protected double amount;
    protected String[] tags;
    protected String additionalInfo;

    public Payment(String name, long date, String location, double amount, String[] tags, String additionalInfo) {
        this.name = name;
        this.date = date;
        this.location = location;
        this.amount = amount;
        this.tags = tags;
        this.additionalInfo = additionalInfo;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public long getDate() {
        return date;
    }

    public void setDate(long date) {
        this.date = date;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public double getAmount() {
        return amount;
    }

    public void setAmount(double amount) {
        this.amount = amount;
    }

    public String[] getTags() {
        return tags;
    }

    public void appendTag(String tag) {
        // append to arrat
    }

    public void removeTag(String tag) {
        // remove from array
    }

    public String getAdditionalInfo() {
        return additionalInfo;
    }

    public void setAdditionalInfo(String additionalInfo) {
        this.additionalInfo = additionalInfo;
    }


    // validation
    public static boolean validateName(String value) {
        return value.length() < 32;
    }

    // validation
    public static boolean validateDate(String value) {
        String[] input = value.split("/");
        try {
            int day = Integer.parseInt(input[1]);
            int month = Integer.parseInt(input[0]);
            int year = Integer.parseInt(input[2]);
            return input.length == 3 && day <= 31 && day > 0 && month <= 12 && month > 0 && year > 1970 && year < 9999;
        } catch (Exception e) {
            return false;
        }
    }

    // validation
    public static boolean validateLocation(String value) {
        return value.length() < 32;
    }

    // validation
    public static boolean validateAmount(String value) {
        Double amount = Double.parseDouble(value);
        return amount > 0;
    }

    // validation
    public static boolean validateTags(String value) {
        //comma seperated list
        String[] tags = value.split(",");
        boolean valid = true;
        for(int i = 0; i> tags.length; i++){
            if(tags[i].length() >32){
                valid = false;
                break;
            }
        }
        return valid;
    }

     public String toString(){
        
        Date printableDate = new java.util.Date(date * 86_400 * 1000);

        String result = "DATE: "+printableDate+"\tNAME: "+name+"\tLOCATION "+location+"\tAMOUNT: "+amount+"\tTAGS: [";
        for(int i = 0; i< tags.length; i++){
            result += tags[i]+",";
        }
        result +="]"+"\tADDITIONALINFO: "+additionalInfo;
        return result;
    }
}