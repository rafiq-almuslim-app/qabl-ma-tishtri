package com.moazy.qablamma;

import org.json.*;
import java.util.*;

/** All data logic. No Android dependencies, so it can be unit-tested on a desktop JVM. */
public final class Core {

  public static final class Ph {
    public String br, m, net, src, store, art;
    public int ram, sto, pr, q;
    public int stores;          // shops stocking it, 0 when unknown
    public int high;            // highest price seen, 0 when unknown
    public int lw;              // price with local agent warranty, 0 when unknown
    public LinkedHashMap<String,String> specs = new LinkedHashMap<String,String>();
    public String id(){ return br + " " + m; }
    public String priceLabel(){ return fmt(pr) + " ج.م"; }
  }

  public static final class Data {
    public final List<Ph> phones = new ArrayList<Ph>();
    public String asof = "";
    public boolean ok(){ return phones.size() >= 10; }
  }

  public static Data parse(String json){
    if (json == null) return null;
    try {
      JSONObject o = new JSONObject(json);
      JSONArray a = o.getJSONArray("phones");
      Data d = new Data();
      for (int i = 0; i < a.length(); i++) {
        JSONObject j = a.getJSONObject(i);
        Ph p = new Ph();
        p.br     = j.getString("brand").trim();
        p.m      = j.getString("model").trim();
        p.ram    = j.getInt("ram");
        p.sto    = j.getInt("storage");
        p.pr     = j.getInt("price");
        p.net    = j.optString("net", "4G");
        p.q      = j.optInt("q", 5);
        p.src    = j.optString("src", "");
        p.store  = j.optString("store", "");
        p.stores = j.optInt("stores", 0);
        p.high   = j.optInt("high", 0);
        p.lw     = j.optInt("lw", 0);
        p.art    = j.optString("art", "");
        JSONObject sp = j.optJSONObject("specs");
        if (sp != null) {
          Iterator<String> it = sp.keys();
          while (it.hasNext()) { String k = it.next(); p.specs.put(k, sp.optString(k, "")); }
        }
        if (p.br.isEmpty() || p.m.isEmpty() || p.pr <= 0) continue;
        if (p.art.isEmpty()) p.art = artFor(p.br);
        d.phones.add(p);
      }
      d.asof = o.optString("asof", "");
      return d.ok() ? d : null;
    } catch (Exception e) {
      return null;
    }
  }

  public static String artFor(String brand){
    String b = brand.toLowerCase(Locale.US);
    if (b.contains("apple") || b.contains("iphone")) return "apple";
    if (b.contains("samsung")) return "samsung";
    if (b.contains("xiaomi") || b.contains("redmi") || b.contains("poco")) return "xiaomi";
    if (b.contains("oppo")) return "oppo";
    if (b.contains("honor")) return "honor";
    if (b.contains("vivo")) return "vivo";
    if (b.contains("realme")) return "realme";
    if (b.contains("infinix")) return "infinix";
    if (b.contains("tecno")) return "tecno";
    if (b.contains("itel")) return "itel";
    return "other";
  }

  /** -1 when the text is not a usable budget, 0 when empty. */
  public static int budget(String s){
    if (s == null) return 0;
    s = s.trim();
    if (s.isEmpty()) return 0;
    if (s.length() > 9) return -1;
    for (int i = 0; i < s.length(); i++) if (!Character.isDigit(s.charAt(i))) return -1;
    try { return Integer.parseInt(s); } catch (Exception e) { return -1; }
  }

  static double brand(String br){
    if (br.equals("Samsung") || br.equals("Apple")) return 2;
    if (br.equals("Xiaomi") || br.equals("Oppo") || br.equals("Honor") || br.equals("Vivo")) return 1;
    if (br.equals("Realme")) return 0.5;
    if (br.equals("Itel")) return -1;
    return 0;
  }

  public static double score(Ph p, String pri){
    double s = p.q * 10 + (Math.log(p.ram) / Math.log(2)) * 6 + (Math.log(p.sto) / Math.log(2)) * 4;
    if ("ram".equals(pri)) s += p.ram * 4;
    if ("sto".equals(pri)) s += p.sto / 8.0;
    if ("5g".equals(pri) && "5G".equals(p.net)) s += 25;
    if ("brand".equals(pri)) s += brand(p.br) * 12;
    return s;
  }

  /** sort: best | cheap | power | space */
  public static List<Ph> ranked(List<Ph> all, final int b, final String pri, final String sort){
    List<Ph> ok = new ArrayList<Ph>();
    for (Ph p : all) if (p.pr <= b) ok.add(p);
    Collections.sort(ok, new Comparator<Ph>(){
      public int compare(Ph x, Ph y){
        if ("cheap".equals(sort)) return Integer.compare(x.pr, y.pr);
        if ("power".equals(sort)) return Double.compare(y.q * 10 + y.ram * 3, x.q * 10 + x.ram * 3);
        if ("space".equals(sort)) return Integer.compare(y.sto, x.sto);
        return Double.compare(score(y, pri), score(x, pri));
      }
    });
    return ok;
  }

  public static List<Ph> ranked(List<Ph> all, int b, String pri){ return ranked(all, b, pri, "best"); }

  public static Ph cheapest(List<Ph> all){
    Ph m = null;
    for (Ph p : all) if (m == null || p.pr < m.pr) m = p;
    return m;
  }

  public static Ph nextUp(List<Ph> all, int b, String pri){
    Ph nx = null;
    for (Ph p : all) if (p.pr > b && p.pr <= b * 1.2 && (nx == null || score(p, pri) > score(nx, pri))) nx = p;
    return nx;
  }

  public static Ph find(List<Ph> all, String id){
    for (Ph p : all) if (p.id().equals(id)) return p;
    return null;
  }

  public static final class Upd { public int code; public String name = "", url = "", notes = ""; }

  public static Upd parseVersion(String json){
    if (json == null) return null;
    try {
      JSONObject o = new JSONObject(json);
      Upd u = new Upd();
      u.code  = o.getInt("versionCode");
      u.name  = o.optString("versionName", "");
      u.url   = o.optString("apk", "");
      u.notes = o.optString("notes", "");
      if (u.code <= 0 || u.url.isEmpty() || !u.url.startsWith("https://")) return null;
      return u;
    } catch (Exception e) {
      return null;
    }
  }

  static final String[] MONTHS = {"يناير","فبراير","مارس","أبريل","مايو","يونيو","يوليو","أغسطس","سبتمبر","أكتوبر","نوفمبر","ديسمبر"};

  /** "2026-12-05" -> "5 ديسمبر 2026" */
  public static String arabicDate(String iso){
    try {
      String[] p = iso.trim().split("-");
      int y = Integer.parseInt(p[0]), m = Integer.parseInt(p[1]), d = Integer.parseInt(p[2]);
      return d + " " + MONTHS[(m - 1 + 12) % 12] + " " + y;
    } catch (Exception e) {
      return iso == null ? "" : iso;
    }
  }

  public static String fmt(int n){ return String.format(Locale.US, "%,d", n); }
}
