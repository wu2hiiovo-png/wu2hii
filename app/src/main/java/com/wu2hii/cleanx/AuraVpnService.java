package com.wu2hii.cleanx;

import android.app.*;
import android.content.*;
import android.content.pm.ServiceInfo;
import android.net.VpnService;
import android.os.*;
import android.system.Os;
import android.system.ErrnoException;
import com.wu2hii.cleanx.vpn.XrayCoreBridge;
import org.json.JSONObject;

/** Full-device VPN tunnel; connected state is published only after Xray reports running. */
public final class AuraVpnService extends VpnService {
    public static final String ACTION_START="com.wu2hii.cleanx.vpn.START";
    public static final String ACTION_STOP="com.wu2hii.cleanx.vpn.STOP";
    public static final String EXTRA_CONFIG="xray_config";
    private static final int NOTIFICATION_ID=4701;
    private ParcelFileDescriptor tunnel;
    private XrayCoreBridge core;
    private volatile boolean stopping=false;
    private boolean starting=false;

    @Override public void onCreate(){super.onCreate();createChannel();}
    @Override public int onStartCommand(Intent intent,int flags,int startId){
        if(intent!=null&&ACTION_STOP.equals(intent.getAction())){stopTunnel();return START_NOT_STICKY;}
        if(intent==null||!ACTION_START.equals(intent.getAction())){stopSelf();return START_NOT_STICKY;}
        synchronized(this){if(starting||tunnel!=null||core!=null)return START_STICKY;starting=true;stopping=false;}
        String config=intent.getStringExtra(EXTRA_CONFIG);
        if(config==null||config.isEmpty()){publish(false,"Missing connection configuration");stopSelf();return START_NOT_STICKY;}
        startForegroundCompat(notification("Aura VPN","Preparing encrypted tunnel…"));
        new Thread(()->startTunnel(config),"AuraVpnStart").start();
        return START_NOT_STICKY;
    }
    private synchronized void startTunnel(String config){
        try{
            Builder b=new Builder().setSession("Aura VPN").setMtu(1500);
            b.addAddress("10.255.0.1",32);
            b.addAddress("fd42:7777:7777::1",128);
            b.addRoute("0.0.0.0",0);
            b.addRoute("::",0);
            b.addDnsServer("1.1.1.1");
            b.addDnsServer("2606:4700:4700::1111");
            if(Build.VERSION.SDK_INT>=29)b.setMetered(false);
            tunnel=b.establish();
            if(tunnel==null)throw new IllegalStateException("Android did not establish the VPN interface");
            JSONObject root=new JSONObject(config);
            JSONObject env=root.optJSONObject("env");if(env==null)env=new JSONObject();
            String fd=Integer.toString(tunnel.getFd());
            env.put("XRAY_TUN_FD",fd);env.put("xray.tun.fd",fd);root.put("env",env);
            core=new XrayCoreBridge(this);
            core.installProtectedDns("1.1.1.1:53");
            core.start(root.toString());
            publish(true,"Tunnel active · global routing");
            NotificationManager nm=(NotificationManager)getSystemService(NOTIFICATION_SERVICE);if(nm!=null)nm.notify(NOTIFICATION_ID,notification("Aura VPN","Connected · Global traffic is routed"));
        }catch(Exception e){
            stopTunnel();
            publish(false,"Connection failed · "+safeReason(e));
            stopForeground(true);stopSelf();
        }finally{starting=false;}
    }
    private String safeReason(Exception e){return "Core error ("+e.getClass().getSimpleName()+")";}
    private synchronized void stopTunnel(){
        if(stopping)return;stopping=true;
        try{if(core!=null)core.stop();}catch(Exception ignored){}
        core=null;
        try{if(tunnel!=null)tunnel.close();}catch(Exception ignored){}
        tunnel=null;
        publish(false,"Disconnected");
        try{stopForeground(true);}catch(Exception ignored){}
        stopSelf();
    }
    private void publish(boolean connected,String message){
        getSharedPreferences("vpn_ui",MODE_PRIVATE).edit().putBoolean("connected",connected).putString("connection_message",message).apply();
        sendBroadcast(new Intent("com.wu2hii.cleanx.vpn.STATE").setPackage(getPackageName()).putExtra("connected",connected).putExtra("message",message));
    }
    @Override public void onRevoke(){stopTunnel();super.onRevoke();}
    @Override public void onDestroy(){if(!stopping)stopTunnel();super.onDestroy();}
    private void createChannel(){
        if(Build.VERSION.SDK_INT>=26){NotificationManager nm=(NotificationManager)getSystemService(NOTIFICATION_SERVICE);if(nm!=null)nm.createNotificationChannel(new NotificationChannel("aura_vpn","Aura VPN",NotificationManager.IMPORTANCE_LOW));}
    }
    private Notification notification(String title,String message){
        Intent stop=new Intent(this,AuraVpnService.class);stop.setAction(ACTION_STOP);
        PendingIntent pi=PendingIntent.getService(this,NOTIFICATION_ID,stop,PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);
        Notification.Builder nb=Build.VERSION.SDK_INT>=26?new Notification.Builder(this,"aura_vpn"):new Notification.Builder(this);
        nb.setContentTitle(title).setContentText(message).setSmallIcon(android.R.drawable.stat_sys_warning).setOngoing(true).setOnlyAlertOnce(true).addAction(new Notification.Action.Builder(android.R.drawable.ic_menu_close_clear_cancel,"Disconnect",pi).build());
        return nb.build();
    }
    private void startForegroundCompat(Notification n){
        if(Build.VERSION.SDK_INT>=34)startForeground(NOTIFICATION_ID,n,ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE);
        else startForeground(NOTIFICATION_ID,n);
    }
}
