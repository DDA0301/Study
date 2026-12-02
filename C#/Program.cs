// C# Core: dotnet run --project CSharpCore.csproj
using System.Collections;
using System.Collections.Concurrent;
using System.Linq.Expressions;
using System.Reflection;
using System.Text;
using System.Text.Json;

namespace CSharpCore;

// ==================== Kiểu dữ liệu cơ bản ====================
public static class DataTypes
{
    public static void Demo()
    {
        Console.WriteLine("\n=== Kiểu dữ liệu, boxing và nullable ===");

        sbyte sbyteValue = -10;
        byte byteValue = 255;
        short shortValue = 32000;
        ushort ushortValue = 65000;
        int intValue = 1_000_000;
        uint uintValue = 2_000_000U;
        long longValue = 9_000_000_000L;
        ulong ulongValue = 18_000_000_000UL;
        float floatValue = 3.14f;
        double doubleValue = 3.1415926535;
        decimal decimalValue = 19.99m;
        char charValue = 'A';
        bool boolValue = true;
        string stringValue = "Xin chào C#";

        Console.WriteLine($"{sbyteValue} {byteValue} {shortValue} {ushortValue} {intValue} {uintValue}");
        Console.WriteLine($"{longValue} {ulongValue} {floatValue:F2} {doubleValue:F10} {decimalValue:F2}");
        Console.WriteLine($"{charValue} {boolValue} {stringValue}");

        // string là immutable; interpolation và StringBuilder.
        string original = "C#";
        string changed = original + " Core";
        var builder = new StringBuilder();
        builder.Append("A").Append('-').Append("B");
        Console.WriteLine($"String: {original}/{changed}; Builder: {builder}");

        // Boxing: value type được chuyển thành object.
        object boxed = intValue;
        int unboxed = (int)boxed;
        Console.WriteLine($"Boxing: {boxed.GetType().Name}, unbox={unboxed}");

        int? nullable = null;
        Console.WriteLine($"Nullable: {nullable?.ToString() ?? "rỗng"}, has={nullable.HasValue}, or={nullable ?? 0}");

        var tuple = (Name: "An", Age: 20);
        Console.WriteLine($"Tuples: {tuple.Name}, {tuple.Age}");

        dynamic dynamicValue = 10;
        dynamicValue += 5;
        Console.WriteLine($"Dynamic: {dynamicValue}");
    }
}

// ==================== Hằng, enum, struct, record ====================
public enum Status
{
    Ok = 0,
    Warning = 1,
    Error = 99
}

public readonly struct Point2D
{
    public double X { get; }
    public double Y { get; }

    public Point2D(double x, double y)
    {
        X = x;
        Y = y;
    }

    public double DistanceTo(Point2D other) =>
        Math.Sqrt(Math.Pow(X - other.X, 2) + Math.Pow(Y - other.Y, 2));
}

public record PersonRecord(string Name, int Age);

public static class TypesDemo
{
    public static void Demo()
    {
        Console.WriteLine("\n=== enum, struct, record và const ===");
        const double Pi = Math.PI;
        Console.WriteLine($"const={Pi:F6}, enum={Status.Warning}({(int)Status.Warning})");

        var p1 = new Point2D(0, 0);
        var p2 = new Point2D(3, 4);
        Console.WriteLine($"struct distance={p1.DistanceTo(p2):F2}");

        var person1 = new PersonRecord("An", 20);
        var person2 = person1 with { Age = 21 };
        Console.WriteLine($"record: {person1}; copy: {person2}; equals={person1 == person2}");
    }
}

// ==================== OOP: đóng gói, kế thừa, đa hình, trừu tượng ====================
public abstract class Person
{
    private string name;

    protected Person(string name)
    {
        if (string.IsNullOrWhiteSpace(name)) throw new ArgumentException("Tên không hợp lệ");
        this.name = name;
    }

    public string Name
    {
        get => name;
        protected set => name = value;
    }

    public abstract string Introduce();

    public virtual string Work() => "Đang làm việc";
}

public class Student : Person
{
    public Student(string name, int age, string studentId) : base(name)
    {
        if (age < 0) throw new ArgumentOutOfRangeException(nameof(age));
        Age = age;
        StudentId = studentId;
    }

    public int Age { get; }
    public string StudentId { get; }

    public override string Introduce() => $"Xin chào, tôi là {Name}, {Age} tuổi";
    public override sealed string Work() => $"Sinh viên {StudentId} đang học";
}

public interface IPayable
{
    decimal Amount { get; }
    string Pay();
}

