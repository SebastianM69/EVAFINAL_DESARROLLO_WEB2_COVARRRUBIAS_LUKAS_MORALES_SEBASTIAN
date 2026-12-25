package cl.ipss.colecciones;

import java.io.*;
import javax.imageio.ImageIO;
import java.security.MessageDigest;
import java.util.HexFormat;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;
import static org.springframework.http.HttpStatus.*;

/** Comprueba el formato real y limita dimensiones antes de decodificar. */
class Imagenes {
    static byte[] validar(MultipartFile archivo) {
        try {
            byte[] bytes = archivo.getBytes();
            try (var in = ImageIO.createImageInputStream(new ByteArrayInputStream(bytes))) {
                var lectores = ImageIO.getImageReaders(in);
                if (!lectores.hasNext()) throw new IOException();
                var lector = lectores.next();
                try {
                    if (!lector.getFormatName().matches("(?i)png|jpeg")) throw new IOException();
                    lector.setInput(in);
                    if ((long)lector.getWidth(0)*lector.getHeight(0)>8000000) throw new IOException();
                    lector.read(0);
                    return bytes;
                } finally { lector.dispose(); }
            }
        } catch (IOException | IllegalArgumentException ex) {
            throw new ResponseStatusException(UNSUPPORTED_MEDIA_TYPE,"Se requiere PNG o JPEG válido de hasta 8 megapíxeles.");
        }
    }

    static String huella(byte[] bytes) {
        try { return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(bytes)); }
        catch (java.security.NoSuchAlgorithmException ex) { throw new IllegalStateException(ex); }
    }
}
