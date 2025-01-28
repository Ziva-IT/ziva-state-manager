package nl.zivait.zsm.core;

public class ZsmTestOrder implements ZsmPlaceSupport<ZsmTestOrderStatus> {
    private ZsmTestOrderStatus status;

    public ZsmTestOrderStatus getStatus() {
            return status;
    }

    public void setStatus(ZsmTestOrderStatus status) {
        this.status = status;
    }

    @Override
    public ZsmTestOrderStatus getZsmPlace() {
        return getStatus();
    }

    @Override
    public void setZsmPlace(ZsmTestOrderStatus newState) {
        status = newState;
    }
}
