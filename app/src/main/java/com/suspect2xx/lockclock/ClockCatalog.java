package com.suspect2xx.lockclock;

import java.util.ArrayList;
import java.util.List;

public final class ClockCatalog {

    public static final String BRAND_ALL = "all";
    public static final String BRAND_PIXEL = "pixel";
    public static final String BRAND_ONEPLUS = "oneplus";
    public static final String BRAND_NOTHING = "nothing";
    public static final String BRAND_HYPEROS = "hyperos";
    public static final String BRAND_IOS = "ios";

    public static final class ClockStyle {
        public final String id;
        public final String brand;
        public final String name;
        public final String subtitle;

        public ClockStyle(String id, String brand, String name, String subtitle) {
            this.id = id;
            this.brand = brand;
            this.name = name;
            this.subtitle = subtitle;
        }
    }

    public static final String[] BRAND_IDS = {
            BRAND_ALL, BRAND_PIXEL, BRAND_ONEPLUS, BRAND_NOTHING, BRAND_HYPEROS, BRAND_IOS
    };

    public static final String[] BRAND_LABELS = {
            "Все", "Pixel", "OnePlus", "Nothing", "HyperOS", "iOS"
    };

    public static final List<ClockStyle> ALL_STYLES = new ArrayList<>();

    static {
        ALL_STYLES.add(new ClockStyle("pixel_dynamic", BRAND_PIXEL, "Dynamic Stacked", "Классический стек"));
        ALL_STYLES.add(new ClockStyle("pixel_overlap", BRAND_PIXEL, "NumOverlap", "Нахлёст цифр"));
        ALL_STYLES.add(new ClockStyle("pixel_inflate", BRAND_PIXEL, "Inflate", "Объёмные пухлые"));
        ALL_STYLES.add(new ClockStyle("pixel_flex", BRAND_PIXEL, "Sans Flex", "Чистый гротеск"));
        ALL_STYLES.add(new ClockStyle("pixel_minimal", BRAND_PIXEL, "Minimal", "Тонкая классика"));

        ALL_STYLES.add(new ClockStyle("oneplus_tall", BRAND_ONEPLUS, "Tall Stretched", "Растянутые вверх"));
        ALL_STYLES.add(new ClockStyle("oneplus_red", BRAND_ONEPLUS, "Never Settle", "Красный акцент «1»"));
        ALL_STYLES.add(new ClockStyle("oneplus_editorial", BRAND_ONEPLUS, "Editorial", "Вертикальная дата"));
        ALL_STYLES.add(new ClockStyle("oneplus_horizon", BRAND_ONEPLUS, "Horizon Wide", "Широкие цифры"));

        ALL_STYLES.add(new ClockStyle("nothing_dot", BRAND_NOTHING, "NDOT Matrix", "Матрица 5×7"));
        ALL_STYLES.add(new ClockStyle("nothing_analog", BRAND_NOTHING, "Analog", "Минимал циферблат"));
        ALL_STYLES.add(new ClockStyle("nothing_transit", BRAND_NOTHING, "Transit", "Стиль метро"));

        ALL_STYLES.add(new ClockStyle("hyper_magazine", BRAND_HYPEROS, "Magazine", "Постерные высокие"));
        ALL_STYLES.add(new ClockStyle("hyper_rhombus", BRAND_HYPEROS, "Rhombus", "Двухцветный блок"));
        ALL_STYLES.add(new ClockStyle("hyper_classic", BRAND_HYPEROS, "Classic Split", "Линия-разделитель"));

        ALL_STYLES.add(new ClockStyle("ios_bold", BRAND_IOS, "iOS Bold", "Крупный жирный"));
        ALL_STYLES.add(new ClockStyle("ios_serif", BRAND_IOS, "iOS Serif", "Элегантная антиква"));
        ALL_STYLES.add(new ClockStyle("ios_glass", BRAND_IOS, "Glass Outline", "Контурные цифры"));
    }

    public static List<ClockStyle> byBrand(String brandId) {
        if (brandId == null || BRAND_ALL.equals(brandId)) {
            return ALL_STYLES;
        }
        List<ClockStyle> out = new ArrayList<>();
        for (ClockStyle s : ALL_STYLES) {
            if (brandId.equals(s.brand)) {
                out.add(s);
            }
        }
        return out;
    }

    public static ClockStyle findById(String id) {
        for (ClockStyle s : ALL_STYLES) {
            if (s.id.equals(id)) {
                return s;
            }
        }
        return ALL_STYLES.get(0);
    }

    public static String brandDisplayName(String brandId) {
        for (int i = 0; i < BRAND_IDS.length; i++) {
            if (BRAND_IDS[i].equals(brandId)) {
                return BRAND_LABELS[i];
            }
        }
        return "Pixel";
    }

    private ClockCatalog() {
    }
}
