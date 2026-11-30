package com.ekbatan.hse;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.view.View;
import android.widget.*;
import com.ekbatan.hse.ui.HseFeature;

/** روش‌های ارزیابی ریسک: فاین‌کینی، FMEA، ریسک باقی‌مانده، HAZOP، What-If، JSA. */
public final class RiskMethodsFeature implements HseFeature {
    private final MainActivity host;
    private LinearLayout form;
    private TextView result;
    private String lastResult = "";

    public RiskMethodsFeature(MainActivity host){ if(host==null) throw new IllegalArgumentException("host == null"); this.host=host; }
    @Override public String key(){ return "risk-methods"; }
    @Override public String title(){ return "روش‌های ارزیابی ریسک"; }
    @Override public String icon(){ return ""; }

    private static final String[] METHODS = {"فاین‌کینی (Fine-Kinney)","FMEA (عدد اولویت ریسک)","ریسک باقی‌مانده","HAZOP (کلمات راهنما)","What-If (چه می‌شود اگر)","JSA (تحلیل ایمنی شغل)","Bow-Tie (پاپیونی)","FTA (درخت خطا - ساده)","ETA (درخت رویداد - ساده)"};

    private Spinner spinner(String[] labels){
        Spinner s=new Spinner(host);
        ArrayAdapter<String> a=new ArrayAdapter<>(host,android.R.layout.simple_spinner_dropdown_item,labels);
        s.setAdapter(a); return s;
    }
    private void label(String t){ form.addView(host.text(t,12,host.MUTED)); }

