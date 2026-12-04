# secondhand-market

校园二手交易平台 学习项目

## 当前状态（2026.12）

正在从「裸 JDBC + main 方法」重构到 Spring Boot + MyBatis-Plus + JWT。

`main` 分支是重构前的完整版本——可运行，34 条测试全绿，随时能切回来对照。

`spring-boot` 分支是重构现场，目前走到阶段 0（骨架与目录）。

为什么要重构：查了一批在招的「AI 应用开发工程师」岗位后发现，这类工作要求的是「一个后端工程师，会接 LLM」——3~5 年 Java 后端经验是硬门槛，AI 能力写在加分项里。也就是说，**后端基本功是入场券，AI 是增值项**。而这个项目在「没有框架、没有接口层」这一步就断了。详细决策写在 `notes.md` 的「路线调整」那一节。

## 进度

### 第一阶段：Java 基础到裸 JDBC（Day 1–25，已完成）

- [x] Day 1: 环境打通，Hello World 跑通
- [x] Day 2: Java 语法一，canBuy 五条件
- [x] Day 3: 环境迁回本地，代码重构
- [x] Day 4: 类与对象，static 与引用
- [x] Day 5: 封装与继承
- [x] Day 6: 集合，ArrayList 与 HashMap
- [x] Day 7: 内存版 CRUD，Repository 与 Service
- [x] Day 8: 复盘与 W2 收口
- [x] Day 9: JDBC 连接 MySQL
- [x] Day 10: ProductRepository 换成 MySQL
- [x] Day 11: 多表、外键与事务
- [x] Day 12: 把 Connection 传进 Repository
- [x] Day 13: W3 复盘与收口
- [x] Day 14: User 入库与表结构迁移
- [x] Day 15: 查我的订单（多表 JOIN 与对象折叠）
- [x] Day 16: 第一次自动测试（JUnit 5）
- [x] Day 17: 退役 buy 与统一业务异常
- [x] Day 18: W4 复盘与收口
- [x] Day 19: 订单状态与取消
- [x] Day 20: 商品的卖家归属
- [x] Day 21: 卖家管理自己的货
- [x] Day 22: 搜索与分页
- [x] Day 23: W5 复盘与收口
- [x] Day 24–25: 卖家视角与确认收款

### 第二阶段：Spring Boot 重构（2026.12 起）

- [x] 阶段 0: 骨架与目录（pom、启动类、ping 接口）
- [x] 阶段 0 剩余: 搬 common 与 config
- [ ] 阶段 1: 实体、Mapper、SQL 搬家
      - [x] 四个实体（Product、User、Order、OrderItem）
      - [x] 四个 Mapper + @MapperScan
      - [x] ProductMapperTest 两条测试（查询映射、主键回填）
      - [ ] search 动态查询搬进 XML 的 &lt;where&gt;
      - [ ] 订单三表 JOIN 用 &lt;collection&gt; 折叠
      - [ ] UserMapper / OrderMapper 的自定义方法
- [ ] 阶段 2: Service 与事务
- [ ] 阶段 3: JWT 登录鉴权
- [ ] 阶段 4: Controller 与接口
- [ ] 阶段 5: 测试迁移与独立测试库
- [ ] 阶段 6: 状态机与库存流水（W6 遗留）
- [ ] 阶段 7: 前端五个页面
- [ ] 阶段 8: Agent 工具化（DeepSeek）

## 环境准备

需要 MySQL 8.0。先建库建表：

