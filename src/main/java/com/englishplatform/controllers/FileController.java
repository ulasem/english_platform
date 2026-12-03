package com.englishplatform.controllers;

import com.englishplatform.service.FileStorageService;
import org.springframework.core.io.Resource;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;

@RestController
@RequestMapping("/files")
public class FileController {
    private final FileStorageService storage;

    public FileController(FileStorageService storage) {
        this.storage = storage;
    }

    /** POST /files (multipart, field "file") -> {"fileUrl": "/files/xxxx.pdf", ...} */
    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    public Map<String, Object> upload(@RequestParam("file") MultipartFile file) {
        String storedName = storage.savePdf(file);
        return Map.of(
                "fileUrl", FileStorageService.URL_PREFIX + storedName,
                "fileName", file.getOriginalFilename() == null ? storedName : file.getOriginalFilename(),
                "size", file.getSize());
    }

    /** GET /files/{name} shows the PDF in the browser, GET /files/{name}?download=true downloads it. */
    @GetMapping("/{name:.+}")
    public ResponseEntity<Resource> get(@PathVariable String name,
                                        @RequestParam(defaultValue = "false") boolean download) {
        Resource resource = storage.load(name);
        ContentDisposition disposition = (download ? ContentDisposition.attachment() : ContentDisposition.inline())
                .filename(name)
                .build();
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION, disposition.toString())
                .header("X-Content-Type-Options", "nosniff")
                .body(resource);
    }
}
