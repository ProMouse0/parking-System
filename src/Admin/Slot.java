
package Admin;

public class Slot {
    public String id;              // e.g., "A01"
    public String name;            // same as id
    public SlotStatus status;      // AVAILABLE / RESERVED / OCCUPIED
    public String vehicleNumber;   // set when OCCUPIED
    public String reservedBy;      // optional for RESERVED

    public Slot() {}

    public Slot(String id) {
        this.id = id;
        this.name = id;
        this.status = SlotStatus.AVAILABLE;
        this.vehicleNumber = null;
        this.reservedBy = null;
    }
}
