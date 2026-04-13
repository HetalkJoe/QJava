面向对象编程
1.方法
- 给外部暴露一些操作的接口的同时，保证自己内部的逻辑一致性；
- 方法参数的可变参数：
class Person {
    String[] name;
    
    public void setNames (String...name) {
        this.name = name;
    }
}
可变参数相当于数组类型，但区别在于：
如果是数组，可以传入null值；
而如果是可变参数，可以保证无法传入null值，因为传入0个参数时，获得的是一个空数组，而不是null

- 传递引用参数时的思考：
public class Main {
    public static void main(String[] args) {
        Person p = new Person();
        String[] fullname = new String[] { "Homer", "Simpson" };
        p.setName(fullname); // 传入fullname数组
        System.out.println(p.getName()); // "Homer Simpson"
        fullname[0] = "Bart"; // fullname数组的第一个元素修改为"Bart"
        System.out.println(p.getName()); // 为什么是"Bart Simpson"?
    }
}

class Person {
    private String[] name;
    public String getName() {
        return this.name[0] + " " + this.name[1];
    }
    public void setName(String[] name) {
        this.name = name;
    }
}

// ------------in another case---------------
public class Main {
    public static void main(String[] args) {
        Person p = new Person();
        String bob = "Bob";
        p.setName(bob); // 传入bob变量
        System.out.println(p.getName()); // "Bob"
        bob = "Alice"; // bob改名为Alice
        System.out.println(p.getName()); // 为什么还是"Bob"?
    }
}

class Person {
    private String name;
    public String getName() {
        return this.name;
    }
    public void setName(String name) {
        this.name = name;
    }
}



2.构造方法
- 如果自定义了一个构造函数，那么编辑器就不再自动创建默认构造方法——所以最好自己手动写上无参构造函数
- 构造方法中没有初始化字段时：引用类型字段默认为null，int类型默认值为0，Boolean类型默认为false
- 多构造方法：一个构造方法可以调用另一个构造方法以提高代码复用，直接"this(参数)"即可


3.方法重载


4.继承
- 子类严禁定义与父类重名的字段
- 在Java中，没有明确写extends的类，编译器会自动加上extends Object
- 一个类有且只有一个父类，除了Object类特殊——没有父类
- Protected关键字：被protected修饰的字段或方法，可以被其子类以及其子类的子类所访问（将访问权限控制在继承树内）
- super关键字：在Java中，任何一个类的构造函数的第一行语句必须是调用父类的构造函数（有参或无参）。如果没有明确地调用父类的构造函数，编译器会自动添加super(); 所以为了防止执行super();时，父类没有无参构造函数，新建类时最好自己手动写上无参构造函数。
- 子类不会继承父类的任何构造函数，子类的构造函数是自定义或自动生成的
- final关键字：被final修饰的类不能被继承，它没有子类
- 子类与父类之间进行类型转换时，先进行判断
Student stu = new Person(); // runtime error! ClassCastException!

Animal[] animals = {
    new Dog("KoKo");
    new Cat("Tom");
    new Rabbit("小白");
} // OK

Person p = new Student(); // OK
// instanceof实际判断一个变量所指向的实例是否是对应类型，或是这个对应类型的子类
if (p instanceof Student) {
    // 只有判断成功才会向下转型:
    Student s = (Student) p; // 一定会成功
}
- 区分继承和组合：
// 继承是is关系，组合是has关系
class Student extends Person {
    protected Book book;
    protected int score;
}


5.多态/重写/覆写
- 在继承关系中，在子类中定义了一个方法签名（返回值、名称、参数位置、参数个数）和父类方法完全相同的方法，称之为覆写/重写(Override)
- 分析：
1. 由上节“继承”可知：Person p = new Student(); 是合法的，那么
class Person {
    public void run() {
        System.out.println("person.run");
    }
}

