package com.moazy.qablamma;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Typeface;
import android.graphics.drawable.BitmapDrawable;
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
import java.io.InputStream;
import java.util.*;

public class MainActivity extends Activity {

  LinearLayout root, updateBox, favWrap, quickRow;
  EditText budgetField;
  TextView errorLine, statusLine;
  String pri = "all";

  @Override protected void onCreate(Bundle state){
    super.onCreate(state);
    Ui.init(this);
    setTheme(android.R.style.Theme_DeviceDefault_NoActionBar);
    getWindow().setBackgroundDrawable(new android.graphics.drawable.ColorDrawable(Ui.BG));
    pri = Store.priority(this);
    try {
      setContentView(build());
      restore();
      refreshInBackground();
    } catch (Throwable t) {
      android.util.Log.e("qablamma", "build failed", t);
      setContentView(fallback());
    }
  }

  @Override protected void onResume(){
    super.onResume();
    try { renderFavs(); } catch (Throwable ignored) {}
  }

  // ---------------- layout ----------------
  View build(){
    ScrollView sv = new ScrollView(this);
    sv.setBackgroundColor(Ui.BG);
    sv.setFillViewport(true);
    sv.setVerticalScrollBarEnabled(false);
    sv.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);

    root = Ui.column(this);
    sv.addView(root, new ViewGroup.LayoutParams(-1, -2));

    // hero header
    FrameLayout hero = new FrameLayout(this);
    hero.setLayoutParams(new LinearLayout.LayoutParams(-1, Ui.dp(186)));
    ImageView bg = new ImageView(this);
    Bitmap heroBmp = Ui.image(this, "hero.png");
    if (heroBmp != null) {
      bg.setImageBitmap(heroBmp);
      bg.setScaleType(ImageView.ScaleType.CENTER_CROP);
    } else {
      bg.setBackgroundColor(Ui.BG2);
    }
    hero.addView(bg, new FrameLayout.LayoutParams(-1, -1));

    LinearLayout head = Ui.column(this);
    head.setPadding(Ui.dp(20), Ui.dp(30), Ui.dp(20), 0);
    hero.addView(head, new FrameLayout.LayoutParams(-1, -2, Gravity.TOP));

    FrameLayout brand = new FrameLayout(this);
    ImageView mark = new ImageView(this);
    Bitmap ic = Ui.image(this, "icon-512.png");
    if (ic != null) mark.setImageBitmap(ic);
    mark.setScaleType(ImageView.ScaleType.FIT_CENTER);
    brand.addView(mark, new FrameLayout.LayoutParams(Ui.dp(50), Ui.dp(50), Gravity.RIGHT | Gravity.TOP));
    LinearLayout brandText = Ui.column(this);
    brandText.setPadding(0, 0, Ui.dp(62), 0);
    brandText.addView(Ui.text(this, "قبل ما تشتري", 27, Ui.TX, true));
    brandText.addView(Ui.muted(this, "أسعار السوق المصري · محدّثة أولاً بأول"));
    brand.addView(brandText, new FrameLayout.LayoutParams(-1, -2));
    head.addView(brand, Ui.lp(-1, -2, 0, 0, 0, 0));

    root.addView(hero);

    // budget card, pulled up over the hero
    LinearLayout card = Ui.column(this);
    card.setBackground(Ui.gradientStroke(Ui.CARD2, Ui.CARD, 22, Ui.LINE));
    card.setPadding(Ui.dp(16), Ui.dp(16), Ui.dp(16), Ui.dp(16));
    root.addView(card, Ui.lp(-1, -2, 16, -52, 16, 0));

    card.addView(Ui.section(this, "ميزانيتك بالجنيه"));

