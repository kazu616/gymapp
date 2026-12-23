package vn.gymapp.backend.seed;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.text.Normalizer;
import java.time.LocalDate;
import java.util.*;
import java.util.List;
import org.springframework.stereotype.Component;
import vn.gymapp.backend.model.enums.Gender;

@Component
public class DemoProfiles {
    private final List<String> male;
    private final List<String> female;
    private final JsonNode provinces;
    private static final String[] SURNAMES={"Nguyễn","Nguyễn","Nguyễn","Trần","Trần","Lê","Phạm","Hoàng","Huỳnh","Phan","Vũ","Võ","Đặng","Bùi","Đỗ","Hồ","Ngô","Dương","Lý"};
    private static final String[][] MACHINES={
        {"Máy chạy bộ","Life Fitness Integrity","118000000","Vệ sinh băng tải và kiểm tra độ căng hằng tuần"},
        {"Xe đạp tập đứng","Life Fitness Lifecycle C1","28500000","Kiểm tra bàn đạp và chỉnh độ cao yên"},
        {"Máy tập elip","Life Fitness E1","52000000","Bôi trơn khớp chuyển động định kỳ"},
        {"Máy kéo xô","Impulse IF9302","32500000","Kiểm tra cáp kéo và chốt chọn tạ"},
        {"Máy đẩy ngực","Impulse IF9301","34800000","Kiểm tra đệm ghế và dây cáp"},
        {"Máy đạp chân","Impulse SL7020","46500000","Kiểm tra ray trượt và chốt an toàn"},
        {"Giàn gánh tạ","Impulse SL7014","38500000","Kiểm tra móc khóa an toàn trước mỗi ca"},
        {"Ghế tập điều chỉnh","Impulse IT7011","6900000","Kiểm tra bu lông và chốt chỉnh lưng"}
    };

    public DemoProfiles(ObjectMapper mapper) throws IOException {
        male=names("boy.txt");
        female=names("girl.txt");
        try(InputStream stream = resource("addresses.json")) { provinces=mapper.readTree(stream); }
        if(male.isEmpty() || female.isEmpty() || !provinces.isArray() || provinces.isEmpty())
            throw new IOException("Thiếu dữ liệu nguồn seed Việt Nam");
    }

    private InputStream resource(String name) throws IOException {
        InputStream stream = getClass().getResourceAsStream("/seed/vn/"+name);
        if(stream==null) throw new FileNotFoundException(name);
        return stream;
    }

    private List<String> names(String file) throws IOException {
        try(BufferedReader reader = new BufferedReader(new InputStreamReader(resource(file),StandardCharsets.UTF_8))) {
            return reader.lines().map(s->s.replace("\uFEFF","").trim())
                    .filter(s->s.matches("[\\p{L} ]{3,60}")).distinct().toList();
        }
    }

    public Map<String,Object> member(int sequence,LocalDate today) {
        Random random = new Random(20261216L+sequence*7919L);
        return person(random,random.nextBoolean(),today,18,65,sequence);
    }

    public Map<String,Object> staff(int sequence,Boolean woman,LocalDate today,LocalDate opened) {
        Random random = new Random(6072026L+sequence*3571L);
        Map<String, Object> fields = person(random,woman==null?random.nextBoolean():woman,today,24,44,10000L+sequence);
        fields.put("phone","+8493%07d".formatted(sequence));
        fields.put("hired_on",opened.plusDays(random.nextInt(20)));
        return fields;
    }

    public Map<String,Object> equipment(int sequence,LocalDate opened) {
        String[] model = MACHINES[(sequence-1)%MACHINES.length];
        LinkedHashMap<String, Object> fields = new LinkedHashMap<String,Object>();
        fields.put("name",model[0]);
        fields.put("model_name",model[1]);
        fields.put("unit_price_vnd",Long.parseLong(model[2]));
        fields.put("purchased_on",opened.minusDays(7+sequence*2));
        fields.put("note",model[3]+". Giá mua giả lập cho bộ dữ liệu demo.");
        return fields;
    }

    private Map<String,Object> person(Random random,boolean woman,LocalDate today,int minAge,int maxAge,long sequence) {
        List<String> names = woman?female:male;
        String name=SURNAMES[random.nextInt(SURNAMES.length)]+" "+names.get(random.nextInt(names.size()));
        LocalDate latest=today.minusYears(minAge);
        LocalDate earliest=today.minusYears(maxAge+1).plusDays(1);
        LocalDate birthday=LocalDate.ofEpochDay(earliest.toEpochDay()+random.nextLong(latest.toEpochDay()-earliest.toEpochDay()+1));
        JsonNode province;
        if(random.nextInt(10)<8) {
            province=null;
            for(JsonNode candidate:provinces) if(candidate.path("Code").asText().equals("79")) { province=candidate; break; }
            if(province==null) throw new IllegalStateException("Thiếu địa chỉ Thành phố Hồ Chí Minh");
        } else province=provinces.get(random.nextInt(provinces.size()));
        JsonNode wards = province.path("Wards");
        String address=wards.get(random.nextInt(wards.size())).path("FullName").asText()+", "+province.path("FullName").asText();
        String slug=Normalizer.normalize(name,Normalizer.Form.NFD).replaceAll("\\p{M}+","")
                .replace('đ','d').replace('Đ','D').toLowerCase(Locale.ROOT).replace(' ','.');
        LinkedHashMap<String, Object> result = new LinkedHashMap<String,Object>();
        result.put("full_name",name);
        result.put("date_of_birth",birthday);
        result.put("gender",woman?Gender.FEMALE.name():Gender.MALE.name());
        result.put("address",address);
        result.put("email",slug+"."+sequence+"@example.com");
        return result;
    }
}
