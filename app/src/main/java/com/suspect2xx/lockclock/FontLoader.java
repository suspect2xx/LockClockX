package com.suspect2xx.lockclock;

import android.content.Context;
import android.graphics.Typeface;

import java.util.HashMap;
import java.util.Map;

public final class FontLoader {

    public static final String REGULAR = "clean_regular.ttf";
    public static final String BOLD = "clean_bold.ttf";
    public static final String LIGHT = "clean_light.ttf";
    public static final String SERIF = "clean_serif.ttf";

    private static final Map<String, Typeface> CACHE = new HashMap<>();

    private FontLoader() {
    }

    public static Typeface get(Context context, String fileName, boolean useBundled, Typeface fallback) {
        if (!useBundled) {
            return fallback;
        }
        synchronized (CACHE) {
            Typeface cached = CACHE.get(fileName);
            if (cached != null) {
                return cached;
            }
            try {
                Context resCtx = ClockConfig.PACKAGE_NAME.equals(context.getPackageName())
                        ? context
                        : context.createPackageContext(ClockConfig.PACKAGE_NAME, Context.CONTEXT_IGNORE_SECURITY);
                Typeface loaded = Typeface.createFromAsset(resCtx.getAssets(), "fonts/" + fileName);
                if (loaded != null) {
                    CACHE.put(fileName, loaded);
                    return loaded;
                }
            } catch (Throwable ignored) {
            }
        }
        return fallback;
    }
}
