package com.example.pdf_lib.viewModel;

import android.app.Application;
import android.graphics.PointF;
import android.net.Uri;
import android.os.Handler;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.MutableLiveData;

import com.example.pdf_lib.model.MatrixPdf;
import com.example.pdf_lib.utils.Core.MagicalPdfCore;
import com.example.pdf_lib.utils.Exceptions.MagicalException;

import java.awt.Color;


public class MagicalPECViewModel extends AndroidViewModel {

    public enum PECCoreStatusEnum {IDLE, PROCESSING, FAILED, SUCCESS}

    private MutableLiveData<PECCoreStatusEnum> pecCoreStatus;

    public MagicalPECViewModel(@NonNull Application application) {
        super(application);
        this.pecCoreStatus = new MutableLiveData<>();
        this.pecCoreStatus.postValue(PECCoreStatusEnum.IDLE);
    }

    public MutableLiveData<PECCoreStatusEnum> getPecCoreStatus() {
        return pecCoreStatus;
    }

    public void addOCG(String ownerPassword, PointF pointF, String filePath, int currPage, String referenceHash, String content, Color color, String font, Float size, Float rotation) {
        addOCG(ownerPassword, pointF, filePath, currPage, referenceHash, 0, 0, content, color, font, size, rotation);
    }

    public void addOCG(PointF pointF, String filePath, int currPage, String referenceHash, int width, int height, byte[] OCGCover, Double rotation) {
        addOCG(pointF, filePath, currPage, referenceHash, width, height, OCGCover, rotation);
    }

    public void addOCG(PointF pointF, Uri uri, int currPage, String referenceHash, String content, Color color, String font, Float size, MatrixPdf matrix) {
        addOCG(pointF, uri, currPage, referenceHash, 0, 0, content, color, font, size, matrix);
    }

    public void addOCG(PointF pointF, Uri uri, int currPage, String referenceHash, int width, int height, byte[] OCGCover, Double rotation) {
        addOCG(pointF, uri, currPage, referenceHash, width, height, OCGCover, rotation);
    }

    public void addOCG(String ownerPassword, PointF pointF, String filePath, int currPage, String referenceHash, float OCGWidth, float OCGHeight, String content,
                       Color color, String font, Float size, Float rotation) {

        MagicalPECViewModel.this.pecCoreStatus.postValue(PECCoreStatusEnum.PROCESSING);
        try {
            MagicalPdfCore.getInstance().addOCG(ownerPassword, pointF, filePath, currPage, referenceHash, OCGWidth, OCGHeight, content, color, font, size, rotation);
            MagicalPECViewModel.this.pecCoreStatus.postValue(PECCoreStatusEnum.SUCCESS);
        } catch (MagicalException e) {
            MagicalPECViewModel.this.pecCoreStatus.postValue(PECCoreStatusEnum.FAILED);
            e.printStackTrace();
        }
    }

    public void addOCG(String ownerPassword, PointF pointF, String filePath, int currPage, String referenceHash, float OCGWidth, float OCGHeight, byte[] OCGCover,boolean isBgTransparent) {

        MagicalPECViewModel.this.pecCoreStatus.postValue(PECCoreStatusEnum.PROCESSING);
        try {
            if (isBgTransparent){
                MagicalPdfCore.getInstance().addOCG(ownerPassword, pointF, filePath, currPage, referenceHash, OCGWidth, OCGHeight, OCGCover);
            }else {
                MagicalPdfCore.getInstance().addOCGImage(ownerPassword, pointF, filePath, currPage, referenceHash, OCGWidth, OCGHeight, OCGCover);
            }
            MagicalPECViewModel.this.pecCoreStatus.postValue(PECCoreStatusEnum.SUCCESS);
        } catch (MagicalException e) {
            MagicalPECViewModel.this.pecCoreStatus.postValue(PECCoreStatusEnum.FAILED);
            e.printStackTrace();
        }

    }

    public void addOCG(PointF pointF, Uri uri, int currPage, String referenceHash, float OCGWidth, float OCGHeight, String content,
                       Color color, String font, Float size, MatrixPdf matrix) {

        MagicalPECViewModel.this.pecCoreStatus.postValue(PECCoreStatusEnum.PROCESSING);


        // Code here will run in UI thread
        try {
            MagicalPdfCore.getInstance().addOCG(getApplication(), pointF, uri, currPage, referenceHash, OCGWidth, OCGHeight, content, color, font, size, matrix);
            MagicalPECViewModel.this.pecCoreStatus.postValue(PECCoreStatusEnum.SUCCESS);
        } catch (MagicalException e) {
            MagicalPECViewModel.this.pecCoreStatus.postValue(PECCoreStatusEnum.FAILED);
            e.printStackTrace();
        }

    }

