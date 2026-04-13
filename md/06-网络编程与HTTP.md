# 网络编程与 HTTP

> **Android 开发重要度：⭐⭐⭐⭐⭐**
> 几乎所有 Android 应用都需要网络通信。理解 HTTP 协议和网络编程是开发联网 App 的基础，而 OkHttp + Retrofit 是 Android 网络请求的事实标准。

---

## 一、网络基础

### 1.1 IP 地址与网关

- IP 分为**公网 IP** 和**内网 IP**（如 `192.168.x.x`、`10.x.x.x`）
- **网络号** = IP & 子网掩码。网络号相同的设备可以直接通信
- 不同网络之间通过**网关**（路由器）转发数据包

```
192.168.101.31 & 255.255.255.0 = 192.168.101.0（网络号）
```

### 1.2 TCP/IP 协议栈

| OSI 七层 | TCP/IP 四层 | 协议示例 | 说明 |
|----------|-------------|----------|------|
| 应用层 / 表示层 / 会话层 | 应用层 | HTTP、HTTPS、DNS | 应用数据 |
| 传输层 | 传输层 | TCP、UDP | 端到端通信 |
| 网络层 | IP 层 | IP、ICMP | 路由寻址 |
| 链路层 / 物理层 | 网络接口层 | Ethernet、WiFi | 物理传输 |

### 1.3 TCP vs UDP

| 特性 | TCP | UDP |
|------|-----|-----|
| 连接方式 | 面向连接（三次握手） | 无连接 |
| 可靠性 | 可靠（确认、重传） | 不可靠 |
| 速度 | 相对较慢 | 更快 |
| 适用场景 | HTTP、文件传输 | 音视频通话、游戏 |
| 传输单位 | 字节流 | 数据报 |

### 1.4 TCP 三次握手

```mermaid
sequenceDiagram
    participant C as 客户端
    participant S as 服务器
    
    C->>S: ① SYN (seq=x)
    Note left of C: SYN_SENT
    S->>C: ② SYN+ACK (seq=y, ack=x+1)
    Note right of S: SYN_RECEIVED
    C->>S: ③ ACK (ack=y+1)
    Note left of C: ESTABLISHED
    Note right of S: ESTABLISHED
```

**三次握手的目的**：双方确认各自的发送和接收能力都正常。

---

## 二、Socket 编程

### 2.1 什么是 Socket

Socket = **IP 地址 + 端口号**，是网络通信的端点。

```mermaid
graph LR
    A[App A<br>192.168.1.10:8080] <-->|Socket 连接| B[App B<br>192.168.1.20:3000]
```

- 端口范围：0 ~ 65535
- 0 ~ 1023：系统保留端口（如 80=HTTP，443=HTTPS）
- TCP 和 UDP 的端口是独立的，互不冲突

### 2.2 Socket 通信流程

```mermaid
sequenceDiagram
    participant S as 服务器
    participant C as 客户端
    
    S->>S: ServerSocket 监听端口
    C->>S: Socket 连接请求
    S->>S: accept() 接受连接
    S-->>C: 连接建立
    C->>S: 发送数据
    S->>C: 返回数据
    C->>S: 关闭连接
```

> **Android 场景**：虽然很少直接写 Socket，但理解 Socket 有助于理解 OkHttp 的连接池机制和 WebSocket 实时通信。

---

## 三、HTTP 协议

### 3.1 HTTP 请求方法

| 方法 | 用途 | 幂等性 | Android 场景 |
|------|------|--------|--------------|
| `GET` | 获取资源 | 幂等 | 拉取列表数据、搜索 |
| `POST` | 提交数据 | 非幂等 | 登录、提交表单、上传文件 |
| `PUT` | 更新资源 | 幂等 | 修改用户信息 |
| `DELETE` | 删除资源 | 幂等 | 删除订单 |
| `PATCH` | 部分更新 | 非幂等 | 修改单个字段 |

> **幂等性**：多次执行相同请求，结果不变。GET 获取数据不改变服务器状态，所以是幂等的。

