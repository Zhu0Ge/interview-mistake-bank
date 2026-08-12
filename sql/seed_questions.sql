-- =====================================================
-- 批量扩充题目（AI 生成 + 人工抽检）
-- 导入方式：docker cp 进 MySQL 容器后执行，见 docs/部署文档.md
-- 不指定 id，由 AUTO_INCREMENT 分配（从 27 开始）
-- =====================================================
USE interview_mistake_bank;
SET NAMES utf8mb4;

-- ============ Java 模块（module_id=1）============
INSERT INTO t_question (module_id, type, stem, options, answer, analysis, difficulty) VALUES
(1, 2, 'Java 中 == 比较引用类型时，比较的是两个对象的引用地址是否相同。', NULL, 'T', '== 对基本类型比较值，对引用类型比较引用地址是否指向同一个对象；比较内容要用 equals()。', 1),
(1, 1, '关于 String、StringBuilder、StringBuffer 的说法，正确的是？', '{"A":"String 可变，拼接效率最高","B":"StringBuilder 线程安全","C":"StringBuffer 的方法使用 synchronized 修饰，线程安全","D":"三者性能相同"}', 'C', 'String 不可变；StringBuilder 线程不安全但效率高；StringBuffer 加 synchronized 线程安全。单线程拼接首选 StringBuilder。', 1),
(1, 1, '线程池中的任务队列已满且没有空闲线程时，再提交任务会触发什么机制？', '{"A":"任务丢失","B":"抛出拒绝异常或执行拒绝策略","C":"自动扩容线程池","D":"任务排队等待直到永远"}', 'B', '线程池达到 最大线程数 且 队列已满 时，会触发饱和策略，默认 AbortPolicy 抛出 RejectedExecutionException。', 2),
(1, 1, 'synchronized 锁的可重入性体现在哪里？', '{"A":"同一线程可以重复获取同一把锁","B":"不同线程可以同时获取锁","C":"锁只能获取一次","D":"锁会自动升级"}', 'A', '可重入锁：同一线程已持有锁时再次进入 synchronized 代码块不会死锁，因为锁对象中记录了持有线程与重入计数。', 2),
(1, 1, 'Java 8 中 ConcurrentHashMap 的锁粒度是？', '{"A":"整张表一把锁","B":"按段加锁 Segment","C":"CAS + synchronized 锁桶的头节点","D":"完全无锁"}', 'C', 'JDK8 抛弃分段锁，采用 CAS + synchronized 只锁桶（链表/红黑树）的头节点，并发度更高、内存占用更低。', 2),
(1, 2, '下列哪些不属于 GC Roots：局部变量表中的引用、静态变量、常量、数据库连接。', NULL, 'F', '局部变量表引用、静态变量、常量（静态常量池）都是 GC Roots；数据库连接对象只要被引用链可达，也是可达对象，但"连接"本身不是 Roots 类别，题干描述有误。', 3),
(1, 1, '重写 equals() 方法后，如果不重写 hashCode() 可能带来什么问题？', '{"A":"编译报错","B":"相等对象 hashCode 不同，导致 HashMap/HashSet 中无法正确查找","C":"equals 判断失效","D":"没有任何影响"}', 'B', 'HashMap 先按 hashCode 定位桶，equals 相等的对象若 hashCode 不同会落入不同桶，get 时就找不到，违反 hashCode 约定。', 2),
(1, 1, '以下哪个异常属于受检异常（Checked Exception）？', '{"A":"NullPointerException","B":"IOException","C":"ArrayIndexOutOfBoundsException","D":"ClassCastException"}', 'B', '受检异常必须显式捕获或抛出，常见有 IOException、SQLException；NPE、越界、类型转换属于运行时异常。', 1),
(1, 1, 'ArrayList 默认扩容为原来的多少倍？', '{"A":"1.5 倍","B":"2 倍","C":"1.25 倍","D":"3 倍"}', 'A', 'ArrayList 扩容时新容量 = 旧容量 + 旧容量右移一位，即 1.5 倍；初始容量为 10（无参构造）。', 2),
(1, 2, '局部变量中的基本数据类型，其值存储在虚拟机栈的局部变量表中。', NULL, 'T', '栈帧包含局部变量表，方法内的基本类型局部变量保存在其中；引用类型的引用地址也在局部变量表，对象本身在堆上。', 1),
(1, 3, '以下哪些属于 JVM 线程私有的内存区域？', '{"A":"虚拟机栈","B":"本地方法栈","C":"堆","D":"程序计数器"}', 'ABD', '线程私有：虚拟机栈、本地方法栈、程序计数器；线程共享：堆、方法区（含运行时常量池）。', 2),
(1, 1, 'final 修饰的成员变量，下列说法正确的是？', '{"A":"值可以在构造方法中初始化，之后不可修改","B":"值可以在任意方法中修改","C":"只能赋值为基本类型","D":"final 类可以被继承"}', 'A', 'final 成员变量在声明或构造方法中完成初始化后不可再赋值；final 类不可继承；final 可修饰引用类型（引用不可变，指向的对象内容可变）。', 2);