    public void addOCG(PointF pointF, Uri uri, int currPage, String referenceHash, float OCGWidth, float OCGHeight, byte[] OCGCover) {

        MagicalPECViewModel.this.pecCoreStatus.postValue(PECCoreStatusEnum.PROCESSING);


        // Code here will run in UI thread
        try {
            MagicalPdfCore.getInstance().addOCG(getApplication(), pointF, uri, currPage, referenceHash, OCGWidth, OCGHeight, OCGCover);
            MagicalPECViewModel.this.pecCoreStatus.postValue(PECCoreStatusEnum.SUCCESS);
        } catch (MagicalException e) {
            MagicalPECViewModel.this.pecCoreStatus.postValue(PECCoreStatusEnum.FAILED);
            e.printStackTrace();
        }

    }

    public void removeOCG(String filePath, String referenceHash) {

        MagicalPECViewModel.this.pecCoreStatus.postValue(PECCoreStatusEnum.PROCESSING);

        new Handler().post(new Runnable() {
            @Override
            public void run() {
                // Code here will run in UI thread
                try {
                    MagicalPdfCore.getInstance().removeOCG(filePath, referenceHash);
                    MagicalPECViewModel.this.pecCoreStatus.postValue(PECCoreStatusEnum.SUCCESS);
                } catch (MagicalException e) {
                    MagicalPECViewModel.this.pecCoreStatus.postValue(PECCoreStatusEnum.FAILED);
                    e.printStackTrace();
                }
            }
        });
    }

    public void removeOCG(Uri uri, String referenceHash) {

        MagicalPECViewModel.this.pecCoreStatus.postValue(PECCoreStatusEnum.PROCESSING);

        new Handler().post(new Runnable() {
            @Override
            public void run() {
                // Code here will run in UI thread
                try {
                    MagicalPdfCore.getInstance().removeOCG(getApplication(), uri, referenceHash);
                    MagicalPECViewModel.this.pecCoreStatus.postValue(PECCoreStatusEnum.SUCCESS);
                } catch (MagicalException e) {
                    MagicalPECViewModel.this.pecCoreStatus.postValue(PECCoreStatusEnum.FAILED);
                    e.printStackTrace();
                }
            }
        });
    }

    public void removeAllOCGs() {
        // under construction
    }

    public void updateOCG(String ownerPassword, PointF pointF, String filePath, int currPage, String referenceHash, String content, Color color, String font, Float size, Float rotation) {
        MagicalPECViewModel.this.pecCoreStatus.postValue(PECCoreStatusEnum.PROCESSING);

        new Handler().post(new Runnable() {
            @Override
            public void run() {
                // Code here will run in UI thread
                try {
                    MagicalPdfCore.getInstance().updateOCG(ownerPassword, pointF, filePath, currPage, referenceHash, content, color, font, size, rotation);
                    MagicalPECViewModel.this.pecCoreStatus.postValue(PECCoreStatusEnum.SUCCESS);
                } catch (MagicalException e) {
                    MagicalPECViewModel.this.pecCoreStatus.postValue(PECCoreStatusEnum.FAILED);
                    e.printStackTrace();
                }
            }
        });
    }

    public void updateOCG(PointF pointF, Uri uri, int currPage, String referenceHash, byte[] newOCGCover) {
        MagicalPECViewModel.this.pecCoreStatus.postValue(PECCoreStatusEnum.PROCESSING);

        new Handler().post(new Runnable() {
            @Override
            public void run() {
                // Code here will run in UI thread
                try {
                    MagicalPdfCore.getInstance().updateOCG(getApplication(), pointF, uri, currPage, referenceHash, newOCGCover);
                    MagicalPECViewModel.this.pecCoreStatus.postValue(PECCoreStatusEnum.SUCCESS);
                } catch (MagicalException e) {
                    MagicalPECViewModel.this.pecCoreStatus.postValue(PECCoreStatusEnum.FAILED);
                    e.printStackTrace();
                }
            }
        });
    }

}
