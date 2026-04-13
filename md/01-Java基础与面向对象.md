# Java 基础与面向对象编程

> **Android 开发重要度：⭐⭐⭐⭐⭐**
> 面向对象是 Java 和 Android 开发的基石，几乎所有的 Android 组件（Activity、View、Adapter 等）都是基于 OOP 设计的。

---

## 一、方法（Method）

### 1.1 方法的本质

方法是对外暴露操作接口的同时，保证内部逻辑一致性的手段。在 Android 中，我们写的每一个 `onClick()`、`onBind()` 都是方法。

### 1.2 可变参数

```java
public void setNames(String... names) {
    this.names = names;
}
```

可变参数本质上是数组，但有一个关键区别：

| 特性 | 数组参数 `String[]` | 可变参数 `String...` |
|------|---------------------|----------------------|
| 传入 null | 允许 | 不允许（传 0 个参数得到空数组 `[]`） |
| 调用方式 | 必须显式创建数组 | 可以直接传多个值 |

### 1.3 引用传递 vs 值传递

这是 Java 中最容易混淆的概念之一：

**Java 中只有值传递，但引用类型传递的是"引用的副本"。**

```java
// 场景1：传引用类型（数组）
String[] fullname = new String[] { "Homer", "Simpson" };
p.setName(fullname);
System.out.println(p.getName()); // "Homer Simpson"
fullname[0] = "Bart";
System.out.println(p.getName()); // "Bart Simpson" — 因为 p 和 fullname 指向同一个数组对象
```

```java
// 场景2：传 String
String bob = "Bob";
p.setName(bob);
System.out.println(p.getName()); // "Bob"
bob = "Alice";
System.out.println(p.getName()); // 还是 "Bob" — 因为 String 不可变，bob = "Alice" 是让 bob 指向新对象
```

```mermaid
graph LR
    A[变量 fullname] -->|引用| C[数组对象 Homer,Simpson]
    B[p.name] -->|引用| C
    style C fill:#f9f,stroke:#333
```

> **提示**：在 Android 中，传递 `List`、`Map` 等引用对象给 Adapter 时，修改原列表会直接影响 Adapter 中的数据。如果不想被影响，应该传递一份拷贝 `new ArrayList<>(originalList)`。

---

## 二、构造方法

### 2.1 基本规则

- 如果定义了带参构造方法，编译器**不再**自动生成无参构造方法
- **最佳实践**：始终手动写上无参构造方法，避免子类调用 `super()` 时出错

### 2.2 字段默认值

| 类型 | 默认值 |
|------|--------|
| 引用类型 | `null` |
| `int` / `long` | `0` / `0L` |
| `boolean` | `false` |
| `float` / `double` | `0.0f` / `0.0` |

### 2.3 构造方法间的复用

```java
class Person {
    private String name;
    private int age;

    public Person() {
        this("未知", 0); // 调用另一个构造方法
    }

    public Person(String name, int age) {
        this.name = name;
        this.age = age;
    }
}
```

---

## 三、继承（Inheritance）

### 3.1 核心规则

- Java 是**单继承**：一个类只能有一个父类（`Object` 除外，它没有父类）
- 没有显式 `extends` 的类，编译器自动添加 `extends Object`
- 子类**不会继承**父类的构造方法
- 子类**严禁**定义与父类重名的字段（虽然语法允许，但会造成混乱）

### 3.2 关键字速查

| 关键字 | 作用 | Android 中的例子 |
|--------|------|------------------|
| `extends` | 声明继承关系 | `class MainActivity extends AppCompatActivity` |
| `super` | 调用父类构造方法或方法 | `super.onCreate(savedInstanceState)` |
| `protected` | 继承树内可访问 | Activity 的 `onCreate()` 就是 protected |
| `final` | 修饰类：不可被继承；修饰方法：不可被覆写 | `String` 就是 final 类 |

### 3.3 super 关键字的重要规则

任何构造方法的**第一行**必须调用父类构造方法：
- 如果没有显式写，编译器自动插入 `super()`
- 如果父类没有无参构造方法，编译会报错

