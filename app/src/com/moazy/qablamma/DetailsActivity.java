package com.moazy.qablamma;

import android.app.Activity;
import android.graphics.Bitmap;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.*;

import java.util.*;

public class DetailsActivity extends Activity {

  Core.Ph p;
  ImageView star;
  LinearLayout root;

  @Override protected void onCreate(Bundle b){
    super.onCreate(b);
    Ui.init(this);
    setTheme(android.R.style.Theme_DeviceDefault_NoActionBar);
    getWindow().setBackgroundDrawable(new android.graphics.drawable.ColorDrawable(Ui.BG));
    Core.Data d = Store.data(this);
    String id = getIntent().getStringExtra("id");
    if (d != null) p = Core.find(d.phones, id);
    try { setContentView(build()); } catch (Throwable t) { android.util.Log.e("qablamma", "build failed", t); setContentView(fallback()); }
  }

  View build(){
    ScrollView sv = new ScrollView(this);
    sv.setBackgroundColor(Ui.BG);
    sv.setVerticalScrollBarEnabled(false);
    sv.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
    root = Ui.column(this);
    sv.addView(root, new ViewGroup.LayoutParams(-1, -2));

    LinearLayout bar = Ui.row(this);
    bar.setPadding(Ui.dp(16), Ui.dp(30), Ui.dp(16), Ui.dp(4));
    ImageView back = Ui.iconView(this, "back", Ui.TX2, 24);
    back.setOnClickListener(new View.OnClickListener(){ public void onClick(View v){ finish(); } });
    bar.addView(back, Ui.lp(24, 24, 0, 0, 12, 0));
    bar.addView(Ui.text(this, "تفاصيل الموبايل", 17, Ui.TX, true), Ui.weight(1));
    root.addView(bar);

    if (p == null) {
      root.addView(Ui.body(this, "الموبايل ده مش موجود في قاعدة الأسعار الحالية."), Ui.lp(-1, -2, 16, 20, 16, 0));
      return sv;
    }

    FrameLayout hero = new FrameLayout(this);
    hero.setBackground(Ui.gradient(0xFF16283E, Ui.BG, 24));
    Bitmap bm = Ui.art(this, p.art);
    ImageView art = new ImageView(this);
    if (bm != null) art.setImageBitmap(bm);
    art.setScaleType(ImageView.ScaleType.FIT_CENTER);
    hero.addView(art, new FrameLayout.LayoutParams(Ui.dp(156), Ui.dp(198), Gravity.CENTER));
    root.addView(hero, Ui.lp(-1, 214, 16, 12, 16, 0));

    final boolean[] fav = { Store.favs(this).contains(p.id()) };
    star = Ui.iconView(this, fav[0] ? "star_on" : "star", fav[0] ? Ui.WN : Ui.TX2, 24);
    FrameLayout.LayoutParams slp = new FrameLayout.LayoutParams(Ui.dp(24), Ui.dp(24), Gravity.TOP | Gravity.END);
    slp.setMargins(0, Ui.dp(14), Ui.dp(14), 0);
    star.setLayoutParams(slp);
    star.setOnClickListener(new View.OnClickListener(){
      public void onClick(View v){
        fav[0] = Store.toggleFav(DetailsActivity.this, p.id());
        star.setImageDrawable(Ui.icon(DetailsActivity.this, fav[0] ? "star_on" : "star", fav[0] ? Ui.WN : Ui.TX2));
      }
    });
    hero.addView(star);

    LinearLayout head = Ui.column(this);
    head.setBackground(Ui.roundStroke(Ui.CARD, 20, Ui.LINE));
    head.setPadding(Ui.dp(16), Ui.dp(16), Ui.dp(16), Ui.dp(16));
    root.addView(head, Ui.lp(-1, -2, 16, 10, 16, 0));

    head.addView(Ui.muted(this, p.br));
    head.addView(Ui.text(this, p.m, 21, Ui.TX, true), Ui.lp(-1, -2, 0, 2, 0, 0));

    LinearLayout priceRow = Ui.row(this);
    priceRow.addView(Ui.text(this, Core.fmt(p.pr), 30, Ui.AC, true));
    TextView cur = Ui.text(this, "ج.م", 15, Ui.MU, true);
    cur.setPadding(Ui.dp(6), Ui.dp(8), 0, 0);
    priceRow.addView(cur);
    head.addView(priceRow, Ui.lp(-1, -2, 0, 8, 0, 0));

    if (!p.store.isEmpty()) head.addView(Ui.body(this, "أرخص سعر عند " + p.store), Ui.lp(-1, -2, 0, 2, 0, 0));
    String extra = "";
    if (p.stores > 0) extra += p.stores + " متجر بيوفروه";
    if (p.high > p.pr) extra += (extra.isEmpty() ? "" : " · ") + "أعلى سعر في السوق " + Core.fmt(p.high) + " ج.م";
    if (!extra.isEmpty()) head.addView(Ui.muted(this, extra), Ui.lp(-1, -2, 0, 6, 0, 0));
    if (p.lw > p.pr) head.addView(Ui.muted(this, "بضمان الوكيل: " + Core.fmt(p.lw) + " ج.م"), Ui.lp(-1, -2, 0, 2, 0, 0));

    root.addView(Ui.section(this, "المواصفات"), Ui.lp(-1, -2, 20, 18, 20, 8));
    LinearLayout specs = Ui.column(this);
    specs.setBackground(Ui.roundStroke(Ui.CARD, 20, Ui.LINE));
    specs.setPadding(Ui.dp(6), Ui.dp(6), Ui.dp(6), Ui.dp(6));
    root.addView(specs, Ui.lp(-1, -2, 16, 0, 16, 0));

    addSpec(specs, "chip", "الرام", p.ram + " جيجا");
    addSpec(specs, "screen", "التخزين", p.sto + " جيجا");
    addSpec(specs, "net", "الشبكة", p.net);
    if (p.specs.containsKey("screen"))  addSpec(specs, "screen", "الشاشة", p.specs.get("screen"));
    if (p.specs.containsKey("battery")) addSpec(specs, "battery", "البطارية", p.specs.get("battery"));
    if (p.specs.containsKey("camera"))  addSpec(specs, "camera", "الكاميرا", p.specs.get("camera"));
    if (p.specs.containsKey("chipset")) addSpec(specs, "chip", "المعالج", p.specs.get("chipset"));
    if (p.specs.containsKey("os"))      addSpec(specs, "check", "النظام", p.specs.get("os"));
    if (p.specs.isEmpty()) {
      TextView t = Ui.muted(this, "المواصفات التفصيلية (الشاشة والبطارية والكاميرا) لسه بنجمعها للموديل ده. اللي فوق مؤكد من بيانات المتاجر.");
      t.setPadding(Ui.dp(10), Ui.dp(10), Ui.dp(10), Ui.dp(10));
      specs.addView(t);
    }

    root.addView(Ui.section(this, "تقييمنا"), Ui.lp(-1, -2, 20, 18, 20, 8));
    LinearLayout scoreCard = Ui.column(this);
    scoreCard.setBackground(Ui.roundStroke(Ui.CARD, 20, Ui.LINE));
    scoreCard.setPadding(Ui.dp(16), Ui.dp(14), Ui.dp(16), Ui.dp(14));
    root.addView(scoreCard, Ui.lp(-1, -2, 16, 0, 16, 0));
    LinearLayout stars = Ui.row(this);
    for (int i = 1; i <= 10; i++) {
      ImageView s = Ui.iconView(this, i <= p.q ? "star_on" : "star", i <= p.q ? Ui.WN : 0xFF2A3A55, 15);
      stars.addView(s, Ui.lp(15, 15, 0, 0, 3, 0));
    }
    scoreCard.addView(stars);
    scoreCard.addView(Ui.muted(this, p.q + " من 10 · تقدير من عندنا على الأداء والرام والتخزين والسعر، مش مقياس رسمي."), Ui.lp(-1, -2, 0, 8, 0, 0));

    root.addView(Ui.section(this, "مصدر السعر"), Ui.lp(-1, -2, 20, 18, 20, 8));
    LinearLayout src = Ui.column(this);
    src.setBackground(Ui.roundStroke(Ui.CARD, 20, Ui.LINE));
    src.setPadding(Ui.dp(16), Ui.dp(14), Ui.dp(16), Ui.dp(14));
    root.addView(src, Ui.lp(-1, -2, 16, 0, 16, 0));
    Core.Data d = Store.data(this);
    src.addView(Ui.body(this, p.src.isEmpty() ? "مواقع مقارنة الأسعار المصرية" : p.src));
    if (d != null) src.addView(Ui.muted(this, "تاريخ الأسعار: " + Core.arabicDate(d.asof)), Ui.lp(-1, -2, 0, 4, 0, 0));
    src.addView(Ui.muted(this, "السعر بيتغير كل يوم. اتأكد من السعر والضمان في المتجر قبل الدفع."), Ui.lp(-1, -2, 0, 6, 0, 0));

    root.addView(Ui.muted(this, " "), Ui.lp(-1, 40, 0, 0, 0, 0));
    return sv;
  }

