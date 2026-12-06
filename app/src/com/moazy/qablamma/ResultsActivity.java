package com.moazy.qablamma;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.*;

import java.util.*;

public class ResultsActivity extends Activity {

  int budget;
  String pri = "all", sort = "best";
  List<Core.Ph> items = new ArrayList<Core.Ph>();
  LinearLayout listWrap, sortRow, upsellWrap;
  TextView countLine;
  ScrollView sv;

  @Override protected void onCreate(Bundle b){
    super.onCreate(b);
    Ui.init(this);
    setTheme(android.R.style.Theme_DeviceDefault_NoActionBar);
    getWindow().setBackgroundDrawable(new android.graphics.drawable.ColorDrawable(Ui.BG));
    budget = getIntent().getIntExtra("budget", 12000);
    pri = getIntent().getStringExtra("pri");
    if (pri == null) pri = "all";
    try { setContentView(build()); } catch (Throwable t) { android.util.Log.e("qablamma", "build failed", t); setContentView(fallback()); }
    compute();
  }

  View build(){
    sv = new ScrollView(this);
    sv.setBackgroundColor(Ui.BG);
    sv.setVerticalScrollBarEnabled(false);
    sv.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);

    LinearLayout root = Ui.column(this);
    sv.addView(root, new ViewGroup.LayoutParams(-1, -2));

    // top bar
    LinearLayout bar = Ui.row(this);
    bar.setPadding(Ui.dp(16), Ui.dp(30), Ui.dp(16), Ui.dp(6));
    ImageView back = Ui.iconView(this, "back", Ui.TX2, 24);
    back.setOnClickListener(new View.OnClickListener(){ public void onClick(View v){ finish(); } });
    bar.addView(back, Ui.lp(24, 24, 0, 0, 14, 0));
    LinearLayout titles = Ui.column(this);
    titles.addView(Ui.text(this, "أحسن اختيار", 19, Ui.TX, true));
    countLine = Ui.muted(this, "");
    titles.addView(countLine);
    bar.addView(titles, Ui.weight(1));
    root.addView(bar);

    // sort chips
    HorizontalScrollView hs = new HorizontalScrollView(this);
    hs.setHorizontalScrollBarEnabled(false);
    sortRow = Ui.row(this);
    hs.addView(sortRow, new ViewGroup.LayoutParams(-2, -2));
    root.addView(hs, Ui.lp(-1, -2, 16, 10, 16, 0));

    final String[] sk = {"best", "cheap", "power", "space"};
    final String[] sl = {"الأفضل", "الأرخص", "الأقوى", "أكبر مساحة"};
    for (int i = 0; i < sk.length; i++) {
      final String k = sk[i];
      TextView p = Ui.pill(this, sl[i], k.equals(sort), 14);
      p.setTag(k);
      p.setOnClickListener(new View.OnClickListener(){
        public void onClick(View v){
          sort = k;
          for (int j = 0; j < sortRow.getChildCount(); j++) {
            TextView c = (TextView) sortRow.getChildAt(j);
            boolean on = c.getTag().equals(sort);
            c.setBackground(on ? Ui.round(Ui.AC, 14) : Ui.roundStroke(Ui.CARD2, 14, Ui.LINE));
            c.setTextColor(on ? Ui.DARK : Ui.TX2);
            c.setTypeface(Typeface.create("sans-serif", on ? Typeface.BOLD : Typeface.NORMAL));
          }
          compute();
        }
      });
      sortRow.addView(p, Ui.lp(-2, -2, 0, 0, 8, 0));
    }

    listWrap = Ui.column(this);
    root.addView(listWrap, Ui.lp(-1, -2, 16, 12, 16, 0));

    upsellWrap = Ui.column(this);
    root.addView(upsellWrap, Ui.lp(-1, -2, 16, 8, 16, 0));

