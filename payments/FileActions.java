package payments;

public interface FileActions{
    public void prettyPrintWithIndex();
    public boolean editPaymentByCMDInput(int index, String value);
    public String stringify();
    public String prettyPrintSimple();
}