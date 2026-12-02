package dda.javacore.core;

import java.math.BigDecimal;
import java.math.RoundingMode;

/** Kiểu dữ liệu, boxing/unboxing, BigDecimal và String/immutability. */
public class DataTypesAndString {
    public static void main(String[] args) {
        // 8 primitive: byte, short, int, long, float, double, char, boolean.
        byte b = 127;
        short s = 32_000;
        int i = 2_000_000_000;
        long l = 9_000_000_000L;
        float f = 3.14f;
        double d = 1.23e10;
        char ch = 'A';
        boolean ok = true;
        System.out.printf("Primitive: %d %d %d %d %.2f %.1e %c %b%n", b, s, i, l, f, d, ch, ok);

        // Wrapper tự boxing/unboxing; Integer cache chỉ dùng -128..127 trong Java chuẩn.
        Integer x = 127;
        Integer y = 127;
        Integer a = 128;
        Integer z = 128;
        System.out.println("Integer 127 == nhau? " + (x == y));
        System.out.println("Integer 128 == nhau? " + (a == z));
        System.out.println("So sánh Integer đúng: " + a.equals(z));

        // Không dùng double/float cho tiền tệ vì sai số nhị phân.
        BigDecimal price = new BigDecimal("19.99");
        BigDecimal vat = new BigDecimal("0.10");
        BigDecimal total = price.multiply(BigDecimal.ONE.add(vat)).setScale(2, RoundingMode.HALF_UP);
        System.out.println("BigDecimal total: " + total);

        // String bất biến: mỗi phép tạo chuỗi mới không sửa chuỗi gốc.
        String original = "Java";
        String changed = original.concat(" Core");
        System.out.println(original); // Java
        System.out.println(changed); // Java Core

        // String Pool nên dùng equals để so sánh nội dung.
        String pool = "hello";
        String anotherPool = "hello";
        String heap = new String("hello");
        System.out.println("pool ==: " + (pool == anotherPool));
        System.out.println("new == pool: " + (heap == pool));
        System.out.println("equals: " + heap.equals(pool));

        // StringBuilder thay StringBuilder += trong vòng lặp; StringJoiner ghép an toàn.
        StringBuilder builder = new StringBuilder();
        for (int n = 1; n <= 5; n++) builder.append(n).append(n < 5 ? '-' : ' ');
        System.out.println("Builder: " + builder);

        String text = "  Lập Trình Java  ";
        System.out.println("trim-style: " + text.strip());
        System.out.println("upper: " + text.strip().toUpperCase());
        System.out.println("substring: " + text.strip().substring(0, 3));
        System.out.println("split: " + java.util.Arrays.toString(text.strip().split("\\s+")));
    }
}
