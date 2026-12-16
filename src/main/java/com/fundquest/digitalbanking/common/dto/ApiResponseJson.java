package com.fundquest.digitalbanking.common.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fundquest.digitalbanking.util.ClientHelper;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.apache.commons.lang3.StringUtils;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ApiResponseJson<T> {
  private String description;
  private String responseMessage;
  private String errorCode;
  private boolean success;
  private T data;
  private Map<String, Object> metadata;
  private List<ErrorDetail> errors;

  public ApiResponseJson(T data, String description) {
    this.success = true;
    this.description =
        StringUtils.isBlank(description) ? "Operation completed successfully" : description;
    this.responseMessage =
        StringUtils.isBlank(description) ? "Operation completed successfully" : description;
    this.data = data;
    this.errors = new ArrayList<>();
  }

  public ApiResponseJson(String code, String description) {
    this.description = description;
    this.responseMessage = description;
    this.success = false;
    this.errors = List.of(new ErrorDetail(code, description));
  }

  @Override
  public String toString() {
    try {
      return ClientHelper.OBJECT_MAPPER.writeValueAsString(this);
    } catch (Exception e) {
      return "";
    }
  }
}
