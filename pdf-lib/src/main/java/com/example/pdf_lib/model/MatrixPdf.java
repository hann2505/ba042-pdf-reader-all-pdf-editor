package com.example.pdf_lib.model;

public class MatrixPdf {
    Float matrixA;
    Float matrixB;
    Float matrixC;
    Float matrixD;

    public MatrixPdf(Float matrixA, Float matrixB, Float matrixC, Float matrixD) {
        this.matrixA = matrixA;
        this.matrixB = matrixB;
        this.matrixC = matrixC;
        this.matrixD = matrixD;
    }


    public Float getMatrixA() {
        return matrixA;
    }

    public void setMatrixA(Float matrixA) {
        this.matrixA = matrixA;
    }

    public Float getMatrixB() {
        return matrixB;
    }

    public void setMatrixB(Float matrixB) {
        this.matrixB = matrixB;
    }

    public Float getMatrixC() {
        return matrixC;
    }

    public void setMatrixC(Float matrixC) {
        this.matrixC = matrixC;
    }

    public Float getMatrixD() {
        return matrixD;
    }

    public void setMatrixD(Float matrixD) {
        this.matrixD = matrixD;
    }
}
