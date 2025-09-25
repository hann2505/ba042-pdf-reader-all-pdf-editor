package com.view.pdf_view.scroll;

import android.content.Context;
import android.os.Handler;
import android.view.MotionEvent;
import android.widget.RelativeLayout;

import androidx.appcompat.widget.AppCompatImageView;

import com.view.pdf_view.PDFView;
import com.view.pdf_view.R;
import com.view.pdf_view.util.Util;

public class CustomScrollHandle extends RelativeLayout implements ScrollHandle {

    private static final int HANDLE_WIDTH_DP = 44;
    private static final int HANDLE_HEIGHT_DP = 32;

    private PDFView pdfView;
    private float currentPos;
    private boolean isDragging = false;

    private final Handler handler = new Handler();
    private final Runnable hideRunnable = this::hide;

    private final AppCompatImageView imageView;

    public CustomScrollHandle(Context context) {
        super(context);
        setVisibility(INVISIBLE);

        // tạo ImageView chứa icon scroll
        imageView = new AppCompatImageView(context);
        imageView.setImageResource(R.drawable.ic_scroll);

        RelativeLayout.LayoutParams ivlp = new RelativeLayout.LayoutParams(
                LayoutParams.WRAP_CONTENT,
                LayoutParams.WRAP_CONTENT
        );
        ivlp.addRule(RelativeLayout.CENTER_IN_PARENT, TRUE);

        addView(imageView, ivlp);
    }

    @Override
    public void setupLayout(PDFView pdfView) {
        this.pdfView = pdfView;

        int width = HANDLE_WIDTH_DP;
        int height = HANDLE_HEIGHT_DP;
        int align;

        if (pdfView.isSwipeVertical()) {
            width = Util.getDP(getContext(), width);
            height = Util.getDP(getContext(), height);
            align = RelativeLayout.ALIGN_PARENT_RIGHT; // mặc định bên phải
        } else {
            width = Util.getDP(getContext(), height);
            height = Util.getDP(getContext(), width);
            align = RelativeLayout.ALIGN_PARENT_BOTTOM;
        }

        RelativeLayout.LayoutParams lp = new RelativeLayout.LayoutParams(width, height);
        lp.addRule(align);
        pdfView.addView(this, lp);
    }

    @Override
    public void destroyLayout() {
        if (pdfView != null) {
            pdfView.removeView(this);
            pdfView = null;
        }
    }

    @Override
    public void setScroll(float position) {
        if (!shown()) {
            show();
        } else {
            handler.removeCallbacks(hideRunnable);
        }
        if (pdfView != null) {
            float pdfViewSize = pdfView.getHeight();
            setPosition(pdfViewSize * position);
        }
    }

    private void setPosition(float pos) {
        if (Float.isInfinite(pos) || Float.isNaN(pos)) return;

        float pdfViewSize = pdfView.getHeight();
        float maxPos = pdfViewSize - Util.getDP(getContext(), HANDLE_HEIGHT_DP);

        if (pos < 0) pos = 0;
        else if (pos > maxPos) pos = maxPos;

        setY(pos);
    }

    @Override
    public void hideDelayed() {
        handler.postDelayed(hideRunnable, 1000);
    }

    @Override
    public void setPageNum(int pageNum) {
        setContentDescription("Trang " + pageNum);
    }

    @Override
    public boolean shown() {
        return getVisibility() == VISIBLE;
    }

    @Override
    public void show() {
        setVisibility(VISIBLE);
        bringToFront();
    }

    @Override
    public void hide() {
        if (!isDragging) setVisibility(INVISIBLE);
    }

    private boolean isPDFViewReady() {
        return pdfView != null && pdfView.getPageCount() > 0 && !pdfView.documentFitsView();
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        if (!isPDFViewReady()) return super.onTouchEvent(event);

        switch (event.getAction()) {
            case MotionEvent.ACTION_DOWN:
            case MotionEvent.ACTION_POINTER_DOWN:
                isDragging = true;
                pdfView.stopFling();
                handler.removeCallbacks(hideRunnable);
                currentPos = event.getRawY() - getY();
                return true;

            case MotionEvent.ACTION_MOVE:
                float newPosY = event.getRawY() - currentPos;
                setPosition(newPosY);
                float offset = newPosY / (pdfView.getHeight() - Util.getDP(getContext(), HANDLE_HEIGHT_DP));
                pdfView.setPositionOffset(offset, false);
                return true;

            case MotionEvent.ACTION_UP:
            case MotionEvent.ACTION_CANCEL:
            case MotionEvent.ACTION_POINTER_UP:
                isDragging = false;
                hideDelayed();
                pdfView.performPageSnap();
                return true;
        }
        return super.onTouchEvent(event);
    }
}