```sql
CREATE DATABASE IF NOT EXISTS secondhand_market
    DEFAULT CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE secondhand_market;

CREATE TABLE `user` (
    id         INT           NOT NULL AUTO_INCREMENT,
    name       VARCHAR(50)   NOT NULL,
    balance    DECIMAL(10,2) NOT NULL DEFAULT 0,
    created_at DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE product (
    id        INT           NOT NULL AUTO_INCREMENT,
    name      VARCHAR(100)  NOT NULL,
    price     DECIMAL(10,2) NOT NULL,
    stock     INT           NOT NULL DEFAULT 0,
    status    VARCHAR(20)   NOT NULL DEFAULT 'OFF_SALE',
    seller_id INT           NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT fk_product_seller FOREIGN KEY (seller_id) REFERENCES `user` (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE `order` (
    id         INT           NOT NULL AUTO_INCREMENT,
    user_id    INT           NOT NULL,
    total      DECIMAL(10,2) NOT NULL,
    status     VARCHAR(20)   NOT NULL DEFAULT 'CREATED',
    created_at DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    CONSTRAINT fk_order_user FOREIGN KEY (user_id) REFERENCES `user` (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE order_item (
    id         INT           NOT NULL AUTO_INCREMENT,
    order_id   INT           NOT NULL,
    product_id INT           NOT NULL,
    qty        INT           NOT NULL,
    unit_price DECIMAL(10,2) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT fk_item_order   FOREIGN KEY (order_id)   REFERENCES `order` (id),
    CONSTRAINT fk_item_product FOREIGN KEY (product_id) REFERENCES product (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
```

`user` 必须最先建——`product` 和 `order` 都引用它。`order_item` 引用 `order` 和 `product`，所以放最后。建表顺序永远跟着外键走：被引用的先建，引用的后建。`order` 和 `user` 都是 MySQL 的关键字，必须用反引号。`ENGINE=InnoDB` 不能省——另一常见的 MyISAM 不支持事务和外键，换过去会让 `commit` 和 `rollback` 静默失效。

外键约束都起了名字（`fk_` 前缀 + 「子表_父表」），报错时能一眼看出是哪条关系被违反。

## 依赖

MySQL 驱动不打进仓库。把 `mysql-connector-j-8.0.33.jar` 放进 `lib/` 目录，然后在 IDEA 里右键这个 jar，选 `Add as Library...`。

驱动版本要跟 MySQL 的大版本对上：MySQL 8.0 配 `mysql-connector-j-8.x`，别用 9.x。

跑测试还需要 JUnit 5。放 `junit-platform-console-standalone-1.10.2.jar` 到 `lib/`，同样 `Add as Library...`。这个 jar 是全家桶（断言、运行器、报告都在里面），不需要再配别的依赖。

两个 jar 都在 `.gitignore` 里，clone 下来要自己放。

## 配置

数据库账号密码不写在代码里。把 `db.properties.example` 复制一份改名为 `db.properties`，填上自己的密码：

```
db.url=jdbc:mysql://localhost:3306/secondhand_market?useSSL=false&serverTimezone=Asia/Shanghai&characterEncoding=utf8&allowPublicKeyRetrieval=true
db.user=root
db.password=你的密码
```

`db.properties` 已在 `.gitignore` 里，不会被提交。

连接串里四个参数缺一不可，少一个就报错：`useSSL=false` 关 SSL，`serverTimezone=Asia/Shanghai` 定时区，`characterEncoding=utf8` 防中文乱码，`allowPublicKeyRetrieval=true` 是 MySQL 8 特有的坑。

## 本地运行
```bash
javac -encoding UTF-8 *.java
java App
```

`App` 是商品流程的入口：上架、购买、改价、删除、异常拦截。

`OrderTest` 是订单流程的入口：下单、库存不足、余额不足、查我的订单。

`DbTest` 是 JDBC 的连接与读写验证，单独跑它可以看到连接、插入、查询三步的输出。

## 测试

```bash
javac -encoding UTF-8 -cp "lib\mysql-connector-j-8.0.33.jar;lib\junit-platform-console-standalone-1.10.2.jar" -d out *.java

java -jar lib\junit-platform-console-standalone-1.10.2.jar --class-path "out;lib\mysql-connector-j-8.0.33.jar" --select-class OrderServiceTest
java -jar lib\junit-platform-console-standalone-1.10.2.jar --class-path "out;lib\mysql-connector-j-8.0.33.jar" --select-class ProductServiceTest
```

