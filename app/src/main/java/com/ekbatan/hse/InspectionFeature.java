package com.ekbatan.hse;

import android.content.SharedPreferences;
import android.view.View;
import android.widget.*;
import com.ekbatan.hse.ui.HseFeature;
import java.util.ArrayList;
import org.json.JSONArray;
import org.json.JSONObject;

/** چک‌لیست بازرسی با امتیازدهی و پیگیری اقدام‌های اصلاحی. */
public final class InspectionFeature implements HseFeature {
    private final MainActivity host;
    private LinearLayout itemsBox, actionsBox;
    private TextView scoreView;
    private int[] answers = new int[0]; // 0 بدون پاسخ، 1 مطابق، 2 نامطابق، 3 نامربوط
    private String[] current = new String[0];

    public InspectionFeature(MainActivity host){ if(host==null) throw new IllegalArgumentException("host == null"); this.host=host; }
    @Override public String key(){ return "inspection"; }
    @Override public String title(){ return "بازرسی و اقدام اصلاحی"; }
    @Override public String icon(){ return ""; }

    private static final String[] NAMES={"بازرسی عمومی محیط کار","ایمنی برق","ایمنی حریق","کار در ارتفاع و داربست","تجهیزات حفاظت فردی (PPE)"};
    private static final String[][] LISTS={
        {"مسیرهای عبور آزاد و بدون مانع است","کف خشک و بدون خطر لغزش است","روشنایی کافی است","علائم ایمنی نصب و خوانا است","جعبه کمک‌های اولیه کامل و در دسترس است","محل نگهداری مواد مرتب و ایمن است","خروج اضطراری مشخص و بدون مانع است","نظافت و نظم کارگاه رعایت شده است"},
        {"تابلوهای برق بسته و برچسب‌دار است","سیم‌ها و کابل‌ها بدون آسیب و لخت‌شدگی است","محافظ جریان نشتی (RCD) نصب و تست شده است","اتصال زمین برقرار است","از کشِ برق اضافه (چندراهی زنجیره‌ای) استفاده نشده است","قفل و برچسب (LOTO) در تعمیرات اجرا می‌شود","پریزها و کلیدها سالم است"},
        {"کپسول‌های آتش‌نشانی شارژ و دارای برچسب بازرسی است","مسیر دسترسی به کپسول آزاد است","آشکارساز یا آلارم حریق سالم است","نقشه تخلیه نصب شده است","مواد قابل‌اشتعال به‌درستی نگهداری می‌شود","کارکنان آموزش اطفای حریق دیده‌اند","درهای خروج اضطراری قفل نیست"},
        {"کارگران هارنس و قلاب ایمنی دارند","نقطه اتصال مطمئن مشخص است","داربست بازرسی و برچسب‌دار است","نرده‌ها و پاخورها کامل است","پله و نردبان سالم و ثابت است","کف سکو کامل و مهار شده است","مجوز کار در ارتفاع صادر شده است"},
        {"کلاه ایمنی استفاده می‌شود","کفش ایمنی استفاده می‌شود","عینک یا شیلد محافظ استفاده می‌شود","دستکش مناسب کار استفاده می‌شود","حفاظ گوش در محیط پرصدا استفاده می‌شود","ماسک یا تنفسی مناسب موجود است","PPE سالم و تاریخ‌مصرف‌دار معتبر است"}
    };

    private SharedPreferences prefs(){ return host.getSharedPreferences("hse_actions",android.content.Context.MODE_PRIVATE); }