-- ============ MySQL 模块（module_id=2）============
INSERT INTO t_question (module_id, type, stem, options, answer, analysis, difficulty) VALUES
(2, 1, '对索引列使用函数或进行隐式类型转换，会导致什么结果？', '{"A":"索引仍然生效","B":"索引失效，转为全表扫描","C":"只使用部分索引","D":"MySQL 报错"}', 'B', '对索引列做函数运算、隐式类型转换、前模糊 LIKE 等操作会使索引失效，优化器改走全表扫描。', 1),
(2, 2, 'InnoDB 的主键索引是聚簇索引，叶子节点存放整行数据。', NULL, 'T', '聚簇索引的叶子节点直接存整行记录；二级索引叶子节点存主键值，查非索引列时需要回表。', 1),
(2, 1, '哪个隔离级别下会出现脏读？', '{"A":"读未提交","B":"读已提交","C":"可重复读","D":"串行化"}', 'A', '读未提交允许读到其他事务未提交的数据，产生脏读；读已提交及以上都能避免脏读。', 1),
(2, 1, '关于 LIKE 模糊查询使用索引，下列说法正确的是？', '{"A":"LIKE %abc% 一定能用索引","B":"LIKE abc% 可以用索引","C":"LIKE %abc 可以用索引","D":"LIKE 都不能用索引"}', 'B', '前模糊（%abc）无法利用索引的 B+ 树有序性；后缀匹配（abc%）可以使用索引。', 2),
(2, 2, 'MySQL 中 utf8mb4 是完整的 UTF-8 编码，可以存储 emoji 等 4 字节字符。', NULL, 'T', 'utf8mb4 是 MySQL 的完整 UTF-8 实现，支持 4 字节字符；utf8 实际最多 3 字节，无法存 emoji。', 1),
(2, 3, '以下哪些情况会导致索引失效？', '{"A":"对索引列使用函数或运算","B":"隐式类型转换","C":"前模糊查询 LIKE %xx","D":"WHERE 条件使用 OR 连接非索引列"}', 'ABCD', '函数运算、隐式类型转换、前模糊、OR 连接非索引列都会破坏索引的有序匹配，导致无法高效使用索引。', 2),
(2, 1, 'InnoDB 的 Next-Key Lock（记录锁+间隙锁）主要解决什么问题？', '{"A":"脏读","B":"幻读","C":"死锁","D":"不可重复读"}', 'B', 'Next-Key Lock 在可重复读级别下对范围加锁，防止其他事务在范围内插入新记录，从而解决当前读的幻读问题。', 2),
(2, 2, 'EXPLAIN 执行计划中，type 为 ALL 表示全表扫描。', NULL, 'T', 'type 从好到差：system > const > eq_ref > ref > range > index > ALL；ALL 表示全表扫描，是需要优化的信号。', 1),
(2, 1, '事务回滚后，已自增的 AUTO_INCREMENT 主键会怎样？', '{"A":"回滚并复用该 ID","B":"不会回滚，ID 继续向后自增","C":"清空整个自增计数","D":"报错"}', 'B', 'AUTO_INCREMENT 的计数在事务提交/回滚后都不会回退（InnoDB 8.0 前）；回滚会导致 ID 空洞，这是正常现象。', 2),
(2, 2, '二级索引查询返回所需的全部列时（覆盖索引），可以不回表。', NULL, 'T', '覆盖索引指查询列全部包含在索引中，索引树就能返回数据，无需再根据主键回聚簇索引查整行。', 1),
(2, 1, 'MyISAM 与 InnoDB 相比，InnoDB 独有的能力是？', '{"A":"全文索引","B":"支持事务与行级锁","C":"支持表级锁","D":"支持压缩表"}', 'B', 'InnoDB 支持事务、外键、行级锁和崩溃恢复；MyISAM 不支持事务，只支持表级锁。', 1),
(2, 1, '一条 UPDATE 语句未匹配到任何行，其影响行数为？', '{"A":"1","B":"0","C":"报错","D":"返回所有行数"}', 'B', 'UPDATE 未匹配到行时影响行数为 0，不会报错；这是判断"更新是否生效"的常用手段。', 1);