把 `--select-class XXX` 换成 `--scan-class-path`，就能一次跑全部测试类。在 IDEA 里也可以直接点类名旁的绿三角。

`OrderServiceTest` 十条：正常下单、商品未上架、库存不足、余额不足、用户不存在、查两单、查空、取消订单、取消别人的、取消两次。

`ProductServiceTest` 十八条：建商品带卖家、卖家不存在、改自己的价、改别人的被拦、别人不能上架、别人不能删除、卖家能下架、改名、空名字被拦、补货、补货传负数被拦，另有六条搜索：关键词、分页、最后一页不满、搜不到、价格区间、注入串当普通文字。

全项目共 29 条（18 + 10 + HelloTest 的 1 条）。注意：`@BeforeEach` 会**清空全部四张表**（`order_item`、`order`、`product`、`user`），所以**跑测试会清掉开发库里的所有数据**。真实项目用独立测试库隔离，这个项目目前还没做，跑之前先想清楚。

删表顺序必须是 `order_item → order → product → user`，反了会被外键拦住（`DELETE FROM user` 时 `product` 还指着它）。

## 代码结构

> 以下描述的是 `main` 分支（裸 JDBC 版）的结构。`spring-boot` 分支的 `com.jay.market` 分层见重构路线文档。

数据层（只碰数据库，不含业务规则）：

```
DbUtil              读 db.properties，给出 Connection
ProductRepository   product 表。新增、改、删、按 id 查、按卖家查、全查、计数、
                    扣库存（带 stock >= ? 条件）、加库存
UserRepository      user 表。只有 save 和 findById
OrderRepository     order + order_item 表。插入订单、插入明细、按用户查订单、按 id 查单张、改状态

                     ProductRepository 的搜索：search（取一页）、countSearch（数总数），
                     两者共用私有的 buildWhere 拼 WHERE、bind 按顺序绑参数
```

大部分方法有两个版本：自己开连接的（给不用事务的调用方），和接收外部 Connection 的（给需要凑一个事务的调用方）。

业务层（管流程和规则，一句 SQL 都不写）：

```
ProductService      发布、上架、下架、改价、删除、改名、补货，都带 operatorId 做归属校验；
                    查我发布的商品；search 按条件搜索并分页
OrderService        下单（四步写入同一事务）、取消订单（退库存退钱，同一事务）、查我的订单
BusinessException   业务规则不允许时抛的异常。getMessage() 可以直接给用户看
```

`ProductService` 里有个私有的 `requireOwner(id, operatorId)`：查商品并确认是本人的，不是就抛。所有改商品的方法都先过它，避免同三行 if 抄五遍。

下单只有一个入口：`OrderService.placeOrder`。W2 时期的 `ProductService.buy` 已在 Day 17 删除——它只扣库存不改余额、不写订单，而且失败时返回 boolean 不报错，会留下「货出去了钱没收」的错账。

模型（数据长什么样）：

```
Product             商品。id 由数据库生成，用双构造 + isNew() 区分「已入库」和「未入库」
                    有 sellerId（卖家），所有改商品的操作都要校验归属
User                用户。同样的双构造套路
Order               订单头。内含 List<OrderItem>
OrderItem           订单明细。productName 是 JOIN 出来的，不来自表字段
ProductQuery        搜索条件 + 分页参数。字段为 null 表示这一条不限
Page<T>             一页数据 + 总数。泛型，以后可以有 Page<Order>
```

查询订单时的关键一步：一次 JOIN 返回的是扁平行，同一个订单号会重复多次，所以在 `OrderRepository.findByUserId` 里用 `LinkedHashMap` 按订单号折叠成一个订单对象。用 `LinkedHashMap` 而不是 `HashMap`，是为了保住 SQL 里 `ORDER BY` 排好的顺序。

测试与入口：

