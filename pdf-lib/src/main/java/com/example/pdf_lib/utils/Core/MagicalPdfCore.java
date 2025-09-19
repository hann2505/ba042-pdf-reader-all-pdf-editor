package com.example.pdf_lib.utils.Core;

import static com.lowagie.text.Image.ORIGINAL_PNG;

import android.content.Context;
import android.graphics.PointF;
import android.net.Uri;

import com.example.pdf_lib.model.MatrixPdf;
import com.example.pdf_lib.utils.Exceptions.MagicalException;
import com.example.pdf_lib.utils.OCGHelper.OCGRemover;
import com.example.pdf_lib.utils.PublicValue;
import com.lowagie.text.Annotation;
import com.lowagie.text.Image;
import com.lowagie.text.pdf.BaseFont;
import com.lowagie.text.pdf.PdfContentByte;
import com.lowagie.text.pdf.PdfGState;
import com.lowagie.text.pdf.PdfImage;
import com.lowagie.text.pdf.PdfIndirectObject;
import com.lowagie.text.pdf.PdfLayer;
import com.lowagie.text.pdf.PdfName;
import com.lowagie.text.pdf.PdfReader;
import com.lowagie.text.pdf.PdfStamper;

import java.awt.Color;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

public class MagicalPdfCore {

    private static MagicalPdfCore instance;

    public static MagicalPdfCore getInstance() {
        if (instance == null)
            instance = new MagicalPdfCore();
        return instance;
    }

    public boolean addOCG(String ownerPassword, PointF pointF, String filePath, int currPage, String referenceHash, String content, Color color, String font, Float size, Float rotation) throws MagicalException {
        return addOCG(ownerPassword, pointF, filePath, currPage, referenceHash, 0, 0, content, color, font, size, rotation);
    }

    public boolean addOCG(String passwordOwner, PointF pointF, String filePath, int currPage, String referenceHash, byte[] OCGCover) throws MagicalException {
        return addOCG(passwordOwner, pointF, filePath, currPage, referenceHash, 0, 0, OCGCover);
    }

    public boolean addOCG(String ownerPassword, PointF pointF, String filePath, int currPage, String referenceHash, float OCGWidth, float OCGHeight, String content, Color color, String font, Float size, Float rotation) throws MagicalException {

        // Hint: OCG -> optional content group
        // Hint: Page Starts From --> 1 In OpenPdf Core
        currPage++;

        // OCG width & height
        if (OCGWidth == 0 || OCGHeight == 0) {
            OCGWidth = PublicValue.DEFAULT_OCG_WIDTH;
            OCGHeight = PublicValue.DEFAULT_OCG_HEIGHT;
        }

        // get file and FileOutputStream
        if (filePath == null || filePath.isEmpty())
            throw new MagicalException("Input file is empty");

        File file = new File(filePath);

        if (!file.exists())
            throw new MagicalException("Input file does not exists");

        try {

            // inout stream from file
            InputStream inputStream = new FileInputStream(file);

            // we create a reader for a certain document
            PdfReader reader;
            if (ownerPassword == null){
                reader = new PdfReader(inputStream);
            } else {
                reader = new PdfReader(inputStream, ownerPassword.getBytes(StandardCharsets.UTF_8));
            }

            // we create a stamper that will copy the document to a new file
            PdfStamper stamp = new PdfStamper(reader, new FileOutputStream(file));
            // add as layer
            PdfLayer wmLayer = new PdfLayer(referenceHash, stamp.getWriter());

            // prepare transparency
            PdfGState transparent = new PdfGState();
            transparent.setAlphaIsShape(true);

            // get page file number count
            if (reader.getNumberOfPages() < currPage) {
                stamp.close();
                reader.close();
                throw new MagicalException("Page index is out of pdf file page numbers");
            }

            // add annotation into target page
            PdfContentByte over = stamp.getOverContent(currPage);
            if (over == null) {
                stamp.close();
                reader.close();
                throw new MagicalException("GetUnderContent() is null");
            }

            // rotation
            double radians = Math.toRadians(rotation);
            float cos = (float) Math.cos(radians);
            float sin = (float) Math.sin(radians);
            // add text with unicode + multiline support
            over.beginLayer(wmLayer);
            over.setGState(transparent); // set block transparency properties
            over.concatCTM(cos, -sin, sin, cos, pointF.x, pointF.y);
            over.beginText();
            over.setColorFill(color);
            over.setFontAndSize(BaseFont.createFont(font, BaseFont.IDENTITY_H, BaseFont.EMBEDDED), size);

            String normalized = content.replace("\r\n", "\n");
            String[] lines = normalized.split("\n", -1);
            float leading = size * 1.2f;
            for (int i = 0; i < lines.length; i++) {
                float yOffset = i * leading;
                // set identity text matrix at (0, -yOffset) in the rotated CTM space
                over.setTextMatrix(1, 0, 0, 1, 0, -yOffset);
                over.showTextKerned(lines[i]);
            }

            over.endText();
            over.endLayer();

            // closing PdfStamper will generate the new PDF file
            stamp.close();

            // close reader
            reader.close();

            // finish method
            return true;

        } catch (Exception e) {
            throw new MagicalException(e.getMessage());
        }
    }