```java
class Student extends Person {
    public Student(String name) {
        super(name); // 必须是第一行
        // ...其他初始化
    }
}
```

### 3.4 类型转换与 instanceof

```java
Person p = new Student(); // 向上转型，总是安全的

// 向下转型前必须检查
if (p instanceof Student) {
    Student s = (Student) p; // 安全
}

// Java 16+ 模式匹配简化写法
if (p instanceof Student s) {
    s.study(); // 直接使用
}
```

> **提示**：`instanceof` 判断的是**运行时的实际类型**，包括子类。`n instanceof Number` 对 `Integer` 实例也返回 `true`。

### 3.5 继承 vs 组合

```java
// is-a 关系用继承
class Student extends Person { }

// has-a 关系用组合
class Student extends Person {
    private Book book;     // Student 拥有 Book
    private int score;
}
```

> **Android 实践**：自定义 View 用继承（`class MyView extends View`），而 Activity 中使用 ViewModel 用组合。优先使用组合而非继承，这是现代软件设计的原则。

---

## 四、多态与方法覆写（Polymorphism & Override）

### 4.1 什么是覆写

在子类中定义一个**方法签名完全相同**（返回值、名称、参数类型和个数）的方法。

```java
class Person {
    public void run() {
        System.out.println("person.run");
    }
}

class Student extends Person {
    @Override
    public void run() {
        System.out.println("student.run");
    }
}

Person p = new Student();
p.run(); // 输出 "student.run" — 多态！
```

### 4.2 多态的核心理解

**运行时**决定调用哪个方法，取决于**实际实例的类型**，而非变量声明的类型。

```mermaid
graph TD
    A[Person p = new Student] --> B{调用 p.run}
    B --> C[查找 Student 的 run 方法]
    C --> D[找到 → 执行 Student.run]
    C --> E[没找到 → 向上查找 Person.run]
```

多态的好处：**添加新的子类不需要修改现有代码**。

> **Android 实践**：`RecyclerView.Adapter` 就是多态的典型应用。`onBindViewHolder()` 方法由不同的 Adapter 子类实现不同的绑定逻辑，而 RecyclerView 本身不需要关心具体实现。

### 4.3 覆写 vs 重载

| 特性 | 覆写（Override） | 重载（Overload） |
|------|------------------|-------------------|
| 作用范围 | 子类与父类之间 | 同一个类中 |
| 方法名 | 相同 | 相同 |
| 参数列表 | **完全相同** | **必须不同** |
| 返回值 | 相同（或协变返回类型） | 可以不同 |

---

## 五、抽象类（Abstract Class）

### 5.1 核心概念

当父类的某个方法**不需要自身实现**，仅为让子类覆写而存在时，将其定义为抽象方法。

```java
abstract class Shape {
    public abstract double area(); // 没有方法体
    
    public String describe() { // 可以有具体方法
        return "面积是: " + area();
    }
}

class Circle extends Shape {
    private double radius;
    
    @Override
    public double area() {
        return Math.PI * radius * radius;
    }
}
```

### 5.2 规则总结

1. 抽象类**不能被实例化**，只能被继承
2. 子类必须实现**所有**抽象方法，否则子类也必须声明为抽象类
3. 抽象类**可以有**构造方法（用于初始化字段，被子类通过 `super()` 调用）
4. 抽象类可以没有抽象方法，但有抽象方法的类必须是抽象类

### 5.3 面向抽象编程

```java
// 上层代码只依赖抽象，不依赖具体实现
public void bindData(Shape shape) {
    textView.setText(shape.describe()); // 不关心具体是 Circle 还是 Rectangle
}
```

---

## 六、接口（Interface）

### 6.1 接口 vs 抽象类

