package com.ug.encrypt;

import android.text.TextUtils;
import android.util.Base64;
import android.util.Log;


import org.json.JSONObject;

import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.PublicKey;
import java.security.interfaces.RSAPrivateKey;
import java.security.interfaces.RSAPublicKey;
import java.util.HashMap;
import java.util.Map;

import javax.crypto.Cipher;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;

/**
 * 加密工具
 *
 * Created by junhai on 2016/9/20.
 */
public class EncryptUtil {


    private static Hash hash = new Hash();

    private static Crypt crypt = new Crypt();

    private static String aesKey;
    private static String timeStamp;
    private static String randomStr32; //32位随机字符串
    public static String ANDROID_KEY = "pRBGynGzA11PTIi6T7xBlR7DlLqCmqarpxevBAm1TtuoEQSCnekCXQeqW0lZ2pyz";
    private static String ivKey;
    private static StringBuilder sbD;
    private static String d;
    private static String PUB_KEY ="MIGfMA0GCSqGSIb3DQEBAQUAA4GNADCBiQKBgQCI/zQZg/XrtPhDVWak5/nIU+mc" +
            "PrriEw8KNgi/t23HoFGWNbTykhZ/zTMVlnqs6dpo1Z88Je0cHq2Ea5uX90f1jhEC" +
            "W/dcE79WEzwfseHlGyF2++dYmqxWOC14aS6CqjGXH+NBr7w07NvuU4Ydq39hltFL" +
            "GBfTzmaqkTtmZdy+FQIDAQAB";

    private static String t;

    public static Map<String,String> encryptData(Map<String,String> map,String appKey){

        try {

        sbD = new StringBuilder();
        for(Map.Entry<String, String> entry : map.entrySet()){
            String mapKey = entry.getKey();
            String mapValue = entry.getValue();
            sbD.append(mapKey+"="+mapValue+"&");
        }

        timeStamp = System.currentTimeMillis()/1000+"";
        randomStr32 = RandomStrUtil.getRandomString(32);
        aesKey = md5(timeStamp + randomStr32 + ANDROID_KEY).substring(8,24);
        ivKey = sha256(randomStr32 + timeStamp + ANDROID_KEY + appKey).substring(0, 16);
            Log.d("zwEncryp","timeStamp = "+timeStamp);
            Log.d("zwEncryp","randomStr32 = "+randomStr32);
            Log.d("zwEncryp","aesKey = "+aesKey);

            Log.d("zwEncryp","ivKey = "+ivKey);

        d = sbD.toString().substring(0, sbD.length()-1);
        Log.d("zwEncryp pre","d = "+d);
        Log.i("gameSDK","d = "+d);

        d = AESUtil.Encrypt(d,aesKey,ivKey);

        t = RSAUtils.encryptByPublicKey(timeStamp+"_"+randomStr32, (RSAPublicKey) RSAUtils.getPublicKey(PUB_KEY));
            Log.d("zwEncryp pre","t pre = "+timeStamp+"_"+randomStr32);

        } catch (Exception e) {
            e.printStackTrace();
        }

        Log.d("zwEncryp end","d end = "+d);

        Log.d("zwEncryp end","t end = "+t);
        Map map1 = new HashMap();
        map1.put("d",d);
        map1.put("t",t);

        return map1;

    }


    /**
     * 登录前加密
     * @param map
     * @return
     */
    public static Map<String,String>  encryptAfterLogin(Map<String,String> map,String token,String uid,String gAppKey){

        Log.d("zwEncryp","------------------登陆后encrypt------------------");


        Log.d("zwEncryp","uid = "+uid+" token = "+token);

        try {
            sbD = new StringBuilder();
            for(Map.Entry<String, String> entry : map.entrySet()){
                String mapKey = entry.getKey();
                String mapValue = entry.getValue();
                sbD.append(mapKey+"="+ URLEncoder.encode(mapValue, "UTF-8")+"&");
            }

            timeStamp = System.currentTimeMillis()/1000+"";
            randomStr32 = RandomStrUtil.getRandomString(32);
            aesKey = md5(timeStamp + uid +randomStr32+ token + ANDROID_KEY).substring(8,24);
            ivKey = sha256(randomStr32 + timeStamp + ANDROID_KEY + gAppKey+token).substring(0, 16);
            Log.d("zwEncryp","timeStamp = "+timeStamp);
            Log.d("zwEncryp","randomStr32 = "+randomStr32);
            Log.d("zwEncryp","aesKey = "+aesKey);

            Log.d("zwEncryp","ivKey = "+ivKey);

            d = sbD.toString().substring(0, sbD.length()-1);
            Log.i("zwEncryp pre","d = "+d);
            Log.i("gameSDK","d = "+d);

            d = AESUtil.Encrypt(d,aesKey,ivKey);

            t = RSAUtils.encryptByPublicKey(timeStamp+"_"+uid+"_"+randomStr32, (RSAPublicKey) RSAUtils.getPublicKey(PUB_KEY));
            Log.d("zwEncryp pre","t pre = "+timeStamp+"_"+uid+"_"+randomStr32);

        } catch (Exception e) {
            e.printStackTrace();
        }

        Log.d("zwEncryp end","d end = "+d);

        Log.d("zwEncryp end","t end = "+t);

        Map map1 = new HashMap();
        map1.put("d",d);
        map1.put("t",t);

        return map1;

    }


