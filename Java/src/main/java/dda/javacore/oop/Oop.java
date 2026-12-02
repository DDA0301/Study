package dda.javacore.oop;

import java.util.Objects;

/** Demo đầy đủ 4 tính chất OOP và các khái niệm liên quan. */
public class Oop {
    public static void main(String[] args) {
        Shape circle = new Circle(3.0, "Đỏ");
        Shape rectangle = new Rectangle(4.0, 5.0, "Xanh");

        // Đa hình: cùng lời gọi area(), hành vi khác nhau theo đối tượng thực.
        System.out.println(circle + " diện tích = " + circle.area());
        System.out.println(rectangle + " diện tích = " + rectangle.area());

        Circle c = new Circle(3.0, "Đỏ");
        System.out.println("equals: " + c.equals(new Circle(3.0, "Đỏ")));

        // Kế thừa: dùng is-a, không nên kế thừa chỉ để tái sử dụng code.
        printInfo(new Student("An", 20, "SV001"));

        // Trừu tượng hóa qua interface: có thể thay đổi implementation mà không đổi client.
        Payment cash = new CashPayment();
        Payment bank = new BankPayment();
        System.out.println(cash.pay(100_000));
        System.out.println(bank.pay(100_000));
    }

    private static void printInfo(Person person) {
        System.out.println(person.introduce());
    }
}

/** Đóng gói: ẩn trạng thái bằng private và kiểm tra qua getter/setter. */
abstract class Shape {
    private final String color;

    protected Shape(String color) {
        this.color = Objects.requireNonNull(color);
    }

    public String getColor() { return color; }

    // Trừu tượng: lớp con bắt buộc triển khai quy tắc diện tích.
    public abstract double area();

    @Override
    public String toString() { return getClass().getSimpleName() + "[color=" + color + "]"; }
}

class Circle extends Shape {
    private final double radius;

    Circle(double radius, String color) {
        super(color);
        if (radius <= 0) throw new IllegalArgumentException("Bán kính phải dương");
        this.radius = radius;
    }

    public double getRadius() { return radius; }

    @Override
    public double area() { return Math.PI * radius * radius; }

    // equals và hashCode phải đồng nhất để hoạt động đúng trong Collection.
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Circle circle)) return false;
        return Double.compare(radius, circle.radius) == 0
                && getColor().equals(circle.getColor());
    }

    @Override
    public int hashCode() {
        return Objects.hash(radius, getColor());
    }
}

class Rectangle extends Shape {
    private final double width;
    private final double height;

    Rectangle(double width, double height, String color) {
        super(color);
        if (width <= 0 || height <= 0) throw new IllegalArgumentException("Kích thước phải dương");
        this.width = width;
        this.height = height;
    }

    @Override
    public double area() { return width * height; }
}

class Person {
    private final String name;
    private final int age;

    Person(String name, int age) {
        if (name == null || name.isBlank()) throw new IllegalArgumentException("Tên không hợp lệ");
        if (age < 0) throw new IllegalArgumentException("Tuổi không âm");
        this.name = name;
        this.age = age;
    }

    public String getName() { return name; }
    public int getAge() { return age; }
    public String introduce() { return "Xin chào, tôi là " + name + ", " + age + " tuổi"; }
}

class Student extends Person {
    private final String studentId;

    Student(String name, int age, String studentId) {
        super(name, age);
        this.studentId = Objects.requireNonNull(studentId);
    }

    @Override
    public String introduce() { return super.introduce() + "; mã SV: " + studentId; }
}

// Interface mô tả năng lực, không mô tả "dữ liệu cụ thể" của việc thanh toán.
interface Payment {
    String pay(double amount);
}

class CashPayment implements Payment {
    @Override
    public String pay(double amount) {
        if (amount < 0) throw new IllegalArgumentException("Số tiền không âm");
        return "Thanh toán tiền mặt: " + amount;
    }
}

class BankPayment implements Payment {
    @Override
    public String pay(double amount) {
        if (amount < 0) throw new IllegalArgumentException("Số tiền không âm");
        return "Thanh toán ngân hàng: " + amount;
    }
}