public class Invoice : IPayable
{
    public Invoice(decimal amount) => Amount = amount;
    public decimal Amount { get; }
    public string Pay() => $"Thanh toán hóa đơn: {Amount:C}";
}

public static class OopDemo
{
    public static void Demo()
    {
        Console.WriteLine("\n=== OOP và polymorphism ===");
        Person person = new Student("An", 20, "SV001");
        Console.WriteLine(person.Introduce());
        Console.WriteLine(person.Work());

        IPayable payable = new Invoice(125_000m);
        Console.WriteLine(payable.Pay());

        // Overload minh họa; override minh họa polymorphism.
        Console.WriteLine($"Add overload: {MathDemo.Add(2, 3)}, {MathDemo.Add(2.5, 3.5)}");
    }
}

public static class MathDemo
{
    public static int Add(int a, int b) => a + b;
    public static double Add(double a, double b) => a + b;
}

// ==================== Generics ====================
public class Box<T>
{
    public Box(T value) => Value = value;
    public T Value { get; }
}

public static class GenericsDemo
{
    public static T Echo<T>(T value) => value;

    public static void Demo()
    {
        Console.WriteLine("\n=== Generics và constraints ===");
        Console.WriteLine($"Generic box: {new Box<string>("C#").Value}");
        Console.WriteLine($"Echo: {Echo(42)}");
        PrintAll(new[] { 1, 2, 3 });
    }

    public static void PrintAll<T>(IEnumerable<T> values)
    {
        foreach (var value in values) Console.Write(value + " ");
        Console.WriteLine();
    }
}

// ==================== Collections và LINQ ====================
public static class CollectionsDemo
{
    public static void Demo()
    {
        Console.WriteLine("\n=== Collections và LINQ ===");

        List<int> list = [5, 2, 8, 1, 5];
        list.Add(10);
        list.Sort();
        Console.WriteLine($"List: {string.Join(", ", list)}");

        HashSet<int> hashSet = [3, 1, 2, 1];
        SortedSet<int> sortedSet = [3, 1, 2, 1];
        Console.WriteLine($"HashSet: {string.Join(", ", hashSet)}");
        Console.WriteLine($"SortedSet: {string.Join(", ", sortedSet)}");

        Dictionary<string, int> dictionary = new()
        {
            ["A"] = 1,
            ["B"] = 2
        };
        dictionary["C"] = 3;
        Console.WriteLine($"Dictionary C={dictionary.GetValueOrDefault("C")}");

        var linkedMap = new SortedDictionary<string, int>(dictionary);
        var concurrent = new ConcurrentDictionary<string, int>();
        concurrent["counter"] = 1;
        concurrent.AddOrUpdate("counter", 1, (_, value) => value + 1);
        Console.WriteLine($"Sorted/Concurrent: {linkedMap.Count}/{concurrent["counter"]}");

        var numbers = new[] { 1, 2, 3, 4, 5, 6 };
        var evenSquares = numbers
            .Where(n => n % 2 == 0)
            .Select(n => n * n)
            .ToArray();

        Console.WriteLine($"LINQ even squares: {string.Join(", ", evenSquares)}");
        Console.WriteLine($"Aggregate/Sum/Average: {numbers.Aggregate(0, (sum, n) => sum + n)}/{numbers.Sum()}/{numbers.Average():F2}");

        var grouped = numbers.GroupBy(n => n % 2 == 0 ? "Even" : "Odd")
                             .ToDictionary(g => g.Key, g => g.Count());
        Console.WriteLine("LINQ grouping: " + string.Join(", ", grouped.Select(pair => $"{pair.Key}={pair.Value}")));

        var nonGeneric = new ArrayList { 1, "text", 3 };
        Console.WriteLine("Non-generic ArrayList: " + string.Join(", ", nonGeneric.Cast<object>()));

        var queue = new Queue<int>([1, 2, 3]);
        queue.Enqueue(4);
        Console.WriteLine($"Queue dequeue={queue.Dequeue()}, stack sample...");

        var stack = new Stack<string>(["bottom", "top"]);
        Console.WriteLine($"Stack peek={stack.Peek()}, pop={stack.Pop()}");
    }
}

// ==================== Lambda, delegates, LINQ expression ====================
public delegate int Calculator(int a, int b);

public static class FunctionalDemo
{
    public static void Demo()
    {
        Console.WriteLine("\n=== Delegate, lambda, Func/Action và expression ===");

        Calculator add = (a, b) => a + b;
        Func<int, int, int> multiply = (a, b) => a * b;
        Action<string> print = text => Console.WriteLine("Action: " + text);

        print($"add={add(3, 4)}, multiply={multiply(3, 4)}");

        Expression<Func<int, bool>> expression = n => n > 10;
        Console.WriteLine($"Expression: {expression}, compiled={expression.Compile()(11)}");
    }
}

// ==================== Exception và resource management ====================
public class DomainException : Exception
{
    public DomainException(string message) : base(message) { }
}

public sealed class TemporaryFile : IDisposable
{
    private readonly string path;

