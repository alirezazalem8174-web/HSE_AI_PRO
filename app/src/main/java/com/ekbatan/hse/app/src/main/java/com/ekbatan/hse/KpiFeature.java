package com.ekbatan.hse;

import android.view.View;
import android.widget.*;
import com.ekbatan.hse.ui.HseFeature;

/** شاخص‌های عملکرد ایمنی: LTIFR، TRIR، نرخ شدت و ... */
public final class KpiFeature implements HseFeature {
    private final MainActivity host;
    public KpiFeature(MainActivity host) { if (host == null) throw new IllegalArgumentException("host == null"); this.host = host; }
    @Override public String key() { return "kpi"; }
    @Override public String title() { return "شاخص‌های ایمنی (KPI)"; }
    @Override public String icon() { return ""; }

    private static double num(EditText e) {
        try { return Double.parseDouble(e.getText().toString().trim().replace('٫', '.').replace(',', '.')); } catch (Exception x) { return 0; }
    }
    @Override public View build() {
        LinearLayout c = host.card();
        c.addView(host.sectionHead("", title()));
        c.addView(host.text("اعداد دوره را وارد کنید تا شاخص‌های استاندارد (مبنای ۲۰۰٬۰۰۰ و ۱٬۰۰۰٬۰۰۰ ساعت) محاسبه شود.", 13, host.MUTED));
        host.gapIn(c, 8);
        final EditText hours = host.input("کل ساعات کار انجام‌شده (نفر-ساعت)");
        final EditText lti = host.input("تعداد حوادث منجر به روز کاری از دست رفته (LTI)");
        final EditText rec = host.input("تعداد حوادث قابل ثبت (Recordable)");
        final EditText lost = host.input("تعداد کل روزهای کاری از دست رفته");
        final EditText near = host.input("تعداد شبه‌حادثه");
        for (EditText e : new EditText[]{hours, lti, rec, lost, near}) {
            e.setInputType(android.text.InputType.TYPE_CLASS_NUMBER | android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL);
            c.addView(e); host.gapIn(c, 6);
        }
        Button go = host.action("محاسبه", host.TEAL);
        c.addView(go);
        host.gapIn(c, 8);
        final TextView out = host.text("", 14, host.INK);
        c.addView(out);
        go.setOnClickListener(v -> {
            double h = num(hours);
            if (h <= 0) { host.toast("ساعات کار را وارد کنید."); return; }
            double l = num(lti), r = num(rec), d = num(lost), n = num(near);
            String s = String.format(java.util.Locale.US,
                "LTIFR (به ازای ۱٬۰۰۰٬۰۰۰ ساعت): %.2f\nLTIR (به ازای ۲۰۰٬۰۰۰ ساعت): %.2f\nTRIR (به ازای ۲۰۰٬۰۰۰ ساعت): %.2f\nنرخ شدت (روز از دست رفته به ازای ۱٬۰۰۰ ساعت): %.2f\nنسبت شبه‌حادثه به حادثه: %s",
                l * 1000000 / h, l * 200000 / h, r * 200000 / h, d * 1000 / h, (l + r) > 0 ? String.format(java.util.Locale.US, "%.1f", n / (l + r)) : "—");
            out.setText(s + "\n\nراهنما: هرچه این نرخ‌ها پایین‌تر باشد بهتر است. نسبت بالای شبه‌حادثه به حادثه نشانه فرهنگ گزارش‌دهی خوب است.");
        });
        return c;
    }
}