### 3.2 HTTP 报文结构

**请求报文：**
```
GET /users?id=123 HTTP/1.1        ← 请求行
Host: api.example.com              ← 请求头
Authorization: Bearer xxx
Content-Type: application/json
Accept: application/json

{"name": "Bob"}                    ← 请求体（GET 通常没有）
```

**响应报文：**
```
HTTP/1.1 200 OK                    ← 状态行
Content-Type: application/json
Set-Cookie: session_id=abc123

{"id": 123, "name": "Bob"}        ← 响应体
```

### 3.3 常见请求头

| 头字段 | 说明 | 示例 |
|--------|------|------|
| `Host` | 目标主机 | `api.example.com` |
| `Content-Type` | 请求体格式 | `application/json` |
| `Authorization` | 认证信息 | `Bearer eyJhbGci...` |
| `Accept` | 期望的响应格式 | `application/json` |
| `User-Agent` | 客户端标识 | `MyApp/1.0 Android/12` |
| `Cache-Control` | 缓存策略 | `no-cache` |

### 3.4 HTTP 状态码

| 分类 | 范围 | 含义 | 常见状态码 |
|------|------|------|------------|
| 1xx | 100-199 | 信息性 | 100 Continue |
| 2xx | 200-299 | 成功 | **200 OK**、201 Created、204 No Content |
| 3xx | 300-399 | 重定向 | 301 永久、302 临时、304 Not Modified |
| 4xx | 400-499 | 客户端错误 | **400 Bad Request**、**401 Unauthorized**、**403 Forbidden**、**404 Not Found** |
| 5xx | 500-599 | 服务器错误 | **500 Internal Server Error**、502 Bad Gateway、503 Service Unavailable |

> **Android 实践**：在网络请求的回调中，先判断 `response.isSuccessful()`（即 2xx），再解析数据。非 2xx 的情况要做好错误处理和用户提示。

---

## 四、HTTPS

### 4.1 为什么需要 HTTPS

- **加密传输**：防止数据被窃听
- **身份验证**：防止中间人攻击
- **完整性保护**：防止数据被篡改

### 4.2 HTTPS 握手流程

```mermaid
sequenceDiagram
    participant C as 客户端
    participant S as 服务器

    C->>S: ① ClientHello（支持的加密算法）
    S->>C: ② ServerHello + SSL 证书（含公钥）
    C->>C: ③ 验证证书有效性
    C->>S: ④ 用公钥加密随机数（预主密钥）
    S->>S: ⑤ 用私钥解密得到预主密钥
    Note over C,S: 双方用预主密钥生成对称密钥
    C<-->S: ⑥ 后续用对称加密通信
```

| 阶段 | 加密方式 | 原因 |
|------|----------|------|
| 握手阶段 | 非对称加密 | 安全交换密钥 |
| 数据传输 | 对称加密 | 性能高 |

### 4.3 HTTP vs HTTPS

| 特性 | HTTP | HTTPS |
|------|------|-------|
| 安全性 | 明文传输 | SSL/TLS 加密 |
| 默认端口 | 80 | 443 |
| 性能 | 较快 | 略慢（现代硬件差距很小） |
| 证书 | 不需要 | 需要 SSL 证书 |

> **Android 实践**：Android 9（API 28）开始默认禁止 HTTP 明文流量。如果需要访问 HTTP 接口，需要在 `AndroidManifest.xml` 中配置 `android:usesCleartextTraffic="true"` 或使用网络安全配置文件。

---

## 五、OkHttp（Android 网络基石）

OkHttp 是 Android 上最广泛使用的 HTTP 客户端库，支持同步和异步请求。

### 5.1 GET 请求

