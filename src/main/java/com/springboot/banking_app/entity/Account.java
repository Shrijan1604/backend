package com.springboot.banking_app.entity;

import com.springboot.banking_app.security.converter.AesAttributeConverter;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.envers.Audited;

@Table(name = "accounts")
@Entity
@Audited
@Getter
@Setter
@NoArgsConstructor
public class Account {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "account_holder_name", length = 100, nullable = false)
    private String accountHolderName;

    @Column(nullable = false)
    private Double balance;

    @Column(name = "user_id")
    private Long userId;

    @Convert(converter = AesAttributeConverter.class)
    @Column(name = "account_number_encrypted")
    private String accountNumber;

    @Convert(converter = AesAttributeConverter.class)
    @Column(name = "ssn_encrypted")
    private String ssn;
}
