package com.fundquest.digitalbanking.usermanagement.mapper;

import com.fundquest.digitalbanking.models.entity.ContactChangeRequest;
import com.fundquest.digitalbanking.models.entity.RegistrationSession;
import com.fundquest.digitalbanking.models.entity.UserTier3Identity;
import com.fundquest.digitalbanking.models.enumeration.AddressStatus;
import com.fundquest.digitalbanking.models.enumeration.ContactChangeStatus;
import com.fundquest.digitalbanking.models.enumeration.ContactChangeType;
import com.fundquest.digitalbanking.repository.projection.UserAddressProjection;
import com.fundquest.digitalbanking.repository.projection.UserProfileProjection;
import com.fundquest.digitalbanking.usermanagement.dto.ProfileAccount;
import com.fundquest.digitalbanking.usermanagement.dto.ProfileAccounts;
import com.fundquest.digitalbanking.usermanagement.dto.response.UserProfileResponse;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class UserMapper {

  private static final String NOT_ONBOARDED_TIER = "TIER_0";

  public UserProfileResponse toUserProfileResponse(
      UserProfileProjection user,
      ProfileAccounts profileAccounts,
      UserAddressProjection userAddress,
      boolean biometricsEnabled,
      UserTier3Identity tier3Identity,
      Map<ContactChangeType, ContactChangeRequest> latestChangeRequests,
      RegistrationSession onboardingSession,
      UserProfileResponse.AccountClosureInfo goalVestClosure,
      UserProfileResponse.AccountClosureInfo questPayClosure,
      UserProfileResponse.AccountProtectionInfo goalVestProtection) {

    ProfileAccount questPayAccount = profileAccounts.questPay();
    ProfileAccount goalVestAccount = profileAccounts.goalVest();

    return UserProfileResponse.builder()
        .userInfo(buildUserInfo(user))
        .accounts(
            UserProfileResponse.Accounts.builder()
                .tier(resolveTier(questPayAccount, goalVestAccount))
                .questPay(buildAccountInfo(questPayAccount))
                .goalVest(buildAccountInfo(goalVestAccount))
                .questPayAccounts(buildAccountInfos(profileAccounts.questPayAccounts()))
                .goalVestAccounts(buildAccountInfos(profileAccounts.goalVestAccounts()))
                .build())
        .addressInfo(buildAddressInfo(userAddress))
        .tier2Info(
            buildTierUpgradeInfo(userAddress != null ? userAddress.getAddressStatus() : null))
        .tier3Info(
            buildTierUpgradeInfo(
                tier3Identity != null ? tier3Identity.getTier3UpgradeStatus() : null))
        .security(buildSecurity(biometricsEnabled))
        .notifications(buildNotifications(user))
        .changeRequests(buildChangeRequests(latestChangeRequests))
        .accountPurpose(buildAccountPurpose(onboardingSession))
        .goalVestClosure(goalVestClosure)
        .questPayClosure(questPayClosure)
        .goalVestProtection(goalVestProtection)
        .build();
  }

  private UserProfileResponse.UserInfo buildUserInfo(UserProfileProjection user) {
    if (user == null) {
      return null;
    }

    return UserProfileResponse.UserInfo.builder()
        .userId(user.getId())
        .firstName(user.getFirstName())
        .lastName(user.getLastName())
        .middleName(user.getMiddleName())
        .email(user.getEmail())
        .phoneNumber(user.getPhoneNumber())
        .gender(user.getGender() != null ? user.getGender().name() : null)
        .dateOfBirth(user.getDateOfBirth())
        .nin(user.getNin())
        .ninVerified(user.getNinVerified())
        .bvn(user.getBvn())
        .bvnVerified(user.getBvnVerified())
        .locationConsentGranted(user.getLocationConsentGranted())
        .build();
  }

  private String resolveTier(ProfileAccount questPayAccount, ProfileAccount goalVestAccount) {
    ProfileAccount source = questPayAccount != null ? questPayAccount : goalVestAccount;
    if (source == null) {
      // No account yet: the user has not been onboarded to core banking.
      return NOT_ONBOARDED_TIER;
    }
    return source.tier() != null ? source.tier().name() : null;
  }

  private UserProfileResponse.AccountInfo buildAccountInfo(ProfileAccount account) {
    if (account == null) {
      return null;
    }

    return UserProfileResponse.AccountInfo.builder()
        .accountId(account.accountId())
        .accountNumber(account.accountNumber())
        .accountName(account.accountName())
        .accountType(account.accountType() != null ? account.accountType().name() : null)
        .status(account.status() != null ? account.status().name() : null)
        .build();
  }

  private List<UserProfileResponse.AccountInfo> buildAccountInfos(List<ProfileAccount> accounts) {
    return accounts.stream().map(this::buildAccountInfo).toList();
  }

  private UserProfileResponse.AddressInfo buildAddressInfo(UserAddressProjection userAddress) {
    if (userAddress == null) {
      return null;
    }

    return UserProfileResponse.AddressInfo.builder()
        .address(userAddress.getAddress())
        .addressStatus(
            userAddress.getAddressStatus() != null ? userAddress.getAddressStatus().name() : null)
        .build();
  }

  private UserProfileResponse.TierUpgradeInfo buildTierUpgradeInfo(AddressStatus status) {
    if (status == null) {
      return null;
    }
    return UserProfileResponse.TierUpgradeInfo.builder().status(status.name()).build();
  }

  private UserProfileResponse.Security buildSecurity(boolean biometricsEnabled) {
    return UserProfileResponse.Security.builder().biometricsEnabled(biometricsEnabled).build();
  }

  private UserProfileResponse.AccountPurposeInfo buildAccountPurpose(RegistrationSession session) {
    if (session == null || session.getAccountPurpose() == null) {
      return null;
    }
    return UserProfileResponse.AccountPurposeInfo.builder()
        .purpose(session.getAccountPurpose().name())
        .otherDescription(session.getAccountPurposeOther())
        .build();
  }

  private UserProfileResponse.ChangeRequests buildChangeRequests(
      Map<ContactChangeType, ContactChangeRequest> latest) {
    return UserProfileResponse.ChangeRequests.builder()
        .email(buildChangeRequestInfo(latest.get(ContactChangeType.EMAIL)))
        .phone(buildChangeRequestInfo(latest.get(ContactChangeType.PHONE)))
        .address(buildChangeRequestInfo(latest.get(ContactChangeType.ADDRESS)))
        .build();
  }

  private UserProfileResponse.ChangeRequestInfo buildChangeRequestInfo(
      ContactChangeRequest request) {
    if (request == null) {
      return UserProfileResponse.ChangeRequestInfo.builder().pending(false).build();
    }
    ContactChangeStatus status = request.getStatus();
    return UserProfileResponse.ChangeRequestInfo.builder()
        .pending(status == ContactChangeStatus.PENDING)
        .lastStatus(status.name())
        .declineNote(status == ContactChangeStatus.DECLINED ? request.getDeclineNote() : null)
        .build();
  }

  private UserProfileResponse.Notifications buildNotifications(UserProfileProjection user) {
    return UserProfileResponse.Notifications.builder()
        .smsAlert(Boolean.TRUE.equals(user.getSmsAlert()))
        .emailAlert(Boolean.TRUE.equals(user.getEmailAlert()))
        .build();
  }
}
