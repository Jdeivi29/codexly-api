package com.codexly.common.util;

import com.codexly.common.exception.InternalErrorException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;

import javax.crypto.Cipher;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.util.Base64;

@Component
public class CryptUtil {

    private static final String ALGORITHM = "AES/CBC/PKCS5Padding";
    private static final BCryptPasswordEncoder BCRYPT = new BCryptPasswordEncoder();

    private final SecretKeySpec secretKey;
    private final IvParameterSpec ivSpec;

    public CryptUtil(
            @Value("${codexly.security.aes-key}") String aesKey,
            @Value("${codexly.security.aes-iv}") String aesIv
    ) {
        this.secretKey = new SecretKeySpec(aesKey.getBytes(), "AES");
        this.ivSpec    = new IvParameterSpec(aesIv.getBytes());
    }

    public String decryptAES(String ciphertext) {
        try {
            byte[] encrypted = Base64.getDecoder().decode(ciphertext);
            Cipher cipher = Cipher.getInstance(ALGORITHM);
            cipher.init(Cipher.DECRYPT_MODE, secretKey, ivSpec);
            return new String(cipher.doFinal(encrypted));
        } catch (Exception e) {
            throw new InternalErrorException("Failed to decrypt payload");
        }
    }

    public String encryptAES(String plaintext) {
        try {
            Cipher cipher = Cipher.getInstance(ALGORITHM);
            cipher.init(Cipher.ENCRYPT_MODE, secretKey, ivSpec);
            return Base64.getEncoder().encodeToString(cipher.doFinal(plaintext.getBytes()));
        } catch (Exception e) {
            throw new InternalErrorException("Failed to encrypt payload");
        }
    }

    public String hashBCrypt(String raw) {
        return BCRYPT.encode(raw);
    }

    public boolean matchBCrypt(String raw, String hash) {
        return BCRYPT.matches(raw, hash);
    }
}
