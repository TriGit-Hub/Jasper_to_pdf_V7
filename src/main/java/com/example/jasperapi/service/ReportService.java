package com.example.jasperapi.service;

import net.sf.jasperreports.engine.*;
import net.sf.jasperreports.engine.JREmptyDataSource;
import net.sf.jasperreports.export.SimpleExporterInput;
import net.sf.jasperreports.export.SimpleOutputStreamExporterOutput;
import net.sf.jasperreports.pdf.JRPdfExporter;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.util.Map;

@Service
public class ReportService {

    public byte[] generatePdf(InputStream jrxmlStream, Map<String, Object> params) throws JRException {
        // JasperReports necesita el classloader del contexto dentro de un fat jar
        Thread.currentThread().setContextClassLoader(getClass().getClassLoader());

        JasperReport jasperReport = JasperCompileManager.compileReport(jrxmlStream);
        JasperPrint jasperPrint = JasperFillManager.fillReport(jasperReport, params, new JREmptyDataSource());

        // En JasperReports 7.x el exportador PDF está en el módulo jasperreports-pdf
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        JRPdfExporter exporter = new JRPdfExporter();
        exporter.setExporterInput(new SimpleExporterInput(jasperPrint));
        exporter.setExporterOutput(new SimpleOutputStreamExporterOutput(out));
        exporter.exportReport();

        return out.toByteArray();
    }
}
