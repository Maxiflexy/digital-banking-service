package com.fundquest.digitalbanking.usermanagement.dto.response;

import java.time.OffsetDateTime;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class LocationCaptureResponse {

  private String locationId;
  private String formattedAddress;
  private OffsetDateTime capturedAt;
}
