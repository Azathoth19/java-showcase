# 生成《企业 Java 开发常用代码速查手册》.docx（离线构建 OOXML）
$ErrorActionPreference = 'Stop'

function Esc([string]$s) {
  return $s.Replace('&','&amp;').Replace('<','&lt;').Replace('>','&gt;')
}

function Para([string]$text,[int]$sz=21,[bool]$bold=$false,[string]$color='',[string]$align='',[int]$indent=0,[int]$after=80,[bool]$border=$false) {
  $rpr = ''
  if ($bold) { $rpr += '<w:b/>' }
  if ($color) { $rpr += ('<w:color w:val="{0}"/>' -f $color) }
  $rpr += ('<w:sz w:val="{0}"/><w:szCs w:val="{0}"/>' -f $sz)
  $ppr = ''
  if ($align) { $ppr += ('<w:jc w:val="{0}"/>' -f $align) }
  if ($indent -gt 0) { $ppr += ('<w:ind w:left="{0}"/>' -f $indent) }
  if ($border) { $ppr += '<w:pBdr><w:bottom w:val="single" w:sz="6" w:space="1" w:color="2E74B5"/></w:pBdr>' }
  if ($after -ge 0) { $ppr += ('<w:spacing w:after="{0}"/>' -f $after) }
  $pprXml = ''
  if ($ppr) { $pprXml = '<w:pPr>' + $ppr + '</w:pPr>' }
  return '<w:p>' + $pprXml + '<w:r><w:rPr>' + $rpr + '</w:rPr><w:t xml:space="preserve">' + (Esc $text) + '</w:t></w:r></w:p>'
}

function Section([string]$text) { return (Para $text -sz 26 -bold $true -color '2E74B5' -border $true -after 80) }
function Desc([string]$text) { return (Para $text -sz 21 -color '404040' -after 40) }
function Cap([string]$text) { return (Para $text -sz 20 -bold $true -color '1F4E79' -after 20) }

# 代码块：等宽字体 + 浅灰底，逐行渲染
function Code([string]$codeText) {
  $lines = $codeText -split "`r?`n"
  $xml = ''
  $n = $lines.Count
  for ($i = 0; $i -lt $n; $i++) {
    $before = 0; $after = 0
    if ($i -eq 0) { $before = 60 }
    if ($i -eq ($n - 1)) { $after = 140 }
    $esc = Esc $lines[$i]
    if ($esc -eq '') { $esc = ' ' }
    $xml += '<w:p><w:pPr><w:shd w:val="clear" w:color="auto" w:fill="F5F5F5"/><w:spacing w:before="' + $before + '" w:after="' + $after + '"/></w:pPr>' +
      '<w:r><w:rPr><w:rFonts w:ascii="Consolas" w:hAnsi="Consolas" w:eastAsia="微软雅黑"/><w:sz w:val="18"/><w:szCs w:val="18"/></w:rPr>' +
      '<w:t xml:space="preserve">' + $esc + '</w:t></w:r></w:p>'
  }
  return $xml
}

# ================= 正文 =================
$body = ''
$body += (Para '企业 Java 开发常用代码速查手册' -sz 32 -bold $true -color '1F4E79' -align 'center' -after 30)
$body += (Para 'Spring Boot · MyBatis · Redis · Stream · 并发 · 设计模式 · SQL 优化' -sz 20 -color '808080' -align 'center' -after 30)
$body += (Para '（代码均为可直接套用的模板 · 标注 ★ 为面试高频点）' -sz 18 -color 'A6A6A6' -align 'center' -after 100)

$body += '<w:p><w:pPr><w:pBdr><w:bottom w:val="single" w:sz="6" w:space="1" w:color="D9D9D9"/></w:pBdr><w:spacing w:after="120"/></w:pPr></w:p>'

