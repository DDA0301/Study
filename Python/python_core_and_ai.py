"""
Tài liệu thực hành Python Core đến AI.
Chạy toàn bộ:
    python python_core_and_ai.py
Chương trình chỉ in kết quả; các thư viện AI bên ngoài được kiểm tra và bỏ qua
nếu chưa được cài đặt.
"""

from __future__ import annotations

import abc
import asyncio
import collections
import contextlib
import copy
import csv
import dataclasses
import datetime as dt
import decimal
import functools
import hashlib
import heapq
import inspect
import itertools
import json
import math
import multiprocessing as mp
import os
import pathlib
import pickle
import random
import re
import shutil
import socket
import sqlite3
import statistics
import string
import sys
import threading
import time
import typing as t
import urllib.request
from concurrent import futures

# Cố định UTF-8 để tiếng Việt hiển thị đúng trên Windows (PowerShell/cmd/terminal).
if hasattr(sys.stdout, "reconfigure"):
    sys.stdout.reconfigure(encoding="utf-8", errors="replace")
if hasattr(sys.stderr, "reconfigure"):
    sys.stderr.reconfigure(encoding="utf-8", errors="replace")


# ==============================================================================
# 1. MÔ HÌNH DỮ LIỆU VÀ BIẾN / BỘ NHỚ
# ==============================================================================

def section_data_model() -> None:
    print("\n=== 1. Mô hình dữ liệu, biến và bộ nhớ ===")

    # Python là dynamically typed; object có type riêng, biến là reference.
    x = 100
    y = x
    print("Reference cùng object:", x is y, id(x) == id(y))
    y = 200
    print("Gán y=200 không sửa x:", x, y)

    # Mutable: list/dict/set có thể thay đổi nội dung; immutable: int,str,tuple.
    original = [1, 2, 3]
    alias = original
    alias.append(4)
    print("Alias list:", original, "cùng object:", original is alias)

    shallow = copy.copy(original)
    deep = copy.deepcopy(original)
    shallow.append(5)
    print("Shallow copy:", shallow, "deep copy:", deep)

    text = "python"
    print("Immutable text:", text.upper(), text)

    # Small integer và interned string là implementation detail, không nên dựa vào.
    a = 1000
    b = 1000
    print("is dùng identity, == dùng equality:", a is b, a == b)

    # Giá trị mặc định và vòng đời object.
    print("None:", None, "bool:", bool(""), bool([]), bool([0]))
    print("type sizes/representations:", type(x).__name__, repr(x), sys.getsizeof(x))


# ==============================================================================
# 2. CẤU TRÚC DỮ LIỆU TÍCH HỢP
# ==============================================================================

def section_builtin_structures() -> None:
    print("\n=== 2. Cấu trúc dữ liệu tích hợp ===")

    # List: mutable, thứ tự, truy cập O(1), chèn/xóa giữa O(n).
    values = [3, 1, 4, 1, 5]
    values.append(9)
    values.insert(1, 2)
    print("list:", values, "slice:", values[1:4], "reverse:", values[::-1])

    # Tuple: immutable, có thể dùng làm key nếu chứa object hashable.
    pair = (10, 20)
    one, two = pair
    print("tuple unpack:", one, two, pair.count(10), pair.index(20))

    # Dict: key unique, thứ tự insert (Python 3.7+), lookup trung bình O(1).
    student = {"name": "An", "score": 9}
    student.update(score=10, age=20)
    print("dict:", student, "get:", student.get("missing", 0))
    print("keys/values/items:", list(student.keys()), list(student.values()), list(student.items()))

    # Set: không thứ tự, loại trùng, operation trung bình O(1).
    left = {1, 2, 3, 4}
    right = {3, 4, 5}
    print("set union/intersection/difference:", left | right, left & right, left - right)

    # String: immutable sequence, split/join/replace/strip.
    sentence = "  Python,Java,SQL  "
    parts = [p.strip() for p in sentence.split(",")]
    print("string:", sentence.strip(), parts, "-".join(parts))

    # Cấu trúc chuẩn bổ sung.
    deque = collections.deque([1, 2, 3], maxlen=5)
    deque.appendleft(0)
    deque.append(4)
    print("deque:", list(deque), "popleft:", deque.popleft())

    counter = collections.Counter("banana")
    print("Counter:", counter, counter.most_common(2))

    ordinal = collections.defaultdict(list)
    ordinal["A"].append(1)
    print("defaultdict:", dict(ordinal))

    point = collections.namedtuple("Point", "x y")
    p = point(3, 4)
    print("namedtuple:", p, p.x, p.y)

    print("heapq:", (lambda h: (heapq.heapify(h), heapq.heappush(h, 1), heapq.heappop(h), h)[-1])([5, 3, 7]))


