/*
 * Copyright (C) 2018 The Android Open Source Project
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
package com.android.launcher3.allapps;

import static com.android.launcher3.logging.StatsLogManager.LauncherEvent.LAUNCHER_ALLAPPS_SWIPE_TO_PERSONAL_TAB;
import static com.android.launcher3.logging.StatsLogManager.LauncherEvent.LAUNCHER_ALLAPPS_SWIPE_TO_WORK_TAB;

import android.content.Context;
import android.util.AttributeSet;
import android.view.MotionEvent;

import com.android.launcher3.PagedView;
import com.android.launcher3.views.ActivityContext;
import com.android.launcher3.workprofile.PersonalWorkPagedView;

import app.lawnchair.preferences2.PreferenceManager2;

/**
 * A {@link PagedView} for showing different views for the personal and work profile respectively
 * in the {@link BaseAllAppsContainerView}.
 */
public class AllAppsPagedView extends PersonalWorkPagedView {

    public AllAppsPagedView(Context context) {
        this(context, null);
    }

    public AllAppsPagedView(Context context, AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public AllAppsPagedView(Context context, AttributeSet attrs, int defStyle) {
        super(context, attrs, defStyle);
    }

    // Layzee: whether a sideways swipe on the app grid may page between the
    // Personal and Work profiles is a user setting ("Swipe to switch
    // profile", off by default). One UI switches profiles only through the
    // tab buttons, so with the setting off this pager ignores touch input
    // entirely and lets the app lists handle every gesture. Tab taps are
    // unaffected either way: they switch pages programmatically through
    // snapToPage(). The value is read once at inflation; changing the
    // setting recreates the launcher.
    private boolean mSwipeToSwitchProfile;

    @Override
    protected void onFinishInflate() {
        super.onFinishInflate();
        mSwipeToSwitchProfile = PreferenceManager2.getInstance(getContext())
                .isDrawerSwipeToSwitchProfileEnabled();
    }

    @Override
    public boolean onInterceptTouchEvent(MotionEvent ev) {
        return mSwipeToSwitchProfile && super.onInterceptTouchEvent(ev);
    }

    @Override
    public boolean onTouchEvent(MotionEvent ev) {
        return mSwipeToSwitchProfile && super.onTouchEvent(ev);
    }

    @Override
    protected boolean snapToPageWithVelocity(int whichPage, int velocity) {
        boolean resp = super.snapToPageWithVelocity(whichPage, velocity);
        if (resp && whichPage != mCurrentPage) {
            ActivityContext.lookupContext(getContext()).getStatsLogManager().logger()
                    .log(mCurrentPage < whichPage
                            ? LAUNCHER_ALLAPPS_SWIPE_TO_WORK_TAB
                            : LAUNCHER_ALLAPPS_SWIPE_TO_PERSONAL_TAB);
        }
        return resp;
    }
}
