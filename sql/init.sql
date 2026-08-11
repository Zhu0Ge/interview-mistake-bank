-- =====================================================
-- 面试错题本 数据库初始化脚本
-- 首次启动时由 docker-compose 自动执行
-- =====================================================
USE interview_mistake_bank;

SET NAMES utf8mb4;

-- 用户表
CREATE TABLE IF NOT EXISTS t_user (
    id          BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '用户ID',
    username    VARCHAR(50)     NOT NULL COMMENT '用户名',
    password    VARCHAR(100)    NOT NULL COMMENT '密码(BCrypt加密)',
    nickname    VARCHAR(50)     DEFAULT NULL COMMENT '昵称',
    created_at  DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at  DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted     TINYINT         NOT NULL DEFAULT 0 COMMENT '逻辑删除:0正常 1删除',
    PRIMARY KEY (id),
    UNIQUE KEY uk_username (username)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '用户表';

-- 题目模块表 (Java/MySQL/Redis/框架)
CREATE TABLE IF NOT EXISTS t_module (
    id          BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '模块ID',
    name        VARCHAR(50)     NOT NULL COMMENT '模块名称',
    sort        INT             NOT NULL DEFAULT 0 COMMENT '排序',
    created_at  DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    deleted     TINYINT         NOT NULL DEFAULT 0 COMMENT '逻辑删除:0正常 1删除',
    PRIMARY KEY (id),
    UNIQUE KEY uk_name (name)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '题目模块表';

-- 题目表
CREATE TABLE IF NOT EXISTS t_question (
    id          BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '题目ID',
    module_id   BIGINT UNSIGNED NOT NULL COMMENT '所属模块ID',
    type        TINYINT         NOT NULL COMMENT '题型:1单选 2判断 3多选',
    stem        TEXT            NOT NULL COMMENT '题干',
    options     JSON            DEFAULT NULL COMMENT '选项JSON:{"A":"..","B":".."} 判断题为空',
    answer      VARCHAR(20)     NOT NULL COMMENT '正确答案:单选A 判断T/F 多选AB',
    analysis    TEXT            DEFAULT NULL COMMENT '答案解析',
    difficulty  TINYINT         NOT NULL DEFAULT 1 COMMENT '难度:1简单 2中等 3困难',
    created_at  DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at  DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted     TINYINT         NOT NULL DEFAULT 0 COMMENT '逻辑删除:0正常 1删除',
    PRIMARY KEY (id),
    KEY idx_module (module_id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '题目表';

-- 答题记录表
CREATE TABLE IF NOT EXISTS t_answer_record (
    id          BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '记录ID',
    user_id     BIGINT UNSIGNED NOT NULL COMMENT '用户ID',
    question_id BIGINT UNSIGNED NOT NULL COMMENT '题目ID',
    user_answer VARCHAR(20)     NOT NULL COMMENT '用户答案',
    is_correct  TINYINT         NOT NULL COMMENT '是否正确:0错误 1正确',
    answered_at DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '作答时间',
    PRIMARY KEY (id),
    KEY idx_user_time (user_id, answered_at),
    KEY idx_user_question (user_id, question_id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '答题记录表';

-- 用户-题目复习状态表 (SM-2 遗忘曲线)
CREATE TABLE IF NOT EXISTS t_user_review (
    id               BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT 'ID',
    user_id          BIGINT UNSIGNED NOT NULL COMMENT '用户ID',
    question_id      BIGINT UNSIGNED NOT NULL COMMENT '题目ID',
    repetitions      INT             NOT NULL DEFAULT 0 COMMENT '连续答对次数',
    ease_factor      DECIMAL(4, 2)   NOT NULL DEFAULT 2.50 COMMENT '难度系数EF(最小1.3)',
    interval_days    INT             NOT NULL DEFAULT 0 COMMENT '距离下次复习的天数',
    due_date         DATE            NOT NULL COMMENT '下次复习日期',
    last_reviewed_at DATETIME        DEFAULT NULL COMMENT '上次复习时间',
    wrong_count      INT             NOT NULL DEFAULT 0 COMMENT '累计答错次数',
    correct_count    INT             NOT NULL DEFAULT 0 COMMENT '累计答对次数',
    created_at       DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at       DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_user_question (user_id, question_id),
    KEY idx_due (due_date)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '用户题目复习状态表';

-- =====================================================
-- 种子数据：题目模块
-- =====================================================
INSERT INTO t_module (id, name, sort) VALUES
(1, 'Java', 1),
(2, 'MySQL', 2),
(3, 'Redis', 3),
(4, '框架', 4);

-- =====================================================
-- 种子数据：八股文题目
-- =====================================================
-- Java 模块
INSERT INTO t_question (id, module_id, type, stem, options, answer, analysis, difficulty) VALUES
(1, 1, 1, '以下哪个不是 Java 的基本数据类型？', '{"A":"int","B":"boolean","C":"String","D":"char"}', 'C', 'Java 基本数据类型共 8 种：byte、short、int、long、float、double、char、boolean。String 是引用类型。', 1),
(2, 1, 2, 'Java 中重载(Overload)是编译时多态，重写(Override)是运行时多态。', NULL, 'T', '重载发生在同一个类中，方法签名不同，编译期即可确定调用哪个方法；重写发生在父子类之间，运行期由 JVM 根据对象实际类型分派。', 1),
(3, 1, 1, 'HashMap 默认的初始容量和加载因子分别是多少？', '{"A":"16 和 0.75","B":"8 和 0.5","C":"32 和 0.75","D":"16 和 0.5"}', 'A', 'HashMap 默认初始容量 16，默认加载因子 0.75，当元素数量超过 容量*加载因子 时触发扩容，扩容为原来的 2 倍。', 1),
(4, 1, 1, '以下哪个集合是线程安全的？', '{"A":"ArrayList","B":"HashMap","C":"ConcurrentHashMap","D":"LinkedList"}', 'C', 'ConcurrentHashMap 使用 CAS + synchronized 保证线程安全；ArrayList/HashMap/LinkedList 均非线程安全。', 1),
(5, 1, 2, 'StringBuilder 是线程安全的，StringBuffer 是非线程安全的。', NULL, 'F', '恰恰相反：StringBuffer 的方法使用 synchronized 修饰，是线程安全的；StringBuilder 没有加锁，效率更高但线程不安全。', 1),
(6, 1, 1, 'JVM 运行时数据区中，哪个区域是线程共享的？', '{"A":"虚拟机栈","B":"本地方法栈","C":"堆","D":"程序计数器"}', 'C', '堆和方法区是线程共享的；虚拟机栈、本地方法栈、程序计数器是线程私有的。', 2),
(7, 1, 1, '关于 volatile 关键字，下列说法正确的是？', '{"A":"保证操作的原子性","B":"保证可见性和有序性","C":"可以替代 synchronized","D":"只保证有序性不保证可见性"}', 'B', 'volatile 保证变量在多线程间的可见性，并通过内存屏障禁止指令重排序保证有序性，但不保证复合操作的原子性。', 2);

-- MySQL 模块
INSERT INTO t_question (id, module_id, type, stem, options, answer, analysis, difficulty) VALUES
(8, 2, 1, '以下哪种方式可以避免回表查询？', '{"A":"普通索引","B":"联合索引","C":"覆盖索引","D":"唯一索引"}', 'C', '覆盖索引指查询的字段全部包含在索引中，索引即可返回所需数据，无需回表。普通/联合/唯一索引只有在满足覆盖条件时才能避免回表。', 2),
(9, 2, 2, '在可重复读(RR)隔离级别下，InnoDB 通过 MVCC + 间隙锁解决了幻读问题。', NULL, 'T', 'MVCC 解决普通读(快照读)的幻读，当前读通过 Next-Key Lock（记录锁+间隙锁）解决幻读，因此 RR 级别下 InnoDB 不会出现幻读。', 2),
(10, 2, 1, '联合索引 (a, b, c) 遵循最左前缀原则，下列哪个查询无法使用该索引？', '{"A":"WHERE a = 1","B":"WHERE a = 1 AND b = 2","C":"WHERE b = 2 AND c = 3","D":"WHERE a = 1 AND c = 3"}', 'C', '最左前缀原则要求查询条件必须从索引最左列开始。WHERE b=2 AND c=3 没有使用 a 列，无法命中该联合索引。', 2),
(11, 2, 2, 'MySQL 默认的隔离级别是可重复读(REPEATABLE READ)。', NULL, 'T', 'InnoDB 引擎默认隔离级别为可重复读(RR)，并通过 MVCC 与间隙锁在该级别下避免幻读。', 1),
(12, 2, 1, '一条 SQL 执行很慢，排查时第一步应该做什么？', '{"A":"加缓存","B":"EXPLAIN 查看执行计划","C":"升级服务器","D":"直接分库分表"}', 'B', 'EXPLAIN 可以查看 SQL 是否走索引、扫描行数、临时表等关键信息，是慢查询优化的第一步。', 1),
(13, 2, 1, '事务四大特性 ACID 中，C 代表什么？', '{"A":"一致性","B":"原子性","C":"隔离性","D":"持久性"}', 'A', 'A 原子性(Atomicity)、C 一致性(Consistency)、I 隔离性(Isolation)、D 持久性(Durability)。', 1);

-- Redis 模块
INSERT INTO t_question (id, module_id, type, stem, options, answer, analysis, difficulty) VALUES
(14, 3, 1, 'Redis 中哪种数据结构天然适合实现排行榜？', '{"A":"List","B":"Hash","C":"ZSet","D":"Set"}', 'C', 'ZSet(有序集合)的每个成员带一个 score，可按 score 排序，支持 ZRANGE/ZREVRANGE 取区间，是排行榜的标准实现。', 1),
(15, 3, 2, 'Redis 命令的执行是单线程的，因此单个命令是原子操作。', NULL, 'T', 'Redis 6 引入多线程处理网络 IO，但命令执行仍是单线程串行，单个命令天然原子，Lua 脚本可保证多条命令原子执行。', 2),
(16, 3, 1, '以下哪个不是缓存穿透的解决方案？', '{"A":"缓存空值","B":"布隆过滤器","C":"加互斥锁","D":"入口参数校验"}', 'C', '互斥锁用于解决缓存击穿（热点 key 失效），穿透的解法是缓存空值、布隆过滤器、参数校验等。', 2),
(17, 3, 1, '关于 Redis 持久化，下列说法正确的是？', '{"A":"RDB 可能会丢失较多的数据","B":"AOF 恢复速度比 RDB 快","C":"RDB 是追加式的日志记录","D":"AOF 默认开启"}', 'A', 'RDB 是定期快照，两次快照间的数据可能丢失；AOF 记录每一条写命令，数据更完整但恢复慢，文件也更大。', 2),
(18, 3, 2, 'Redis 的过期键删除策略是定期删除 + 惰性删除，并配合内存淘汰策略兜底。', NULL, 'T', '定期删除：周期性地抽查并删除过期 key；惰性删除：访问时发现过期才删除。两者结合并在内存不足时触发 maxmemory 淘汰策略。', 2),
(19, 3, 1, '使用 SETNX 实现分布式锁时，为了避免锁无法释放导致死锁，必须做到？', '{"A":"加锁时设置过期时间","B":"释放锁时用 Lua 脚本保证原子性","C":"使用 synchronized 替代","D":"A 和 B"}', 'D', '设置过期时间防止宕机后锁不释放；删除锁前校验是否自己的锁，且用 Lua 脚本原子地完成 判断+删除，防止误删他人锁。', 3),
(20, 3, 2, '布隆过滤器可以确定一个元素"一定不存在"，但可能把不存在的元素误判为"存在"。', NULL, 'T', '布隆过滤器只有误判(假阳性)没有漏判(假阴性)：判断存在可能有误，判断不存在一定准确。', 2);

-- 框架模块
INSERT INTO t_question (id, module_id, type, stem, options, answer, analysis, difficulty) VALUES
(21, 4, 1, 'Spring 容器中默认的 Bean 作用域是？', '{"A":"prototype","B":"singleton","C":"request","D":"session"}', 'B', '默认 singleton 单例作用域，容器中只存在一个实例；prototype 每次获取都新建实例。', 1),
(22, 4, 1, 'Spring 事务传播行为 REQUIRED 的含义是？', '{"A":"当前有事务则加入，无则新建","B":"必须新建一个事务","C":"以非事务方式执行","D":"挂起当前事务"}', 'A', 'REQUIRED 是默认传播行为：外层有事务就加入外层事务，没有则新开一个，保证整体一致性。', 2),
(23, 4, 2, 'Spring AOP 默认使用 JDK 动态代理，目标类没有实现接口时则自动切换为 CGLIB 代理。', NULL, 'F', '在 Spring Boot 2.x 之后，spring.aop.proxy-target-class 默认 true，一律优先使用 CGLIB 代理；传统 Spring 才是"有接口用 JDK 代理"。', 2),
(24, 4, 1, 'Spring Boot 自动配置机制的核心注解是？', '{"A":"@SpringBootApplication","B":"@EnableAutoConfiguration","C":"@ComponentScan","D":"@Configuration"}', 'B', '@EnableAutoConfiguration 通过 @Import(AutoConfigurationImportSelector) 加载 META-INF/spring/...AutoConfiguration.imports 中声明的自动配置类。', 2),
(25, 4, 1, '以下哪个不是 Spring IoC 容器的核心接口？', '{"A":"BeanFactory","B":"ApplicationContext","C":"ServletContext","D":"DefaultListableBeanFactory"}', 'C', 'ServletContext 是 Servlet 容器(Servlet/Tomcat)提供的上下文，不属于 Spring IoC 容器体系。', 2),
(26, 4, 2, '@Transactional 默认只在抛出运行时异常(RuntimeException)或 Error 时回滚，抛出检查异常默认不回滚。', NULL, 'T', '默认 rollbackFor = RuntimeException 与 Error。若想让检查异常也回滚，需显式指定 rollbackFor = Exception.class。', 2);
