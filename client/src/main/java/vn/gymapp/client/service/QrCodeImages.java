package vn.gymapp.client.service;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.EncodeHintType;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel;
import java.awt.image.BufferedImage;
import java.util.Map;

public final class QrCodeImages {
    private QrCodeImages() {}
    public static BufferedImage image(String payload,int size) {
        try {
            BitMatrix matrix = new QRCodeWriter().encode(payload,BarcodeFormat.QR_CODE,size,size,
                    Map.of(EncodeHintType.MARGIN,3,EncodeHintType.ERROR_CORRECTION,ErrorCorrectionLevel.M));
            BufferedImage image = new BufferedImage(size,size,BufferedImage.TYPE_INT_RGB);
            for(int y=0;y<size;y++) for(int x=0;x<size;x++) image.setRGB(x,y,matrix.get(x,y)?0x000000:0xFFFFFF);
            return image;
        } catch(com.google.zxing.WriterException e) {throw new IllegalArgumentException("Không tạo được mã QR.",e);}
    }
}
