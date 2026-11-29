package com.android.launcher3;

import static com.android.launcher3.config.FeatureFlags.SEPARATE_RECENTS_ACTIVITY;

import android.app.WallpaperManager;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.util.AttributeSet;
import android.util.Log;
import android.view.KeyEvent;
import android.view.ViewDebug;
import android.view.Window;
import android.view.WindowInsets;
import android.view.WindowManager;

import com.android.launcher3.graphics.SysUiScrim;
import com.android.launcher3.statemanager.StateManager;
import com.android.launcher3.statemanager.StatefulContainer;

import com.android.launcher3.util.window.WindowManagerProxy;
import com.android.launcher3.views.ActivityContext;

import java.util.Collections;
import java.util.List;

import com.hoko.blur.HokoBlur;
import app.lawnchair.preferences2.PreferenceCacheExtensionsKt;
import app.lawnchair.preferences.PreferenceManager;
import app.lawnchair.preferences2.PreferenceManager2;
import app.lawnchair.util.FileAccessManager;
import app.lawnchair.util.FileAccessState;

public class LauncherRootView extends InsettableFrameLayout {

    private final Rect mTempRect = new Rect();

    private final StatefulContainer mStatefulContainer;

    @ViewDebug.ExportedProperty(category = "launcher")
    private static final List<Rect> SYSTEM_GESTURE_EXCLUSION_RECT =
            Collections.singletonList(new Rect());

    private WindowStateListener mWindowStateListener;
    @ViewDebug.ExportedProperty(category = "launcher")
    private boolean mDisallowBackGesture;
    @ViewDebug.ExportedProperty(category = "launcher")
    private boolean mForceHideBackArrow;

    private final SysUiScrim mSysUiScrim;
    private final boolean mEnableTaskbarOnPhone;

    private final PreferenceManager pref;

    // Layzee: cross-window blur state for the open app drawer (API 31+).
    private boolean mCrossWindowBlurSupported;
    private boolean mDrawerWindowBlurApplied;
    private Drawable mSavedWindowBackground;

    public LauncherRootView(Context context, AttributeSet attrs) {
        super(context, attrs);
        mStatefulContainer = ActivityContext.lookupContext(context);
        mSysUiScrim = new SysUiScrim(this);

        pref = PreferenceManager.getInstance(context);
        PreferenceManager2 prefs2 = PreferenceManager2.getInstance(context);
        
        mEnableTaskbarOnPhone = PreferenceCacheExtensionsKt.firstCached(prefs2.getEnableTaskbarOnPhone());

        FileAccessManager fileAccessManager = FileAccessManager.getInstance(context);
        FileAccessState wallpaperAccessState = fileAccessManager.getWallpaperAccessState().getValue();
        if (pref.getEnableWallpaperBlur().get() && wallpaperAccessState != FileAccessState.Denied.INSTANCE) {
            setUpBlur(context);
        }

        // Layzee: One UI-style drawer blur via the public cross-window blur
        // API (Window.setBackgroundBlurRadius, API 31+). The system blurs
        // whatever is behind the launcher window live while the app drawer
        // is open, underneath the drawer background color the all-apps
        // container paints on the scrim. This replaces the old HokoBlur
        // bitmap path, whose wallpaper capture silently never produced a
        // usable bitmap on the user's device.
        int drawerBlur = pref.getDrawerBackgroundBlur().get();
        if (drawerBlur > 0 && !pref.getEnableWallpaperBlur().get()
                && mStatefulContainer instanceof Launcher
                && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            setUpDrawerWindowBlur(context, drawerBlur);
        }
    }

