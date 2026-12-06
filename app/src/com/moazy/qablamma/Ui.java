package com.moazy.qablamma;

import android.content.Context;
import android.graphics.*;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;

/** Design system: colours, spacing, cards, pills, icons, artwork. */
public final class Ui {

  public static final int BG      = 0xFF070C15;
  public static final int BG2     = 0xFF0B1220;
  public static final int CARD    = 0xFF101B2D;
  public static final int CARD2   = 0xFF152238;
  public static final int LINE    = 0xFF1E2B47;
  public static final int AC      = 0xFF22D3EE;
  public static final int AC_DARK = 0xFF06333D;
  public static final int TX      = 0xFFE9EFF9;
  public static final int TX2     = 0xFFA9BBD6;
  public static final int MU      = 0xFF7E93B4;
  public static final int OK      = 0xFF34D399;
  public static final int WN      = 0xFFFBBF24;
  public static final int DARK    = 0xFF04222B;

  private static float d = 2f;
  private static final Map<String, Bitmap> ARTS = new HashMap<String, Bitmap>();

  public static void init(Context c){
    if (c != null) d = c.getResources().getDisplayMetrics().density;
  }
  public static int dp(float v){ return Math.round(v * d); }

  // ---------- text ----------
  static CharSequence rtlBase(CharSequence t){
    if (t == null) return "";
    for (int i = 0; i < t.length(); i++) {
      char ch = t.charAt(i);
      if (ch >= 0x0600 && ch <= 0x06FF) return "\u200F" + t;
    }
    return t;
  }
  public static TextView text(Context c, CharSequence t, float sp, int color, boolean bold){
    TextView v = new TextView(c);
    v.setText(rtlBase(t));
    v.setTextSize(sp);
    v.setTextColor(color);
    v.setTextDirection(View.TEXT_DIRECTION_RTL);
    v.setGravity(Gravity.START);
    v.setLineSpacing(dp(2), 1f);
    if (bold) v.setTypeface(Typeface.create("sans-serif", Typeface.BOLD));
    return v;
  }
  public static TextView h1(Context c, CharSequence t){ TextView v = text(c, t, 26, TX, true); return v; }
  public static TextView h2(Context c, CharSequence t){ return text(c, t, 18, TX, true); }
  public static TextView body(Context c, CharSequence t){ return text(c, t, 14, TX2, false); }
  public static TextView muted(Context c, CharSequence t){ return text(c, t, 12, MU, false); }
  public static TextView section(Context c, CharSequence t){
    TextView v = text(c, t, 13, MU, true);
    v.setLetterSpacing(0.02f);
    return v;
  }

