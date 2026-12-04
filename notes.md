##  Day 1

今天做了什么： 建立项目仓库，因为自己电脑在修用的舍友电脑所以启动虚拟环境（不在同学电脑上下载软件）codespaces,启动后验证环境是通的，把今天写的代码提交到仓库中，便于后续管理

卡在哪里 国内ip访问GitHub不稳定，git commit中详细步骤理解不清（不知道为什么后面要加-m 后通过AI解析搞清）

明天第一件事 复盘今天做的事 


还没搞懂的  
Hello.class 里到底是什么？ 为什么这个文件能在任何一台装了 JVM 的机器上跑，而不只是你这台？——这是 Java 跨平台的核心，也是你后面学 JVM 的入口
为什么文件名必须和 public 类名一致？ 不一致会报什么错，Java 为什么要这样设计？
git push 的时候，代码是怎么从这台云端虚拟机传到 GitHub 的？ 中间经过了哪些环节？
（必须填一个，填不出来说明今天没思考）


AI 帮了多少
基本都是自己写的，当中一些不清楚的内容去查了ai让其解释




## Day 2

今天做了什么： 脱离ai自己写出一个方法判断这个用户是否能购买，其实是对之前自学的一个复习，这些东西暑假的时候就已经会了

卡在哪里： 方法中引用类中的属性的时候报错说找不到，循环语句写的可读性较差，基本逻辑对，但是后续不知道具体哪里不符合判断条件，可以改进

还没搞懂：一些英语单词的命名吧（需求量为什么要叫qty）

一个方法返回 boolean，怎么才能知道它为什么返回 false？

ai帮助基本为0，帮忙翻译一些报错信息

## Day 3
今天做了什么：把开发环境从浏览器（Codespaces）搬回你自己的电脑，把 D2 欠下的账清零。为复盘日。
卡在哪里： 无
还没搞懂的：第二个，IDEA 那个绿三角背后到底执行了什么命令。（执行javac?）
ai帮了多少：0

## Day 4
练习五： 方法	该不该 static	理由
User.totalBought()	不能	方法体里读 history，那是“我买过什么”，每个用户不同
BuyChecker.canBuy(p,u,qty)	可以，且建议 static	全靠三个参数算，体内没有“我”；BuyChecker 只是规则盒子，没有状态
main(String[] args)	必须 static	JVM 启动时没有任何对象，只能通过类名调用，没有 this 可用
Product.toString()	不能	要用自己的 name、price 拼字符串；而且它重写的是 Object 的实例方法，语法上也强制

今天做了什么：对象和变量到底是什么关系、构造方法是干什么的、一个方法凭什么挂在类上而不是对象上。三个问题都靠做实验，不靠读定义。
卡在哪里：删除掉static后带来的一系列报错。不理解加不加static的区别（这个方法体到底需不需要“我”）
还没搞懂的：除了static和final俩个非访问修饰符，还有哪些，用处是什么
ai帮了多少：解释static，给出例子帮助我更好的理解

## Day 5

今天做了什么：把 Product 和 User 的字段全改成 private，再补 getter 和带校验的 setter。校验写了三条，库存不能为负、单价必须大于 0、状态只能是 ON_SALE 或 OFF_SALE。构造方法原来直接 this.stock = stock，后来改成调 setStock，这样 new 一个非法对象也会被拦下来，实测 new Product("手机", -1, -100, "随便写") 真的抛了异常，报的是「单价必须大于 0」，说明第一个不合法的字段先炸，后面的根本没机会执行。练习五写了 DigitalProduct 继承 Product，super 放第一行，重写 toString 的时候用 super.toString() 把父类那半句接过来，没有从头拼一遍。

卡在哪里：全字段改 private 之后 IDE 一片红，跟之前删 static 那次一样，一开始有点慌。后来发现红色其实是一张地图，把「谁在直接读我的字段」全标出来了，数一下才知道外面有十几处。真正卡住的是检验第二题，问「字段写成 public 你失去了什么」，我脑子里只有「变成公共的了」，答不出失去什么，因为我一直把 public 当成「更方便」，没想过它同时是「少了一层保护」。第三题也答偏了，我答的是「字段 private 了只能调 setter」，但题目问的是构造方法为什么也要走 setter。构造方法在自己类内部，其实不受 private 限制，直接写 this.stock = stock 编译是能过的，所以它不调 setter 就等于绕过了校验。这两题是同一个毛病，我答的是「怎么调用」，不是「为什么」。

还没搞懂的：getHistory 把 history 数组直接返回，外面 h[0] = 999 一改，totalBought 就从 3 变成了 1001，setHistory 里的校验一次都没被调用。这个是 ai 跑实验跑出来的，我自己完全没发现，当时只觉得「反正是我自己在用，不会乱改」。super 为什么必须第一行也只停留在「不写会报错」，说不清「子类的东西全建立在父类之上，所以父类必须先建好」这个理由。

ai帮了多少：封装那两题基本是 ai 讲完我才懂的。getHistory 这个洞是 ai 跑实验发现的，代码改动是自己写的。

## Day 6

今天做了什么：把 User 的 history 从 int[] 换成 List<Integer>，删掉 setHistory 换成 addPurchase，里面加了一条 qty <= 0 就抛异常的校验。getHistory 改成 return List.copyOf(history)，把昨天那个洞堵上，实测外面 clear() 会抛 UnsupportedOperationException，totalBought 还是 3，一点没变。另外新建了 Catalog 用 HashMap 按商品名查商品，又用 Map<String, Integer> 数每个商品卖了几件，累加用的是 getOrDefault(key, 0) + 1，直接 get 再 +1 第一件就空指针。开场还验证了多态，Product 变量装 DigitalProduct，打印出来带「保修 24 个月」那句，说明走的是子类的 toString。

卡在哪里：今天最意外的是 Integer 的 ==。两个 HashMap 里各存一个 1000，用 == 比是 false，用 equals 比才是 true。我原以为都是 1000 应该相等，后来才明白 == 比的是地址，而 -128 到 127 之外的 Integer 每次装箱都新建一个对象，没有缓存池可以复用，所以 127 == 127 是 true，1000 == 1000 是 false。这个坑阴的地方在于它时对时错，数据都是个位数的时候跑得好好的，数据一大就开始出错，以后比 Integer 的值一律用 equals。另外还卡了两次，一次是 Catalog 没有 main，左边没有绿三角，我不知道该怎么「跑一下」，后来才明白要单独写一个带 main 的类去驱动它；一次是装箱拆箱，知道 List<> 里要写 Integer 不能写 int，但说不清装箱拆箱到底是什么，直到 ai 反编译看了字节码，源码里一个 valueOf 都没写，字节码里却有四个，我才真的信了这是编译器在替我做事。

还没搞懂的：HashMap 打印出来是 {手机=2, 耳机=1}，看着像按插入顺序，但说是哈希算出来的，为什么正好对上了还没搞明白。for-each 遍历 List 的时候 remove 会抛 ConcurrentModificationException，这个还没亲手跑过，只知道会崩，不清楚迭代器内部是怎么发现「你绕过我改了结构」的。

ai帮了多少：装箱拆箱和 Integer 的 == 这两条基本靠 ai 讲。CatalogTest 和 SoldTest 两个测试类是 ai 写的，我只跑了一遍。业务代码的改动是自己做的。

## Day 7

今天做了什么：给 Product 加了自增 id，static nextId 配 final id，构造方法里 this.id = nextId++。新建 ProductRepository，用 Map<Integer, Product> 存，五个方法 save、findById、findAll、deleteById、count，findById 找不到就抛 IllegalArgumentException，findAll 返回 new ArrayList<>(store.values()) 而不是原件。新建 ProductService 放业务规则，create 默认 OFF_SALE，delete 要求库存为 0，buy 把 BuyChecker 判断、setStock 扣库存、addPurchase 记账、setBalance 扣钱串在一起。最后写 App 跑通八步完整流程，上架、上架前买失败、上架后买成功、改价、删除、删不掉、查不到、列全部，八步输出全对。再把 CatalogTest 改用 ProductRepository，删掉 Catalog.java。

卡在哪里：真正卡住的是练习五，把 CatalogTest 换成 Repository 的时候「查询怎么改」想不出来。Catalog.find 是按名字查，ProductRepository.findById 是按编号查，这不是换一个方法名，是换了查询的入口。我一开始写成 repo.findById("手机".equals())，报了两个错，一个是 equals 没给参数，一个是 String 转不了 int。后来才明白要先把 save 的返回值接住，用 p1.getId() 拿到编号，再按编号查。第二个卡点是 ProductService 里 changePrice，参数名写的是 price，方法体里写的是 newPrice，报「找不到符号 变量 newPrice」，抄的时候脑子里想着新价格，手上就写成了 newPrice。