class Student extends Person {
    @Override // @Overrid 可以让编译器帮助检查是否进行了正确的覆写
    public void run() {
        System.out.println("student.run");
    } // 此即为重写/覆写
    
public static void main (String[] args) {
    Person per = new Student(); // 合法！
    per.run(); //应该打印"person.run"还是"student.run"?
}
2. 运行上述代码，由结果"student.run"可知：Java中，针对某个类型的方法调用，其真正执行的方法取决于运行时期实际实例的方法
  多态的特性：运行期才能动态决定调用的子类方法。对某个类型调用某个方法，执行的实际方法可能是某个子类的覆写方法
  多态允许添加更多类型的子类实现功能扩展，却不需要修改基于父类的代码
3. 我的理解：父类只需要定义一个等待被重写的函数，继承于该父类的多个子类可以自由重写父类函数以拓展自身独特的功能。由于多态的特征，使得外部只需调用一个函数即可处理多个不同子类的同一功能，而不必关心各个子类内部的具体实现方式
- 在子类的覆写方法中，如果要调用父类被覆写的方法，可以用super.方法名(参数)调用
- 被final关键字修饰的方法不可被覆写


5.1多态和重载的区别
重载是应用于同一个类中；
多态应用于子类和父类不同类中。
重载要求方法名、返回值相同，但参数个数、参数类型、参数位置不同；
多态要求方法名、返回值、参数个数、参数类型、参数位置完全相同。


6.抽象类
- 抽象方法
由上一节“多态”可知，父类的方法可以被子类重写。那么如果一个父类方法本身不需要实现任何功能，仅仅是为了让子类去重写它，那么可以把该父类的方法定义为抽象方法：使用abstract关键字修饰。
- 抽象类
由于存在抽象函数，由于无法执行抽象函数（抽象函数没有“{}语句块”），抽象函数所在的类也必须是抽象类，同样由abstract关键字修饰
1. 抽象类无法被实例化（无法new一个对象），只能被继承
2. 子类必须重写所有父类的所有抽象函数，否则该子类也是抽象类
3. 抽象类可以由抽象函数，也可以没有；但有抽象函数的类必须是抽象类
4. 抽象类可以有构造函数，但不是用于实例化对象的，而是用来初始化字段的

- 面向抽象编程：
1. 上层代码只定义规范
2. 不需要子类就可以实现业务逻辑（正常编译）
3. 具体的业务逻辑由不同的子类实现，调用者并不关心

7.接口
- 如果一个抽象类，只有抽象方法或 public static final 字段，那么可以定义为接口(interface)
- 抽象类与接口的区别

接口
抽象类
继承
一个类可以实现多个接口
子类只能继承一个（抽象）类
成员变量
默认是public static final常量
可以有各种类型private/protected的变量
方法实现
只能有抽象方法
没有构造函数
可以同时存在抽象方法和具体实现方法
有构造函数
抽象方法
可以定义
可以定义default方法
概念区别
定义行为规范，表示能力，如Runnable

定义共同属性和行为，作为子类的基类，且强制子类实现某些方法
接口：更灵活，用于定义行为规范，支持多继承，适合解耦和扩展。
抽象类：更紧密，用于共享代码和状态，适合需要强制实现和共同逻辑的场景。

- 接口可以继承(extends)接口
- 合理设计抽象类与接口的继承关系，可以充分复用代码
参考Java集合类定义的一组接口、抽象类以及具体子类的继承关系：
[图片]
一般来说，公共逻辑适合放在abstract class中，具体逻辑放到各个子类，而接口层次代表抽象程度。
在使用的时候，实例化的对象永远只能是某个具体的子类，但总是通过接口去引用它
List list = new ArrayList();// 用List接口引用具体子类的实例
Collection coll = list;// 向上转型为Collection 接口
Iterable it = coll;// 向上转型Iterable 接口

- default方法：有完整的"{}代码块"，实现类可以不用重写该default方法。
default修饰的方法 和 抽象类的普通方法 的区别在于：因为接口中没有实例字段，所以default修饰的方法不能访问实例字段；而普通方法可以
- default方法的意义在于：当需要给接口新增一个方法时，会涉及到修改全部的实现类；如果新增的是default方法，那么就不必修改全部实现类，只需要在需要的地方重写新增方法。


8.静态字段和静态方法
只能自己跟自己玩


9.包
- 包没有父子关系，如java.util和java.util.zip是不同的包，两者没有任何继承关系
- 类的完整名称是：包名+类名，不建议新建不带包名的类
- import时，如果使用‘*’，表示把该包下所有类都导入，但不包括子包的类（不推荐）
- Import static 包名+类名：导入该类的所有静态字段和静态方法
- 如果需要使用多个名称相同的类，只能导入其中一个，其他的只能使用包名+类名


10.访问权限/作用域
- Java支持嵌套类，被private修饰的字段和方法可以被其所在类的内部类访问
- 默认权限：仅限被同一包内访问（包名必须一致，包没有继承关系）
- final关键字：
1. 防止类被继承
2. 防止方法被子类重写
3. 防止字段被重新赋值
4. 修饰方法的形参时，防止形参在方法内被二次复制
- 如果不确定否是需要public，就不使用public
- Public > protected > default > private (protected可以被不同包子类访问)
- import是为了写类名时比较方便（不用写前面的包名），和访问权限时两回事


11.内部类
- 内部类的实例化必须通过其所在类的实例
- 内部类默认持有外部类的引用——Outer.this
- 内部类可以引用其所在类的成员（包括private权限）
- 匿名内部类
class Outer {
    private String name;

