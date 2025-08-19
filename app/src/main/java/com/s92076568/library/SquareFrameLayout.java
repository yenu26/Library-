
package com.s92076568.library;

import android.content.Context;
import android.util.AttributeSet;
import android.widget.FrameLayout;

public class SquareFrameLayout extends FrameLayout {

    public SquareFrameLayout(Context context) {
        super(context);
    }

    public SquareFrameLayout(Context context, AttributeSet attrs) {
        super(context, attrs);
    }

    public SquareFrameLayout(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        // Get the width measurement
        int width = MeasureSpec.getSize(widthMeasureSpec);

        // Set height equal to width to maintain 1:1 aspect ratio
        int height = width;

        // Create new height measure spec with the same size as width
        int heightSpec = MeasureSpec.makeMeasureSpec(height, MeasureSpec.EXACTLY);

        // Call super with width and our calculated height
        super.onMeasure(widthMeasureSpec, heightSpec);
    }
}