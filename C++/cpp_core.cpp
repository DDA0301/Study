// C++ Core: g++ cpp_core.cpp -std=c++20 -Wall -Wextra -pedantic -pthread -o cpp_core
#include <algorithm>
#include <array>
#include <atomic>
#include <concepts>
#include <deque>
#include <filesystem>
#include <fstream>
#include <functional>
#include <iostream>
#include <list>
#include <map>
#include <memory>
#include <mutex>
#include <numeric>
#include <optional>
#include <queue>
#include <ranges>
#include <set>
#include <span>
#include <sstream>
#include <stack>
#include <string>
#include <string_view>
#include <thread>
#include <tuple>
#include <unordered_map>
#include <unordered_set>
#include <utility>
#include <variant>
#include <vector>
#include <future>

using namespace std;

// ==================== Kiểu dữ liệu, auto, const, constexpr ====================
constexpr int add_constexpr(int a, int b) noexcept { return a + b; }

template<typename T>
concept Numeric = is_arithmetic_v<T>;

template<Numeric T>
T add(T a, T b) noexcept { return a + b; }

void data_types_and_templates() {
    cout << "\n=== Kiểu dữ liệu và templates ===\n";
    bool boolean = true;
    char c = 'A';
    wchar_t wc = L'文';
    int i = 42;
    unsigned ui = 100U;
    long long ll = 9'000'000'000LL;
    float f = 3.14f;
    double d = 3.141592;
    auto text = string{"Xin chào C++"};

    cout << boolalpha << boolean << " " << c << " " << ll << " " << f << " " << d << "\n";
    cout << "wstring wchar size=" << sizeof(wc) << " text=" << text << " size=" << text.size() << "\n";
    cout << "constexpr=" << add_constexpr(2, 3) << " template=" << add(2.5, 1.5) << "\n";

    array<int, 5> fixed{1, 2, 3, 4, 5};
    cout << "std::array: ";
    for (int value : fixed) cout << value << ' ';
    cout << '\n';

    vector<int> dynamic{3, 1, 4, 1, 5};
    dynamic.push_back(9);
    cout << "vector size/capacity=" << dynamic.size() << '/' << dynamic.capacity() << "\n";

    span<const int> view{dynamic};
    cout << "span front/back=" << view.front() << '/' << view.back() << "\n";
}

// ==================== OOP, kế thừa, virtual, polymorphism ====================
class Shape {
protected:
    string color;
public:
    explicit Shape(string color) : color{move(color)} {}
    virtual ~Shape() = default;

    virtual double area() const = 0;
    virtual double perimeter() const = 0;

    const string& getColor() const noexcept { return color; }
};

class Circle final : public Shape {
    double radius;
public:
    Circle(double radius, string color) : Shape{move(color)}, radius{radius} {
        if (radius <= 0) throw invalid_argument{"Bán kính phải dương"};
    }

    double area() const override { return 3.141592653589793 * radius * radius; }
    double perimeter() const override { return 2 * 3.141592653589793 * radius; }
};

class Rectangle final : public Shape {
    double width, height;
public:
    Rectangle(double width, double height, string color)
        : Shape{move(color)}, width{width}, height{height} {
        if (width <= 0 || height <= 0) throw invalid_argument{"Kích thước phải dương"};
    }

    double area() const override { return width * height; }
    double perimeter() const override { return 2 * (width + height); }
};

// Copy/move rule: resource wrapper minh họa Rule of Five.
class Buffer {
    unique_ptr<int[]> data;
    size_t length;
public:
    explicit Buffer(size_t length) : data{make_unique<int[]>(length)}, length{length} {}

    Buffer(const Buffer& other) : data{make_unique<int[]>(other.length)}, length{other.length} {
        copy(other.data.get(), other.data.get() + length, data.get());
    }

    Buffer(Buffer&&) noexcept = default;
    Buffer& operator=(const Buffer& other) {
        if (this != &other) {
            Buffer temp{other};
            swap(temp);
        }
        return *this;
    }
    Buffer& operator=(Buffer&&) noexcept = default;
    ~Buffer() = default;

    void swap(Buffer& other) noexcept {
        data.swap(other.data);
        std::swap(length, other.length);
    }

    size_t size() const noexcept { return length; }
};

void oop_demo() {
    cout << "\n=== OOP, đa hình, virtual và RAII ===\n";
    vector<unique_ptr<Shape>> shapes;
    shapes.push_back(make_unique<Circle>(3.0, "Đỏ"));
    shapes.push_back(make_unique<Rectangle>(4.0, 5.0, "Xanh"));

    for (const auto& shape : shapes)
        cout << shape->getColor() << ": area=" << shape->area() << ", perimeter=" << shape->perimeter() << "\n";

    Buffer buffer1{10};
    Buffer buffer2 = buffer1;
    Buffer buffer3 = move(buffer2);
    cout << "Rule of Five buffer sizes=" << buffer1.size() << '/' << buffer2.size() << '/' << buffer3.size() << "\n";
}

