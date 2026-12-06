package com.moazy.qablamma;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.text.InputFilter;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.*;
import java.io.*;
import java.net.*;
import java.util.*;

public class MainActivity extends Activity {

  static final String PRICES_URL =
    "https://raw.githubusercontent.com/rafiq-almuslim-app/qabl-ma-tishtri/main/prices.json";
  static final String VERSION_URL =
    "https://raw.githubusercontent.com/rafiq-almuslim-app/qabl-ma-tishtri/main/version.json";
  static final int VERSION_CODE = 4;

  static final int BG = 0xFF0B1220, CARD = 0xFF111C31, LINE = 0xFF1E2B47, AC = 0xFF22D3EE,
                   TX = 0xFFE8EEF8, MU = 0xFF8FA3C4, DARK = 0xFF04222B, WN = 0xFFFBBF24, OK = 0xFF34D399,
                   FIELD = 0xFF0B1424, BEST = 0xFF0F2A3D;

  final List<Core.Ph> all = new ArrayList<Core.Ph>();
  String asof = "";
  String pri = "all";
  final Set<String> favs = new LinkedHashSet<String>();
  SharedPreferences sp;

  EditText budget;
  LinearLayout results, favBox, chipRow, updateBox;
  TextView status;
  float d;

  int dp(int v){ return Math.round(v * d); }

  GradientDrawable box(int color, int radius, int stroke){
    GradientDrawable g = new GradientDrawable();
    g.setColor(color);
    g.setCornerRadius(dp(radius));
    if (stroke != 0) g.setStroke(dp(1), stroke);
    return g;
  }

  TextView tv(String text, int size, int color, boolean bold){
    TextView v = new TextView(this);
    v.setText(text);
    v.setTextSize(size);
    v.setTextColor(color);
    if (bold) v.setTypeface(Typeface.DEFAULT_BOLD);
    v.setTextDirection(View.TEXT_DIRECTION_RTL);
    v.setGravity(Gravity.START);
    return v;
  }

  LinearLayout.LayoutParams lp(int w, int h, int l, int t, int r, int b){
    LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(w, h);
    p.setMargins(dp(l), dp(t), dp(r), dp(b));
    return p;
  }

  @Override protected void onCreate(Bundle state){
    super.onCreate(state);
    try {
      d = getResources().getDisplayMetrics().density;
      sp = getSharedPreferences("qm", MODE_PRIVATE);
      loadPrefs();
      loadData();
      buildUi();
      int saved = sp.getInt("budget", 0);
      if (saved > 0) { budget.setText(String.valueOf(saved)); run(false); }
      else renderFavs();
      refreshRemote();
      checkUpdate();
    } catch (Throwable t) {
      showFallback(t);
    }
  }

  void loadPrefs(){
    try {
      String f = sp.getString("favs", "");
      if (f != null) for (String s : f.split("\\|")) if (!s.isEmpty()) favs.add(s);
      String p = sp.getString("pri", "all");
      if (p != null && !p.isEmpty()) pri = p;
    } catch (Exception ignored) {}
  }

  void savePrefs(){
    StringBuilder sb = new StringBuilder();
    for (String s : favs) sb.append(s).append('|');
    sp.edit().putString("favs", sb.toString()).putString("pri", pri).apply();
  }

  void loadData(){
    String json = null;
    try {
      File f = new File(getFilesDir(), "prices.json");
      if (f.exists()) json = read(new FileInputStream(f));
    } catch (Exception ignored) {}
    Core.Data d1 = Core.parse(json);
    if (d1 == null) {
      try { d1 = Core.parse(read(getAssets().open("prices.json"))); } catch (Exception ignored) {}
    }
    if (d1 != null) { all.clear(); all.addAll(d1.phones); asof = d1.asof; }
  }

  String read(InputStream in) throws IOException {
    ByteArrayOutputStream o = new ByteArrayOutputStream();
    byte[] buf = new byte[8192];
    int n;
    while ((n = in.read(buf)) > 0) o.write(buf, 0, n);
    try { in.close(); } catch (Exception ignored) {}
    return o.toString("UTF-8");
  }

