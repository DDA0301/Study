# C# Core Practice

## Yêu cầu

Cài .NET SDK 10 từ https://dotnet.microsoft.com/download/dotnet/10.0

Sau đó chạy:

```powershell
dotnet run --project CSharpCore.csproj
```

## Chủ đề trong project

- Kiểu dữ liệu, boxing/unboxing, nullable và tuples
- enum, struct, record và const
- OOP: encapsulation, inheritance, polymorphism và abstraction
- Interface, virtual/override/sealed, overload
- Generics, delegates, lambda, Func/Action và expression
- Collections, ConcurrentDictionary và LINQ
- Exception, IDisposable và `using`
- Task, async/await, cancellation và Parallel LINQ
- JSON serialization và reflection

Nếu máy chưa có SDK 10, có thể đổi `TargetFramework` trong `.csproj` sang SDK đã cài (ví dụ `net8.0` hoặc `net9.0`) và giữ LangVersion phù hợp.