| 特性 | 接口 | 抽象类 |
|------|------|--------|
| 继承方式 | 一个类可以实现**多个**接口 | 只能继承**一个**类 |
| 成员变量 | 只能是 `public static final` 常量 | 可以有各种访问权限的变量 |
| 构造方法 | 没有 | 有 |
| 方法实现 | 只有抽象方法和 `default` 方法 | 可以有抽象方法和具体方法 |
| 设计意图 | 定义**行为规范**（能做什么） | 定义**共同属性和行为**（是什么） |

> **口诀**：接口表示"能力"（`Runnable`、`Serializable`、`Clickable`），抽象类表示"身份"（`Activity`、`View`）。

### 6.2 接口的 default 方法

```java
interface Clickable {
    void onClick();
    
    default void onLongClick() {
        // 默认实现，子类可以选择性覆写
    }
}
```

**default 方法的意义**：给接口新增方法时，不必修改所有已有的实现类。

> **限制**：default 方法**不能访问实例字段**（因为接口没有实例字段）。

### 6.3 接口设计模式（Android 常用）

```java
// 通过接口引用具体实例 — Android 中大量使用
List<String> list = new ArrayList<>();  // 用 List 接口引用
Map<String, Object> map = new HashMap<>();  // 用 Map 接口引用
```

> **Android 实践**：`View.OnClickListener` 就是一个接口。我们在 Activity 中 `implements OnClickListener` 或用匿名类/Lambda 来实现它。

---

## 七、静态字段和静态方法

### 7.1 核心特征

- 属于**类**而非实例，所有实例共享同一份
- 静态方法**不能**访问实例字段和实例方法
- 通过 `类名.方法名()` 调用

```java
class Config {
    public static final String BASE_URL = "https://api.example.com";
    
    public static int dpToPx(Context context, int dp) {
        float density = context.getResources().getDisplayMetrics().density;
        return (int) (dp * density + 0.5f);
    }
}
```

> **Android 实践**：工具类（`TextUtils`、`Log`）大量使用静态方法。常量通常定义为 `public static final`。

---

## 八、包（Package）与导入

### 8.1 要点

- 类的完整名称 = **包名 + 类名**（如 `java.util.ArrayList`）
- 包没有父子关系：`java.util` 和 `java.util.zip` 是完全独立的包
- `import *` 只导入该包下的类，**不包括子包**
- `import static` 可以导入静态字段和静态方法

```java
import static android.view.View.VISIBLE;
import static android.view.View.GONE;

// 使用时可以直接写
textView.setVisibility(VISIBLE);
```

---

## 九、访问权限

### 9.1 四种访问级别

| 修饰符 | 同类 | 同包 | 子类 | 其他 |
|--------|------|------|------|------|
| `public` | ✅ | ✅ | ✅ | ✅ |
| `protected` | ✅ | ✅ | ✅ | ❌ |
| 默认（无修饰符） | ✅ | ✅ | ❌ | ❌ |
| `private` | ✅ | ❌ | ❌ | ❌ |

> **原则**：如果不确定是否需要 `public`，就先不用。**最小权限原则**是良好设计的基础。

### 9.2 final 的多重作用

| 修饰对象 | 效果 |
|----------|------|
| 类 | 不可被继承（如 `String`） |
| 方法 | 不可被覆写 |
| 字段 | 不可被重新赋值（常量） |
| 方法参数 | 参数在方法内不可被二次赋值 |

---

## 十、内部类

### 10.1 四种内部类

| 类型 | 特点 | Android 常见场景 |
|------|------|------------------|
| 成员内部类 | 持有外部类引用（`Outer.this`） | 自定义 ViewHolder |
| 静态内部类 | 不持有外部类引用，独立存在 | Builder 模式、ViewHolder |
| 局部内部类 | 定义在方法内 | 较少使用 |
| 匿名内部类 | 没有名字，一次性使用 | 事件监听器 |

### 10.2 匿名内部类（Android 高频使用）

```java
button.setOnClickListener(new View.OnClickListener() {
    @Override
    public void onClick(View v) {
        // 处理点击
    }
});

// Lambda 简写（Java 8+，接口只有一个抽象方法时可用）
button.setOnClickListener(v -> {
    // 处理点击
});
```

