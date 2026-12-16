package com.fundquest.digitalbanking.account.service;

import static com.fundquest.digitalbanking.common.constant.AppConstants.USER_ACCOUNTS_CACHE;
import static com.fundquest.digitalbanking.common.constant.ErrorConstants.*;

import com.fundquest.digitalbanking.exception.DigitalBankingException;
import com.fundquest.digitalbanking.gateway.RetailAccountServiceGateway;
import com.fundquest.digitalbanking.usermanagement.dto.ProfileAccounts;
import com.fundquest.digitalbanking.usermanagement.service.UserProfileAccountResolver;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class AccountServiceLookup {

  private final RetailAccountServiceGateway gateway;
  private final UserProfileAccountResolver accountMapper;

  @Cacheable(
      cacheNames = USER_ACCOUNTS_CACHE,
      key = "#cbaCustomerCode",
      unless = "#result.hasNone()")
  public ProfileAccounts get(String cbaCustomerCode) {
    return fetch(cbaCustomerCode);
  }

  @CachePut(
      cacheNames = USER_ACCOUNTS_CACHE,
      key = "#cbaCustomerCode",
      unless = "#result.hasNone()")
  public ProfileAccounts refresh(String cbaCustomerCode) {
    return fetch(cbaCustomerCode);
  }

  @CacheEvict(cacheNames = USER_ACCOUNTS_CACHE, key = "#cbaCustomerCode")
  public void evict(String cbaCustomerCode) {}

  private ProfileAccounts fetch(String cbaCustomerCode) {
    try {
      return accountMapper.resolve(gateway.getAccountsByCbaCustomerCode(cbaCustomerCode));
    } catch (DigitalBankingException e) {
      throw e;
    } catch (RuntimeException e) {
      throw new DigitalBankingException(
          MSG_PROFILE_ACCOUNTS_UNAVAILABLE, ACCOUNT_PROFILE_SOURCE_FAILURE, e);
    }
  }
}
