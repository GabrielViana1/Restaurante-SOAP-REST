package br.edu.soa.restaurante.infraestrutura;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.WriterException;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import java.io.ByteArrayOutputStream;
import java.io.IOException;

/** Gera a imagem PNG de um QR Code que aponta para o cardápio da mesa. */
public final class QrCode {

    private QrCode() { }

    /** Ex.: gerar("http://localhost:8080/restaurante/cardapio/index.html?mesa=2") */
    public static byte[] gerar(String texto) {
        try {
            BitMatrix matriz = new QRCodeWriter().encode(texto, BarcodeFormat.QR_CODE, 300, 300);
            ByteArrayOutputStream png = new ByteArrayOutputStream();
            MatrixToImageWriter.writeToStream(matriz, "PNG", png);
            return png.toByteArray();
        } catch (WriterException | IOException e) {
            throw new IllegalStateException("Não foi possível gerar o QR Code.", e);
        }
    }
}