    public static String md5(String msg) {
        return hash.md5(msg);
    }

    public static String sha256(String msg) {
        return hash.sha256(msg);
    }

    private static class Hash {

        private final static char[] hexArray = "0123456789abcdef".toCharArray();

        public String md5(String msg) {
            try {
                MessageDigest digest = MessageDigest.getInstance("MD5");
                digest.reset();
                digest.update(msg.getBytes("UTF-8"));
                byte[] messageDigest = digest.digest();
                return bytesToHex(messageDigest);
            } catch (NoSuchAlgorithmException e) {
                e.printStackTrace();
            } catch (UnsupportedEncodingException e) {
                e.printStackTrace();
            }
            return null;
        }

        public String sha256(String msg) {
            try {
                MessageDigest digest = MessageDigest.getInstance("SHA-256");
                digest.reset();
                digest.update(msg.getBytes("UTF-8"));
                byte[] messageDigest = digest.digest();
                return bytesToHex(messageDigest);
            } catch (NoSuchAlgorithmException e) {
                e.printStackTrace();
            } catch (UnsupportedEncodingException e) {
                e.printStackTrace();
            }
            return null;
        }

        public static String bytesToHex(byte[] bytes) {
            char[] hexChars = new char[bytes.length * 2];
            for (int j = 0; j < bytes.length; j++) {
                int v = bytes[j] & 0xFF;
                hexChars[j * 2] = hexArray[v >>> 4];
                hexChars[j * 2 + 1] = hexArray[v & 0x0F];
            }
            return new String(hexChars);
        }
    }

    private static class Crypt {

        final String ALGORITHM = "RSA";

        public PublicKey loadPublicKey(String keyFile) {
            return null;
        }

        public byte[] encrypt(String msg, PublicKey publicKey) {
            byte[] cipherText = null;
            try {
                // get an RSA cipher object and print the provider
                final Cipher cipher = Cipher.getInstance(ALGORITHM);
                // encrypt the plain text using the public key
                cipher.init(Cipher.ENCRYPT_MODE, publicKey);
                cipherText = cipher.doFinal(msg.getBytes());
            } catch (Exception e) {
                e.printStackTrace();
            }
            return cipherText;
        }

        public byte[] sign(String msg, PublicKey publicKey) {
            return new byte[0];
        }
    }

    /**********************AES 加解密部分*********************/
    private static final String IV = "1aefaf215285347a";//向量
    private static final String AES_KEY = "515f30170ec4a0d4";//密钥