    Outer(String name) {
        this.name = name;
    }

    void asyncHello() {
        Runnable r = new Runnable() {
            @Override
            public void run() {
                System.out.println("Hello, " + Outer.this.name);
            }
        };
        new Thread(r).start();
    }
}
在asyncHello()内实例化了一个Runnable，但Runnable是接口，不能被实例化。
所以实际上是定义了一个实现Runnable接口的匿名类，并new实例化该匿名类，然后由Runnable变量引用

- 静态内部类：是一个完全独立的类，不能引用Outer.this，但是可以访问其所在类的private的静态字段和方法
java内部类的四大作用(https://blog.csdn.net/u013728021/article/details/87358517)


异常处理
1.Java的异常
- Java的异常是一种类(class)
- Java的异常包括Error和Exception两种；
Exception包括RuntimeException类及其子类，和非RuntimeException类，
后者通过try...catch捕获，或通过throws表示该方法可能抛出异常

2.Java标准库定义的常用异常
Exception
|___RuntimeException
|      |___NullPointerException
|      |___IndexOutOfBoundsException
|      |___SecurityException
|      |___IllegalArgumentException
|             |___NumberFormatException
|___IOException
|      |___UnSupportCharsetException
|      |___FileNotFoundException
|      |___SocketException
|___ParseException
|___GeneralSecurityException
|___SQLException
|___TimeoutException

3.自定义异常
- 在某大型业务中，推荐从RuntimeException派生一个自定义根异常BaseException，再从该根异常派生子异常
- 对于根异常，提供多个构造方法（抄写RuntimeException）


4.空指针异常
- 避免：
变量定义时初始化，如String str = "";
返回空字符串""、空数组而不是null。如 return new String[0];
如果调用方一定要用null做判断，可以考虑返回Option<T>:
public Optional<String> readFromFile(String file) {
    if (!fileExist(file)) {
        return Optional.empty();
    }
    ...
}
这样调用方必须通过Optional.isPresent()判断是否有结果
使用前做好非空判断

反射
1.获取Class对象
- 反射：通过Class实例获取对应class的信息
获取一个class对应的Class实例的方法：
1. 通过一个类(class)的静态变量class：
Class cls = String.class;
2. 通过一个类的实例变量的getClass()方法获取：
String str = "hello"; Class cls = str.getClass();
Public void test(Object obj) { Class cls = obj.getClass(); }
3. 已知某个类(class)的完整类名，通过静态方法Class.forName()获取：
Class cls = Class.forName("java.lang.Srting");
由于Class实例在JVM中是唯一的，所以以上三种方式获取的实例是完全相同的

- 通过instanceof判断数据类型，通过"=="判断是否为某个类的实例
Integer n = new Integer(123);

bool is1 = n instanceof Integer; // true
bool is2 = n instanceof Number; // true, 因为Integer是Number的子类

bool is3 = n == Integer.class; // true
bool is4 = n == Number.class // false

- 通过Class实例来创建对应类(class)的实例
Class cls = String.class; String str = (String) cls.newInstance();
相当于String str = new String();
区别在于Class.newInstance()方法只能调用String的public无参构造函数

2.应用反射
获取方法并调用
Method method = clazz.getDeclaredMethod("methodName", parameterTypes);
method.setAccessible(true); // 如果是私有方法需要设置可访问
Object result = method.invoke(instance, args);
获取字段并读取/修改值
Field field = clazz.getDeclaredField("fieldName");
field.setAccessible(true); // 如果是私有字段需要设置可访问
Object value = field.get(instance);
field.set(instance, newValue);
获取构造函数并创建实例
Constructor<?> constructor = clazz.getDeclaredConstructor(parameterTypes);
constructor.setAccessible(true); // 如果是私有构造函数需要设置可访问
Object instance = constructor.newInstance(args);

3.动态代理
代理模式是一种设计模式，通过一个代理对象控制对真实对象的访问。分为两种：
- 静态代理：手动编写代理类，实现与目标对象相同的接口，在方法调用前后添加额外逻辑。
- 动态代理：在运行时动态生成代理类，无需手动编写，更灵活。

动态代理的实现步骤
1. 定义接口：代理的目标接口。
2. 实现接口的真实类：实际执行业务逻辑的类。
3. 实现InvocationHandler：在invoke方法中添加额外逻辑，并调用真实对象的方法。
4. 生成代理对象：通过Proxy.newProxyInstance创建代理实例。
// 1. 定义接口
interface UserService {
    void addUser(String name);
}

// 2. 真实实现类
class UserServiceImpl implements UserService {
    public void addUser(String name) {
        System.out.println("添加用户: " + name);
    }
}

// 3. 实现InvocationHandler
class LogHandler implements InvocationHandler {
    private Object target; // 真实对象

    public LogHandler(Object target) {
        this.target = target;
    }

    public Object invoke(Object proxy, Method method, Object[] args) throws Throwable {
        System.out.println("方法调用前: " + method.getName());
        Object result = method.invoke(target, args); // 调用真实对象的方法
        System.out.println("方法调用后");
        return result;
    }
}

public class DynamicProxyDemo {
    public static void main(String[] args) {
        // 创建真实对象
        UserService realService = new UserServiceImpl();

        // 4. 生成代理对象
        UserService proxy = (UserService) Proxy.newProxyInstance(
                realService.getClass().getClassLoader(), // 类加载器
                realService.getClass().getInterfaces(),  // 实现的接口
                new LogHandler(realService)              // InvocationHandler实例
        );

        // 通过代理调用方法
        proxy.addUser("张三");
    }
}

泛型
泛型就是编写一个模板来适应任何类型如ArrayList<T>
1.泛型类的编写
public Pair<T> {
    private T first;
    private T last;
    
    public Pair(T first, T last) {
        this.first = first;
        this.last = last;
    } 
    
    public T getFirst() { return this.first; }
    public T getLast() { return this.last; }
    
    //泛型类的静态方法
    public static <K> Pair<K> create(K first, K last) {
            return new Pair<K>(first, last);
    }
}
2.应用场景
1.数据绑定
当与视图进行数据绑定时，泛型可以使你的适配器更加灵活。例如，在RecyclerView中，你可以创建一个泛型的ViewHolder。
public class GenericViewHolder<T> extends RecyclerView.ViewHolder {
    public GenericViewHolder(View itemView) {
        super(itemView);
    }

    public void bind(T model) {
        // Implement binding logic here
    }
}
2.接口回调
在处理事件或异步任务时，使用泛型接口可以让回调函数处理多种类型的参数。
public interface Callback<T> {
    void onComplete(T result);
}

// Usage example:
Callback<String> callback = new Callback<String>() {
    @Override
    public void onComplete(String result) {
        // Handle the result
    }
};
3.网络请求
在网络请求中使用泛型可以提高代码的可读性和类型安全性。
public class NetworkRequest<T> {
    public void execute(String url, Callback<T> callback) {
        // Perform network request and parse response into type T
    }
}

// Usage example:
NetworkRequest<MyData> request = new NetworkRequest<>();
request.execute("http://example.com", new Callback<MyData>() {
    @Override
    public void onComplete(MyData data) {
        // Handle the data
    }
});
4.使用通配符
通配符 ? 可以用于表示未知类型，并且可以通过上界（extends）和下界（super）来限制类型范围。
List<? extends Number> numberList; // Can hold any subtype of Number
List<? super Integer> integerList; // Can hold Integer or supertypes like Number and Object

3.泛型的擦拭
Java的泛型是由编译器在编译时实行的，编译器内部永远把所有类型T视为Object处理，但是，在需要转型的时候，编译器会根据T的类型自动为我们实行安全地强制转型。

擦拭的局限
局限：<T>不能是基本类型，例如int，因为基本数据类型（如int, boolean, char等）并不是对象，它们没有继承自Object类，因此不能直接用作泛型的类型参数。
这是因为所有非基本类型的引用类型都隐式地继承自Object，而泛型要求能够向上转型到Object，这在基本类型上是不可行的：
Pair<intp = new Pair<>(1, 2); // compile error!

不恰当的覆写方法
有些时候，一个看似正确定义的方法会无法通过编译。例如：
public class Pair<T> {public boolean equals(T t) {return this == t;}}
这是因为，定义的equals(T t)方法实际上会被擦拭成equals(Object t)，而这个方法是继承自Object的，编译器会阻止一个实际上会变成覆写的泛型方法定义。
换个方法名，避开与Object.equals(Object)的冲突就可以成功编译：
public class Pair<T> {public boolean same(T t) {return this == t;}}
