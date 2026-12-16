package com.fundquest.digitalbanking.provider.vas;

import com.fundquest.digitalbanking.provider.vas.model.VasProvider;
import com.fundquest.digitalbanking.provider.vas.model.request.BillersRequest;
import com.fundquest.digitalbanking.provider.vas.model.request.CustomerLookupRequest;
import com.fundquest.digitalbanking.provider.vas.model.request.PackagesRequest;
import com.fundquest.digitalbanking.provider.vas.model.request.TransactionEnquiryRequest;
import com.fundquest.digitalbanking.provider.vas.model.request.VendValueRequest;
import com.fundquest.digitalbanking.provider.vas.model.response.BillerGroupsResponse;
import com.fundquest.digitalbanking.provider.vas.model.response.BillersResponse;
import com.fundquest.digitalbanking.provider.vas.model.response.CustomerLookupResponse;
import com.fundquest.digitalbanking.provider.vas.model.response.PackagesResponse;
import com.fundquest.digitalbanking.provider.vas.model.response.TransactionEnquiryResponse;
import com.fundquest.digitalbanking.provider.vas.model.response.VendValueResponse;

public interface VasEngine {

  BillerGroupsResponse getBillerGroups();

  BillersResponse getBillersByGroup(BillersRequest request);

  PackagesResponse getPackagesByBiller(PackagesRequest request);

  CustomerLookupResponse lookupCustomer(CustomerLookupRequest request);

  VendValueResponse vendValue(VendValueRequest request);

  TransactionEnquiryResponse requeryTransaction(TransactionEnquiryRequest request);

  VasProvider getProvider();
}
