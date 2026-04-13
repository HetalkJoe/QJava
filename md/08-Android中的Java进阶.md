# Android 中的 Java 进阶

> **本章聚焦 Android 原生开发中特有的 Java 进阶知识**，包括 Handler 消息机制、内存管理、性能优化、设计模式等。这些是从初级进阶到中级的关键知识。

---

## 一、Handler / Looper / MessageQueue 消息机制

> **重要度：⭐⭐⭐⭐⭐** — 这是 Android 线程通信的核心机制

### 1.1 为什么需要 Handler

Android 的 UI 操作只能在主线程执行，子线程的计算结果需要"传递"回主线程来更新 UI。Handler 就是这个"传递"的桥梁。

### 1.2 核心组件

```mermaid
graph TD
    A[Handler] -->|发送消息| B[MessageQueue]
    C[Looper] -->|循环取消息| B
    C -->|分发消息| A
    A -->|handleMessage| D[处理消息]
    
    style A fill:#afa
    style B fill:#ffa
    style C fill:#aff
```

| 组件 | 职责 |
|------|------|
| **Handler** | 发送消息（`sendMessage`）和处理消息（`handleMessage`） |
| **MessageQueue** | 消息队列，按时间排序存储 Message |
| **Looper** | 无限循环，从 MessageQueue 取出 Message 交给 Handler 处理 |
| **Message** | 消息载体，携带数据（what、arg1、arg2、obj） |

### 1.3 工作流程

```mermaid
sequenceDiagram
    participant 子线程
    participant Handler
    participant MessageQueue
    participant Looper
    participant 主线程

    子线程->>Handler: sendMessage(msg)
    Handler->>MessageQueue: enqueueMessage(msg)
    Looper->>MessageQueue: next() 取消息
    Looper->>Handler: dispatchMessage(msg)
    Handler->>主线程: handleMessage(msg)
    主线程->>主线程: 更新 UI
```

### 1.4 使用方式

```java
// 方式1：Handler + Message
private Handler handler = new Handler(Looper.getMainLooper()) {
    @Override
    public void handleMessage(Message msg) {
        switch (msg.what) {
            case 1:
                textView.setText((String) msg.obj);
                break;
        }
    }
};

// 子线程发送消息
new Thread(() -> {
    String data = fetchData();
    Message msg = Message.obtain();
    msg.what = 1;
    msg.obj = data;
    handler.sendMessage(msg);
}).start();

// 方式2：Handler.post()（更简洁）
Handler mainHandler = new Handler(Looper.getMainLooper());
new Thread(() -> {
    String data = fetchData();
    mainHandler.post(() -> textView.setText(data));
}).start();

// 方式3：Activity.runOnUiThread()（最简洁）
new Thread(() -> {
    String data = fetchData();
    runOnUiThread(() -> textView.setText(data));
}).start();
```

### 1.5 避免 Handler 内存泄漏

```java
// ❌ 非静态内部类 Handler 持有 Activity 引用
public class MyActivity extends AppCompatActivity {
    private Handler handler = new Handler() { // 内存泄漏！
        @Override
        public void handleMessage(Message msg) {
            textView.setText("...");
        }
    };
}

// ✅ 静态内部类 + WeakReference
public class MyActivity extends AppCompatActivity {
    private MyHandler handler = new MyHandler(this);

    private static class MyHandler extends Handler {
        private final WeakReference<MyActivity> activityRef;

        MyHandler(MyActivity activity) {
            super(Looper.getMainLooper());
            activityRef = new WeakReference<>(activity);
        }

        @Override
        public void handleMessage(Message msg) {
            MyActivity activity = activityRef.get();
            if (activity != null && !activity.isFinishing()) {
                activity.textView.setText("...");
            }
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        handler.removeCallbacksAndMessages(null); // 清除所有消息
    }
}
```

---

## 二、内存管理与垃圾回收

> **重要度：⭐⭐⭐⭐⭐** — 内存泄漏是 Android 应用质量的头号杀手