# ==============================================================================
# 3. HÀM, SCOPE, CLOSURE, DECORATOR
# ==============================================================================

GLOBAL_VALUE = "global"


def add(a: int, b: int = 0, *args: int, c: int = 1, **kwargs: int) -> int:
    """Demo positional, default, *args, keyword-only và **kwargs."""
    return a + b + sum(args) + c + sum(kwargs.values())


def make_multiplier(factor: int):
    """Closure giữ biến factor trong enclosing scope."""
    def multiply(value: int) -> int:
        return value * factor
    return multiply


def log_calls(func):
    """Decorator in tên hàm, arguments và kết quả."""
    @functools.wraps(func)
    def wrapper(*args, **kwargs):
        print("Gọi:", func.__name__, args, kwargs)
        result = func(*args, **kwargs)
        print("Kết quả:", result)
        return result
    return wrapper


@log_calls
def square(value: int) -> int:
    return value * value


def section_functions() -> None:
    print("\n=== 3. Hàm, scope, closure và decorator ===")

    def local() -> str:
        global GLOBAL_VALUE
        return GLOBAL_VALUE

    print("Default và argument types:", add(1), add(1, 2, 3, 4, c=5, bonus=6))

    times3 = make_multiplier(3)
    print("Closure:", times3(7))
    print("Square:", square(5))

    # lambda phù hợp callback ngắn, không thay thế hàm phức tạp.
    pairs = [(1, "b"), (3, "a"), (2, "c")]
    print("sorted key=lambda:", sorted(pairs, key=lambda item: item[1]))

    # comprehensions: concise nhưng không lạm dụng nested quá sâu.
    evens = [n for n in range(10) if n % 2 == 0]
    squares = {n: n * n for n in range(5)}
    unique_lengths = {len(word) for word in ["a", "to", "bee", "cat"]}
    print("Comprehensions:", evens, squares, unique_lengths)

    print("global/local:", local(), add.__annotations__)


# ==============================================================================
# 4. ITERATOR, GENERATOR, CONTEXT MANAGER
# ==============================================================================

class CountUp:
    """Iterator dạng class: __iter__, __next__, StopIteration."""

    def __init__(self, stop: int) -> None:
        self.current = 0
        self.stop = stop

    def __iter__(self) -> CountUp:
        return self

    def __next__(self) -> int:
        if self.current >= self.stop:
            raise StopIteration
        value = self.current
        self.current += 1
        return value


def fibonacci(limit: int):
    """Generator sinh lazy sequence và giải phóng state sau khi kết thúc."""
    a, b = 0, 1
    for _ in range(limit):
        yield a
        a, b = b, a + b


@contextlib.contextmanager
def timer(label: str):
    """Context manager tự thực thi setup và cleanup, kể cả exception."""
    started = time.perf_counter()
    print("Bắt đầu:", label)
    try:
        yield
    finally:
        print("Kết thúc:", label, f"{time.perf_counter() - started:.6f}s")


def section_iterators() -> None:
    print("\n=== 4. Iterators, generators và context managers ===")

    print("Iterator class:", list(CountUp(5)))
    print("Generator fibonacci:", list(fibonacci(8)))

    print("itertools:", list(itertools.islice(itertools.count(10, 2), 5)))
    print("chain/zip:", list(itertools.chain([1, 2], [3, 4])), list(zip([1, 2], ["a", "b"])))

    with timer("đo công việc"):
        total = sum(range(100_000))
    print("Tổng:", total)

    with open("_python_temp.txt", "w", encoding="utf-8") as file:
        file.write("demo context manager")
    print("Nội dung file:", pathlib.Path("_python_temp.txt").read_text(encoding="utf-8"))
    pathlib.Path("_python_temp.txt").unlink()


