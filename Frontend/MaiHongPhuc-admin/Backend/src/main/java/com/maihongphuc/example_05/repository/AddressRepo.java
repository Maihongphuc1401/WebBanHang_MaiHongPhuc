package com.maihongphuc.example_05.repository;


import org.springframework.data.jpa.repository.JpaRepository;
import com.maihongphuc.example_05.entity.Address;

public interface AddressRepo extends JpaRepository<Address, Long> {
    Address findByStreetAndCityAndStateAndCountryAndBuildingName(
            String street, String city, String state, String country, String buildingName);

    Address findByCountryAndStateAndCityAndPincodeAndStreetAndBuildingName(String country, String state, String city,
            String pincode, String street, String buildingName);
}
