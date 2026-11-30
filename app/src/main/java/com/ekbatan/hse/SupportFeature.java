package com.ekbatan.hse;

import android.view.View;
import android.widget.*;
import com.ekbatan.hse.ui.HseFeature;

/** پشتیبانی و درباره برنامه. */
public final class SupportFeature implements HseFeature {
    private final MainActivity host;
    public SupportFeature(MainActivity host){ if(host==null) throw new IllegalArgumentException("host == null"); this.host=host; }
    @Override public String key(){ return "support"; }
    @Override public String title(){ return "پشتیبانی و درباره برنامه"; }
    @Override public String icon(){ return "💬"; }
    @Override public View build(){
        LinearLayout c=host.card(); c.addView(host.sectionHead(icon(),title()));
        c.addView(host.text("HSE AI PRO نسخه ۴.۶.۵",15,host.INK));
        c.addView(host.text("دستیار هوشمند ایمنی، بهداشت و محیط‌زیست (HSE) که کامل روی گوشی خودتان کار می‌کند؛ بدون اینترنت دائمی و بدون هزینه.",13,host.MUTED));
        c.addView(host.text("امکانات:\n• کتابخانه کتاب‌ها و PDF با جستجوی سریع\n• بازرس هوشمند: تحلیل عکس محیط کار با هوش مصنوعی روی دستگاه\n• ثبت و ارزیابی ریسک و ماتریس ۵×۵\n• ثبت حوادث، یادداشت و یادآوری\n• چک‌لیست‌های بازرسی و واژه‌نامه HSE\n• پشتیبان‌گیری از اطلاعات",13,host.INK));
        c.addView(host.text("حریم خصوصی: اطلاعات و عکس‌ها فقط روی گوشی شما می‌مانند و به سرور ارسال نمی‌شوند. مدل هوش مصنوعی فقط یک بار دانلود می‌شود.",12,host.MUTED));
        c.addView(host.text("سازنده: علیرضا مهدوی‌نژاد",15,host.NAVY));
        return c;
    }
}
