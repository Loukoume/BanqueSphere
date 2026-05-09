package com.giteck.banksphere.document.controller;

import com.giteck.banksphere.document.service.DocumentService;
import com.giteck.banksphere.shared.api.ApiResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/documents")
@RequiredArgsConstructor
public class DocumentController {
    private final DocumentService service;

    @PostMapping("/receipts/{ref}")
    ApiResponse<?> receipt(@PathVariable String ref) {
        return ApiResponse.created("Reçu PDF généré", service.receipt(ref));
    }

    @GetMapping("/{no}/download")
    ResponseEntity<Resource> download(@PathVariable String no) {
        var d = service.find(no);
        return ResponseEntity.ok().contentType(MediaType.parseMediaType(d.getMimeType())).header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename="+d.getFileName()).body(service.download(no));
    }
}