```java
// 同步（必须在子线程中调用）
OkHttpClient client = new OkHttpClient();
Request request = new Request.Builder()
    .url("https://api.example.com/users")
    .build();

try (Response response = client.newCall(request).execute()) {
    if (response.isSuccessful()) {
        String body = response.body().string();
    }
}

// 异步（回调在子线程中执行）
client.newCall(request).enqueue(new Callback() {
    @Override
    public void onFailure(Call call, IOException e) {
        e.printStackTrace();
    }

    @Override
    public void onResponse(Call call, Response response) throws IOException {
        if (response.isSuccessful()) {
            String body = response.body().string();
            // 注意：这里是子线程，更新 UI 需要切换到主线程
            runOnUiThread(() -> textView.setText(body));
        }
    }
});
```

### 5.2 POST 请求

```java
MediaType JSON = MediaType.get("application/json; charset=utf-8");

String json = "{\"name\":\"Bob\", \"age\":24}";
RequestBody body = RequestBody.create(json, JSON);

Request request = new Request.Builder()
    .url("https://api.example.com/users")
    .post(body)
    .build();

try (Response response = client.newCall(request).execute()) {
    String result = response.body().string();
}
```

### 5.3 OkHttp 核心特性

| 特性 | 说明 |
|------|------|
| 连接池 | 复用 TCP 连接，减少握手开销 |
| 缓存 | 支持 HTTP 缓存机制 |
| 拦截器 | 可添加日志、认证、重试等拦截器 |
| GZIP 压缩 | 自动处理 |
| 重定向 | 自动跟随 |

```java
// 配置 OkHttpClient
OkHttpClient client = new OkHttpClient.Builder()
    .connectTimeout(15, TimeUnit.SECONDS)
    .readTimeout(15, TimeUnit.SECONDS)
    .writeTimeout(15, TimeUnit.SECONDS)
    .addInterceptor(new HttpLoggingInterceptor()) // 日志拦截器
    .build();
```

---

## 六、Retrofit（Android 网络请求首选）

Retrofit 是对 OkHttp 的封装，通过**注解 + 接口**的方式声明 API，将 HTTP 请求转化为 Java 方法调用。

### 6.1 基本使用三步走

**第一步：定义 API 接口**

```java
public interface UserApi {
    @GET("users/{id}")
    Call<User> getUser(@Path("id") int userId);

    @GET("users")
    Call<List<User>> getUsers(@Query("page") int page, @Query("size") int size);

    @POST("users")
    Call<User> createUser(@Body User user);

    @PUT("users/{id}")
    Call<User> updateUser(@Path("id") int userId, @Body User user);

    @DELETE("users/{id}")
    Call<Void> deleteUser(@Path("id") int userId);

    @Multipart
    @POST("upload")
    Call<ResponseBody> uploadFile(@Part MultipartBody.Part file);
}
```

**第二步：创建 Retrofit 实例**

```java
Retrofit retrofit = new Retrofit.Builder()
    .baseUrl("https://api.example.com/")
    .addConverterFactory(GsonConverterFactory.create()) // JSON 转换
    .client(okHttpClient) // 自定义的 OkHttpClient
    .build();

UserApi api = retrofit.create(UserApi.class);
```

**第三步：发起请求**

```java
// 同步调用
Response<User> response = api.getUser(123).execute();
if (response.isSuccessful()) {
    User user = response.body();
}

// 异步调用
api.getUser(123).enqueue(new retrofit2.Callback<User>() {
    @Override
    public void onResponse(Call<User> call, Response<User> response) {
        if (response.isSuccessful()) {
            User user = response.body();
            // Retrofit 的 onResponse 默认在主线程（Android 环境下）
        }
    }

    @Override
    public void onFailure(Call<User> call, Throwable t) {
        t.printStackTrace();
    }
});
```

### 6.2 Retrofit 注解速查

| 注解 | 用途 | 示例 |
|------|------|------|
| `@GET` / `@POST` / `@PUT` / `@DELETE` | HTTP 方法 | `@GET("users")` |
| `@Path` | URL 路径参数 | `@Path("id") int id` |
| `@Query` | URL 查询参数 | `@Query("page") int page` |
| `@Body` | 请求体 | `@Body User user` |
| `@Header` | 请求头 | `@Header("Token") String token` |
| `@Headers` | 固定请求头 | `@Headers("Accept: application/json")` |
| `@Field` | 表单字段 | 需配合 `@FormUrlEncoded` |
| `@Part` | 文件上传 | 需配合 `@Multipart` |

