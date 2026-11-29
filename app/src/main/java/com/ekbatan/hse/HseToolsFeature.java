package com.ekbatan.hse;

import android.view.View;
import android.widget.*;
import com.ekbatan.hse.ui.HseFeature;
import java.util.ArrayList;

/** دستیار آفلاین (بدون مدل)، چک‌لیست‌های بازرسی و ماتریس ریسک ۵×۵. */
public final class HseToolsFeature implements HseFeature {
    private final MainActivity host;
    public HseToolsFeature(MainActivity host){ if(host==null) throw new IllegalArgumentException("host == null"); this.host=host; }
    @Override public String key(){ return "hse-tools"; }
    @Override public String title(){ return "دستیار و ابزار HSE"; }
    @Override public String icon(){ return "🧰"; }

    private static final String[][] LISTS = {
        {"کار در ارتفاع","هارنس تمام‌بدن سالم و دارای برچسب بازرسی است|نقطه اتصال مهار مطمئن و مقاوم است|داربست دارای مجوز و تگ سبز است|کف و نرده‌ها (دست‌انداز، زیرپایی) کامل است|راه‌های بازشو و لبه‌ها محافظ‌گذاری شده|ابزار به‌صورت مهار شده است (سقوط اشیا)|زیر محل کار محصور و علامت‌گذاری شده|شرایط جوی (باد، باران) بررسی شد|مجوز کار صادر و امضا شده است|طرح نجات و امدادگر مشخص است"},
        {"فضای بسته","مجوز ورود به فضای بسته صادر شده|ایزولاسیون انرژی‌ها (قفل و برچسب) انجام شده|گاز‌سنجی (O2، LEL، H2S، CO) انجام و ثبت شده|تهویه مناسب برقرار است|نگهبان بیرون از فضا حضور دارد|ارتباط (رادیو/علامت) برقرار است|تجهیزات نجات (سه‌پایه، طناب) آماده است|تجهیزات حفاظت تنفسی مناسب است|روشنایی ضدانفجار است|افراد مجاز و آموزش‌دیده مشخص هستند"},
        {"ایمنی برق","تابلو دارای برچسب و درب بسته است|کابل‌ها بدون بریدگی و اتصال غیراستاندارد|ارت و کلید حفاظت جان (RCD) سالم است|قفل و برچسب (LOTO) هنگام تعمیر اجرا شده|فاصله ایمن از خطوط برق رعایت شده|تجهیزات برقی مناسب محیط (IP) هستند|سیم‌کشی موقت زمین‌کشی‌شده و بالاتر از کف|تابلو خاموش‌کننده CO2 و راه دسترسی آزاد دارد|دستکش و ابزار عایق سالم است|فقط افراد صلاحیت‌دار کار می‌کنند"},
        {"آتش‌سوزی","کپسول‌ها شارژ و دارای تاریخ بازرسی هستند|مسیر خروج اضطراری آزاد و علامت‌دار است|آشکارساز و آلارم دود فعال است|مواد قابل اشتعال جدا و استاندارد نگهداری شود|مجوز کار گرم (جوشکاری/برشکاری) صادر شده|ناظر آتش حضور دارد|شیر و شلنگ آتش‌نشانی در دسترس است|نقطه تجمع مشخص و آموزش داده شده|تمرین اطفاء/تخلیه برگزار شده|اتصال زمین مخازن و تجهیزات برقرار است"}
    };

    private static final String[] LVL_P = {"", "۱ بسیار نادر","۲ نادر","۳ ممکن","۴ محتمل","۵ تقریباً قطعی"};
    private static final String[] LVL_S = {"", "۱ ناچیز","۲ جزئی","۳ متوسط","۴ شدید","۵ فاجعه‌بار"};