    LinearLayout field = Ui.row(this);
    field.setBackground(Ui.roundStroke(Ui.BG2, 16, Ui.LINE));
    field.setPadding(Ui.dp(14), Ui.dp(6), Ui.dp(14), Ui.dp(6));
    field.setGravity(Gravity.CENTER_VERTICAL);
    budgetField = new EditText(this);
    budgetField.setInputType(InputType.TYPE_CLASS_NUMBER);
    budgetField.setFilters(new InputFilter[]{ new InputFilter.LengthFilter(7) });
    budgetField.setTextColor(Ui.TX);
    budgetField.setTextSize(30);
    budgetField.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
    budgetField.setGravity(Gravity.CENTER);
    budgetField.setTextDirection(View.TEXT_DIRECTION_LTR);
    budgetField.setBackground(null);
    budgetField.setHint("0000");
    budgetField.setHintTextColor(0xFF3C4E6B);
    budgetField.setSingleLine(true);
    budgetField.setImeOptions(EditorInfo.IME_ACTION_DONE);
    budgetField.setOnEditorActionListener(new TextView.OnEditorActionListener(){
      public boolean onEditorAction(TextView v, int a, android.view.KeyEvent e){ go(); return true; }
    });
    field.addView(budgetField, Ui.weight(1));
    TextView cur = Ui.text(this, "ج.م", 15, Ui.MU, true);
    cur.setPadding(Ui.dp(8), 0, 0, 0);
    field.addView(cur);
    card.addView(field, Ui.lp(-1, -2, 0, 8, 0, 0));

    errorLine = Ui.text(this, "", 12, 0xFFF87171, false);
    errorLine.setVisibility(View.GONE);
    card.addView(errorLine, Ui.lp(-1, -2, 2, 6, 2, 0));

    HorizontalScrollView hs = new HorizontalScrollView(this);
    hs.setHorizontalScrollBarEnabled(false);
    quickRow = Ui.row(this);
    hs.addView(quickRow, new ViewGroup.LayoutParams(-2, -2));
    card.addView(hs, Ui.lp(-1, -2, 0, 10, 0, 0));
    int[] quick = {6000, 8000, 10000, 12000, 15000, 20000, 25000, 30000, 40000, 60000};
    for (int q : quick) {
      final int v = q;
      TextView p = Ui.pill(this, Core.fmt(q), false, 12);
      p.setTextSize(12);
      p.setOnClickListener(new View.OnClickListener(){
        public void onClick(View x){ budgetField.setText(String.valueOf(v)); errorLine.setVisibility(View.GONE); }
      });
      quickRow.addView(p, Ui.lp(-2, -2, 0, 0, 8, 0));
    }

    card.addView(Ui.section(this, "أهم حاجة عندك"), Ui.lp(-1, -2, 0, 18, 0, 0));
    HorizontalScrollView hs2 = new HorizontalScrollView(this);
    hs2.setHorizontalScrollBarEnabled(false);
    final LinearLayout priRow = Ui.row(this);
    hs2.addView(priRow, new ViewGroup.LayoutParams(-2, -2));
    card.addView(hs2, Ui.lp(-1, -2, 0, 8, 0, 0));

    final String[] keys = {"all", "ram", "sto", "5g", "brand"};
    final String[] labels = {"متوازن", "أداء وسرعة", "مساحة كبيرة", "5G", "ماركة موثوقة"};
    for (int i = 0; i < keys.length; i++) {
      final String k = keys[i];
      TextView p = Ui.pill(this, labels[i], k.equals(pri), 14);
      p.setTag(k);
      p.setOnClickListener(new View.OnClickListener(){
        public void onClick(View x){
          pri = k;
          Store.setPriority(MainActivity.this, k);
          for (int j = 0; j < priRow.getChildCount(); j++) {
            TextView c = (TextView) priRow.getChildAt(j);
            boolean on = c.getTag().equals(pri);
            c.setBackground(on ? Ui.round(Ui.AC, 14) : Ui.roundStroke(Ui.CARD2, 14, Ui.LINE));
            c.setTextColor(on ? Ui.DARK : Ui.TX2);
            c.setTypeface(Typeface.create("sans-serif", on ? Typeface.BOLD : Typeface.NORMAL));
          }
        }
      });
      priRow.addView(p, Ui.lp(-2, -2, 0, 0, 8, 0));
    }

