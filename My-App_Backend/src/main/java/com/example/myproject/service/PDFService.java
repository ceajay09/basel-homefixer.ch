package com.example.myproject.service;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.Resource;
import org.springframework.core.io.ResourceLoader;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import java.net.MalformedURLException;

/**
 * Service class for managing PDF file downloads. Utilizes Spring's ResourceLoader
 * to access PDF resources and facilitates their download.
 */
@Service
public class PDFService {
    private static final Logger logger = LogManager.getLogger(PDFService.class);

    private final ResourceLoader resourceLoader;

    @Autowired
    public PDFService(ResourceLoader resourceLoader) {
        this.resourceLoader = resourceLoader;
    }


    public ResponseEntity<Resource> downloadPDF(String fileName) throws MalformedURLException {
        String assetName = assetNameFor(fileName);
        if (assetName == null) {
            return ResponseEntity.badRequest().build();
        }
        Resource pdfFile = resourceLoader.getResource("classpath:assets/" + assetName);
        if(!pdfFile.exists()){
            String errorMessage = "File not found: " + assetName;
            logger.info(errorMessage);
            return ResponseEntity.notFound().build();
        }
        logger.info("Download: " + assetName);
               return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + pdfFile.getFilename() + "\"")
                .contentType(MediaType.APPLICATION_PDF)
                .body(pdfFile);
    }

    private static String assetNameFor(String fileName) {
        if (fileName == null) {
            return null;
        }
        return switch (fileName) {
            case "CV_Jaquiery_Cesar.pdf" -> "CV_Jaquiery_Cesar.pdf";
            case "Diplom-Wirtschaftsinformatik_Jaquiery-Cesar.pdf" -> "Diplom-Wirtschaftsinformatik_Jaquiery-Cesar.pdf";
            default -> null;
        };
    }
}