  void refreshRemote(){
    if (PRICES_URL == null || PRICES_URL.isEmpty()) return;
    Thread t = new Thread(new Runnable(){
      public void run(){
        try {
          HttpURLConnection c = (HttpURLConnection) new URL(PRICES_URL).openConnection();
          c.setConnectTimeout(8000);
          c.setReadTimeout(8000);
          c.setRequestProperty("Accept", "application/json");
          if (c.getResponseCode() != 200) return;
          String json = read(c.getInputStream());
          final Core.Data d2 = Core.parse(json);
          if (d2 == null) return;
          try {
            FileOutputStream out = new FileOutputStream(new File(getFilesDir(), "prices.json"));
            out.write(json.getBytes("UTF-8"));
            out.close();
          } catch (Exception ignored) {}
          runOnUiThread(new Runnable(){
            public void run(){
              all.clear();
              all.addAll(d2.phones);
              asof = d2.asof;
              status.setText("الأسعار محدّثة بتاريخ " + asof);
              if (budget.getText().length() > 0) MainActivity.this.run(false);
            }
          });
        } catch (Exception ignored) {}
      }
    });
    t.setDaemon(true);
    t.start();
  }

  void buildUi(){
    ScrollView sv = new ScrollView(this);
    sv.setBackgroundColor(BG);
    sv.setFillViewport(true);
    sv.setOverScrollMode(View.OVER_SCROLL_NEVER);
    sv.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);

    LinearLayout root = new LinearLayout(this);
    root.setOrientation(LinearLayout.VERTICAL);
    root.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
    root.setPadding(dp(16), dp(40), dp(16), dp(32));
    sv.addView(root, new ViewGroup.LayoutParams(-1, -2));

    root.addView(tv("قبل ما تشتري", 28, TX, true), lp(-1, -2, 4, 0, 4, 0));
    root.addView(tv("اكتب ميزانيتك، وهنقولك أحسن موبايل بفلوسك في السوق المصري", 14, MU, false), lp(-1, -2, 4, 6, 4, 8));

    updateBox = new LinearLayout(this);
    updateBox.setOrientation(LinearLayout.VERTICAL);
    root.addView(updateBox, lp(-1, -2, 0, 0, 0, 0));

    LinearLayout card = new LinearLayout(this);
    card.setOrientation(LinearLayout.VERTICAL);
    card.setBackground(box(CARD, 18, LINE));
    card.setPadding(dp(16), dp(16), dp(16), dp(16));
    root.addView(card, lp(-1, -2, 0, 0, 0, 8));

    card.addView(tv("ميزانيتك بالجنيه", 13, MU, false));

    budget = new EditText(this);
    budget.setInputType(InputType.TYPE_CLASS_NUMBER);
    budget.setFilters(new InputFilter[]{ new InputFilter.LengthFilter(9) });
    budget.setHint("مثلاً 12000");
    budget.setHintTextColor(0xFF4C5E80);
    budget.setTextColor(TX);
    budget.setTextSize(26);
    budget.setTypeface(Typeface.DEFAULT_BOLD);
    budget.setBackground(box(FIELD, 14, LINE));
    budget.setPadding(dp(14), dp(10), dp(14), dp(10));
    budget.setGravity(Gravity.START | Gravity.CENTER_VERTICAL);
    budget.setSingleLine(true);
    budget.setImeOptions(EditorInfo.IME_ACTION_DONE);
    budget.setOnEditorActionListener(new TextView.OnEditorActionListener(){
      public boolean onEditorAction(TextView v, int action, android.view.KeyEvent e){ run(true); return true; }
    });
    card.addView(budget, lp(-1, -2, 0, 8, 0, 12));

    card.addView(tv("أهم حاجة عندك", 13, MU, false));

    HorizontalScrollView hs = new HorizontalScrollView(this);
    hs.setHorizontalScrollBarEnabled(false);
    chipRow = new LinearLayout(this);
    chipRow.setOrientation(LinearLayout.HORIZONTAL);
    hs.addView(chipRow, new ViewGroup.LayoutParams(-2, -2));
    card.addView(hs, lp(-1, -2, 0, 8, 0, 12));