    public boolean addOCG(String passwordOwner, PointF pointF, String filePath, int currPage, String referenceHash, float OCGWidth, float OCGHeight, byte[] OCGCover) throws MagicalException {

        // Hint: OCG -> optional content group
        // Hint: Page Starts From --> 1 In OpenPdf Core
        currPage++;

        // OCG width & height
        if (OCGWidth == 0 || OCGHeight == 0) {
            OCGWidth = PublicValue.DEFAULT_OCG_WIDTH;
            OCGHeight = PublicValue.DEFAULT_OCG_HEIGHT;
        }

        // get file and FileOutputStream
        if (filePath == null || filePath.isEmpty())
            throw new MagicalException("Input file is empty");

        File file = new File(filePath);

        if (!file.exists())
            throw new MagicalException("Input file does not exists");

        try {

            // inout stream from file
            InputStream inputStream = new FileInputStream(file);

            // we create a reader for a certain document
            PdfReader reader;
            if (passwordOwner == null){
                reader = new PdfReader(inputStream);
            } else {
                reader = new PdfReader(inputStream, passwordOwner.getBytes(StandardCharsets.UTF_8));
            }

            // we create a stamper that will copy the document to a new file
            PdfStamper stamp = new PdfStamper(reader, new FileOutputStream(file));

            // get watermark icon
            Image img = Image.getInstance(OCGCover);
            img.setAnnotation(new Annotation(0, 0, 0, 0, referenceHash));
            img.scaleAbsolute(OCGWidth, OCGHeight);
            //img.setOriginalType(ORIGINAL_PNG);

            img.setAbsolutePosition(pointF.x, pointF.y);
            img.setTransparency(new int[]{0x00, 0x10});
            PdfImage stream = new PdfImage(img, referenceHash, null);
            stream.put(new PdfName(PublicValue.KEY_SPECIAL_ID), new PdfName(referenceHash));
            PdfIndirectObject ref = stamp.getWriter().addToBody(stream);
            img.setDirectReference(ref.getIndirectReference());

            // add as layer
            PdfLayer wmLayer = new PdfLayer(referenceHash, stamp.getWriter());

            // prepare transparency
            PdfGState transparent = new PdfGState();
            transparent.setAlphaIsShape(true);
            transparent.setFillOpacity(0.70F);

            // get page file number count
            if (reader.getNumberOfPages() < currPage) {
                stamp.close();
                reader.close();
                throw new MagicalException("Page index is out of pdf file page numbers");
            }

            // add annotation into target page
            PdfContentByte over = stamp.getOverContent(currPage);
            if (over == null) {
                stamp.close();
                reader.close();
                throw new MagicalException("GetUnderContent() is null");
            }

            // add as layer

            over.beginLayer(wmLayer);
            over.setGState(transparent); // set block transparency properties
            over.addImage(img);
            over.endLayer();

            // closing PdfStamper will generate the new PDF file
            stamp.close();

            // close reader
            reader.close();

            // finish method
            return true;

        } catch (Exception e) {
            throw new MagicalException(e.getMessage());
        }
    }

