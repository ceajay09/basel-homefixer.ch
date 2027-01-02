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
        for (String fileName : new String[] {"CV_Jaquiery_Cesar.pdf", "Diplom-Wirtschaftsinformatik_Jaquiery-Cesar.pdf"}) {
            Resource pdf = mock(Resource.class);
            when(resources.getResource("classpath:assets/" + fileName)).thenReturn(pdf);
            when(pdf.exists()).thenReturn(true);
            when(pdf.getFilename()).thenReturn(fileName);

            var response = service.downloadPDF(fileName);

            assertEquals(HttpStatus.OK, response.getStatusCode());
            assertSame(pdf, response.getBody());
        }
    }

    @Test
    void rejectsPathsAndNonPdfNamesBeforeResourceLookup() throws Exception {
        for (String fileName : new String[] {"../application.properties", "..\\application.properties", "nested/CV.pdf", "CV.txt"}) {
            assertEquals(HttpStatus.BAD_REQUEST, service.downloadPDF(fileName).getStatusCode(), fileName);
        }
        verifyNoInteractions(resources);
    }
}
