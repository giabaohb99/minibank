package vn.io.baohuynh.minibank.customer.api.dto;

import vn.io.baohuynh.minibank.shared.validation.NationalId;

/** Tra khách theo CCCD. Đi trong body của POST, không đặt trên URL. */
public record LookupCustomerRequest(@NationalId String nationalId) {
}