### 2.1 Java 内存区域

```mermaid
graph TD
    A[JVM 内存] --> B[堆 Heap]
    A --> C[栈 Stack]
    A --> D[方法区 Method Area]
    
    B --> B1[新生代 Young]
    B --> B2[老年代 Old]
    B1 --> B3[Eden]
    B1 --> B4[Survivor]
    
    style B fill:#ffa
    style C fill:#afa
```

| 区域 | 存储内容 | 特点 |
|------|----------|------|
| 堆 | 对象实例 | GC 管理，所有线程共享 |
| 栈 | 局部变量、方法调用 | 线程私有，自动回收 |
| 方法区 | 类信息、常量、静态变量 | 所有线程共享 |

### 2.2 引用类型与 GC

| 引用类型 | 回收时机 | 用途 |
|----------|----------|------|
| **强引用** | 永不回收（除非置 null） | 普通对象引用 |
| **软引用** `SoftReference` | 内存不足时回收 | 图片缓存 |
| **弱引用** `WeakReference` | 下次 GC 时回收 | Handler 持有 Activity |
| **虚引用** `PhantomReference` | 随时可能回收 | 跟踪对象回收状态 |

```java
// 弱引用示例
WeakReference<Bitmap> bitmapRef = new WeakReference<>(largeBitmap);

Bitmap bitmap = bitmapRef.get();
if (bitmap != null && !bitmap.isRecycled()) {
    imageView.setImageBitmap(bitmap);
}
```

### 2.3 Android 常见内存泄漏场景

| 泄漏场景 | 原因 | 解决方案 |
|----------|------|----------|
| 非静态内部类持有外部类引用 | Handler/AsyncTask/Runnable 等 | 静态内部类 + WeakReference |
| 未注销的监听器/广播 | register 后忘记 unregister | 在 onDestroy 中注销 |
| 静态变量持有 Context | `static Context ctx` | 使用 Application Context |
| 资源未关闭 | Cursor/Stream/TypedArray | try-with-resources |
| WebView | WebView 内存回收困难 | 独立进程或手动销毁 |
| 单例持有 Activity | 单例中缓存了 Activity | 传入 Application Context |

### 2.4 检测工具

| 工具 | 用途 |
|------|------|
| **LeakCanary** | 自动检测内存泄漏，开发必装 |
| **Android Profiler** | Android Studio 自带，实时监控内存 |
| **MAT** | Memory Analyzer Tool，分析 hprof 文件 |

---

## 三、Android 常用设计模式

> **重要度：⭐⭐⭐⭐** — 理解设计模式有助于读懂 Android 源码和写出可维护的代码

### 3.1 单例模式

```java
// 双重检查锁（推荐）
public class ApiManager {
    private volatile static ApiManager instance;

    private ApiManager() {}

    public static ApiManager getInstance() {
        if (instance == null) {
            synchronized (ApiManager.class) {
                if (instance == null) {
                    instance = new ApiManager();
                }
            }
        }
        return instance;
    }
}
```

> **注意**：`volatile` 关键字防止指令重排序，保证对象完全初始化后才被其他线程看到。

### 3.2 观察者模式

Android 中大量使用：`LiveData`、`BroadcastReceiver`、`OnClickListener` 都是观察者模式。

```java
// 简单的观察者实现
public interface Observer<T> {
    void onChanged(T data);
}

public class Observable<T> {
    private List<Observer<T>> observers = new CopyOnWriteArrayList<>();

    public void addObserver(Observer<T> observer) {
        observers.add(observer);
    }

    public void removeObserver(Observer<T> observer) {
        observers.remove(observer);
    }

    public void notifyObservers(T data) {
        for (Observer<T> observer : observers) {
            observer.onChanged(data);
        }
    }
}
```

### 3.3 Builder 模式

当对象有很多可选参数时，用 Builder 模式让构建过程更清晰。

