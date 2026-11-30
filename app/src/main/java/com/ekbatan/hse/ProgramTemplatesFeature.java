package com.ekbatan.hse;

import android.view.View;
import android.widget.*;
import com.ekbatan.hse.ui.HseFeature;

/** قالب‌های برنامه ایمنی؛ قابل ویرایش، کپی و چاپ/PDF. */
public final class ProgramTemplatesFeature implements HseFeature {
    private final MainActivity host;
    private EditText body, company;
    public ProgramTemplatesFeature(MainActivity host){ if(host==null) throw new IllegalArgumentException("host == null"); this.host=host; }
    @Override public String key(){ return "templates"; }
    @Override public String title(){ return "قالب برنامه‌های ایمنی"; }
    @Override public String icon(){ return ""; }

    private static final String[] N={"خط‌مشی HSE","برنامه واکنش اضطراری","مجوز کار (PTW)","قفل و برچسب (LOTO)","برنامه PPE","برنامه آموزش","برنامه ممیزی داخلی","آمادگی اضطراری و مانور"};
    private static final String[] T={
"خط‌مشی ایمنی، بهداشت و محیط زیست (HSE)\nشرکت: {C}\n\nما متعهدیم:\n1. جان و سلامت کارکنان، پیمانکاران و بازدیدکنندگان را در اولویت قرار دهیم.\n2. قوانین و الزامات قانونی را رعایت کنیم.\n3. خطرها را شناسایی، ارزیابی و کنترل کنیم.\n4. آلودگی را کاهش دهیم و از منابع بهینه استفاده کنیم.\n5. آموزش و مشارکت همه کارکنان را تضمین کنیم.\n6. عملکرد HSE را به‌طور مستمر پایش و بهبود دهیم.\n\nمدیرعامل: ................   تاریخ: ........   امضا: ........",
"برنامه واکنش اضطراری\nشرکت: {C}\n\n1. سناریوها: حریق، انفجار، نشت مواد، برق‌گرفتگی، سقوط، زلزله.\n2. مسئول فرماندهی حادثه: ........  تلفن: ........\n3. شماره‌های اضطراری: آتش‌نشانی ۱۲۵، اورژانس ۱۱۵، پلیس ۱۱۰.\n4. اقدام اولیه: اعلام خطر، قطع انرژی در صورت امن بودن، کمک به مصدوم، تخلیه.\n5. محل تجمع: ........\n6. سرشماری افراد پس از تخلیه توسط سرپرست هر واحد.\n7. گزارش حادثه ظرف ۲۴ ساعت به مدیریت.\n8. بازنگری برنامه سالی یک‌بار یا پس از هر حادثه.",
"فرم مجوز کار (PTW)\nشرکت: {C}\n\nنوع کار: گرم / ارتفاع / فضای محصور / برقی / حفاری\nمحل: ........   تاریخ و ساعت شروع: ........   پایان: ........\nمتقاضی: ........   مسئول صدور: ........\n\nچک‌لیست پیش از شروع:\n[ ] ارزیابی ریسک انجام شد\n[ ] ایزولاسیون انرژی (LOTO) انجام شد\n[ ] تجهیزات حفاظتی در دسترس است\n[ ] اطفای حریق/نجات آماده است\n[ ] تست گاز (در صورت لزوم) انجام شد\n[ ] کارکنان توجیه شدند\n\nامضا متقاضی: ........   امضا صادرکننده: ........\nتأیید پایان کار و تحویل محل: ........",
"روش اجرایی قفل و برچسب (LOTO)\nشرکت: {C}\n\n1. آماده‌سازی: شناسایی همه منابع انرژی (برق، هیدرولیک، پنوماتیک، حرارت، ثقل).\n2. اطلاع‌رسانی به افراد متأثر.\n3. خاموش‌کردن تجهیز با روش عادی.\n4. جداسازی منابع انرژی.\n5. نصب قفل و برچسب شخصی.\n6. تخلیه انرژی ذخیره‌شده.\n7. آزمون: تلاش برای راه‌اندازی و تأیید عدم حرکت.\n8. پس از کار: برداشتن ابزار، خروج افراد، رفع قفل توسط صاحب قفل، اطلاع‌رسانی، راه‌اندازی.",
"برنامه تجهیزات حفاظت فردی (PPE)\nشرکت: {C}\n\n1. ارزیابی خطر برای تعیین PPE هر شغل.\n2. انتخاب PPE دارای استاندارد معتبر.\n3. تحویل رایگان و ثبت در کارت تحویل.\n4. آموزش نحوه استفاده، نگهداری و محدودیت‌ها.\n5. بازرسی دوره‌ای و تعویض موارد آسیب‌دیده.\n6. نظارت بر استفاده و برخورد اصلاحی با عدم رعایت.\n\nجدول: شغل | خطر | PPE لازم | تاریخ تحویل | امضا",
"برنامه آموزش HSE\nشرکت: {C}\n\n1. نیازسنجی آموزشی بر پایه شغل و ریسک.\n2. دوره‌های پایه: توجیهی ورود، حریق، کمک‌های اولیه، PPE، کار در ارتفاع.\n3. دوره‌های تخصصی: LOTO، فضای محصور، مواد شیمیایی، رانندگی ایمن.\n4. زمان‌بندی سالانه: ........\n5. ارزیابی اثربخشی با آزمون و مشاهده عملکرد.\n6. نگهداری سوابق: حضور، محتوا، نمره، گواهی.\n\nجدول: دوره | گروه هدف | مدت | مدرس | تاریخ",
"برنامه ممیزی داخلی HSE\nشرکت: {C}\n\n1. هدف و دامنه: ........\n2. معیارها: قوانین کار، خط‌مشی، روش‌های اجرایی.\n3. تیم ممیزی و برنامه زمانی: ........\n4. ابزار: چک‌لیست بازرسی، مصاحبه، مشاهده، بررسی مدارک.\n5. گزارش: عدم انطباق‌ها (عمده/جزئی) و مشاهدات.\n6. اقدام اصلاحی: مسئول، مهلت، پیگیری تا بستن.\n7. بازنگری مدیریت و بهبود.",
"برنامه آمادگی اضطراری و مانور\nشرکت: {C}\n\n1. مانورهای سالانه: حریق (فصلی)، تخلیه (ششماهه)، نشت (سالانه).\n2. تجهیزات: کپسول، شیر آب آتش، آلارم، چراغ اضطراری، جعبه کمک‌های اولیه.\n3. بازرسی ماهانه تجهیزات توسط مسئول تعیین‌شده.\n4. تیم‌های اضطراری: اطفا، کمک‌های اولیه، تخلیه، ارتباطات.\n5. ارزیابی مانور: زمان تخلیه، نقاط ضعف، اقدام اصلاحی.\n6. ثبت و بایگانی گزارش مانور."};

