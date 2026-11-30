package com.ekbatan.hse;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.os.Bundle;
import android.print.PrintAttributes;
import android.print.PrintDocumentAdapter;
import android.print.PrintDocumentInfo;
import android.print.PageRange;
import android.print.PrintManager;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.graphics.pdf.PdfDocument;
import android.text.Layout;
import android.text.TextPaint;
import android.text.StaticLayout;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.File;
import java.util.Locale;

/** Offline copy/print helpers. No network or paid service is used. */
public final class ExportPrintManager {
    private ExportPrintManager() {}

    public static void copy(Context c, String label, String text) {
        ClipboardManager cm = (ClipboardManager)c.getSystemService(Context.CLIPBOARD_SERVICE);
        if (cm == null) throw new IllegalStateException("مدیریت کلیپ‌بورد در دسترس نیست");
        String value = text == null ? "" : text;
        cm.setPrimaryClip(ClipData.newPlainText(label == null ? "HSE AI PRO" : label, value));
    }

    public static File createPdf(File target, String title, String text) throws IOException {
        if(target==null) throw new IllegalArgumentException("target == null");
        String value=(text==null?"":text).trim(); if(value.isEmpty()) throw new IllegalArgumentException("داده‌ای برای PDF وجود ندارد");
        String ttl=(title==null||title.trim().isEmpty())?"HSE AI PRO":title.trim();
        File parent=target.getParentFile(); if(parent!=null&&!parent.exists()&&!parent.mkdirs()) throw new IOException("مسیر PDF قابل ایجاد نیست");
        int width=2480, height=3508, margin=180, top=380, bottom=240;
        TextPaint paint=new TextPaint(Paint.ANTI_ALIAS_FLAG|Paint.SUBPIXEL_TEXT_FLAG); paint.setColor(android.graphics.Color.rgb(20,30,50)); paint.setTextSize(42);
        int contentWidth=width-2*margin, contentHeight=height-top-bottom;
        StaticLayout layout=StaticLayout.Builder.obtain(value,0,value.length(),paint,contentWidth).setLineSpacing(10f,1f).setTextDirection(android.text.TextDirectionHeuristics.FIRSTSTRONG_RTL).setAlignment(Layout.Alignment.ALIGN_NORMAL).build();
        String date=new java.text.SimpleDateFormat("yyyy/MM/dd HH:mm",java.util.Locale.US).format(new java.util.Date());
        PdfDocument pdf=new PdfDocument();
        try{
            int pages=Math.max(1,(int)Math.ceil(layout.getHeight()/(double)contentHeight));
            for(int i=0;i<pages;i++){
                PdfDocument.Page page=pdf.startPage(new PdfDocument.PageInfo.Builder(width,height,i+1).create());
                Canvas canvas=page.getCanvas();
                Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
                p.setColor(android.graphics.Color.rgb(15,40,80)); canvas.drawRect(0,0,width,300,p);
                p.setColor(android.graphics.Color.rgb(0,150,160)); canvas.drawRect(0,300,width,314,p);
                p.setColor(android.graphics.Color.WHITE); p.setTypeface(Typeface.DEFAULT_BOLD);
                p.setTextSize(86); canvas.drawText("HSE AI PRO",margin,150,p);
                p.setTextSize(40); p.setTypeface(Typeface.DEFAULT); canvas.drawText(date,margin,230,p);
                p.setTextAlign(Paint.Align.RIGHT); p.setTextSize(62); p.setTypeface(Typeface.DEFAULT_BOLD);
                canvas.drawText(ttl.length()>40?ttl.substring(0,40):ttl,width-margin,170,p);
                canvas.save();
                canvas.clipRect(margin,top,width-margin,top+contentHeight);
                canvas.translate(margin,top-i*contentHeight);
                layout.draw(canvas);
                canvas.restore();
                Paint f=new Paint(Paint.ANTI_ALIAS_FLAG); f.setColor(android.graphics.Color.LTGRAY); canvas.drawRect(margin,height-190,width-margin,height-186,f);
                f.setColor(android.graphics.Color.GRAY); f.setTextSize(34);
                canvas.drawText("HSE AI PRO  |  "+(i+1)+" / "+pages,margin,height-120,f);
                pdf.finishPage(page);
            }
            try(FileOutputStream out=new FileOutputStream(target)){pdf.writeTo(out);out.flush();}
            return target;
        }finally{pdf.close();}
    }