### 10.3 静态内部类（推荐使用）

```java
public class MyActivity extends AppCompatActivity {
    // 使用静态内部类避免内存泄漏
    private static class MyHandler extends Handler {
        private final WeakReference<MyActivity> activityRef;
        
        MyHandler(MyActivity activity) {
            this.activityRef = new WeakReference<>(activity);
        }
        
        @Override
        public void handleMessage(Message msg) {
            MyActivity activity = activityRef.get();
            if (activity != null) {
                // 安全地操作 Activity
            }
        }
    }
}
```

> **重要**：在 Android 中，非静态内部类会**隐式持有外部类的引用**，这是造成内存泄漏的常见原因。Handler、AsyncTask、Runnable 等应尽量使用静态内部类 + WeakReference。

---

## 十一、异常处理

### 11.1 Java 异常体系

```mermaid
graph TD
    A[Throwable] --> B[Error]
    A --> C[Exception]
    B --> B1[OutOfMemoryError]
    B --> B2[StackOverflowError]
    C --> D[RuntimeException 运行时异常]
    C --> E[IOException]
    C --> F[SQLException]
    D --> D1[NullPointerException]
    D --> D2[IndexOutOfBoundsException]
    D --> D3[IllegalArgumentException]
    D --> D4[ClassCastException]
    E --> E1[FileNotFoundException]
    E --> E2[SocketException]

    style D fill:#ffd,stroke:#333
    style E fill:#ddf,stroke:#333
```

| 类别 | 说明 | 是否必须捕获 |
|------|------|--------------|
| `Error` | JVM 级别错误，程序无法处理 | 不需要 |
| `RuntimeException` | 编程错误导致，如空指针 | 不强制（unchecked） |
| 其他 `Exception` | 可预见的异常，如 IO 错误 | **必须捕获或声明抛出**（checked） |

### 11.2 自定义异常

```java
public class AppException extends RuntimeException {
    private int errorCode;
    
    public AppException(int errorCode, String message) {
        super(message);
        this.errorCode = errorCode;
    }
    
    public AppException(int errorCode, String message, Throwable cause) {
        super(message, cause);
        this.errorCode = errorCode;
    }
}
```

### 11.3 避免空指针（NullPointerException）

这是 Android 开发中最常见的崩溃原因：

```java
// ❌ 不好的做法
String name = user.getName(); // 如果 user 是 null，直接崩溃

// ✅ 防御性编程
if (user != null && user.getName() != null) {
    String name = user.getName();
}

// ✅ 使用 Optional（Java 8+）
public Optional<String> readFromFile(String file) {
    if (!fileExist(file)) {
        return Optional.empty();
    }
    // ...
}

// ✅ 好习惯：返回空集合而非 null
public List<String> getNames() {
    return names != null ? names : Collections.emptyList();
}
```

---

## 十二、反射（Reflection）

> **Android 开发重要度：⭐⭐⭐**（了解原理，日常开发较少直接使用，但框架底层大量使用）

### 12.1 获取 Class 对象

```java
// 三种方式，得到的是同一个 Class 实例
Class<?> cls1 = String.class;                        // 通过类名
Class<?> cls2 = "hello".getClass();                   // 通过实例
Class<?> cls3 = Class.forName("java.lang.String");    // 通过完整类名
```

### 12.2 instanceof vs ==

```java
Integer n = 123;

n instanceof Integer;  // true
n instanceof Number;   // true（Integer 是 Number 的子类）

n.getClass() == Integer.class;  // true
n.getClass() == Number.class;   // false（精确匹配）
```

### 12.3 反射的常用操作

```java
Class<?> clazz = MyClass.class;

// 获取并调用方法
Method method = clazz.getDeclaredMethod("doWork", String.class);
method.setAccessible(true); // 访问私有方法
Object result = method.invoke(instance, "参数");

// 获取并操作字段
Field field = clazz.getDeclaredField("name");
field.setAccessible(true);
field.set(instance, "新值");

// 获取构造方法并创建实例
Constructor<?> constructor = clazz.getDeclaredConstructor(String.class);
constructor.setAccessible(true);
Object obj = constructor.newInstance("参数");
```