    @Override public View build(){
        LinearLayout c=host.card();
        c.addView(host.sectionHead("",title()));
        c.addView(host.text("قالب را انتخاب کنید، نام شرکت را بنویسید و متن را ویرایش کنید. برای استفاده رسمی باید با شرایط سازمان شما تطبیق داده شود.",12,host.MUTED));
        host.gapIn(c,8);
        Spinner sp=new Spinner(host);
        sp.setAdapter(new ArrayAdapter<>(host,android.R.layout.simple_spinner_dropdown_item,N));
        c.addView(sp);
        host.gapIn(c,6);
        company=host.input("نام شرکت / سازمان"); c.addView(company);
        host.gapIn(c,6);
        body=host.input("متن قالب"); body.setMinLines(12); body.setGravity(android.view.Gravity.TOP|android.view.Gravity.START);
        body.setSingleLine(false); body.setInputType(android.text.InputType.TYPE_CLASS_TEXT|android.text.InputType.TYPE_TEXT_FLAG_MULTI_LINE);
        c.addView(body);
        host.gapIn(c,8);
        final int[] cur={0};
        sp.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener(){
            @Override public void onItemSelected(AdapterView<?> p,View v,int pos,long id){ cur[0]=pos; fill(pos); }
            @Override public void onNothingSelected(AdapterView<?> p){}
        });
        Button apply=host.action("اعمال نام شرکت",host.TEAL);
        apply.setOnClickListener(v->fill(cur[0]));
        c.addView(apply);
        host.gapIn(c,6);
        LinearLayout row=new LinearLayout(host);
        Button copy=host.outline("کپی"), print=host.outline("چاپ / PDF");
        copy.setOnClickListener(v->{ ExportPrintManager.copy(host,"template",body.getText().toString()); host.toast("کپی شد"); });
        print.setOnClickListener(v->ExportPrintManager.print(host,N[cur[0]],body.getText().toString()));
        row.addView(copy,new LinearLayout.LayoutParams(0,host.dp(46),1));
        row.addView(new Space(host),new LinearLayout.LayoutParams(host.dp(6),1));
        row.addView(print,new LinearLayout.LayoutParams(0,host.dp(46),1));
        c.addView(row);
        host.gapIn(c,6);
        Button pdf=host.action("ساخت PDF برندشده و اشتراک‌گذاری",host.NAVY);
        pdf.setOnClickListener(v->host.exportPdf(N[cur[0]],body.getText().toString()));
        c.addView(pdf);
        fill(0);
        return c;
    }
    private void fill(int i){
        String co=company.getText().toString().trim();
        body.setText(T[i].replace("{C}",co.isEmpty()?"........":co));
    }
}
