package dda.javacore.libraries;

import java.io.*;
import java.nio.file.*;
import java.nio.charset.StandardCharsets;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.regex.*;

/** Các thư viện/hàm Java phổ biến: I/O, nio, time, regex, utility, math và arrays. */
public class CommonLibraries {
    public static void main(String[] args) throws Exception {
        // java.util.Arrays: copy, sort, search, fill, stream.
        int[] numbers = {5, 1, 4, 2, 3};
        System.out.println("Arrays before: " + Arrays.toString(numbers));
        Arrays.sort(numbers);
        System.out.println("Arrays sorted: " + Arrays.toString(numbers));
        System.out.println("binarySearch 3: " + Arrays.binarySearch(numbers, 3));

        int[] copied = Arrays.copyOf(numbers, numbers.length + 2);
        Arrays.fill(copied, 3, copied.length, -1);
        System.out.println("Arrays copy/fill: " + Arrays.toString(copied));

        // java.util.Collections: hàm thống dụng, có thể trả view read-only.
        List<Integer> list = new ArrayList<>(List.of(3, 1, 2));
        Collections.sort(list);
        Collections.reverse(list);
        Collections.shuffle(list, new Random(42));
        System.out.println("Collections: " + list);
        System.out.println("max=" + Collections.max(list) + ", min=" + Collections.min(list));

        // java.math: tiền tệ/số lớn chính xác.
        System.out.println("GCD: " + java.math.BigInteger.valueOf(48).gcd(java.math.BigInteger.valueOf(18)));

        // java.time API là immutable và xử lý timezone tốt.
        LocalDate date = LocalDate.of(2026, 12, 1);
        LocalTime time = LocalTime.of(11, 29);
        LocalDateTime dt = LocalDateTime.of(date, time);
        ZonedDateTime hcm = dt.atZone(ZoneId.of("Asia/Ho_Chi_Minh"));
        System.out.println("Date: " + date + ", plusDays: " + date.plusDays(10));
        System.out.println("Zoned: " + hcm.format(DateTimeFormatter.ISO_ZONED_DATE_TIME));

        Duration duration = Duration.between(LocalTime.of(8, 0), LocalTime.of(9, 30));
        Period period = Period.between(LocalDate.of(2020, 1, 1), date);
        System.out.println("Duration: " + duration + ", Period: " + period);

        // Regex: Pattern/Matcher/replaceAll/split.
        Pattern emailPattern = Pattern.compile("[\\w.-]+@[\\w.-]+\\.[A-Za-z]{2,}");
        String emailText = "Liên hệ a@gmail.com hoặc support@company.vn";
        Matcher matcher = emailPattern.matcher(emailText);
        while (matcher.find()) System.out.println("Email: " + matcher.group());
        System.out.println("Replace: " + emailText.replaceAll(emailPattern.pattern(), "[EMAIL]"));

        // java.nio.file: đọc/ghi UTF-8, create temp file, files list.
        Path temp = Files.createTempFile("java-core-", ".txt");
        Files.writeString(temp, "Dòng 1\nDòng 2\n", StandardCharsets.UTF_8);
        List<String> lines = Files.readAllLines(temp, StandardCharsets.UTF_8);
        System.out.println("Files read: " + lines);
        Files.deleteIfExists(temp);

        // java.io: File, InputStream/OutputStream khi làm việc stream bytes.
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        try (DataOutputStream out = new DataOutputStream(bytes)) {
            out.writeInt(123456);
        }
        try (DataInputStream in = new DataInputStream(new ByteArrayInputStream(bytes.toByteArray()))) {
            System.out.println("DataStream int: " + in.readInt());
        }

        // Scanner/Input parsing.
        try (Scanner scanner = new Scanner("10 20 30")) {
            int total = 0;
            while (scanner.hasNextInt()) total += scanner.nextInt();
            System.out.println("Scanner total: " + total);
        }

        // Objects, Optional và UUID tiện ích.
        Objects.requireNonNull("value");
        System.out.println("UUID: " + UUID.randomUUID());

        // Math và Random.
        System.out.println("Math: pow=" + Math.pow(2, 10) + ", sqrt=" + Math.sqrt(81));
        Random random = new Random(123);
        System.out.println("Random(123): " + random.nextInt(100));
    }
}
