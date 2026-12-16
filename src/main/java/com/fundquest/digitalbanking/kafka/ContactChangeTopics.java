package com.fundquest.digitalbanking.kafka;

public final class ContactChangeTopics {
  public static final String PHONE_CHANGE_REQUESTED = "fundquest.customer.phone.change.requested";
  public static final String EMAIL_CHANGE_REQUESTED = "fundquest.customer.email.change.requested";

  public static final String ADDRESS_CHANGE_REQUESTED =
      "fundquest.customer.address.change.requested";

  public static final String CONTACT_CHANGE_COMPLETED =
      "fundquest.customer.contact.change.completed";

  private ContactChangeTopics() {}
}
