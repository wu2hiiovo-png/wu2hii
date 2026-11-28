package com.wu2hii.cleanx.vpn;

import org.junit.Test;
import static org.junit.Assert.*;

public class NodeUriParserTest {
    private static final String VLESS="vless://123e4567-e89b-12d3-a456-426614174000@example.com:443?encryption=none&type=ws&security=tls&path=%2Fws&host=cdn.example.com&sni=cdn.example.com#Test%20Node";
    private static final String HY2="hysteria2://password@example.com:443?security=tls&sni=example.com#Fast%20Node";

    @Test public void parsesTlsWebSocketVless(){
        NodeUriParser.Node n=NodeUriParser.parse(VLESS);
        assertEquals(NodeUriParser.Protocol.VLESS,n.protocol);
        assertEquals("Test Node",n.name);
        assertEquals("example.com",n.server);
        assertEquals(443,n.port);
        assertEquals("/ws",n.parameter("path"));
    }
    @Test public void parsesTlsHysteria2(){
        NodeUriParser.Node n=NodeUriParser.parse(HY2);
        assertEquals(NodeUriParser.Protocol.HYSTERIA2,n.protocol);
        assertEquals("password",n.credential);
        assertEquals("Fast Node",n.name);
    }
    @Test(expected=IllegalArgumentException.class)
    public void rejectsInsecureTls(){
        NodeUriParser.parse("vless://123e4567-e89b-12d3-a456-426614174000@example.com:443?encryption=none&type=ws&security=tls&path=%2Fws&host=cdn.example.com&sni=cdn.example.com&allowInsecure=1");
    }
    @Test(expected=IllegalArgumentException.class)
    public void rejectsMissingRequiredTlsMetadata(){
        NodeUriParser.parse("hysteria2://password@example.com:443?security=tls");
    }
}