    public TemporaryFile()
    {
        path = Path.GetTempFileName();
    }

    public string Path => path;

    public void Dispose()
    {
        if (File.Exists(path)) File.Delete(path);
    }
}

public static class ExceptionsDemo
{
    public static void Demo()
    {
        Console.WriteLine("\n=== Exception và IDisposable ===");

        try
        {
            Divide(10, 0);
        }
        catch (DivideByZeroException error)
        {
            Console.WriteLine("DivideByZero: " + error.Message);
        }
        catch (DomainException error)
        {
            Console.WriteLine("Domain: " + error.Message);
        }
        finally
        {
            Console.WriteLine("Finally luôn chạy");
        }

        using (var temp = new TemporaryFile())
        {
            File.WriteAllText(temp.Path, "C# file demo", Encoding.UTF8);
            Console.WriteLine("File: " + File.ReadAllText(temp.Path));
        }

        Console.WriteLine("Temporary file exists after dispose: " + File.Exists(Path.GetTempFileName()));
    }

    private static int Divide(int a, int b)
    {
        if (b == 0) throw new DivideByZeroException("Không thể chia cho 0");
        return a / b;
    }
}

// ==================== Async và concurrent ====================
public static class AsyncDemo
{
    public static async Task DemoAsync()
    {
        Console.WriteLine("\n=== Async, Task, cancellation và lock ===");

        using var source = new CancellationTokenSource(TimeSpan.FromSeconds(2));

        Task<string> taskA = DownloadFakeAsync("A", 50, source.Token);
        Task<string> taskB = DownloadFakeAsync("B", 20, source.Token);
        string[] results = await Task.WhenAll(taskA, taskB);
        Console.WriteLine("Task.WhenAll: " + string.Join(", ", results));

        var counter = 0;
        var gate = new object();
        var tasks = Enumerable.Range(0, 100).Select(_ => Task.Run(() =>
        {
            lock (gate) counter++;
        }));
        await Task.WhenAll(tasks);
        Console.WriteLine("Lock counter=" + counter);

        var parallel = await Task.Run(() =>
        {
            var numbers = Enumerable.Range(1, 100).ToArray();
            return numbers.AsParallel().Where(n => n % 2 == 0).Sum();
        });
        Console.WriteLine("Parallel LINQ sum=" + parallel);
    }

    private static async Task<string> DownloadFakeAsync(string name, int milliseconds, CancellationToken token)
    {
        await Task.Delay(milliseconds, token);
        return name;
    }
}

// ==================== Reflection và serialization ====================
public static class ReflectionJsonDemo
{
    public static void Demo()
    {
        Console.WriteLine("\n=== Reflection và JSON ===");

        var type = typeof(PersonRecord);
        Console.WriteLine($"Type={type.FullName}, public constructors={type.GetConstructors().Length}");
        foreach (var property in type.GetProperties())
            Console.WriteLine($"Property: {property.Name}, {property.PropertyType.Name}");

        var record = new PersonRecord("Bình", 22);
        string json = JsonSerializer.Serialize(record);
        PersonRecord? decoded = JsonSerializer.Deserialize<PersonRecord>(json);
        Console.WriteLine($"JSON: {json}; decoded={decoded}");

        Console.WriteLine("Assembly: " + Assembly.GetExecutingAssembly().GetName().Name);
    }
}

public class Program
{
    public static async Task Main(string[] args)
    {
        Console.OutputEncoding = Encoding.UTF8;

        Console.WriteLine("C# Core Practice");
        Console.WriteLine("Runtime=" + Environment.Version + ", OS=" + Environment.OSVersion);

        DataTypes.Demo();
        TypesDemo.Demo();
        OopDemo.Demo();
        GenericsDemo.Demo();
        CollectionsDemo.Demo();
        FunctionalDemo.Demo();
        ExceptionsDemo.Demo();
        await AsyncDemo.DemoAsync();
        ReflectionJsonDemo.Demo();

        Console.WriteLine("\nArgument list: " + string.Join(", ", args));
    }
}
