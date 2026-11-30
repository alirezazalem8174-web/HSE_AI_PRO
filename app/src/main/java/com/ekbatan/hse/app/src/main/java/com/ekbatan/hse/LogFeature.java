package com.ekbatan.hse;

import android.content.SharedPreferences;
import android.view.View;
import android.widget.*;
import com.ekbatan.hse.ui.HseFeature;
import org.json.JSONArray;
import org.json.JSONObject;

/** فرم و دفترچه ثبت عمومی (مجوز کار، جلسه ایمنی، PPE، مشاهدات و ...) با خروجی PDF. */
public final class LogFeature implements HseFeature {
    private final MainActivity host;
    private final String key, title, desc, prefix;
    private final String[] fields, statuses;
    private LinearLayout listBox;

    public LogFeature(MainActivity host, String key, String title, String desc, String prefix, String[] fields, String[] statuses) {
        if (host == null) throw new IllegalArgumentException("host == null");
        this.host = host; this.key = key; this.title = title; this.desc = desc; this.prefix = prefix; this.fields = fields; this.statuses = statuses;
    }
    @Override public String key() { return key; }
    @Override public String title() { return title; }
    @Override public String icon() { return ""; }
    private SharedPreferences prefs() { return host.getSharedPreferences("hse_log_" + key, android.content.Context.MODE_PRIVATE); }

    private JSONArray load() {
        try { return new JSONArray(prefs().getString("rows", "[]")); } catch (Exception e) { return new JSONArray(); }
    }

    @Override public View build() {
        LinearLayout c = host.card();
        c.addView(host.sectionHead("", title));
        c.addView(host.text(desc, 13, host.MUTED));
        host.gapIn(c, 8);
        final EditText[] ins = new EditText[fields.length];
        for (int i = 0; i < fields.length; i++) {
            ins[i] = host.input(fields[i]);
            ins[i].setSingleLine(false);
            c.addView(ins[i]);
            host.gapIn(c, 6);
        }
        final Spinner sp = new Spinner(host);
        sp.setAdapter(new ArrayAdapter<>(host, android.R.layout.simple_spinner_dropdown_item, statuses));
        c.addView(sp);
        host.gapIn(c, 8);
        Button save = host.action("ثبت", host.TEAL);
        c.addView(save);
        host.gapIn(c, 6);
        Button pdf = host.outline("خروجی PDF همه موارد");
        c.addView(pdf);
        host.gapIn(c, 10);
        listBox = new LinearLayout(host);
        listBox.setOrientation(LinearLayout.VERTICAL);
        c.addView(listBox);

        save.setOnClickListener(v -> {
            try {
                JSONObject o = new JSONObject();
                boolean any = false;
                for (int i = 0; i < fields.length; i++) {
                    String t = ins[i].getText().toString().trim();
                    if (!t.isEmpty()) any = true;
                    o.put("f" + i, t);
                }
                if (!any) { host.toast("حداقل یک فیلد را پر کنید."); return; }
                o.put("status", statuses[sp.getSelectedItemPosition()]);
                o.put("at", System.currentTimeMillis());
                JSONArray a = load();
                JSONArray n = new JSONArray();
                n.put(o);
                for (int i = 0; i < a.length() && i < 199; i++) n.put(a.get(i));
                prefs().edit().putString("rows", n.toString()).apply();
                for (EditText e : ins) e.setText("");
                host.toast("ثبت شد.");
                refresh();
            } catch (Exception e) { host.toast("خطا: " + host.safeMsg(e)); }
        });
        pdf.setOnClickListener(v -> {
            JSONArray a = load();
            if (a.length() == 0) { host.toast("موردی ثبت نشده است."); return; }
            StringBuilder b = new StringBuilder();
            for (int i = 0; i < a.length(); i++) b.append(rowText(a.optJSONObject(i), i + 1)).append("\n\n");
            host.exportPdf(title, b.toString());
        });
        refresh();
        return c;
    }

    private String rowText(JSONObject o, int n) {
        StringBuilder b = new StringBuilder();
        if (o == null) return "";
        b.append(prefix).append(" ").append(n).append("  |  ")
         .append(new java.text.SimpleDateFormat("yyyy/MM/dd HH:mm", java.util.Locale.US).format(new java.util.Date(o.optLong("at")))).append("\n");
        for (int i = 0; i < fields.length; i++) {
            String t = o.optString("f" + i, "");
            if (!t.isEmpty()) b.append(fields[i]).append(": ").append(t).append("\n");
        }
        b.append("وضعیت: ").append(o.optString("status", ""));
        return b.toString();
    }

    private void refresh() {
        listBox.removeAllViews();
        final JSONArray a = load();
        if (a.length() == 0) { listBox.addView(host.text("هنوز موردی ثبت نشده است.", 13, host.MUTED)); return; }
        for (int i = 0; i < a.length(); i++) {
            final int idx = i;
            LinearLayout row = host.card();
            row.addView(host.text(rowText(a.optJSONObject(i), a.length() - i), 13, host.INK));
            Button del = host.outline("حذف");
            del.setOnClickListener(v -> {
                try {
                    JSONArray cur = load(); JSONArray n = new JSONArray();
                    for (int k = 0; k < cur.length(); k++) if (k != idx) n.put(cur.get(k));
                    prefs().edit().putString("rows", n.toString()).apply();
                    refresh();
                } catch (Exception e) { host.toast("خطا: " + host.safeMsg(e)); }
            });
            row.addView(del);
            listBox.addView(row);
            host.gapIn(listBox, 6);
        }
    }
}
