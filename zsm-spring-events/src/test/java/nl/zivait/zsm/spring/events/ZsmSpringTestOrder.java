package nl.zivait.zsm.spring.events;

import nl.zivait.zsm.core.ZsmPlaceSupport;

class ZsmSpringTestOrder implements ZsmPlaceSupport<ZsmSpringTestOrderStatus> {

  private ZsmSpringTestOrderStatus status;

  ZsmSpringTestOrder(ZsmSpringTestOrderStatus status) {
    this.status = status;
  }

  @Override
  public ZsmSpringTestOrderStatus getZsmPlace() {
    return status;
  }

  @Override
  public void setZsmPlace(ZsmSpringTestOrderStatus status) {
    this.status = status;
  }
}
