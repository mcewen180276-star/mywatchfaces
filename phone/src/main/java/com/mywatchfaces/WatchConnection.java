package com.mywatchfaces;
import android.content.Context;
import android.util.AtomicFile;
import java.io.*;
import java.security.*;
import java.security.cert.Certificate;
import java.security.cert.CertificateFactory;
import java.security.spec.PKCS8EncodedKeySpec;
import java.math.BigInteger;
import java.util.Date;
import org.bouncycastle.asn1.x500.X500Name;
import org.bouncycastle.cert.jcajce.JcaX509v3CertificateBuilder;
import org.bouncycastle.operator.jcajce.JcaContentSignerBuilder;
import io.github.muntashirakon.adb.AbsAdbConnectionManager;
final class WatchConnection extends AbsAdbConnectionManager {
 private final PrivateKey key; private final Certificate cert;
 private static AtomicFile credentials(Context c){return new AtomicFile(new File(c.getNoBackupFilesDir(),"adb-v3.identity"));}
 static void reset(Context c){credentials(c).delete();}
 WatchConnection(Context c) throws Exception {
  setApi(35);
  if(Security.getProvider("Conscrypt")==null) Security.insertProviderAt(org.conscrypt.Conscrypt.newProvider(),1);
  AtomicFile store=credentials(c);
  if(store.getBaseFile().exists()){
   try(DataInputStream in=new DataInputStream(store.openRead())){
    int n=in.readInt(); if(n<1||n>16384)throw new IOException("Invalid saved key; reset pairing credentials");
    byte[] encoded=new byte[n];in.readFully(encoded);
    key=KeyFactory.getInstance("RSA").generatePrivate(new PKCS8EncodedKeySpec(encoded));
    cert=CertificateFactory.getInstance("X.509").generateCertificate(in);
   }
  }else{
   KeyPairGenerator gen=KeyPairGenerator.getInstance("RSA");gen.initialize(2048);KeyPair pair=gen.generateKeyPair();key=pair.getPrivate();
   X500Name name=new X500Name("CN=My Watch Faces");long now=System.currentTimeMillis();
   byte[] der=new JcaX509v3CertificateBuilder(name,new BigInteger(128,new SecureRandom()).abs().add(BigInteger.ONE),new Date(now-86400000L),new Date(now+315360000000L),name,pair.getPublic()).build(new JcaContentSignerBuilder("SHA256withRSA").build(key)).getEncoded();
   cert=CertificateFactory.getInstance("X.509").generateCertificate(new ByteArrayInputStream(der));
   FileOutputStream raw=store.startWrite();try{DataOutputStream out=new DataOutputStream(raw);byte[] encoded=key.getEncoded();out.writeInt(encoded.length);out.write(encoded);out.write(der);out.flush();store.finishWrite(raw);}catch(Exception e){store.failWrite(raw);throw e;}
  }
 }
 @Override public PrivateKey getPrivateKey(){return key;}
 @Override public Certificate getCertificate(){return cert;}
 @Override public String getDeviceName(){return "My Watch Faces";}
}