# ==============================================================================
# 5. OOP ĐẶC THÙ PYTHON VÀ DUNDER METHODS
# ==============================================================================

class Representation:
    """Demo __repr__, __str__, __eq__, __hash__, __len__, __bool__."""

    def __init__(self, name: str, items: t.Iterable[int] = ()) -> None:
        self.name = name
        self.items = list(items)

    def __repr__(self) -> str:
        return f"Representation(name={self.name!r}, items={self.items!r})"

    def __str__(self) -> str:
        return f"{self.name}: {self.items}"

    def __eq__(self, other: object) -> bool:
        if not isinstance(other, Representation):
            return NotImplemented
        return self.name == other.name and self.items == other.items

    def __hash__(self) -> int:
        return hash((self.name, tuple(self.items)))

    def __len__(self) -> int:
        return len(self.items)

    def __bool__(self) -> bool:
        return bool(self.items)


class Vector:
    """Demo operator dunder và method chaining."""

    def __init__(self, x: float, y: float) -> None:
        self.x, self.y = x, y

    def __add__(self, other: Vector) -> Vector:
        return Vector(self.x + other.x, self.y + other.y)

    def __mul__(self, scalar: float) -> Vector:
        return Vector(self.x * scalar, self.y * scalar)

    def __getitem__(self, index: int) -> float:
        return (self.x, self.y)[index]

    def __call__(self) -> float:
        return math.hypot(self.x, self.y)

    def __repr__(self) -> str:
        return f"Vector({self.x}, {self.y})"


class Descriptor:
    """Descriptor đơn giản minh họa __get__ và __set__."""

    def __set_name__(self, owner: type, name: str) -> None:
        self.name = "_" + name

    def __get__(self, instance: object, owner: type):
        if instance is None:
            return self
        return getattr(instance, self.name, None)

    def __set__(self, instance: object, value: t.Any) -> None:
        if not isinstance(value, int):
            raise TypeError("Giá trị descriptor phải là int")
        setattr(instance, self.name, value)


class Employee:
    score = Descriptor()

    def __init__(self, name: str, score: int) -> None:
        self.name = name
        self.score = score


class Animal(metaclass=abc.ABCMeta):
    @abc.abstractmethod
    def speak(self) -> str:
        raise NotImplementedError


class Dog(Animal):
    def speak(self) -> str:
        return "Gâu"


@dataclasses.dataclass(frozen=True, slots=True)
class Product:
    name: str
    price: decimal.Decimal


class Singleton:
    """Demo __new__: luôn trả cùng một instance."""
    _instance = None

    def __new__(cls):
        if cls._instance is None:
            cls._instance = super().__new__(cls)
        return cls._instance


def section_oop_dunders() -> None:
    print("\n=== 5. OOP đặc thù Python và dunder methods ===")

    left = Representation("A", [1, 2])
    right = Representation("A", [1, 2])
    print("repr/str:", repr(left), str(left))
    print("eq/hash/bool/len:", left == right, hash(left) == hash(right), bool(left), len(left))

    v1 = Vector(3, 4)
    v2 = Vector(1, 2)
    print("Operator +, *, index, call:", v1 + v2, v1 * 2, v1[1], v1())

    emp = Employee("An", 9)
    print("Descriptor:", emp.score)
    try:
        emp.score = "cao"
    except TypeError as exc:
        print("Descriptor exception:", exc)

    print("ABC:", Dog().speak())
    print("Dataclass:", Product("Bàn phím", decimal.Decimal("299.99")))
    print("Singleton:", Singleton() is Singleton())


# ==============================================================================
# 6. EXCEPTION, TYPING, MODULES, CONCURRENCY
# ==============================================================================

class DomainError(Exception):
    """Custom exception cho quy tắc nghiệp vụ."""


def divide(a: float, b: float) -> float:
    if b == 0:
        raise DomainError("Không thể chia cho 0")
    return a / b


def typing_demo() -> None:
    number: int = 10
    names: list[str] = ["An", "Bình"]
    mapping: dict[str, int] = {"Java": 1, "Python": 2}
    optional: t.Optional[str] = None
    result: t.Union[int, str] = "ok"

    def first(items: t.Sequence[t.Any]) -> t.Any:
        return items[0] if items else None

    print("Typing:", number, names, mapping, optional, result, first(names))


