/*
 * Copyright (C) 2017 The Android Open Source Project
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package com.android.launcher3.workprofile;

import android.animation.ValueAnimator;
import android.content.Context;
import android.content.res.ColorStateList;
import android.content.res.TypedArray;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.view.animation.OvershootInterpolator;
import android.graphics.drawable.RippleDrawable;
import android.graphics.drawable.StateListDrawable;
import android.util.AttributeSet;
import android.widget.Button;
import android.widget.LinearLayout;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.graphics.ColorUtils;

import com.android.launcher3.DeviceProfile;
import com.android.launcher3.R;
import com.android.launcher3.pageindicators.PageIndicator;
import com.android.launcher3.views.ActivityContext;

import app.lawnchair.font.FontManager;
import app.lawnchair.theme.color.tokens.ColorStateListTokens;
import app.lawnchair.theme.drawable.DrawableTokens;
import app.lawnchair.util.LawnchairUtilsKt;

/**
 * Supports two indicator colors, dedicated for personal and work tabs.
 */
public class PersonalWorkSlidingTabStrip extends LinearLayout implements PageIndicator {
    private final boolean mIsAlignOnIcon;
    private OnActivePageChangedListener mOnActivePageChangedListener;
    private int mLastActivePage = 0;

    public PersonalWorkSlidingTabStrip(@NonNull Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        TypedArray typedArray = context.obtainStyledAttributes(attrs,
                R.styleable.PersonalWorkSlidingTabStrip);
        mIsAlignOnIcon = typedArray.getBoolean(
                R.styleable.PersonalWorkSlidingTabStrip_alignOnIcon, false);
        typedArray.recycle();
    }

    // Lawnchair: This function theme the work mode tab and toggle
    @Override
    protected void onFinishInflate() {
        super.onFinishInflate();

        FontManager fontManager = FontManager.INSTANCE.get(getContext());
        for (int i = 0; i < getChildCount(); i++) {
            Button tab = (Button) getChildAt(i);
            tab.setAllCaps(false);
            // Lawnchair-TODO: StateListDrawable
//            RippleDrawable background = (RippleDrawable) tab.getBackground();
//            background.setDrawableByLayerId(android.R.id.mask, DrawableTokens.AllAppsTabsMaskDrawable.resolve(getContext()));
            tab.setBackground(DrawableTokens.AllAppsTabsBackground.resolve(getContext()));
            tab.setTextColor(ColorStateListTokens.AllAppsTabText.resolve(getContext()));
            fontManager.setCustomFont(tab, R.id.font_body_medium);
        }
    }

    /**
     * Highlights tab with index pos
     */
    public void updateTabTextColor(int pos) {
        for (int i = 0; i < getChildCount(); i++) {
            Button tab = (Button) getChildAt(i);
            tab.setSelected(i == pos);
            if (mBottomStyle) {
                tab.setTypeface(tab.getTypeface(),
                        i == pos ? Typeface.BOLD : Typeface.NORMAL);
            }
        }
        if (mBottomStyle) {
            animateUnderlineTo(pos);
        }
    }

    // Layzee: One UI style used when the strip is detached to the bottom of
    // the drawer: plain text tabs (no pill backgrounds) with an underline
    // that slides to the selected tab with a springy stretch, like One
    // UI's Personal/Work switch.
    private boolean mBottomStyle;
    private final Paint mUnderlinePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private float mUnderlineCenterX = Float.NaN;
    private float mUnderlineWidth;
    private ValueAnimator mUnderlineAnimator;

    /** Layzee: switches this strip to the One UI text-tab style. */
    public void setBottomStyle() {
        mBottomStyle = true;
        // Layzee: the tab foreground follows the resolved drawer background,
        // the same pairing as the drawer app labels: the dark text color
        // meant for light drawers on a light background, white on a dark
        // one. The original hardcoded white was invisible on the
        // theme-aware white drawer background in the light theme.
        int selectedColor = LawnchairUtilsKt.isAllAppsBackgroundLight(getContext())
                ? getContext().getColor(R.color.light_drawer_text_color) : Color.WHITE;
        mUnderlinePaint.setColor(selectedColor);
        ColorStateList textColors = new ColorStateList(
                new int[][] {{android.R.attr.state_selected}, {}},
                new int[] {selectedColor, ColorUtils.setAlphaComponent(selectedColor, 153)});
        for (int i = 0; i < getChildCount(); i++) {
            Button tab = (Button) getChildAt(i);
            tab.setBackground(null);
            tab.setTextColor(textColors);
            LinearLayout.LayoutParams lp = (LinearLayout.LayoutParams) tab.getLayoutParams();
            lp.width = LayoutParams.WRAP_CONTENT;
            lp.weight = 0;
            // One UI spacing between the two labels.
            int innerMargin = Math.round(14 * getResources().getDisplayMetrics().density);
            if (i == 0) {
                lp.setMarginEnd(innerMargin);
            } else if (i == getChildCount() - 1) {
                lp.setMarginStart(innerMargin);
            }
            tab.setLayoutParams(lp);
            tab.setTypeface(tab.getTypeface(),
                    tab.isSelected() ? Typeface.BOLD : Typeface.NORMAL);
        }
        invalidate();
    }