    TextView cta = Ui.text(this, "اعرض أحسن اختيار", 17, Ui.DARK, true);
    cta.setGravity(Gravity.CENTER);
    cta.setIncludeFontPadding(false);
    cta.setPadding(0, Ui.dp(17), 0, Ui.dp(17));
    cta.setBackground(Ui.round(Ui.AC, 16));
    cta.setOnClickListener(new View.OnClickListener(){ public void onClick(View v){ go(); } });
    card.addView(cta, Ui.lp(-1, -2, 0, 16, 0, 0));

    // update banner slot
    updateBox = Ui.column(this);
    root.addView(updateBox, Ui.lp(-1, -2, 16, 14, 16, 0));

    // favourites
    favWrap = Ui.column(this);
    root.addView(favWrap, Ui.lp(-1, -2, 16, 8, 16, 0));

    // footer
    LinearLayout foot = Ui.column(this);
    foot.setPadding(Ui.dp(16), Ui.dp(24), Ui.dp(16), Ui.dp(32));
    root.addView(foot);

    LinearLayout statusRow = Ui.row(this);
    statusLine = Ui.muted(this, "");
    statusLine.setMaxLines(1);
    statusLine.setEllipsize(android.text.TextUtils.TruncateAt.END);
    statusRow.addView(statusLine, Ui.weight(1));
    TextView refresh = Ui.text(this, "تحديث الأسعار", 12, Ui.AC, true);
    refresh.setBackground(Ui.roundStroke(Ui.CARD2, 12, Ui.LINE));
    refresh.setPadding(Ui.dp(12), Ui.dp(7), Ui.dp(12), Ui.dp(7));
    refresh.setOnClickListener(new View.OnClickListener(){ public void onClick(View v){ refreshInBackground(); } });
    statusRow.addView(refresh);
    foot.addView(statusRow);

    foot.addView(Ui.text(this, "الأسعار أرخص سعر جديد ظاهر عند المتاجر المصرية على مواقع مقارنة الأسعار (PriceTeq · Faselly · Pricelens · Arkhas Feen)، وبتتغير كل يوم. اتأكد من السعر والضمان (ضمان الوكيل مش ضمان المحل) في المتجر قبل الدفع. التقييم الداخلي تقدير من عندنا مش مقياس رسمي.",
        11, Ui.MU, false), Ui.lp(-1, -2, 0, 14, 0, 0));