-- ============ Redis 模块（module_id=3）============
INSERT INTO t_question (module_id, type, stem, options, answer, analysis, difficulty) VALUES
(3, 1, '缓存中不存在、数据库中也不存在的数据被反复查询，属于哪种缓存问题？', '{"A":"缓存击穿","B":"缓存穿透","C":"缓存雪崩","D":"缓存预热"}', 'B', '穿透：查询的数据缓存和数据库都没有，请求直接打到 DB；解法有缓存空值、布隆过滤器、参数校验。', 2),
(3, 2, 'Redis 6.0 之后，命令的实际执行阶段改为了多线程。', NULL, 'F', 'Redis 6 引入多线程只处理网络 IO 的读写，命令执行仍是单线程串行，保证单命令原子。', 2),
(3, 1, 'Redis 内存淘汰策略中，LRU 表示？', '{"A":"淘汰使用频率最低的键","B":"淘汰最久未使用的键","C":"随机淘汰","D":"淘汰即将过期的键"}', 'B', 'LRU（Least Recently Used）淘汰最久未使用；LFU 淘汰使用频率最低；volatile-lru/allkeys-lru 等策略组合可通过 maxmemory-policy 配置。', 2),
(3, 2, 'Redis 的 RDB 持久化是增量备份，只记录上一次快照之后的修改。', NULL, 'F', 'RDB 是定期全量快照，二进制文件；AOF 才是记录每一条写命令的追加式日志。', 1),
(3, 3, '以下哪些属于 Redis 的基本数据类型？', '{"A":"String","B":"Hash","C":"ZSet","D":"BitMap"}', 'ABC', 'Redis 五种基本类型：String、List、Hash、Set、ZSet；BitMap 是基于 String 的位操作，HyperLogLog/Geo 也是扩展类型。', 1),
(3, 1, 'ZSet 有序集合的底层实现是？', '{"A":"哈希表","B":"跳表 + 压缩列表/listpack","C":"双向链表","D":"B+ 树"}', 'B', 'ZSet 由 dict（映射成员到分数）+ 跳表（按分数排序）组成，数据量小时用 ziplist/listpack 紧凑存储。', 3),
(3, 2, 'SET key value EX 10 表示设置键值并让它在 10 秒后过期。', NULL, 'T', 'SET 支持 EX/PX/NX/XX 参数，SET key value EX seconds 等价于 SETEX，可原子地设置值和过期时间。', 1),
(3, 1, 'Redisson 分布式锁的看门狗机制主要解决什么问题？', '{"A":"锁不可重入","B":"业务执行时间超过锁过期时间导致锁被提前释放","C":"锁冲突","D":"Redis 主从切换"}', 'B', '看门狗默认 30s 过期，后台线程定期续期；业务没执行完锁不会因超时被释放，避免并发重入问题。', 3),
(3, 1, 'Redis 单实例处理命令的吞吐量量级大约在？', '{"A":"千级 QPS","B":"十万级 QPS","C":"百万级 QPS","D":"亿级 QPS"}', 'B', 'Redis 纯内存 + 单线程 + IO 多路复用，单实例通常可达 10 万级 QPS。', 1),
(3, 2, 'Pipeline 管道可以将多条命令一次性发送给 Redis，减少网络往返（RTT）。', NULL, 'T', 'Pipeline 批量发送命令减少 RTT，显著提升吞吐；但它不保证原子性，多条命令可能交错执行。', 1),
(3, 1, '以下哪个是缓存雪崩的有效应对措施？', '{"A":"热点 key 设置相同的过期时间","B":"过期时间加随机值 + 多级缓存 + 限流降级","C":"只依赖数据库","D":"把缓存全部删除"}', 'B', '大量 key 同时过期会引发雪崩；给过期时间加随机值打散、多级缓存、熔断限流都是常用手段。', 2),
(3, 2, '分布式锁的 value 使用 UUID 等唯一标识，是为了释放锁时判断是否自己的锁，防止误删他人锁。', NULL, 'T', '释放前先校验 value 是否为自己写入的标识，且判断与删除要用 Lua 保证原子，避免删除到别人刚获得的锁。', 2);