    @Override public View build(){
        LinearLayout c=host.card(); c.addView(host.sectionHead(icon(),title()));
        // ---- دستیار
        c.addView(host.text("🔎 دستیار آفلاین: سؤال را بنویسید؛ بندهای مرتبط از کتاب‌ها و PDFها همراه شماره صفحه نمایش داده می‌شود (بدون نیاز به مدل/اینترنت).",13,host.MUTED));
        EditText q=host.input("مثلاً: ورود به فضای بسته چه شرایطی دارد؟");
        c.addView(q);
        Button ask=host.action("پرسیدن",host.BLUE); c.addView(ask,new LinearLayout.LayoutParams(-1,host.dp(48)));
        TextView ans=host.text("",13,host.INK); ans.setTextIsSelectable(true); ans.setPadding(0,host.dp(8),0,host.dp(8)); c.addView(ans);
        ask.setOnClickListener(v->{
            final String s=q.getText().toString().trim(); if(s.isEmpty()){ans.setText("سؤال را وارد کنید.");return;}
            ans.setText("در حال جست‌وجو…"); final LibraryDb d=host.db;
            host.submitIo(()->{
                String out; try{
                    ArrayList<LibraryDb.SearchHit> hits=d.searchHits(s);
                    if(hits.isEmpty()) out="موردی پیدا نشد. عبارت ساده‌تر یا کلیدواژه (مثل «ارتفاع»، «ارت») امتحان کنید.";
                    else{ StringBuilder b=new StringBuilder(); int n=Math.min(5,hits.size());
                        for(int i=0;i<n;i++){ LibraryDb.SearchHit h=hits.get(i); b.append(i+1).append(") ").append(h.title).append(" — صفحه ").append(h.page).append("\n").append(h.snippet==null?"":h.snippet).append("\n\n"); }
                        out=b.toString().trim(); }
                }catch(Exception e){ out="خطا در جست‌وجو: "+e.getMessage(); }
                final String r=out; host.postUi(()->ans.setText(r)); });
        });
        // ---- چک‌لیست
        c.addView(host.sectionHead("✅","چک‌لیست بازرسی"));
        final Spinner sp=new Spinner(host); String[] names=new String[LISTS.length]; for(int i=0;i<LISTS.length;i++)names[i]=LISTS[i][0];
        sp.setAdapter(new ArrayAdapter<>(host,android.R.layout.simple_spinner_dropdown_item,names)); c.addView(sp);
        final LinearLayout box=new LinearLayout(host); box.setOrientation(LinearLayout.VERTICAL); c.addView(box);
        final ArrayList<CheckBox> boxes=new ArrayList<>();
        sp.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener(){
            @Override public void onItemSelected(AdapterView<?> p,View v,int pos,long id){
                box.removeAllViews(); boxes.clear();
                for(String it:LISTS[pos][1].split("\\|")){ CheckBox cb=new CheckBox(host); cb.setText(it); cb.setTextSize(14); boxes.add(cb); box.addView(cb); } }
            @Override public void onNothingSelected(AdapterView<?> p){} });
        Button pdf=host.outline("📄 خروجی PDF / چاپ چک‌لیست"); c.addView(pdf,new LinearLayout.LayoutParams(-1,host.dp(48)));
        pdf.setOnClickListener(v->{
            StringBuilder b=new StringBuilder("چک‌لیست بازرسی: "+names[sp.getSelectedItemPosition()]+"\n\n"); int bad=0;
            for(CheckBox cb:boxes){ b.append(cb.isChecked()?"[✓] ":"[✗] ").append(cb.getText()).append("\n"); if(!cb.isChecked())bad++; }
            b.append("\nموارد نامنطبق: ").append(bad).append(" از ").append(boxes.size());
            ExportPrintManager.print(host,"HSE-Checklist",b.toString()); });
        // ---- ماتریس ریسک
        c.addView(host.sectionHead("🎯","ماتریس ریسک ۵×۵"));
        final Spinner ps=new Spinner(host),ss=new Spinner(host);
        ps.setAdapter(new ArrayAdapter<>(host,android.R.layout.simple_spinner_dropdown_item,java.util.Arrays.copyOfRange(LVL_P,1,6)));
        ss.setAdapter(new ArrayAdapter<>(host,android.R.layout.simple_spinner_dropdown_item,java.util.Arrays.copyOfRange(LVL_S,1,6)));
        c.addView(host.text("احتمال:",13,host.MUTED)); c.addView(ps); c.addView(host.text("شدت پیامد:",13,host.MUTED)); c.addView(ss);
        Button calc=host.action("محاسبه ریسک",host.ORANGE); c.addView(calc,new LinearLayout.LayoutParams(-1,host.dp(48)));
        TextView rr=host.text("",14,host.INK); rr.setPadding(0,host.dp(8),0,0); c.addView(rr);
        calc.setOnClickListener(v->{ int sc=(ps.getSelectedItemPosition()+1)*(ss.getSelectedItemPosition()+1); rr.setText(riskText(sc)); });
        host.addCard(c); return c;
    }

    static String riskText(int s){
        String lv,act;
        if(s<=4){lv="🟢 کم";act="با کنترل‌های موجود ادامه کار؛ پایش دوره‌ای.";}
        else if(s<=9){lv="🟡 متوسط";act="کنترل‌های اضافی و آموزش؛ بازنگری ظرف یک ماه.";}
        else if(s<=16){lv="🟠 زیاد";act="اقدام اصلاحی فوری (حذف/جایگزینی/کنترل مهندسی)؛ مسئول و مهلت تعیین شود.";}
        else{lv="🔴 بحرانی";act="توقف کار تا کاهش ریسک؛ گزارش به مدیریت.";}
        return "امتیاز ریسک: "+s+" از ۲۵ — "+lv+"\nاقدام پیشنهادی: "+act;
    }
}
