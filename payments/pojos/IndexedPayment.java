package payments.pojos;

import payments.FileActions;

public class IndexedPayment {

    private int index;
    private FileActions line;

    public IndexedPayment(int index, FileActions line) {
        this.index = index;
        this.line = line;
    }

    public int getIndex() {
        return index;
    }

    public void setIndex(int index) {
        this.index = index;
    }

    public FileActions getLine() {
        return line;
    }

    public void setLine(FileActions line) {
        this.line = line;
    }

}