    private float measureTextWidth(Button tab) {
        return tab.getPaint().measureText(tab.getText().toString());
    }

    private void animateUnderlineTo(int pos) {
        if (pos < 0 || pos >= getChildCount()) {
            return;
        }
        Button target = (Button) getChildAt(pos);
        if (target.getWidth() == 0) {
            // Not laid out yet; onDraw snaps the underline to the selected tab.
            mUnderlineCenterX = Float.NaN;
            invalidate();
            return;
        }
        float targetCenter = target.getLeft() + target.getWidth() / 2f;
        float targetWidth = measureTextWidth(target);
        if (Float.isNaN(mUnderlineCenterX)) {
            mUnderlineCenterX = targetCenter;
            mUnderlineWidth = targetWidth;
            invalidate();
            return;
        }
        if (mUnderlineAnimator != null) {
            mUnderlineAnimator.cancel();
        }
        final float startCenter = mUnderlineCenterX;
        final float startWidth = mUnderlineWidth;
        ValueAnimator animator = ValueAnimator.ofFloat(0f, 1f);
        animator.setDuration(380);
        animator.setInterpolator(new OvershootInterpolator(1.0f));
        animator.addUpdateListener(animation -> {
            float t = (float) animation.getAnimatedValue();
            float clamped = Math.max(0f, Math.min(1f, t));
            mUnderlineCenterX = startCenter + (targetCenter - startCenter) * t;
            float width = startWidth + (targetWidth - startWidth) * clamped;
            // The bubble stretch: the underline widens mid-flight, then settles.
            mUnderlineWidth = width * (1f + 0.45f * (float) Math.sin(Math.PI * clamped));
            invalidate();
        });
        mUnderlineAnimator = animator;
        animator.start();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        if (!mBottomStyle) {
            return;
        }
        for (int i = 0; i < getChildCount(); i++) {
            Button tab = (Button) getChildAt(i);
            if (!tab.isSelected() || tab.getWidth() == 0) {
                continue;
            }
            float center = Float.isNaN(mUnderlineCenterX)
                    ? tab.getLeft() + tab.getWidth() / 2f : mUnderlineCenterX;
            float width = Float.isNaN(mUnderlineCenterX)
                    ? measureTextWidth(tab) : mUnderlineWidth;
            float density = getResources().getDisplayMetrics().density;
            float bottom = getHeight() - 8 * density;
            float top = bottom - 3 * density;
            float radius = 1.5f * density;
            canvas.drawRoundRect(center - width / 2f, top, center + width / 2f, bottom,
                    radius, radius, mUnderlinePaint);
            return;
        }
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        if (mBottomStyle && (mUnderlineAnimator == null || !mUnderlineAnimator.isRunning())) {
            // Snap the underline to the selected tab at the new size.
            mUnderlineCenterX = Float.NaN;
        }
    }

    @Override
    public void setScroll(int currentScroll, int totalScroll) {}

    @Override
    public void setActiveMarker(int activePage) {
        updateTabTextColor(activePage);
        int prevPage = mLastActivePage;
        mLastActivePage = activePage;
        if (mOnActivePageChangedListener != null && prevPage != activePage) {
            mOnActivePageChangedListener.onActivePageChanged(activePage);
        }
    }

    public void setOnActivePageChangedListener(OnActivePageChangedListener listener) {
        mOnActivePageChangedListener = listener;
    }

    @Override
    public void setMarkersCount(int numMarkers) {
    }

    @Override
    public boolean hasOverlappingRendering() {
        return false;
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        if (mIsAlignOnIcon && !mBottomStyle) {
            // If any padding is not specified, restrict the width to emulate padding
            int size = MeasureSpec.getSize(widthMeasureSpec);
            size = getTabWidth(getContext(), size);
            widthMeasureSpec = MeasureSpec.makeMeasureSpec(size, MeasureSpec.EXACTLY);
        }
        super.onMeasure(widthMeasureSpec, heightMeasureSpec);
    }

    /**
     * Returns distance between left and right app icons
     */
    public static int getTabWidth(Context context, int totalWidth) {
        DeviceProfile grid = ActivityContext.lookupContext(context).getDeviceProfile();
        int iconPadding = totalWidth / grid.numShownAllAppsColumns
                - grid.getAllAppsProfile().getIconSizePx();
        return totalWidth - iconPadding;
    }

    /**
     * Interface definition for a callback to be invoked when an active page has been changed.
     */
    public interface OnActivePageChangedListener {
        /** Called when the active page has been changed. */
        void onActivePageChanged(int currentActivePage);
    }
}
