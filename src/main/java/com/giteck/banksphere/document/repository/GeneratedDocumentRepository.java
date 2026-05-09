package com.giteck.banksphere.document.repository;

import com.giteck.banksphere.document.domain.GeneratedDocument;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.*;

public interface GeneratedDocumentRepository extends JpaRepository<GeneratedDocument, Long> {
    Optional<GeneratedDocument> findByDocumentNumber(String n);
}