    String[][] chips = { {"all","متوازن"}, {"ram","أداء وسرعة"}, {"sto","مساحة كبيرة"}, {"5g","5G"}, {"brand","ماركة موثوقة"} };
    for (String[] c : chips) {
      final String key = c[0];
      TextView t = tv(c[1], 14, TX, false);
      t.setTag(key);
      t.setPadding(dp(14), dp(8), dp(14), dp(8));
      t.setOnClickListener(new View.OnClickListener(){
        public void onClick(View v){
          pri = key;
          savePrefs();
          styleChips();
          if (budget.getText().length() > 0) run(false);
        }
      });
      chipRow.addView(t, lp(-2, -2, 0, 0, 8, 0));
    }
    styleChips();

    Button go = new Button(this);
    go.setText("دلّني");
    go.setTextSize(18);
    go.setTextColor(DARK);
    go.setTypeface(Typeface.DEFAULT_BOLD);
    go.setAllCaps(false);
    go.setBackground(box(AC, 14, 0));
    go.setStateListAnimator(null);
    go.setOnClickListener(new View.OnClickListener(){ public void onClick(View v){ run(true); } });
    card.addView(go, lp(-1, dp(52), 0, 0, 0, 0));

    results = new LinearLayout(this);
    results.setOrientation(LinearLayout.VERTICAL);
    root.addView(results, lp(-1, -2, 0, 8, 0, 0));

    favBox = new LinearLayout(this);
    favBox.setOrientation(LinearLayout.VERTICAL);
    root.addView(favBox, lp(-1, -2, 0, 12, 0, 0));

    LinearLayout statusRow = new LinearLayout(this);
    statusRow.setOrientation(LinearLayout.HORIZONTAL);
    statusRow.setGravity(Gravity.CENTER_VERTICAL);
    status = tv("الأسعار بتاريخ " + asof, 12, OK, false);
    statusRow.addView(status, new LinearLayout.LayoutParams(0, -2, 1f));
    TextView refresh = tv("تحديث الأسعار", 12, AC, true);
    refresh.setPadding(dp(12), dp(6), dp(12), dp(6));
    refresh.setBackground(box(FIELD, 12, LINE));
    refresh.setOnClickListener(new View.OnClickListener(){
      public void onClick(View v){ status.setText("بجيب الأسعار الجديدة…"); refreshRemote(); checkUpdate(); }
    });
    statusRow.addView(refresh);
    root.addView(statusRow, lp(-1, -2, 4, 20, 4, 0));

    root.addView(tv("الأسعار هي أرخص سعر جديد ظاهر عند المتاجر المصرية على مواقع مقارنة الأسعار، وبتتغير كل يوم. اتأكد من السعر والضمان (ضمان الوكيل مش ضمان المحل) في المتجر قبل الدفع. التقييم الداخلي من عندنا وهو تقدير مش مقياس رسمي.",
        12, MU, false), lp(-1, -2, 4, 6, 4, 0));

