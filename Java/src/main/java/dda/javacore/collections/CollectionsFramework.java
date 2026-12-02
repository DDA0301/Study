package dda.javacore.collections;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/** Collections Framework: hoạt động, phân loại, lợi ích và độ phức tạp trung bình. */
public class CollectionsFramework {
    public static void main(String[] args) {
        // List cho phép trùng lặp, có thứ tự. ArrayList: truy cập nhanh, thêm cuối nhanh.
        List<String> array = new ArrayList<>(List.of("A", "B", "C", "A"));
        array.add("D");
        System.out.println("ArrayList get(2): " + array.get(2) + " / " + array);

        // LinkedList: chèn/xóa ở đầu/giữa tốt, truy cập theo index chậm.
        LinkedList<Integer> linked = new LinkedList<>(List.of(2, 4, 6));
        linked.addFirst(1);
        linked.addLast(7);
        System.out.println("LinkedList: " + linked);

        // Set loại trùng lặp. HashSet không bảo đảm thứ tự.
        Set<Integer> hashSet = new HashSet<>(List.of(3, 1, 2, 1));
        Set<Integer> linkedSet = new LinkedHashSet<>(List.of(3, 1, 2, 1));
        Set<Integer> treeSet = new TreeSet<>(List.of(3, 1, 2, 1));
        System.out.println("HashSet: " + hashSet);
        System.out.println("LinkedHashSet: " + linkedSet);
        System.out.println("TreeSet: " + treeSet);

        // Map key->value. Hash không thứ tự, Linked bảo toàn thứ tự, Tree sắp theo key.
        Map<String, Integer> hashMap = new HashMap<>();
        hashMap.put("B", 2);
        hashMap.put("A", 1);
        hashMap.put("C", 3);
        hashMap.put("A", 10); // key trùng thì thay value

        Map<String, Integer> linkedMap = new LinkedHashMap<>();
        hashMap.forEach(linkedMap::put);

        Map<String, Integer> treeMap = new TreeMap<>(hashMap);
        System.out.println("HashMap: " + hashMap);
        System.out.println("LinkedHashMap: " + linkedMap);
        System.out.println("TreeMap: " + treeMap);
        System.out.println("get(A): " + hashMap.get("A") + ", getOrDefault(D): " + hashMap.getOrDefault("D", 0));

        // ConcurrentHashMap an toàn luồng, không cho null key/value.
        Map<String, Integer> concurrent = new ConcurrentHashMap<>();
        concurrent.put("counter", 0);
        concurrent.compute("counter", (key, value) -> value == null ? 1 : value + 1);
        System.out.println("ConcurrentHashMap: " + concurrent);

        // Generics phát hiện sai kiểu lúc compile và tránh ép kiểu thủ công.
        List<Integer> numbers = new ArrayList<>(List.of(5, 2, 8, 1));
        Collections.sort(numbers);
        System.out.println("Generic sorted: " + numbers);

        // Ví dụ PECS: producer extends, consumer super.
        copy(new ArrayList<Integer>(), List.of(1, 2, 3));

        System.out.println("\nĐộ phức tạp trung bình:");
        System.out.println("ArrayList get/set O(1), add cuối O(1), insert/remove O(n)");
        System.out.println("LinkedList add/remove đầu/cuối O(1), get/index O(n)");
        System.out.println("HashSet/HashMap add/get/remove O(1), xấu nhất O(n)");
        System.out.println("LinkedHashSet/LinkedHashMap tương tự nhưng có thứ tự insert nạp");
        System.out.println("TreeSet/TreeMap add/get/remove O(log n); duyệt theo thứ tự tự nhiên");
    }

    // Dùng số (Integer) từ source; destination chỉ cần chứa Object hoặc kiểu cha của Integer.
    public static <T> void copy(List<? super T> destination, List<? extends T> source) {
        destination.addAll(source);
        System.out.println("PECS copy: " + destination);
    }
}
