package com.fundquest.digitalbanking.usermanagement.mapper;

import com.fundquest.digitalbanking.identityverification.dto.response.InternalDocumentUploadResponse;
import com.fundquest.digitalbanking.models.entity.UserAddress;
import com.fundquest.digitalbanking.models.enumeration.AddressDocumentType;
import com.fundquest.digitalbanking.models.enumeration.AddressStatus;
import com.fundquest.digitalbanking.usermanagement.dto.request.AddressSubmissionRequest;
import com.fundquest.digitalbanking.usermanagement.dto.response.*;
import org.springframework.stereotype.Component;

@Component
public class TierUpgradeMapper {

  public TierUpgradeStatusResponse toStatusResponse(
      boolean bvnVerified, boolean ninVerified, UserAddress userAddress) {

    TierUpgradeStatusResponse.TierUpgradeStatusResponseBuilder builder =
        TierUpgradeStatusResponse.builder()
            .isBvnVerified(bvnVerified)
            .isNinVerified(ninVerified)
            .updateAddress(bvnVerified && ninVerified);

    if (userAddress != null) {
      builder
          .addressStatus(userAddress.getAddressStatus())
          .state(userAddress.getState())
          .lga(userAddress.getLga())
          .address(userAddress.getAddress())
          .landmark(userAddress.getLandmark());
    }

    return builder.build();
  }

  public UserAddress toNewUserAddress(String userId, AddressSubmissionRequest request) {
    UserAddress userAddress = new UserAddress();
    userAddress.setUserId(userId);
    userAddress.setState(request.getState());
    userAddress.setLga(request.getLga());
    userAddress.setAddress(request.getAddress());
    userAddress.setLandmark(request.getLandmark());
    userAddress.setAddressVerified(false);
    userAddress.setAddressStatus(AddressStatus.SUBMITTED);
    return userAddress;
  }

  public AddressSubmissionResponse toAddressSubmissionResponse(UserAddress userAddress) {
    return AddressSubmissionResponse.builder()
        .addressId(userAddress.getId())
        .state(userAddress.getState())
        .lga(userAddress.getLga())
        .address(userAddress.getAddress())
        .landmark(userAddress.getLandmark())
        .addressStatus(userAddress.getAddressStatus())
        .build();
  }

  public AddressDocumentUploadResponse toDocumentUploadResponse(
      InternalDocumentUploadResponse.UploadData uploadData, AddressDocumentType documentType) {
    return AddressDocumentUploadResponse.builder()
        .fileName(uploadData.getFileName())
        .fileUrl(uploadData.getFileUrl())
        .contentType(uploadData.getContentType())
        .fileSizeBytes(uploadData.getFileSizeBytes())
        .documentType(documentType)
        .message("Document uploaded successfully. Pending verification.")
        .build();
  }
}