def io_error_demo() -> None:
    try:
        divide(10, 0)
    except DomainError as exc:
        print("Custom exception:", exc)

    try:
        pathlib.Path("missing.txt").read_text(encoding="utf-8")
    except FileNotFoundError as exc:
        print("Exception:", type(exc).__name__, exc.filename)
    finally:
        print("Finally luôn chạy")


def cpu_task(n: int) -> int:
    return sum(i * i for i in range(n))


def thread_task(name: str, delay: float) -> str:
    time.sleep(delay)
    return f"{name}-{threading.current_thread().name}"


async def async_task(name: str, delay: float) -> str:
    await asyncio.sleep(delay)
    return name


def section_exception_typing_concurrency() -> None:
    print("\n=== 6. Exception, typing, modules và concurrency ===")

    io_error_demo()
    typing_demo()

    print("Module inspections:", sys.version.split()[0], os.name, pathlib.Path.cwd())

    # ThreadPool phù hợp I/O tương đối; GIL không làm nó đồng nhất CPU-intensive.
    with futures.ThreadPoolExecutor(max_workers=3) as executor:
        futures_list = [executor.submit(thread_task, str(i), 0.02) for i in range(4)]
        print("ThreadPool:", [f.result() for f in futures_list])

    # ProcessPool phù hợp CPU-bound nhưng demo cần chờ process hoàn thành.
    if mp.get_start_method(allow_none=True) is None:
        mp.set_start_method("spawn")
    with futures.ProcessPoolExecutor(max_workers=min(2, os.cpu_count() or 1)) as executor:
        print("ProcessPool:", list(executor.map(cpu_task, [1000, 2000])))

    async def run_async() -> None:
        results = await asyncio.gather(async_task("A", 0.02), async_task("B", 0.01))
        print("asyncio:", results)

    asyncio.run(run_async())


# ==============================================================================
# 7. CÁC THƯ VIỆN VÀ HÀM PHỔ BIẾN
# ==============================================================================

def section_common_libraries() -> None:
    print("\n=== 7. Các thư viện và hàm phổ biến ===")

    print("random:", random.randint(1, 10), random.choice(["A", "B", "C"]))
    print("math:", math.sqrt(81), math.pi, math.gcd(48, 18), math.factorial(5))
    print("statistics:", statistics.mean([2, 4, 6]), statistics.median([1, 2, 10]), statistics.stdev([1, 2, 3]))

    now = dt.datetime.now()
    print("datetime:", now.isoformat(), now.strftime("%d/%m/%Y %H:%M:%S"))
    print("timedelta:", now + dt.timedelta(days=7))

    print("regex:", re.findall(r"\d+", "Mã 123 và 456"), re.sub(r"\s+", "-", "a b  c"))

    print("hashlib:", hashlib.sha256("Python".encode()).hexdigest())
    print("pickle:", pickle.loads(pickle.dumps({"language": "Python"})))
    print("json:", json.dumps({"ok": True, "n": 3}, ensure_ascii=False), json.loads('{"x": 1}'))

    # CSV, tempfile và SQLite minh họa I/O.
    csv_text = "name,score\nAn,9\nBinh,8\n"
    rows = list(csv.DictReader(csv_text.splitlines()))
    print("csv:", rows)

    temp_directory = pathlib.Path("_python_demo")
    temp_directory.mkdir(exist_ok=True)
    temp_file = temp_directory / "data.json"
    temp_file.write_text('{"value": 42}', encoding="utf-8")
    print("pathlib:", temp_file.exists(), temp_file.read_text(encoding="utf-8"))

    connection = sqlite3.connect("_python_demo.db")
    try:
        connection.execute("CREATE TABLE IF NOT EXISTS users(id INTEGER PRIMARY KEY, name TEXT)")
        connection.execute("DELETE FROM users")
        connection.execute("INSERT INTO users(name) VALUES (?)", ("An",))
        print("sqlite:", connection.execute("SELECT id, name FROM users").fetchall())
    finally:
        connection.close()

    shutil.rmtree(temp_directory, ignore_errors=True)
    try:
        pathlib.Path("_python_demo.db").unlink(missing_ok=True)
    except PermissionError:
        print("SQLite db đang được Windows giữ; tệp sẽ tự khởi động sạch ở lần chạy sau")

    # Socket minh họa dùng API; không mở server ngoài.
    print("socket hostname:", socket.gethostname())