    @Override public View build(){
        LinearLayout root=new LinearLayout(host); root.setOrientation(LinearLayout.VERTICAL);
        LinearLayout c=host.card();
        c.addView(host.sectionHead("",title()));
        c.addView(host.text("یک چک‌لیست انتخاب کنید، هر مورد را مشخص کنید. موارد نامطابق می‌تواند به اقدام اصلاحی تبدیل شود.",12,host.MUTED));
        host.gapIn(c,8);
        final Spinner sp=new Spinner(host);
        sp.setAdapter(new ArrayAdapter<>(host,android.R.layout.simple_spinner_dropdown_item,NAMES));
        c.addView(sp);
        host.gapIn(c,6);
        scoreView=host.text("",15,host.NAVY); scoreView.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
        c.addView(scoreView);
        itemsBox=new LinearLayout(host); itemsBox.setOrientation(LinearLayout.VERTICAL); c.addView(itemsBox);
        host.gapIn(c,6);
        final EditText loc=host.input("محل بازرسی (مثلاً سوله ۲)"); c.addView(loc);
        host.gapIn(c,6);
        final EditText owner=host.input("مسئول پیگیری"); c.addView(owner);
        host.gapIn(c,6);
        Button make=host.action("ثبت اقدام برای موارد نامطابق",host.NAVY);
        make.setOnClickListener(v->{
            int n=0;
            long due=System.currentTimeMillis()+7L*24*3600*1000;
            for(int i=0;i<answers.length;i++) if(answers[i]==2){
                addAction(current[i],loc.getText().toString().trim(),owner.getText().toString().trim(),due); n++;
            }
            host.toast(n==0?"مورد نامطابقی ثبت نشده":n+" اقدام اصلاحی ثبت شد (مهلت پیش‌فرض ۷ روز)");
            renderActions();
        });
        c.addView(make);
        sp.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener(){
            @Override public void onItemSelected(AdapterView<?> p,View v,int pos,long id){ loadList(pos); }
            @Override public void onNothingSelected(AdapterView<?> p){}
        });
        root.addView(c);
        host.gapIn(root,10);
        LinearLayout a=host.card();
        a.addView(host.sectionHead("","اقدام‌های اصلاحی"));
        actionsBox=new LinearLayout(host); actionsBox.setOrientation(LinearLayout.VERTICAL); a.addView(actionsBox);
        root.addView(a);
        loadList(0); renderActions();
        return root;
    }

    private void loadList(int idx){
        current=LISTS[idx]; answers=new int[current.length];
        itemsBox.removeAllViews();
        for(int i=0;i<current.length;i++){
            final int pos=i;
            TextView q=host.text((i+1)+". "+current[i],13,host.INK); q.setPadding(0,host.dp(8),0,host.dp(2));
            itemsBox.addView(q);
            LinearLayout row=new LinearLayout(host);
            final Button ok=host.outline("مطابق"), bad=host.outline("نامطابق"), na=host.outline("نامربوط");
            final Button[] all={ok,bad,na};
            for(int k=0;k<3;k++){
                final int val=k+1;
                all[k].setOnClickListener(v->{ answers[pos]=val; paint(all,val); updateScore(); });
                row.addView(all[k],new LinearLayout.LayoutParams(0,host.dp(42),1));
            }
            itemsBox.addView(row);
        }
        updateScore();
    }
    private void paint(Button[] b,int val){
        int[] col={host.GREEN,host.RED,host.MUTED};
        for(int k=0;k<3;k++){
            boolean sel=(k+1)==val;
            b[k].setTextColor(sel?android.graphics.Color.WHITE:host.INK);
            b[k].setBackground(host.box(sel?col[k]:android.graphics.Color.WHITE,sel?col[k]:host.BORDER,host.dp(10)));
        }
    }
    private void updateScore(){
        int ok=0,bad=0,answered=0;
        for(int a:answers){ if(a==1){ok++;answered++;} else if(a==2){bad++;answered++;} }
        if(ok+bad==0){ scoreView.setText("امتیاز: هنوز پاسخی ثبت نشده"); return; }
        int pct=Math.round(100f*ok/(ok+bad));
        String st=pct>=90?"مطلوب":pct>=70?"نیازمند بهبود":"نامطلوب";
        scoreView.setText("امتیاز انطباق: "+pct+"٪ ("+st+")  |  نامطابق: "+bad);
    }

    private void addAction(String text,String loc,String owner,long due){
        try{
            JSONArray arr=new JSONArray(prefs().getString("list","[]"));
            JSONObject o=new JSONObject();
            o.put("text",text); o.put("loc",loc); o.put("owner",owner); o.put("due",due); o.put("done",false);
            arr.put(o);
            prefs().edit().putString("list",arr.toString()).apply();
        }catch(Exception ignored){}
    }

    private void renderActions(){
        actionsBox.removeAllViews();
        JSONArray arr;
        try{ arr=new JSONArray(prefs().getString("list","[]")); }catch(Exception e){ arr=new JSONArray(); }
        if(arr.length()==0){ actionsBox.addView(host.text("هنوز اقدام اصلاحی ثبت نشده است.",13,host.MUTED)); return; }
        final JSONArray data=arr;
        for(int i=0;i<data.length();i++){
            final int idx=i;
            JSONObject o=data.optJSONObject(i); if(o==null) continue;
            boolean done=o.optBoolean("done");
            long due=o.optLong("due");
            boolean late=!done && due<System.currentTimeMillis();
            String state=done?"انجام شد":late?"دارای تأخیر":"باز";
            String dateStr=new java.text.SimpleDateFormat("yyyy/MM/dd",java.util.Locale.US).format(new java.util.Date(due));
            String body=o.optString("text")+"\nمحل: "+o.optString("loc","-")+"  |  مسئول: "+o.optString("owner","-")+"\nمهلت: "+dateStr+"  |  وضعیت: "+state;
            TextView t=host.text(body,13,host.INK);
            t.setPadding(host.dp(12),host.dp(10),host.dp(12),host.dp(10));
            int edge=done?host.GREEN:late?host.RED:host.ORANGE;
            t.setBackground(host.box(android.graphics.Color.WHITE,edge,host.dp(10)));
            t.setOnClickListener(v->{
                try{
                    JSONObject x=data.getJSONObject(idx);
                    x.put("done",!x.optBoolean("done"));
                    prefs().edit().putString("list",data.toString()).apply();
                    renderActions();
                }catch(Exception ignored){}
            });
            t.setOnLongClickListener(v->{
                ArrayList<JSONObject> keep=new ArrayList<>();
                for(int k=0;k<data.length();k++) if(k!=idx) keep.add(data.optJSONObject(k));
                JSONArray n=new JSONArray(); for(JSONObject j:keep) n.put(j);
                prefs().edit().putString("list",n.toString()).apply();
                renderActions(); host.toast("حذف شد"); return true;
            });
            actionsBox.addView(t);
            host.gapIn(actionsBox,6);
        }
        actionsBox.addView(host.text("برای تغییر وضعیت، روی مورد بزنید؛ برای حذف، نگه دارید.",11,host.MUTED));
    }
}