> **Android 实践**：Gson、Retrofit、ButterKnife 等库底层大量使用反射。但反射性能较低，Android 上应避免在热路径（如 `onDraw()`）中使用。

### 12.4 动态代理

动态代理在运行时生成代理类，无需手动编写：

```java
interface UserService {
    void addUser(String name);
}

// 创建代理
UserService proxy = (UserService) Proxy.newProxyInstance(
    UserService.class.getClassLoader(),
    new Class[]{UserService.class},
    (proxyObj, method, args) -> {
        System.out.println("调用前: " + method.getName());
        Object result = method.invoke(realService, args);
        System.out.println("调用后");
        return result;
    }
);
```

> **Android 实践**：Retrofit 就是用动态代理把接口定义转化为 HTTP 请求的。

---

## 十三、泛型（Generics）

> **Android 开发重要度：⭐⭐⭐⭐⭐**（高频使用）

### 13.1 泛型类

```java
public class Pair<T> {
    private T first;
    private T last;

    public Pair(T first, T last) {
        this.first = first;
        this.last = last;
    }

    public T getFirst() { return first; }
    public T getLast() { return last; }

    // 泛型类的静态方法需要单独声明类型参数
    public static <K> Pair<K> create(K first, K last) {
        return new Pair<>(first, last);
    }
}
```

### 13.2 Android 中的泛型应用

**RecyclerView ViewHolder：**

```java
public abstract class BaseAdapter<T, VH extends RecyclerView.ViewHolder>
        extends RecyclerView.Adapter<VH> {
    
    private List<T> dataList = new ArrayList<>();

    public void setData(List<T> data) {
        this.dataList = data;
        notifyDataSetChanged();
    }

    public T getItem(int position) {
        return dataList.get(position);
    }
}
```

**回调接口：**

```java
public interface Callback<T> {
    void onSuccess(T result);
    void onError(Exception e);
}

// 使用
networkRequest.execute(new Callback<User>() {
    @Override
    public void onSuccess(User user) { /* ... */ }
    
    @Override
    public void onError(Exception e) { /* ... */ }
});
```

### 13.3 通配符

```java
List<? extends Number> readOnly;    // 上界：只能读，可以是 Number 或其子类
List<? super Integer> writeOnly;    // 下界：只能写，可以是 Integer 或其父类
```

> **记忆口诀**：`extends` 用于读（生产者），`super` 用于写（消费者）— 即 **PECS 原则**（Producer Extends, Consumer Super）。

### 13.4 类型擦除

Java 泛型在编译后会被擦除为 `Object`，这带来几个限制：

1. `<T>` 不能是基本类型（`int`、`boolean` 等不继承 `Object`）
2. 不能 `new T()` 或 `new T[]`
3. 不能定义 `equals(T t)` — 擦除后会和 `Object.equals(Object)` 冲突

---

## 小结 / 要点回顾

| 知识点 | 核心要义 | Android 使用频率 |
|--------|----------|------------------|
| 方法与构造方法 | 值传递、可变参数、构造方法链 | ⭐⭐⭐⭐⭐ |
| 继承 | 单继承、super、final、instanceof | ⭐⭐⭐⭐⭐ |
| 多态 | 运行时决定调用方法，面向接口编程 | ⭐⭐⭐⭐⭐ |
| 抽象类与接口 | 抽象类定义身份，接口定义能力 | ⭐⭐⭐⭐⭐ |
| 访问权限 | 最小权限原则 | ⭐⭐⭐⭐ |
| 内部类 | 静态内部类避免内存泄漏 | ⭐⭐⭐⭐ |
| 异常处理 | checked vs unchecked，防空指针 | ⭐⭐⭐⭐⭐ |
| 反射 | 框架底层使用，了解原理即可 | ⭐⭐⭐ |
| 泛型 | PECS 原则，类型安全 | ⭐⭐⭐⭐⭐ |
