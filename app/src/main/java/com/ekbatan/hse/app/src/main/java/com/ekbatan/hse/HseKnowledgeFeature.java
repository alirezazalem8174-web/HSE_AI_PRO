package com.ekbatan.hse;

import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import com.ekbatan.hse.ui.HseFeature;
import com.ekbatan.hse.ui.HseUiTheme;

/** Emergency numbers, occupational hazard limits and SDS guide (static, offline). */
public final class HseKnowledgeFeature implements HseFeature {
    private final MainActivity host;
    public HseKnowledgeFeature(MainActivity host){
        if(host==null)throw new IllegalArgumentException("host == null");
        this.host=host;
    }
    @Override public String key(){return "knowledge";}
    @Override public String title(){return "ایمنی و دانش HSE";}
    @Override public String icon(){return "";}

    @Override public View build(){
        LinearLayout c=host.card();
        c.addView(host.sectionHead(icon(),title()));

        // ---- Emergency numbers ----
        c.addView(host.text("شماره‌های اضطراری ایران",16,HseUiTheme.INDIGO));
        addRow(c,"115","اورژانس (آمبولانس)",HseUiTheme.RED);
        addRow(c,"125","آتش‌نشانی",HseUiTheme.ORANGE);
        addRow(c,"110","پلیس",HseUiTheme.BLUE);
        addRow(c,"112","تماس اضطراری عمومی (موبایل)",HseUiTheme.PURPLE);
        addRow(c,"123","اورژانس اجتماعی",HseUiTheme.SKY);
        c.addView(host.text("شماره‌ها را قبل از حادثه در تلفن ذخیره کنید. در ادارات و کارگاه‌ها شماره داخلی واحد HSE و پزشک را هم بنویسید.",13,HseUiTheme.MUTED));
        host.gapIn(c,14);

        // ---- Occupational hazards ----
        c.addView(host.text("عوامل زیان‌آور محیط کار",16,HseUiTheme.PURPLE));
        c.addView(host.text("حدهای زیر مرجع عمومی (ACGIH / OSHA) هستند. برای اجرای قانونی، حد مصوب استاندارد ملی ایران و نظر کارشناس HSE را ملاک قرار دهید.",12,HseUiTheme.MUTED));
        host.gapIn(c,8);

        c.addView(host.text("عوامل فیزیکی",14,HseUiTheme.BLUE));
        addLine(c,"صدا","۸۵ دسیبل (A) برای ۸ ساعت کار. هر ۳ دسیبل افزایش، زمان مجاز نصف می‌شود. بالای ۸۵ دسیبل: گوش‌بند لازم است.");
        addLine(c,"گرما (WBGT)","کار سنگین: حدود ۲۶ تا ۲۸ درجه؛ کار سبک: حدود ۲۹ تا ۳۰ درجه (بسته به نوع کار و استراحت).");
        addLine(c,"روشنایی","کار دقیق: ۵۰۰ لوکس و بیشتر؛ کار عمومی اداری: ۳۰۰ لوکس؛ راهرو: ۵۰ لوکس.");
        addLine(c,"ارتعاش دست-بازو","حد عمل: ۲٫۵ متر بر مجذور ثانیه (۸ ساعت)؛ حد مجاز: ۵ متر بر مجذور ثانیه.");
        addLine(c,"ارتعاش تمام بدن","حد عمل: ۰٫۵ متر بر مجذور ثانیه (۸ ساعت).");
        addLine(c,"پرتوهای یونساز","محدودیت دز کارکنان: ۲۰ میلی‌سیورت در سال (میانگین ۵ ساله).");
        host.gapIn(c,10);

        c.addView(host.text("عوامل شیمیایی (نمونه)",14,HseUiTheme.BLUE));
        addLine(c,"گازهای خطرناک","برای CO حد تماس ۸ ساعته حدود ۲۵ ppm؛ برای H₂S حدود ۱۰ ppm.");
        addLine(c,"حلال‌ها (تولوئن)","حد تماس ۸ ساعته حدود ۲۰ ppm (TLV-TWA).");
        addLine(c,"ذرات گرد و غبار","گرد و غبار قابل استنشاق (کلی): حدود ۱۰ میلی‌گرم بر متر مکعب؛ سیلیس: حدود ۰٫۰۲۵ میلی‌گرم بر متر مکعب.");
        host.gapIn(c,10);

        c.addView(host.text("عوامل ارگونومیک و بیولوژیک",14,HseUiTheme.BLUE));
        addLine(c,"ارگونومی","وزن دستی قابل قبول حدود ۲۳ کیلوگرم در شرایط ایده‌آل؛ هر چه وضعیت بدتر، وزن مجاز کمتر (معادله NIOSH).");
        addLine(c,"بیولوژیک","خون، ترشحات، میکروب‌ها: دستکش، شستشو و واکسیناسیون مناسب (مثل هپاتیت B).");
        host.gapIn(c,14);

        // ---- SDS ----
        c.addView(host.text("برگه داده ایمنی مواد (SDS)",16,HseUiTheme.INDIGO));
        c.addView(host.text("SDS یا MSDS سندی است که تولیدکننده هر ماده شیمیایی می‌دهد. هر ماده‌ای که در کارگاه دارید باید SDS آن در دسترس باشد.",13,HseUiTheme.INK));
        host.gapIn(c,6);
        c.addView(host.text("۱۶ بخش استاندارد SDS:",13,HseUiTheme.MUTED));
        c.addView(host.text("۱) شناسایی ماده و تولیدکننده\n۲) شناسایی خطرها و علائم هشدار\n۳) ترکیب و مواد تشکیل‌دهنده\n۴) کمک‌های اولیه\n۵) روش اطفاء حریق\n۶) اقدامات در صورت نشت و ریزش\n۷) حمل، نگهداری و جابه‌جایی\n۸) کنترل مواجهه و حفاظت فردی (PPE)\n۹) ویژگی‌های فیزیکی و شیمیایی\n۱۰) پایداری و واکنش‌پذیری\n۱۱) اطلاعات سمّیت\n۱۲) اطلاعات زیست‌محیطی\n۱۳) ملاحظات دفع\n۱۴) اطلاعات حمل‌ونقل\n۱۵) اطلاعات قانونی\n۱۶) سایر اطلاعات و تاریخ بازنگری",13,HseUiTheme.INK));
        host.gapIn(c,8);
        c.addView(host.text("بخش‌هایی که کارگر باید حتماً بداند: ۲، ۴، ۵، ۷، ۸.",13,HseUiTheme.GREEN));
        c.addView(host.text("قبل از استفاده از هر ماده: SDS را بخوانید، PPE مناسب را بپوشید، محل نگهداری را بررسی کنید و در صورت مواجهه، بخش ۴ را اجرا کنید.",13,HseUiTheme.INK));
        return c;
    }

    private void addRow(LinearLayout c,String num,String label,int color){
        TextView t=host.text(num+"   "+label,15,color);
        t.setTypeface(t.getTypeface(),android.graphics.Typeface.BOLD);
        c.addView(t);
        host.gapIn(c,4);
    }

    private void addLine(LinearLayout c,String name,String value){
        c.addView(host.text("• "+name+": "+value,13,HseUiTheme.INK));
        host.gapIn(c,4);
    }
}
