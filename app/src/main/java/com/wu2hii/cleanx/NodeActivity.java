package com.wu2hii.cleanx;

import android.app.*;
import android.os.Bundle;
import android.content.*;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.*;
import android.widget.*;
import com.wu2hii.cleanx.vpn.NodeUriParser;
import com.wu2hii.cleanx.vpn.NodeVault;
import java.util.ArrayList;

/** Local node manager. Raw credentials remain encrypted at rest. */
public final class NodeActivity extends Activity {
    private int dp(float n){return (int)(n*getResources().getDisplayMetrics().density+.5f);}
    private LinearLayout list,root;
    private ArrayList<String> links=new ArrayList<>();
    private final int white=0xfff3f6ff,muted=0xff8e9db8,accent=0xff829cff;
    private TextView status;
    private GradientDrawable bg(int color,int radius){GradientDrawable d=new GradientDrawable();d.setColor(color);d.setCornerRadius(dp(radius));d.setStroke(dp(1),0x263b5275);return d;}
    private TextView text(String s,int size,int color){TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setTextColor(color);return t;}
    private Button button(String s){Button b=new Button(this);b.setText(s);b.setAllCaps(false);b.setTextColor(white);b.setTextSize(13);b.setBackground(bg(0xff26365c,17));return b;}
    @Override public void onCreate(Bundle b){super.onCreate(b);getWindow().setStatusBarColor(0xff080d18);getWindow().setNavigationBarColor(0xff080d18);
        ScrollView scroll=new ScrollView(this);scroll.setFillViewport(true);root=new LinearLayout(this);root.setOrientation(1);root.setPadding(dp(20),dp(18),dp(20),dp(30));root.setBackgroundColor(0xff080d18);scroll.addView(root);setContentView(scroll);
        TextView back=text("‹  AURA VPN",13,accent);back.setPadding(0,0,0,dp(22));root.addView(back);back.setOnClickListener(v->finish());
        TextView title=text("Your locations",29,white);title.setTypeface(null,Typeface.BOLD);root.addView(title);
        TextView sub=text("节点仅保存在本机，并使用 Android Keystore 加密。",12,muted);sub.setPadding(0,dp(7),0,dp(18));root.addView(sub);
        LinearLayout addCard=new LinearLayout(this);addCard.setOrientation(1);addCard.setPadding(dp(15),dp(15),dp(15),dp(15));addCard.setBackground(bg(0xff101a2b,22));root.addView(addCard);
        TextView heading=text("ADD A CONFIGURATION",10,accent);heading.setLetterSpacing(.12f);addCard.addView(heading);
        EditText input=new EditText(this);input.setHint("粘贴 VLESS / Hysteria2 分享链接");input.setHintTextColor(0xff71819b);input.setTextColor(white);input.setTextSize(12);input.setSingleLine(false);input.setMinLines(3);input.setMaxLines(7);input.setPadding(dp(10),dp(10),dp(10),dp(10));input.setBackground(bg(0xff0b1322,14));LinearLayout.LayoutParams ip=new LinearLayout.LayoutParams(-1,-2);ip.topMargin=dp(12);addCard.addView(input,ip);
        Button add=button("加密保存节点");LinearLayout.LayoutParams ap=new LinearLayout.LayoutParams(-1,-2);ap.topMargin=dp(10);addCard.addView(add,ap);
        status=text("支持当前解析器验证过的 VLESS WS+TLS 与 Hysteria2 TLS 配置。",11,muted);status.setPadding(0,dp(10),0,0);addCard.addView(status);
        add.setOnClickListener(v->addNodes(input));
        Button paste=button("从剪贴板粘贴");LinearLayout.LayoutParams cp=new LinearLayout.LayoutParams(-1,-2);cp.topMargin=dp(9);root.addView(paste,cp);
        paste.setOnClickListener(v->{try{ClipboardManager cm=(ClipboardManager)getSystemService(CLIPBOARD_SERVICE);if(cm!=null&&cm.hasPrimaryClip()&&cm.getPrimaryClip().getItemCount()>0){CharSequence c=cm.getPrimaryClip().getItemAt(0).coerceToText(this);if(c!=null)input.setText(c);}}catch(Exception e){status.setText("读取剪贴板失败，请手动粘贴。");}});
        TextView label=text("SAVED NODES",10,muted);label.setLetterSpacing(.14f);label.setPadding(dp(2),dp(25),0,dp(10));root.addView(label);
        list=new LinearLayout(this);list.setOrientation(1);root.addView(list);
        load();
    }
    private void load(){try{links=NodeVault.load(this);render();}catch(Exception e){status.setText("无法解密节点库。为保护数据，未尝试明文恢复。");}}
    private void addNodes(EditText input){
        String raw=input.getText().toString().trim();if(raw.isEmpty()){status.setText("请先粘贴节点分享链接。");return;}
        String[] lines=raw.split("\\r?\\n");ArrayList<String> accepted=new ArrayList<>();int rejected=0;
        for(String line:lines){String value=line.trim();if(value.isEmpty())continue;try{NodeUriParser.parse(value);if(!links.contains(value)&&!accepted.contains(value))accepted.add(value);}catch(Exception e){rejected++;}}
        if(accepted.isEmpty()){status.setText(rejected>0?"没有可保存的有效节点。请检查链接格式和协议参数。":"这些节点已存在。");return;}
        ArrayList<String> next=new ArrayList<>(links);next.addAll(accepted);
        try{NodeVault.save(this,next);links=next;input.setText("");status.setText("已加密保存 "+accepted.size()+" 个节点"+(rejected>0?"，跳过 "+rejected+" 条无效链接":""));render();}
        catch(Exception e){status.setText("保存失败。节点未被添加到列表。");}
    }
    private void render(){
        list.removeAllViews();
        if(links.isEmpty()){TextView empty=text("No nodes yet\n粘贴分享链接即可添加。",13,muted);empty.setGravity(Gravity.CENTER);empty.setPadding(0,dp(26),0,dp(26));list.addView(empty);return;}
        for(int i=0;i<links.size();i++){final int index=i;String name="Private node";String protocol="";try{NodeUriParser.Node n=NodeUriParser.parse(links.get(i));name=n.name;protocol=n.protocol==NodeUriParser.Protocol.VLESS?"VLESS · TLS":"Hysteria2 · TLS";}catch(Exception ignored){}final String displayName=name;
            LinearLayout card=new LinearLayout(this);card.setGravity(Gravity.CENTER_VERTICAL);card.setPadding(dp(14),dp(14),dp(10),dp(14));card.setBackground(bg(0xff101a2b,18));LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);lp.bottomMargin=dp(9);list.addView(card,lp);
            LinearLayout info=new LinearLayout(this);info.setOrientation(1);TextView title=text(displayName,14,white);title.setTypeface(null,Typeface.BOLD);info.addView(title);TextView detail=text(protocol+"  ·  Stored encrypted",10,muted);detail.setPadding(0,dp(5),0,0);info.addView(detail);card.addView(info,new LinearLayout.LayoutParams(0,-2,1));int selected=getSharedPreferences("vpn_ui",MODE_PRIVATE).getInt("selected_node",-1);TextView select=text(selected==index?"✓":"SELECT",9,selected==index?0xff65e6d1:accent);select.setPadding(dp(7),dp(5),dp(7),dp(5));card.addView(select);card.setOnClickListener(v->{getSharedPreferences("vpn_ui",MODE_PRIVATE).edit().putInt("selected_node",index).apply();status.setText("已选择节点："+displayName+"。返回首页即可连接。");render();});
            TextView remove=text("×",24,0xffff718b);remove.setGravity(Gravity.CENTER);card.addView(remove,new LinearLayout.LayoutParams(dp(38),dp(44)));remove.setOnClickListener(v->new AlertDialog.Builder(this).setTitle("删除节点？").setMessage("该节点将从本机加密存储中移除。").setNegativeButton("取消",null).setPositiveButton("删除",(d,w)->{ArrayList<String> next=new ArrayList<>(links);next.remove(index);try{NodeVault.save(this,next);int selectedIndex=getSharedPreferences("vpn_ui",MODE_PRIVATE).getInt("selected_node",-1);if(selectedIndex==index)selectedIndex=-1;else if(selectedIndex>index)selectedIndex--;getSharedPreferences("vpn_ui",MODE_PRIVATE).edit().putInt("selected_node",selectedIndex).apply();links=next;render();}catch(Exception e){status.setText("删除失败。");}}).show());
        }
    }
}