# ---------- 1 字符串 ----------
$body += (Section '一、字符串判空与处理')
$body += (Desc '判断字符串是否为空/空白，推荐用 Spring 的 StringUtils 或 JDK11 的 isBlank()。')
$body += (Code @'
// 判断非空（null / "" / "   " 都视为空）
if (StringUtils.hasText(name)) {
    // 业务逻辑
}

// JDK 11+ 原生写法
if (name != null && !name.isBlank()) {
    // 业务逻辑
}

// 常用：去空格、判前缀后缀、拼接
String s = raw.trim();
if (s.startsWith("ORDER")) { ... }
String key = String.join(":", "user", String.valueOf(id));   // user:1001
'@)

# ---------- 2 BigDecimal ----------
$body += (Section '二、金额计算：BigDecimal ★')
$body += (Desc '金额绝不能用 double（会丢精度），必须用 BigDecimal；构造用字符串或 valueOf。')
$body += (Code @'
BigDecimal price = new BigDecimal("19.90");    // 用字符串构造，别用 new BigDecimal(double)
BigDecimal num   = BigDecimal.valueOf(19.9);   // 或 valueOf

BigDecimal total = price.multiply(new BigDecimal("3"));                          // 乘
BigDecimal avg   = total.divide(new BigDecimal("3"), 2, RoundingMode.HALF_UP);   // 除，保留2位，四舍五入
BigDecimal sum   = price.add(new BigDecimal("0.1"));                             // 加
BigDecimal diff  = price.subtract(new BigDecimal("1"));                          // 减

// 比较：必须用 compareTo，不能用 == 或 equals（equals 还比较精度）
if (price.compareTo(BigDecimal.ZERO) > 0) { /* 大于 0 */ }

// 保留两位小数
BigDecimal fmt = price.setScale(2, RoundingMode.HALF_UP);
'@)

# ---------- 3 时间 ----------
$body += (Section '三、日期时间 LocalDateTime ★')
$body += (Desc 'JDK8 起用 java.time 包替代 Date/SimpleDateFormat（线程安全、API 清晰）。')
$body += (Code @'
LocalDateTime now = LocalDateTime.now();
String str = now.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));

// 字符串 -> 时间
LocalDateTime dt = LocalDateTime.parse("2024-01-01 10:00:00",
        DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));

// 计算
LocalDateTime tomorrow = now.plusDays(1);                    // 加一天
long days = ChronoUnit.DAYS.between(dt, now);                // 相差天数

// 时间戳互转
long ts = now.toInstant(ZoneOffset.ofHours(8)).toEpochMilli();  // 毫秒时间戳
LocalDateTime fromTs = LocalDateTime.ofInstant(Instant.ofEpochMilli(ts), ZoneOffset.ofHours(8));
'@)