    /**
     * AES加密
     * @param sSrc 加密的数据源
     * @return
     * @throws Exception
     */
    public static String aesEncrypt(String sSrc) {

        if (TextUtils.isEmpty(AES_KEY)|| TextUtils.isEmpty(sSrc)){
            return "";
        }
        try {
            byte[] raw = AES_KEY.getBytes();
            SecretKeySpec skeySpec = new SecretKeySpec(raw, "AES");
            Cipher cipher = Cipher.getInstance("AES/CBC/PKCS7Padding");//"算法/模式/补码方式"
//		Cipher cipher = Cipher.getInstance("AES");//"算法/模式/补码方式"
            IvParameterSpec iv = new IvParameterSpec(IV.getBytes());//使用CBC模式，需要一个向量iv，可增加加密算法的强度
            cipher.init(Cipher.ENCRYPT_MODE, skeySpec, iv);
            byte[] encrypted = cipher.doFinal(sSrc.getBytes("utf-8"));
            return Base64.encodeToString(encrypted, Base64.NO_WRAP);//此处使用BASE64做转码功能，同时能起到2次加密的作用。
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    /**
     * AES加密
     * @param sSrc 加密的数据源
     * @return
     * @throws Exception
     */
    public static String applistAesEncrypt(String sSrc, String key) {

        if (TextUtils.isEmpty(key) || TextUtils.isEmpty(sSrc)) {
            return "";
        }
        try {
            byte[] raw = key.getBytes();
            SecretKeySpec skeySpec = new SecretKeySpec(raw, "AES");
            Cipher cipher = Cipher.getInstance("AES/ECB/PKCS7Padding");//"算法/模式/补码方式"
//		    Cipher cipher = Cipher.getInstance("AES");//"算法/模式/补码方式"
            cipher.init(Cipher.ENCRYPT_MODE, skeySpec);
            byte[] encrypted = cipher.doFinal(sSrc.getBytes("utf-8"));
//            LogUtil.d("应用:"+encrypted.toString());
            String data = parseByte2HexStr(encrypted);
            String s = data.toLowerCase();
//            return android.util.Base64.encodeToString(encrypted, Base64.NO_WRAP);//此处使用BASE64做转码功能，同时能起到2次加密的作用。
//            LogUtil.d("应用：s="+s);
            return s;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    /**
     * AES解密
     * @param sSrc  加密后的数据
     * @return
     * @throws Exception
     */
    public static String aesDecrypt(String sSrc){
        try {
            byte[] raw = AES_KEY.getBytes();
            SecretKeySpec skeySpec = new SecretKeySpec(raw, "AES");
            Cipher cipher = Cipher.getInstance("AES/CBC/PKCS7Padding");//"算法/模式/补码方式"
            IvParameterSpec iv = new IvParameterSpec(IV.getBytes());
            cipher.init(Cipher.DECRYPT_MODE, skeySpec, iv);
            byte[] encrypted1 = Base64.decode(sSrc, Base64.NO_WRAP);//先用base64解密
            byte[] original = cipher.doFinal(encrypted1);
            String originalString = new String(original);
            return originalString;
        } catch (Exception ex) {
            System.out.println(ex.toString());
            return null;
        }
    }

    /**
     * 将二进制转换成16进制
     *
     * @param buf
     * @return
     */
    public static String parseByte2HexStr(byte buf[]) {
        StringBuffer sb = new StringBuffer();
        for (int i = 0; i < buf.length; i++) {
//            LogUtil.d("加密前串："+buf[i]);
            String hex = Integer.toHexString(buf[i] & 0xFF);
            if (hex.length() == 1) {
                hex = '0' + hex;
            }
            sb.append(hex.toUpperCase());
        }
        return sb.toString();
    }
    /**
     * AES解密
     * @param sSrc  加密后的数据
     * @return
     * @throws Exception
     */
    public static String aesDecrypt1(String sSrc,String key,String ivkey){
        try {
//            String src = str2HexStr(sSrc);
            byte[] raw = key.getBytes();
            SecretKeySpec skeySpec = new SecretKeySpec(raw, "AES");
            Cipher cipher = Cipher.getInstance("AES/CBC/PKCS7Padding");//"算法/模式/补码方式"
            IvParameterSpec iv = new IvParameterSpec(ivkey.getBytes());
            cipher.init(Cipher.DECRYPT_MODE, skeySpec, iv);
            byte[] encrypted1 = Base64.decode(sSrc, Base64.NO_WRAP);//先用base64解密
            byte[] original = cipher.doFinal(encrypted1);
            String originalString = new String(original);
            return originalString;
        } catch (Exception ex) {
            System.out.println(ex.toString());
            return null;
        }
    }

    public static String decryptData(String data,String gAppKey){

        try {
            JSONObject body = new JSONObject(data);


            String d = body.optString("d");
//            String d = "a625ffdec83f8dfafb91a0c6d05180ed33c06b9367a56af622203ba42cbf6eff09b76f25447877a2a227cb7acb8c78661092ffb8b72e49b9297d5fda6298ca5707e224aeaddf0c625b1b8071ce35a9369f92dac8f8018f92e188c10936f0d6bd13cadadb6560af9252c939e6d06fbf359d036242f1969d1a967ac47e84ec6ab4c1dc4843ef1fbb806ab9629a2abaa1cd339366f7aff03618406a3da4a57d9f5ecfab783f79a98040735806f7a8ffdd693db57cc3e57297d8207bcf7a558f4bc2476e5e672ce414529aa176cdf19d1135f91c090be55aca58f39fb98bbef5a05a0a61f3fcb54b755b56f264e625237fa3d76168234ecfe6e3cd9c7c20b91a2b2b84597f9c74bcfa7e84c63648ca5fb97c8d952be64bac4fc2dc08d22c9c47d78590975e4ff845bbadee8b216c0673d4ef31f28a5f50233febe5d03959b6fac9cb3db39ba7ecf9a0d160e4c4896d2f3f8438b421807e3e7cad934cd1bb57cc9fbafc2cc7a30febbf447001da87d58bc45eb2a9d66056c6d837bb6ec0ccae478c3d318849dc1c467dde90f9a4c20ebc337968d2c94cbf9b85e7e217a3f3a5ae4fc1c6122005864531d767a5535558047fafdaae43e9bac6443e4f7d9c229fc045f0";
            String t = body.optString("t");
            String tDecrypt = RSAUtils.decryptByPrivateKey(t, (RSAPrivateKey) RSAUtils.getPrivateKey(RSAUtils.PRI_KEY));
            Log.i("gameSDK:", "tDecrypt =" + tDecrypt);
            Log.i("gameSDK:", "dataDecrypt d =" + d);
            Log.i("gameSDK:", "dataDecrypt t =" + t);

            String[] timeAndRand32 = tDecrypt.split("_"); //解密生成10位时间戳

//            String time = aesKey.substring(0,10);
//            String random32 = aesKey.substring(10,42);
            Log.i("gameSDK:", "dataDecrypt time = " + timeAndRand32[0]+" random = "+timeAndRand32[1]);

            String ivPreStr ="";
//            if(ControlCenter.getInstance().isLogin()) {
//                Log.i("gameSDK:", "dataDecrypt uid = " + ControlCenter.getInstance().getBaseInfo().gUid);
//
//                Log.i("gameSDK:", "dataDecrypt token = " + ControlCenter.getInstance().getBaseInfo().gSessionId);
//
//                ivPreStr = timeAndRand32[1]+timeAndRand32[0]+ EncryptUtil.ANDROID_KEY+ControlCenter.getInstance().mZwKey+ControlCenter.getInstance().getBaseInfo().gSessionId;
//            }else {
                ivPreStr = timeAndRand32[1]+timeAndRand32[0]+ EncryptUtil.ANDROID_KEY+gAppKey;
//            }

            Log.i("gameSDK:", "dataDecrypt ivPreStr = " + ivPreStr);

//            String iv = "035cc5d17693f788";
            String iv = EncryptUtil.sha256(ivPreStr).substring(0,16);
            Log.i("gameSDK:", "dataDecrypt ivPre = " + EncryptUtil.sha256(ivPreStr));
            Log.i("gameSDK:", "dataDecrypt iv = " + iv);

            String aesSource ="";

//            if(ControlCenter.getInstance().isLogin()){
//                aesSource = timeAndRand32[0]+ControlCenter.getInstance().getBaseInfo().gUid+timeAndRand32[1]+ControlCenter.getInstance().getBaseInfo().gSessionId+EncryptUtil.ANDROID_KEY;
//            }else {
                aesSource = timeAndRand32[0]+timeAndRand32[1]+EncryptUtil.ANDROID_KEY;

//            }

            String aesKey = EncryptUtil.md5(aesSource).substring(8,24);
//            String aesKey ="ee66aeffd8382151";
//            String aesKey = EncryptUtil.md5(timeAndRand32[0]+timeAndRand32[1]+EncryptUtil.ANDROID_KEY).substring(8,24);
            Log.i("gameSDK:", "dataDecrypt aesKeySource = " + timeAndRand32[0]+timeAndRand32[1]+EncryptUtil.ANDROID_KEY);

            Log.i("gameSDK:", "dataDecrypt aesKeyMD5 = " + EncryptUtil.md5(timeAndRand32[0]+timeAndRand32[1]+EncryptUtil.ANDROID_KEY));

            Log.i("gameSDK:", "dataDecrypt aesKey = " + aesKey);

            String dataDecrypt = AESUtil.Decrypt(d, aesKey, iv);

            Log.i("gameSDK:", "dataDecrypt decryptResult =" + dataDecrypt);

            return dataDecrypt;
        }catch (Exception e){
            e.printStackTrace();
            Log.d("","解析失败");
        }
        return "";
    }
}