    public boolean addOCGImage(String passwordOwner, PointF pointF, String filePath, int currPage, String referenceHash, float OCGWidth, float OCGHeight, byte[] OCGCover) throws MagicalException {

        // Hint: OCG -> optional content group
        // Hint: Page Starts From --> 1 In OpenPdf Core
        currPage++;

        // OCG width & height
        if (OCGWidth == 0 || OCGHeight == 0) {
            OCGWidth = PublicValue.DEFAULT_OCG_WIDTH;
            OCGHeight = PublicValue.DEFAULT_OCG_HEIGHT;
        }

        // get file and FileOutputStream
        if (filePath == null || filePath.isEmpty())
            throw new MagicalException("Input file is empty");

        File file = new File(filePath);

        if (!file.exists())
            throw new MagicalException("Input file does not exists");

        try {

            // inout stream from file
            InputStream inputStream = new FileInputStream(file);

            // we create a reader for a certain document
            PdfReader reader;
            if (passwordOwner == null){
                reader = new PdfReader(inputStream);
            } else {
                reader = new PdfReader(inputStream, passwordOwner.getBytes(StandardCharsets.UTF_8));
            }

            // we create a stamper that will copy the document to a new file
            PdfStamper stamp = new PdfStamper(reader, new FileOutputStream(file));

            // get watermark icon
            Image img = Image.getInstance(OCGCover);
            img.setAnnotation(new Annotation(0, 0, 0, 0, referenceHash));
            img.scaleAbsolute(OCGWidth, OCGHeight);
            //img.setOriginalType(ORIGINAL_PNG);
            img.setAbsolutePosition(pointF.x, pointF.y);
            img.setTransparency(new int[]{0x00, 0x10});
            PdfImage stream = new PdfImage(img, referenceHash, null);
            stream.put(new PdfName(PublicValue.KEY_SPECIAL_ID), new PdfName(referenceHash));
            PdfIndirectObject ref = stamp.getWriter().addToBody(stream);
            img.setDirectReference(ref.getIndirectReference());

            // add as layer
            PdfLayer wmLayer = new PdfLayer(referenceHash, stamp.getWriter());

            // prepare transparency
            PdfGState transparent = new PdfGState();
            transparent.setAlphaIsShape(true);

            // get page file number count
            if (reader.getNumberOfPages() < currPage) {
                stamp.close();
                reader.close();
                throw new MagicalException("Page index is out of pdf file page numbers");
            }

            // add annotation into target page
            PdfContentByte over = stamp.getOverContent(currPage);
            if (over == null) {
                stamp.close();
                reader.close();
                throw new MagicalException("GetUnderContent() is null");
            }

            // add as layer

            over.beginLayer(wmLayer);
            over.setGState(transparent); // set block transparency properties
            over.addImage(img);
            over.endLayer();

            // closing PdfStamper will generate the new PDF file
            stamp.close();

            // close reader
            reader.close();

            // finish method
            return true;

        } catch (Exception e) {
            throw new MagicalException(e.getMessage());
        }
    }

    public boolean addOCG(Context context, PointF pointF, Uri uri, int currPage, String referenceHash, byte[] OCGCover) throws MagicalException {
        return addOCG(context, pointF, uri, currPage, referenceHash, OCGCover);
    }