# ---------- 4 集合与Stream ----------
$body += (Section '四、集合与 Stream 流 ★')
$body += (Desc 'Stream 是 Java8 核心特性，日常过滤/分组/求和几乎必用。')
$body += (Code @'
// 过滤 + 排序 + 收集
List<User> adults = users.stream()
        .filter(u -> u.getAge() >= 18)
        .sorted(Comparator.comparing(User::getAge).reversed())
        .collect(Collectors.toList());

// 提取某字段为新集合
List<String> names = users.stream().map(User::getName).collect(Collectors.toList());

// 按字段分组
Map<String, List<User>> byCity = users.stream()
        .collect(Collectors.groupingBy(User::getCity));

// 求和 / 去重 / 计数
int total = orders.stream().mapToInt(Order::getAmount).sum();
List<String> distinct = list.stream().distinct().collect(Collectors.toList());
long cnt = list.stream().filter(x -> x > 0).count();

// List 转 Map（key 可能重复时用 merge 兜底）
Map<Long, User> map = users.stream()
        .collect(Collectors.toMap(User::getId, u -> u, (a, b) -> a));

// 集合判空遍历
if (CollectionUtils.isEmpty(list)) { return; }
list.forEach(System.out::println);
map.forEach((k, v) -> System.out.println(k + "=" + v));
'@)

# ---------- 5 JSON ----------
$body += (Section '五、JSON 处理（Jackson）')
$body += (Desc 'Spring Boot 默认集成 Jackson，对象与 JSON 互转用 ObjectMapper。')
$body += (Code @'
ObjectMapper mapper = new ObjectMapper();

// 对象 -> JSON
String json = mapper.writeValueAsString(user);

// JSON -> 对象
User user = mapper.readValue(json, User.class);

// JSON -> List
List<User> list = mapper.readValue(json, new TypeReference<List<User>>() {});

// JSON -> Map
Map<String, Object> map = mapper.readValue(json, new TypeReference<Map<String, Object>>() {});
'@)

# ---------- 6 Spring Boot ----------
$body += (Section '六、Spring Boot：Controller / 校验 / 异常 ★')
$body += (Desc '企业接口三件套：统一返回结构 + 参数校验 + 全局异常处理。')
$body += (Code @'
// 统一返回结构
public class Result<T> {
    private int code;
    private String message;
    private T data;
    // 构造方法 + getter/setter
    public static <T> Result<T> ok(T data) { return new Result<>(200, "success", data); }
    public static <T> Result<T> fail(int code, String msg) { return new Result<>(code, msg, null); }
}

// Controller
@RestController
@RequestMapping("/api/user")
public class UserController {
    @GetMapping("/{id}")
    public Result<User> get(@PathVariable Long id) {
        return Result.ok(userService.getById(id));
    }

    @PostMapping
    public Result<Void> add(@RequestBody @Valid UserDTO dto) {
        userService.add(dto);
        return Result.ok(null);
    }
}

// 参数校验（DTO 上标注解）
public class UserDTO {
    @NotBlank(message = "用户名不能为空")
    private String username;
    @NotNull(message = "年龄不能为空")
    @Min(value = 1, message = "年龄必须大于0")
    private Integer age;
}

// 全局异常处理
@RestControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(BusinessException.class)
    public Result<Void> handleBiz(BusinessException e) {
        return Result.fail(e.getCode(), e.getMessage());
    }
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public Result<Void> handleValid(MethodArgumentNotValidException e) {
        String msg = e.getBindingResult().getFieldError().getDefaultMessage();
        return Result.fail(400, msg);
    }
}
'@)

# ---------- 7 MyBatis ----------
$body += (Section '七、MyBatis：SQL / 分页 / 批量 / 事务 ★')
$body += (Desc '企业中 MyBatis 最常用：注解 SQL、分页、批量插入、事务回滚。')
$body += (Code @'
// Mapper 接口 + 注解 SQL（#{} 预编译，防注入）
@Mapper
public interface UserMapper {
    @Select("SELECT * FROM sys_user WHERE id = #{id}")
    User getById(@Param("id") Long id);

    @Update("UPDATE sys_user SET nickname = #{nickname} WHERE id = #{id}")
    int updateNickname(User user);

    // 分页：LIMIT offset, size
    @Select("SELECT * FROM sys_user ORDER BY id LIMIT #{offset}, #{size}")
    List<User> selectPage(@Param("offset") int offset, @Param("size") int size);
    @Select("SELECT COUNT(1) FROM sys_user")
    long count();

    // 批量插入（<script> 动态拼接）
    @Insert("<script>" +
            "INSERT INTO sys_user(username, age) VALUES " +
            "<foreach collection='list' item='u' separator=','>" +
            "(#{u.username}, #{u.age})" +
            "</foreach>" +
            "</script>")
    int batchInsert(@Param("list") List<User> list);
}

// 事务：异常回滚（rollbackFor = Exception.class 才能回滚受检异常）
@Transactional(rollbackFor = Exception.class)
public void createOrder(OrderDTO dto) {
    orderMapper.insert(order);
    stockMapper.deduct(order.getGoodsId());
}
'@)

# ---------- 8 Redis ----------
$body += (Section '八、Redis：缓存 / 分布式锁 / 计数器 ★')
$body += (Desc 'Redis 三大高频用途：缓存、分布式锁、计数（限流）。')
$body += (Code @'
// 1. 缓存读写（设置过期时间）
stringRedisTemplate.opsForValue().set("user:" + id, json, 30, TimeUnit.MINUTES);
String json = stringRedisTemplate.opsForValue().get("user:" + id);

// 2. 分布式锁：SET NX EX（原子加锁 + 过期防死锁）
String token = UUID.randomUUID().toString();
Boolean locked = stringRedisTemplate.opsForValue()
        .setIfAbsent("lock:order:" + id, token, 10, TimeUnit.SECONDS);
if (Boolean.TRUE.equals(locked)) {
    try {
        // 业务逻辑
    } finally {
        // 释放锁：生产上用 Lua 先比较 value 再删，防止误删别人的锁
        stringRedisTemplate.delete("lock:order:" + id);
    }
}

// 3. 计数器 / 限流（INCR + 过期）
Long count = stringRedisTemplate.opsForValue().increment("counter:" + id);
if (count == 1) {
    stringRedisTemplate.expire("counter:" + id, 60, TimeUnit.SECONDS);
}
'@)

# ---------- 9 并发 ----------
$body += (Section '九、并发与异步：线程池 / CompletableFuture ★')
$body += (Desc '线程池务必手动 new ThreadPoolExecutor，不要用 Executors 快捷方法（队列无限会 OOM）。')
$body += (Code @'
// 线程池
ThreadPoolExecutor pool = new ThreadPoolExecutor(
        4,                                // 核心线程数
        10,                               // 最大线程数
        60, TimeUnit.SECONDS,             // 空闲线程存活时间
        new LinkedBlockingQueue<>(1000),  // 有界队列，防止无限堆积
        new ThreadPoolExecutor.CallerRunsPolicy()); // 拒绝策略：交给调用线程执行

// 异步编排 CompletableFuture
CompletableFuture<String> f = CompletableFuture.supplyAsync(() -> doWork(), pool);
f.thenAccept(result -> System.out.println(result));   // 非阻塞回调
f.exceptionally(e -> { log.error("异步失败", e); return null; }); // 异常兜底
'@)

# ---------- 10 设计模式 ----------
$body += (Section '十、常用设计模式（企业实战）★')
$body += (Desc '面试必问，日常最常用：单例、工厂、策略。')
$body += (Code @'
// 单例：枚举（最安全，天然防反射/反序列化破坏）
public enum Singleton {
    INSTANCE;
    public void doSomething() { }
}

// 工厂：把创建逻辑收敛到一处
public class PayFactory {
    public static PayChannel create(String type) {
        switch (type) {
            case "wechat": return new WeChatPay();
            case "alipay":  return new Alipay();
            default: throw new IllegalArgumentException("不支持的类型: " + type);
        }
    }
}

// 策略：把可替换算法封装，消除 if-else
public interface DiscountStrategy { double discount(double price); }
public class VipStrategy implements DiscountStrategy {
    public double discount(double price) { return price * 0.8; }
}
'@)

# ---------- 11 异常与日志 ----------
$body += (Section '十一、异常、日志与安全 ★')
$body += (Desc '自定义业务异常 + 日志占位符 + 防注入/敏感信息。')
$body += (Code @'
// 自定义业务异常
public class BusinessException extends RuntimeException {
    private final int code;
    public BusinessException(int code, String message) {
        super(message);
        this.code = code;
    }
    public int getCode() { return code; }
}

// 日志：用 {} 占位符，不要用字符串拼接
private static final Logger log = LoggerFactory.getLogger(Xxx.class);
log.info("下单成功, orderId={}, userId={}", orderId, userId);
log.error("下单失败, orderId={}", orderId, e);  // 异常放最后，打印堆栈

// 防 SQL 注入：#{} 预编译安全；${} 会拼接，严禁拼用户输入
@Select("SELECT * FROM sys_user WHERE username = #{username}")  // 安全
// @Select("... WHERE username = '${username}'")                // 危险！

// 敏感信息：密码生产用 BCrypt 加密，不存明文、不用 MD5；配置走环境变量，不硬编码
'@)

# ---------- 12 SQL优化 ----------
$body += (Section '十二、SQL 优化与并发控制 ★')
$body += (Desc '数据库面试核心：索引、深分页优化、乐观锁防超卖。')
$body += (Code @'
-- 1. 索引：where/order by 字段建索引；联合索引遵循最左前缀
CREATE INDEX idx_user_city ON sys_user(city, status);

-- 2. 深分页优化：offset 很大时先查主键再回表（延迟关联）
SELECT * FROM sys_user u
JOIN (SELECT id FROM sys_user ORDER BY id LIMIT 100000, 20) t ON u.id = t.id;

-- 3. 乐观锁防超卖（version 条件更新）
UPDATE goods SET stock = stock - 1, version = version + 1
WHERE id = 1001 AND stock > 0 AND version = 3;
-- 影响行数 = 1 成功；= 0 说明库存不足或版本冲突，需重试
'@)

# ================= 组装 OOXML =================
$contentTypes = @"
<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<Types xmlns="http://schemas.openxmlformats.org/package/2006/content-types">
<Default Extension="rels" ContentType="application/vnd.openxmlformats-package.relationships+xml"/>
<Default Extension="xml" ContentType="application/xml"/>
<Override PartName="/word/document.xml" ContentType="application/vnd.openxmlformats-officedocument.wordprocessingml.document.main+xml"/>
<Override PartName="/word/styles.xml" ContentType="application/vnd.openxmlformats-officedocument.wordprocessingml.styles+xml"/>
</Types>
"@

$rootRels = @"
<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships">
<Relationship Id="rId1" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/officeDocument" Target="word/document.xml"/>
</Relationships>
"@

$docRels = @"
<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships">
<Relationship Id="rId1" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/styles" Target="styles.xml"/>
</Relationships>
"@

$styles = @"
<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<w:styles xmlns:w="http://schemas.openxmlformats.org/wordprocessingml/2006/main">
<w:docDefaults><w:rPrDefault><w:rPr>
<w:rFonts w:ascii="Calibri" w:hAnsi="Calibri" w:eastAsia="微软雅黑" w:cs="Times New Roman"/>
<w:sz w:val="21"/><w:szCs w:val="21"/>
</w:rPr></w:rPrDefault></w:docDefaults>
</w:styles>
"@

$document = @"
<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<w:document xmlns:w="http://schemas.openxmlformats.org/wordprocessingml/2006/main">
<w:body>
$body
<w:sectPr><w:pgSz w:w="11906" w:h="16838"/><w:pgMar w:top="1134" w:right="1134" w:bottom="1134" w:left="1134" w:header="720" w:footer="720" w:gutter="0"/></w:sectPr>
</w:body>
</w:document>
"@

$out = 'E:\Dream\other\java-showcase\企业Java常用代码速查手册.docx'
if (Test-Path -LiteralPath $out) { Remove-Item -LiteralPath $out -Force }

Add-Type -AssemblyName System.IO.Compression
Add-Type -AssemblyName System.IO.Compression.FileSystem

$fs = [System.IO.File]::Open($out, [System.IO.FileMode]::Create)
$zip = New-Object System.IO.Compression.ZipArchive($fs, [System.IO.Compression.ZipArchiveMode]::Create)

function AddZipEntry($archive, [string]$name, [string]$content) {
  $entry = $archive.CreateEntry($name)
  $s = $entry.Open()
  $bytes = [System.Text.Encoding]::UTF8.GetBytes($content)
  $s.Write($bytes, 0, $bytes.Length)
  $s.Close()
}

AddZipEntry $zip '[Content_Types].xml' $contentTypes
AddZipEntry $zip '_rels/.rels' $rootRels
AddZipEntry $zip 'word/document.xml' $document
AddZipEntry $zip 'word/styles.xml' $styles
AddZipEntry $zip 'word/_rels/document.xml.rels' $docRels

$zip.Dispose()
$fs.Close()

Write-Output "BUILT=$out"

$desktop = [Environment]::GetFolderPath('Desktop')
if (-not $desktop) { $desktop = Join-Path $env:USERPROFILE 'Desktop' }
Write-Output "DESKTOP=$desktop"
if ($desktop -and (Test-Path -LiteralPath $desktop)) {
  try {
    Copy-Item -LiteralPath $out -Destination (Join-Path $desktop '企业Java常用代码速查手册.docx') -Force
    Write-Output 'DESKTOP_COPY=OK'
  } catch {
    Write-Output ("DESKTOP_COPY=FAIL: " + $_.Exception.Message)
  }
} else {
  Write-Output 'DESKTOP_COPY=FAIL: desktop path not found'
}