```
OrderServiceTest    JUnit 5。十条测试，@BeforeEach 清表后造一个卖家和一件商品
ProductServiceTest  JUnit 5。十八条测试，覆盖归属、权限、下架、改名、补货、搜索、分页
HelloTest           JUnit 5。一个 1+1 的断言，只用来确认环境通了
OrderTest           手工入口。下单、库存不足、余额不足、查订单
App                 手工入口。商品的上架、下单、改价、删除、查我的订单
```

`OrderServiceTest` 里的测试都遵循一条规则：**只断言自己造的那份数据**，不断言「表里一共几行」。所以就算库里有别的用户和订单，结果也不受影响。

### 异常约定

异常分两类，判据是「这句话能不能直接给用户看」：

`BusinessException` 是业务规则不允许——库存不足、商品已下架、余额不够、记录不存在。这类失败每天都会发生，是正常业务路径，调用方 catch 住把 message 显示给用户，程序继续跑。

`IllegalArgumentException` / `IllegalStateException` 是编程错误——单价传了负数、库存传了负值、用户名为空。这类失败意味着某处代码写错了，不该被 catch，应该让它崩，崩了才有人去修。

### 订单状态

`order.status` 目前只有两个值：

```
CREATED     已下单。下单时由 DEFAULT 'CREATED' 自动填
CANCELLED   已取消。取消订单时改成的值
```

取消是「状态变了」，不是「记录没了」——订单是交易凭证，删掉就查不到历史了。`cancelOrder` 只退库存、退余额、改状态，不删任何行。

取消的规则写在 `OrderService.cancelOrder` 里，两条：必须是自己的订单、状态必须是 `CREATED`。

状态判定用白名单写法 `!"CREATED".equals(status)`，不用黑名单 `"CANCELLED".equals(status)`。两者现在结果一样，但以后加了 `PAID`、`SHIPPED`，白名单会自动把新状态挡在外面，黑名单会把它们放进来。

注意黑名单的正确写法是**不带感叹号**的 `"CANCELLED".equals(status)`。写成 `!"CANCELLED".equals(status)` 意思就反了——变成「只要不是已取消就拦」，已创建的订单反而取消不了。



## 学习笔记

 
- W1
-  git add 前可以先git status看一下已经有什么了
- Docker 容器与虚拟机的区别：虚拟机虚拟硬件、各装一套 OS；
  容器共享宿主内核、只隔离进程，所以启动是秒级。
- 第一件，字节码和 JVM 的关系，我原来理解反了。我原以为 Java 跨平台是因为 JVM 跨平台，其实正好相反：
- 跨平台的是那份 .class 字节码，JVM 恰恰是每个平台各写一套的那部分。正因为三套 JVM 各不相同，同一份 .class 才能在三个平台上跑。
- 想通这点之后，.gitignore 里为什么要写 *.class 也就顺理成章了——它是可再生的编译产物，还跟编译它的 JDK 版本绑定。

- 第二件，commit 是在本机拍下快照，push 才是真正把代码传出去。第一次 push 时终端打印 289 bytes，我以为自己看错了，整个项目怎么可能只有 289 字节。
- 后来才明白 Git 传的是对象，并不传文件：blob 存内容、tree 存目录结构、commit 存指向关系和说明，内容没变的部分一个字节都不重发，最后只是把远端分支指针挪到新的 commit 上。

- 第三件，静默失败比崩溃危险得多。写数组求和时我把 sum += i 写成了加下标，跑 {} 返回 0、跑 {1,0,2} 返回 3，两个都是正确答案，只有 {5} 暴露了问题。
- 这件事让我第一次分清两种错误：崩溃会立刻被发现，因为它会触发告警；算错会被一路放过。所以测试数据的作用在于看“我如果把代码改错，这条用例会不会失败”，仅“跑一下看看”是不够的；不会失败的用例等于没测。

 字段 public 之后，你失去的不是某个字段的“隐私”，而是对「谁能碰它、怎么碰它、碰了会怎样」这件事的控制权。数据变成了一间没有门锁的屋子，任何一行代码都能进去乱翻。