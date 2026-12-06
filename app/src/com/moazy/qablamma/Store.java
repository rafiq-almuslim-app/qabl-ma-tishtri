package com.moazy.qablamma;

import android.content.Context;
import android.content.SharedPreferences;
import java.io.*;
import java.net.*;
import java.util.*;

/** Loads and caches the price database and remembers the user's choices. */
public final class Store {

  public static final String PRICES_URL =
      "https://raw.githubusercontent.com/rafiq-almuslim-app/qabl-ma-tishtri/main/prices.json";
  public static final String VERSION_URL =
      "https://raw.githubusercontent.com/rafiq-almuslim-app/qabl-ma-tishtri/main/version.json";
  public static final int VERSION_CODE = 6;
  public static final String VERSION_NAME = "2.0";

  private static Core.Data cache;

  public static SharedPreferences prefs(Context c){ return c.getSharedPreferences("qm", Context.MODE_PRIVATE); }

  public static Core.Data data(Context c){
    if (cache != null && cache.ok()) return cache;
    String json = null;
    try {
      File f = new File(c.getFilesDir(), "prices.json");
      if (f.exists()) json = read(new FileInputStream(f));
    } catch (Exception ignored) {}
    Core.Data d = Core.parse(json);
    if (d == null) {
      try { d = Core.parse(read(c.getAssets().open("prices.json"))); } catch (Exception ignored) {}
    }
    if (d != null) cache = d;
    return cache;
  }

  public static String read(InputStream in) throws IOException {
    ByteArrayOutputStream o = new ByteArrayOutputStream();
    byte[] buf = new byte[8192];
    int n;
    while ((n = in.read(buf)) > 0) o.write(buf, 0, n);
    try { in.close(); } catch (Exception ignored) {}
    return o.toString("UTF-8");
  }

  /** Downloads a fresh price file. Returns the new data, or null when nothing usable arrived. */
  public static Core.Data refresh(Context c){
    try {
      HttpURLConnection conn = (HttpURLConnection) new URL(PRICES_URL).openConnection();
      conn.setConnectTimeout(9000);
      conn.setReadTimeout(9000);
      conn.setRequestProperty("Cache-Control", "no-cache");
      if (conn.getResponseCode() != 200) return null;
      String json = read(conn.getInputStream());
      Core.Data d = Core.parse(json);
      if (d == null) return null;
      FileOutputStream out = new FileOutputStream(new File(c.getFilesDir(), "prices.json"));
      out.write(json.getBytes("UTF-8"));
      out.close();
      cache = d;
      return d;
    } catch (Exception e) {
      return null;
    }
  }

  public static Core.Upd checkVersion(){
    try {
      HttpURLConnection conn = (HttpURLConnection) new URL(VERSION_URL).openConnection();
      conn.setConnectTimeout(9000);
      conn.setReadTimeout(9000);
      conn.setRequestProperty("Cache-Control", "no-cache");
      if (conn.getResponseCode() != 200) return null;
      Core.Upd u = Core.parseVersion(read(conn.getInputStream()));
      return (u != null && u.code > VERSION_CODE) ? u : null;
    } catch (Exception e) {
      return null;
    }
  }

  // ---- favourites ----
  public static Set<String> favs(Context c){
    Set<String> s = new LinkedHashSet<String>();
    String raw = prefs(c).getString("favs", "");
    if (raw != null) for (String x : raw.split("\\|")) if (!x.isEmpty()) s.add(x);
    return s;
  }
  public static void setFavs(Context c, Set<String> s){
    StringBuilder sb = new StringBuilder();
    for (String x : s) sb.append(x).append('|');
    prefs(c).edit().putString("favs", sb.toString()).apply();
  }
  public static boolean toggleFav(Context c, String id){
    Set<String> s = favs(c);
    if (s.contains(id)) s.remove(id); else s.add(id);
    setFavs(c, s);
    return s.contains(id);
  }

  public static int lastBudget(Context c){ return prefs(c).getInt("budget", 0); }
  public static void setLastBudget(Context c, int b){ prefs(c).edit().putInt("budget", b).apply(); }
  public static String priority(Context c){
    String p = prefs(c).getString("pri", "all");
    return (p == null || p.isEmpty()) ? "all" : p;
  }
  public static void setPriority(Context c, String p){ prefs(c).edit().putString("pri", p).apply(); }
}