    return sv;
  }

  // ---------------- behaviour ----------------
  void restore(){
    int b = Store.lastBudget(this);
    if (b > 0) budgetField.setText(String.valueOf(b));
    Core.Data d = Store.data(this);
    statusLine.setText(d == null ? "الأسعار مش محمّلة" : ("أسعار " + Core.arabicDate(d.asof)));
    renderFavs();
  }

  void go(){
    try { ((InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE)).hideSoftInputFromWindow(budgetField.getWindowToken(), 0); } catch (Exception ignored) {}
    int b = Core.budget(budgetField.getText().toString());
    if (b == 0) { error("اكتب ميزانيتك الأول، مثلاً 12000"); return; }
    if (b < 1000) { error("أقل ميزانية نقدر نساعدك بيها 1000 جنيه"); return; }
    Core.Data d = Store.data(this);
    if (d == null) { error("الأسعار مش محمّلة، اضغط تحديث الأسعار"); return; }
    Store.setLastBudget(this, b);
    Store.setPriority(this, pri);
    Intent i = new Intent(this, ResultsActivity.class);
    i.putExtra("budget", b);
    i.putExtra("pri", pri);
    startActivity(i);
  }

  void error(String s){
    errorLine.setText(s);
    errorLine.setVisibility(View.VISIBLE);
  }

  void renderFavs(){
    if (favWrap == null) return;
    favWrap.removeAllViews();
    Core.Data d = Store.data(this);
    if (d == null) return;
    Set<String> favs = Store.favs(this);
    if (favs.isEmpty()) return;

    LinearLayout head = Ui.row(this);
    head.addView(Ui.section(this, "المفضلة"), Ui.weight(1));
    head.addView(Ui.muted(this, favs.size() + " موبايل"));
    favWrap.addView(head, Ui.lp(-1, -2, 2, 14, 2, 8));

    LinearLayout card = Ui.column(this);
    card.setBackground(Ui.roundStroke(Ui.CARD, 20, Ui.LINE));
    card.setPadding(Ui.dp(8), Ui.dp(4), Ui.dp(8), Ui.dp(4));
    favWrap.addView(card, Ui.lp(-1, -2, 0, 0, 0, 0));

    int n = 0;
    for (final Core.Ph p : d.phones) {
      if (!favs.contains(p.id())) continue;
      if (n++ >= 4) break;
      LinearLayout r = Ui.row(this);
      r.setPadding(Ui.dp(6), Ui.dp(8), Ui.dp(6), Ui.dp(8));
      ImageView a = new ImageView(this);
      Bitmap bm = Ui.art(this, p.art);
      if (bm != null) a.setImageBitmap(bm);
      a.setLayoutParams(new LinearLayout.LayoutParams(Ui.dp(34), Ui.dp(44)));
      a.setScaleType(ImageView.ScaleType.FIT_CENTER);
      r.addView(a, Ui.lp(34, 44, 0, 0, 12, 0));
      LinearLayout t = Ui.column(this);
      t.addView(Ui.text(this, p.br + " " + p.m, 14, Ui.TX, true));
      t.addView(Ui.muted(this, p.ram + "/" + p.sto + " GB · " + p.net));
      r.addView(t, Ui.weight(1));
      r.addView(Ui.text(this, p.priceLabel(), 14, Ui.AC, true));
      r.setOnClickListener(new View.OnClickListener(){
        public void onClick(View v){
          Intent i = new Intent(MainActivity.this, DetailsActivity.class);
          i.putExtra("id", p.id());
          startActivity(i);
        }
      });
      card.addView(r);
    }
  }

  void refreshInBackground(){
    statusLine.setText("بنحدّث الأسعار…");
    Thread t = new Thread(new Runnable(){
      public void run(){
        final Core.Data d = Store.refresh(MainActivity.this);
        final Core.Upd u = Store.checkVersion();
        runOnUiThread(new Runnable(){
          public void run(){
            if (d != null) { statusLine.setText("أسعار " + Core.arabicDate(d.asof)); renderFavs(); }
            else statusLine.setText(Store.data(MainActivity.this) == null ? "الأسعار مش محمّلة" : "مش قادرين نجيب تحديث دلوقتي");
            if (u != null) showUpdate(u);
          }
        });
      }
    });
    t.setDaemon(true);
    t.start();
  }

  void showUpdate(final Core.Upd u){
    if (updateBox.getChildCount() > 0) return;
    LinearLayout b = Ui.column(this);
    b.setBackground(Ui.gradientStroke(0xFF10303C, Ui.CARD, 18, Ui.AC));
    b.setPadding(Ui.dp(14), Ui.dp(12), Ui.dp(14), Ui.dp(12));
    b.addView(Ui.text(this, "في نسخة جديدة من التطبيق" + (u.name.isEmpty() ? "" : " · " + u.name), 14, Ui.TX, true));
    if (!u.notes.isEmpty()) b.addView(Ui.muted(this, u.notes), Ui.lp(-1, -2, 0, 4, 0, 8));
    TextView go = Ui.text(this, "نزّل التحديث", 13, Ui.DARK, true);
    go.setGravity(Gravity.CENTER);
    go.setBackground(Ui.round(Ui.AC, 12));
    go.setPadding(Ui.dp(14), Ui.dp(8), Ui.dp(14), Ui.dp(8));
    go.setOnClickListener(new View.OnClickListener(){
      public void onClick(View v){
        try { startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(u.url))); } catch (Exception ignored) {}
      }
    });
    b.addView(go, Ui.lp(-2, -2, 0, 2, 0, 0));
    updateBox.addView(b);
  }

  View fallback(){
    LinearLayout l = Ui.column(this);
    l.setBackgroundColor(Ui.BG);
    l.setPadding(Ui.dp(24), Ui.dp(60), Ui.dp(24), Ui.dp(24));
    l.addView(Ui.h1(this, "قبل ما تشتري"));
    l.addView(Ui.body(this, "حصلت مشكلة في التشغيل. اقفل التطبيق وافتحه تاني."), Ui.lp(-1, -2, 0, 12, 0, 0));
    return l;
  }
}
