# Java Core Practice

Project học Java Core bằng nhiều file độc lập, mỗi file đều có `main()` và comment ngắn.

## Yêu cầu
- JDK 25
- Maven 3.10+

## Biên dịch và chạy
```powershell
mvn clean compile
mvn exec:java -Dexec.mainClass=dda.javacore.oop.Oop
```
Maven Exec chưa được khai báo trong `pom.xml`, có thể chạy class sau compile:
```powershell
java -cp target/classes dda.javacore.oop.Oop
java -cp target/classes dda.javacore.core.DataTypesAndString
java -cp target/classes dda.javacore.collections.CollectionsFramework
java -cp target/classes dda.javacore.exception.ExceptionHandling
java -cp target/classes dda.javacore.concurrency.Concurrency
java -cp target/classes dda.javacore.modern.ModernJava
java -cp target/classes dda.javacore.libraries.CommonLibraries
java -cp target/classes dda.javacore.algorithms.Algorithms
```

## Danh sách chủ đề
- `oop`: đóng gói, kế thừa, đa hình, trừu tượng, interface, equals/hashCode.
- `core`: primitive, wrapper, boxing, BigDecimal, String pool, StringBuilder.
- `collections`: List/Set/Map, Generics, PECS, độ phức tạp trung bình.
- `exception`: checked/unchecked, custom exception, try-with-resources, suppressed.
- `concurrency`: Thread, Executor, Future, CompletableFuture, lock, atomics, synchronization.
- `modern`: lambda, Stream, Optional, record, sealed, switch/pattern matching, `var`.
- `libraries`: Arrays, Collections, Time API, Regex, Files, I/O, Scanner, Math.
- `algorithms`: tìm kiếm, sắp xếp, mảng, chuỗi, cửa sổ trượt, đệ quy, quay lui, DP, tham lam, đồ thị, cây.

Các ví dụ chú trọng nguyên tắc tổng quát; với bài phỏng vấn hoặc production cần xem riêng ràng buộc dữ liệu, memory, threadsafety và mục tiêu độ phức tạp.
