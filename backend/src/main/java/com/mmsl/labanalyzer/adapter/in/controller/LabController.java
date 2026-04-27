package com.mmsl.labanalyzer.adapter.in.controller;

import com.mmsl.labanalyzer.service.LabService;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;

@RestController
@RequestMapping("/api/lab")
public class LabController {

    private final LabService labService;

    public LabController(LabService labService) {
        this.labService = labService;
    }

    @PostMapping("/upload")
    public ResponseEntity<List<ExamResultResponse>> upload(@RequestParam MultipartFile file) {
        try {
            String content = extractText(file);
            List<ExamResultResponse> response = labService.analyze(content).stream()
                    .map(e -> new ExamResultResponse(e.getExamName(), e.getResult(), e.getReference()))
                    .toList();
            return ResponseEntity.ok(response);
        } catch (IOException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Failed to read file", e);
        }
    }

    private static final int MAX_CHARS = 8000;

    private String extractText(MultipartFile file) throws IOException {
        String filename = file.getOriginalFilename();
        String text;
        if (filename != null && filename.toLowerCase().endsWith(".pdf")) {
            try (PDDocument doc = PDDocument.load(file.getBytes())) {
                text = new PDFTextStripper().getText(doc);
            }
        } else {
            text = new String(file.getBytes(), StandardCharsets.UTF_8);
        }
        return text.length() > MAX_CHARS ? text.substring(0, MAX_CHARS) : text;
    }
}
