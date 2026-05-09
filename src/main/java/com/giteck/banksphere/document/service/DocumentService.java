package com.giteck.banksphere.document.service;

import com.giteck.banksphere.config.BusinessProperties;
import com.giteck.banksphere.document.domain.*;
import com.giteck.banksphere.document.repository.GeneratedDocumentRepository;
import com.giteck.banksphere.identity.repository.UserRepository;
import com.giteck.banksphere.shared.exception.ResourceNotFoundException;
import com.giteck.banksphere.shared.security.SecurityUtils;
import com.giteck.banksphere.shared.util.ReferenceGenerator;
import com.giteck.banksphere.transaction.domain.BankTransaction;
import com.giteck.banksphere.transaction.repository.BankTransactionRepository;
import com.lowagie.text.*;
import com.lowagie.text.pdf.PdfWriter;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.*;
import java.nio.file.*;
import java.security.*;
import java.time.*;
import java.util.HexFormat;

@Service
@RequiredArgsConstructor
public class DocumentService {
    private final GeneratedDocumentRepository docs;
    private final BankTransactionRepository txs;
    private final UserRepository users;
    private final BusinessProperties props;

    @Transactional
    public GeneratedDocument receipt(String ref) {
        BankTransaction tx = txs.findByReference(ref).orElseThrow(() -> new ResourceNotFoundException("Transaction introuvable"));
        try {
            Path dir = Path.of(props.documentStoragePath() == null ? "./target/generated-documents" : props.documentStoragePath());
            Files.createDirectories(dir);
            String no = ReferenceGenerator.docNo();
            String file = no + "-recu.pdf";
            byte[] data = pdf(tx, no);
            Path path = dir.resolve(file);
            Files.write(path, data);
            GeneratedDocument d = new GeneratedDocument();
            d.setDocumentNumber(no);
            d.setDocumentType(DocumentType.TRANSFER_RECEIPT);
            d.setFileName(file);
            d.setStoragePath(path.toAbsolutePath().toString());
            d.setMimeType("application/pdf");
            d.setHashSignature(HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(data)));
            d.setGeneratedAt(LocalDateTime.now());
            d.setTransaction(tx);
            d.setAccount(tx.getSourceAccount());
            users.findByEmail(SecurityUtils.currentUsername()).ifPresent(u -> {
                d.setGeneratedBy(u);
                d.setOwner(u);
            });
            return docs.save(d);
        } catch (Exception e) {
            throw new IllegalStateException("Impossible de générer le PDF", e);
        }
    }

    @Transactional(readOnly = true)
    public GeneratedDocument find(String no) {
        return docs.findByDocumentNumber(no).orElseThrow(() -> new ResourceNotFoundException("Document introuvable"));
    }

    public Resource download(String no) {
        return new FileSystemResource(Path.of(find(no).getStoragePath()));
    }

    private byte[] pdf(BankTransaction tx, String no) throws Exception {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        Document doc = new Document();
        PdfWriter.getInstance(doc, out);
        doc.open();
        doc.add(new Paragraph("BankSphere - Reçu de transaction"));
        doc.add(new Paragraph("Document : " + no));
        doc.add(new Paragraph("Référence : " + tx.getReference()));
        doc.add(new Paragraph("Montant : " + tx.getAmount() + " " + tx.getCurrency()));
        doc.add(new Paragraph("Frais : " + tx.getFeeAmount()));
        doc.add(new Paragraph("Statut : " + tx.getStatus()));
        doc.add(new Paragraph("Date : " + tx.getExecutedAt()));
        doc.close();
        return out.toByteArray();
    }
}
