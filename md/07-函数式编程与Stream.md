# 函数式编程与 Stream

> **Android 开发重要度：⭐⭐⭐⭐**
> Lambda 表达式让 Android 代码更简洁（特别是事件监听和回调）。Stream API 在数据处理和集合操作中非常实用，但需要注意 Android 最低 API 版本要求。

---

## 一、Lambda 表达式

### 1.1 什么是 Lambda

Lambda 是**匿名函数**的简写。当接口只有一个抽象方法（函数式接口）时，可以用 Lambda 替代匿名内部类。

```java
// 匿名内部类写法
button.setOnClickListener(new View.OnClickListener() {
    @Override
    public void onClick(View v) {
        doSomething();
    }
});

// Lambda 写法
button.setOnClickListener(v -> doSomething());
```

### 1.2 Lambda 语法

```java
// 无参数
Runnable r = () -> System.out.println("Hello");

// 单参数（可省略括号）
Consumer<String> c = s -> System.out.println(s);

// 多参数
Comparator<String> comp = (a, b) -> a.compareTo(b);

// 多行代码
Comparator<String> comp2 = (a, b) -> {
    int result = a.length() - b.length();
    return result;
};
```

### 1.3 方法引用

方法引用是 Lambda 的进一步简化，当 Lambda 体只是调用一个已有方法时可用。

```java
// Lambda
list.forEach(s -> System.out.println(s));
// 方法引用
list.forEach(System.out::println);

// 四种形式
// 1. 静态方法引用
Function<String, Integer> f = Integer::parseInt;    // s -> Integer.parseInt(s)

// 2. 实例方法引用（特定对象）
String str = "Hello";
Supplier<Integer> s = str::length;                  // () -> str.length()

// 3. 实例方法引用（任意对象）
Function<String, String> f = String::toUpperCase;   // s -> s.toUpperCase()

// 4. 构造方法引用
Supplier<ArrayList> s = ArrayList::new;             // () -> new ArrayList()
```

---

## 二、常用函数式接口

Java 在 `java.util.function` 包中提供了一组标准函数式接口：

| 接口 | 方法 | 说明 | 示例 |
|------|------|------|------|
| `Supplier<T>` | `T get()` | 无参，产生一个值 | `() -> new User()` |
| `Consumer<T>` | `void accept(T)` | 消费一个值，无返回 | `user -> save(user)` |
| `Function<T, R>` | `R apply(T)` | 转换：T → R | `s -> s.length()` |
| `Predicate<T>` | `boolean test(T)` | 判断：T → boolean | `n -> n > 0` |
| `BiFunction<T, U, R>` | `R apply(T, U)` | 两个参数转换 | `(a, b) -> a + b` |

> **Android 场景**：虽然直接使用这些接口不多，但 Lambda + 函数式接口的思想渗透在 RxJava、LiveData、Kotlin 协程等现代 Android 开发中。

---

## 三、Stream API

### 3.1 什么是 Stream

Stream 是 Java 8 引入的**对集合的函数式操作管道**，支持链式调用。

> **Android 兼容性**：Stream API 需要 Android API 24（7.0）以上，或者使用 `desugaring`（AGP 4.0+）来支持低版本。

### 3.2 Stream 的三大步骤

```mermaid
graph LR
    A[创建 Stream] --> B[中间操作<br>filter/map/sorted]
    B --> C[终端操作<br>collect/forEach/count]
    
    style A fill:#ddf
    style B fill:#ffd
    style C fill:#dfd
```

**核心特征：**
- **惰性求值**：中间操作不会立即执行，只在终端操作触发时才计算
- **一次性消费**：Stream 只能被消费一次
- **不修改原始数据**：返回新的 Stream

### 3.3 创建 Stream

```java
// 1. 从集合创建
List<String> list = Arrays.asList("a", "b", "c");
Stream<String> stream = list.stream();

// 2. 直接创建
Stream<String> stream = Stream.of("a", "b", "c");

// 3. 从数组创建
Stream<String> stream = Arrays.stream(new String[]{"a", "b", "c"});

// 4. 无限流
Stream<Integer> naturals = Stream.iterate(1, n -> n + 1); // 1, 2, 3, ...
Stream<Double> randoms = Stream.generate(Math::random);     // 随机数

// 5. 基本类型流（避免装箱开销）
IntStream is = IntStream.range(1, 100);       // 1~99
IntStream is2 = IntStream.rangeClosed(1, 100); // 1~100
```

### 3.4 中间操作（常用）

#### filter —— 过滤

```java
List<User> adults = users.stream()
    .filter(u -> u.getAge() >= 18)
    .collect(Collectors.toList());
```

#### map —— 转换

```java
List<String> names = users.stream()
    .map(User::getName)
    .collect(Collectors.toList());

// 链式 map
List<String> result = List.of(" Hello ", " World ")
    .stream()
    .map(String::trim)
    .map(String::toLowerCase)
    .collect(Collectors.toList());
// ["hello", "world"]
```

#### flatMap —— 扁平化

```java
// 将多个 List 合并为一个 Stream
List<List<String>> nested = List.of(
    List.of("a", "b"),
    List.of("c", "d")
);
List<String> flat = nested.stream()
    .flatMap(Collection::stream)
    .collect(Collectors.toList());
// ["a", "b", "c", "d"]
```

#### sorted —— 排序

```java
users.stream()
    .sorted(Comparator.comparing(User::getAge))          // 按年龄升序
    .sorted(Comparator.comparing(User::getAge).reversed()) // 降序
    .collect(Collectors.toList());
```

