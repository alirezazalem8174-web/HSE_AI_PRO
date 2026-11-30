package com.ekbatan.hse;

import android.content.Intent;
import android.net.Uri;
import android.view.View;
import android.widget.*;
import com.ekbatan.hse.ui.HseFeature;

/** شماره‌های اضطراری و راهنمای کمک‌های اولیه سریع. */
public final class EmergencyFeature implements HseFeature {
    private final MainActivity host;
    public EmergencyFeature(MainActivity host) { if (host == null) throw new IllegalArgumentException("host == null"); this.host = host; }
    @Override public String key() { return "emergency"; }
    @Override public String title() { return "اضطراری و کمک‌های اولیه"; }
    @Override public String icon() { return ""; }

    private static final String[][] NUMS = {
        {"اورژانس", "115"}, {"آتش‌نشانی", "125"}, {"پلیس", "110"}, {"اورژانس اجتماعی", "123"},
        {"مرکز مسمومیت", "1490"}, {"امداد جاده‌ای", "1888"}, {"سامانه ۱۱۲ (اضطراری یکپارچه)", "112"}};
    private static final String[][] AID = {
        {"خونریزی", "فشار مستقیم با گاز یا پارچه تمیز؛ عضو را بالاتر نگه دارید؛ پانسمان را برندارید؛ با ۱۱۵ تماس بگیرید."},
        {"سوختگی", "۱۰ تا ۲۰ دقیقه زیر آب خنک جاری؛ لباس چسبیده را نکنید؛ یخ و خمیردندان نزنید؛ با گاز استریل بپوشانید."},
        {"برق‌گرفتگی", "ابتدا برق را قطع کنید؛ با جسم عایق مصدوم را جدا کنید؛ نبض و تنفس را بررسی و ۱۱۵ را خبر کنید."},
        {"ایست قلبی (CPR)", "۱۱۵ را خبر کنید؛ فشار روی وسط قفسه سینه با عمق ۵ تا ۶ سانتی‌متر و سرعت ۱۰۰ تا ۱۲۰ در دقیقه؛ تا رسیدن کمک ادامه دهید."},
        {"مسمومیت با گاز", "مصدوم را به هوای آزاد ببرید؛ بدون وسیله تنفسی وارد محیط نشوید؛ ۱۱۵ را خبر کنید."},
        {"ورود مواد شیمیایی به چشم", "۱۵ دقیقه با آب فراوان شست‌وشو؛ پلک را باز نگه دارید؛ سپس به مرکز درمانی بروید."},
        {"شکستگی", "عضو را بی‌حرکت کنید؛ آتل ثابت بزنید؛ جابه‌جایی نکنید؛ در صورت شک به ستون فقرات مصدوم را حرکت ندهید."}};

    @Override public View build() {
        LinearLayout c = host.card();
        c.addView(host.sectionHead("", title()));
        c.addView(host.text("برای تماس روی شماره بزنید (صفحه شماره‌گیر باز می‌شود).", 13, host.MUTED));
        host.gapIn(c, 8);
        for (final String[] n : NUMS) {
            Button b = host.action(n[0] + "  —  " + n[1], host.RED);
            b.setOnClickListener(v -> {
                try { host.startActivity(new Intent(Intent.ACTION_DIAL, Uri.parse("tel:" + n[1]))); }
                catch (Exception e) { host.toast("شماره‌گیر پیدا نشد."); }
            });
            c.addView(b); host.gapIn(c, 6);
        }
        host.gapIn(c, 8);
        c.addView(host.text("راهنمای سریع کمک‌های اولیه", 16, host.NAVY));
        host.gapIn(c, 6);
        for (String[] a : AID) {
            c.addView(host.text(a[0], 14, host.TEAL));
            c.addView(host.text(a[1], 13, host.INK));
            host.gapIn(c, 8);
        }
        c.addView(host.text("این راهنما جایگزین آموزش رسمی کمک‌های اولیه و دستور اورژانس نیست.", 12, host.MUTED));
        return c;
    }
}
