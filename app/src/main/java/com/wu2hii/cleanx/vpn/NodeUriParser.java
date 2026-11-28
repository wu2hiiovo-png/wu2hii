package com.wu2hii.cleanx.vpn;

import java.net.URI;
import java.net.URLDecoder;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/** Strict, side-effect-free parser for VLESS and Hysteria2 share links.
 * Never log input links or returned authentication fields. */
public final class NodeUriParser {
    private NodeUriParser() {}

    public enum Protocol { VLESS, HYSTERIA2 }

    public static final class Node {
        public final Protocol protocol;
        public final String name, server, credential;
        public final int port;
        public final Map<String, String> parameters;

        private Node(Protocol protocol, String name, String server, int port,
                    String credential, Map<String, String> parameters) {
            this.protocol = protocol;
            this.name = name;
            this.server = server;
            this.port = port;
            this.credential = credential;
            this.parameters = Collections.unmodifiableMap(new LinkedHashMap<>(parameters));
        }

        public String parameter(String key) { return parameters.get(key); }
    }

    public static Node parse(String input) {
        if (input == null || input.trim().isEmpty())
            throw new IllegalArgumentException("节点链接为空");

        final URI uri;
        try { uri = new URI(input.trim()); }
        catch (Exception e) { throw new IllegalArgumentException("节点链接格式无效"); }

        String scheme = uri.getScheme();
        Protocol protocol;
        if ("vless".equalsIgnoreCase(scheme)) protocol = Protocol.VLESS;
        else if ("hysteria2".equalsIgnoreCase(scheme) || "hy2".equalsIgnoreCase(scheme))
            protocol = Protocol.HYSTERIA2;
        else throw new IllegalArgumentException("暂不支持该协议");

        String server = uri.getHost();
        int port = uri.getPort();
        if (port < 0 && protocol == Protocol.HYSTERIA2) port = 443;
        if (server == null || server.isEmpty() || port < 1 || port > 65535)
            throw new IllegalArgumentException("服务器地址或端口无效");

        Map<String, String> params = parseQuery(uri.getRawQuery());
        String credential = uri.getRawUserInfo() == null ? "" : decode(uri.getRawUserInfo());
        if (protocol == Protocol.HYSTERIA2 && credential.contains(":"))
            credential = credential.substring(credential.indexOf(':') + 1);
        if (credential.isEmpty()) throw new IllegalArgumentException("节点缺少认证信息");

        String name = uri.getRawFragment() == null ? server : decode(uri.getRawFragment());
        if (name.trim().isEmpty()) name = server;

        if (protocol == Protocol.VLESS) {
            if (!"none".equalsIgnoreCase(params.get("encryption")))
                throw new IllegalArgumentException("VLESS encryption 参数不受支持");
            if (!"ws".equalsIgnoreCase(params.get("type")))
                throw new IllegalArgumentException("当前版本仅支持 VLESS WebSocket");
            if (!"tls".equalsIgnoreCase(params.get("security")))
                throw new IllegalArgumentException("当前版本要求 VLESS TLS");
            require(params, "path");
            require(params, "host");
            require(params, "sni");
            if (isTrue(params.get("allowInsecure")) || isTrue(params.get("insecure")))
                throw new IllegalArgumentException("不接受关闭 TLS 证书验证的节点");
        } else {
            if (!"tls".equalsIgnoreCase(params.get("security")))
                throw new IllegalArgumentException("当前版本要求 Hysteria2 TLS");
            require(params, "sni");
            if (isTrue(params.get("insecure")))
                throw new IllegalArgumentException("不接受关闭 TLS 证书验证的节点");
        }
        return new Node(protocol, name, server, port, credential, params);
    }

    private static void require(Map<String, String> params, String key) {
        String value = params.get(key);
        if (value == null || value.trim().isEmpty())
            throw new IllegalArgumentException("节点缺少必要参数: " + key);
    }

    private static boolean isTrue(String value) {
        return "1".equals(value) || "true".equalsIgnoreCase(value);
    }

    private static Map<String, String> parseQuery(String rawQuery) {
        Map<String, String> result = new LinkedHashMap<>();
        if (rawQuery == null || rawQuery.isEmpty()) return result;
        for (String pair : rawQuery.split("&")) {
            int split = pair.indexOf('=');
            String key = decode(split < 0 ? pair : pair.substring(0, split));
            String value = decode(split < 0 ? "" : pair.substring(split + 1));
            if (!key.isEmpty()) result.put(key, value);
        }
        return result;
    }

    private static String decode(String value) {
        try { return URLDecoder.decode(value.replace("+", "%2B"), "UTF-8"); }
        catch (java.io.UnsupportedEncodingException impossible) {
            throw new IllegalStateException("UTF-8 不可用");
        }
    }
}