还没搞懂的：检验第四题我一开始只会判断「需不需要 static」，说不出去掉之后会怎样，等于只知道该不该，不知道后果。ai 跑了个对比实验才看明白：去掉 static 之后每个商品都有自己的一份 nextId，初始化都是 1，各自加一之后那个 2 跟着对象一起没了，下一个 new 出来又是全新的 1，所以三个商品 id 全是 1。Repository 里三次 put 全落在 key 1 上，前两个被覆盖，仓库里只剩最后一个。而且编译不报错、运行也不报错，是静默的错。这件事让我意识到字段的判据和方法的判据不一样，方法是看「要不要我」，字段是看「是不是大家共用一个」。

ai帮了多少：ProductRepository、ProductService、App 三段的骨架是 ai 给的，我照着写。changePrice 的变量名错和 CatalogTest 的查询是我自己卡住的，ai 讲了原因，CatalogTest 整个是 ai 重写的。检验五题的批改、以及 static 那个对比实验是 ai 做的。

还剩的小事：Product.toString 里写的是 id + name，打印出来是「1手机」，编号和名字粘在一起，应该加个 "#" 和空格。

## W2 周复盘

这周能脱稿说清的：字段是 private 还不够，返回值把内部引用交出去，等于把修改权也交出去了——getHistory 返回 List.copyOf 就是为了堵这个。构造方法自己不受 private 限制，它可以直接 this.stock = stock 编译通过，所以它不调 setter 就等于绕过了校验。Integer 的 == 比的是地址，127 和 1000 结果不同是因为 valueOf 在 -128 到 127 之间复用池子里的对象，超出范围就每次新建。findById 找不到要抛异常，因为调用方确信这个东西存在，搜不到才该返回 null。Repository 和 Service 分开，换数据库只改一个文件，Service 一个字不动。去掉 nextId 的 static，每个商品都有自己的计数器，全从 1 开始数，三次 put 落在同一个 key 上，前两个被覆盖，而且编译运行都不报错。

还是背的：static 的判据。我知道「方法体里要不要用我」这句话，但昨天自测第一题还是只能说个大概，尤其是「参数里传进来的对象不算我」这一层，讲的时候会卡一下，得脑子里过一遍那个 static void printStock(Item self) 的例子才顺得下去。引用复制也是，知道「复制的是地址」，但让我当场把「复制地址」和「改字段」拆成两步讲，还是会说得黏在一起。这两个正好是 Day 4 就答错过的两处，隔了三天还是大概，说明当时是被讲通的，不是自己想通的。W3 讲多线程超卖的时候这两个会再撞上一次，到时候不能再糊过去。

这周改代码最痛的一次：练习五，把 CatalogTest 从 Catalog 换成 ProductRepository，卡在「查询怎么改」完全想不出来。Catalog.find 是按名字查，ProductRepository.findById 是按编号查，我一开始以为就是换个方法名，写成了 repo.findById("手机".equals())，报了两个错才知道这不是改名，是换了查询的入口。要先把 save 的返回值接住拿到 id，再按 id 去查。痛的地方在于改一个名字是十分钟的事，改一个语义要让所有调用点重新想一遍「我到底要什么」，而这周我一共撞了三次：改 private 那次、删 Catalog 这次、还有 getHistory 换返回类型。

下周想提前知道的一件事：数据库到底怎么把对象存进去的。现在是 Map 装对象，明天换成 MySQL，那 Product 这个对象是怎么变成表里一行的？反过来查出来的行又是怎么变回对象的？

## Day 9