    public boolean addOCG(Context context, PointF pointF, Uri uri, int currPage, String referenceHash, float OCGWidth, float OCGHeight, String content, Color color, String font, Float size, MatrixPdf matrix) throws MagicalException {

        // Hint: OCG -> optional content group
        // Hint: Page Starts From --> 1 In OpenPdf Core
        currPage++;

        // OCG width & height
        if (OCGWidth == 0 || OCGHeight == 0) {
            OCGWidth = PublicValue.DEFAULT_OCG_WIDTH;
            OCGHeight = PublicValue.DEFAULT_OCG_HEIGHT;
        }

        // Check file input
        if (uri == null || uri.getPath() == null)
            throw new MagicalException("Input file is not valid");

        try {

            // inout stream from file
            // InputStream inputStream = new FileInputStream(uri);
            InputStream inputStream = context.getContentResolver().openInputStream(uri);

            // we create a reader for a certain document
            PdfReader reader = new PdfReader(inputStream);

            // create output stream from uri
            FileOutputStream fileOutputStream = (FileOutputStream) context.getContentResolver().openOutputStream(uri);

            // we create a stamper that will copy the document to a new file
            PdfStamper stamp = new PdfStamper(reader, fileOutputStream);

            // add as layer
            PdfLayer wmLayer = new PdfLayer(referenceHash, stamp.getWriter());

            // prepare transparency
            PdfGState transparent = new PdfGState();
            transparent.setAlphaIsShape(true);
            transparent.setFillOpacity(0.70F);


            // get page file number count
            if (reader.getNumberOfPages() < currPage) {
                stamp.close();
                reader.close();
                throw new MagicalException("Page index is out of pdf file page numbers");
            }

            // add annotation into target page
            PdfContentByte over = stamp.getOverContent(currPage);
            if (over == null) {
                stamp.close();
                reader.close();
                throw new MagicalException("GetUnderContent() is null");
            }


            // add text with unicode + multiline support
            over.beginLayer(wmLayer);
            over.beginText();
            over.setColorFill(color);
            over.setTextMatrix(matrix.getMatrixA(), matrix.getMatrixB(), matrix.getMatrixC(), matrix.getMatrixD(), pointF.x, pointF.y);
            over.setFontAndSize(BaseFont.createFont(font, BaseFont.IDENTITY_H, BaseFont.EMBEDDED), size);

            String normalized = content.replace("\r\n", "\n");
            String[] lines = normalized.split("\n", -1);
            float leading = size * 1.2f;
            for (int i = 0; i < lines.length; i++) {
                float yOffset = i * leading;
                over.setTextMatrix(matrix.getMatrixA(), matrix.getMatrixB(), matrix.getMatrixC(), matrix.getMatrixD(), pointF.x, pointF.y - yOffset);
                over.showTextKerned(lines[i]);
            }

            over.endText();
            over.endLayer();

            // closing PdfStamper will generate the new PDF file
            stamp.close();

            // close reader
            reader.close();

            // finish method
            return true;

        } catch (Exception e) {
            throw new MagicalException(e.getMessage());
        }
    }

    public boolean addOCG(Context context, PointF pointF, Uri uri, int currPage, String referenceHash, float OCGWidth, float OCGHeight, byte[] OCGCover) throws MagicalException {

        // Hint: OCG -> optional content group
        // Hint: Page Starts From --> 1 In OpenPdf Core
        currPage++;

        // OCG width & height
        if (OCGWidth == 0 || OCGHeight == 0) {
            OCGWidth = PublicValue.DEFAULT_OCG_WIDTH;
            OCGHeight = PublicValue.DEFAULT_OCG_HEIGHT;
        }

        // Check file input
        if (uri == null || uri.getPath() == null)
            throw new MagicalException("Input file is not valid");

        try {

            // inout stream from file
            // InputStream inputStream = new FileInputStream(uri);
            InputStream inputStream = context.getContentResolver().openInputStream(uri);

            // we create a reader for a certain document
            PdfReader reader = new PdfReader(inputStream);

            // create output stream from uri
            FileOutputStream fileOutputStream = (FileOutputStream) context.getContentResolver().openOutputStream(uri);

            // we create a stamper that will copy the document to a new file
            PdfStamper stamp = new PdfStamper(reader, fileOutputStream);

            // get watermark icon
            Image img = Image.getInstance(OCGCover);
            //img.setAnnotation(new Annotation(0, 0, 0, 0, referenceHash));
            img.setOriginalType(ORIGINAL_PNG);
            img.scaleAbsolute(OCGWidth, OCGHeight);
            img.setAbsolutePosition(pointF.x, pointF.y);
            //img.setTransparency(new int[]{0x00, 0x10});
            PdfImage stream = new PdfImage(img, referenceHash, null);
            stream.put(new PdfName(PublicValue.KEY_SPECIAL_ID), new PdfName(referenceHash));
            PdfIndirectObject ref = stamp.getWriter().addToBody(stream);
            img.setDirectReference(ref.getIndirectReference());

            // add as layer
            PdfLayer wmLayer = new PdfLayer(referenceHash, stamp.getWriter());

            // prepare transparency
            PdfGState transparent = new PdfGState();
            transparent.setAlphaIsShape(true);
            //transparent.setFillOpacity(0.70F);

            // get page file number count
            if (reader.getNumberOfPages() < currPage) {
                stamp.close();
                reader.close();
                throw new MagicalException("Page index is out of pdf file page numbers");
            }

            // add annotation into target page
            PdfContentByte over = stamp.getOverContent(currPage);
            if (over == null) {
                stamp.close();
                reader.close();
                throw new MagicalException("GetUnderContent() is null");
            }

            // add as layer
            over.beginLayer(wmLayer);
            over.setGState(transparent); // set block transparency properties
            over.addImage(img);
            over.endLayer();

            // closing PdfStamper will generate the new PDF file
            stamp.close();

            // close reader
            reader.close();

            // finish method
            return true;

        } catch (Exception e) {
            throw new MagicalException(e.getMessage());
        }
    }

