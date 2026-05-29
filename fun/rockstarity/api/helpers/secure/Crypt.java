package fun.rockstarity.api.helpers.secure;

import java.io.UnsupportedEncodingException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Arrays;
import java.util.Base64;
import java.util.Map;

import javax.crypto.Cipher;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;

import fun.rockstarity.api.secure.Debugger;
import ru.kotopushka.antiautistleak.obfuscator.includes.annotations.compile.ReleaseCompileToNativeCalls;

/**
 * @author ConeTin
 * @since 3 дек. 2023 г.
 */

@ReleaseCompileToNativeCalls
public class Crypt {
	
	private static byte[] key;
	private static SecretKeySpec secretKey;
	private static final String CRYPT_SECRET = System.getenv("CRYPT_SECRET") != null ? System.getenv("CRYPT_SECRET") : "PassWorld";
	
	public static String encrypt(String strToEncrypt) 
    {
        try
        {
            setKey(CRYPT_SECRET);
            Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
            byte[] iv = new byte[16];
            new SecureRandom().nextBytes(iv);
            IvParameterSpec ivSpec = new IvParameterSpec(iv);
            cipher.init(Cipher.ENCRYPT_MODE, secretKey, ivSpec);
            byte[] encrypted = cipher.doFinal(strToEncrypt.getBytes("UTF-8"));
            byte[] combined = new byte[iv.length + encrypted.length];
            System.arraycopy(iv, 0, combined, 0, iv.length);
            System.arraycopy(encrypted, 0, combined, iv.length, encrypted.length);
            return Base64.getEncoder().encodeToString(combined);
        } 
        catch (Exception e) 
        {
        	Debugger.print(e);
        }
        return null;
    }
 
    public static String decrypt(String strToDecrypt) 
    {
        try
        {
            setKey(CRYPT_SECRET);
            byte[] decoded = Base64.getDecoder().decode(strToDecrypt);
            byte[] iv = Arrays.copyOfRange(decoded, 0, 16);
            byte[] encrypted = Arrays.copyOfRange(decoded, 16, decoded.length);
            Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
            IvParameterSpec ivSpec = new IvParameterSpec(iv);
            cipher.init(Cipher.DECRYPT_MODE, secretKey, ivSpec);
            return new String(cipher.doFinal(encrypted));
        } 
        catch (Exception e) 
        {
        	Debugger.print(e);
        }
        return null;
    }
    
    public static void setKey(String myKey) 
    {
        MessageDigest sha = null;
        try {
            key = myKey.getBytes("UTF-8");
            sha = MessageDigest.getInstance("SHA-256");
            key = sha.digest(key);
            key = Arrays.copyOf(key, 16); 
            secretKey = new SecretKeySpec(key, "AES");
        } 
        catch (NoSuchAlgorithmException e) {
        	Debugger.print(e);
        } 
        catch (UnsupportedEncodingException e) {
        	Debugger.print(e);
        }
    }
	
}
