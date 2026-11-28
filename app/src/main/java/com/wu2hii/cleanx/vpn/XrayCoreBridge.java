package com.wu2hii.cleanx.vpn;

import android.net.VpnService;
import java.lang.reflect.*;
import org.json.JSONObject;

/** Thin reflection adapter for the pinned gomobile libXray Android AAR. */
public final class XrayCoreBridge {
    private final Class<?> api;
    private final Class<?> controllerType;
    private final Object controller;
    private final Method invokeMethod;
    private boolean dnsInstalled=false;

    public XrayCoreBridge(VpnService service)throws Exception{
        api=Class.forName("libXray.LibXray");
        controllerType=Class.forName("libXray.DialerController");
        controller=Proxy.newProxyInstance(controllerType.getClassLoader(),new Class<?>[]{controllerType},(proxy,method,args)->{
            String n=method.getName();
            if("protectFd".equalsIgnoreCase(n)||"protectFD".equalsIgnoreCase(n)){
                int fd=((Number)args[0]).intValue();
                return service.protect(fd);
            }
            if("toString".equals(n))return "AuraVpnSocketProtector";
            if("hashCode".equals(n))return System.identityHashCode(proxy);
            if("equals".equals(n))return proxy==args[0];
            return false;
        });
        api.getMethod("registerDialerController",controllerType).invoke(null,controller);
        invokeMethod=api.getMethod("invoke",String.class);
    }
    public void installProtectedDns(String endpoint)throws Exception{
        Method method=api.getMethod("setDNS",controllerType,String.class);
        Object result=method.invoke(null,controller,endpoint);
        if(result instanceof String&&!((String)result).isEmpty())throw new IllegalStateException((String)result);
        dnsInstalled=true;
    }
    public JSONObject invoke(String method,JSONObject payload)throws Exception{
        JSONObject request=new JSONObject();request.put("apiVersion",3);request.put("method",method);
        request.put("payload",payload==null?new JSONObject():payload);
        Object raw=invokeMethod.invoke(null,request.toString());
        if(!(raw instanceof String))throw new IllegalStateException("libXray returned an unexpected response");
        JSONObject response=new JSONObject((String)raw);
        if(!response.optBoolean("success",false))throw new IllegalStateException(response.optString("error","Xray core request failed"));
        JSONObject data=response.optJSONObject("data");
        return data==null?new JSONObject():data;
    }
    public void start(String config)throws Exception{
        JSONObject payload=new JSONObject();payload.put("xrayJson",config);invoke("runXray",payload);
        JSONObject state=invoke("getXrayState",new JSONObject());
        if(!state.optBoolean("running",false))throw new IllegalStateException("Xray core did not enter running state");
    }
    public void stop()throws Exception{
        Exception failure=null;
        try{invoke("stopXray",new JSONObject());}catch(Exception e){failure=e;}
        if(dnsInstalled){try{api.getMethod("resetDNS").invoke(null);}catch(Exception e){if(failure==null)failure=e;}dnsInstalled=false;}
        if(failure!=null)throw failure;
    }
}
