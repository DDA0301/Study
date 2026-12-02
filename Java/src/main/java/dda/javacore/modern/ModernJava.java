package dda.javacore.modern;

import java.util.*;
import java.util.function.*;
import java.util.stream.*;

/** Java 8+: lambda, functional interfaces, stream, Optional, method reference, record, sealed. */
public class ModernJava {
    // Lambda cần functional interface: đúng 1 abstract method.
    @FunctionalInterface
    interface Operation {
        int apply(int a, int b);
    }

    record Student(String name, int score) {
        Student { // compact constructor validates and normalizes
            Objects.requireNonNull(name);
            if (score < 0 || score > 100) throw new IllegalArgumentException("Điểm 0..100");
        }
    }

    sealed interface Shape permits Circle, Rectangle {}
    record Circle(double radius) implements Shape {}
    record Rectangle(double width, double height) implements Shape {}

    public static void main(String[] args) {
        Operation add = (a, b) -> a + b;
        Operation multiply = (a, b) -> a * b;
        System.out.println("Lambda add: " + add.apply(3, 4));
        System.out.println("Lambda multiply: " + multiply.apply(3, 4));

        Predicate<Integer> positive = n -> n > 0;
        Function<Integer, String> label = n -> "Số " + n;
        Consumer<String> print = System.out::println;
        Supplier<Double> random = Math::random;
        print.accept(label.apply(positive.test(-1) ? 5 : 10));
        System.out.println("Supplier random: " + random.get());

        List<Student> students = List.of(
                new Student("An", 95), new Student("Bình", 72),
                new Student("Chi", 88), new Student("Dũng", 72));

        List<String> excellent = students.stream()
                .filter(s -> s.score() >= 88)
                .sorted(Comparator.comparing(Student::name))
                .map(Student::name)
                .toList(); // Stream.toList() Java 16+: immutable
        System.out.println("Giỏi: " + excellent);

        int sum = IntStream.rangeClosed(1, 10).sum();
        double avg = students.stream().mapToInt(Student::score).average().orElse(0);
        Map<Integer, List<Student>> byScore = students.stream()
                .collect(Collectors.groupingBy(Student::score));
        Map<Integer, Long> scoreCount = students.stream()
                .collect(Collectors.groupingBy(Student::score, Collectors.counting()));
        System.out.println("Sum= " + sum + ", average= " + avg);
        System.out.println("Group: " + byScore);
        System.out.println("Count: " + scoreCount);

        // Optional không dùng cho field/parameter; chủ yếu mô tả kết quả có thể rỗng.
        Optional<String> first = students.stream().map(Student::name).findFirst();
        System.out.println("Optional: " + first.orElse("Không có"));

        Optional<Integer> empty = Optional.empty();
        System.out.println("Optional orElseGet: " + empty.orElseGet(() -> 0));

        // Pattern matching for instanceof (Java 16+) và switch expression (Java 14+).
        Object value = "101";
        if (value instanceof String text && text.length() == 3) {
            System.out.println("Pattern match length: " + text.length());
        }

        int day = 3;
        String dayName = switch (day) {
            case 1 -> "Monday";
            case 2 -> "Tuesday";
            case 3 -> "Wednesday";
            default -> "Other";
        };
        System.out.println("Switch expression: " + dayName);

        // pattern matching switch cần JDK hỗ trợ; ví dụ đây dùng sealed type ở dạng chuẩn.
        Shape circle = new Circle(2.0);
        double area = switch (circle) {
            case Circle c -> Math.PI * c.radius() * c.radius();
            case Rectangle r -> r.width() * r.height();
        };
        System.out.println("Sealed Shape area: " + area);

        // var inference chỉ cho local variables; không thay thế kiểu trong API public.
        var studentsCopy = new ArrayList<Student>(students);
        studentsCopy.sort(Comparator.comparingInt(Student::score).reversed());
        System.out.println("var + records: " + studentsCopy);
    }
}
