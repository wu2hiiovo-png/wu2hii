package com.wu2hii.cleanx.vpn;

import org.json.JSONObject;
import org.json.JSONArray;
import org.junit.Test;
import static org.junit.Assert.*;

public class XrayConfigBuilderTest {
    @Test public void buildsVlessTunConfig()throws Exception{
        NodeUriParser.Node node=NodeUriParser.parse("vless://123e4567-e89b-12d3-a456-426614174000@example.com:443?encryption=none&type=ws&security=tls&path=%2Fws&host=cdn.example.com&sni=cdn.example.com#V");
        JSONObject root=new JSONObject(XrayConfigBuilder.build(node));
        assertEquals("tun",root.getJSONArray("inbounds").getJSONObject(0).getString("protocol"));
        JSONObject outbound=root.getJSONArray("outbounds").getJSONObject(0);
        assertEquals("vless",outbound.getString("protocol"));
        assertEquals("proxy",root.getJSONObject("routing").getJSONArray("rules").getJSONObject(0).getString("outboundTag"));
    }
    @Test public void preservesHysteriaCertificatePin()throws Exception{
        String pin="AA".repeat(32);\n        NodeUriParser.Node node=NodeUriParser.parse("hysteria2://secret@example.com:443?security=tls&sni=example.com&pinSHA256="+pin+"#H");
        JSONObject root=new JSONObject(XrayConfigBuilder.build(node));
        JSONObject outbound=root.getJSONArray("outbounds").getJSONObject(0);
        assertEquals("hysteria",outbound.getString("protocol"));
        assertEquals("aa".repeat(32),outbound.getJSONObject("streamSettings").getJSONObject("tlsSettings").getString("pinnedPeerCertSha256"));
    }
}
