package com.wu2hii.cleanx.vpn;

import android.content.Context;
import android.content.SharedPreferences;
import android.security.keystore.KeyGenParameterSpec;
import android.security.keystore.KeyProperties;
import android.util.Base64;
import java.nio.charset.StandardCharsets;
import java.security.KeyStore;
import java.util.ArrayList;
import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;

/** Encrypted local vault. Share links never leave app storage or appear in logs. */
public final class NodeVault {
    private static final String STORE="vpn_nodes_secure";
    private static final String VALUE="ciphertext";
    private static final String ALIAS="wu2hii_vpn_node_v1";
    private NodeVault(){}
    public static synchronized ArrayList<String> load(Context c)throws Exception{
        SharedPreferences p=c.getSharedPreferences(STORE,Context.MODE_PRIVATE);
        String encoded=p.getString(VALUE,null);
        if(encoded==null)return new ArrayList<>();
        byte[] packed=Base64.decode(encoded,Base64.NO_WRAP);
        if(packed.length<13)throw new SecurityException("Encrypted node store is invalid");
        byte[] iv=new byte[12],ciphertext=new byte[packed.length-12];
        System.arraycopy(packed,0,iv,0,12);System.arraycopy(packed,12,ciphertext,0,ciphertext.length);
        Cipher cipher=Cipher.getInstance("AES/GCM/NoPadding");
        cipher.init(Cipher.DECRYPT_MODE,key(),new GCMParameterSpec(128,iv));
        String raw=new String(cipher.doFinal(ciphertext),StandardCharsets.UTF_8);
        ArrayList<String> result=new ArrayList<>();
        if(!raw.isEmpty())for(String line:raw.split("\\n"))if(!line.trim().isEmpty())result.add(line);
        return result;
    }
    public static synchronized void save(Context c,ArrayList<String> links)throws Exception{
        StringBuilder plain=new StringBuilder();
        for(String link:links){if(link==null||link.indexOf('\\n')>=0||link.indexOf('\\r')>=0)throw new IllegalArgumentException("Invalid node record");if(plain.length()>0)plain.append('\\n');plain.append(link);}
        Cipher cipher=Cipher.getInstance("AES/GCM/NoPadding");
        cipher.init(Cipher.ENCRYPT_MODE,key());
        byte[] iv=cipher.getIV(),encrypted=cipher.doFinal(plain.toString().getBytes(StandardCharsets.UTF_8));
        byte[] packed=new byte[iv.length+encrypted.length];
        System.arraycopy(iv,0,packed,0,iv.length);System.arraycopy(encrypted,0,packed,iv.length,encrypted.length);
        if(!c.getSharedPreferences(STORE,Context.MODE_PRIVATE).edit().putString(VALUE,Base64.encodeToString(packed,Base64.NO_WRAP)).commit())throw new IllegalStateException("Unable to persist encrypted nodes");
    }
    private static SecretKey key()throws Exception{
        KeyStore store=KeyStore.getInstance("AndroidKeyStore");store.load(null);
        java.security.Key existing=store.getKey(ALIAS,null);
        if(existing instanceof SecretKey)return (SecretKey)existing;
        KeyGenerator generator=KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES,"AndroidKeyStore");
        generator.init(new KeyGenParameterSpec.Builder(ALIAS,KeyProperties.PURPOSE_ENCRYPT|KeyProperties.PURPOSE_DECRYPT)
            .setBlockModes(KeyProperties.BLOCK_MODE_GCM).setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
            .setRandomizedEncryptionRequired(true).setKeySize(256).build());
        return generator.generateKey();
    }
}