  // ---------- containers ----------
  public static LinearLayout column(Context c){
    LinearLayout l = new LinearLayout(c);
    l.setOrientation(LinearLayout.VERTICAL);
    l.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
    return l;
  }
  public static LinearLayout row(Context c){
    LinearLayout l = new LinearLayout(c);
    l.setOrientation(LinearLayout.HORIZONTAL);
    l.setGravity(Gravity.CENTER_VERTICAL);
    l.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
    return l;
  }
  static int sz(int v){ return (v == ViewGroup.LayoutParams.MATCH_PARENT || v == ViewGroup.LayoutParams.WRAP_CONTENT) ? v : dp(v); }
  public static LinearLayout.LayoutParams lp(int w, int h, int l, int t, int r, int b){
    LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(sz(w), sz(h));
    p.setMargins(dp(l), dp(t), dp(r), dp(b));
    return p;
  }
  public static LinearLayout.LayoutParams weight(float w){
    return new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, w);
  }

  // ---------- shapes ----------
  public static GradientDrawable round(int color, float radius){
    GradientDrawable g = new GradientDrawable();
    g.setColor(color);
    g.setCornerRadius(dp(radius));
    return g;
  }
  public static GradientDrawable roundStroke(int color, float radius, int stroke){
    GradientDrawable g = round(color, radius);
    g.setStroke(dp(1), stroke);
    return g;
  }
  public static GradientDrawable gradient(int top, int bottom, float radius){
    GradientDrawable g = new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM, new int[]{top, bottom});
    g.setCornerRadius(dp(radius));
    return g;
  }
  public static GradientDrawable gradientStroke(int top, int bottom, float radius, int stroke){
    GradientDrawable g = gradient(top, bottom, radius);
    g.setStroke(dp(1), stroke);
    return g;
  }

  public static LinearLayout card(Context c){
    LinearLayout l = column(c);
    l.setBackground(roundStroke(CARD, 20, LINE));
    l.setPadding(dp(16), dp(16), dp(16), dp(16));
    return l;
  }

  // ---------- pills ----------
  public static TextView pill(Context c, CharSequence label, boolean on, float radius){
    TextView v = text(c, label, 13, on ? DARK : TX2, on);
    v.setBackground(on ? round(AC, radius) : roundStroke(CARD2, radius, LINE));
    v.setPadding(dp(14), dp(8), dp(14), dp(8));
    v.setGravity(Gravity.CENTER);
    return v;
  }

  public static View chipRow(Context c, final String[] keys, final String[] labels, String selected,
                             final String[] out, final Runnable onPick){
    LinearLayout row = row(c);
    row.setGravity(Gravity.CENTER_VERTICAL);
    for (int i = 0; i < keys.length; i++) {
      final int idx = i;
      TextView v = pill(c, labels[i], keys[i].equals(selected), 14);
      v.setOnClickListener(new View.OnClickListener(){
        public void onClick(View view){
          out[0] = keys[idx];
          onPick.run();
        }
      });
      row.addView(v, lp(-2, -2, 0, 0, 8, 0));
    }
    return row;
  }

  // ---------- artwork ----------
  private static final Map<String, Bitmap> IMGS = new HashMap<String, Bitmap>();

  /** Test hook: lets a desktop harness supply a bitmap for an asset name. */
  public static void putImage(String name, Bitmap b){ if (b != null) IMGS.put(name, b); }

  public static Bitmap image(Context c, String path){
    if (path == null || path.isEmpty()) return null;
    Bitmap b = IMGS.get(path);
    if (b != null) return b;
    try {
      InputStream in = c.getAssets().open(path);
      b = BitmapFactory.decodeStream(in);
      in.close();
    } catch (Exception ignored) {}
    if (b != null) IMGS.put(path, b);
    return b;
  }

  public static Bitmap art(Context c, String name){
    String path = "phones/" + (name == null || name.isEmpty() ? "other" : name) + ".png";
    Bitmap b = image(c, path);
    if (b == null) b = image(c, "phones/other.png");
    return b;
  }

  public static ImageView artView(Context c, String name, int heightDp){
    ImageView v = new ImageView(c);
    Bitmap b = art(c, name);
    if (b != null) v.setImageBitmap(b);
    v.setScaleType(ImageView.ScaleType.FIT_CENTER);
    v.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(heightDp)));
    return v;
  }

  // ---------- icons (drawn in code, no resources needed) ----------
  public static BitmapDrawable icon(Context c, String kind, int color){
    int px = Math.max(dp(20), 72);
    Bitmap bmp = Bitmap.createBitmap(px, px, Bitmap.Config.ARGB_8888);
    Canvas cv = new Canvas(bmp);
    cv.scale(px / 24f, px / 24f);
    Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
    p.setColor(color);
    p.setStyle(Paint.Style.STROKE);
    p.setStrokeWidth(1.9f);
    p.setStrokeCap(Paint.Cap.ROUND);
    p.setStrokeJoin(Paint.Join.ROUND);
    Path path = new Path();

    if ("star".equals(kind) || "star_on".equals(kind)) {
      starPath(path, 12f, 12.4f, 9.6f, 4.3f);
      if ("star_on".equals(kind)) { p.setStyle(Paint.Style.FILL); cv.drawPath(path, p); }
      else { p.setStrokeWidth(1.6f); cv.drawPath(path, p); }
    } else if ("back".equals(kind)) {
      path.moveTo(15f, 4.6f); path.lineTo(7.8f, 12f); path.lineTo(15f, 19.4f);
      cv.drawPath(path, p);
    } else if ("screen".equals(kind)) {
      cv.drawRoundRect(5f, 2.4f, 19f, 21.6f, 3.2f, 3.2f, p);
      p.setStyle(Paint.Style.FILL);
      cv.drawRoundRect(11f, 3.9f, 13f, 5f, 0.6f, 0.6f, p);
    } else if ("battery".equals(kind)) {
      cv.drawRoundRect(2.6f, 7.4f, 18.4f, 16.6f, 2.6f, 2.6f, p);
      p.setStyle(Paint.Style.FILL);
      cv.drawRoundRect(19.6f, 10f, 21.6f, 14f, 1f, 1f, p);
      cv.drawRoundRect(5f, 9.6f, 12.4f, 14.4f, 1.2f, 1.2f, p);
    } else if ("camera".equals(kind)) {
      cv.drawRoundRect(2.6f, 6.4f, 21.4f, 19.4f, 3.4f, 3.4f, p);
      cv.drawCircle(12f, 13f, 4.1f, p);
      p.setStyle(Paint.Style.FILL);
      cv.drawRoundRect(8.4f, 3.6f, 12.6f, 6.6f, 1.2f, 1.2f, p);
    } else if ("chip".equals(kind)) {
      cv.drawRoundRect(6.6f, 6.6f, 17.4f, 17.4f, 2.4f, 2.4f, p);
      cv.drawRoundRect(9.8f, 9.8f, 14.2f, 14.2f, 1.2f, 1.2f, p);
      p.setStyle(Paint.Style.FILL);
      float[] pins = {8.6f, 12f, 15.4f};
      for (float v : pins) {
        cv.drawRoundRect(2.6f, v - 0.8f, 6.2f, v + 0.8f, 0.6f, 0.6f, p);
        cv.drawRoundRect(17.8f, v - 0.8f, 21.4f, v + 0.8f, 0.6f, 0.6f, p);
        cv.drawRoundRect(v - 0.8f, 2.6f, v + 0.8f, 6.2f, 0.6f, 0.6f, p);
        cv.drawRoundRect(v - 0.8f, 17.8f, v + 0.8f, 21.4f, 0.6f, 0.6f, p);
      }
    } else if ("net".equals(kind)) {
      p.setStyle(Paint.Style.FILL);
      for (int i = 0; i < 4; i++) {
        float h = 4.4f + i * 4.4f;
        cv.drawRoundRect(2.8f + i * 4.9f, 21f - h, 6.4f + i * 4.9f, 21f, 1f, 1f, p);
      }
    } else if ("refresh".equals(kind)) {
      cv.drawArc(new RectF(3.4f, 3.4f, 20.6f, 20.6f), 35f, 285f, false, p);
      p.setStyle(Paint.Style.FILL);
      path.moveTo(19.4f, 1.6f); path.lineTo(21.8f, 7.4f); path.lineTo(16f, 7f); path.close();
      cv.drawPath(path, p);
    } else if ("check".equals(kind)) {
      path.moveTo(4.4f, 12.6f); path.lineTo(9.4f, 17.6f); path.lineTo(19.6f, 6.6f);
      p.setStrokeWidth(2.2f);
      cv.drawPath(path, p);
    } else if ("wallet".equals(kind)) {
      cv.drawRoundRect(2.8f, 6.2f, 21.2f, 19.4f, 3f, 3f, p);
      p.setStyle(Paint.Style.FILL);
      cv.drawCircle(17.4f, 12.8f, 1.5f, p);
      cv.drawRoundRect(2.8f, 6.2f, 13f, 9f, 2.4f, 2.4f, p);
    } else {
      p.setStyle(Paint.Style.FILL);
      cv.drawCircle(12f, 12f, 4.6f, p);
    }
    return new BitmapDrawable(c.getResources(), bmp);
  }

  static void starPath(Path path, float cx, float cy, float R, float r){
    for (int i = 0; i < 10; i++) {
      double ang = Math.PI / 2 + i * Math.PI / 5;
      float rad = (i % 2 == 0) ? R : r;
      float x = (float) (cx + rad * Math.cos(ang));
      float y = (float) (cy - rad * Math.sin(ang));
      if (i == 0) path.moveTo(x, y); else path.lineTo(x, y);
    }
    path.close();
  }

  public static ImageView iconView(Context c, String kind, int color, int sizeDp){
    ImageView v = new ImageView(c);
    v.setImageDrawable(icon(c, kind, color));
    v.setScaleType(ImageView.ScaleType.FIT_CENTER);
    v.setLayoutParams(new LinearLayout.LayoutParams(dp(sizeDp), dp(sizeDp)));
    return v;
  }

  public static View spacer(Context c, int h){ return new View(c) {{ setLayoutParams(new LinearLayout.LayoutParams(1, dp(h))); }}; }
}
