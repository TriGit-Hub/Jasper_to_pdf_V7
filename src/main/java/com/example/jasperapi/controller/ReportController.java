package com.example.jasperapi.controller;

import com.example.jasperapi.service.ReportService;
import net.sf.jasperreports.engine.JRException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/reports")
public class ReportController {

    private final ReportService reportService;

    public ReportController(ReportService reportService) {
        this.reportService = reportService;
    }

    /**
     * Sube un archivo JRXML y devuelve el PDF generado.
     * Parámetros opcionales del reporte se pasan como query params.
     *
     * Ejemplo:
     *   POST /api/reports/generate?title=Mi+Reporte&autor=Juan
     *   Content-Type: multipart/form-data
     *   Body: jrxml=<archivo.jrxml>
     */
    @PostMapping(value = "/generate", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<byte[]> generateFromUpload(
            @RequestPart("jrxml") MultipartFile jrxmlFile,
            @RequestParam Map<String, String> queryParams) throws IOException, JRException {

        Map<String, Object> params = new HashMap<>(queryParams);
        // quitar el param interno de Spring si aparece
        params.remove("jrxml");

        byte[] pdf = reportService.generatePdf(jrxmlFile.getInputStream(), params);
        return pdfResponse(pdf, jrxmlFile.getOriginalFilename());
    }

    /**
     * Genera el PDF a partir del sample.jrxml incluido en resources/reports/.
     * Parámetros opcionales como query params:
     *   GET /api/reports/sample?title=Hola&subtitle=Mundo
     */
@GetMapping("/sample")
public ResponseEntity<byte[]> generateSample(
        @RequestParam(defaultValue = "3") Double A,
        @RequestParam(defaultValue = "2") Double B)
        throws IOException, JRException {
InputStream jrxml = getClass().getResourceAsStream("/reports/JavaScriptReport.jrxml");

System.out.println("Ruta real del recurso: " + getClass().getResource("/reports/JavaScriptReport.jrxml"));
    if (jrxml == null) {
        System.out.println("❌ JRXML no encontrado en /reports/JavaScriptReport.jrxml");
        return ResponseEntity.notFound().build();
    }

    // 🔥 Leer bytes para evitar problemas de stream
    byte[] bytes = jrxml.readAllBytes();

    System.out.println("📄 Tamaño JRXML: " + bytes.length);

    String preview = new String(bytes);
    System.out.println("📄 Inicio archivo:\n" + preview.substring(0, Math.min(200, preview.length())));

    InputStream fixedStream = new java.io.ByteArrayInputStream(bytes);

  Map<String, Object> params = new HashMap<>();
    params.put("A", A); // ya viene como Double
    params.put("B", B);


    byte[] pdf;
    try {
        pdf = reportService.generatePdf(fixedStream, params);
    } catch (Exception e) {
        System.out.println("💥 ERROR REAL:");
        e.printStackTrace(); // 🔥 AQUÍ SALE EL ERROR VERDADERO
        throw e;
    }

    return pdfResponse(pdf, "sample.pdf");
}

    private ResponseEntity<byte[]> pdfResponse(byte[] pdf, String filename) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_PDF);
        headers.setContentDispositionFormData("inline", filename != null ? filename.replace(".jrxml", ".pdf") : "report.pdf");
        headers.setContentLength(pdf.length);
        return ResponseEntity.ok().headers(headers).body(pdf);
    }
}
