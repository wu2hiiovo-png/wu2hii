package com.wu2hii.cleanx.vpn;

import org.json.JSONArray;
import org.json.JSONObject;

/** Converts validated share links into a minimal, explicit Xray TUN config. */
public final class XrayConfigBuilder {
    private XrayConfigBuilder(){}
    private static String normalizePin(String raw)throws Exception{
        StringBuilder result=new StringBuilder();
        for(String part:raw.split(",")){
            String value=part.trim().replace(":","").replace(" ","");
            if(value.matches("(?i)[0-9a-f]{64}")){if(result.length()>0)result.append(',');result.append(value.toLowerCase(java.util.Locale.ROOT));continue;}
            byte[] decoded;
            try{decoded=java.util.Base64.getDecoder().decode(part.trim());}catch(Exception e){throw new IllegalArgumentException("Hysteria2 certificate pin must be SHA-256 hex or Base64");}
            if(decoded.length!=32)throw new IllegalArgumentException("Hysteria2 certificate pin must be 32 bytes");
            if(result.length()>0)result.append(',');
            for(byte b:decoded)result.append(String.format(java.util.Locale.ROOT,"%02x",b&0xff));
        }
        return result.toString();
    }
    public static String build(NodeUriParser.Node node)throws Exception{
        JSONObject root=new JSONObject();
        JSONObject log=new JSONObject();log.put("loglevel","none");root.put("log",log);
        JSONObject inbound=new JSONObject();inbound.put("tag","tun-in");inbound.put("protocol","tun");inbound.put("port",0);
        JSONObject tun=new JSONObject();tun.put("mtu",1500);tun.put("autoSystemRoutingTable",false);inbound.put("settings",tun);
        JSONArray inbounds=new JSONArray();inbounds.put(inbound);root.put("inbounds",inbounds);

        JSONObject outbound=new JSONObject();outbound.put("tag","proxy");
        JSONObject stream=new JSONObject();JSONObject tls=new JSONObject();tls.put("serverName",node.parameter("sni"));
        tls.put("alpn",new JSONArray(node.protocol==NodeUriParser.Protocol.HYSTERIA2?"[\"h3\"]":"[\"http/1.1\"]"));
        String fp=node.parameter("fp");tls.put("fingerprint",fp==null||fp.isEmpty()?"chrome":fp);
        String pin=node.parameter("pinSHA256");if(pin!=null&&!pin.trim().isEmpty())tls.put("pinnedPeerCertSha256",normalizePin(pin));
        stream.put("security","tls");stream.put("tlsSettings",tls);

        JSONObject settings=new JSONObject();
        if(node.protocol==NodeUriParser.Protocol.VLESS){
            outbound.put("protocol","vless");
            JSONObject user=new JSONObject();user.put("id",node.credential);user.put("encryption","none");
            JSONArray users=new JSONArray();users.put(user);
            JSONObject server=new JSONObject();server.put("address",node.server);server.put("port",node.port);server.put("users",users);
            JSONArray servers=new JSONArray();servers.put(server);settings.put("vnext",servers);outbound.put("settings",settings);
            stream.put("network","ws");
            JSONObject ws=new JSONObject();String path=node.parameter("path");ws.put("path",path==null||path.isEmpty()?"/":path);
            JSONObject headers=new JSONObject();String host=node.parameter("host");if(host==null||host.isEmpty())host=node.server;headers.put("Host",host);ws.put("headers",headers);stream.put("wsSettings",ws);
        }else{
            outbound.put("protocol","hysteria");
            settings.put("version",2);settings.put("address",node.server);settings.put("port",node.port);outbound.put("settings",settings);
            stream.put("network","hysteria");
            JSONObject hy=new JSONObject();hy.put("version",2);hy.put("auth",node.credential);
            String up=node.parameter("up"),down=node.parameter("down");if(up!=null&&!up.isEmpty())hy.put("up",up);if(down!=null&&!down.isEmpty())hy.put("down",down);
            stream.put("hysteriaSettings",hy);
            String obfs=node.parameter("obfs"),obfsPassword=node.parameter("obfs-password");
            if(obfs!=null&&!obfs.isEmpty()){
                if(!"salamander".equalsIgnoreCase(obfs)||obfsPassword==null||obfsPassword.isEmpty())throw new IllegalArgumentException("当前仅支持完整的 Salamander 混淆参数");
                JSONObject mask=new JSONObject();mask.put("type","salamander");JSONObject maskSettings=new JSONObject();maskSettings.put("password",obfsPassword);mask.put("settings",maskSettings);JSONArray masks=new JSONArray();masks.put(mask);JSONObject finalmask=stream.optJSONObject("finalmask");if(finalmask==null)finalmask=new JSONObject();finalmask.put("udp",masks);stream.put("finalmask",finalmask);
            }
        }
        outbound.put("streamSettings",stream);
        JSONArray outbounds=new JSONArray();outbounds.put(outbound);JSONObject direct=new JSONObject();direct.put("tag","direct");direct.put("protocol","freedom");outbounds.put(direct);root.put("outbounds",outbounds);
        JSONObject routing=new JSONObject();routing.put("domainStrategy","IPIfNonMatch");JSONObject rule=new JSONObject();rule.put("type","field");rule.put("inboundTag",new JSONArray("[\"tun-in\"]"));rule.put("outboundTag","proxy");JSONArray rules=new JSONArray();rules.put(rule);routing.put("rules",rules);routing.put("domainStrategy","AsIs");root.put("routing",routing);
        return root.toString();
    }
}