    private void setUpDrawerWindowBlur(Context context, int strength) {
        try {
            WindowManager windowManager =
                    (WindowManager) context.getSystemService(Context.WINDOW_SERVICE);
            if (windowManager == null) {
                Log.i("LayzeeBlur", "no WindowManager; drawer blur unavailable");
                return;
            }
            mCrossWindowBlurSupported = windowManager.isCrossWindowBlurEnabled();
            Log.i("LayzeeBlur", "crossWindowBlurEnabled=" + mCrossWindowBlurSupported);
            windowManager.addCrossWindowBlurEnabledListener(context.getMainExecutor(),
                    enabled -> {
                        mCrossWindowBlurSupported = enabled;
                        Log.i("LayzeeBlur", "crossWindowBlurEnabled=" + enabled);
                        if (!enabled) {
                            clearDrawerWindowBlur();
                        }
                    });
            // Slider is 0..100; the window blur radius tops out at 120.
            final int radius = Math.max(1, Math.round(strength * 1.2f));
            ((Launcher) mStatefulContainer).getStateManager().addStateListener(
                    new StateManager.StateListener<LauncherState>() {
                        @Override
                        public void onStateTransitionStart(LauncherState toState) {
                            if (toState == LauncherState.ALL_APPS) {
                                applyDrawerWindowBlur(radius);
                            } else {
                                clearDrawerWindowBlur();
                            }
                        }
                    });
        } catch (Exception e) {
            // Drawer blur is decorative; never break launcher start.
            Log.i("LayzeeBlur", "cross-window blur setup failed: " + e);
        }
    }

    private void applyDrawerWindowBlur(int radius) {
        if (mDrawerWindowBlurApplied || !mCrossWindowBlurSupported) {
            return;
        }
        try {
            Window window = ((Launcher) mStatefulContainer).getWindow();
            if (window == null) {
                return;
            }
            mSavedWindowBackground = window.getDecorView().getBackground();
            if (mSavedWindowBackground == null) {
                // The background blur only renders when the window has a
                // background drawable; a transparent one keeps the home
                // screen looking exactly as before.
                window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            }
            window.setBackgroundBlurRadius(radius);
            mDrawerWindowBlurApplied = true;
            Log.i("LayzeeBlur", "applied radius=" + radius);
        } catch (Exception e) {
            Log.i("LayzeeBlur", "applying cross-window blur failed: " + e);
        }
    }

    private void clearDrawerWindowBlur() {
        if (!mDrawerWindowBlurApplied) {
            return;
        }
        mDrawerWindowBlurApplied = false;
        try {
            Window window = ((Launcher) mStatefulContainer).getWindow();
            if (window == null) {
                return;
            }
            window.setBackgroundBlurRadius(0);
            window.setBackgroundDrawable(mSavedWindowBackground);
            mSavedWindowBackground = null;
        } catch (Exception e) {
            Log.i("LayzeeBlur", "clearing cross-window blur failed: " + e);
        }
    }

    private void setUpBlur(Context context) {
        var display = mStatefulContainer.getDeviceProfile();
        int width = display.getDeviceProperties().getWidthPx();
        int height = display.getDeviceProperties().getHeightPx();

        var wallpaper = getScaledWallpaperDrawable(width, height);
        if (wallpaper == null) {
            return;
        }

        Bitmap originalBitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(originalBitmap);

        wallpaper.setBounds(0, 0, width, height);
        wallpaper.draw(canvas);

        Paint paint = new Paint();
        paint.setColor(Color.WHITE);
        paint.setAlpha((int) (0.2 * 255));
        canvas.drawRect(0, 0, width, height, paint);

        Bitmap blurredBitmap = HokoBlur.with(context)
                .forceCopy(true)
                .scheme(HokoBlur.SCHEME_OPENGL)
                .sampleFactor(pref.getWallpaperBlurFactorThreshold().get())
                .radius(pref.getWallpaperBlur().get())
                .blur(originalBitmap);

        setBackground(new BitmapDrawable(getContext().getResources(), blurredBitmap));
    }

    private Drawable getScaledWallpaperDrawable(int width, int height) {
        WallpaperManager wallpaperManager = WallpaperManager.getInstance(getContext());
        Drawable wallpaperDrawable = wallpaperManager.getDrawable();

        if (wallpaperDrawable != null) {
            Bitmap originalBitmap = Bitmap.createBitmap(
                    width, height, Bitmap.Config.ARGB_8888
            );
            Canvas canvas = new Canvas(originalBitmap);

            wallpaperDrawable.setBounds(0, 0, width, height);
            wallpaperDrawable.draw(canvas);

            return new BitmapDrawable(getContext().getResources(), originalBitmap);
        }
        return null;
    }