    setContentView(sv);
  }

  void styleChips(){
    if (chipRow == null) return;
    for (int i = 0; i < chipRow.getChildCount(); i++) {
      View v = chipRow.getChildAt(i);
      if (!(v instanceof TextView)) continue;
      TextView t = (TextView) v;
      boolean on = pri.equals(t.getTag());
      t.setBackground(on ? box(AC, 40, 0) : box(FIELD, 40, LINE));
      t.setTextColor(on ? DARK : TX);
      t.setTypeface(on ? Typeface.DEFAULT_BOLD : Typeface.DEFAULT);
    }
  }

  void run(boolean hideKeyboard){
    if (hideKeyboard) {
      try { ((InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE))
              .hideSoftInputFromWindow(budget.getWindowToken(), 0); } catch (Exception ignored) {}
    }
    results.removeAllViews();
    try { render(); }
    catch (Throwable t) { note("حصلت مشكلة في العرض. جرّب رقم تاني."); }
    try { renderFavs(); } catch (Throwable ignored) {}
  }

  void render(){
    int b = Core.budget(budget.getText().toString());
    if (b == 0) { note("اكتب ميزانيتك الأول، مثلاً 12000."); return; }
    if (b < 0 || b < 1000) { note("اكتب ميزانية صح بالجنيه (من 1000 جنيه وأكثر)."); return; }
    if (all.isEmpty()) { note("بيانات الأسعار مش موجودة على التليفون. أعد تثبيت التطبيق."); return; }

    sp.edit().putInt("budget", b).apply();

    List<Core.Ph> ok = Core.ranked(all, b, pri);
    if (ok.isEmpty()) {
      Core.Ph m = Core.cheapest(all);
      if (m != null) note("مفيش موبايل جديد بالمبلغ ده في الأسعار اللي معانا. أرخص واحد " + m.br + " " + m.m + " بـ " + Core.fmt(m.pr) + " ج.م.");
      return;
    }

    results.addView(tv("أحسن اختيار بميزانيتك", 15, MU, true), lp(-1, -2, 4, 8, 4, 6));
    results.addView(card(ok.get(0), "الأفضل ليك", true));

    if (ok.size() > 1) {
      results.addView(tv("بدائل قريبة", 15, MU, true), lp(-1, -2, 4, 16, 4, 0));
      for (int i = 1; i < Math.min(4, ok.size()); i++) results.addView(card(ok.get(i), null, false));
    }

    Core.Ph nx = Core.nextUp(all, b, pri);
    if (nx != null) {
      TextView t = tv("لو تزود " + Core.fmt(nx.pr - b) + " جنيه: " + nx.br + " " + nx.m + " (" + nx.ram + "/" + nx.sto + " GB) بـ " + Core.fmt(nx.pr) + " ج.م.", 13, MU, false);
      t.setBackground(box(CARD, 18, LINE));
      t.setPadding(dp(16), dp(14), dp(16), dp(14));
      results.addView(t, lp(-1, -2, 0, 12, 0, 0));
    }
  }

  void note(String s){
    TextView t = tv(s, 14, TX, false);
    t.setBackground(box(CARD, 18, LINE));
    t.setPadding(dp(16), dp(14), dp(16), dp(14));
    results.addView(t, lp(-1, -2, 0, 12, 0, 0));
  }

  View card(final Core.Ph p, String tag, boolean best){
    LinearLayout c = new LinearLayout(this);
    c.setOrientation(LinearLayout.VERTICAL);
    c.setBackground(box(best ? BEST : CARD, 18, best ? AC : LINE));
    c.setPadding(dp(16), dp(14), dp(16), dp(14));

    if (tag != null) {
      TextView t = tv(tag, 12, DARK, true);
      t.setBackground(box(AC, 20, 0));
      t.setPadding(dp(10), dp(3), dp(10), dp(3));
      c.addView(t, lp(-2, -2, 0, 0, 0, 8));
    }

    LinearLayout top = new LinearLayout(this);
    top.setOrientation(LinearLayout.HORIZONTAL);
    top.setGravity(Gravity.CENTER_VERTICAL);
    top.addView(tv(p.br + " " + p.m, 19, TX, true), new LinearLayout.LayoutParams(0, -2, 1f));

    final TextView star = tv(favs.contains(p.id()) ? "★" : "☆", 24, favs.contains(p.id()) ? WN : MU, false);
    star.setPadding(dp(10), dp(4), dp(10), dp(4));
    star.setOnClickListener(new View.OnClickListener(){
      public void onClick(View v){
        if (favs.contains(p.id())) favs.remove(p.id()); else favs.add(p.id());
        savePrefs();
        boolean f = favs.contains(p.id());
        star.setText(f ? "★" : "☆");
        star.setTextColor(f ? WN : MU);
        renderFavs();
      }
    });
    top.addView(star);
    c.addView(top);

    c.addView(tv(Core.fmt(p.pr) + " ج.م", 24, AC, true), lp(-2, -2, 0, 4, 0, 0));

    LinearLayout specs = new LinearLayout(this);
    specs.setOrientation(LinearLayout.HORIZONTAL);
    String[] chips = { p.ram + " GB رام", p.sto + " GB تخزين", p.net };
    for (String s : chips) {
      TextView t = tv(s, 13, TX, true);
      t.setBackground(box(FIELD, 10, LINE));
      t.setPadding(dp(10), dp(4), dp(10), dp(4));
      specs.addView(t, lp(-2, -2, 0, 0, 8, 0));
    }
    c.addView(specs, lp(-2, -2, 0, 10, 0, 0));

    c.addView(tv("أرخص سعر: " + p.src, 12, MU, false), lp(-1, -2, 0, 8, 0, 0));

    c.setLayoutParams(lp(-1, -2, 0, 10, 0, 0));
    return c;
  }

  void renderFavs(){
    favBox.removeAllViews();
    List<Core.Ph> f = new ArrayList<Core.Ph>();
    for (Core.Ph p : all) if (favs.contains(p.id())) f.add(p);
    if (f.isEmpty()) return;

    favBox.addView(tv("⭐ المفضلة", 15, MU, true), lp(-1, -2, 4, 8, 4, 6));

    LinearLayout box = new LinearLayout(this);
    box.setOrientation(LinearLayout.VERTICAL);
    box.setBackground(box(CARD, 18, LINE));
    box.setPadding(dp(16), dp(8), dp(16), dp(8));

    for (Core.Ph p : f) {
      LinearLayout row = new LinearLayout(this);
      row.setOrientation(LinearLayout.HORIZONTAL);
      row.setGravity(Gravity.CENTER_VERTICAL);
      row.setPadding(0, dp(10), 0, dp(10));
      row.addView(tv(p.br + " " + p.m + "\n" + p.ram + "/" + p.sto + " GB", 14, TX, true),
                  new LinearLayout.LayoutParams(0, -2, 1f));
      row.addView(tv(Core.fmt(p.pr) + " ج.م", 16, AC, true));
      box.addView(row);
    }
    favBox.addView(box, lp(-1, -2, 0, 0, 0, 0));
  }

  void checkUpdate(){
    if (VERSION_URL == null || VERSION_URL.isEmpty()) return;
    Thread t = new Thread(new Runnable(){
      public void run(){
        try {
          HttpURLConnection c = (HttpURLConnection) new URL(VERSION_URL).openConnection();
          c.setConnectTimeout(8000);
          c.setReadTimeout(8000);
          c.setRequestProperty("Cache-Control", "no-cache");
          if (c.getResponseCode() != 200) return;
          final Core.Upd u = Core.parseVersion(read(c.getInputStream()));
          if (u == null || u.code <= VERSION_CODE) return;
          runOnUiThread(new Runnable(){ public void run(){ renderUpdate(u); } });
        } catch (Exception ignored) {}
      }
    });
    t.setDaemon(true);
    t.start();
  }

  void renderUpdate(final Core.Upd u){
    if (updateBox == null || updateBox.getChildCount() > 0) return;
    LinearLayout b = new LinearLayout(this);
    b.setOrientation(LinearLayout.VERTICAL);
    b.setBackground(box(BEST, 16, AC));
    b.setPadding(dp(14), dp(12), dp(14), dp(12));
    b.addView(tv("في نسخة جديدة من التطبيق" + (u.name.isEmpty() ? "" : " (" + u.name + ")"), 14, TX, true));
    if (!u.notes.isEmpty()) b.addView(tv(u.notes, 12, MU, false), lp(-1, -2, 0, 4, 0, 8));
    TextView go = tv("نزّل التحديث", 14, DARK, true);
    go.setBackground(box(AC, 12, 0));
    go.setPadding(dp(14), dp(8), dp(14), dp(8));
    go.setOnClickListener(new View.OnClickListener(){
      public void onClick(View v){
        try { startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(u.url))); } catch (Exception ignored) {}
      }
    });
    b.addView(go, lp(-2, -2, 0, 4, 0, 0));
    updateBox.addView(b, lp(-1, -2, 0, 0, 0, 10));
  }

  void showFallback(Throwable t){
    LinearLayout l = new LinearLayout(this);
    l.setOrientation(LinearLayout.VERTICAL);
    l.setBackgroundColor(BG);
    l.setPadding(dp(24), dp(48), dp(24), dp(24));
    l.addView(tv("قبل ما تشتري", 24, TX, true));
    l.addView(tv("حصلت مشكلة في التشغيل. اقفل التطبيق وافتحه تاني.", 14, MU, false), lp(-1, -2, 0, 12, 0, 0));
    setContentView(l);
  }
}
