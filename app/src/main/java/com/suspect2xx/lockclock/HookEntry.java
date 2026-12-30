package com.suspect2xx.lockclock;

import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;

import java.util.WeakHashMap;

import de.robv.android.xposed.IXposedHookLoadPackage;
import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XposedBridge;
import de.robv.android.xposed.XposedHelpers;
import de.robv.android.xposed.callbacks.XC_LoadPackage;

public final class HookEntry implements IXposedHookLoadPackage {

    private static final String TARGET_PKG = "com.android.systemui";
    private static final String CLOCK_SWITCH_CLASS = "com.android.keyguard.KeyguardClockSwitch";
    private static final String TAG_CLOCK = "suspect2xx_lockclock_view";

    private static final WeakHashMap<Object, CustomClockView> CLOCK_MAP = new WeakHashMap<>();

    @Override
    public void handleLoadPackage(XC_LoadPackage.LoadPackageParam lpparam) {
        if (!TARGET_PKG.equals(lpparam.packageName)) {
            return;
        }

        try {
            Class<?> switchCls = XposedHelpers.findClassIfExists(CLOCK_SWITCH_CLASS, lpparam.classLoader);
            if (switchCls == null) {
                XposedBridge.log("LockClockX: KeyguardClockSwitch not found");
                return;
            }

            XposedHelpers.findAndHookMethod(switchCls, "onFinishInflate", new XC_MethodHook() {
                @Override
                protected void afterHookedMethod(MethodHookParam param) {
                    injectClock(param.thisObject);
                }
            });

            hookOptional(switchCls, "setDarkAmount", new Class<?>[]{float.class}, new XC_MethodHook() {
                @Override
                protected void afterHookedMethod(MethodHookParam param) {
                    CustomClockView clock = CLOCK_MAP.get(param.thisObject);
                    if (clock != null && param.args.length > 0 && param.args[0] instanceof Float) {
                        clock.setDarkAmount((Float) param.args[0]);
                    }
                }
            });

            XC_MethodHook refreshHook = new XC_MethodHook() {
                @Override
                protected void afterHookedMethod(MethodHookParam param) {
                    CustomClockView clock = CLOCK_MAP.get(param.thisObject);
                    if (clock == null) {
                        injectClock(param.thisObject);
                        clock = CLOCK_MAP.get(param.thisObject);
                    }
                    hideStockViews(param.thisObject);
                    if (clock != null) {
                        clock.refreshTime();
                    }
                }
            };
            hookOptional(switchCls, "refresh", new Class<?>[0], refreshHook);
            hookOptional(switchCls, "onTimeChanged", new Class<?>[0], refreshHook);
            hookOptional(switchCls, "updateClockColor", new Class<?>[0], refreshHook);

            XposedBridge.log("LockClockX: hooked KeyguardClockSwitch cleanly");
        } catch (Throwable t) {
            XposedBridge.log("LockClockX: hook error: " + t.getMessage());
        }
    }

    private static void hookOptional(Class<?> cls, String name, Class<?>[] params, XC_MethodHook hook) {
        try {
            Object[] args = new Object[params.length + 1];
            System.arraycopy(params, 0, args, 0, params.length);
            args[params.length] = hook;
            XposedHelpers.findAndHookMethod(cls, name, args);
        } catch (Throwable ignored) {
        }
    }

    private static void injectClock(Object clockSwitchObj) {
        try {
            if (!(clockSwitchObj instanceof ViewGroup)) return;
            ViewGroup container = (ViewGroup) clockSwitchObj;

            if (container.findViewWithTag(TAG_CLOCK) != null) {
                hideStockViews(clockSwitchObj);
                return;
            }

            ClockConfig cfg = ClockConfig.loadFromXposed();
            CustomClockView clockView = new CustomClockView(container.getContext(), cfg);
            clockView.setTag(TAG_CLOCK);

            ViewGroup.LayoutParams lp;
            if (container instanceof RelativeLayout) {
                RelativeLayout.LayoutParams rlp = new RelativeLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                rlp.addRule(RelativeLayout.ALIGN_PARENT_TOP);
                lp = rlp;
            } else if (container instanceof LinearLayout) {
                lp = new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            } else {
                lp = new FrameLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            }

            hideStockViews(clockSwitchObj);
            container.addView(clockView, 0, lp);
            CLOCK_MAP.put(clockSwitchObj, clockView);
        } catch (Throwable t) {
            XposedBridge.log("LockClockX: injectClock failed: " + t.getMessage());
        }
    }

    private static void hideStockViews(Object clockSwitchObj) {
        try {
            // Hide known AOSP/PE 11 stock clock fields safely
            String[] fields = {"mClockView", "mClockViewBold", "mDefaultClockView"};
            for (String f : fields) {
                try {
                    Object v = XposedHelpers.getObjectField(clockSwitchObj, f);
                    if (v instanceof View) {
                        View view = (View) v;
                        view.setVisibility(View.GONE);
                        view.setAlpha(0f);
                    }
                } catch (Throwable ignored) {
                }
            }
            // Hide any direct child view whose tag isn't ours and isn't the clock plugin host's custom view
            if (clockSwitchObj instanceof ViewGroup) {
                ViewGroup vg = (ViewGroup) clockSwitchObj;
                for (int i = 0; i < vg.getChildCount(); i++) {
                    View child = vg.getChildAt(i);
                    if (TAG_CLOCK.equals(child.getTag())) continue;
                    String cls = child.getClass().getName();
                    if (cls.contains("TextClock") || cls.contains("DefaultClockController") || cls.contains("KeyguardSlice")) {
                        child.setVisibility(View.GONE);
                        child.setAlpha(0f);
                    }
                }
            }
        } catch (Throwable ignored) {
        }
    }
}
