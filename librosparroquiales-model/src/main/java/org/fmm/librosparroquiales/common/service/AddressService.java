package org.fmm.librosparroquiales.common.service;

import org.fmm.librosparroquiales.common.model.Address;

import java.util.List;

public interface AddressService {
    List<Address> findAddressByCriteria(String rawCriteria);
    Address save(Address address);
}
