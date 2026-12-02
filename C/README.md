# C Core Practice

## Build với GCC/Clang

```sh
gcc c_core.c -std=c11 -Wall -Wextra -pedantic -o c_core
./c_core
```

Trên Windows bằng GCC/MinGW có thể chạy `c_core.exe`.

## Chủ đề trong file

- Kiểu dữ liệu nguyên thủy, hằng, macro, enum, union và struct
- Con trỏ, pointer-to-pointer, mảng, chuỗi và hàm
- Heap: malloc/calloc/realloc/free
- const, void pointer, size_t, offsetof và alignment
- struct packing concept, file I/O, errno/perror và random/time
- Tìm kiếm tuyến tính, bubble sort và ví dụ allocator an toàn
