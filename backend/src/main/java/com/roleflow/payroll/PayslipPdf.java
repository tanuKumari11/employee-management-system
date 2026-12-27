package com.roleflow.payroll;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.font.PDFont;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.font.Standard14Fonts;
import org.springframework.stereotype.Component;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.math.BigDecimal;
import java.text.NumberFormat;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/** Draws a payslip. The built-in PDF fonts have no rupee sign, so amounts say "Rs." */
@Component
public class PayslipPdf {

    private static final DateTimeFormatter MONTH = DateTimeFormatter.ofPattern("MMMM yyyy", Locale.ENGLISH);
    private static final float LEFT = 60;
    private static final float RIGHT = 535;

    public byte[] create(Payslip slip) {
        PDFont normal = new PDType1Font(Standard14Fonts.FontName.HELVETICA);
        PDFont bold = new PDType1Font(Standard14Fonts.FontName.HELVETICA_BOLD);
        try (PDDocument document = new PDDocument(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            PDPage page = new PDPage(PDRectangle.A4);
            document.addPage(page);
            try (PDPageContentStream c = new PDPageContentStream(document, page)) {
                c.setNonStrokingColor(0.09f, 0.13f, 0.23f);
                c.addRect(0, 742, PDRectangle.A4.getWidth(), 100);
                c.fill();
                c.setNonStrokingColor(1f, 1f, 1f);
                write(c, bold, 24, LEFT, 792, "Payslip");
                write(c, normal, 13, LEFT, 768, slip.getMonth().format(MONTH));

                c.setNonStrokingColor(0.09f, 0.13f, 0.23f);
                String[][] rows = {
                        {"Employee", slip.getEmployee().getName()},
                        {"Employee ID", slip.getEmployee().getCode()},
                        {"Department", slip.getEmployee().getDepartment()},
                        {"Monthly salary", rupees(slip.getMonthlySalary())},
                        {"Days present", slip.getDaysPresent() + " of " + SalaryCalculator.DAYS_IN_MONTH},
                };
                float y = 690;
                for (String[] row : rows) {
                    write(c, normal, 12, LEFT, y, row[0]);
                    write(c, bold, 12, 230, y, row[1]);
                    y -= 30;
                }
                c.addRect(LEFT, y + 8, RIGHT - LEFT, 1.5f);
                c.fill();
                write(c, bold, 16, LEFT, y - 22, "Net salary");
                write(c, bold, 16, 230, y - 22, rupees(slip.getNetSalary()));
                write(c, normal, 10, LEFT, 60, "Net salary = monthly salary / 30 x days present. Made by Role Flow.");
            }
            document.save(out);
            return out.toByteArray();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private static void write(PDPageContentStream c, PDFont font, float size, float x, float y, String text)
            throws IOException {
        c.beginText();
        c.setFont(font, size);
        c.newLineAtOffset(x, y);
        // The built-in fonts know Latin letters only. Another letter, for example Hindi, would stop the PDF.
        c.showText(text.replaceAll("[^\\x20-\\x7E]", "?"));
        c.endText();
    }

    /** Indian grouping: Rs. 1,25,000.00 */
    private static String rupees(BigDecimal amount) {
        NumberFormat format = NumberFormat.getNumberInstance(Locale.of("en", "IN"));
        format.setMinimumFractionDigits(2);
        return "Rs. " + format.format(amount);
    }
}
