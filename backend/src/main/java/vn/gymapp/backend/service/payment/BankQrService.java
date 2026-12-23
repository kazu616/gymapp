package vn.gymapp.backend.service.payment;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.text.Normalizer;
import java.util.*;
import org.springframework.stereotype.Service;
import static vn.gymapp.backend.util.InputUtil.*;
import vn.gymapp.backend.config.BankCatalog;
import vn.gymapp.backend.exception.Problem;
import vn.gymapp.backend.service.dto.payment.BankQrData;

@Service
public class BankQrService {
    private final BankCatalog banks;
    public BankQrService(BankCatalog banks) { this.banks=banks; }
    public List<BankCatalog.Bank> banks() { return banks.all(); }

    public BankCatalog.Bank resolve(String value) {
        String key=normalize(value);
        return banks.all().stream().filter(bank->List.of(bank.bin(),bank.code(),bank.shortName(),bank.name()).stream()
                .anyMatch(alias->normalize(alias).equals(key))).findFirst()
                .orElseThrow(()->Problem.invalid("Chọn ngân hàng trong danh sách ngân hàng hỗ trợ VietQR."));
    }

    public Map<String,Object> recipient(Map<String,Object> branch) {
        if(text(branch,"bank_name")==null || text(branch,"bank_account_no")==null || text(branch,"bank_account_holder")==null)
            throw Problem.conflict("Chi nhánh chưa có đủ thông tin nhận chuyển khoản. Vào Chi nhánh để chọn ngân hàng, số tài khoản và chủ tài khoản.");
        BankCatalog.Bank bank = resolve(required(branch,"bank_name"));
        String account=required(branch,"bank_account_no");
        if(!account.matches("[A-Za-z0-9]{1,34}")) throw Problem.invalid("Số tài khoản chỉ gồm chữ hoặc số, tối đa 34 ký tự.");
        return Map.of("bank_name",bank.shortName(),"bank_bin",bank.bin(),"bank_account_no",account,
                "bank_account_holder",required(branch,"bank_account_holder"));
    }

    public BankQrData checkout(Map<String,Object> recipient,long order,BigDecimal amount) {
        String memo="GYM"+order;
        String beneficiary=tlv("00",recipient.get("bank_bin").toString())+tlv("01",recipient.get("bank_account_no").toString());
        String merchant=tlv("00","A000000727")+tlv("01",beneficiary)+tlv("02","QRIBFTTA");
        String data=tlv("00","01")+tlv("01","12")+tlv("38",merchant)+tlv("53","704")
                +tlv("54",amount.toBigIntegerExact().toString())+tlv("58","VN")+tlv("62",tlv("08",memo))+"6304";
        int crc=0xFFFF;
        for(byte value:data.getBytes(StandardCharsets.US_ASCII)) {
            crc^=(value&0xFF)<<8;
            for(int i=0;i<8;i++) crc=(crc&0x8000)!=0?(crc<<1)^0x1021:crc<<1;
            crc&=0xFFFF;
        }
        String payload = data + String.format(Locale.ROOT, "%04X", crc);
        return new BankQrData((String) recipient.get("bank_name"), (String) recipient.get("bank_bin"),
                (String) recipient.get("bank_account_no"), (String) recipient.get("bank_account_holder"),
                memo, payload);
    }

    private String tlv(String tag,String value) {
        if(value.length()>99 || !StandardCharsets.US_ASCII.newEncoder().canEncode(value)) throw Problem.invalid("Thông tin QR không hợp lệ.");
        return tag+String.format(Locale.ROOT,"%02d",value.length())+value;
    }
    private String normalize(String value) {
        return Normalizer.normalize(Objects.toString(value,""),Normalizer.Form.NFD).replaceAll("\\p{M}","")
                .toLowerCase(Locale.ROOT).replace('đ','d').replaceAll("[^a-z0-9]","");
    }
}
