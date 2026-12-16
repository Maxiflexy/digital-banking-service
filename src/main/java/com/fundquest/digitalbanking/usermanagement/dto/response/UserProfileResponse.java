package com.fundquest.digitalbanking.usermanagement.dto.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import java.time.LocalDate;
import java.util.List;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class UserProfileResponse {

  private UserInfo userInfo;
  private Accounts accounts;
  private AddressInfo addressInfo;
  private TierUpgradeInfo tier2Info;
  private TierUpgradeInfo tier3Info;
  private Security security;
  private Notifications notifications;
  private ChangeRequests changeRequests;
  private AccountPurposeInfo accountPurpose;
  private AccountClosureInfo goalVestClosure;
  private AccountClosureInfo questPayClosure;
  private AccountProtectionInfo goalVestProtection;

  @Data
  @Builder
  public static class AccountProtectionInfo {
    private boolean pending;
    private boolean accountProtection;
    private String failureNote;
  }

  @Data
  @Builder
  public static class AccountClosureInfo {
    private boolean pending;

    private String lastStatus;

    private String declineNote;
  }

  @Data
  @Builder
  public static class AccountPurposeInfo {
    private String purpose;

    private String otherDescription;
  }

  @Data
  @Builder
  public static class ChangeRequests {
    private ChangeRequestInfo email;
    private ChangeRequestInfo phone;
    private ChangeRequestInfo address;
  }

  @Data
  @Builder
  public static class ChangeRequestInfo {
    private boolean pending;

    private String lastStatus;

    private String declineNote;
  }

  @Data
  @Builder
  public static class UserInfo {
    private String userId;
    private String firstName;
    private String lastName;
    private String middleName;
    private String email;
    private String phoneNumber;
    private String gender;
    private LocalDate dateOfBirth;
    private String nin;
    private Boolean ninVerified;
    private String bvn;
    private Boolean bvnVerified;
    private Boolean locationConsentGranted;
  }

  /** One slot per account type; a slot is null when the user does not have that account. */
  @Data
  @Builder
  @JsonInclude(JsonInclude.Include.ALWAYS)
  public static class Accounts {
    private String tier;

    private AccountInfo questPay;
    private AccountInfo goalVest;

    @Builder.Default private List<AccountInfo> questPayAccounts = List.of();

    @Builder.Default private List<AccountInfo> goalVestAccounts = List.of();
  }

  @Data
  @Builder
  public static class AccountInfo {
    private String accountId;
    private String accountNumber;
    private String accountName;
    private String accountType;
    private String status;
  }

  @Data
  @Builder
  public static class AddressInfo {
    private String address;
    private String addressStatus;
  }

  @Data
  @Builder
  public static class TierUpgradeInfo {
    private String status;
  }

  @Data
  @Builder
  public static class Security {
    private Boolean biometricsEnabled;
  }

  @Data
  @Builder
  public static class Notifications {
    private Boolean smsAlert;
    private Boolean emailAlert;
  }
}
