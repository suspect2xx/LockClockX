package com.suspect2xx.lockclock;

import android.app.Activity;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.net.Uri;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.DecelerateInterpolator;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;

import java.util.List;

public final class ConfigActivity extends Activity {

    private static final int BG_PAGE = Color.parseColor("#0D0F12");
    private static final int BG_CARD = Color.parseColor("#181B20");
    private static final int BG_ALT = Color.parseColor("#22262D");
    private static final int BG_NAV = Color.parseColor("#14171B");
    private static final int STROKE = Color.parseColor("#272C35");
    private static final int TEXT_MAIN = Color.parseColor("#F1F3F6");
    private static final int TEXT_SUB = Color.parseColor("#8E95A3");
    private static final int ACCENT_BG = Color.parseColor("#163022");
    private static final int ACCENT_FG = Color.parseColor("#5CE092");

    private static final String[] FOLDER_IDS = {
            ClockCatalog.BRAND_PIXEL,
            ClockCatalog.BRAND_ONEPLUS,
            ClockCatalog.BRAND_NOTHING,
            ClockCatalog.BRAND_HYPEROS,
            ClockCatalog.BRAND_IOS
    };
    private static final String[] FOLDER_TITLES = {
            "Google Pixel",
            "OnePlus",
            "Nothing OS",
            "Xiaomi HyperOS",
            "iOS"
    };

    private static final int[] COLOR_OPTIONS = {
            Color.WHITE,
            Color.parseColor("#EB0028"),
            Color.parseColor("#5CE092"),
            Color.parseColor("#63B3FF"),
            Color.parseColor("#F7C948"),
            Color.parseColor("#C29CFF")
    };

    private static final int[] NAV_ICON_KINDS = {
            NavIconView.ICON_GALLERY,
            NavIconView.ICON_SLIDERS,
            NavIconView.ICON_MODULE
    };
    private static final String[] NAV_LABELS = {"Галерея", "Настройка", "Модуль"};

    private ClockConfig cfg;
    private String openFolderId = null;
    private boolean previewAod = false;

    private View[] pages = new View[3];
    private View[] navPills = new View[3];
    private NavIconView[] navIcons = new NavIconView[3];
    private TextView[] navTexts = new TextView[3];

    private CustomClockView heroClock;
    private FrameLayout heroBox;
    private TextView heroMetaLabel;
    private TextView modeLockBtn;
    private TextView modeAodBtn;

    private LinearLayout galleryContent;

    private View[] colorDots = new View[COLOR_OPTIONS.length];
    private TextView alignCenterBtn;
    private TextView alignLeftBtn;
    private TextView scaleLabel;
    private TextView stretchLabel;
    private TextView infoActiveClock;
    private TextView infoActiveFolder;

    private Typeface uiRegular;
    private Typeface uiBold;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        cfg = ClockConfig.loadFromContext(this);
        uiRegular = FontLoader.get(this, FontLoader.REGULAR, true, Typeface.create("sans-serif", Typeface.NORMAL));
        uiBold = FontLoader.get(this, FontLoader.BOLD, true, Typeface.create("sans-serif-medium", Typeface.BOLD));

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(BG_PAGE);

        root.addView(buildTopBar());

        FrameLayout pageContainer = new FrameLayout(this);
        pages[0] = buildGalleryPage();
        pages[1] = buildCustomizePage();
        pages[2] = buildModulePage();
        for (int i = 0; i < pages.length; i++) {
            pages[i].setVisibility(i == 0 ? View.VISIBLE : View.GONE);
            pageContainer.addView(pages[i], new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        }
        root.addView(pageContainer, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        root.addView(buildBottomNav());
        setContentView(root);

        selectTab(0, false);
        rebuildGalleryContent();
        refreshHeroPreview();
        refreshColorDots();
    }

    private View buildTopBar() {
        LinearLayout top = new LinearLayout(this);
        top.setOrientation(LinearLayout.HORIZONTAL);
        top.setGravity(Gravity.CENTER_VERTICAL);
        top.setPadding(dp(20), dp(18), dp(16), dp(10));

        LinearLayout tCol = new LinearLayout(this);
        tCol.setOrientation(LinearLayout.VERTICAL);
        tCol.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        TextView title = new TextView(this);
        title.setText("LockClockX");
        title.setTextColor(TEXT_MAIN);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 22);
        title.setTypeface(uiBold);
        tCol.addView(title);

        TextView sub = new TextView(this);
        sub.setText("1.0");
        sub.setTextColor(TEXT_SUB);
        sub.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        sub.setTypeface(uiRegular);
        tCol.addView(sub);
        top.addView(tCol);

        TextView applyBtn = new TextView(this);
        applyBtn.setText("Применить");
        applyBtn.setTextColor(Color.parseColor("#0A1F13"));
        applyBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
        applyBtn.setTypeface(uiBold);
        applyBtn.setSingleLine(true);
        applyBtn.setPadding(dp(18), dp(9), dp(18), dp(9));
        applyBtn.setBackground(makeRipple(dp(20), ACCENT_FG, Color.argb(40, 0, 0, 0)));
        applyBtn.setOnClickListener(v -> {
            cfg.saveToContext(this);
            restartSystemUi();
        });
        top.addView(applyBtn);
        return top;
    }

