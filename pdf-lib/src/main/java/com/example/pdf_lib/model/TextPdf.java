package com.example.pdf_lib.model;

import com.lowagie.text.pdf.BaseFont;

import java.io.IOException;

public class TextPdf {
    String content;
    BaseFont font =  BaseFont.createFont();
    Float size;


    public TextPdf(String content, BaseFont font, Float size) throws IOException {
        this.content = content;
        this.font = font;
        this.size = size;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public BaseFont getFont() {
        return font;
    }

    public void setFont(BaseFont font) {
        this.font = font;
    }

    public Float getSize() {
        return size;
    }

    public void setSize(Float size) {
        this.size = size;
    }
}
