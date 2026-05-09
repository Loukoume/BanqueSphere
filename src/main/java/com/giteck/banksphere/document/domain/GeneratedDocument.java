package com.giteck.banksphere.document.domain;

import com.giteck.banksphere.account.domain.BankAccount;
import com.giteck.banksphere.identity.domain.User;
import com.giteck.banksphere.shared.domain.BaseEntity;
import com.giteck.banksphere.transaction.domain.BankTransaction;
import jakarta.persistence.*;
import lombok.*;

import java.time.*;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "generated_documents")
public class GeneratedDocument extends BaseEntity {
    @Column(nullable = false, unique = true)
    private String documentNumber;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private DocumentType documentType;
    @Column(nullable = false)
    private String fileName;
    @Column(nullable = false)
    private String storagePath;
    @Column(nullable = false)
    private String mimeType;
    private String hashSignature;
    @Column(nullable = false)
    private LocalDateTime generatedAt;
    @ManyToOne(fetch = FetchType.LAZY)
    private User generatedBy;
    @ManyToOne(fetch = FetchType.LAZY)
    private User owner;
    @ManyToOne(fetch = FetchType.LAZY)
    private BankAccount account;
    @ManyToOne(fetch = FetchType.LAZY)
    private BankTransaction transaction;
}
