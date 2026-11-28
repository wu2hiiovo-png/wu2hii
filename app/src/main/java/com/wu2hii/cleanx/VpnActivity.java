package com.wu2hii.cleanx;

import android.app.*;
import android.net.VpnService;
import android.os.*;
import android.graphics.*;
import android.graphics.drawable.GradientDrawable;
import android.content.*;
import android.view.*;
import android.view.animation.*;
import android.widget.*;

/**
 * Dedicated premium VPN client UI.
 * Connection state is intentionally not simulated; core/service integration is pending.
 */
public final class VpnActivity extends Activity {
    private final int bg=0xff080d18, surface=0xff101a2b, raised=0xff17243a;
    private final int primary=0xff829cff, mint=0xff65e6d1, text=0xfff3f6ff, muted=0xff8e9db8;
    private int dp(float n){return (int)(n*getResources().getDisplayMetrics().density+.5f);}
    private LinearLayout root, content;
    private OrbView orb;
    private TextView status, connectLabel, stateTag;
    private View stateDot;
    private String pendingConfig;
    private boolean receiverRegistered=false;
    private final android.content.BroadcastReceiver stateReceiver=new android.content.BroadcastReceiver(){@Override public void onReceive(Context context,Intent intent){updateConnectionUi();}};
    private int page=0;