    public static void print(Context c, String jobName, String text) {
        String value = text == null ? "" : text.trim();
        if (value.isEmpty()) throw new IllegalArgumentException("داده‌ای برای چاپ وجود ندارد");
        PrintManager pm = (PrintManager)c.getSystemService(Context.PRINT_SERVICE);
        if (pm == null) throw new IllegalStateException("سرویس چاپ در دسترس نیست");
        pm.print(jobName == null ? "HSE AI PRO" : jobName, new TextPrintAdapter(c, value),
                new PrintAttributes.Builder().setMediaSize(PrintAttributes.MediaSize.ISO_A4)
                        .setColorMode(PrintAttributes.COLOR_MODE_MONOCHROME).build());
    }

    private static final class TextPrintAdapter extends PrintDocumentAdapter {
        private final Context context;
        private final String text;
        private PrintAttributes attributes;
        private StaticLayout layout;
        private int pageHeight;
        private int pageWidth;

        TextPrintAdapter(Context context, String text) { this.context = context; this.text = text; }

        @Override public void onLayout(PrintAttributes oldAttributes, PrintAttributes newAttributes,
                                       android.os.CancellationSignal cancellationSignal,
                                       LayoutResultCallback callback, Bundle extras) {
            if (cancellationSignal.isCanceled()) { callback.onLayoutCancelled(); return; }
            attributes = newAttributes;
            android.print.PrintAttributes.Resolution res = newAttributes.getResolution();
            int dpi = res == null ? 300 : Math.max(72, res.getHorizontalDpi());
            pageWidth = Math.max(1, newAttributes.getMediaSize().getWidthMils() * dpi / 1000 - 2 * 90);
            pageHeight = Math.max(1, newAttributes.getMediaSize().getHeightMils() * dpi / 1000 - 2 * 90);
            TextPaint paint = new TextPaint(Paint.ANTI_ALIAS_FLAG | Paint.SUBPIXEL_TEXT_FLAG);
            paint.setColor(android.graphics.Color.BLACK);
            paint.setTextSize(Math.max(22, dpi * 10 / 72));
            paint.setTypeface(Typeface.create("sans", Typeface.NORMAL));
            layout = StaticLayout.Builder.obtain(text, 0, text.length(), paint, pageWidth)
                    .setAlignment(Layout.Alignment.ALIGN_NORMAL)
                    .setIncludePad(true).setLineSpacing(0, 1.15f)
                    .setTextDirection(android.text.TextDirectionHeuristics.FIRSTSTRONG_RTL)
                    .build();
            int pages = Math.max(1, (int)Math.ceil(layout.getHeight() / (double)pageHeight));
            PrintDocumentInfo info = new PrintDocumentInfo.Builder("HSE_AI_PRO_Print.pdf")
                    .setContentType(PrintDocumentInfo.CONTENT_TYPE_DOCUMENT).setPageCount(pages).build();
            callback.onLayoutFinished(info, !newAttributes.equals(oldAttributes));
        }

        @Override public void onWrite(PageRange[] pages, android.os.ParcelFileDescriptor destination,
                                      android.os.CancellationSignal cancellationSignal, WriteResultCallback callback) {
            if (layout == null || attributes == null) { callback.onWriteFailed("چیدمان چاپ آماده نیست"); return; }
            PdfDocument pdf = new PdfDocument();
            try (FileOutputStream out = new FileOutputStream(destination.getFileDescriptor())) {
                int totalPages = Math.max(1, (int)Math.ceil(layout.getHeight() / (double)pageHeight));
                java.util.ArrayList<PageRange> writtenRanges = new java.util.ArrayList<>();
                int rangeStart = -1, rangeEnd = -1;
                for (int pageNo = 0; pageNo < totalPages; pageNo++) {
                    if (cancellationSignal.isCanceled()) { callback.onWriteCancelled(); return; }
                    if (!includes(pages, pageNo)) continue;
                    PdfDocument.Page page = pdf.startPage(new PdfDocument.PageInfo.Builder(pageWidth + 180, pageHeight + 180, pageNo + 1).create());
                    Canvas canvas = page.getCanvas();
                    canvas.translate(90, 90 - pageNo * pageHeight);
                    layout.draw(canvas);
                    pdf.finishPage(page);
                    if (rangeStart < 0) rangeStart = pageNo;
                    rangeEnd = pageNo;
                }
                if (rangeStart >= 0) writtenRanges.add(new PageRange(rangeStart, rangeEnd));
                pdf.writeTo(out);
                callback.onWriteFinished(writtenRanges.isEmpty() ? new PageRange[0] : writtenRanges.toArray(new PageRange[0]));
            } catch (Exception e) {
                callback.onWriteFailed(e.getMessage() == null ? "خطا در تولید فایل چاپ" : e.getMessage());
            } finally { pdf.close(); }
        }

        private boolean includes(PageRange[] ranges, int page) {
            if (ranges == null || ranges.length == 0) return true;
            for (PageRange r : ranges) if (r.getStart() <= page && page <= r.getEnd()) return true;
            return false;
        }
    }
}
