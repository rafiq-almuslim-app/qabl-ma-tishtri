package com.moazy.qablamma;

import org.json.*;
import java.util.*;

/** Pure logic: no Android dependencies, so it can be tested on a desktop JVM. */
public final class Core {

  public static final class Ph {
    public String br, m, net, src;
    public int ram, sto, pr, q;
    public String id(){ return br + " " + m; }
  }

  public static final class Data {
    public final List<Ph> phones = new ArrayList<Ph>();
    public String asof = "";
    public boolean ok(){ return phones.size() >= 10; }
  }

  /** Parses a prices file. Returns null when the payload is unusable. */
  public static Data parse(String json){
    if (json == null) return null;
    try {
      JSONObject o = new JSONObject(json);
      JSONArray a = o.getJSONArray("phones");
      Data d = new Data();
      for (int i = 0; i < a.length(); i++) {
        JSONObject j = a.getJSONObject(i);
        Ph p = new Ph();
        p.br  = j.getString("brand");
        p.m   = j.getString("model");
        p.ram = j.getInt("ram");
        p.sto = j.getInt("storage");
        p.pr  = j.getInt("price");
        p.net = j.optString("net", "4G");
        p.q   = j.optInt("q", 5);
        p.src = j.optString("src", "");
        if (p.br.isEmpty() || p.m.isEmpty() || p.pr <= 0) continue;
        d.phones.add(p);
      }
      d.asof = o.optString("asof", "");
      return d.ok() ? d : null;
    } catch (Exception e) {
      return null;
    }
  }

  /** -1 when the text is not a usable budget, 0 when empty. Caps at 9 digits. */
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

  /** Phones at or under the budget, best first. */
  public static List<Ph> ranked(List<Ph> all, final int b, final String pri){
    List<Ph> ok = new ArrayList<Ph>();
    for (Ph p : all) if (p.pr <= b) ok.add(p);
    Collections.sort(ok, new Comparator<Ph>(){
      public int compare(Ph x, Ph y){ return Double.compare(score(y, pri), score(x, pri)); }
    });
    return ok;
  }

  public static Ph cheapest(List<Ph> all){
    Ph m = null;
    for (Ph p : all) if (m == null || p.pr < m.pr) m = p;
    return m;
  }

  /** Best phone just above the budget, up to +20%. */
  public static Ph nextUp(List<Ph> all, int b, String pri){
    Ph nx = null;
    for (Ph p : all) if (p.pr > b && p.pr <= b * 1.2 && (nx == null || score(p, pri) > score(nx, pri))) nx = p;
    return nx;
  }

  public static String fmt(int n){
    return String.format(Locale.US, "%,d", n);
  }

  /** Version/update descriptor served from the repo. Null when unusable. */
  public static final class Upd {
    public int code;
    public String name = "", url = "", notes = "";
  }

  public static Upd parseVersion(String json){
    if (json == null) return null;
    try {
      JSONObject o = new JSONObject(json);
      Upd u = new Upd();
      u.code  = o.getInt("versionCode");
      u.name  = o.optString("versionName", "");
      u.url   = o.optString("apk", "");
      u.notes = o.optString("notes", "");
      if (u.code <= 0 || u.url.isEmpty()) return null;
      if (!u.url.startsWith("https://")) return null;
      return u;
    } catch (Exception e) {
      return null;
    }
  }
}
