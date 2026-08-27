package com.erp.backend.invoice.service;

import com.erp.backend.common.exception.ResourceNotFoundException;
import com.erp.backend.invoice.Invoice;
import com.erp.backend.invoice.InvoiceRepository;

import com.openhtmltopdf.pdfboxout.PdfRendererBuilder;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;

@Service
@Transactional(readOnly = true)
public class InvoicePdfService {

    private final InvoiceRepository invoiceRepository;

    public InvoicePdfService(
            InvoiceRepository invoiceRepository
    ) {
        this.invoiceRepository =
                invoiceRepository;
    }

    public byte[] generatePdf(Long invoiceId) {

        Invoice invoice =
                invoiceRepository
                        .findById(invoiceId)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Invoice not found with id: "
                                                + invoiceId
                                )
                        );

        String html =
                buildHtml(invoice);

        try (
                ByteArrayOutputStream output =
                        new ByteArrayOutputStream()
        ) {

            PdfRendererBuilder builder =
                    new PdfRendererBuilder();

            builder.withHtmlContent(
                    html,
                    null
            );

            builder.toStream(output);

            builder.run();

            return output.toByteArray();

        } catch (Exception exception) {

            throw new IllegalStateException(
                    "Unable to generate invoice PDF.",
                    exception
            );
        }
    }

    private String buildHtml(
            Invoice invoice
    ) {

        StringBuilder html =
                new StringBuilder();

        html.append("""
                <!DOCTYPE html>
                <html>
                <head>
                    <meta charset="UTF-8">
                    <style>
                        body {
                            font-family: Arial, sans-serif;
                            margin: 40px;
                            color: #222;
                        }

                        h1 {
                            margin-bottom: 5px;
                        }

                        .header {
                            display: flex;
                            justify-content: space-between;
                            margin-bottom: 30px;
                        }

                        .section {
                            margin-bottom: 25px;
                        }

                        table {
                            width: 100%;
                            border-collapse: collapse;
                        }

                        th, td {
                            border: 1px solid #ddd;
                            padding: 8px;
                        }

                        th {
                            background: #f3f3f3;
                        }

                        .right {
                            text-align: right;
                        }

                        .totals {
                            margin-top: 20px;
                            width: 300px;
                            margin-left: auto;
                        }

                        .total {
                            font-size: 18px;
                            font-weight: bold;
                        }
                    </style>
                </head>
                <body>
                """);

        html.append("<div class='header'>");

        html.append("<div>");
        html.append("<h1>ENTERPRISE ERP</h1>");
        html.append("<div>Tax Invoice</div>");
        html.append("</div>");

        html.append("<div>");
        html.append("<strong>Invoice: </strong>")
                .append(invoice.getInvoiceNumber())
                .append("<br>");

        html.append("<strong>Date: </strong>")
                .append(invoice.getInvoiceDate())
                .append("</div>");

        html.append("</div>");

        html.append("<div class='section'>");
        html.append("<strong>Bill To:</strong><br>");
        html.append(escapeHtml(
                invoice.getCustomer().getName()
        ));

        if (
                invoice.getCustomer().getEmail()
                        != null
        ) {
            html.append("<br>")
                    .append(
                            escapeHtml(
                                    invoice
                                            .getCustomer()
                                            .getEmail()
                            )
                    );
        }

        html.append("</div>");

        html.append("""
                <table>
                    <thead>
                        <tr>
                            <th>Product</th>
                            <th>SKU</th>
                            <th>Qty</th>
                            <th>Rate</th>
                            <th>Tax</th>
                            <th>Total</th>
                        </tr>
                    </thead>
                    <tbody>
                """);

        invoice.getItems()
                .forEach(item -> {

                    html.append("<tr>");

                    html.append("<td>")
                            .append(
                                    escapeHtml(
                                            item
                                                    .getProduct()
                                                    .getName()
                                    )
                            )
                            .append("</td>");

                    html.append("<td>")
                            .append(
                                    escapeHtml(
                                            item
                                                    .getProduct()
                                                    .getSku()
                                    )
                            )
                            .append("</td>");

                    html.append("<td class='right'>")
                            .append(
                                    item.getQuantity()
                            )
                            .append("</td>");

                    html.append("<td class='right'>")
                            .append(
                                    item.getUnitPrice()
                            )
                            .append("</td>");

                    html.append("<td class='right'>")
                            .append(
                                    item.getLineTax()
                            )
                            .append("</td>");

                    html.append("<td class='right'>")
                            .append(
                                    item.getLineTotal()
                            )
                            .append("</td>");

                    html.append("</tr>");
                });

        html.append("""
                    </tbody>
                </table>
                """);

        html.append("<div class='totals'>");

        html.append("<div>");
        html.append("Subtotal: ")
                .append(invoice.getSubtotal());
        html.append("</div>");

        html.append("<div>");
        html.append("Tax: ")
                .append(invoice.getTaxAmount());
        html.append("</div>");

        html.append(
                "<div class='total'>"
        );

        html.append(
                "Grand Total: "
        )
                .append(invoice.getTotalAmount());

        html.append("</div>");

        html.append("</div>");

        html.append("</body></html>");

        return html.toString();
    }

    private String escapeHtml(
            String value
    ) {

        if (value == null) {
            return "";
        }

        return value
                .replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&#39;");
    }
}