-- ============ 框架模块（module_id=4）============
INSERT INTO t_question (module_id, type, stem, options, answer, analysis, difficulty) VALUES
(4, 1, 'Spring 通过什么机制解决单例 Bean 的循环依赖？', '{"A":"二级缓存","B":"三级缓存（提前暴露对象引用）","C":"延迟加载","D":"构造器注入"}', 'B', 'Spring 用三级缓存，其中第三级存放 ObjectFactory，允许在 Bean 未完全初始化时提前暴露引用，解决 setter 注入的循环依赖；构造器注入无法解决。', 3),
(4, 2, 'Spring Boot 默认使用内嵌的 Tomcat 作为 Web 容器。', NULL, 'T', 'spring-boot-starter-web 默认内嵌 Tomcat，无需单独部署；可切换 Undertow、Jetty。', 1),
(4, 1, '@Autowired 与 @Resource 的主要区别是？', '{"A":"@Autowired 按名称注入，@Resource 按类型","B":"@Autowired 按类型注入，@Resource 默认按名称","C":"两者完全一样","D":"@Resource 只支持构造器注入"}', 'B', '@Autowired 是 Spring 注解，默认按类型（可加 @Qualifier 按名）；@Resource 是 JSR-250 注解，默认按名称再按类型。', 2),
(4, 1, 'MyBatis 中 #{} 与 ${} 的区别，正确的是？', '{"A":"#{} 预编译占位符，防 SQL 注入；${} 直接拼接，有注入风险","B":"${} 预编译，#{} 直接拼接","C":"两者都预编译","D":"两者都直接拼接"}', 'A', '#{} 使用 PreparedStatement 占位符，参数不参与 SQL 解析；${} 字符串直接替换进 SQL，通常只用于表名/排序等动态部分，需防注入。', 2),
(4, 2, 'MyBatis-Plus 的 BaseMapper 内置了单表通用的增删改查方法。', NULL, 'T', '继承 BaseMapper<T> 即可获得 insert、selectById、updateById、deleteById 等通用方法，无需写 SQL。', 1),
(4, 3, '以下哪些属于 Spring Boot 自动配置的条件注解？', '{"A":"@ConditionalOnClass","B":"@ConditionalOnMissingBean","C":"@ConditionalOnProperty","D":"@Conditional"}', 'ABCD', '自动配置类常用条件注解：按类是否存在、Bean 是否缺失、配置属性、以及通用 @Conditional 自定义条件。', 3),
(4, 1, 'Spring MVC 处理请求的入口组件是？', '{"A":"DispatcherServlet","B":"HandlerMapping","C":"ViewResolver","D":"Controller"}', 'A', 'DispatcherServlet 是前端控制器，负责接收请求并分发给 HandlerMapping、HandlerAdapter、ViewResolver 等组件。', 1),
(4, 2, '@RestController 等价于 @Controller + @ResponseBody。', NULL, 'T', '@RestController 是组合注解，方法返回值直接序列化写入响应体，常用于返回 JSON 的接口。', 1),
(4, 1, '@SpringBootApplication 组合了哪三个注解？', '{"A":"@SpringBootConfiguration @EnableAutoConfiguration @ComponentScan","B":"@Configuration @EnableTransactionManagement @MapperScan","C":"@ComponentScan @Import @Bean","D":"@SpringBootConfiguration @EnableCaching @Controller"}', 'A', '@SpringBootApplication = @SpringBootConfiguration + @EnableAutoConfiguration + @ComponentScan，是启动类上的总开关。', 1),
(4, 1, 'Spring 中 Bean 默认是否为懒加载？', '{"A":"是，默认懒加载","B":"否，默认启动时实例化单例 Bean","C":"只有 prototype 才立即加载","D":"取决于配置类"}', 'B', '默认非懒加载：单例 Bean 在容器启动时就完成实例化和依赖注入，可通过 @Lazy 开启懒加载。', 1),
(4, 2, '同一个类内部 this 调用另一个带 @Transactional 的方法，事务会失效。', NULL, 'T', '事务基于代理：this 调用走的是原始对象而非代理对象，切面不生效。需注入自身代理或拆分到其他 Bean。', 3),
(4, 1, 'Spring 中过滤器（Filter）与拦截器（Interceptor）的区别，正确的是？', '{"A":"过滤器属于 Spring 容器，拦截器属于 Servlet 容器","B":"过滤器属于 Servlet 容器，拦截器属于 Spring 容器","C":"两者功能完全相同","D":"拦截器可以拦截静态资源"}', 'B', 'Filter 在 Servlet 容器层（可拦静态资源），Interceptor 在 Spring MVC 层（只拦 Controller 请求），执行时机也更靠内。', 2),
(4, 2, 'AOP 中 @Around 通知可以在目标方法执行前后进行增强，并控制是否继续执行。', NULL, 'T', '@Around 通过 ProceedingJoinPoint.proceed() 控制目标方法执行，能替代 @Before/@After，是最灵活的通知类型。', 1);