```java
// Android 中随处可见
AlertDialog dialog = new AlertDialog.Builder(this)
    .setTitle("提示")
    .setMessage("确定要删除吗？")
    .setPositiveButton("确定", (d, w) -> delete())
    .setNegativeButton("取消", null)
    .create();

OkHttpClient client = new OkHttpClient.Builder()
    .connectTimeout(15, TimeUnit.SECONDS)
    .addInterceptor(loggingInterceptor)
    .build();

Notification notification = new NotificationCompat.Builder(this, CHANNEL_ID)
    .setContentTitle("新消息")
    .setContentText("你收到一条消息")
    .setSmallIcon(R.drawable.ic_notification)
    .build();
```

### 3.4 适配器模式

RecyclerView.Adapter 就是适配器模式的典型应用：将数据适配为 View 可以展示的形式。

### 3.5 工厂模式

```java
// 简单工厂
public class FragmentFactory {
    public static Fragment create(String type) {
        switch (type) {
            case "home": return new HomeFragment();
            case "profile": return new ProfileFragment();
            case "settings": return new SettingsFragment();
            default: throw new IllegalArgumentException("Unknown type: " + type);
        }
    }
}
```

---

## 四、注解（Annotation）

> **重要度：⭐⭐⭐⭐** — Android 开发大量使用注解（Retrofit、Room、Dagger/Hilt）

### 4.1 内置注解

| 注解 | 用途 |
|------|------|
| `@Override` | 标记方法覆写父类 |
| `@Deprecated` | 标记已废弃 |
| `@SuppressWarnings` | 抑制警告 |
| `@NonNull` / `@Nullable` | 标记参数/返回值是否可以为 null |

### 4.2 Android 特有注解

```java
// 资源注解：确保传入正确的资源类型
public void setTitle(@StringRes int resId) {
    textView.setText(resId);
}

// 线程注解：标记方法应该在哪个线程调用
@MainThread
public void updateUI() { }

@WorkerThread
public void loadData() { }

// IntDef：替代枚举，减少内存
@IntDef({MODE_PRIVATE, MODE_PUBLIC, MODE_PROTECTED})
@Retention(RetentionPolicy.SOURCE)
public @interface AccessMode {}

public static final int MODE_PRIVATE = 0;
public static final int MODE_PUBLIC = 1;
public static final int MODE_PROTECTED = 2;

public void setMode(@AccessMode int mode) { }
```

### 4.3 自定义注解

```java
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface LogExecutionTime {
    String value() default "";
}
```

> **Android 中注解的处理方式**：
> - 编译时处理（APT）：Room、Dagger/Hilt、ButterKnife — 生成代码，**无运行时开销**
> - 运行时处理：Retrofit — 通过反射读取注解，有少量性能开销

---

## 五、性能优化要点

> **重要度：⭐⭐⭐⭐⭐** — 初中级之间最大的差距之一

### 5.1 避免在主线程做的事

| 操作 | 推荐做法 |
|------|----------|
| 网络请求 | OkHttp/Retrofit（自动子线程） |
| 数据库查询 | Room + 后台线程 |
| 大文件读写 | 子线程 + Handler |
| 复杂计算 | 线程池 |
| JSON 解析（大数据） | 子线程 |
| Bitmap 解码 | Glide/Picasso（自动处理） |

### 5.2 内存优化

```java
// 1. 使用 SparseArray 替代 HashMap<Integer, Object>
SparseArray<String> map = new SparseArray<>();

// 2. 避免在循环中创建对象
// ❌
for (int i = 0; i < 1000; i++) {
    String s = new String("item " + i); // 每次创建新对象
}
// ✅
StringBuilder sb = new StringBuilder();
for (int i = 0; i < 1000; i++) {
    sb.setLength(0);
    sb.append("item ").append(i);
}

// 3. 使用对象池
Message msg = Message.obtain(); // 从池中获取，而非 new Message()

// 4. Bitmap 优化
BitmapFactory.Options options = new BitmapFactory.Options();
options.inSampleSize = 4; // 缩小为原图的 1/4
options.inPreferredConfig = Bitmap.Config.RGB_565; // 2字节/像素，而非 ARGB_8888 的 4字节
```