今天做了什么：先把 MySQL80 服务启动起来，顺便把启动类型从「手动」改回「自动」，不然每天开机都要手动来一遍。然后把 mysql-connector-j-8.0.33.jar 复制进项目的 lib 目录，在 IDEA 里 Add as Library 接上，.gitignore 加了 lib/*.jar 把 jar 排除出版本控制。建了 secondhand_market 库和 product 表，五个字段 id、name、price、stock、status，id 用 AUTO_INCREMENT，price 用 DECIMAL(10,2)。写了 DbTest，跑通连接、插入一条、再查出来。最后把连接那部分抽成 DbUtil。

卡在哪里：把插入的代码写在了第一个 try 的 } 外面，报「找不到符号 变量 conn」。原因是 conn 是在 try 的括号里声明的，出了那对花括号就失效了，而我把 String sql 和第二个 try 都写在了 8 格缩进的位置，跟 try 平级。缩进其实早就提示了这件事，我当时没看出来。教训是写完按一次 Ctrl+Alt+L 自动格式化，如果排出来的缩进和我以为的不一样，那就是我写错了地方。

还有一件事值得记：代码里是硬编码的「手机 2999.00」，所以我连跑两次，表里就多了两条一模一样的记录，id 分别是 1 和 2。这说明「跑通一次」和「能重复跑」是两件事，真实项目里要么每次先清表，要么用不重复的测试数据，不然数据会被自己污染。

还没搞懂的：ResultSet 到底占不占内存，如果一次查十万行会不会把内存撑爆，是不是应该分批取。还有连接这东西到底能开多少个，一个程序同时开着十个连接会怎样，什么情况下该用连接池。这两个问题今天只是听说，没真的撞过。

ai帮了多少：DbTest 和 DbUtil 的代码骨架是任务单给的，我照着写。作用域的报错是 ai 讲了原因我才明白。检验五题的答案基本靠 ai 讲，其中 double 和 BigDecimal 的差别、SQL 注入那两段是 ai 跑实验给我看的，我自己没动手验证。

还剩的小事：本来 DbTest 里明文写着数据库密码，而仓库是公开的，所以改成从 db.properties 读。DbUtil 加了 loadConfig，把 url、user、password 从文件里读出来，DbTest 改成直接调 DbUtil.getConnection()，不用自己再写一份连接信息。读文件那一步用的是 try-with-resources，跟今天学的关连接是同一个道理——文件流也是外部资源，用完必须关。db.properties 加进了 .gitignore 不会被提交，另外提交一个 db.properties.example 放占位符，别人 clone 下来照着填一份就能跑。

## Day 10

今天做了什么：把 Product 的 static nextId 删掉，id 改成由数据库给。做法是两个构造方法，不带 id 的那个把 id 设成 0 表示还没入库，带 id 的那个专给从数据库读回来用，再配一个 isNew() 判断。ProductRepository 整个重写，Map 换成 JDBC：save 里按 isNew 分成 insert 和 update 两条路，insert 用 RETURN_GENERATED_KEYS 拿回自增 id 再 return new Product(id, ...)，因为 id 是 final 改不了；update 和 deleteById 用 executeUpdate() == 0 判断这一行到底存不存在；findAll 加了 ORDER BY id 保证顺序稳定，不然比对输出时会以为出错；ResultSet 转 Product 抽成 toProduct 复用。最后跑 App 八步，输出和上周内存版一字不差。

卡在哪里：最意外的是 ProductService 得改。我原来写的是 repo.findById(id).setStatus("ON_SALE") 这种，内存版里没问题，因为 findById 返回的就是仓库里那个对象；换成数据库版之后，findById 每次都 SELECT 再 new 一个全新对象，我改的只是这个临时对象，方法一结束它就没了，数据库一点没变。三个方法各补一行 repo.save(p)，一共改了九行。而且这个错误不报任何异常，程序跑得好好的，只有去查表才发现库存和价格都没动。

还没搞懂的：Product.price 是 double，数据库里是 DECIMAL(10,2)，Java 里对应 BigDecimal。所以每轮读写都在 double 和 BigDecimal 之间转两次，精度在第一次转换时就丢了。要彻底解决得把 price 改成 BigDecimal，但那样 ProductService、BuyChecker、App 全要跟着改，先记着。

ai帮了多少：Repository 的代码骨架是任务单给的，我照着写。ProductService 要补 save 这件事是 ai 先看出来的，我自己没想到；final 的 id 怎么保住也是 ai 讲的。

## Day 11

今天做了什么：建了 order 和 order_item 两张表。order 是保留字所以要用反引号包起来，两张都是 ENGINE=InnoDB，不然事务和外键都不生效。order_item 上加了两个外键分别指向 order 和 product，还给了约束名方便看报错。写 OrderService.placeOrder，用一个 Connection 走完查商品、写订单、写明细、扣库存四步，中间 setAutoCommit(false)、commit、rollback 保证四步要么全成要么全不成。扣库存用的是 UPDATE product SET stock = stock - ? WHERE id = ? AND stock >= ?，靠返回的影响行数判断够不够。跑 OrderTest 三个用例，然后做了关掉事务看脏数据的实验。

卡在哪里：三个地方。第一个是 INSERT INTO 'order' 用了单引号，报 SQL 语法错，单引号在 SQL 里是字符串字面量，包表名要用反引号。第二个是做关掉事务的实验时，我只注释了 setAutoCommit(false)，commit() 和 rollback() 还留着，报 Can't call rollback when autocommit=true。原来这三行是绑在一起的，autoCommit 为 true 的时候 commit 和 rollback 都算非法调用。而且 catch 里 rollback 抛出的新异常会把原来那个覆盖掉，导致我看到的 Caused by 是 rollback 的错误，真正的原因反而看不见。三处全注释掉才跑出干净的脏数据。第三个是查完数据库以为库存扣错了，查询显示 stock 是 3，表格里显示 2，我以为对不上。后来才明白那个 2 是 order_item 表的 qty（买了几个），不是 product 表的 stock（剩几个），5 减 2 等于 3，本来就对。

还没搞懂的：两个线程同时买最后一件商品，靠 UPDATE ... WHERE stock >= ? 这种条件更新到底挡不挡得住，还是得靠锁或者事务隔离级别，这个要等讲多线程。还有 rollback 之后自增号不回收，实验里看到 order_item 的 id 从 2 开始、order 的 id 也跳过号，但不太清楚这对业务有什么实际影响。

ai帮了多少：OrderService 的骨架是任务单给的。单引号反引号、rollback 那个报错、还有 qty 和 stock 看混，三个卡点都是 ai 定位的。脏数据的实验是 ai 代跑的，原理我懂，但没有一步步自己操作完。

## Day 11 检验答案

第一题，为什么 unit_price 要存进明细表。因为价格会变。张三今天花 2999 买的手机，我明天降价到 1999，如果订单金额是每次去 product 表 JOIN 出来的，他的历史订单会跟着变成 1999，他会发现账单被改了。所以 unit_price 存的是下单那一刻的价格，是一个快照。同样该拍快照的还有收货地址、用的哪张优惠券，甚至商品名称——商品改名之后历史订单应该显示当时那个名字。一句话：凡是要留作历史证据的，都得在发生当时抄一份，不能依赖将来去别处查。

第二题，外键约束挡了什么。它保证 order_item 里的每一条明细都挂在一张真实存在的订单上、指向一个真实存在的商品。我试过往 order_item 插一条 order_id = 999 的记录，被数据库直接拒绝了，报外键约束失败。如果没有外键，这个检查就得靠 Java 代码记得写，漏一个判断数据库里就会堆一批孤儿明细——查订单查不到，但它们实实在在占着空间。外键的价值是把这条保证交给数据库执行，不依赖我的代码有没有写对。

第三题，ACID 里今天用到的是哪一个。原子性。它的意思是这一组操作是一个不可分割的整体，要么全成功，要么全不成功，不存在中间状态。下单就是典型：查商品、写订单、写明细、扣库存，这四步必须一起成功。如果库存不够，前面已经写进去的订单和明细必须撤销，否则就会留下「有订单但没扣库存」的脏数据，那件商品还能被别人买走。另外三个里，隔离性会在讲多线程时撞上，持久性由 InnoDB 的日志保证，一致性是原子性、隔离性、持久性共同的结果。

第四题，为什么所有 SQL 必须用同一个 Connection。因为事务是绑在连接上的，不是绑在代码块上的。setAutoCommit(false) 只对这一条连接生效，commit 和 rollback 也只影响这一条。如果其中某一句跑到了另一条连接上，那条连接是 autoCommit=true，它那一句执行完立刻生效、脱离事务控制，最后 rollback 的时候它不会跟着撤销。这也正是今天 OrderService 不复用 ProductRepository 的原因——Repository 每个方法第一行都是 DbUtil.getConnection()，自己开自己的连接，调它的话那次更新会跑在另一条连接上，事务管不到。

第五题，不开事务会留下什么脏数据。实测的结果是：order 表里多了一行李四的订单，total 是 2996001.00（999 件乘 2999），order_item 表里多了一条 qty = 999 的明细，但库存一点没减。也就是说系统认为李四买到了，可那件商品还在架上，还能被别人买走。而控制台输出一切正常，只打印了两行「失败了（预期）」，程序没崩、没报警，问题全在数据库里躺着。这就是为什么做完一定要去查表，光看控制台是看不出来的。

## Day 12

今天做了什么：把 ProductRepository 的五个公开方法各拆成两个版本，一个自己开连接的包装版（三行，catch 到 SQLException 就包成 RuntimeException），一个接收 Connection 的实现版（直接 throws SQLException，不 catch，让错误处理只有一份）；再把 deductStock 从 OrderService 搬进 Repository，它本来就是改商品表的动作。OrderService 里自己写的那两句 product 表的 SQL 删掉了，改成调 repo 的重载版本，现在只剩订单表的两句。改完 OrderService 从 85 行降到 62 行，SQL 从 4 句变成 2 句。

卡在哪里：今天最大的事不是写代码，是做到检验第四题时发现——**事务是什么，我根本没搞懂**。代码跑通了、脏数据实验也做了、昨天的检验答案也「看过」了，但让我解释「为什么必须用同一个 Connection」，我只能说「因为事务要同一个连接」，这就是同义反复，等于没答。后来 ai 用命令行把 START TRANSACTION、ROLLBACK、COMMIT 现场跑了一遍（库存 3，事务里改成 2，回滚后回到 3；再跑一次改成 2 然后提交，就留在 2），我才真的明白事务是「给一组 SQL 打开打包开关，开了之后先进草稿不写硬盘，最后由 commit 或 rollback 决定」。最坑的地方是名字：SQL 里叫 START TRANSACTION，JDBC 里叫 setAutoCommit(false)，一个说「开始」一个说「关闭」，字面上完全没关系，我之前一直没把它们当成同一件事。

还没搞懂的：检验还差三题没做，分别是方案 A 和方案 B 各自最大的代价、重构的定义怎么验证、insertOrder 为什么没搬走，约好明天用拆小问的方式一道一道做。另外重构的验证我只是跑了 OrderTest 对输出，没有更严格的办法，不知道真实项目里除了自动测试还有没有别的手段。

ai帮了多少：重构的代码是任务单给的，两处搬移是我自己改的。今天更值得记的是 ai 把检验的出法改了——原来一次给五道开放题，我一道都答不上，只能直接要答案；改成一次问一个能用一两个词答的问题，五步下来我自己就能拼出完整答案。这个方法对我明显有效，以前不是不会，是不知道从哪儿开始答。

## W3 周复盘

这周能脱稿说清的：事务是给一组 SQL 打开打包开关——START TRANSACTION 之后 SQL 先进草稿不写硬盘，COMMIT 把它转成正式，ROLLBACK 把草稿撕掉。JDBC 里这个开关叫 setAutoCommit(false)，名字跟「开始事务」完全对不上，我之前一直没把它们当成同一件事，这点坑了我整整一天。还有内存里改对象等于改数据、数据库里改对象等于什么都没做，因为 findById 拿到的永远是照数据库记录新造出来的对象，改完必须 save 回去。以及分层到底换来了什么——换存储方式只改 Repository 一个文件，Service 一个字都不用动，这周亲眼验证了两遍。

还是背的：重构的定义。我知道「行为不变」这四个字，但被问「如果重构后输出不一样了，说明什么」时，我答成「参数内容变了」，其实答案是「你动的不是结构而是行为，那就不叫重构了，叫改功能」。还有一件更大的事：我这周做了那么多校验，却从来没主动想过「校验该放在哪一层」。今天第二题才发现，直接敲一条 SQL 就能把库存改成 -1，因为 setStock 里那句判断只活在 Java 里，数据库那头什么都不管。

这周最难受的一次：昨天下午。代码全跑通了，脏数据实验也做了，检验答案也看过了，但被问「为什么必须用同一个 Connection」时，我只会说「因为事务要同一个连接」，这是同义反复，等于没答。那个时刻挺打击人的——不是不会写，是发现自己根本没懂，而且之前几天都以为自己懂了。

下周想提前知道的一件事：User 到底怎么入库。现在订单里存的是「张三」这个字符串，张三这个人在数据库里根本没有对应的一条记录，balance 和 history 一关程序就全没了。这块接上之后，「谁买了什么」才算真的成立。

本周最大的缺口：User 还在内存里。它比另外四个缺口（能下单但查不到订单、库存没有数据库层约束、全靠 main 手工测、异常处理不统一）都严重，因为订单、评价、收藏所有这些功能最后都要挂在用户身上。更直接的问题是，订单表里存的是 user_name 这个字符串而不是用户 id——这意味着「张三」只是一个名字，不是一条唯一记录：改个名字，历史订单就找不到人；两个人同名，订单就串了。我在 Day 7 学过「身份和数据要分开」，但在用户这块完全没落实。

## Day 14

今天做了什么：给 User 加了 id，建了 user 表，然后把 order 表从存 user_name 字符串改成了存 user_id 外键。改法是三步走：先加一列允许 NULL，再从订单表里提取去重的用户名建成用户、用 UPDATE JOIN 回填，然后体检确认没有 NULL，最后才收紧成 NOT NULL、加外键、删掉旧列。User 那边照 Product 的套路加了双构造和 isNew()，新建 UserRepository 只写了 save 和 findById 两个方法（都做了双版本）。OrderService 的 placeOrder 参数从 String username 改成 int userId，并且在最后补上了扣余额——一次下单从三处写变成四处写。跑 OrderTest 四个用例，王五余额从 10000 变成 4002，李四余额还是 100。

卡在哪里：三处。第一处是 UserRepository 里把 `ResultSet keys` 改名成 `rs`，但 `new User(keys.getInt(1))` 那一处忘了跟着改，报「找不到符号 变量 keys」。这已经是我第三次栽在「声明一个名字、用了另一个名字」上了，上一次是 Day 7 的 newPrice。第二处是 User 的第一个构造方法写成了 (double balance, String name)，跟第二个构造 (int id, String name, double balance) 顺序不一致，导致 new User("张三", 10000.0) 报「String 无法转换为 double」。第三处是构造方法里直接 this.balance = balance 赋值，绕过了 setBalance 的校验——我的 Product 明明是走 setter 的，User 忘了，同一个知识点只对一半。

还有一件让我意外的事：我一直以为 `fk_order_user` 是一张表，问出来才知道它是外键约束的名字，挂在 order 表上，`ADD CONSTRAINT fk_order_user` 只是给这条规则取个标签。去 information_schema 里查才看明白，SHOW TABLES 只有四张表，外键约束根本不在表列表里。

还没搞懂的：一是 history 这个字段退休之后 totalBought() 怎么办，它现在遍历内存里的 List，改成从订单表算的话每次调用都要查库，值不值得。二是今天跑了两次 OrderTest，user 表里就多出两条重复的王五和李四——测试脚本没有任何清理机制，跟 Day 9 那个硬编码插入导致重复是同一个毛病。听说周三会学自动测试，应该有办法解决，但还不知道具体怎么做。

ai帮了多少：UserRepository、新的 OrderService、OrderTest 的骨架都是任务单给的。今天我反过来纠正了 ai 两处：一处是 ADD COLUMN user_id INT NOT NULL 其实不会报错，会静默填 0（ai 任务单里写的是会失败，实测推翻了）；另一处是 ai 写「李四余额是 rollback 救回来的」也不准，实际是 setBalance 检查在前、赋值没执行、user 表压根没被写过，rollback 撤的是订单、明细、库存那三处。

## Day 15

今天做了什么：做了「查我的订单」。新建 Order 和 OrderItem 两个类，Order 里装一个 List<OrderItem>，OrderItem 存商品名、件数、下单时的单价。新建 OrderRepository，把 insertOrder 和 insertItem 从 OrderService 搬了进来，再加一个 findByUserId——一句 SQL 连了四张表（order、order_item、product、user），用 WHERE 过滤出某个人的订单。关键是那句 SQL 返回的是扁平行，同一个订单号会重复出现，所以在 Java 里用 Map<Integer, Order> 按订单号分组折叠：第一次见到某个订单号就建对象放进 Map，后面再遇到就只往里加明细。跑出来王五的订单显示成「1 张订单 + 3 条明细」，不是「3 张一模一样的订单」。

卡在哪里：三处。第一是 OrderRepository 我对照着敲能通，但合上代码自己写写不出来——那段三十来行里塞了多表 JOIN、三层 try-with-resources 嵌套、Map 分组、new ArrayList<>(byId.values()) 五样新东西，一次就默写出来不现实。第二是 JOIN 我一开始完全没搞懂，不知道它是干什么的，后来 ai 用我自己的三张表演了一遍才明白：不加 JOIN 只能看到一张表的列，JOIN 是按 ON 的条件把两边的行配成对、横向拼成一张宽表，ON 就是配对规则。最直观的是那个不写 ON 的演示——2 张订单乘 2 条明细出来 4 行，里面两条是假的。第三是我把任务单里「删掉 Order.java」理解成了「这个类不要了」，把文件整个删了，结果 OrderRepository 里 List<Order> 编译不过。实际是「用新内容替换掉旧内容」，文件名要留着。

还没搞懂的：一是 LEFT JOIN 拿到 NULL 之后该怎么办。我用 INNER JOIN，所以「有订单没明细」的订单会直接消失、用户看不见；换 LEFT JOIN 能看到，但 rs.getBigDecimal("unit_price") 返回 null，再调 .doubleValue() 会抛 NullPointerException。两种都有代价，还没想清该选哪个。二是 order.total 和明细之间的关系——它是存下来的快照，不是每次现算，那谁保证它跟明细一致？现在的答案是「走 placeOrder 就一致」，但这话听着不牢靠，如果有人直接改表就出账了。三是 created_at 现在用 String 接，打印出来带个 .0，时间到底该用什么类型。

ai帮了多少：Order、OrderItem、OrderRepository 的骨架都是任务单给的，我是对照敲的。JOIN 和折叠这两块是靠 ai 现场跑 SQL 演示才通的——尤其是「临时补两条明细让你看三行」那次，看到同一个订单号重复三遍，再看到折叠回一张订单，这两面对起来才真的懂了。另外今天 ai 有两处写错被我发现了：一处是任务单说「直接删掉 Order.java」（其实是替换内容），一处是说 LEFT JOIN 会造出假明细（实际是抛 NPE）。




## Day 16

今天做了什么：项目里加了 JUnit 5，lib 下放了一个 junit-platform-console-standalone 的 jar（2.6M，断言、运行器、报告全在里面，不用再配别的）。先写 HelloTest 验证环境通不通，就一个 1+1 的断言，改坏一次看它变红，再改回来。然后新建 OrderServiceTest，写了六个测试：正常下单、库存不足、余额不足、用户不存在、查两单、查空。用 @BeforeEach 在每条测试跑之前清空 order_item、order、user 三张表，并把手机库存重置成 5。最后做了那个「故意改坏」的实验——把 deductStock 的方法体改成直接 return true，看测试会不会报警。

卡在哪里：两处。第一处是我把任务单里那段 setUp 直接粘到了 HelloTest 里，还留着原来那个 1+1 测试的 @Test 注解，结果 setUp 上同时有 @Test 和 @BeforeEach。而且 service、users、products 三个变量根本没声明，整个文件一片红。后来才想明白这三样是类的字段，要先写 private OrderService service; 这种声明，然后在 setUp 里赋值。还有一点是我一直没意识到——这段 setUp 压根不该放在 HelloTest 里，HelloTest 是用来验环境的，不碰数据库，它应该属于 OrderServiceTest。

第二处是改坏 deductStock 之后，红了两条测试，不是我预期的一条。第一条是 placeOrder_ok 报「库存 5 减 2 应剩 3，实际是 5」，这条能想到。第二条是库存不足那条，报的是「期望 IllegalStateException 实际 IllegalArgumentException」，Caused by 是「余额不能为负 -2986001」。我想了一会儿才明白：库存检查被我废掉了，所以买 999 件那单一路上写下去，最后扣余额时 10000 减 999×2999 变成负数，抛出来的是余额的错。一个地方坏掉，报出来的错跑到别的地方去了。

还没搞懂的：一是测试会把开发库的数据全清掉，这次是我的数据被备份又灌回去的，真实项目到底怎么做到测试不碰开发库。二是测试方法为什么必须没有参数——反射调用时不知道该传什么这个我懂了，但听说 JUnit 5 其实支持给测试方法传参数（参数化测试），那个是怎么绕过去的。

ai帮了多少：JUnit 的 jar 是 ai 下的，本机只有 JUnit 4。测试骨架是任务单给的。六条测试和改坏那次都是 ai 实跑的——我这台机器 MySQL 要自己手动启动，ai 起不来服务，所以是等我启动之后它跑了一遍，跑之前备份数据、跑完又灌回去。今天被 ai 纠正了一处：检验第三问我以为删掉三行 DELETE 之后测试会互相影响，实际不会，因为每条测试都只查它自己新建的那个用户，订单表里有别人的数据也不影响。

## Day 17

今天做了什么：删掉了 ProductService.buy，新建 BusinessException，把八处业务失败从 IllegalArgumentException / IllegalStateException 统一成一个类型，另外在 placeOrder 里加了一处余额预检查（放在写订单之前）。App 整个重写，用户改成先入库再下单，所有下单调用都套了 try-catch。测试补了一条「商品未上架」，现在七条，全绿。

卡在哪里：三处，一处比一处值得记。

第一处是删完 buy 之后 App 直接崩了：「用户不存在：id=0」。原因是我只把 service.buy(...) 换成了 orderService.placeOrder(...)，但 App 里的 User 还是 new User("张三", 10000.0) 造的内存对象，从来没入库，id 是 0。placeOrder 第一步就是查这个用户，查不到就抛。当时我还以为是自己没删干净，后来才反应过来——这个崩溃说明 placeOrder 的校验是对的，错在调用方给了个不存在的人。

第二处是我加余额检查的时候，把 u.setBalance(u.getBalance() - total) 那一行删掉了。我当时满脑子想着「加个检查」，以为检查就等于扣款，结果检查只是判断够不够，钱根本没减。跑测试，「正常下单」那条红了：余额 10000 减 5998，期望 4002 实际 10000。库存那条倒是绿的，所以只有余额断言把我揪出来了。这是这两天第二次被自己的测试救了（上次是改坏 deductStock）。

第三处是余额我写成了 1000000000.00（十亿），但 user.balance 是 DECIMAL(10,2)，整数部分只有 8 位，最大 99999999.99。插入直接报 Data truncation: Out of range value for column 'balance'。改了 10000000（一千万）才对。这个错挺有意思——Java 的 double 装十亿毫无压力，一路传下去，直到 INSERT 那一刻才炸，报错栈指向 UserRepository.save，看起来像仓储层的错，其实是测试用了一个存不进库的数。

还没搞懂的：一是像 DECIMAL 上限这种「类型本身的限制」到底还有哪些坑，我完全没有概念，只知道 int 和 varchar 有长度。二是数据库层到现在都没有 CHECK 约束，余额和库存的负数保护全靠 Java 那几行 if。如果有别的程序直接连库改数据，这些保护全都不在场。要不要在表上加 CHECK (balance >= 0) 和 CHECK (stock >= 0)，加了之后又会不会限制以后做预售这类业务，我还没想清楚。

ai帮了多少：BusinessException 的写法、八处替换的位置、App 的新流程都是任务单给的。但今天最有用的是 ai 在临时目录里跑了全套验证——包括那个「假绿」的三步实验：只改断言类型让它全绿，再改坏 deductStock 看「库存不足」还绿着，最后只把测试余额改大就让它变红。这三步比讲十遍都清楚。另外删 buy 之后的两次崩溃（id=0、余额没扣）也是 ai 跑出来给我看的，不然我可能以为自己改对了。

## W4 周复盘

（周五没做，挪到 11.23 周一上午补的。上半场复盘，下半场开始 W5。）

这周能脱稿说清的：一次 JOIN 出来的扁平行怎么折叠成订单对象。数据库只会给你行和列，同一个订单号会重复出现在好几行里，而你想要的是一张订单装几条明细。做法是拿一个 LinkedHashMap 按订单号分组，第一次见到这个号就 new 一个 Order 放进去，后面再遇到只往里 addItem。用 LinkedHashMap 不用 HashMap，是因为 SQL 里 ORDER BY 排好的顺序会被 HashMap 打乱——而且它的乱序是「稳定」的，跑十次顺序都一样，所以测试时你还看不出来。另外一句也能说清了：内存里改对象等于改数据，数据库里改对象等于什么都没做。这周在 buy 那个 bug 上又见了一次，上次是商品，这次是用户。

还是背的：@BeforeEach 到底解决了什么。我知道它是「每条测试前跑一遍」，但要说清「为什么不能用 @BeforeAll」，我得绕一圈才说到「否则第二个测试看到的是第一个留下的烂摊子」。还有 JOIN 的 ON 条件为什么不能省——不写 ON 会出来笛卡尔积这事我懂了，当时跑出 4 行也看到了，但要我自己完整复述一遍「不写 ON 会发生什么、为什么那四行里有两条是假的」，讲得还有点磕巴。

这周最难受的一次：删掉 buy 之后 App 直接崩在「用户不存在：id=0」。我本以为删干净了，结果是自己只把方法名换了，User 还是内存对象、从来没入库。那一下挺挫败的——不是不会改，是改的时候压根没意识到还有一层前提。还有一次是加余额检查的时候，顺手把 u.setBalance(...) 那行删了，以为检查就等于扣款。跑测试「正常下单」红了：余额期望 4002 实际 10000。要不是那条断言写到了具体数字，这个 bug 会一直留着，货卖出去、钱一分不扣。

下周想提前知道的一件事：商品怎么才算「有主」。现在 product 表没有 seller_id，等于平台自营，可这是个二手交易平台，商品本来就该属于某个人。要动这一块，是不是又要做一次迁移、又要面对「已有的商品归谁」这种问题。

W4 最大的缺口：订单没有状态。下单那一刻是什么样，它永远是什么样——不能取消、不能查进度、不能退货。这不是交易系统该有的样子，是个记账程序。另外五个缺口（商品没有卖家、数据库没有 CHECK 约束、测试会清空开发库、history 还在内存、没有分页）里，这个最卡住后面的事，所以今天下半场就做它。

## Day 19

今天做了什么：给 order 表加了 status 字段，一条 SQL 就够（因为有 DEFAULT 'CREATED'，不用像 Day 14 那样走三步）。Order 类加 status，toString 里带上，打印出来能看见 [CREATED] 或 [CANCELLED]。OrderRepository 重构成一个 BASE_SQL 常量加一个私有 runQuery，findByUserId 和 findById 共用那段折叠逻辑，另外新增 updateStatus。ProductRepository 加 addStock。OrderService 加 cancelOrder：查订单、验权限、验状态、逐条退库存、退钱、改状态，全在一个事务里。测试加三条，现在十条全绿。

卡在哪里：三处。第一处是 cancelOrder 该写在哪个类，我一开始想的是 OrderRepository，因为它操作订单。后来搞清楚判据是两件事：方法里有 commit 和 rollback 的就是 Service，事务边界是业务概念；另外 cancelOrder 同时用了订单、商品、用户三个 Repository，如果塞进 OrderRepository，仓储之间就要互相依赖了。

第二处是 findById 里我写成了 `WHERE order_id = ?`，因为 SELECT 里那句是 `o.id AS order_id`，我觉得名字对得上。ai 指出这个 order_id 根本解析不到那个别名——WHERE 比 SELECT 先执行，别名在那时候还不存在。它实际解析到的是 order_item 自己的 order_id 列。能跑通纯粹是因为 JOIN 条件 `oi.order_id = o.id` 强制这两列相等，所以过滤哪个都一样。改成 `WHERE o.id = ?` 了。这件事让我有点后怕：以后要是换成 LEFT JOIN，没明细的订单就会莫名其妙变成「订单不存在」。

第三处是白名单和黑名单的写法。检验那道题我一开始觉得 `!"CREATED".equals(s)` 和 `!"CANCELLED".equals(s)` 只是「允许什么」和「禁止什么」的差别，结果算了一下发现后者是「只要不是已取消就拦」——已创建的订单反而取消不了，已取消的倒能再取消一次，两行全错。正确的黑名单是不带感叹号的 `"CANCELLED".equals(s)`。后来发现是任务单里那个示例写错了，我跟着绕了一圈。带不带感叹号完全是两回事，以后这类判断题得代进真值表算，不能凭名字看着像就并列。

还没搞懂的：一是状态多了之后，那些转换规则写在哪。现在是硬编码在 cancelOrder 里的一句 if，如果有五种状态、十条规则，全写在 Service 里会不会太乱，是不是该有个地方集中定义「谁能到谁」。二是今天才知道有些类型在严格模式下加 NOT NULL 列会直接报错——datetime 就是，因为 MySQL 8 默认禁用了零日期。我原来以为「加 NOT NULL 列」要么成功要么失败，现在知道是「看类型」。

ai帮了多少：整套代码骨架、cancelOrder 的结构、三条测试都是任务单给的。今天 ai 帮了两件事。一是实测了加 NOT NULL 列的隐式默认值——int 填 0、varchar 填空字符串、decimal 填 0.00、允许 NULL 的列填 NULL、datetime 直接报错。我当时答的是「不给默认值会填 NULL」，完全反了，看到那张实测的表才转过弯。二是指出 `WHERE order_id` 那个坑，不然我会一直以为自己写对了，因为测试是绿的。

## Day 20

今天做了什么：给 product 表加了 seller_id。这次迁移碰上一个新问题——product 表里没有任何卖家线索，回填不了。所以先造了一个「系统迁移占位」账号，把历史商品全挂给它，然后才走的加列、回填、体检、收紧、加外键那一套。代码上，Product 加了 sellerId 字段（两个构造方法都要改），ProductRepository 六处 SQL 全穿一遍（两处 SELECT、INSERT、UPDATE、toProduct），新增 findBySellerId。ProductService 加了 create 的卖家校验、changePrice 的权限检查、findMyProducts。App 整个重写，因为商品现在必须有主人才建得出来。最后删掉了六个 W1/W2 的老练习文件。

卡在哪里：四处。第一处是「迁移」这个词我压根不懂，检验第一题完全无从答起，后来才明白它就是「结构变了，老数据要跟着搬过去」。这一卡反而让我搞懂了 Day 14 那六步为什么要那么走。

第二处是 insert 的 SQL 我改了列名却没改占位符——列是五个，VALUES 里还是四个问号。跑起来报 Parameter index out of range (5 > number of parameters, which is 4)，我盯着那句话看了半天才对上调。

第三处是 findBySellerId，我把 ps 和 rs 塞进了同一个 try 括号里，结果 setInt 没地方写。后来才知道 try 括号里两个资源是依次初始化的，中间插不进语句，要写成嵌套的两层 try。

第四处最隐蔽：OrderServiceTest 的 setUp 里还在 DELETE FROM user，但 product 现在引用着 user，十条测试全红。我改 ProductServiceTest 的时候加了 DELETE FROM product，却忘了 OrderServiceTest 里有一份一模一样的删表逻辑。

还没搞懂的：Product 的构造方法现在五个参数了，Order 也是五个。传的时候很容易顺序搞错（尤其两个 int 挨着的那种），有没有更好的写法。

ai帮了多少：迁移的三个方案是它摆出来的（造占位账号 / 允许 NULL / 删掉老数据），我选了第一个。代码骨架是任务单给的。今天两个真 bug 是它跑起来抓到的——insert 的占位符和 findBySellerId 的 setInt，这两处编译都过，只有真跑才会炸。另外「App 里只有一个用户，权限检查等于没写」这句也是它点出来的，我原来没想到。

## Day 21

今天做了什么：加了三个方法让卖家能真正管自己的货——putOffSale（下架）、rename（改名）、restock（补货），都复用昨天抽出来的 requireOwner。给 Product.setName 补了校验，原来四个 setter 里只有它一个没检查。测试写到十一条，两套加起来二十一条全绿。

卡在哪里：两处，都跟「我以为的」和「实际的」不一样有关。

第一处是检验第二题。题目问 setStock 里明明有「库存不能为负」的检查，为什么拦不住补货传负数。我答的是「因为 restock 改库存不调用 setStock，直接修改」。错了——restock 里调的就是 setStock，一行没少。真正的原因是 200 加 -100 等于 100，那个数不满足「小于 0」，所以检查根本不会触发。我原来以为模型层的校验是摆设，其实是它管的事情跟我以为的不一样：它只管「结果是不是合法」，管不了「这次减少该不该发生」。

第二处是检验第五题，问「两个调用方都校验过了，凭什么仓储层还要再查一遍」，我完全不知道从哪答起。后来发现题目本身的前提就写错了——cancelOrder 压根没校验 qty，它是从数据库读 item.getQty() 直接传进 addStock 的。所以「调用方的校验靠不住」这句话，在我自己的项目里当场就有一个例子。这也让我明白为什么 addStock 该自己守：它叫「加库存」，传负数进来就是让它做名字说反的事，拒绝是它自己的义务，不是调用方的。

还没搞懂的：库存现在有四个地方会变——下单扣、取消退、补货加，以后可能还有退货和报损。每个地方各自管自己的校验，我只靠「记得都写」来保证不出错。听说真实系统会有一张库存流水表，每次变化都记一条：变多少、为什么变、关联哪张单、什么时候。有了它，库存对不上能顺着查；没有它，只能靠月底盘库发现总数不对，但永远查不出是哪一次弄少的。这个要不要加、怎么加，我还没有头绪。

另外还有一条测试没补：「卖家能改自己的商品名」。我现在跟改名有关的测试只有「空字符串被拦」这一条负面的，没有正面的。如果 rename 里忘了调 repo.save，名字只改在内存里没落库，现在这些测试照样全绿——这跟 buy 那个「库存减了钱没减」是同一类 bug，只有「改完重新查库」才能抓到。

ai帮了多少：三个方法的骨架、setName 的校验写法、十一条测试都是任务单给的。今天它指出我少了一条测试，理由说得挺狠：只测「该拦的拦住了」，不测「该过的能过」，有一整类 bug 会溜过去。另外它今天出题错了一次——说「两个调用方都校验过了」，实际 cancelOrder 没校验，我被这个前提卡了半天。

## Day 22

今天做了什么：给商品加了搜索和分页。新建两个类——ProductQuery 装搜索条件（关键词、价格区间、卖家）和分页参数，Page<T> 装一页数据加总数。仓储层加了 search 和 countSearch，两个共用同一个 buildWhere 拼 WHERE，参数攒进 List 再统一绑定。服务层封装成 search(ProductQuery) 返回 Page。测试从 12 条写到 18 条，全项目 29 条全绿。

卡在哪里：今天犯错最多，记全一点。

第一处，也是今天最大的坑：buildWhere 里我把 `"WHERE 1 = 1"` 写成了没有前导空格的版本。而 search 是 `"SELECT ... FROM product" + buildWhere(...) + " ORDER BY ..."` 这么拼的，于是拼出来变成 `FROM productWHERE`，粘成一个词。六条搜索测试全红，报的是「搜索功能失败」，底下真正的错误是 `You have an error in your SQL syntax ... near '1 = 1 AND name LIKE ...'`。我盯着 `1 = 1` 看了半天，觉得那里语法没问题——问题在它前面那个失踪的空格上。补一个空格就好了。这件事让我明白：**拼接 SQL 片段时，空格是最容易漏、也最难定位的东西**。编译期完全不管，运行时变成「语法错误」，报错位置还偏向后面。

第二处，检验第一题。问 OFFSET 该是多少、写错了会怎样。我答「跳过第 11 到 30 条」，实际只跳过 21 到 30。第 2 页本来就显示 11 到 20，没丢。

第三处，检验第三题。问 ProductQuery 的价格字段为什么用 Double 不用 double。我猜「Double 会给默认值」，说反了——是 double 不能是 null，声明时不赋值就是 0.0。后果比我想的严重：没填最高价，`getMaxPrice() != null` 永远为真，于是拼出 `price <= 0`，一条商品都搜不出来，而且不报错。

第四处，检验第四题完全不会（把 buildWhere 改成拼接、注入串会怎样）。后来才推明白：拼接会把 LIKE 的模式截断成 `%`，而 `%` 匹配一切，所以返回全部商品。这里还纠正了一个我原来信以为真的说法——`'1'='1%'` 其实不成立，注入成功靠的是 `LIKE '%'` 匹配一切，不是那个比较。

第五处，检验第五题。问 search 和 countSearch 为什么不能共用参数 List。我说「会查出来」，实际是直接抛异常：共用的 List 里多了 pageSize 和 offset，countSearch 的 SQL 只有一个 `?`，绑第二个参数时就 `Parameter index out of range`。

还有一处是昨天的尾巴：rename_own 那条测试昨天漏了没补，今天才加。

还没搞懂的：深分页。OFFSET 大起来之后，数据库得先扫过前面所有行再丢掉，`OFFSET 100000` 会很慢。听说可以改成「记住上一页最后一条的 id，从那儿往下取」，但还没细看。另外 `--scan-class-path` 跑出来是 29 条，我一直以为 28 条——多了 HelloTest 里那个 1+1。

ai帮了多少：两个新类的样子、buildWhere 的写法、六条测试都是任务单给的。今天它抓到了那个少空格的 bug——我自己跑的时候只看到「搜索功能失败」，没往下翻那个 Caused by。而且它今天出题也错了一次：说 `'1'='1%'` 是恒真条件，实际是假，还得我按它说的去推，推不通才发现。

## W5 周复盘

（周五没做，挪到 12.01 周二上午补的。）

这周能脱稿说清的：白名单和黑名单的差别。判断「能不能取消」，写成 `!"CREATED".equals(status)` 是把规则翻译成「你是不是我以为的那一个」，答「不是」就拦；写成 `"CANCELLED".equals(status)` 是翻译成「你是不是我要防的那一个」，答「不是」就放行。现在只有两个状态，两句话结果一样，所以看不出好坏。但加了「已付款」「已发货」之后，前者自动把它们挡在外面，后者会让已发货的订单也能取消。而且黑名单还有个坑——手滑多写一个感叹号变成 `!"CANCELLED"`，意思整个反过来：已创建的取消不了、已取消的还能再取消，正好把要防的事全反了。

还有一句也能说清了：PreparedStatement 防注入靠的不是「它更安全」，是「参数不参与 SQL 解析」。SQL 结构先编译成执行计划，参数只是往那个洞里填，洞里有什么单引号、OR、等号都当成普通字符。拼接就不行，因为拼出来的文字会被重新当成语法解析。

还是背的：迁移为什么必须「先允许 NULL、回填、体检、再收紧」这四步。我知道每步在干什么，但要我从头讲清「为什么不能一条 ALTER 干完」，还是得想一下。而且这次迁 seller_id 的第三天，我加 status 字段时因为有 DEFAULT 'CREATED'，一条 SQL 就做完了——这反而把「三步走」的理由搞模糊了，我当时是靠「默认值有没有业务含义」这个判据绕过去的，不是真从原理上想通的。

另外 `WHERE 1=1` 到底解决了什么，我讲得出「方便后面无脑接 AND」，但讲不出「不用它会多难写」，因为我没真写过那种要判断「我是不是第一个条件」的版本。

这周最难受的一次：那个 `WHERE` 前面少空格。buildWhere 里我写的是 `new StringBuilder("WHERE 1 = 1")`，而 search 是 `"SELECT ... FROM product" + buildWhere(...) + " ORDER BY ..."` 这么拼的，结果拼出 `FROM productWHERE`，粘成一个词。六条搜索测试全红，报的是「搜索商品失败」，底下真正的错是 `You have an error in your SQL syntax ... near '1 = 1 AND name LIKE ...'`。我盯着 `1 = 1` 看了半天，觉得那里语法完全正常——问题在它前面那个失踪的空格上。

这件事让我记住一句：拼接 SQL 片段时，空格是最容易漏、也最难定位的东西。编译期完全不管你，运行时变成「语法错误」，报错位置还偏向后面。

一处现在会写得不一样的代码：我觉得 `listAll` 该退休了。有了 `search` 之后，`listAll()` 就等于「不带任何条件、不分页的 search」，这跟 Day 17 删 buy 是同一个情况——新功能让老方法变成了重复入口。而且 `listAll` 现在只有 App 里两处「看看还剩几个商品」在用，改成 search 空条件完全能替代。另外 `ProductService.listAll()` 本身就是 `repo.findAll()` 的一行包装，中间那层也多余。我还没动手删，因为 App 里那段要一起改。

下周想提前知道的一件事：卖家怎么看到自己的货被买了。现在订单只记了「谁买的」（user_id），没记「谁卖的」——卖家得顺着 order_item → product → seller_id 摸过去才知道跟自己有关。这是一条三表 JOIN，还是应该在 order 表上冗余一个 seller_id？如果冗余，一个订单里买了两个卖家的货怎么办？我还没想清。

W5 最大的缺口：卖家看不到订单。买家下单了，卖家完全不知道——这个平台只有一半是通的。二手交易的本质是两个人的事，一个人挂出来、另一个人买走，前者必须知道这事发生了。这比「订单只有两个状态」更急，因为状态解决的是「买家看自己的单走到哪了」，而卖家连单都看不到。

## Day 24–25

给 order 表加了 seller_id。这次迁移的线索比前两次都绕——不在本表，也不像 Day 20 那样完全没有，而是在子表里：订单自己不记卖家，但订单明细指向商品，商品身上有卖家。所以回填要 JOIN 两跳：

```sql
UPDATE `order` o
JOIN order_item oi ON oi.order_id = o.id
JOIN product p ON p.id = oi.product_id
SET o.seller_id = p.seller_id
WHERE o.seller_id IS NULL;
```

三次迁移的线索位置连起来看挺有意思：Day 14 在本表（`order.user_name`）、Day 20 彻底没有（造占位账号）、这次在子表（JOIN 出来）。同一件事，三种难度。

代码上 Order 加了 sellerId 字段（构造方法六个参数了），Repository 的 BASE_SQL 和 runQuery 跟着改，新增 findBySellerId——直接复用 Day 15 抽出来的 runQuery，一行就接上了。Service 加了 findMySoldOrders 和 confirmPayment，状态机第一条规则 CREATED → PAID，只有卖家能确认，只有 CREATED 能确认。

**卡在哪里**：两处。一是构造方法的参数位置，`userId` 和 `sellerId` 都是 `int`，传反了编译器一个字都不说，只会让买家和卖家互换——注释都写在那行了，还是容易看走眼。

二是测试里 `products` 字段是 `ProductRepository`，没有 `create` 和 `putOnSale`，编译报「找不到符号：方法 create(String,double,int,int)，位置：类型为 ProductRepository 的变量 products」。这句报错的形状记住了：**看到「类型为 X 的变量」，就是调错对象了，不是方法不存在。**

**还没搞懂的**：confirmPayment 里那个事务其实是多余的，只有一条 UPDATE，单条语句本身就原子。留着是为了以后加「记账」「发通知」时不用再想。但「什么时候不需要事务」这个判断，我还没有稳定的直觉。

**ai帮了多少**：「seller_id 是快照不是冗余」这个说法是它给的——`unit_price` 早就是快照了，`seller_id` 同理。还有那条「这个字段绑死了『一单一件』的假设，以后做购物车要挪到 order_item 上」，我自己完全没想到这一层。

## 路线调整

今天没写多少代码，但改了整条路线的方向。这件事比写代码重要，单独记。

原本的计划是继续 W6——订单状态机、库存流水表。因为我想找「传统后端 + agent」的岗位，就跟 ai 聊了一次职业方向，结果整条路线被推翻了。

**第一个发现：这类岗位要的不是我理解的那个东西。**

ai 查了现在在招的五份「AI 应用开发工程师」，全部要求 **3–5 年 Java 后端经验 + 本科**，AI 那部分写在「1 年以上经验」或者加分项的位置。技术栈要求也高度一致：Java 基础（JVM、并发）→ Spring Boot/Cloud → MyBatis → Redis/Kafka/ES → 最后才是 RAG/Agent。

也就是说，这是「**一个后端工程师，会接 LLM**」，不是「一个 AI 工程师，懂点后端」。**后端是入场券，AI 是增值项——我的顺序反了。**

其中一份 30–50k 的写得最清楚，它要求「理解流式响应的工程实现与边界问题」「熟悉 token 计费口径、上下文窗口管理、多轮会话的状态持久化」「理解 MCP 的 Client/Server 模型与工具发现-调用-结果回传链路」。**没有一条是「会写提示词」。全是工程问题。**

**第二个发现：时间是倒排的，而且比我以为的紧。**

我大三，2028 年 6 月毕业，2027 年 9–11 月是秋招。但日常实习大三下（2027 年 3–5 月）就能投——**也就是说我只有 4 个月准备出一份能投实习的简历**，不是 18 个月。这个约束一出来，「先把 W6 做完再说」就不成立了。

**第三个发现：我手上有个现成的骨架，自己都忘了。**

ai 翻了我以前的项目 `D://2026summer//web-common`，里面已经有 `Result`、`BusinessException`（还带 code）、`GlobalExceptionHandler`、`MybatisPlusConfig`、`SqlOnlyLogger`、Vite 前端。所以「从零搭骨架」直接缩成了「搬过来改包名」。

**路线改了两次。** 第一版 ai 推荐 JdbcTemplate，理由是「SQL 零改动」。我提了一句「我已经会 MyBatis 和 MyBatis-Plus」，它当场承认自己的理由不成立了——它反对 MyBatis 的理由是「要多学一套」，但我已经会了。改成 MyBatis-Plus + 手写复杂 SQL，理由是市场匹配度更高。**这是今天我唯一一次说服 ai 改结论。**

顺便定下来的几件事：包名 `com.jay.market`（不用 `app.*`，因为观感上像正经工程）；鉴权用 JWT（不选 Session，因为前端 5173、后端 8080 是跨域，Session 的 cookie 要 `SameSite=None` + `Secure`，本地 http 做不到）；前端做，复用 Vite 脚手架；W6 剩下的状态机和库存流水不放弃，插进重构主线当阶段 6。

**今天实际做的（阶段 0 前半）**：开了 `spring-boot` 分支，写了 `pom.xml`（照 web-common 改：Spring Boot 3.5.16、Java 21、MyBatis-Plus 3.5.9、validation、lombok），三个文件——`MarketApplication`、`PingController`、`application.yml`。编译通过，`javac 21.0.12`。

**卡在哪里**：三个坑，全都是环境层面的，跟我写的 Java 代码无关。

第一，`package` 写成了 `src.main.java.com.jay.market`。**目录路径不等于包名**——`src/main/java` 是 Maven 的源码根目录，它本身没有包的含义，剥掉之后剩下的 `com/jay/market` 才是包名。这是我照抄文件路径导致的。

第二，终端里敲 `export JAVA_HOME=...` 报「无法将 export 项识别为 cmdlet」。**export 是 Linux 语法，Windows 终端不认。**

第三，IDEA 报 `程序包org.junit.jupiter.api不存在`。根因在 `secondhand-market.iml` 里：有一条配置把**项目根目录当成了主源码根**，于是根目录那 21 个旧 `.java`（包括 `OrderServiceTest`）全被当主源码编译，而 JUnit 是 test scope 依赖，主源码拿不到。

**还没搞懂的**：第三个坑我用了临时方案——把 `spring-boot-starter-test` 的 `<scope>test</scope>` 删了，让 JUnit 变成主依赖，编译就过了。但这是不对的：测试框架会打进生产包，而且根目录文件被当源码这个根因还在。明天搬文件时一起修（测试移到 `src/test/java`，根目录空了，scope 加回去）。

另外 JWT 我理解了「签名防伪」的原理，但 jjwt 0.12 的 API 跟网上老教程完全不一样，得看官方文档；「token 存 localStorage 会被 XSS 偷」这个安全模型我还没建立起直觉。

**ai帮了多少**：五份 JD 是它查的，「这类岗位本质是后端 + AI」这个判断是它给的，「4 个月不是 18 个月」这个倒排也是它算的。三个环境坑都是它定位的——其中 `.iml` 那个，它是直接读文件读出来的，我盯着 IDEA 界面看了半天没看出问题在哪。路线两次修正，一次它提的，一次我反驳的。

## 踩坑档案 · IDEA 的 .iml 与「根目录当源码根」

单独拆一节，因为这是工具层面的坑，跟哪天做什么无关，以后换个项目还会遇到。

**现象**：测试类写好了，`import org.junit.jupiter.api.Test` 报「程序包不存在」，一共九个错。但文件明明就在 `src/test/java` 下，`pom.xml` 里 `spring-boot-starter-test` 的 `<scope>test</scope>` 也没写错。

**根因**：`secondhand-market.iml` 里有这一条

```xml
<sourceFolder url="file://$MODULE_DIR$" isTestSource="false" />
```

它把**整个项目根目录**当成了主源码根。`src/test/java` 在根目录里面，被它递归包含，于是那个测试文件同时拥有「测试源」和「主源码」两个身份——冲突时按主源码算，而主源码看不到 test scope 的依赖。

**为什么拖了两天才解决**：昨天我把根目录那 21 个文件挪进 `legacy` 并排除，症状消失了，但那条配置一个字没动。今天测试文件回到 `src/test/java`，立刻原样复发。**挪文件只是让症状看不见，配置才是病根。**

**解法**：关闭项目 → 删掉 `secondhand-market.iml` → 重新打开，让 IDEA 从 `pom.xml` 重新生成一份。新配置里 `src/main/java`、`src/main/resources`、`src/test/java`、`src/test/resources` 是分开声明的，那条「整个根目录」没了，红全部消失。

**顺带搞懂的机制**：IDEA 2026 把模块配置存在**项目外面**——

```
AppData\Local\JetBrains\IntelliJIdea2026.2\projects\<项目名>.<哈希>\external_build_system\modules\
```

项目里的 `.iml` 只存「额外元素」（`AdditionalModuleElements`），`misc.xml` 里那句 `<option name="ExternalStorageConfigurationManager" enabled="true"/>` 决定了这一点。

**所以有两个反直觉的地方**：一是改配置不能只盯项目里的 `.iml`，真正的配置在 AppData 下；二是那条错误的根目录配置**在 Project Structure 界面里根本看不到**——因为 UI 显示的是 Maven 导入的那份，`AdditionalModuleElements` 是叠加上去的隐藏层。这也是我当时在界面上找了半天没找到的原因。

**下次再遇到怎么判断**：IDEA 报「XX 包不存在」，如果代码和依赖都确认没问题，先怀疑 source root 配错，而不是怀疑依赖没下载。直接去 `external_build_system\modules\` 下看真实配置，比在界面上翻快得多。

**根上的原因**：这个项目是「先有普通 Java 项目、后加 pom.xml」，IDEA 把两套模块配置叠在了一起。新建项目用 **File → New → Project → Spring Boot** 一开始就是对的，不会有这个坑。

## 阶段 1 · 实体与第一个 Mapper

今天做了什么：四个实体（Product、User、Order、OrderItem）和四个 Mapper 建起来了，启动类加了 `@MapperScan`，写了两条测试验证链路——查得到、写得进。两条都绿。

**但今天大部分时间没花在写代码上**，都耗在上面那个 `.iml` 的问题上了。

**第一件事：测试文件放错了地方。**

我建测试类的时候放进了 `src/main/java/com/jay/market/mapper/`，报的还是同一批「JUnit 包不存在」。挪到 `src/test/java` 才对。

这件事让我记住一句：**Maven 用目录区分依赖可见性，不看文件名、也不看注解。** 叫 `ProductMapperTest`、加 `@SpringBootTest`，都没用——只要它在 `src/main/java` 下，就是主源码。

顺带一个能自检的规律：**`src/main/java` 下永远不该有 `*Test.java`。** 看到就是放错了，不用推导。

**第二件事：三个实体的字段跟数据库表对不上，一共六处。**

全是「编译过、运行炸」的类型：

- User 里有个 `history` 字段，表里根本没这列（Day 7 内存版时代的遗留，现在有订单表了，它是死代码）
- `createAt` 少写了一个 d，数据库列是 `created_at`，驼峰应该是 `createdAt`
- Order 的 `status` 用了 Integer，但数据库是 varchar(20)，值是 `CREATED`
- OrderItem 的 `productName` 是 JOIN 出来的，没加 `@TableField(exist = false)`
- OrderItem 缺 `id` 主键，`selectById`、`updateById`、`deleteById` 全都没法用
- OrderItem 缺 `orderId`，插入时 NOT NULL 约束会炸

另外四个实体里只有 Product 加了 `@TableId(type = IdType.AUTO)`，另外三个靠 `application.yml` 的全局 `id-type: auto` 兜着。能跑，但不一致——以后改了全局配置，这三个会突然变成雪花算法生成 id。

**这些错误的共同点是编译器全放行。** 只有真正生成 SQL 打到数据库才暴露。所以「编译通过」在 MyBatis 项目里说明不了什么，得写个冒烟测试、四个 Mapper 各查一次才算数。

还没搞懂的：`@TableField(exist = false)` 的边界在哪——除了 List 和 JOIN 出来的字段，还有什么情况该用。另外时间字段到底该用 `LocalDateTime` 还是 `String`，我现在两个实体用 LocalDateTime，但 legacy 里原来全是 String，不确定真实项目里哪种更常见。

ai帮了多少：`.iml` 那个问题的定位是它做的——它直接读了磁盘文件（包括 AppData 下的外部配置），我盯着 IDEA 界面看了半天没找到。六处实体错误也是它对着 `SHOW COLUMNS` 的输出逐列核出来的，我自己只看到「代码写完了」，没意识到一个字段都没验。路线今天没动，照着阶段 1 走。
