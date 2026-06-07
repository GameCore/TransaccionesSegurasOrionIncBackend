package orioninc.transaccion.segura.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.Cipher;
import javax.crypto.spec.SecretKeySpec;
import java.util.Base64;

@Service
public class CryptoService {
    @Value("${AES_SECRET_KEY}")
    private String aesSecretKey;

    public String decrypt(String encryptedData) throws Exception {
        // Validación de seguridad para asegurar que el entorno provee los 32 bytes necesarios
        if (aesSecretKey == null || aesSecretKey.getBytes("UTF-8").length != 32) {
            throw new IllegalArgumentException("La llave AES_SECRET_KEY mapeada en las variables de entorno debe ser de exactamente 32 bytes.");
        }

        SecretKeySpec keySpec = new SecretKeySpec(aesSecretKey.getBytes("UTF-8"), "AES");
        Cipher cipher = Cipher.getInstance("AES/ECB/PKCS5Padding");
        cipher.init(Cipher.DECRYPT_MODE, keySpec);

        byte[] decodedBytes = Base64.getDecoder().decode(encryptedData);
        byte[] decryptedBytes = cipher.doFinal(decodedBytes);
        return new String(decryptedBytes, "UTF-8");
    }
}
