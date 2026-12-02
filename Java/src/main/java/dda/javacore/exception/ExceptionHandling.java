package dda.javacore.exception;

import java.io.*;

/** Checked, unchecked, try/catch/finally, try-with-resources và custom exception. */
public class ExceptionHandling {
    public static void main(String[] args) {
        try {
            divide(10, 0);
        } catch (ArithmeticException e) {
            // Bắt sai chỉ ở mức cần thiết; log stack trace ở thực tế.
            System.out.println("Lỗi tính toán: " + e.getMessage());
        }

        try {
            validateAge(-1);
        } catch (InvalidAgeException e) {
            System.out.println("Custom checked? " + e.getMessage());
        }

        try {
            readFileRisky("file-khong-ton-tai.txt");
        } catch (IOException e) {
            System.out.println("Checked IOException: " + e.getMessage());
        }

        // try-with-resources tự đóng stream; viết lại đúng thứ tự đóng khi có nhiều resource.
        try (ByteArrayInputStream input = new ByteArrayInputStream("hello".getBytes())) {
            System.out.println("Đọc byte: " + input.read());
        } catch (IOException e) {
            System.out.println(e.getMessage());
        }

        try {
            int[] values = {1, 2};
            System.out.println(values[5]);
        } catch (ArrayIndexOutOfBoundsException e) {
            System.out.println("Lỗi unchecked: truy cập ngoài mảng");
        }

        try {
            throwWithSuppressed();
        } catch (Exception e) {
            System.out.println("Ngoại lệ chính: " + e);
            for (Throwable suppressed : e.getSuppressed()) {
                System.out.println("Ngoại lệ kèm theo: " + suppressed);
            }
        }

        // Multi-catch: các exception không có quan hệ cha-con trực tiếp.
        try {
            if (args.length == 0) throw new NumberFormatException("Không có argument");
            Integer.parseInt(args[0]);
        } catch (NumberFormatException | ArrayIndexOutOfBoundsException e) {
            System.out.println("Lỗi dữ liệu đầu vào: " + e.getMessage());
        } finally {
            System.out.println("Finally luôn chạy (trừ System.exit/kill)");
        }
    }

    static int divide(int a, int b) {
        if (b == 0) throw new ArithmeticException("Không thể chia cho 0");
        return a / b;
    }

    static void validateAge(int age) throws InvalidAgeException {
        if (age < 0) throw new InvalidAgeException(age);
    }

    static void readFileRisky(String path) throws IOException {
        // Demo khai báo checked exception; thực tế nên xử lý path/encoding cụ thể.
        try (BufferedReader reader = new BufferedReader(new FileReader(path))) {
            reader.readLine();
        }
    }

    static void throwWithSuppressed() throws Exception {
        Exception primary = new Exception("Ngoại lệ chính");
        primary.addSuppressed(new Exception("Lỗi khi dọn tài nguyên"));
        throw primary;
    }
}

class InvalidAgeException extends Exception {
    InvalidAgeException(int age) { super("Tuổi không hợp lệ: " + age); }
}
