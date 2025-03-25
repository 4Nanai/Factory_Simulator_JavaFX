package ece651.FactorySimulator.Events.Core;

import ece651.FactorySimulator.Events.IEventVisitor;
import ece651.FactorySimulator.Events.IVerbosityLimited;

public class UserOrderCompleteEvent extends EventBase implements IVerbosityLimited {
    private final int orderID;
    private final String itemName;
    private final int timestamp;

    public int getOrderID() {
        return orderID;
    }

    public String getItemName() {
        return itemName;
    }

    public int getTimestamp() {
        return timestamp;
    }

    public UserOrderCompleteEvent(int orderID, String itemName, int timestamp) {
        this.orderID = orderID;
        this.itemName = itemName;
        this.timestamp = timestamp;
    }

    @Override
    public int getVerbosity() {
        return 0;
    }

    @Override
    public void accept(IEventVisitor visitor) {
        visitor.visit(this);
    }
}
