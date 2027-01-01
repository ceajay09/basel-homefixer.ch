package com.example.myproject.service;

import org.junit.jupiter.api.Test;
import org.springframework.core.io.Resource;
import org.springframework.core.io.ResourceLoader;
import org.springframework.http.HttpStatus;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.*;

class PDFServiceTest {
    private final ResourceLoader resources = mock(ResourceLoader.class);
    private final PDFService service = new PDFService(resources);

    @Test
    void servesPdfFromAssetsForAllowedFileName() throws Exception {
        Resource pdf = mock(Resource.class);
        when(resources.getResource("classpath:assets/CV_Jaquiery_Cesar.pdf")).thenReturn(pdf);
        when(pdf.exists()).thenReturn(true);
        when(pdf.getFilename()).thenReturn("CV_Jaquiery_Cesar.pdf");

        var response = service.downloadPDF("CV_Jaquiery_Cesar.pdf");

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertSame(pdf, response.getBody());
    }

    @Test
    void rejectsPathsAndNonPdfNamesBeforeResourceLookup() throws Exception {
        for (String fileName : new String[] {"../application.properties", "..\\application.properties", "nested/CV.pdf", "CV.txt"}) {
            assertEquals(HttpStatus.BAD_REQUEST, service.downloadPDF(fileName).getStatusCode(), fileName);
        }
        verifyNoInteractions(resources);
    }
}