    private void handleSystemWindowInsets(Rect insets) {
        // Update device profile before notifying the children.
        mStatefulContainer.getDeviceProfile().updateInsets(insets);
        boolean resetState = !insets.equals(mInsets);
        setInsets(insets);

        if (resetState) {
            mStatefulContainer.getStateManager().reapplyState(true /* cancelCurrentAnimation */);
        }
    }

    @Override
    public boolean dispatchKeyEvent(KeyEvent event) {
        return mStatefulContainer.onRootViewDispatchKeyEvent(event)
                || super.dispatchKeyEvent(event);
    }

    @Override
    public WindowInsets onApplyWindowInsets(WindowInsets insets) {
        mStatefulContainer.handleConfigurationChanged(
                mStatefulContainer.asContext().getResources().getConfiguration());
        return updateInsets(insets);
    }

    private WindowInsets updateInsets(WindowInsets insets) {
        insets = WindowManagerProxy.INSTANCE.get(getContext())
                .normalizeWindowInsets(getContext(), insets, mTempRect);
        handleSystemWindowInsets(mTempRect);
        return insets;
    }

    @Override
    public void setInsets(Rect insets) {
        // If the insets haven't changed, this is a no-op. Avoid unnecessary layout caused by
        // modifying child layout params.
        if (!insets.equals(mInsets)) {
            super.setInsets(insets);
            mSysUiScrim.onInsetsChanged(insets);
        }
    }

    public void dispatchInsets() {
        if (isAttachedToWindow()) {
            updateInsets(getRootWindowInsets());
        } else {
            mStatefulContainer.getDeviceProfile().updateInsets(mInsets);
        }
        super.setInsets(mInsets);
    }

    public void setWindowStateListener(WindowStateListener listener) {
        mWindowStateListener = listener;
    }

    @Override
    public void onWindowFocusChanged(boolean hasWindowFocus) {
        super.onWindowFocusChanged(hasWindowFocus);
        if (mWindowStateListener != null) {
            mWindowStateListener.onWindowFocusChanged(hasWindowFocus);
        }
    }

    @Override
    protected void onWindowVisibilityChanged(int visibility) {
        super.onWindowVisibilityChanged(visibility);
        if (mWindowStateListener != null) {
            mWindowStateListener.onWindowVisibilityChanged(visibility);
        }
    }

    @Override
    protected void dispatchDraw(Canvas canvas) {
        mSysUiScrim.draw(canvas);
        super.dispatchDraw(canvas);
    }

    @Override
    protected void onLayout(boolean changed, int l, int t, int r, int b) {
        super.onLayout(changed, l, t, r, b);
        SYSTEM_GESTURE_EXCLUSION_RECT.get(0).set(l, t, r, b);
        setDisallowBackGesture(mDisallowBackGesture);
        mSysUiScrim.setSize(r - l, b - t);
    }

    public void setForceHideBackArrow(boolean forceHideBackArrow) {
        this.mForceHideBackArrow = forceHideBackArrow;
        setDisallowBackGesture(mDisallowBackGesture);
    }

    public void setDisallowBackGesture(boolean disallowBackGesture) {
        if (SEPARATE_RECENTS_ACTIVITY.get()) {
            return;
        }
        mDisallowBackGesture = disallowBackGesture;
        if (Utilities.ATLEAST_Q) {
            setSystemGestureExclusionRects((mForceHideBackArrow || mDisallowBackGesture)
                    ? SYSTEM_GESTURE_EXCLUSION_RECT
                    : Collections.emptyList());
        }
    }

    public SysUiScrim getSysUiScrim() {
        return mSysUiScrim;
    }

    public interface WindowStateListener {

        void onWindowFocusChanged(boolean hasFocus);

        void onWindowVisibilityChanged(int visibility);
    }
}