    LinearLayout foot = Ui.column(this);
    foot.setPadding(Ui.dp(16), Ui.dp(24), Ui.dp(16), Ui.dp(32));
    foot.addView(Ui.text(this, "الأسعار أرخص سعر جديد ظاهر عند المتاجر المصرية، وبتتغير كل يوم. اتأكد من السعر والضمان في المتجر قبل الدفع.",
        11, Ui.MU, false));
    root.addView(foot);
    return sv;
  }

  void compute(){
    Core.Data d = Store.data(this);
    items.clear();
    if (d != null) items = Core.ranked(d.phones, budget, pri, sort);
    countLine.setText(Core.fmt(items.size()) + " موبايل في حدود " + Core.fmt(budget) + " ج.م");
    render();
  }

  void render(){
    listWrap.removeAllViews();
    upsellWrap.removeAllViews();
    Core.Data d = Store.data(this);
    if (d == null) { listWrap.addView(note("الأسعار مش محمّلة. افتح التطبيق تاني.")); return; }

    if (items.isEmpty()) {
      Core.Ph m = Core.cheapest(d.phones);
      if (m != null) {
        listWrap.addView(note("مفيش موبايل جديد بالمبلغ ده. أرخص واحد في السوق " + m.br + " " + m.m + " بـ " + m.priceLabel() + "."));
        listWrap.addView(card(m, null, false));
      }
      return;
    }

    listWrap.addView(Ui.section(this, "الأفضل ليك"), Ui.lp(-1, -2, 2, 4, 2, 8));
    listWrap.addView(card(items.get(0), "الأفضل ليك", true));

    if (items.size() > 1) {
      listWrap.addView(Ui.section(this, "بدائل في نفس الميزانية"), Ui.lp(-1, -2, 2, 18, 2, 8));
      for (int i = 1; i < Math.min(9, items.size()); i++) listWrap.addView(card(items.get(i), null, false));
    }

    Core.Ph nx = Core.nextUp(d.phones, budget, pri);
    if (nx != null) {
      LinearLayout b = Ui.column(this);
      b.setBackground(Ui.gradientStroke(0xFF10243A, Ui.CARD, 18, Ui.LINE));
      b.setPadding(Ui.dp(14), Ui.dp(14), Ui.dp(14), Ui.dp(14));
      b.addView(Ui.text(this, "لو تزود " + Core.fmt(nx.pr - budget) + " جنيه", 13, Ui.WN, true));
      b.addView(Ui.text(this, nx.br + " " + nx.m, 16, Ui.TX, true), Ui.lp(-1, -2, 0, 4, 0, 0));
      b.addView(Ui.muted(this, nx.ram + "/" + nx.sto + " GB · " + nx.net + " · " + nx.priceLabel()), Ui.lp(-1, -2, 0, 2, 0, 0));
      b.setOnClickListener(new View.OnClickListener(){
        public void onClick(View v){
          Intent i = new Intent(ResultsActivity.this, DetailsActivity.class);
          i.putExtra("id", nx.id());
          startActivity(i);
        }
      });
      upsellWrap.addView(b);
    }
  }

  View note(String s){
    TextView t = Ui.body(this, s);
    t.setBackground(Ui.roundStroke(Ui.CARD, 18, Ui.LINE));
    t.setPadding(Ui.dp(16), Ui.dp(16), Ui.dp(16), Ui.dp(16));
    return t;
  }

  View card(final Core.Ph p, String tag, boolean best){
    LinearLayout c = Ui.row(this);
    c.setBackground(Ui.roundStroke(best ? 0xFF12293A : Ui.CARD, 20, best ? Ui.AC : Ui.LINE));
    c.setPadding(Ui.dp(12), Ui.dp(12), Ui.dp(12), Ui.dp(12));

    ImageView art = new ImageView(this);
    Bitmap bm = Ui.art(this, p.art);
    if (bm != null) art.setImageBitmap(bm);
    art.setScaleType(ImageView.ScaleType.FIT_CENTER);
    art.setLayoutParams(new LinearLayout.LayoutParams(Ui.dp(78), Ui.dp(104)));
    c.addView(art, Ui.lp(78, 104, 0, 0, 12, 0));

    LinearLayout info = Ui.column(this);
    if (tag != null) {
      TextView t = Ui.text(this, tag, 11, Ui.DARK, true);
      t.setBackground(Ui.round(Ui.AC, 10));
      t.setPadding(Ui.dp(8), Ui.dp(2), Ui.dp(8), Ui.dp(2));
      info.addView(t, Ui.lp(-2, -2, 0, 0, 0, 4));
    }
    info.addView(Ui.text(this, p.br + " " + p.m, 16, Ui.TX, true));
    info.addView(Ui.text(this, p.priceLabel(), 19, Ui.AC, true), Ui.lp(-1, -2, 0, 2, 0, 2));

    LinearLayout chips = Ui.row(this);
    chips.addView(spec(p.ram + " GB"), Ui.lp(-2, -2, 0, 0, 6, 0));
    chips.addView(spec(p.sto + " GB"), Ui.lp(-2, -2, 0, 0, 6, 0));
    chips.addView(spec(p.net), Ui.lp(-2, -2, 0, 0, 0, 0));
    info.addView(chips, Ui.lp(-1, -2, 0, 4, 0, 0));
    if (!p.store.isEmpty()) info.addView(Ui.muted(this, "أرخص سعر عند " + p.store), Ui.lp(-1, -2, 0, 6, 0, 0));

    c.addView(info, Ui.weight(1));

    final boolean[] fav = { Store.favs(this).contains(p.id()) };
    final ImageView star = Ui.iconView(this, fav[0] ? "star_on" : "star", fav[0] ? Ui.WN : Ui.MU, 22);
    star.setOnClickListener(new View.OnClickListener(){
      public void onClick(View v){
        fav[0] = Store.toggleFav(ResultsActivity.this, p.id());
        star.setImageDrawable(Ui.icon(ResultsActivity.this, fav[0] ? "star_on" : "star", fav[0] ? Ui.WN : Ui.MU));
      }
    });
    c.addView(star, Ui.lp(22, 22, 10, 0, 0, 0));

    c.setOnClickListener(new View.OnClickListener(){
      public void onClick(View v){
        Intent i = new Intent(ResultsActivity.this, DetailsActivity.class);
        i.putExtra("id", p.id());
        startActivity(i);
      }
    });
    c.setLayoutParams(Ui.lp(-1, -2, 0, 0, 0, 10));
    return c;
  }

  TextView spec(String s){
    TextView t = Ui.text(this, s, 11, Ui.TX2, true);
    t.setBackground(Ui.roundStroke(Ui.BG2, 8, Ui.LINE));
    t.setPadding(Ui.dp(8), Ui.dp(3), Ui.dp(8), Ui.dp(3));
    return t;
  }

  View fallback(){
    LinearLayout l = Ui.column(this);
    l.setBackgroundColor(Ui.BG);
    l.setPadding(Ui.dp(24), Ui.dp(60), Ui.dp(24), Ui.dp(24));
    l.addView(Ui.h1(this, "النتائج"));
    l.addView(Ui.body(this, "حصلت مشكلة في العرض. ارجع وجرب تاني."), Ui.lp(-1, -2, 0, 12, 0, 0));
    return l;
  }
}