    @Override public void onCreate(Bundle b){
        super.onCreate(b);
        getWindow().setStatusBarColor(bg);getWindow().setNavigationBarColor(bg);
        if(Build.VERSION.SDK_INT>=21)getWindow().getDecorView().setSystemUiVisibility(0);
        build();
    }
    private GradientDrawable shape(int color,int radius,int stroke){
        GradientDrawable d=new GradientDrawable();d.setColor(color);d.setCornerRadius(dp(radius));
        if(stroke!=0)d.setStroke(dp(1),stroke);return d;
    }
    private TextView label(String s,int size,int color){
        TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setTextColor(color);return t;
    }
    private void build(){
        FrameLayout frame=new FrameLayout(this);frame.setBackgroundColor(bg);
        View glow=new View(this);GradientDrawable g=new GradientDrawable(GradientDrawable.Orientation.TL_BR,new int[]{0x223f69ff,0x00101a2b,0x0065e6d1});g.setShape(GradientDrawable.OVAL);glow.setBackground(g);
        FrameLayout.LayoutParams gp=new FrameLayout.LayoutParams(dp(390),dp(390),Gravity.TOP|Gravity.CENTER_HORIZONTAL);gp.topMargin=dp(-150);frame.addView(glow,gp);
        ScrollView scroll=new ScrollView(this);scroll.setFillViewport(true);scroll.setClipToPadding(false);scroll.setOverScrollMode(View.OVER_SCROLL_NEVER);
        root=new LinearLayout(this);root.setOrientation(1);root.setPadding(dp(22),dp(14),dp(22),dp(28));
        scroll.addView(root);frame.addView(scroll,new FrameLayout.LayoutParams(-1,-1));setContentView(frame);
        topBar();
        hero();
        statusCard();
        quickStats();
        bottomNav();
        for(int i=0;i<root.getChildCount();i++){View v=root.getChildAt(i);v.setAlpha(0);v.setTranslationY(dp(12));v.animate().alpha(1).translationY(0).setStartDelay(i*55L).setDuration(360).setInterpolator(new DecelerateInterpolator()).start();}
    }
    private void topBar(){
        LinearLayout row=new LinearLayout(this);row.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout brand=new LinearLayout(this);brand.setGravity(Gravity.CENTER_VERTICAL);
        TextView mark=label("✦",22,primary);mark.setGravity(Gravity.CENTER);mark.setBackground(shape(0x223f69ff,14,0x557f9cff));brand.addView(mark,new LinearLayout.LayoutParams(dp(42),dp(42)));
        LinearLayout names=new LinearLayout(this);names.setOrientation(1);names.setPadding(dp(11),0,0,0);
        TextView name=label("A U R A",17,text);name.setTypeface(null,Typeface.BOLD);name.setLetterSpacing(.16f);names.addView(name);
        TextView sub=label("PRIVATE NETWORK",9,muted);sub.setLetterSpacing(.17f);names.addView(sub);brand.addView(names);
        row.addView(brand,new LinearLayout.LayoutParams(0,-2,1));
        TextView shield=label("◈  PRIVACY",10,mint);shield.setLetterSpacing(.08f);shield.setPadding(dp(12),dp(9),dp(12),dp(9));shield.setBackground(shape(0x1d65e6d1,18,0x4465e6d1));row.addView(shield);
        root.addView(row);
    }
    private void hero(){
        TextView eyebrow=label("YOUR CONNECTION, REIMAGINED",10,muted);eyebrow.setLetterSpacing(.18f);eyebrow.setGravity(Gravity.CENTER);eyebrow.setPadding(0,dp(30),0,dp(4));root.addView(eyebrow);
        TextView title=label("Move freely.",32,text);title.setTypeface(Typeface.create("sans-serif-medium",Typeface.NORMAL));title.setGravity(Gravity.CENTER);root.addView(title);
        TextView desc=label("A quieter, safer way to explore.",13,muted);desc.setGravity(Gravity.CENTER);desc.setPadding(0,dp(6),0,0);root.addView(desc);
        FrameLayout stage=new FrameLayout(this);stage.setClipChildren(false);stage.setClipToPadding(false);
        orb=new OrbView(this);FrameLayout.LayoutParams op=new FrameLayout.LayoutParams(dp(260),dp(260),Gravity.CENTER);stage.addView(orb,op);
        TextView tap=label("◉",25,text);tap.setGravity(Gravity.CENTER);tap.setShadowLayer(dp(20),0,0,0xff809aff);FrameLayout.LayoutParams tp=new FrameLayout.LayoutParams(dp(86),dp(86),Gravity.CENTER);tap.setBackground(shape(0xff17243d,50,0x887f9cff));stage.addView(tap,tp);
        LinearLayout.LayoutParams sp=new LinearLayout.LayoutParams(-1,dp(280));sp.topMargin=dp(5);root.addView(stage,sp);
        connectLabel=label("START PROTECTION",11,0xffb9c8ff);connectLabel.setLetterSpacing(.13f);connectLabel.setGravity(Gravity.CENTER);connectLabel.setTypeface(null,Typeface.BOLD);
        connectLabel.setPadding(0,dp(16),0,dp(16));connectLabel.setBackground(shape(0xff26365c,24,0xff4d659c));root.addView(connectLabel);
        connectLabel.setOnClickListener(v->{v.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY);toggleVpn();});
        TextView note=label("TAP TO CONNECT  ·  ENCRYPTED BY DESIGN",9,0xff647491);note.setGravity(Gravity.CENTER);note.setLetterSpacing(.11f);note.setPadding(0,dp(13),0,dp(2));root.addView(note);
    }
    private void statusCard(){
        LinearLayout card=new LinearLayout(this);card.setOrientation(1);card.setPadding(dp(17),dp(16),dp(17),dp(16));card.setBackground(shape(surface,23,0x263b5275));
        LinearLayout line=new LinearLayout(this);line.setGravity(Gravity.CENTER_VERTICAL);
        View dot=new View(this);stateDot=dot;dot.setBackground(shape(0xffffc16e,8,0));line.addView(dot,new LinearLayout.LayoutParams(dp(7),dp(7)));
        status=label("  Ready for secure setup",13,text);line.addView(status,new LinearLayout.LayoutParams(0,-2,1));try{java.util.ArrayList<String> saved=com.wu2hii.cleanx.vpn.NodeVault.load(this);int selected=getSharedPreferences("vpn_ui",MODE_PRIVATE).getInt("selected_node",-1);if(selected>=0&&selected<saved.size()){com.wu2hii.cleanx.vpn.NodeUriParser.Node node=com.wu2hii.cleanx.vpn.NodeUriParser.parse(saved.get(selected));status.setText("  Selected: "+node.name);}}catch(Exception ignored){}
        TextView tag=label("OFF",9,0xffffc16e);stateTag=tag;tag.setPadding(dp(9),dp(5),dp(9),dp(5));tag.setBackground(shape(0x22ffc16e,10,0));line.addView(tag);
        card.addView(line);
        TextView info=label("Choose an exit location and configure your connection.",11,muted);info.setPadding(0,dp(11),0,0);card.addView(info);
        LinearLayout.LayoutParams cp=new LinearLayout.LayoutParams(-1,-2);cp.topMargin=dp(16);root.addView(card,cp);
    }
    private void quickStats(){
        TextView section=label("CONNECTION OVERVIEW",10,muted);section.setLetterSpacing(.14f);section.setPadding(dp(2),dp(25),0,dp(11));root.addView(section);
        LinearLayout row=new LinearLayout(this);
        row.addView(stat("—","LATENCY","Waiting for test"),new LinearLayout.LayoutParams(0,dp(98),1));
        View gap=new View(this);row.addView(gap,new LinearLayout.LayoutParams(dp(10),1));
        row.addView(stat("—","SESSION","Not connected"),new LinearLayout.LayoutParams(0,dp(98),1));
        root.addView(row);
        TextView privacy=label("⌁   Global routing     ·     DNS protection",12,0xffc7d3ea);privacy.setPadding(dp(15),dp(16),dp(15),dp(16));privacy.setBackground(shape(raised,18,0x263b5275));LinearLayout.LayoutParams pp=new LinearLayout.LayoutParams(-1,-2);pp.topMargin=dp(10);root.addView(privacy,pp);
        TextView disclaimer=label("Privacy-first by design. No ads. No tracking.",11,muted);disclaimer.setGravity(Gravity.CENTER);disclaimer.setPadding(0,dp(18),0,dp(4));root.addView(disclaimer);
    }
    private View stat(String value,String caption,String sub){
        LinearLayout c=new LinearLayout(this);c.setOrientation(1);c.setPadding(dp(14),dp(13),dp(10),dp(12));c.setBackground(shape(surface,19,0x263b5275));
        TextView v=label(value,25,text);v.setTypeface(null,Typeface.BOLD);c.addView(v);
        TextView l=label(caption,9,primary);l.setLetterSpacing(.1f);l.setPadding(0,dp(4),0,0);c.addView(l);
        TextView s=label(sub,10,muted);s.setPadding(0,dp(3),0,0);c.addView(s);return c;
    }
    private void bottomNav(){
        LinearLayout nav=new LinearLayout(this);nav.setGravity(Gravity.CENTER);nav.setPadding(dp(5),dp(5),dp(5),dp(5));nav.setBackground(shape(0xff111b2d,24,0x263b5275));
        String[] items={"⌂  Home","◎  Locations","⚙  Settings","▦  Tools"};
        for(int i=0;i<items.length;i++){final int index=i;TextView item=label(items[i],11,i==0?text:muted);item.setGravity(Gravity.CENTER);item.setPadding(0,dp(13),0,dp(13));if(i==0)item.setBackground(shape(0xff26365c,19,0));nav.addView(item,new LinearLayout.LayoutParams(0,-2,1));item.setOnClickListener(v->{if(index==0)return;if(index==1){startActivity(new Intent(this,NodeActivity.class));return;}if(index==3){startActivity(new Intent(this,DashboardActivity.class));return;}new AlertDialog.Builder(this).setTitle("Privacy & lockdown").setMessage("Aura VPN routes IPv4 and IPv6 globally while active. For system-level kill switch protection, open Android VPN settings and enable Always-on VPN plus Block connections without VPN.").setNegativeButton("Later",null).setPositiveButton("Open system settings",(d,w)->{try{startActivity(new Intent(android.provider.Settings.ACTION_VPN_SETTINGS));}catch(Exception e){status.setText("Open Android Settings → Network & Internet → VPN.");}}).show();});}
        LinearLayout.LayoutParams np=new LinearLayout.LayoutParams(-1,-2);np.topMargin=dp(22);root.addView(nav,np);
    }
    @Override protected void onResume(){super.onResume();updateConnectionUi();if(!receiverRegistered){IntentFilter f=new IntentFilter("com.wu2hii.cleanx.vpn.STATE");if(Build.VERSION.SDK_INT>=33)registerReceiver(stateReceiver,f,Context.RECEIVER_NOT_EXPORTED);else registerReceiver(stateReceiver,f);receiverRegistered=true;}}
    @Override protected void onPause(){if(receiverRegistered){unregisterReceiver(stateReceiver);receiverRegistered=false;}super.onPause();}
    @Override protected void onActivityResult(int request,int result,Intent data){super.onActivityResult(request,result,data);if(request==77&&result==RESULT_OK&&pendingConfig!=null){startTunnel(pendingConfig);pendingConfig=null;}else if(request==77){pendingConfig=null;status.setText("VPN permission was not granted.");}}
    private void toggleVpn(){
        if(getSharedPreferences("vpn_ui",MODE_PRIVATE).getBoolean("connected",false)){Intent i=new Intent(this,AuraVpnService.class);i.setAction(AuraVpnService.ACTION_STOP);try{startService(i);}catch(Exception e){status.setText("Unable to stop VPN service.");}return;}
        try{java.util.ArrayList<String> saved=com.wu2hii.cleanx.vpn.NodeVault.load(this);int index=getSharedPreferences("vpn_ui",MODE_PRIVATE).getInt("selected_node",-1);if(index<0||index>=saved.size()){new AlertDialog.Builder(this).setTitle("Choose a location first").setMessage("Add a VLESS or Hysteria2 node, then select it before connecting.").setNegativeButton("Cancel",null).setPositiveButton("Locations",(d,w)->startActivity(new Intent(this,NodeActivity.class))).show();return;}com.wu2hii.cleanx.vpn.NodeUriParser.Node node=com.wu2hii.cleanx.vpn.NodeUriParser.parse(saved.get(index));pendingConfig=com.wu2hii.cleanx.vpn.XrayConfigBuilder.build(node);Intent permission=VpnService.prepare(this);if(permission!=null)startActivityForResult(permission,77);else{startTunnel(pendingConfig);pendingConfig=null;}}catch(Exception e){status.setText("Unable to prepare the selected node. Check its configuration.");}
    }
    private void startTunnel(String config){try{Intent i=new Intent(this,AuraVpnService.class);i.setAction(AuraVpnService.ACTION_START);i.putExtra(AuraVpnService.EXTRA_CONFIG,config);if(Build.VERSION.SDK_INT>=26)startForegroundService(i);else startService(i);status.setText("Starting encrypted tunnel…");connectLabel.setText("CONNECTING");}catch(Exception e){status.setText("Unable to start VPN service.");}}
    private void updateConnectionUi(){boolean connected=getSharedPreferences("vpn_ui",MODE_PRIVATE).getBoolean("connected",false);if(connectLabel!=null)connectLabel.setText(connected?"DISCONNECT PROTECTION":"START PROTECTION");if(stateTag!=null){stateTag.setText(connected?"ON":"OFF");stateTag.setTextColor(connected?mint:0xffffc16e);stateTag.setBackground(shape(connected?0x2265e6d1:0x22ffc16e,10,0));}if(stateDot!=null)stateDot.setBackground(shape(connected?mint:0xffffc16e,8,0));if(status!=null){if(connected)status.setText("  Tunnel active · Global traffic routed");else{String msg=getSharedPreferences("vpn_ui",MODE_PRIVATE).getString("connection_message","");if(msg==null||msg.isEmpty()||"Disconnected".equals(msg)){msg="Ready for secure setup";try{java.util.ArrayList<String> saved=com.wu2hii.cleanx.vpn.NodeVault.load(this);int index=getSharedPreferences("vpn_ui",MODE_PRIVATE).getInt("selected_node",-1);if(index>=0&&index<saved.size())msg="Selected: "+com.wu2hii.cleanx.vpn.NodeUriParser.parse(saved.get(index)).name;}catch(Exception ignored){msg="Node vault unavailable";}}status.setText("  "+msg);}}if(orb!=null)orb.setConnected(connected);}
    @Override protected void onDestroy(){if(orb!=null)orb.stop();super.onDestroy();}
    private final class OrbView extends View{
        private final Paint p=new Paint(3);private final Handler h=new Handler(Looper.getMainLooper());private float phase=0;private boolean connected=false;void setConnected(boolean value){connected=value;invalidate();}private final Runnable frame=()->{phase+=.012f;if(phase>6.28f)phase=0;invalidate();if(isAttachedToWindow())h.postDelayed(this.frame,33);};
        OrbView(Context c){super(c);setLayerType(View.LAYER_TYPE_SOFTWARE,null);h.post(frame);}
        void stop(){h.removeCallbacks(frame);}
        @Override protected void onDraw(Canvas c){
            super.onDraw(c);float cx=getWidth()/2f,cy=getHeight()/2f;float radius=Math.min(getWidth(),getHeight())*.43f;
            p.setShader(new RadialGradient(cx,cy,radius,new int[]{0x335d80ff,0x1b5d80ff,0x005d80ff},null,Shader.TileMode.CLAMP));c.drawCircle(cx,cy,radius,p);p.setShader(null);
            for(int i=0;i<4;i++){p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(dp(i==0?1.4f:1));p.setColor(i==0?0x77869cff:0x286d8aff);float r=radius*(.58f+i*.14f);c.drawCircle(cx,cy,r,p);}
            for(int i=0;i<3;i++){float a=phase+i*2.094f;float x=cx+(float)Math.cos(a)*radius*.72f;float y=cy+(float)Math.sin(a)*radius*.72f;p.setStyle(Paint.Style.FILL);p.setColor(i==0?(connected?0xff65e6d1:0xff829cff):0xff829cff);p.setShadowLayer(dp(10),0,0,p.getColor());c.drawCircle(x,y,dp(i==0?4:2.5f),p);p.clearShadowLayer();}
            p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(dp(1));p.setColor(0x335f7eff);c.drawCircle(cx,cy,radius*.43f,p);p.setStyle(Paint.Style.FILL);
        }
    }
}