    private View buildGalleryPage() {
        ScrollView scroll = new ScrollView(this);
        scroll.setVerticalScrollBarEnabled(false);

        LinearLayout body = new LinearLayout(this);
        body.setOrientation(LinearLayout.VERTICAL);
        body.setPadding(dp(16), dp(4), dp(16), dp(24));

        LinearLayout prevCard = makeCard();
        prevCard.setPadding(dp(12), dp(12), dp(12), dp(12));

        LinearLayout modeRow = new LinearLayout(this);
        modeRow.setOrientation(LinearLayout.HORIZONTAL);
        modeRow.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams mrLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        mrLp.bottomMargin = dp(8);
        modeRow.setLayoutParams(mrLp);

        heroMetaLabel = new TextView(this);
        heroMetaLabel.setTextColor(TEXT_MAIN);
        heroMetaLabel.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
        heroMetaLabel.setTypeface(uiBold);
        modeRow.addView(heroMetaLabel, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        modeLockBtn = makeMiniPill("Экран");
        modeLockBtn.setOnClickListener(v -> {
            previewAod = false;
            refreshHeroPreview();
        });
        modeRow.addView(modeLockBtn);

        modeAodBtn = makeMiniPill("AOD");
        LinearLayout.LayoutParams maLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        maLp.leftMargin = dp(6);
        modeAodBtn.setLayoutParams(maLp);
        modeAodBtn.setOnClickListener(v -> {
            previewAod = true;
            refreshHeroPreview();
        });
        modeRow.addView(modeAodBtn);
        prevCard.addView(modeRow);

        heroBox = new FrameLayout(this);
        heroBox.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(228)));
        heroClock = new CustomClockView(this, cfg);
        FrameLayout.LayoutParams hcLp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        hcLp.gravity = Gravity.CENTER;
        heroBox.addView(heroClock, hcLp);
        prevCard.addView(heroBox);
        body.addView(prevCard);

        galleryContent = new LinearLayout(this);
        galleryContent.setOrientation(LinearLayout.VERTICAL);
        body.addView(galleryContent);