    public boolean removeOCG(String filePath, String annotationHash) throws MagicalException {

        // get file and FileOutputStream
        if (filePath == null || filePath.isEmpty())
            throw new MagicalException("Input file is empty");

        File file = new File(filePath);

        if (!file.exists())
            throw new MagicalException("Input file does not exists");

        try {

            // inout stream from file
            InputStream inputStream = new FileInputStream(file);

            // we create a reader for a certain document
            PdfReader pdfReader = new PdfReader(inputStream);

            // we create a stamper that will copy the document to a new file
            PdfStamper pdfStamper = new PdfStamper(pdfReader, new FileOutputStream(file));

            // remove target object
            OCGRemover ocgRemover = new OCGRemover();
            ocgRemover.removeLayers(pdfReader, annotationHash);

            // closing PdfStamper will generate the new PDF file
            pdfStamper.close();

            // close reader
            pdfReader.close();

            // finish method
            return true;

        } catch (Exception e) {
            throw new MagicalException(e.getMessage());
        }
    }

    public boolean removeOCG(Context context, Uri uri, String annotationHash) throws MagicalException {

        // Check file input
        if (uri == null || uri.getPath() == null)
            throw new MagicalException("Input file is not valid");

        try {

            // inout stream from file
            // InputStream inputStream = new FileInputStream(file);
            InputStream inputStream = context.getContentResolver().openInputStream(uri);

            // we create a reader for a certain document
            PdfReader pdfReader = new PdfReader(inputStream);

            // create output stream from uri
            FileOutputStream fileOutputStream = (FileOutputStream) context.getContentResolver().openOutputStream(uri);

            // we create a stamper that will copy the document to a new file
            PdfStamper pdfStamper = new PdfStamper(pdfReader, fileOutputStream);

            // remove target object
            OCGRemover ocgRemover = new OCGRemover();
            ocgRemover.removeLayers(pdfReader, annotationHash);

            // closing PdfStamper will generate the new PDF file
            pdfStamper.close();

            // close reader
            pdfReader.close();

            // finish method
            return true;

        } catch (Exception e) {
            throw new MagicalException(e.getMessage());
        }
    }

    public boolean removeAllOCGs() {
        return true;
    }

    public boolean updateOCG(String ownerPassword, PointF pointF, String filePath, int currPage, String referenceHash, String content, Color color, String font, Float size, Float rotation) throws MagicalException {

        // remove old OCG
        if (!removeOCG(filePath, referenceHash))
            throw new MagicalException("Cannot remove OCG with target reference");

        // add new OCG
        if (!addOCG(ownerPassword, pointF, filePath, currPage, referenceHash, content, color, font, size, rotation))
            throw new MagicalException("Cannot add new OCG with target reference");

        // finish method
        return true;

    }

    public boolean updateOCG(Context context, PointF pointF, Uri uri, int currPage, String referenceHash, byte[] newOCGCover) throws MagicalException {

        // remove old OCG
        if (!removeOCG(context, uri, referenceHash))
            throw new MagicalException("Cannot remove OCG with target reference");

        // add new OCG
        if (!addOCG(context, pointF, uri, currPage, referenceHash, newOCGCover))
            throw new MagicalException("Cannot add new OCG with target reference");

        // finish method
        return true;

    }

}
