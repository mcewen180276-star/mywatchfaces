package com.mywatchfaces;
import android.content.Context;
import android.security.keystore.KeyGenParameterSpec;
import android.security.keystore.KeyProperties;
import java.security.*;
import java.security.cert.Certificate;
import javax.security.auth.x500.X500Principal;
import java.math.BigInteger;
import java.util.Date;
import io.github.muntashirakon.adb.AbsAdbConnectionManager;
final class WatchConnection extends AbsAdbConnectionManager {
 private final PrivateKey key; private final Certificate cert;
 WatchConnection(Context c) throws Exception {
  setApi(35);
  if(Security.getProvider("Conscrypt")==null) Security.insertProviderAt(org.conscrypt.Conscrypt.newProvider(),1);
  KeyStore ks=KeyStore.getInstance("AndroidKeyStore");ks.load(null);
  String alias="watch_adb_v2";
  if(!ks.containsAlias(alias)){
   KeyPairGenerator gen=KeyPairGenerator.getInstance("RSA","AndroidKeyStore");
   gen.initialize(new KeyGenParameterSpec.Builder(alias,KeyProperties.PURPOSE_SIGN|KeyProperties.PURPOSE_VERIFY|KeyProperties.PURPOSE_DECRYPT).setKeySize(2048).setDigests(KeyProperties.DIGEST_NONE,KeyProperties.DIGEST_SHA1,KeyProperties.DIGEST_SHA256,KeyProperties.DIGEST_SHA512).setSignaturePaddings(KeyProperties.SIGNATURE_PADDING_RSA_PKCS1,KeyProperties.SIGNATURE_PADDING_RSA_PSS).setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_RSA_PKCS1).setCertificateSubject(new X500Principal("CN=My Watch Faces")).setCertificateSerialNumber(BigInteger.ONE).setCertificateNotBefore(new Date()).setCertificateNotAfter(new Date(System.currentTimeMillis()+315360000000L)).build());gen.generateKeyPair();
  }
  key=(PrivateKey)ks.getKey(alias,null);cert=ks.getCertificate(alias);
 }
 @Override public PrivateKey getPrivateKey(){return key;}
 @Override public Certificate getCertificate(){return cert;}
 @Override public String getDeviceName(){return "My Watch Faces";}
}