#### distinct —— 去重

```java
List<Integer> unique = List.of(1, 2, 2, 3, 3, 3).stream()
    .distinct()
    .collect(Collectors.toList());
// [1, 2, 3]
```

#### limit / skip —— 截取/跳过

```java
// 取前 10 个
stream.limit(10);
// 跳过前 5 个
stream.skip(5);
// 分页效果：第2页，每页10条
stream.skip(10).limit(10);
```

#### peek —— 调试查看

```java
users.stream()
    .filter(u -> u.getAge() > 18)
    .peek(u -> Log.d("Debug", "过滤后: " + u.getName())) // 不影响流，用于调试
    .map(User::getName)
    .collect(Collectors.toList());
```

### 3.5 终端操作（常用）

#### collect —— 收集结果

```java
// 收集为 List
List<String> list = stream.collect(Collectors.toList());

// 收集为 Set
Set<String> set = stream.collect(Collectors.toSet());

// 收集为 Map
Map<Integer, String> map = users.stream()
    .collect(Collectors.toMap(User::getId, User::getName));

// 按条件分组
Map<String, List<User>> grouped = users.stream()
    .collect(Collectors.groupingBy(User::getCity));

// 拼接字符串
String joined = names.stream()
    .collect(Collectors.joining(", ", "[", "]"));
// "[Alice, Bob, Charlie]"
```

#### forEach —— 遍历

```java
users.stream().forEach(u -> System.out.println(u.getName()));
```

#### reduce —— 聚合

```java
// 求和
int total = IntStream.of(1, 2, 3, 4, 5).sum(); // 15

// 自定义聚合
Optional<Integer> sum = List.of(1, 2, 3, 4, 5).stream()
    .reduce((a, b) -> a + b); // Optional[15]

// 带初始值
int sum2 = List.of(1, 2, 3, 4, 5).stream()
    .reduce(0, Integer::sum); // 15
```

#### 其他终端操作

```java
long count = stream.count();           // 计数
Optional<T> first = stream.findFirst(); // 第一个
Optional<T> any = stream.findAny();     // 任意一个
boolean all = stream.allMatch(predicate);  // 全部满足？
boolean any2 = stream.anyMatch(predicate); // 任一满足？
boolean none = stream.noneMatch(predicate); // 全不满足？
Optional<T> max = stream.max(comparator);  // 最大值
Optional<T> min = stream.min(comparator);  // 最小值
```

---

## 四、实际应用示例

### 4.1 Android 列表数据处理

```java
// 从 API 返回的用户列表中，筛选出成年用户，按年龄排序，取名字
List<String> adultNames = apiResponse.getUsers().stream()
    .filter(u -> u.getAge() >= 18)
    .sorted(Comparator.comparing(User::getAge))
    .map(User::getName)
    .collect(Collectors.toList());

adapter.setData(adultNames);
```

### 4.2 数据统计

```java
// 计算订单总金额
double total = orders.stream()
    .mapToDouble(Order::getAmount)
    .sum();

// 找到最贵的订单
Optional<Order> mostExpensive = orders.stream()
    .max(Comparator.comparing(Order::getAmount));

// 按状态分组统计数量
Map<String, Long> statusCount = orders.stream()
    .collect(Collectors.groupingBy(Order::getStatus, Collectors.counting()));
```

### 4.3 去重与转换

```java
// 从多个来源合并标签并去重
List<String> allTags = articles.stream()
    .flatMap(article -> article.getTags().stream())
    .distinct()
    .sorted()
    .collect(Collectors.toList());
```

---

## 五、Optional（避免空指针）

`Optional` 是一个容器，表示值可能存在也可能不存在。

```java
// 创建
Optional<String> opt1 = Optional.of("hello");        // 值不能为 null
Optional<String> opt2 = Optional.ofNullable(null);    // 值可以为 null
Optional<String> opt3 = Optional.empty();             // 空

// 使用
opt1.isPresent();     // true
opt2.isPresent();     // false

opt1.get();           // "hello"（不存在会抛异常，不推荐直接用）
opt2.orElse("默认值"); // "默认值"
opt2.orElseGet(() -> computeDefault()); // 惰性获取默认值

// 链式操作
Optional<String> result = Optional.ofNullable(user)
    .map(User::getAddress)
    .map(Address::getCity)
    .orElse("未知城市");
```

> **Android 实践**：虽然 Android 开发中 Optional 使用不如 Kotlin 的空安全普遍，但在纯 Java 代码中用 Optional 可以让 API 更明确地表达"这个值可能为空"的语义。

---

## 小结 / 要点回顾

| 知识点 | 核心要义 | Android 使用频率 |
|--------|----------|------------------|
| Lambda 表达式 | 匿名函数简写，替代匿名内部类 | ⭐⭐⭐⭐⭐ |
| 方法引用 | Lambda 的进一步简化 | ⭐⭐⭐⭐ |
| Stream 创建 | of / stream() / generate | ⭐⭐⭐⭐ |
| filter / map / sorted | 最常用的中间操作 | ⭐⭐⭐⭐⭐ |
| collect / forEach / reduce | 最常用的终端操作 | ⭐⭐⭐⭐⭐ |
| flatMap | 扁平化嵌套集合 | ⭐⭐⭐ |
| Collectors.groupingBy | 分组统计 | ⭐⭐⭐ |
| Optional | 避免空指针的容器 | ⭐⭐⭐ |