### 5.3 布局优化

| 策略 | 说明 |
|------|------|
| 减少布局层级 | 用 `ConstraintLayout` 替代多层嵌套 |
| `<merge>` 标签 | 减少多余的根布局 |
| `<include>` 标签 | 复用布局 |
| `<ViewStub>` | 延迟加载不常用的布局 |
| 避免过度绘制 | 去除不必要的背景色 |

### 5.4 RecyclerView 优化

```java
// 1. 使用 DiffUtil 而非 notifyDataSetChanged()
DiffUtil.DiffResult result = DiffUtil.calculateDiff(new MyDiffCallback(oldList, newList));
result.dispatchUpdatesTo(adapter);

// 2. 设置固定大小（如果 item 高度一致）
recyclerView.setHasFixedSize(true);

// 3. 预加载
LinearLayoutManager layoutManager = new LinearLayoutManager(this);
layoutManager.setInitialPrefetchItemCount(4);

// 4. 避免在 onBindViewHolder 中创建对象
```

---

## 六、Android 生命周期与 Java

### 6.1 生命周期感知

```java
// 使用 LifecycleObserver 自动感知生命周期
public class MyLocationListener implements DefaultLifecycleObserver {

    @Override
    public void onResume(LifecycleOwner owner) {
        startListening();
    }

    @Override
    public void onPause(LifecycleOwner owner) {
        stopListening();
    }
}

// 在 Activity 中注册
getLifecycle().addObserver(new MyLocationListener());
```

### 6.2 ViewModel 数据持久化

```java
public class UserViewModel extends ViewModel {
    private MutableLiveData<User> userData = new MutableLiveData<>();

    public LiveData<User> getUserData() {
        return userData;
    }

    public void loadUser(int userId) {
        // 在后台线程加载数据
        AppExecutors.io().execute(() -> {
            User user = repository.getUser(userId);
            userData.postValue(user); // postValue 可以在子线程调用
        });
    }
}

// Activity 中观察数据变化
viewModel.getUserData().observe(this, user -> {
    // 自动在主线程回调
    nameTextView.setText(user.getName());
});
```

---

## 七、从初级到中级的关键跨越

| 维度 | 初级 | 中级 |
|------|------|------|
| 线程 | 直接 new Thread | 线程池 + 生命周期感知 |
| 内存 | 不关注泄漏 | LeakCanary + WeakReference |
| 网络 | 能用就行 | 统一封装 + 错误处理 + 缓存 |
| 列表 | notifyDataSetChanged | DiffUtil + ViewHolder 优化 |
| 架构 | Activity 里写所有逻辑 | MVP / MVVM 分层 |
| 异步 | AsyncTask / 裸线程 | LiveData + ViewModel |
| 代码 | 能跑就行 | 可读性 + 可维护性 + 测试 |

---

## 小结 / 要点回顾

| 知识点 | 核心要义 | 重要度 |
|--------|----------|--------|
| Handler/Looper | Android 线程通信的基石 | ⭐⭐⭐⭐⭐ |
| 内存泄漏 | 静态内部类 + WeakReference + 生命周期管理 | ⭐⭐⭐⭐⭐ |
| 引用类型 | 强/软/弱/虚引用各自的回收时机 | ⭐⭐⭐⭐ |
| 设计模式 | 单例/观察者/Builder/适配器/工厂 | ⭐⭐⭐⭐ |
| 注解 | 理解编译时注解 vs 运行时注解 | ⭐⭐⭐⭐ |
| 性能优化 | 主线程不做耗时操作、内存/布局/列表优化 | ⭐⭐⭐⭐⭐ |
| 架构组件 | ViewModel + LiveData + Lifecycle | ⭐⭐⭐⭐⭐ |