### 6.3 Retrofit 工作原理

```mermaid
graph LR
    A[接口定义<br>UserApi] -->|动态代理| B[Retrofit]
    B -->|构建请求| C[OkHttp]
    C -->|网络请求| D[服务器]
    D -->|响应| C
    C -->|原始数据| B
    B -->|Gson 转换| E[Java 对象]
```

Retrofit 底层用**动态代理**把接口方法调用转化为 HTTP 请求（这就是前面学的反射和动态代理的实际应用）。

---

## 七、Android 网络请求最佳实践

### 7.1 统一网络层封装

```java
public class ApiClient {
    private static final String BASE_URL = "https://api.example.com/";
    private static Retrofit retrofit;

    public static Retrofit getInstance() {
        if (retrofit == null) {
            OkHttpClient client = new OkHttpClient.Builder()
                .connectTimeout(15, TimeUnit.SECONDS)
                .readTimeout(15, TimeUnit.SECONDS)
                .addInterceptor(chain -> {
                    Request original = chain.request();
                    Request request = original.newBuilder()
                        .header("Authorization", "Bearer " + TokenManager.getToken())
                        .build();
                    return chain.proceed(request);
                })
                .build();

            retrofit = new Retrofit.Builder()
                .baseUrl(BASE_URL)
                .client(client)
                .addConverterFactory(GsonConverterFactory.create())
                .build();
        }
        return retrofit;
    }
}
```

### 7.2 错误处理

```java
api.getUser(123).enqueue(new Callback<User>() {
    @Override
    public void onResponse(Call<User> call, Response<User> response) {
        if (response.isSuccessful() && response.body() != null) {
            handleSuccess(response.body());
        } else {
            handleHttpError(response.code(), response.message());
        }
    }

    @Override
    public void onFailure(Call<User> call, Throwable t) {
        if (t instanceof IOException) {
            handleNetworkError(); // 网络异常
        } else {
            handleUnexpectedError(t); // 其他异常
        }
    }
});
```

### 7.3 注意事项

| 注意项 | 说明 |
|--------|------|
| 主线程限制 | 不能在主线程执行网络请求 |
| 权限 | 需要 `<uses-permission android:name="android.permission.INTERNET"/>` |
| HTTPS | Android 9+ 默认禁止 HTTP 明文 |
| 生命周期 | Activity 销毁后取消未完成的请求，避免内存泄漏 |
| 重试策略 | 网络不稳定时需要重试机制 |
| 缓存 | 合理使用 OkHttp 缓存减少请求 |

---

## 八、补充：RMI 远程方法调用（了解即可）

RMI 允许在不同 JVM 上像调用本地方法一样调用远程对象的方法。

> **Android 开发中几乎不使用 RMI**。Android 的跨进程通信使用 **AIDL + Binder** 机制，而非 RMI。了解 RMI 概念有助于理解"远程调用"的思想。

---

## 小结 / 要点回顾

| 知识点 | 核心要义 | Android 使用频率 |
|--------|----------|------------------|
| TCP/UDP 区别 | TCP 可靠有连接，UDP 快但不可靠 | ⭐⭐⭐（理解即可） |
| HTTP 方法与状态码 | GET/POST/PUT/DELETE，2xx/4xx/5xx | ⭐⭐⭐⭐⭐ |
| HTTPS 原理 | 非对称加密交换密钥 + 对称加密传输 | ⭐⭐⭐⭐（理解即可） |
| OkHttp | Android HTTP 基石，连接池、拦截器 | ⭐⭐⭐⭐⭐ |
| Retrofit | 注解驱动的 API 声明，最佳实践 | ⭐⭐⭐⭐⭐ |
| 网络安全 | HTTPS、Token 认证、证书校验 | ⭐⭐⭐⭐ |
