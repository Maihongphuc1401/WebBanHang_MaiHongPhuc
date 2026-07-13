package com.maihongphuc.example_05.service;

import java.util.List;
import com.maihongphuc.example_05.entity.Address;
import com.maihongphuc.example_05.payloads.AddressDTO;

public interface AddressService {

    AddressDTO createAddress(AddressDTO addressDTO);

    List<AddressDTO> getAllAddresses();

    AddressDTO getAddressById(Long addressId);

    AddressDTO updateAddress(Long addressId, Address address);

    String deleteAddress(Long addressId);
    
}
