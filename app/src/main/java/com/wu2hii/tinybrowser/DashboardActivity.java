package com.wu2hii.cleanx;

import android.app.*;
import android.content.*;
import android.graphics.*;
import android.graphics.drawable.GradientDrawable;
import android.os.*;
import android.view.*;
import android.view.animation.*;
import android.widget.*;
import java.util.*;

public class DashboardActivity extends Activity {
    private int dp(float n){return (int)(n*getResources().getDisplayMetrics().density+.5f);}
    private LinearLayout page;
    private FrameLayout stage;
    private int white=Color.WHITE, muted=0xffa9bdd8;
    private int pref(String key,int fallback){return getSharedPreferences("ui_settings",MODE_PRIVATE).getInt(key,fallback);}
    private int styled(int color,int alpha){return (color & 0x00ffffff) | (Math.max(0,Math.min(255,alpha))<<24);}
    @Override public void onCreate(Bundle b){super.onCreate(b);
        getWindow().setStatusBarColor(0xff0b1428);getWindow().setNavigationBarColor(0xff0b1428);
        ReiWallpaper.rotateForLaunch(this);
        splash();
    }
    @Override protected void onResume(){super.onResume();if(stage!=null)ReiWallpaper.apply(this,stage);if(page!=null)home();}
    private void splash(){
        FrameLayout frame=new FrameLayout(this);
        stage=frame;
        ReiWallpaper.apply(this,frame);
        LinearLayout center=new LinearLayout(this);center.setGravity(Gravity.CENTER);center.setOrientation(1);
        TextView logo=new TextView(this);logo.setText("wu2hii");logo.setTextColor(white);logo.setTextSize(43);logo.setTypeface(Typeface.create("serif",Typeface.ITALIC));
        logo.setLetterSpacing(.035f);logo.setGravity(Gravity.CENTER);
        TextView sub=new TextView(this);sub.setText("PERSONAL TOOLBOX");sub.setTextColor(0xff9bc9e7);sub.setTextSize(10);sub.setLetterSpacing(.32f);sub.setGravity(Gravity.CENTER);
        center.addView(logo);center.addView(sub);frame.addView(center,new FrameLayout.LayoutParams(-1,-1));
        logo.setAlpha(0f);logo.setScaleX(.88f);logo.setScaleY(.88f);
        setContentView(frame);
        logo.animate().alpha(1).scaleX(1).scaleY(1).setDuration(950).setInterpolator(new DecelerateInterpolator()).withEndAction(()->{
            sub.animate().alpha(1).setDuration(300).withEndAction(()->{center.animate().alpha(0f).setDuration(160).withEndAction(()->{frame.removeView(center);home();}).start();}).start();
        }).start();
    }
    private void home(){
        ScrollView scroll=new ScrollView(this);scroll.setFillViewport(true);scroll.setOverScrollMode(View.OVER_SCROLL_NEVER);
        page=new LinearLayout(this);page.setOrientation(1);page.setPadding(dp(18),dp(18),dp(18),dp(28));
        page.setBackgroundColor(Color.TRANSPARENT);
        scroll.addView(page);if(stage.getChildCount()>0)stage.removeAllViews();stage.addView(scroll,new FrameLayout.LayoutParams(-1,-1));
        LinearLayout top=new LinearLayout(this);top.setGravity(Gravity.CENTER_VERTICAL);top.setOrientation(0);
        LinearLayout heading=new LinearLayout(this);heading.setOrientation(1);
        TextView eyebrow=label("PERSONAL TOOLBOX  /  01",10,0xff86c9df);eyebrow.setLetterSpacing(.2f);heading.addView(eyebrow);
        TextView title=label("wu2hii",36,white);title.setTypeface(Typeface.create("serif",Typeface.ITALIC));heading.addView(title);
        top.addView(heading,new LinearLayout.LayoutParams(0,-2,1));
        TextView gear=label("⚙  设置",14,0xffe4f3ff);gear.setTypeface(null,Typeface.BOLD);gear.setGravity(Gravity.CENTER);gear.setBackground(panel().getBackground());top.addView(gear,new LinearLayout.LayoutParams(dp(78),dp(48)));
        gear.setOnClickListener(v->{v.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY);Intent i=new Intent(this,ToolActivity.class);i.putExtra("tool","settings");startActivity(i);overridePendingTransition(0,0);});
        page.addView(top);
        TextView desc=label("把常用工具，收进一个清透的空间。",13,muted);desc.setPadding(0,dp(2),0,dp(18));page.addView(desc);
        glassPanel("QUICK ACCESS","轻量、离线优先 · 按需开启权限");
        section("系统与清理");
        addTool("✦","设备信息","电池、系统版本、存储概览","device");
        addTool("⌁","CleanX 文件清理","扫描候选文件，逐项确认后处理","clean");
        addTool("▤","文件管理","授权目录浏览、创建文件夹、打开与删除","file");
        section("隐私与网络");
        addTool("◉","Aura VPN","全局代理 · 隐私优先 · 加密连接","vpn");
        section("网络工具");
        addTool("⌁","网络诊断","网络状态、DNS 查询、延迟与下载测速","network");
        section("计算与效率");
        addTool("＋","计算器","大按键布局 · 科学计算 · 历史结果","calc");
        addTool("◷","秒表与计时器","正计时、倒计时","timer");
        addTool("⇄","单位换算","长度、质量、温度、面积、体积与速度","convert");
        addTool("Aa","文本工具","字数统计、大小写转换、空白整理","text");
        addTool("▦","二维码生成器","离线生成网址和文本二维码","qr");
        addTool("◴","历史上的今天","回看这一天发生的历史事件","history");
        addTool("♟","小游戏","2048 数字合并、反应速度测试","games");
        section("编码与开发");
        addTool("⌘","Base64 编解码","文本编码与解码，支持中文","base64");
        addTool("#","文本哈希","计算 SHA-256 摘要","hash");
        addTool("◷","时间戳转换","Unix 秒与毫秒时间戳互转","timestamp");
        section("文字与开发");
        addTool("♧","密码生成器","SecureRandom 随机密码","password");
        addTool("⌁","URL 编解码","网址参数编码与解码","url");
        addTool("{}","JSON 格式化","校验、格式化与压缩 JSON","json");
        addTool("⇄","进制转换","文本、HEX、二进制互转","radix");
        addTool("〰","摩斯电码","文字与摩斯电码互转","morse");
        section("图片与文件");
        addTool("▶","视频下载","Instagram、TikTok、X 链接识别与下载入口","video");
        addTool("▧","图片压缩与缩放","本地处理图片并另存，不覆盖原图","image");
        addTool("#","文件 SHA-256","计算文件 SHA-256 摘要","filehash");
        section("传感器与实用工具");
        addTool("⌖","指南针","使用设备磁力传感器","compass");
        addTool("▣","手电筒","使用设备闪光灯","flash");
        TextView foot=label("DESIGNED BY wu2hii  ·  OFFLINE FIRST",9,0xff7189a9);foot.setGravity(Gravity.CENTER);foot.setPadding(0,dp(24),0,dp(4));page.addView(foot);
        for(int i=0;i<page.getChildCount();i++){View v=page.getChildAt(i);v.setAlpha(0f);v.animate().alpha(1f).setStartDelay(i*16L).setDuration(160).setInterpolator(new DecelerateInterpolator()).start();}
    }
    private void glassPanel(String a,String b){
        LinearLayout box=panel();box.setPadding(dp(17),dp(15),dp(17),dp(15));
        TextView t=label(a,10,0xff8bd7e6);t.setLetterSpacing(.18f);box.addView(t);
        TextView s=label(b,13,white);s.setPadding(0,dp(7),0,0);box.addView(s);
        LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);lp.bottomMargin=dp(18);page.addView(box,lp);
    }
    private void section(String s){TextView t=label(s,15,styled(pref("text_color",0xffffffff),pref("text_alpha",255)));t.setTypeface(null,1);t.setPadding(dp(2),dp(12),0,dp(7));page.addView(t);}
    private void addTool(String icon,String name,String detail,String key){
        LinearLayout box=panel();box.setOrientation(0);box.setGravity(Gravity.CENTER_VERTICAL);box.setPadding(dp(14),dp(13),dp(12),dp(13));
        TextView symbol=label(icon,23,styled(pref("icon_color",0xff9de6e7),pref("icon_alpha",255)));symbol.setGravity(Gravity.CENTER);box.addView(symbol,new LinearLayout.LayoutParams(dp(42),dp(42)));
        LinearLayout texts=new LinearLayout(this);texts.setOrientation(1);texts.setPadding(dp(10),0,0,0);
        texts.addView(label(name,14,styled(pref("text_color",0xffffffff),pref("text_alpha",255))));TextView sub=label(detail,11,styled(pref("text_color",0xffa9bdd8),pref("text_alpha",255)));sub.setPadding(0,dp(3),0,0);texts.addView(sub);
        box.addView(texts,new LinearLayout.LayoutParams(0,-2,1));TextView arrow=label("›",25,0xff91b9d8);box.addView(arrow);
        LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);lp.bottomMargin=dp(9);page.addView(box,lp);
        box.setOnClickListener(v->{v.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY);Intent i=new Intent(this,ToolActivity.class);i.putExtra("tool",key);startActivity(i);overridePendingTransition(0,0);});
        box.setOnTouchListener((v,e)->{if(e.getAction()==MotionEvent.ACTION_DOWN){v.animate().scaleX(.965f).scaleY(.965f).alpha(.88f).setDuration(80).start();}if(e.getAction()==MotionEvent.ACTION_UP||e.getAction()==MotionEvent.ACTION_CANCEL)v.animate().scaleX(1).scaleY(1).alpha(1f).setDuration(170).setInterpolator(new OvershootInterpolator(1.15f)).start();return false;});
    }
    private LinearLayout panel(){
        LinearLayout b=new LinearLayout(this);b.setOrientation(1);
        GradientDrawable d=new GradientDrawable(GradientDrawable.Orientation.TL_BR,new int[]{0x3d9bd5ed,0x1f739fc7,0x183b6c9d});d.setCornerRadius(dp(22));d.setStroke(dp(1),0x668bd7ed);
        b.setBackground(d);b.setElevation(dp(3));return b;
    }
    private TextView label(String s,int size,int color){TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setTextColor(color);return t;}
}
