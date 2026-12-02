/* C Core: compile bằng gcc c_core.c -std=c11 -Wall -Wextra -pedantic -o c_core */
#include <stdio.h>
#include <stdlib.h>
#include <string.h>
#include <stdbool.h>
#include <stdint.h>
#include <stddef.h>
#include <ctype.h>
#include <math.h>
#include <assert.h>
#include <limits.h>
#include <float.h>
#include <time.h>

#define PI 3.141592653589793
#define STRINGIFY_IMPL(x) #x
#define STRINGIFY(x) STRINGIFY_IMPL(x)
#define MAX(a, b) ((a) > (b) ? (a) : (b))

/* C không có class; struct là nhóm dữ liệu, function nhận con trỏ để mô phỏng object. */
typedef struct {
    char name[32];
    int age;
    double score;
} Student;

typedef union {
    int integer;
    float floating;
    unsigned char bytes[4];
} NumberUnion;

typedef enum {
    STATUS_OK = 0,
    STATUS_WARNING = 1,
    STATUS_ERROR = 99
} Status;

void print_student(const Student *student) {
    if (student == NULL) {
        printf("Student NULL\n");
        return;
    }
    printf("Student{name=%s, age=%d, score=%.2f}\n", student->name, student->age, student->score);
}

void swap_int(int *a, int *b) {
    assert(a != NULL && b != NULL);
    int temporary = *a;
    *a = *b;
    *b = temporary;
}

void print_array(const int *array, size_t length) {
    for (size_t i = 0; i < length; i++) printf("%d%s", array[i], i + 1 == length ? "\n" : ", ");
}

int linear_search(const int *array, size_t length, int target) {
    for (size_t i = 0; i < length; i++) if (array[i] == target) return (int)i;
    return -1;
}

void bubble_sort(int *array, size_t length) {
    for (size_t i = 0; i + 1 < length; i++) {
        bool swapped = false;
        for (size_t j = 0; j + 1 < length - i; j++) {
            if (array[j] > array[j + 1]) {
                swap_int(&array[j], &array[j + 1]);
                swapped = true;
            }
        }
        if (!swapped) break;
    }
}

int main(void) {
    puts("=== Kiểu dữ liệu và hằng ===");
    char c = 'A';
    short s = 300;
    int i = 2000000;
    long l = 4000000000L;
    long long ll = 9000000000000LL;
    float f = 3.14f;
    double d = 3.1415926535;
    long double ld = 1.234567890L;
    bool ok = true;

    printf("char=%c short=%d int=%d long=%ld ll=%lld\n", c, s, i, l, ll);
    printf("float=%.2f double=%.10f long-double=%.10Lf bool=%d\n", f, d, ld, ok);
    printf("sizeof: char=%zu int=%zu pointer=%zu double=%zu\n", sizeof(char), sizeof(int), sizeof(void *), sizeof(double));
    printf("limits: INT_MAX=%d CHAR_BIT=%d FLT_DIG=%d DBL_MAX=%.1e\n", INT_MAX, CHAR_BIT, FLT_DIG, DBL_MAX);
    printf("macro PI=%g max=%d stringify=%s\n", PI, MAX(10, 20), STRINGIFY(HELLO));

    puts("\n=== Con trỏ, địa chỉ, mảng và chuỗi ===");
    int value = 42;
    int *p = &value;
    int **pp = &p;
    printf("value=%d address=%p pointer=%d double-pointer=%d\n", value, (void *)&value, *p, **pp);

    int numbers[] = {5, 2, 9, 1, 7};
    size_t numbers_length = sizeof(numbers) / sizeof(numbers[0]);
    print_array(numbers, numbers_length);
    printf("linear_search 9: %d\n", linear_search(numbers, numbers_length, 9));

    char text[64] = "Lap trinh C";
    strcat(text, " nang cao");
    printf("strlen=%zu strcmp=%d strstr=%s\n", strlen(text), strcmp("A", "B"), strstr(text, "C"));
    for (char *q = text; *q != '\0'; q++) *q = (char)toupper((unsigned char)*q);
    printf("uppercase: %s\n", text);

    puts("\n=== Struct, union, enum và size/alignment ===");
    Student student = {"An", 20, 9.25};
    print_student(&student);
    Student *student_copy = malloc(sizeof *student_copy);
    if (student_copy == NULL) {
        fprintf(stderr, "Không thể cấp phát Student\n");
        return EXIT_FAILURE;
    }
    *student_copy = student;
    print_student(student_copy);
    free(student_copy);

    printf("Student size=%zu offset score=%zu\n", sizeof(Student), offsetof(Student, score));
    NumberUnion number_union = {.floating = 1.5f};
    printf("union float=%f bytes=%02X %02X %02X %02X\n", number_union.floating,
           number_union.bytes[0], number_union.bytes[1], number_union.bytes[2], number_union.bytes[3]);

    Status status = STATUS_OK;
    printf("enum status=%d\n", status);

    puts("\n=== Heap allocation và kiểm tra lỗi ===");
    int *dynamic = calloc(5, sizeof *dynamic);
    if (dynamic == NULL) {
        perror("calloc");
        return EXIT_FAILURE;
    }
    for (size_t i = 0; i < 5; i++) dynamic[i] = (int)(i + 1);
    print_array(dynamic, 5);

    int *resized = realloc(dynamic, 8 * sizeof *dynamic);
    if (resized == NULL) {
        free(dynamic);
        perror("realloc");
        return EXIT_FAILURE;
    }
    dynamic = resized;
    for (size_t i = 5; i < 8; i++) dynamic[i] = (int)(i + 1);
    print_array(dynamic, 8);
    free(dynamic);

    puts("\n=== Sắp xếp và toán học ===");
    int unsorted[] = {9, 1, 5, 3, 7};
    bubble_sort(unsorted, sizeof(unsorted) / sizeof(unsorted[0]));
    print_array(unsorted, sizeof(unsorted) / sizeof(unsorted[0]));
    printf("sqrt(81)=%.1f pow(2,10)=%.0f abs(-5)=%d\n", sqrt(81), pow(2, 10), abs(-5));

    puts("\n=== Time, random và file I/O ===");
    srand((unsigned)time(NULL));
    printf("random 0..99=%d\n", rand() % 100);

    FILE *file = fopen("c_demo.txt", "w");
    if (file != NULL) {
        fprintf(file, "C file demo\n%.2f\n", PI);
        fclose(file);
    }

    file = fopen("c_demo.txt", "r");
    if (file != NULL) {
        char line[128];
        while (fgets(line, sizeof line, file) != NULL) printf("Đọc file: %s", line);
        if (fclose(file) != 0) perror("fclose");
    }
    remove("c_demo.txt");

    puts("\nHoàn thành c_core.c");
    return EXIT_SUCCESS;
}