  void addSpec(LinearLayout parent, String icon, String label, String value){
    LinearLayout r = Ui.row(this);
    r.setPadding(Ui.dp(12), Ui.dp(11), Ui.dp(12), Ui.dp(11));
    r.setGravity(Gravity.CENTER_VERTICAL);
    r.addView(Ui.iconView(this, icon, Ui.AC, 18), Ui.lp(18, 18, 0, 0, 10, 0));
    r.addView(Ui.text(this, label, 13, Ui.MU, false), Ui.lp(-2, -2, 0, 0, 10, 0));
    View spacer = new View(this);
    r.addView(spacer, new LinearLayout.LayoutParams(0, 1, 1f));
    r.addView(Ui.text(this, value, 14, Ui.TX, true), Ui.lp(-2, -2, 0, 0, 0, 0));
    parent.addView(r);
  }

  View fallback(){
    LinearLayout l = Ui.column(this);
    l.setBackgroundColor(Ui.BG);
    l.setPadding(Ui.dp(24), Ui.dp(60), Ui.dp(24), Ui.dp(24));
    l.addView(Ui.h1(this, "تفاصيل الموبايل"));
    l.addView(Ui.body(this, "حصلت مشكلة في العرض. ارجع وجرب تاني."), Ui.lp(-1, -2, 0, 12, 0, 0));
    return l;
  }
}