        scroll.addView(body);
        return scroll;
    }

    private void rebuildGalleryContent() {
        galleryContent.removeAllViews();

        if (openFolderId == null) {
            TextView sec = new TextView(this);
            sec.setText("Папки");
            sec.setTextColor(TEXT_SUB);
            sec.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
            sec.setTypeface(uiBold);
            LinearLayout.LayoutParams sLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            sLp.leftMargin = dp(4);
            sLp.bottomMargin = dp(8);
            galleryContent.addView(sec, sLp);

            LinearLayout folderCard = makeCard();
            folderCard.setPadding(dp(6), dp(6), dp(6), dp(6));

            String activeBrand = ClockCatalog.findById(cfg.style).brand;
            for (int i = 0; i < FOLDER_IDS.length; i++) {
                final String bId = FOLDER_IDS[i];
                final String bTitle = FOLDER_TITLES[i];
                boolean hasActive = bId.equals(activeBrand);

                LinearLayout row = new LinearLayout(this);
                row.setOrientation(LinearLayout.HORIZONTAL);
                row.setGravity(Gravity.CENTER_VERTICAL);
                row.setPadding(dp(12), dp(14), dp(14), dp(14));
                row.setBackground(makeRipple(dp(16), Color.TRANSPARENT, Color.argb(26, 255, 255, 255)));
                row.setClickable(true);
                row.setFocusable(true);
                row.setOnClickListener(v -> {
                    openFolderId = bId;
                    rebuildGalleryContent();
                });

                FrameLayout iconWrap = new FrameLayout(this);
                GradientDrawable iwBg = new GradientDrawable();
                iwBg.setCornerRadius(dp(12));
                iwBg.setColor(hasActive ? ACCENT_BG : BG_ALT);
                iconWrap.setBackground(iwBg);
                NavIconView folderIcon = new NavIconView(this, NavIconView.ICON_FOLDER, hasActive ? ACCENT_FG : TEXT_SUB);
                FrameLayout.LayoutParams fiLp = new FrameLayout.LayoutParams(dp(22), dp(22));
                fiLp.gravity = Gravity.CENTER;
                iconWrap.addView(folderIcon, fiLp);
                LinearLayout.LayoutParams wrapLp = new LinearLayout.LayoutParams(dp(42), dp(42));
                wrapLp.rightMargin = dp(14);
                row.addView(iconWrap, wrapLp);

                LinearLayout txtCol = new LinearLayout(this);
                txtCol.setOrientation(LinearLayout.VERTICAL);
                TextView name = new TextView(this);
                name.setText(bTitle);
                name.setTextColor(TEXT_MAIN);
                name.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15.5f);
                name.setTypeface(uiBold);
                txtCol.addView(name);

                TextView sub = new TextView(this);
                if (hasActive) {
                    sub.setText(ClockCatalog.findById(cfg.style).name);
                    sub.setTextColor(ACCENT_FG);
                } else {
                    sub.setText(ClockCatalog.byBrand(bId).size() + " варианта");
                    sub.setTextColor(TEXT_SUB);
                }
                sub.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
                sub.setTypeface(uiRegular);
                txtCol.addView(sub);
                row.addView(txtCol, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

                TextView arrow = new TextView(this);
                arrow.setText("›");
                arrow.setTextColor(TEXT_SUB);
                arrow.setTextSize(TypedValue.COMPLEX_UNIT_SP, 22);
                arrow.setTypeface(uiRegular);
                row.addView(arrow);

                folderCard.addView(row);
                if (i < FOLDER_IDS.length - 1) {
                    View div = new View(this);
                    div.setBackgroundColor(STROKE);
                    LinearLayout.LayoutParams dLp = new LinearLayout.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT, Math.max(1, dp(1) / 2));
                    dLp.leftMargin = dp(68);
                    dLp.rightMargin = dp(12);
                    folderCard.addView(div, dLp);
                }
            }
            galleryContent.addView(folderCard);
            return;
        }

        // Inside a selected brand folder
        LinearLayout backRow = new LinearLayout(this);
        backRow.setOrientation(LinearLayout.HORIZONTAL);
        backRow.setGravity(Gravity.CENTER_VERTICAL);
        backRow.setPadding(dp(4), dp(2), dp(8), dp(12));
        backRow.setClickable(true);
        backRow.setOnClickListener(v -> {
            openFolderId = null;
            rebuildGalleryContent();
        });

        TextView backArrow = new TextView(this);
        backArrow.setText("←");
        backArrow.setTextColor(ACCENT_FG);
        backArrow.setTextSize(TypedValue.COMPLEX_UNIT_SP, 19);
        backArrow.setTypeface(uiBold);
        backArrow.setPadding(dp(4), dp(2), dp(10), dp(2));
        backRow.addView(backArrow);

        TextView backTitle = new TextView(this);
        backTitle.setText(folderDisplayTitle(openFolderId));
        backTitle.setTextColor(TEXT_MAIN);
        backTitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
        backTitle.setTypeface(uiBold);
        backRow.addView(backTitle);
        galleryContent.addView(backRow);

        List<ClockCatalog.ClockStyle> list = ClockCatalog.byBrand(openFolderId);
        for (int i = 0; i < list.size(); i += 2) {
            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            LinearLayout.LayoutParams rLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            rLp.bottomMargin = dp(10);
            row.setLayoutParams(rLp);

            View leftCard = buildClockTile(list.get(i));
            LinearLayout.LayoutParams lLp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            lLp.rightMargin = dp(5);
            row.addView(leftCard, lLp);

            if (i + 1 < list.size()) {
                View rightCard = buildClockTile(list.get(i + 1));
                LinearLayout.LayoutParams rtLp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
                rtLp.leftMargin = dp(5);
                row.addView(rightCard, rtLp);
            } else {
                LinearLayout.LayoutParams spLp = new LinearLayout.LayoutParams(0, 1, 1f);
                spLp.leftMargin = dp(5);
                row.addView(new View(this), spLp);
            }
            galleryContent.addView(row);
        }
    }

    private String folderDisplayTitle(String brandId) {
        for (int i = 0; i < FOLDER_IDS.length; i++) {
            if (FOLDER_IDS[i].equals(brandId)) {
                return FOLDER_TITLES[i];
            }
        }
        return ClockCatalog.brandDisplayName(brandId);
    }

    private View buildClockTile(ClockCatalog.ClockStyle style) {
        boolean selected = style.id.equals(cfg.style);

        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(10), dp(10), dp(10), dp(11));
        GradientDrawable bg = new GradientDrawable();
        bg.setCornerRadius(dp(18));
        bg.setColor(selected ? ACCENT_BG : BG_CARD);
        bg.setStroke(selected ? dp(2) : dp(1), selected ? ACCENT_FG : STROKE);
        card.setBackground(new RippleDrawable(ColorStateList.valueOf(Color.argb(30, 255, 255, 255)), bg, null));
        card.setClickable(true);
        card.setFocusable(true);

        FrameLayout miniWrap = new FrameLayout(this);
        GradientDrawable mBg = new GradientDrawable();
        mBg.setCornerRadius(dp(12));
        mBg.setColor(Color.parseColor("#0B0D10"));
        miniWrap.setBackground(mBg);

        ClockConfig miniCfg = new ClockConfig();
        miniCfg.style = style.id;
        miniCfg.accentColor = cfg.accentColor;
        miniCfg.is24h = cfg.is24h;
        miniCfg.useBundledFont = cfg.useBundledFont;
        miniCfg.showDate = false;
        miniCfg.showBattery = false;
        CustomClockView mini = new CustomClockView(this, miniCfg);
        mini.setMiniMode(true);
        miniWrap.addView(mini, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(92)));
        card.addView(miniWrap);

        TextView name = new TextView(this);
        name.setText(style.name);
        name.setTextColor(selected ? ACCENT_FG : TEXT_MAIN);
        name.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
        name.setTypeface(uiBold);
        name.setMaxLines(1);
        LinearLayout.LayoutParams nLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        nLp.topMargin = dp(8);
        card.addView(name, nLp);

        TextView sub = new TextView(this);
        sub.setText(style.subtitle);
        sub.setTextColor(TEXT_SUB);
        sub.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
        sub.setTypeface(uiRegular);
        sub.setMaxLines(1);
        card.addView(sub);

        card.setOnClickListener(v -> {
            cfg.style = style.id;
            cfg.saveToContext(this);
            refreshHeroPreview();
            rebuildGalleryContent();
            if (infoActiveClock != null) infoActiveClock.setText(style.name);
            if (infoActiveFolder != null) infoActiveFolder.setText(folderDisplayTitle(style.brand));
        });
        return card;
    }

    private View buildCustomizePage() {
        ScrollView scroll = new ScrollView(this);
        scroll.setVerticalScrollBarEnabled(false);

        LinearLayout body = new LinearLayout(this);
        body.setOrientation(LinearLayout.VERTICAL);
        body.setPadding(dp(16), dp(4), dp(16), dp(26));

        LinearLayout lookCard = makeCard();
        addTitle(lookCard, "Цвет, размер и пропорции");

        LinearLayout colorRow = new LinearLayout(this);
        colorRow.setOrientation(LinearLayout.HORIZONTAL);
        colorRow.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams crLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        crLp.bottomMargin = dp(16);
        colorRow.setLayoutParams(crLp);

        for (int i = 0; i < COLOR_OPTIONS.length; i++) {
            final int color = COLOR_OPTIONS[i];
            View dot = new View(this);
            LinearLayout.LayoutParams dlp = new LinearLayout.LayoutParams(dp(34), dp(34));
            if (i > 0) dlp.leftMargin = dp(12);
            dot.setLayoutParams(dlp);
            dot.setOnClickListener(v -> {
                cfg.accentColor = color;
                cfg.saveToContext(this);
                refreshColorDots();
                refreshHeroPreview();
                if (openFolderId != null) rebuildGalleryContent();
            });
            colorDots[i] = dot;
            colorRow.addView(dot);
        }
        lookCard.addView(colorRow);

        LinearLayout alignRow = new LinearLayout(this);
        alignRow.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams alLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        alLp.bottomMargin = dp(16);
        alignRow.setLayoutParams(alLp);

        alignCenterBtn = makeSegmentBtn("По центру");
        alignCenterBtn.setOnClickListener(v -> {
            cfg.align = ClockConfig.ALIGN_CENTER;
            cfg.saveToContext(this);
            refreshAlignButtons();
            refreshHeroPreview();
        });
        alignRow.addView(alignCenterBtn, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        alignLeftBtn = makeSegmentBtn("Слева");
        LinearLayout.LayoutParams lLp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        lLp.leftMargin = dp(8);
        alignLeftBtn.setOnClickListener(v -> {
            cfg.align = ClockConfig.ALIGN_LEFT;
            cfg.saveToContext(this);
            refreshAlignButtons();
            refreshHeroPreview();
        });
        alignRow.addView(alignLeftBtn, lLp);
        lookCard.addView(alignRow);

        scaleLabel = new TextView(this);
        scaleLabel.setText("Масштаб: " + cfg.scalePercent + "%");
        scaleLabel.setTextColor(TEXT_SUB);
        scaleLabel.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        scaleLabel.setTypeface(uiRegular);
        lookCard.addView(scaleLabel);

        SeekBar sbScale = new SeekBar(this);
        sbScale.setMax(70);
        sbScale.setProgress(Math.max(0, Math.min(70, cfg.scalePercent - 70)));
        sbScale.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override public void onProgressChanged(SeekBar s, int p, boolean u) {
                cfg.scalePercent = 70 + p;
                scaleLabel.setText("Масштаб: " + cfg.scalePercent + "%");
                refreshHeroPreview();
            }
            @Override public void onStartTrackingTouch(SeekBar s) {}
            @Override public void onStopTrackingTouch(SeekBar s) { cfg.saveToContext(ConfigActivity.this); }
        });
        lookCard.addView(sbScale);

        stretchLabel = new TextView(this);
        stretchLabel.setText("Растяжение по высоте: " + cfg.stretchPercent + "%");
        stretchLabel.setTextColor(TEXT_SUB);
        stretchLabel.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        stretchLabel.setTypeface(uiRegular);
        LinearLayout.LayoutParams stLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        stLp.topMargin = dp(10);
        lookCard.addView(stretchLabel, stLp);

        SeekBar sbStretch = new SeekBar(this);
        sbStretch.setMax(85);
        sbStretch.setProgress(Math.max(0, Math.min(85, cfg.stretchPercent - 75)));
        sbStretch.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override public void onProgressChanged(SeekBar s, int p, boolean u) {
                cfg.stretchPercent = 75 + p;
                stretchLabel.setText("Растяжение по высоте: " + cfg.stretchPercent + "%");
                refreshHeroPreview();
            }
            @Override public void onStartTrackingTouch(SeekBar s) {}
            @Override public void onStopTrackingTouch(SeekBar s) { cfg.saveToContext(ConfigActivity.this); }
        });
        lookCard.addView(sbStretch);
        body.addView(lookCard);

        LinearLayout optCard = makeCard();
        addTitle(optCard, "Отображение");
        addSwitch(optCard, "24-часовой формат", cfg.is24h, true, v -> {
            cfg.is24h = v; cfg.saveToContext(this); refreshHeroPreview();
        });
        addSwitch(optCard, "Показывать дату", cfg.showDate, true, v -> {
            cfg.showDate = v; cfg.saveToContext(this); refreshHeroPreview();
        });
        addSwitch(optCard, "Показывать батарею (%)", cfg.showBattery, true, v -> {
            cfg.showBattery = v; cfg.saveToContext(this); refreshHeroPreview();
        });
        addSwitch(optCard, "Сдвиг на AOD (защита OLED)", cfg.aodBurnInShift, true, v -> {
            cfg.aodBurnInShift = v; cfg.saveToContext(this);
        });
        addSwitch(optCard, "Встроенный гладкий шрифт", cfg.useBundledFont, false, v -> {
            cfg.useBundledFont = v;
            cfg.saveToContext(this);
            refreshHeroPreview();
            if (openFolderId != null) rebuildGalleryContent();
        });

        TextView tagLbl = new TextView(this);
        tagLbl.setText("Подпись под часами");
        tagLbl.setTextColor(TEXT_SUB);
        tagLbl.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        tagLbl.setTypeface(uiRegular);
        LinearLayout.LayoutParams tlLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        tlLp.topMargin = dp(10);
        optCard.addView(tagLbl, tlLp);

        EditText etTag = new EditText(this);
        etTag.setHint("Например: Honor 8X");
        etTag.setHintTextColor(Color.parseColor("#5A606D"));
        etTag.setText(cfg.customTag);
        etTag.setTextColor(TEXT_MAIN);
        etTag.setTypeface(uiRegular);
        etTag.setSingleLine(true);
        etTag.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14.5f);
        etTag.setPadding(dp(14), dp(10), dp(14), dp(10));
        GradientDrawable ebg = new GradientDrawable();
        ebg.setColor(BG_ALT);
        ebg.setCornerRadius(dp(12));
        ebg.setStroke(dp(1), STROKE);
        etTag.setBackground(ebg);
        LinearLayout.LayoutParams eLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        eLp.topMargin = dp(5);
        optCard.addView(etTag, eLp);
        etTag.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int a, int b, int c) {}
            @Override public void onTextChanged(CharSequence s, int a, int b, int c) {}
            @Override public void afterTextChanged(Editable s) {
                cfg.customTag = s.toString();
                cfg.saveToContext(ConfigActivity.this);
                refreshHeroPreview();
            }
        });
        body.addView(optCard);

        refreshAlignButtons();
        scroll.addView(body);
        return scroll;
    }

    private View buildModulePage() {
        ScrollView scroll = new ScrollView(this);
        scroll.setVerticalScrollBarEnabled(false);

        LinearLayout body = new LinearLayout(this);
        body.setOrientation(LinearLayout.VERTICAL);
        body.setPadding(dp(16), dp(4), dp(16), dp(26));

        LinearLayout status = new LinearLayout(this);
        status.setOrientation(LinearLayout.HORIZONTAL);
        status.setGravity(Gravity.CENTER_VERTICAL);
        status.setPadding(dp(18), dp(16), dp(18), dp(16));
        GradientDrawable sbg = new GradientDrawable();
        sbg.setColor(ACCENT_BG);
        sbg.setCornerRadius(dp(22));
        status.setBackground(sbg);
        LinearLayout.LayoutParams sLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        sLp.bottomMargin = dp(12);
        status.setLayoutParams(sLp);

        TextView badge = new TextView(this);
        badge.setText("✓");
        badge.setTextColor(Color.parseColor("#0A1F13"));
        badge.setTextSize(TypedValue.COMPLEX_UNIT_SP, 18);
        badge.setTypeface(uiBold);
        badge.setGravity(Gravity.CENTER);
        GradientDrawable bbg = new GradientDrawable();
        bbg.setShape(GradientDrawable.OVAL);
        bbg.setColor(ACCENT_FG);
        badge.setBackground(bbg);
        LinearLayout.LayoutParams bLp = new LinearLayout.LayoutParams(dp(38), dp(38));
        bLp.rightMargin = dp(14);
        status.addView(badge, bLp);

        LinearLayout stCol = new LinearLayout(this);
        stCol.setOrientation(LinearLayout.VERTICAL);
        TextView st1 = new TextView(this);
        st1.setText("Активен");
        st1.setTextColor(ACCENT_FG);
        st1.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
        st1.setTypeface(uiBold);
        stCol.addView(st1);
        TextView st2 = new TextView(this);
        st2.setText("com.android.systemui");
        st2.setTextColor(Color.parseColor("#9DD8B5"));
        st2.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        st2.setTypeface(uiRegular);
        stCol.addView(st2);
        status.addView(stCol);
        body.addView(status);

        ClockCatalog.ClockStyle active = ClockCatalog.findById(cfg.style);
        LinearLayout info = makeCard();
        addTitle(info, "Информация");
        infoActiveFolder = addKV(info, "Папка", folderDisplayTitle(active.brand), true);
        infoActiveClock = addKV(info, "Стиль", active.name, true);
        addKV(info, "Scope", "com.android.systemui", true);
        addKV(info, "Пакет", ClockConfig.PACKAGE_NAME, false);
        body.addView(info);

        LinearLayout about = makeCard();
        addTitle(about, "О программе");
        addKV(about, "Автор", "suspect2xx", true);
        addKV(about, "Версия", "1.0", true);
        TextView ghRow = addKV(about, "GitHub", "github.com/suspect2xx/LockClockX", false);
        ghRow.setTextColor(ACCENT_FG);
        ghRow.setOnClickListener(v -> {
            try {
                Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse("https://github.com/suspect2xx/LockClockX"));
                startActivity(intent);
            } catch (Throwable ignored) {
            }
        });
        body.addView(about);

        LinearLayout restartBtn = new LinearLayout(this);
        restartBtn.setOrientation(LinearLayout.HORIZONTAL);
        restartBtn.setGravity(Gravity.CENTER);
        restartBtn.setPadding(dp(18), dp(14), dp(18), dp(14));
        restartBtn.setBackground(makeRipple(dp(18), ACCENT_FG, Color.argb(40, 0, 0, 0)));
        restartBtn.setClickable(true);
        restartBtn.setFocusable(true);
        restartBtn.setOnClickListener(v -> {
            cfg.saveToContext(this);
            restartSystemUi();
        });

        NavIconView refreshIcon = new NavIconView(this, NavIconView.ICON_REFRESH, Color.parseColor("#0A1F13"));
        LinearLayout.LayoutParams riLp = new LinearLayout.LayoutParams(dp(20), dp(20));
        riLp.rightMargin = dp(8);
        restartBtn.addView(refreshIcon, riLp);

        TextView restartTxt = new TextView(this);
        restartTxt.setText("Перезапустить SystemUI");
        restartTxt.setTextColor(Color.parseColor("#0A1F13"));
        restartTxt.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14.5f);
        restartTxt.setTypeface(uiBold);
        restartTxt.setSingleLine(true);
        restartBtn.addView(restartTxt);
        body.addView(restartBtn);

        scroll.addView(body);
        return scroll;
    }

    private View buildBottomNav() {
        LinearLayout nav = new LinearLayout(this);
        nav.setOrientation(LinearLayout.HORIZONTAL);
        nav.setGravity(Gravity.CENTER_VERTICAL);
        nav.setBackgroundColor(BG_NAV);
        nav.setPadding(dp(8), dp(10), dp(8), dp(12));

        for (int i = 0; i < NAV_LABELS.length; i++) {
            final int idx = i;
            LinearLayout item = new LinearLayout(this);
            item.setOrientation(LinearLayout.VERTICAL);
            item.setGravity(Gravity.CENTER_HORIZONTAL);
            item.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            item.setClickable(true);
            item.setFocusable(true);
            item.setOnClickListener(v -> selectTab(idx, true));

            FrameLayout pill = new FrameLayout(this);
            LinearLayout.LayoutParams pLp = new LinearLayout.LayoutParams(dp(60), dp(32));
            pLp.gravity = Gravity.CENTER_HORIZONTAL;
            pLp.bottomMargin = dp(4);
            pill.setLayoutParams(pLp);

            NavIconView icon = new NavIconView(this, NAV_ICON_KINDS[i], TEXT_SUB);
            FrameLayout.LayoutParams iLp = new FrameLayout.LayoutParams(dp(22), dp(22));
            iLp.gravity = Gravity.CENTER;
            pill.addView(icon, iLp);
            item.addView(pill);

            TextView lbl = new TextView(this);
            lbl.setText(NAV_LABELS[i]);
            lbl.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
            lbl.setTypeface(uiBold);
            lbl.setGravity(Gravity.CENTER);
            lbl.setSingleLine(true);
            lbl.setLayoutParams(new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            item.addView(lbl);

            navPills[i] = pill;
            navIcons[i] = icon;
            navTexts[i] = lbl;
            nav.addView(item);
        }
        return nav;
    }

    private void selectTab(int index, boolean animate) {
        for (int i = 0; i < pages.length; i++) {
            boolean active = i == index;
            if (active) {
                pages[i].setVisibility(View.VISIBLE);
                if (animate) {
                    pages[i].setAlpha(0f);
                    pages[i].setTranslationY(dp(8));
                    pages[i].animate().alpha(1f).translationY(0f)
                            .setDuration(200L).setInterpolator(new DecelerateInterpolator()).start();
                }
            } else {
                pages[i].setVisibility(View.GONE);
            }
            GradientDrawable pBg = new GradientDrawable();
            pBg.setCornerRadius(dp(16));
            pBg.setColor(active ? ACCENT_BG : Color.TRANSPARENT);
            navPills[i].setBackground(pBg);
            navIcons[i].setIconColor(active ? ACCENT_FG : TEXT_SUB);
            navTexts[i].setTextColor(active ? TEXT_MAIN : TEXT_SUB);
        }
    }

    private void refreshHeroPreview() {
        ClockCatalog.ClockStyle st = ClockCatalog.findById(cfg.style);
        heroMetaLabel.setText(folderDisplayTitle(st.brand) + "  •  " + st.name);

        GradientDrawable bg = new GradientDrawable();
        bg.setCornerRadius(dp(20));
        if (previewAod) {
            bg.setColor(Color.BLACK);
            bg.setStroke(dp(1), Color.parseColor("#1E2228"));
        } else {
            bg.setColors(new int[]{Color.parseColor("#1D2B3D"), Color.parseColor("#0D151F")});
            bg.setOrientation(GradientDrawable.Orientation.TOP_BOTTOM);
            bg.setStroke(dp(1), STROKE);
        }
        heroBox.setBackground(bg);

        heroClock.setConfig(cfg);
        heroClock.setDarkAmount(previewAod ? 1f : 0f);
        styleMiniPill(modeLockBtn, !previewAod);
        styleMiniPill(modeAodBtn, previewAod);
    }

    private void refreshAlignButtons() {
        boolean center = !ClockConfig.ALIGN_LEFT.equals(cfg.align);
        styleSegment(alignCenterBtn, center);
        styleSegment(alignLeftBtn, !center);
    }

    private void refreshColorDots() {
        for (int i = 0; i < colorDots.length; i++) {
            boolean active = COLOR_OPTIONS[i] == cfg.accentColor;
            GradientDrawable gd = new GradientDrawable();
            gd.setShape(GradientDrawable.OVAL);
            gd.setColor(COLOR_OPTIONS[i]);
            gd.setStroke(active ? dp(3) : dp(1), active ? ACCENT_FG : STROKE);
            colorDots[i].setBackground(gd);
        }
    }

    private void restartSystemUi() {
        new Thread(() -> {
            boolean ok = false;
            try {
                Process proc = Runtime.getRuntime().exec(new String[]{"su", "-c", "pkill -f com.android.systemui"});
                ok = proc.waitFor() == 0;
            } catch (Throwable ignored) {
            }
            final boolean success = ok;
            runOnUiThread(() -> Toast.makeText(
                    this,
                    success ? "SystemUI перезапущен!" : "Выдайте root в Magisk или перезапустите SystemUI вручную.",
                    Toast.LENGTH_SHORT
            ).show());
        }).start();
    }

    private LinearLayout makeCard() {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(16), dp(14), dp(16), dp(14));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(BG_CARD);
        bg.setCornerRadius(dp(22));
        bg.setStroke(Math.max(1, dp(1) / 2), STROKE);
        card.setBackground(bg);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.bottomMargin = dp(12);
        card.setLayoutParams(lp);
        return card;
    }

    private void addTitle(LinearLayout parent, String text) {
        TextView tv = new TextView(this);
        tv.setText(text);
        tv.setTextColor(TEXT_MAIN);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        tv.setTypeface(uiBold);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.bottomMargin = dp(12);
        parent.addView(tv, lp);
    }

    private TextView addKV(LinearLayout parent, String k, String v, boolean divider) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setPadding(0, dp(10), 0, dp(10));
        TextView kt = new TextView(this);
        kt.setText(k);
        kt.setTextColor(TEXT_SUB);
        kt.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
        kt.setTypeface(uiRegular);
        row.addView(kt, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        TextView vt = new TextView(this);
        vt.setText(v);
        vt.setTextColor(TEXT_MAIN);
        vt.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
        vt.setTypeface(uiBold);
        row.addView(vt);
        parent.addView(row);
        if (divider) {
            View d = new View(this);
            d.setBackgroundColor(STROKE);
            parent.addView(d, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, Math.max(1, dp(1) / 2)));
        }
        return vt;
    }

    private TextView makeMiniPill(String text) {
        TextView tv = new TextView(this);
        tv.setText(text);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        tv.setTypeface(uiBold);
        tv.setPadding(dp(12), dp(5), dp(12), dp(5));
        return tv;
    }

    private void styleMiniPill(TextView tv, boolean active) {
        GradientDrawable gd = new GradientDrawable();
        gd.setCornerRadius(dp(12));
        gd.setColor(active ? ACCENT_BG : BG_ALT);
        gd.setStroke(dp(1), active ? ACCENT_FG : Color.TRANSPARENT);
        tv.setBackground(gd);
        tv.setTextColor(active ? ACCENT_FG : TEXT_SUB);
    }

    private TextView makeSegmentBtn(String text) {
        TextView tv = new TextView(this);
        tv.setText(text);
        tv.setGravity(Gravity.CENTER);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        tv.setTypeface(uiBold);
        tv.setPadding(dp(8), dp(10), dp(8), dp(10));
        return tv;
    }

    private void styleSegment(TextView tv, boolean active) {
        GradientDrawable gd = new GradientDrawable();
        gd.setCornerRadius(dp(12));
        gd.setColor(active ? ACCENT_BG : BG_ALT);
        gd.setStroke(dp(1), active ? ACCENT_FG : STROKE);
        tv.setBackground(gd);
        tv.setTextColor(active ? ACCENT_FG : TEXT_SUB);
    }

    private interface ToggleCb {
        void onChanged(boolean value);
    }

    private void addSwitch(LinearLayout parent, String label, boolean initial, boolean divider, ToggleCb cb) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(0, dp(10), 0, dp(10));

        TextView tv = new TextView(this);
        tv.setText(label);
        tv.setTextColor(TEXT_MAIN);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14.5f);
        tv.setTypeface(uiRegular);
        row.addView(tv, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        final SwitchPill sw = new SwitchPill(this, initial);
        row.addView(sw, new LinearLayout.LayoutParams(dp(48), dp(28)));
        row.setOnClickListener(v -> {
            boolean next = !sw.checked;
            sw.checked = next;
            sw.invalidate();
            cb.onChanged(next);
        });
        parent.addView(row);

        if (divider) {
            View div = new View(this);
            div.setBackgroundColor(STROKE);
            parent.addView(div, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, Math.max(1, dp(1) / 2)));
        }
    }

    private RippleDrawable makeRipple(int radiusPx, int bgColor, int rippleColor) {
        GradientDrawable bg = new GradientDrawable();
        bg.setCornerRadius(radiusPx);
        bg.setColor(bgColor);
        GradientDrawable mask = new GradientDrawable();
        mask.setCornerRadius(radiusPx);
        mask.setColor(Color.WHITE);
        return new RippleDrawable(ColorStateList.valueOf(rippleColor), bg, mask);
    }

    private int dp(int v) {
        return Math.round(TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP, v, getResources().getDisplayMetrics()));
    }

    private static final class SwitchPill extends View {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        boolean checked;

        SwitchPill(android.content.Context ctx, boolean checked) {
            super(ctx);
            this.checked = checked;
        }

        @Override
        protected void onDraw(Canvas canvas) {
            float w = getWidth();
            float h = getHeight();
            float r = h / 2f;
            paint.setColor(checked ? ACCENT_FG : Color.parseColor("#2E333C"));
            canvas.drawRoundRect(0, 0, w, h, r, r, paint);
            float pad = h * 0.14f;
            float tr = checked ? (r - pad) : (r - pad * 1.4f);
            float cx = checked ? (w - r) : r;
            paint.setColor(checked ? Color.parseColor("#0A1F13") : Color.parseColor("#9AA1AE"));
            canvas.drawCircle(cx, r, tr, paint);
        }
    }
}