    @Override public View build(){
        LinearLayout c=host.card();
        c.addView(host.sectionHead("",title()));
        c.addView(host.text("روش را انتخاب کنید، مقادیر را وارد کنید و نتیجه را بگیرید. نتیجه فقط راهنماست و تصمیم نهایی با ارزیاب مسئول است.",12,host.MUTED));
        host.gapIn(c,8);
        final Spinner method=spinner(METHODS);
        c.addView(method);
        host.gapIn(c,8);
        form=new LinearLayout(host); form.setOrientation(LinearLayout.VERTICAL); c.addView(form);
        host.gapIn(c,8);
        result=host.text("",14,host.INK); result.setTextIsSelectable(true);
        result.setPadding(host.dp(12),host.dp(10),host.dp(12),host.dp(10));
        result.setBackground(host.box(host.BG,host.BORDER,host.dp(10)));
        result.setVisibility(View.GONE);
        c.addView(result);
        host.gapIn(c,6);
        Button copy=host.outline("کپی نتیجه");
        copy.setOnClickListener(v->{
            if(lastResult.isEmpty()){ host.toast("ابتدا نتیجه را محاسبه کنید"); return; }
            ClipboardManager cm=(ClipboardManager)host.getSystemService(Context.CLIPBOARD_SERVICE);
            if(cm!=null){ cm.setPrimaryClip(ClipData.newPlainText("risk",lastResult)); host.toast("کپی شد"); }
        });
        c.addView(copy);
        method.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener(){
            @Override public void onItemSelected(AdapterView<?> p,View v,int pos,long id){ render(pos); }
            @Override public void onNothingSelected(AdapterView<?> p){}
        });
        render(0);
        return c;
    }

    private void show(String s){ lastResult=s; result.setText(s); result.setVisibility(View.VISIBLE); }

    private void render(int m){
        form.removeAllViews(); result.setVisibility(View.GONE); lastResult="";
        switch(m){
            case 0: fineKinney(); break;
            case 1: fmea(); break;
            case 2: residual(); break;
            case 3: hazop(); break;
            case 4: whatIf(); break;
            case 5: jsa(); break;
            case 6: bowTie(); break;
            case 7: fta(); break;
            default: eta();
        }
    }

    private void fineKinney(){
        final String[] pl={"0.1 تقریباً غیرمحتمل","0.2 بسیار بعید","0.5 بعید","1 ممکن (کم)","3 غیرمعمول ولی ممکن","6 کاملاً ممکن","10 قریب‌الوقوع"};
        final double[] pv={0.1,0.2,0.5,1,3,6,10};
        final String[] el={"0.5 بسیار نادر","1 نادر (سالی چندبار)","2 گاهی (ماهی یکبار)","3 گاه‌به‌گاه (هفتگی)","6 مکرر (روزانه)","10 دائمی"};
        final double[] ev={0.5,1,2,3,6,10};
        final String[] sl={"1 توجه (کمک‌های اولیه)","3 مهم (درمان پزشکی)","7 جدی (ازکارافتادگی)","15 بسیار جدی (یک فوتی)","40 فاجعه (چند فوتی)","100 فاجعه بزرگ"};
        final double[] sv={1,3,7,15,40,100};
        label("احتمال وقوع (P)"); final Spinner p=spinner(pl); form.addView(p);
        label("تناوب/مواجهه (E)"); final Spinner e=spinner(el); form.addView(e);
        label("شدت پیامد (S)"); final Spinner s=spinner(sl); form.addView(s);
        Button go=host.action("محاسبه ریسک",host.NAVY);
        go.setOnClickListener(v->{
            double r=pv[p.getSelectedItemPosition()]*ev[e.getSelectedItemPosition()]*sv[s.getSelectedItemPosition()];
            String lvl; String act;
            if(r>400){lvl="بسیار بالا";act="کار فوراً متوقف شود تا کنترل‌های اساسی اعمال شود.";}
            else if(r>200){lvl="بالا";act="اقدام فوری لازم است.";}
            else if(r>70){lvl="قابل‌توجه";act="اقدام اصلاحی در اسرع وقت برنامه‌ریزی شود.";}
            else if(r>20){lvl="ممکن";act="نیاز به توجه؛ پایش و کنترل ادامه یابد.";}
            else {lvl="قابل‌قبول";act="ریسک قابل‌قبول است؛ پایش دوره‌ای.";}
            show("ریسک = P × E × S = "+fmt(r)+"\nسطح: "+lvl+"\n"+act);
        });
        form.addView(go);
    }

    private void fmea(){
        final String[] n=new String[10]; for(int i=0;i<10;i++) n[i]=String.valueOf(i+1);
        label("شدت اثر خرابی (S: ۱ تا ۱۰)"); final Spinner s=spinner(n); form.addView(s);
        label("احتمال وقوع (O: ۱ تا ۱۰)"); final Spinner o=spinner(n); form.addView(o);
        label("سختی تشخیص (D: ۱۰ یعنی تقریباً غیرقابل‌تشخیص)"); final Spinner d=spinner(n); form.addView(d);
        Button go=host.action("محاسبه RPN",host.NAVY);
        go.setOnClickListener(v->{
            int sv=s.getSelectedItemPosition()+1, ov=o.getSelectedItemPosition()+1, dv=d.getSelectedItemPosition()+1;
            int rpn=sv*ov*dv; String lvl;
            if(rpn>=200) lvl="بحرانی؛ اقدام اصلاحی فوری";
            else if(rpn>=100) lvl="بالا؛ برنامه اقدام لازم است";
            else if(rpn>=50) lvl="متوسط؛ پایش و بهبود";
            else lvl="پایین؛ قابل‌قبول";
            String extra = sv>=9 ? "\nهشدار: شدت ۹ یا ۱۰ است؛ حتی با RPN پایین باید بررسی شود." : "";
            show("RPN = S × O × D = "+sv+" × "+ov+" × "+dv+" = "+rpn+"\nنتیجه: "+lvl+extra);
        });
        form.addView(go);
    }

    private void residual(){
        final String[] n={"1","2","3","4","5"};
        label("احتمال اولیه (۱ تا ۵)"); final Spinner l=spinner(n); form.addView(l);
        label("شدت اولیه (۱ تا ۵)"); final Spinner s=spinner(n); form.addView(s);
        label("اثربخشی کنترل‌های موجود"); final Spinner eff=spinner(new String[]{"بدون کنترل (۰٪)","ضعیف (۲۵٪)","متوسط (۵۰٪)","خوب (۷۵٪)","بسیار خوب (۹۰٪)"}); form.addView(eff);
        final double[] ev={0,0.25,0.5,0.75,0.9};
        Button go=host.action("محاسبه ریسک باقی‌مانده",host.NAVY);
        go.setOnClickListener(v->{
            int lv=l.getSelectedItemPosition()+1, sv=s.getSelectedItemPosition()+1;
            int init=lv*sv; double res=init*(1-ev[eff.getSelectedItemPosition()]);
            show("ریسک اولیه = "+init+" ("+band(init)+")\nریسک باقی‌مانده ≈ "+fmt(res)+" ("+band(res)+")\n"+(res>=10?"ریسک باقی‌مانده هنوز بالاست؛ کنترل‌های بیشتر (حذف، جایگزینی، مهندسی) لازم است.":"ریسک باقی‌مانده قابل‌مدیریت است؛ اثربخشی کنترل‌ها را پایش کنید."));
        });
        form.addView(go);
    }
    private String band(double r){ return r>=15?"بالا":r>=8?"متوسط":"پایین"; }

    private void hazop(){
        label("پارامتر فرایند (مثلاً جریان، فشار، دما، سطح)");
        final EditText param=host.input("پارامتر"); form.addView(param);
        Button go=host.action("تولید انحراف‌ها",host.NAVY);
        go.setOnClickListener(v->{
            String p=param.getText().toString().trim();
            if(p.isEmpty()){ host.toast("پارامتر را وارد کنید"); return; }
            String[][] g={{"نه / هیچ (No)","هیچ "+p+" وجود ندارد"},{"بیشتر (More)",p+" بیش از حد"},{"کمتر (Less)",p+" کمتر از حد"},{"همچنین (As well as)","آلودگی یا مواد/عامل اضافه همراه "+p},{"بخشی (Part of)","فقط بخشی از "+p+" برقرار است"},{"معکوس (Reverse)","جهت "+p+" برعکس می‌شود"},{"غیر از (Other than)","وضعیت دیگری غیر از "+p+" رخ می‌دهد"}};
            StringBuilder sb=new StringBuilder("HAZOP برای: "+p+"\nبرای هر انحراف، علت، پیامد، کنترل موجود و اقدام را ثبت کنید.\n");
            for(int i=0;i<g.length;i++) sb.append("\n").append(i+1).append(") ").append(g[i][0]).append(": ").append(g[i][1]).append("\n   علت؟ پیامد؟ کنترل؟ اقدام؟");
            show(sb.toString());
        });
        form.addView(go);
    }

    private void whatIf(){
        label("فعالیت یا تجهیز مورد بررسی");
        final EditText act=host.input("مثلاً کار روی داربست"); form.addView(act);
        Button go=host.action("تولید سؤال‌ها",host.NAVY);
        go.setOnClickListener(v->{
            String a=act.getText().toString().trim();
            if(a.isEmpty()){ host.toast("فعالیت را وارد کنید"); return; }
            String[] q={"چه می‌شود اگر برق یا انرژی کاری قطع شود؟","چه می‌شود اگر تجهیز خراب یا از کار بیفتد؟","چه می‌شود اگر کارگر آموزش ندیده باشد؟","چه می‌شود اگر دستورالعمل رعایت نشود؟","چه می‌شود اگر آب‌وهوا یا شرایط محیطی بدتر شود؟","چه می‌شود اگر حریق یا نشت رخ دهد؟","چه می‌شود اگر حادثه رخ دهد و کمک دور باشد؟","چه می‌شود اگر تجهیز حفاظتی در دسترس نباشد؟"};
            StringBuilder sb=new StringBuilder("What-If برای: "+a+"\n");
            for(int i=0;i<q.length;i++) sb.append("\n").append(i+1).append(") ").append(q[i]).append("\n   پیامد: ...   کنترل پیشنهادی: ...");
            show(sb.toString());
        });
        form.addView(go);
    }

    private void jsa(){
        label("عنوان شغل");
        final EditText job=host.input("مثلاً تعویض لامپ سقفی"); form.addView(job);
        Button go=host.action("ساخت فرم JSA",host.NAVY);
        go.setOnClickListener(v->{
            String j=job.getText().toString().trim();
            if(j.isEmpty()){ host.toast("عنوان شغل را وارد کنید"); return; }
            show("تحلیل ایمنی شغل (JSA)\nشغل: "+j+"\n\n۱) شغل را به مراحل کوچک بشکنید.\n۲) برای هر مرحله خطرها را بنویسید: سقوط، برق‌گرفتگی، برخورد، گیرافتادن، مواد شیمیایی، صدا، ارگونومی.\n۳) کنترل‌ها را به‌ترتیب اولویت بنویسید: حذف، جایگزینی، مهندسی، اداری، PPE.\n۴) مسئول هر کنترل را مشخص کنید.\n\nجدول:\nمرحله | خطر | کنترل | مسئول\n1 | ... | ... | ...\n2 | ... | ... | ...\n3 | ... | ... | ...\n\nقبل از شروع، تیم فرم را مرور و امضا کند.");
        });
        form.addView(go);
    }

    private static String clean(EditText e){ return e.getText().toString().trim(); }
    private static String[] lines(String t){
        java.util.ArrayList<String> o=new java.util.ArrayList<>();
        for(String x: t.split("\\n")){ x=x.trim(); if(!x.isEmpty()) o.add(x); }
        return o.toArray(new String[0]);
    }
    private EditText multi(String hint){
        EditText e=host.input(hint); e.setSingleLine(false); e.setMinLines(2); e.setMaxLines(6);
        e.setInputType(android.text.InputType.TYPE_CLASS_TEXT|android.text.InputType.TYPE_TEXT_FLAG_MULTI_LINE);
        form.addView(e); return e;
    }
    private static void list(StringBuilder sb,String[] a,String pre){
        if(a.length==0){ sb.append("  - (ثبت نشده)\n"); return; }
        for(String x:a) sb.append("  ").append(pre).append(" ").append(x).append("\n");
    }

    private void bowTie(){
        label("رویداد اصلی (Top Event)، مثلاً نشت گاز");
        final EditText top=host.input("رویداد اصلی"); form.addView(top);
        label("علت‌ها / تهدیدها (هر خط یک مورد)"); final EditText th=multi("علت‌ها");
        label("موانع پیشگیرانه (هر خط یک مورد)"); final EditText pb=multi("موانع پیشگیرانه");
        label("پیامدها (هر خط یک مورد)"); final EditText co=multi("پیامدها");
        label("موانع کاهنده (هر خط یک مورد)"); final EditText mb=multi("موانع کاهنده");
        Button go=host.action("ساخت دیاگرام Bow-Tie",host.NAVY);
        go.setOnClickListener(v->{
            String t=clean(top); if(t.isEmpty()){ host.toast("رویداد اصلی را وارد کنید"); return; }
            String[] a=lines(clean(th)), b=lines(clean(pb)), c=lines(clean(co)), d=lines(clean(mb));
            StringBuilder sb=new StringBuilder("Bow-Tie\nرویداد اصلی: "+t+"\n\nسمت چپ - پیشگیری\nعلت‌ها:\n");
            list(sb,a,"*"); sb.append("موانع پیشگیرانه:\n"); list(sb,b,"[مانع]");
            sb.append("\nسمت راست - کاهش اثر\nپیامدها:\n"); list(sb,c,"*"); sb.append("موانع کاهنده:\n"); list(sb,d,"[مانع]");
            sb.append("\nنتیجه‌گیری:\n");
            if(a.length>0 && b.length==0) sb.append("- برای علت‌ها مانع پیشگیرانه ثبت نشده است.\n");
            if(c.length>0 && d.length==0) sb.append("- برای پیامدها مانع کاهنده ثبت نشده است.\n");
            if(a.length>b.length && b.length>0) sb.append("- تعداد علت‌ها از موانع بیشتر است؛ پوشش را بررسی کنید.\n");
            if(a.length==0||c.length==0) sb.append("- علت‌ها و پیامدها را کامل کنید.\n");
            if(sb.toString().endsWith("نتیجه‌گیری:\n")) sb.append("- ساختار کامل است. اثربخشی و مسئول هر مانع را مشخص کنید.\n");
            show(sb.toString());
        });
        form.addView(go);
    }

    private void fta(){
        label("رویداد بالا (Top Event)");
        final EditText top=host.input("رویداد بالا"); form.addView(top);
        label("نوع گیت"); final Spinner g=spinner(new String[]{"OR (هرکدام کافی است)","AND (همه لازم است)"}); form.addView(g);
        label("رویدادهای پایه و احتمال هرکدام بین 0 و 1 (هر خط: نام=عدد، مثل پمپ خراب=0.01)");
        final EditText ev=multi("نام=احتمال");
        Button go=host.action("محاسبه احتمال رویداد بالا",host.NAVY);
        go.setOnClickListener(v->{
            String t=clean(top); if(t.isEmpty()){ host.toast("رویداد بالا را وارد کنید"); return; }
            String[] ls=lines(clean(ev)); if(ls.length<2){ host.toast("حداقل دو رویداد پایه وارد کنید"); return; }
            boolean or=g.getSelectedItemPosition()==0; double prod=1, sum=1; StringBuilder sb=new StringBuilder("FTA - "+t+"\nگیت: "+(or?"OR":"AND")+"\n\n");
            for(String l:ls){
                int k=l.lastIndexOf('='); if(k<0) k=l.lastIndexOf(':');
                if(k<1){ host.toast("قالب نادرست: "+l); return; }
                double p;
                try{ p=Double.parseDouble(l.substring(k+1).trim().replace('٫','.').replace(',','.')); }catch(Exception ex){ host.toast("عدد نادرست: "+l); return; }
                if(p<0||p>1){ host.toast("احتمال باید بین 0 و 1 باشد: "+l); return; }
                sb.append("- ").append(l.substring(0,k).trim()).append(": ").append(sci(p)).append("\n");
                prod*=p; sum*=(1-p);
            }
            double r=or?1-sum:prod;
            sb.append("\nاحتمال رویداد بالا = ").append(sci(r)).append("\n");
            sb.append(or?"(OR: 1 - حاصل‌ضرب (1-p))":"(AND: حاصل‌ضرب p)").append("\nفرض: رویدادها مستقل‌اند و احتمال‌ها برای یک بازه زمانی یکسان است. این محاسبه ساده است و جایگزین تحلیل تخصصی نیست.");
            show(sb.toString());
        });
        form.addView(go);
    }

    private void eta(){
        label("رویداد آغازگر، مثلاً نشت گاز");
        final EditText ie=host.input("رویداد آغازگر"); form.addView(ie);
        label("تعداد/احتمال آغاز در سال (فراوانی)");
        final EditText fr=host.input("مثلاً 0.1"); form.addView(fr);
        label("موانع ایمنی و احتمال موفقیت هرکدام بین 0 و 1 (هر خط: نام=عدد، مثل آشکارساز گاز=0.9)");
        final EditText bs=multi("نام=احتمال موفقیت");
        Button go=host.action("محاسبه سناریوها",host.NAVY);
        go.setOnClickListener(v->{
            String t=clean(ie); if(t.isEmpty()){ host.toast("رویداد آغازگر را وارد کنید"); return; }
            double f;
            try{ f=Double.parseDouble(clean(fr).replace('٫','.').replace(',','.')); }catch(Exception ex){ host.toast("فراوانی نادرست است"); return; }
            if(f<0){ host.toast("فراوانی نباید منفی باشد"); return; }
            String[] ls=lines(clean(bs)); if(ls.length<1||ls.length>5){ host.toast("بین 1 تا 5 مانع وارد کنید"); return; }
            String[] nm=new String[ls.length]; double[] pr=new double[ls.length];
            for(int i=0;i<ls.length;i++){
                int k=ls[i].lastIndexOf('='); if(k<0) k=ls[i].lastIndexOf(':');
                if(k<1){ host.toast("قالب نادرست: "+ls[i]); return; }
                try{ pr[i]=Double.parseDouble(ls[i].substring(k+1).trim().replace('٫','.').replace(',','.')); }catch(Exception ex){ host.toast("عدد نادرست: "+ls[i]); return; }
                if(pr[i]<0||pr[i]>1){ host.toast("احتمال باید بین 0 و 1 باشد: "+ls[i]); return; }
                nm[i]=ls[i].substring(0,k).trim();
            }
            StringBuilder sb=new StringBuilder("ETA - "+t+"\nفراوانی آغاز: "+sci(f)+" در سال\n\n");
            int n=ls.length; double total=0;
            for(int mask=0;mask<(1<<n);mask++){
                double p=1; StringBuilder path=new StringBuilder();
                for(int i=0;i<n;i++){
                    boolean ok=(mask&(1<<i))!=0;
                    p*=ok?pr[i]:(1-pr[i]);
                    path.append(nm[i]).append(ok?" موفق":" ناموفق"); if(i<n-1) path.append("، ");
                }
                total+=p;
                sb.append(path).append("\n   احتمال مسیر: ").append(sci(p)).append("  | فراوانی: ").append(sci(f*p)).append(" در سال\n");
            }
            sb.append("\nجمع احتمال مسیرها = ").append(sci(total)).append(" (باید 1 باشد)\nفرض: موانع مستقل‌اند. سناریویی که همه موانع در آن ناموفق باشند معمولاً بدترین پیامد است.");
            show(sb.toString());
        });
        form.addView(go);
    }

    private static String sci(double d){
        if(d==0) return "0";
        if(d>=0.001) return String.format(java.util.Locale.US,"%.4f",d);
        return String.format(java.util.Locale.US,"%.2e",d);
    }

    private static String fmt(double d){ return d==Math.floor(d)? String.valueOf((long)d) : String.format(java.util.Locale.US,"%.1f",d); }
}
