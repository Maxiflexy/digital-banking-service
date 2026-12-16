package com.fundquest.digitalbanking.identityverification.dto.response;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class BusinessDocumentVerificationData {

  private String status;

  @JsonProperty("document_type")
  private String documentType;

  @JsonProperty("image_quality")
  private String imageQuality;

  @JsonProperty("issuing_country")
  private String issuingCountry;

  @JsonProperty("business_legal_name")
  private String businessLegalName;

  @JsonProperty("business_street")
  private String businessStreet;

  @JsonProperty("business_city")
  private String businessCity;

  @JsonProperty("business_lga")
  private String businessLga;

  @JsonProperty("business_state")
  private String businessState;

  @JsonProperty("business_country")
  private String businessCountry;

  @JsonProperty("registration_date")
  private String registrationDate;

  @JsonProperty("nature_of_business")
  private List<String> natureOfBusiness;
}
