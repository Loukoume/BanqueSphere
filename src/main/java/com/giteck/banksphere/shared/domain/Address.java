package com.giteck.banksphere.shared.domain;

import jakarta.persistence.*;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Embeddable
public class Address {
    @Column(name = "address_street")
    private String street;
    @Column(name = "address_postal_code")
    private String postalCode;
    @Column(name = "address_city")
    private String city;
    @Column(name = "address_state")
    private String state;
    @Column(name = "address_country")
    private String country;
    @Column(name = "address_additional_info")
    private String additionalInfo;
}