// ==================== STL containers ====================
void stl_demo() {
    cout << "\n=== STL containers, algorithms và ranges ===\n";

    list<string> linked = {"C++", "STL", "Lambda"};
    linked.push_front("OOP");
    linked.push_back("RAII");

    deque<int> queue{2, 3};
    queue.push_front(1);
    queue.push_back(4);

    set<int> ordered_set{3, 1, 2, 1};
    unordered_set<int> hash_set{3, 1, 2, 1};

    map<string, int> ordered_map{{"B", 2}, {"A", 1}};
    unordered_map<string, int> hash_map{{"B", 2}, {"A", 1}};

    cout << "list:";
    for (const auto& item : linked) cout << ' ' << item;
    cout << "\ndeque:";
    for (int item : queue) cout << ' ' << item;
    cout << "\nset:";
    for (int item : ordered_set) cout << ' ' << item;

    cout << "\nmap A=" << ordered_map["A"] << " hash B=" << hash_map["B"] << "\n";

    vector<int> values{5, 2, 9, 1, 5};
    sort(values.begin(), values.end());
    cout << "sorted:";
    for (int value : values) cout << ' ' << value;
    cout << "\ncount 5=" << count(values.begin(), values.end(), 5) << "\n";

    auto even_view = values | views::filter([](int n) { return n % 2 == 0; })
                            | views::transform([](int n) { return n * 10; });
    cout << "ranges even*10:";
    for (int value : even_view) cout << ' ' << value;
    cout << '\n';
}

// ==================== Lambda, optional, variant, tuple ====================
void modern_types_demo() {
    cout << "\n=== Lambda, optional, variant, tuple ===\n";

    auto multiply = [](int a, int b) constexpr { return a * b; };
    cout << "lambda=" << multiply(6, 7) << "\n";

    optional<string> maybeName{"An"};
    cout << "optional=" << maybeName.value_or("Không có") << "\n";

    variant<int, string, double> data = 42;
    cout << "variant=" << get<int>(data) << " index=" << data.index() << "\n";
    data = string{"hello"};
    cout << "variant visit=";
    visit([](const auto& value) { cout << value; }, data);
    cout << '\n';

    tuple<string, int, double> record{"SV001", 20, 9.5};
    auto [id, age, score] = record;
    cout << "tuple=" << id << '/' << age << '/' << score << '\n';

    stringstream stream;
    stream << "value=" << 123;
    cout << "stringstream=" << stream.str() << '\n';
}

// ==================== Exception and smart pointers ====================
void exception_demo() {
    cout << "\n=== Exception và smart pointer ===\n";

    try {
        throw runtime_error{"Lỗi runtime mẫu"};
    } catch (const invalid_argument& error) {
        cerr << "Invalid: " << error.what() << '\n';
    } catch (const runtime_error& error) {
        cerr << "Runtime: " << error.what() << '\n';
    } catch (...) {
        cerr << "Lỗi không xác định\n";
    }

    unique_ptr<int> unique = make_unique<int>(10);
    shared_ptr<int> shared = make_shared<int>(20);
    weak_ptr<int> weak = shared;
    cout << "unique=" << *unique << " shared=" << *shared
         << " weak expired=" << weak.expired() << "\n";

    try {
        throw logic_error{"Lỗi logic mẫu"};
    } catch (const exception& error) {
        cout << "exception: " << error.what() << '\n';
    }
}

// ==================== Filesystem và file I/O ====================
void filesystem_demo() {
    cout << "\n=== Filesystem và I/O ===\n";

    filesystem::path path{"cpp_demo.txt"};
    ofstream output{path, ios::out | ios::trunc};
    if (!output) throw runtime_error{"Không mở được file ghi"};
    output << "Dòng 1\nDòng 2\n";
    output.close();

    ifstream input{path};
    string line;
    while (getline(input, line)) cout << "Read: " << line << '\n';

    cout << "path=" << path << " exists=" << filesystem::exists(path)
         << " extension=" << path.extension() << "\n";
    filesystem::remove(path);
}

// ==================== Concurrency ====================
void concurrency_demo() {
    cout << "\n=== Thread, mutex, atomic và future ===\n";

    atomic<int> atomicCounter{0};
    vector<thread> threads;
    for (int i = 0; i < 4; i++) {
        threads.emplace_back([&atomicCounter] {
            for (int j = 0; j < 1000; j++) ++atomicCounter;
        });
    }
    for (thread& thread : threads) thread.join();
    cout << "atomic counter=" << atomicCounter.load() << '\n';

    mutex mutexValue;
    int protectedValue = 0;
    vector<thread> protectedThreads;
    for (int i = 0; i < 4; i++) {
        protectedThreads.emplace_back([&] {
            lock_guard<mutex> lock{mutexValue};
            ++protectedValue;
        });
    }
    for (thread& thread : protectedThreads) thread.join();
    cout << "mutex counter=" << protectedValue << '\n';

    future<int> result = async(launch::async, [] {
        return accumulate(vector<int>{1, 2, 3, 4, 5}.begin(), vector<int>{1, 2, 3, 4, 5}.end(), 0);
    });
    cout << "future sum=" << result.get() << '\n';
}

int main() {
    try {
        data_types_and_templates();
        oop_demo();
        stl_demo();
        modern_types_demo();
        exception_demo();
        filesystem_demo();
        concurrency_demo();
    } catch (const exception& error) {
        cerr << "Fatal: " << error.what() << '\n';
        return 1;
    }
    cout << "\nHoàn thành cpp_core.cpp\n";
    return 0;
}
