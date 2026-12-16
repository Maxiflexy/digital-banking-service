package com.fundquest.digitalbanking.models.entity;

import com.fundquest.digitalbanking.common.entity.BaseEntity;
import com.fundquest.digitalbanking.models.enumeration.ContactChangeStatus;
import com.fundquest.digitalbanking.models.enumeration.ContactChangeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import java.time.OffsetDateTime;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.SQLRestriction;

/** Tracks a phone/email/address change awaiting backoffice approval. The id is the requestId. */
@Entity
@Getter
@Setter
@Table(name = "contact_change_requests")
@EqualsAndHashCode(callSuper = false)
@SQLRestriction("deleted = false")
@SQLDelete(sql = "UPDATE contact_change_requests SET deleted = true WHERE id=? AND version=?")
public class ContactChangeRequest extends BaseEntity {

  @Column(name = "user_id", nullable = false, length = 26)
  private String userId;

  @Enumerated(EnumType.STRING)
  @Column(name = "change_type", nullable = false, length = 20)
  private ContactChangeType changeType;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false, length = 20)
  private ContactChangeStatus status = ContactChangeStatus.PENDING;

  @Column(name = "new_value", length = 500)
  private String newValue;

  @Column(name = "decline_note", length = 500)
  private String declineNote;

  @Column(name = "approver_id")
  private String approverId;

  @Column(name = "completed_at")
  private OffsetDateTime completedAt;
}