# ==============================================================================
# 8. THƯ VIỆN, HÀM, LỆNH CHO AI
# ==============================================================================


def optional_import(name: str):
    """Import thư viện AI có kiểm tra thay vì crash toàn chương trình."""
    try:
        return __import__(name)
    except ImportError:
        print(f"Thiếu thư viện '{name}'; cài bằng pip nếu cần demo tương ứng")
        return None


def section_ai_libraries() -> None:
    print("\n=== 8. Thư viện, hàm, lệnh cho AI ===")

    print("Dữ liệu và tính toán AI:")
    print("- numpy: mảng nhiều chiều, broadcasting, vectorization")
    print("- pandas: DataFrame, Series, lọc, nhóm, merge, xử lý thiếu")
    print("- scipy: tối ưu, tín hiệu, thống kê khoa học")

    numpy = optional_import("numpy")
    if numpy:
        array = numpy.array([[1, 2, 3], [4, 5, 6]])
        print("numpy shape/dtype/sum/mean:", array.shape, array.dtype, array.sum(), array.mean())
        print("numpy broadcasting:", array * 10)

    pandas = optional_import("pandas")
    if pandas:
        frame = pandas.DataFrame({"name": ["An", "Bình", "Chi"], "score": [8, 9, 7]})
        print("pandas head/filter/mean:")
        print(frame.head(2))
        print(frame.query("score >= 8"))
        print(frame["score"].mean())

    sk = optional_import("sklearn")
    if sk:
        print("sklearn:", "train_test_split, StandardScaler, LogisticRegression, RandomForestClassifier, Pipeline, cross_val_score")

    torch = optional_import("torch")
    if torch:
        tensor = torch.tensor([[1.0, 2.0], [3.0, 4.0]], requires_grad=True)
        loss = tensor.mean()
        loss.backward()
        print("torch tensor/gradient:", tensor.shape, tensor.grad)

    tensorflow = optional_import("tensorflow")
    if tensorflow:
        print("tensorflow:", "tf.Tensor, Keras Sequential, fit, evaluate, predict")

    matplotlib = optional_import("matplotlib")
    if matplotlib:
        print("matplotlib:", "plt.plot, plt.scatter, plt.hist, plt.subplot, plt.savefig")

    cv2 = optional_import("cv2")
    if cv2:
        print("opencv:", "cv2.imread, cv2.cvtColor, cv2.resize, cv2.VideoCapture, cv2.imwrite")

    transformers = optional_import("transformers")
    if transformers:
        print("transformers:", "AutoTokenizer, AutoModel, pipeline")

    print("\nMô hình ngôn ngữ và vector:")
    print("- openai: client.chat.completions.create()")
    print("- tiktoken: encode(), decode(), calculate token")
    print("- sentence-transformers: SentenceTransformer().encode()")

    print("\nMLOps và AI data:")
    print("- mlflow: log_param(), log_metric(), log_artifact(), start_run()")
    print("- wandb: wandb.init(), wandb.log(), wandb.finish()")
    print("- datasets: load_dataset(), map(), train_test_split")
    print("- huggingface_hub: login(), snapshot_download(), HfApi")

    print("\nPipeline AI mẫu:")
    print("Data -> clean -> split -> scale -> train -> evaluate -> tune -> export -> serve")

    print("\nLệnh pip thường dùng:")
    print("pip install numpy pandas matplotlib scikit-learn")
    print("pip install torch --index-url https://download.pytorch.org/whl/cu128")
    print("pip install transformers datasets sentence-transformers")
    print("pip install jupyter notebook ipykernel")
    print("pip freeze > requirements.txt")
    print("pip install -r requirements.txt")


# ==============================================================================
# CHẠY TẤT CẢ DEMO
# ==============================================================================


def main() -> None:
    section_data_model()
    section_builtin_structures()
    section_functions()
    section_iterators()
    section_oop_dunders()
    section_exception_typing_concurrency()
    section_common_libraries()
    section_ai_libraries()


if __name__ == "__main__":
    main()
