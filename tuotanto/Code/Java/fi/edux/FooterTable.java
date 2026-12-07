package fi.edux;

import java.io.IOException;

import com.lowagie.text.DocumentException;
import com.lowagie.text.Rectangle;
import com.lowagie.text.pdf.BaseFont;
import com.lowagie.text.pdf.PdfContentByte;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfPageEventHelper;
import com.lowagie.text.pdf.PdfTemplate;
import com.lowagie.text.pdf.PdfWriter;

public class FooterTable extends PdfPageEventHelper {
    protected PdfPTable footer;
    protected PdfPTable header;
    PdfTemplate t;
    public FooterTable(PdfPTable footer) {
        this.footer = footer;
    }
    public void setHeaderTable(PdfPTable header) {
    	this.header = header;
    }
    
    @Override
    public void onOpenDocument(PdfWriter writer, com.lowagie.text.Document document) {
      t = writer.getDirectContent().createTemplate(30, 16);
    }
    
    public void onEndPage(PdfWriter writer, com.lowagie.text.Document document) {
        footer.writeSelectedRows(0, -1, 36, 64, writer.getDirectContent());
        header.writeSelectedRows(0, -1,
                document.left(),
                document.top() + ((document.topMargin() + header.getTotalHeight()) / 2),
                writer.getDirectContent());
        final int currentPageNumber = writer.getCurrentPageNumber();

        try {
            final Rectangle pageSize = document.getPageSize();
            final PdfContentByte directContent = writer.getDirectContent();

           
            try {
			    directContent.setFontAndSize(BaseFont.createFont(), 10);
			   } catch (IOException e) {
			    // TODO Auto-generated catch block
			    e.printStackTrace();
			   }
   
            directContent.setTextMatrix(pageSize.getRight(40), pageSize.getBottom(20));
            directContent.showText(String.valueOf(currentPageNumber));

        } catch (DocumentException e) {
          
        }
    }
}
