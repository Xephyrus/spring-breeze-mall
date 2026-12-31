# 代码质量提升规划（2026-12）

> 结论先说：**运行时很新，代码很旧**。
> Java 25 / Spring Boot 4.2 / Jackson 3 / Flyway 都在现代栈上，但代码组织仍是十年前的
> 「接口 + ServiceImpl + 到处 new Wrapper」模式。要提升的不是版本，是**分层、契约、边界、门禁**。

本文所有数字来自仓库实测（`backend/` 与 `apps/`），不是估算。

---

## 执行进度

### S0 质量门禁与基线 —— 已完成（2026-12-05）

| 项 | 落地 | 结果 |
|---|---|---|
| 格式守门 | `spotless-maven-plugin 3.12.0` + `palantir-java-format 2.103.0`，`ratchetFrom=origin/main` | `pnpm format:java` / `format:java:check`；CI 只检查改动文件 |
| 架构规则 | 新增 `backend/architecture-tests` 模块 + `archunit-junit5 1.5.1` | 4 条规则冻结存量：字段注入 / 实体出参 / Hutool 依赖 / 分层方向 |
| 静态分析 | `-Pquality`：JaCoCo 0.8.16 + PMD 7.17 + SpotBugs 4.10.5 | 三份报告 + `scripts/check-java-quality.mjs` 预算门禁 |
| 基线 | `backend/.quality/baseline.json` | PMD **113** 条、SpotBugs **395** 条、行覆盖率 **25.4%** |
| CI | `backend.yml`：`-Pquality test` → 预算校验；`fetch-depth: 0` | 只拦增量，不因存量违规变红 |

JDK 25 工具链验证结论（踩坑记录）：

- palantir-java-format **2.57.0 不可用**（`NoSuchMethodError: Log$DeferredDiagnosticHandler.getDiagnostics`），
  升到 2.103.0 正常；
- PMD 规则集**不要写 `xsi:schemaLocation`**（远程 XSD 校验在受限网络下报 XML validation error）；
- PMD 7 解析不了支付宝 SDK 泛型（`SemanticException`），已按文件排除，避免 CI 日志噪音；
- SpotBugs 4.10.5 / JaCoCo 0.8.16 对 Java 25 字节码工作正常。

### S0 门禁自审（2026-12-05，review 后修正）

| 发现 | 处理 |
|---|---|
| **报告过期盲区**：脚本只读 `target/*.xml`，源码改了但没重建时会拿旧报告通过；报告还可能与当前排除配置不一致 | 已修：报告必须比模块源码 + `.quality` 配置都新，否则直接失败；PMD 报告里出现 `<error>`（解析失败）也失败 |
| **SpotBugs 排除过宽**：`EI_EXPOSE_REP` 全量排除，遮住 124 条 | 已收窄到 `cn.breeze..*.entity..*`（Lombok/JavaBean 取舍），剩 124 条落在 service/support/message 里，属于真问题候选，基线从 271 → **395** |
| **spotless 在 push 到 main 时失效**：`origin/main` 已等于 HEAD，ratchet 一个文件都不查 | 已修：CI 取 `pull_request.base.sha` / `event.before`，全 0 时回退 `origin/main` |
| **Controller 可绕过 Service 直连 Mapper** 无规则 | 已加硬规则（当前 0 违规，不冻结）：`controllersMustNotDependOnMappers` |
| `--update` 可能悄悄放大基线 | 已修：打印 `old → new` 三项变化，PR 里可审 |

已知未覆盖（留到后续阶段，不是遗漏）：

- `@Resource` / `@Inject` 字段注入：全仓库 0 处，ArchUnit 规则目前只认 `@Autowired`，加注解时再扩；
- 复杂度规则（Cyclomatic/Cognitive/GodClass）：会一次产生数千条基线，放到 S3 拆域时按模块引入；
- 覆盖率爬坡：预算只防下降，S4 再设「核心域 ≥60%」并逐 sprint 抬升；
- `MODULES` 名单硬编码：新增模块时要记得加进脚本（已写注释）。

**SpotBugs 基线口径调整**：`EI_EXPOSE_REP2`（构造器把入参存进字段）改为**全局排除**。
原因不是嫌吵，而是构造器注入改造后这类告警变成系统性误报——Service/Mapper/Cache 都是容器共享单例，
`this.x = x` 就是设计意图。注意只排除"存入"方向；`EI_EXPOSE_REP`（getter 直接返回内部集合）
仍只在 entity 包排除，业务类里的真实泄漏保留。基线 SpotBugs 342 → **223**，属于口径变化，不是修了 bug。

基线里的真问题（S1 起逐步修）：

- `NP_NULL_ON_SOME_PATH_FROM_RETURN_VALUE` **29** 条：NPE 风险；
- `CT_CONSTRUCTOR_THROW` **18** 条：构造器抛异常（可能留下半初始化对象）；
- `WMI_WRONG_MAP_ITERATOR` **7** 条：`entrySet` 遍历写错，性能与语义都有问题。

一条**误报**的更正：`EQ_OVERRIDING_EQUALS_NOT_SYMMETRIC` 最初看像真问题（58 条 DTO 继承了 `PageVO`
且 `callSuper = false`），实测是 Lombok 误报：`javap` 确认父子类都生成了 `canEqual`，
`jshell` 跑 `dto.equals(vo)` / `vo.equals(dto)` 都是 `false`，对称成立；SpotBugs 不认识 Lombok
生成的 `canEqual`。已按 entity 包排除（不是全量），基线 SpotBugs 395 → **340**。

### S1 进度（2026-12-05）

| 切片 | 结果 |
|---|---|
| goods | **20 文件 / 107 字段** 完成（详见下表） |
| statistics | **14 文件 / 44 字段** 完成；测试全绿、回归 14/14、基线 store 205.4 → 198.2 KB |
| order | **已尝试、已回退**：153 字段改完后 12 failures / 11 errors。根因是 3 个服务（OrderServiceImpl / AfterSaleServiceImpl / CartServiceImpl）保留了「字段为 null 就 new 一个 support」的懒 getter，10 个测试类靠它在运行时补依赖；构造器注入后这些字段必然非 null，懒 getter 无法保留（final 不能赋值）。正确做法是**测试先行**：先把这 10 个测试改成显式构造 support（用 mock 构造真实 support），再迁移服务本身 |
| wechat / system / store / permission / live | 5 个域合计 **34 文件 / 105 字段** 完成（同批推进；都没有显式构造器与 DI 懒初始化，纯机械替换） |
| payment / appointment / wallet / procurement / im / verification / sms / wxchannels / message / page / stock / system | 12 个域合计 **51 文件 / 170 字段** 完成（同上，先扫过懒初始化，命中的都是业务判空） |
| promotion | **20 文件 / 91 字段** 完成；`AbstractPromotionsServiceImpl` 抽象基类保留字段注入（子类无法自动转发 super 参数，需另行设计），`LotteryServiceImpl` 保留构造器上的 `@Autowired`（两个构造器，必须显式指定） |
| connect / finance / file / search / logistics | 5 个域合计 **7 文件 / 20 字段** 完成；`GoodsSearchServiceImpl` 手写构造器扩到 5 参，`Kdniao/Kuaidi100Plugin` 去掉单构造器上多余的 `@Autowired` |
| **Controller 批（manager / buyer / im）** | **305 文件 / 552 字段** 完成：249 个控制器 + api 模块其它类；同时把 `AbstractDelayQueueListen` 改成 protected 构造器 + 子类 `super(cache)` |
| member / distribution | **63 文件 / 212 字段** 完成；member 的 `MemberServiceImpl`（14）+ 4 个 support（9）因懒 getter 暂缓 |
| order（第一批） | **27 文件 / 107 字段** 完成：10 个已有显式构造器的 support 类（删空无参构造、字段 final）+ 17 个普通类；`OrderStatusSupport` 构造器补 `OrderMapper` |
| 零散收尾 | **21 文件 / 24 字段**：RedisCache、TokenUtil、LimitInterceptor、GoodsIndexServiceImpl、RocketmqTimerTrigger、SystemLogAspect、各 interceptor/config/listener 等；`AbstractDelayQueueMachineFactory` 改 protected 构造器 + 子类 `super(cache)` |
| 4 个懒装配服务 | OrderServiceImpl(26) / AfterSaleServiceImpl(12) / CartServiceImpl(8) / MemberServiceImpl(14)：懒 getter 改成**非赋值回退**（`return x != null ? x : new X(...)`），字段 final 化，删 4 个测试用 setter |
| 单行 `@Autowired` | PaidMemberManager / PaidMemberBuyer / PaidMemberRender / PaidMemberCashier / MemberBenefitExecute 共 9 字段 |
| 冗余注解 | `@RequiredArgsConstructor(onConstructor = @__(@Autowired))` 5 处简化为 `@RequiredArgsConstructor`；清理 `SystemLogAspect` 里注释掉的字段 |
| promotion 抽象基类 | `AbstractPromotionsServiceImpl` 3 个依赖改 protected 构造器；7 个子类全部生成显式构造器并 `super(...)`，自有依赖逐个赋值 |
| cart/member support 收尾 | 7 个 support 类全部迁移：给 `CartServiceImpl` 补 9 个依赖、`MemberServiceImpl` 补 3 个依赖，回退分支改为传全参；support 的「显式全参构造 + 空无参构造」组合删掉无参部分 |
| S2 第 72 批：方案 B 收口 | 订单 `orderItems` 判定不做：`OrderItemVO` 用 `name`/`goodsPrice`，实体用 `goodsName`/`unitPrice`，前端 88 处读 `goodsName`，换成 VO 会全挂；补同名字段则一个 VO 两套语义。方案 B 安全子集到此结束（3 批 6 个 VO 20 个字段），剩余均需先拆缓存模型或产品级字段重命名 |
| S2 第 71 批：方案 B 第三批 | `SeckillVO.seckillApplyList` 换成 `List<SeckillApplyVO>`（超集，只多 id/createTime），allowlist 登记 2 条。**判定 `CartSkuVO.goodsSku` 不做**：购物车数据以 `CartSkuVO` JSON 存在 Redis、回读后继续用实体字段做价格/分销计算，换视图或 `@JsonIgnore` 都会让缓存回读丢实体；要做得先拆缓存模型。连带 `TradeDTO.canUseCoupons`、`CartVO.couponList` 一起跳过 |
| S2 第 70 批：方案 B（1）/（3） | `AdminUserVO`、`ClerkVO` 的 `roles`/`menus` 换成 `RoleVO`/`MenuVO`/`StoreRoleVO`/`StoreMenuVO`；`LivePollingDataVO` 的 `liveDetail`/`goodsList`/`liveCoupon`/`liveCouponReceives` 换成 `LiveRoomVO`/`LiveGoodsVO`/`LiveCouponVO`/`MemberCouponVO`（缓存里也改存视图）。allowlist 登记 14 条。**（2）订单 `orderItems` 判定不做**：`OrderItemVO` 只有 13/31 字段，前端在读 `goodsName`/`unitPrice`/`flowPrice`，换过去会丢字段 |
| S2 第 69 批：方案 B 第一刀 | 新建 `GoodsSkuBriefVO`（17 字段），把 `PointsGoodsVO.goodsSku`、`BargainActivityGoodsVO.goodsSku` 从整包 `GoodsSku` 实体换成精简视图；对 `toPointsGoods` 的反向映射不动（实体本身没有 goodsSku 属性）。契约 diff 判为破坏性，已在 allowlist 登记 3 条。**补扫修正清单**：上一版漏了 33 处 `List<实体>` 嵌套，已在文档补齐，并列出「已有扁平 VO / 需新建 VO」对照 |
| S2 第 68 批：放开 BaseEntity.id | `BaseEntity.id` 去掉 `@Schema(hidden = true)`（其余审计字段仍隐藏）。契约里**补出 107 个 schema 的 id**，前端不再需要 `& { id?: string }` 兜底（已清掉 `member/benefit` 那处）。契约 diff 判定非破坏（新增 65 项）；三端 typecheck / 单测 / 后端全量测试 / 质量闸全过 |
| S2 第 67 批：基类字段缺口盘点 | 扫描全仓 VO/DTO，输出 `docs/openapi/base-fields-gap.md`。**修正上一批的归因**：不是 springdoc 不展开继承，而是 `BaseEntity` 给 6 个审计字段标了 `@Schema(hidden = true)`；运行时 JSON 有、契约里没有，属类型保真问题。盘点结果：1526 个 schema 里 1243 个（81.5%）缺 `id`；14 个 VO 嵌套实体涉及 15 个接口；3 个 VO 直接继承 BaseEntity。给出 A/B/C 三方案与实施顺序 |
| S2 第 66 批：修「绑定日志」tab | 前端请求 `/customerRelation/logs`（后端无此路由）、参数也对不上，tab 必然空。**后端补 `GET /manager/distribution/customerRelation/log/page`**（`DistributionCustomerRelationLogSearchParams` + 服务 `logPage`），支持 memberName/memberMobile/changeType/startDate/endDate；前端换到新路由并按 `DistributionCustomerRelationLogVO` 改表头。新增 `DistributionCustomerRelationLogPageTest`（2 例），覆盖率 24.39% → 24.56% |
| S2 第 65 批：修 ArticleVO 数据损坏 bug | `ArticleVO` 补 `categoryId` / `content` / `type` 三个字段（列表 SQL 只 select 部分列，列表里 content 为 null；详情接口从实体映射带正文）。修好三处受影响页面：管理端编辑文章（原会清空正文）、管理端隐私协议、卖家端公告详情（原渲染空白）。新增 `ArticleVoMappingTest` 守住映射；快照与前端类型已重新生成，契约 diff 判定为**非破坏**（新增 10 项） |
| S2 第 64 批：收尾 | `live` 的建房/改房/审核消息 3 个写接口接入契约，删掉 `postSendMessage`（后端无发送接口、零调用）；`order` 的微信补报返回 `String` 标注。补 `docs/openapi/README.md` 的「前端类型化推进情况」章节，记录两类系统性问题（springdoc 不展开继承字段、VO 缺字段导致页面静默失败）。**发现一个数据损坏级 bug**：`ArticleVO` 没有 `content`/`categoryId`，编辑文章页读到空值并在保存时覆盖原内容 |
| S2 第 63 批：other.ts | 楼层装修新增/编辑、站内信分页、店铺发送分页、会员消息分页、反馈详情 6 个接口接入契约。视图侧修掉站内信页三处分页的 `res.result` 空值解引用 |
| S2 第 62 批：goods / statistics | 商品域 4 个 + 统计域 8 个接口接入契约。删掉 5 个死函数（分类参数 3 个：路由不存在；退单统计 2 个：URL 写成 `/statistics/refund/order/*`，后端是 `/statistics/refundOrder/*`），全部零调用 |
| S2 第 61 批：distribution / setting | 分销域 12 个接口 + 设置域 6 个接口接入契约。删掉 7 个死函数（`getDistributionSetting`、`/setting/{experience,point,kuaidi}` 的 get/set 共 6 个）。**发现问题**：`getDistributionBindLogPage` 的 URL（`/customerRelation/logs`）与查询参数（memberName/changeType vs memberId/bindTimeStart…）两处都对不上后端，「绑定日志」tab 必然拿不到数据，已在代码里写明待产品确认 |
| S2 第 60 批：promotion.ts | 促销域 15 个接口接入契约（拼团/砍价/优惠券活动/秒杀/满减/积分商品/礼品卡活动）。删掉 2 个死函数：`getPromotionGoods`（前端写 `/promotion/{id}/goods`，后端是 `/promotion/promotion/{id}/goods`）、`getActivityCouponList`（后端无此路由），两者均零调用。视图侧去掉一处恒假比较（`validMonthsAfterActivate === ""`，契约里是 number） |
| S2 第 59 批：index.ts | 基础接口接入契约（城市/首页统计/待办/管理员信息/部门/角色/菜单/店铺菜单/文件/视频号 4 个/敏感词/计量单位/文件目录）；**删掉 12 个死函数**（短信验证码 4 个、IP 信息、按用户名搜人、用户全量、部门搜索、店铺权限、消息 getByCondition、消息详情、ali 下载——后端全无这些路由且零调用）。视图侧修掉首页统计的空值崩溃风险、角色编辑会**就地改写表格行**的问题 |
| S2 第 58 批：finance + 小文件 | `finance`（三个报表 + 退款分页）、`common`（子地区）、`timed-task`（任务列表）、`logistics`（新增/编辑）接入契约类型；`paid-member` 后端返回 `ResultMessage<Object>`，加注释说明为何保持宽松。`region.vue` 去掉 4 处 `as ApiResult<RegionApiItem[]>` 强转与本地手写类型，改用契约 `RegionVO`，并给可选的 `id`/`name` 补兜底 |
| S2 第 57 批：member / order 两域 | `api/member.ts`、`api/order.ts` 接入契约类型（充值/余额/提现/会员统计/权益详情、投诉/微信订单/操作日志/发票/收款/退款）。清掉两个指向不存在端点的函数（`getMemberAll`、`getLogisticsChecked`）；删掉 `benefitCode`（后端实体没有该字段，却一直在提交）。**记录一个契约缺口**：springdoc 不展开 `BaseEntity` 继承字段，实体型 schema（如 `MemberBenefit`）缺 `id` |
| S2 第 56 批：视频号直播间详情页重写 | `promotions/live/live-detail.vue` 按 `StudioVO` 重写为只读详情（描述列表 + 三张图预览 + 商品表），删掉空转的「保存」按钮、恒为空的「库存」列、两个 no-op 函数。**纠正上一批的判断**：该页字段与 `StudioVO` 是对得上的（我拿 `LiveRoomVO` 比了，属两套功能）；真正的问题是访问了 `Commodity` 上不存在的 `thumbnail`/`quantity`。顺带修掉装修页两处空值解引用，并把会原地改写接口返回值的 `splice` 改成 `slice` |
| S2 第 55 批：live 域做深 | `types/vo/live.ts` 的 3 个手写类型改为引用契约（`LiveRoomVO` / `LiveCouponVO` / `LiveGoodsVO`），去掉 `[key: string]: unknown` 兜底；**12 处类型错误全部是字段级不匹配**：`streamerName`/`streamUrl`/`status`/`originPrice`/`originalPrice` 等后端根本没有的字段（死兜底），以及一处真·类型建模错误——商品选择器给的是 `GoodsSkuVO`（SKU 主键是 `id`，市场价叫 `original`），却按直播间商品行声明 | S2 收尾中 |
| S2 第 54 批：契约类型生成（小样） | `scripts/gen-api-contracts.mjs` 把 4 份快照转成 TS 类型（合计 1.78MB，gzip 94KB）输出到 `packages/shared/src/contracts`；`api:types` / `api:types:check` 两个命令，后者已接进 `ci:precheck`。冒烟用例 `contracts-smoke.ts` 当场抓出我写错的字段名（`brandName` → 实际是 `name`）。实测 typecheck 增量 0.1s（TS 惰性解析，没被引用的大文件不解析） |
| S2 第 53 批：裸返回收口 | 7 个非 `ResultMessage` 接口清零：4 个改 `ResultMessage` 包裹（品牌列表、直播拉黑分页、分类参数、分类关联品牌），2 个微信服务器校验按协议保持纯文本，1 个长轮询把 `Object` 改成 `DeferredResult<ResponseEntity<Object>>`（不能包）。前端只有 1 处消费代码需要改。**顺带补上门禁漏判**：新增「响应体外形变化」判定（`List<X>`→`ResultMessage<List<X>>` 此前查不出来）+ `breaking-allowlist.json` 显式放行机制 |
| S2 第 52 批：快照瘦身 | 快照改为「只保留契约结构」：删 description/summary/title/example/x-*，单行压缩（2.57MB → **1.0MB**），保留 operationId 与 tags。**踩坑**：按 key 名删描述会误删业务字段 `description`/`title`（`TimedTaskVO` 等 58 处），必须对 `properties` 下的 key 豁免；破坏性 diff 门禁当场报出，改完复测通过 |
| S2 第 51 批：金额约束收尾 | 剩下 4 个含金额字段的请求体补 `@PositiveOrZero`（分销招募最低自购额、付费会员价格、积分商品 2 个价格、视频号商品 2 个价格），5 个写接口补 `@Valid`。全仓重扫：**仍裸奔的金额请求体字段 = 0** | S2 收尾中 |
| S2 第 50 批：金额入参约束 | 4 个含金额字段的请求 DTO 补 `@PositiveOrZero`（优惠券面额、满减门槛、砍价 5 个价格、采购 2 个价格），对应 6 个写接口补 `@Valid`；新增 2 个 MockMvc 用例锁定「DTO 校验失败 → 400 + code 4002 + 字段说明」。**顺带确认：springdoc 不会把 `@PositiveOrZero` 写进 schema**，所以契约 JSON 无变化、只有指纹变化——正是改用指纹门禁的原因 |
| S2 第 49 批：@Validated 生效 | 31 个控制器有 119 个参数约束注解但类上没有 `@Validated`，约束全部不生效；补齐后 `@Min(1)`（加购数量）、`@Min(0)`（退款金额）、`@NotBlank`（核销码）等开始真正拦截。新增 `@WebMvcTest` 用例证明 `num=0/-3` 在真实控制器上返回 400。**顺带发现「快照新鲜度」按 git diff 判断会误报**（补 `@Validated` 不改变契约），改为 `contract.sha256` 源码指纹 |
| S2 第 48 批：OpenAPI 快照 | 新增 `scripts/openapi-snapshot.mjs`（起三个服务 → 拉 `/v3/api-docs` → 规范化排序 → 写 `docs/openapi/*.json`，共 1213 个操作）+ `scripts/check-openapi-diff.mjs`（破坏性 vs 新增分类：删接口/删参数/新增必填参数/响应少字段/类型变化）；CI 加两步「改了 Controller 必须更新快照」+「快照 vs 基线做破坏性 diff」 |
| S2 第 47 批：4xx 统一 | 全局异常处理补齐入参类异常：缺查询参数 / 缺路径变量 / 请求体不可解析 / 方法参数校验未通过（Spring 7 的 `HandlerMethodValidationException`）统一 **HTTP 400 + code 4002 + 可读原因**，另加 405 / 415 / 404 的统一响应体；新增 13 个测试（8 单元 + 5 MockMvc 走真实 MVC 链路） | S2 收尾中 |
| S2 第 46 批：清零收尾 | 消息/售后日志/版本/预约配置/类目参数/库存流水/坐席设置/微信同步日志/支付推荐/订阅消息/搜索筛选器 12 个接口；`GoodsRelatedInfo` 从 `entity.dos` 移到 `entity.vo`；**Controller 基线归零**，规则「Controller 不得返回实体」转为**硬规则**（探针验证可拦） | S2 完成 |
| S2 第 33 批：FullDiscountVO 收尾 | 最后一个继承实体的 VO：`FullDiscountVO` 扁平化 + 5 处 `instanceof` 改为实体临时字段判断；**VO 基线归零**，规则「VO/DTO 不得继承实体」从冻结转为**硬规则**（探针验证可拦） |
| S2 第 12 批：VO 继承规则 | 新增 ArchUnit 规则「`entity.vo(s)`/`entity.dto` 不得继承 `entity.dos`」，存量 46 个进冻结基线；已用临时探针验证规则能拦住新增；架构规则 10 → 11 |
| S2 第 11 批：P1 收尾 | `OrderReceiptDTO`、`OrderComplaintVO`、`MemberCouponVO`、`MemberEvaluationVO`、`AppointmentWorkOrderVO` 扁平化（预约电话加 `@Sensitive(PHONE)`）；恢复三个 VO 的构造器（改用既有 mapper），新增 `OrderConvertMapper.toComplaint` 供更新场景 |
| S2 第 10 批：Order 视图扁平化 | 新增 `OrderBaseVO` + `OrderSnapshot` 只读接口；`OrderVO`/`OrderInfoVO` 不再继承 `Order`，`OrderDetailVO.order` 改为 `OrderInfoVO`；`AllowOperation` 两份近 200 行重复构造器合并为统一判定（detail/list 两种语义显式区分） |
| S2 第 9 批：P1 礼品卡/店员 | `GiftCardCashCredentialVO` / `GiftCardCashMemberCardVO` / `GiftCardUsageRecordVO` / `ClerkVO` 扁平化：**剔除 `cardSecret`（卡密）**、会员手机号脱敏；删掉 `setCardSecret(null)` 手工补救 |
| S2 第 8 批：P0 密码泄露 | `AdminUserVO`/`SeatVO` 不再继承实体（剔除 `password`）：管理员列表与管理员自身信息、坐席列表；修掉 `SeatServiceImpl.seatVoList` 里 `(SeatVO) item` 的必然 ClassCastException；新增 2 个 JSON 断言测试钉住"响应不含 password"；基线 346 → 345 |
| S2 第 7 批：AfterSale | `AfterSaleVO` 不再继承 `AfterSale`（退款账户字段只保留脱敏卡号/户名/开户行）；新增 `BANK_CARD` 脱敏策略与 `AfterSaleConvertMapper`；买/卖/管理端 7 个写操作 + 统计退款 2 个列表改返回 VO；基线 355 → 346 |
| S2 第 6 批：Store 管理端/商家端 | `StoreManagerController` 6 个 + `StoreUserController.getStoreInfo` 1 个接口改返回 `StoreVO`（复用上批扁平化成果）；`disable`/`enable` 无返回数据，类型收为 `Object`；基线 362 → 355 |
| S2 第 5 批：StoreAddress | 新建 `StoreAddressVO` + `StoreAddressSaveDTO`；商家端 4 个 + 买家端 2 个接口改走 VO/DTO；基线 368 → 362 |
| S2 第 4 批：StoreVO 扁平化 | `StoreVO` 不再 `extends Store`，改为显式 23 个字段（剔除 yzfSign/yzfMpSign/merchantEuid）；新增 `toPublicVOFromStoreVO` 供列表接口二次映射；管理端/商家端店铺列表与设置页随之安全 |
| S2 第 3 批：Store（公开面） | 新建 `StorePublicVO`（显式字段，剔除 yzfSign/yzfMpSign/merchantEuid/memberId/memberName/storeEndTime/storeAddressIdPath）；买家端店铺列表、IM 店铺信息、店铺详情 3 个接口改用它；**修复匿名白名单 `/buyer/store/**` 下的支付渠道标识泄露**；基线 370 → 368 |
| S2 第 2 批：MemberAddress | 新建 `MemberAddressVO` + `MemberAddressSaveDTO`（入参不再收实体，防伪造成员地址）；替换买家端 5 个 + 管理端 3 个接口；基线 378 → 370 |
| S2 第 1 批：Member | `MemberConvertMapper.toMemberVO`；`MemberBuyerController`(6)、`StorePassportController`(2)、`StoreUserController`(1)、`MemberManagerController`(3) 共 12 个接口改为返回 `MemberVO`（不含密码，手机号脱敏）；控制器返回实体基线 390 → 378 |
| 安全：删除反射工具类 | 新建 `PayParamCodec` 替代支付宝回传参数反射编解码；`PageUtil` 的通用查询反射收为私有方法；**删除 `cn.breeze.common.utils.BeanUtil`**；规则改为「安全包禁用反射」 |
| 安全：鉴权去反射 | `OperationalJudgment` 改为显式取值函数 `(o) -> o.getMemberId()`，替换 121 个调用点（71 处对象本身没有该字段，显式传 `o -> null`，与原反射结果一致）；新增规则「安全包不得依赖反射工具 BeanUtil」；架构规则 9 → 10 |
| S1 收尾：宽捕获预算 | 384 处 `catch (Exception/Throwable)` 冻结为预算（`baseline.json: broadCatches`），新增一处即失败；分类：重抛 92 / 带堆栈日志 225 / 有据可查的忽略 67 |
| S1 收尾：日志丢堆栈 | 8 处 `log.error("..." + e.getMessage())` 改为把异常作为参数（文件插件 7、重试切面 1）；门禁新增「日志只打 getMessage」扫描 |
| S1 收尾：空 catch | 21 处空 `catch (Exception)` 全部处理：7 处补日志（视频号同步 4、报表导出 2、分销绑定 1），14 处补「有意忽略：原因」注释；质量门禁新增空 catch 扫描；**PMD 112 → 106** |
| MapStruct 第 12 批：清零 | 新增 `Permission/Page/Live/File/Distribution/Message/Statistics/Procurement/Stock/System/Wechat` 共 11 个 mapper；剩余 21 处全部替换；删除项目内 `BeanUtil.copyProperties` 包装方法；**43 → 0**，两条冻结规则基线清空（0 KB ⇒ 硬规则） |
| MapStruct 第 11 批：order + promotion | `OrderConvertMapper` 扩到 20 个方法、`PromotionConvertMapper` 扩到 18 个，替换 order 9 处 + promotion 11 处；**63 → 43**；两个域清零 |
| MapStruct 第 10 批：member | 新增 `MemberConvertMapper`（10 个方法）+ `MemberEvaluationAssembler`，替换 member 域 10 处反射拷贝；**73 → 63** |
| MapStruct 第 9 批：goods | 新增 `GoodsConvertMapper`（8 个方法），替换 goods 域 9 处反射拷贝；**81 → 73**；冻结基线 10dbceb7 77.9→77.5 KB、890eab62 5.1→4.6 KB、a77685dd 6.2→5.3 KB |
| MapStruct 第 8 批：规则固化 | 新增 2 条冻结规则（不得新增 hutool `BeanUtil` / Spring `BeanUtils` 依赖），存量 81 处进基线；架构规则 7 → 9 |
| MapStruct 第 7 批：实体收口 + 规则 | `StoreFlow`/`PromotionGoods`/`StoreDetail` 装配移出实体，删 3 个死构造器（`Coupon(CouponVO)`/`Seckill(SeckillVO)`）；新增 2 条 ArchUnit 规则（`entity.dos` 不得依赖 `convert`、不得用 hutool `BeanUtil`），零违规；**89 → 81**；SpotBugs 218 → 216 |
| MapStruct 第 6 批：Order/OrderItem | 新增 `OrderAssembler` / `OrderItemAssembler`，把订单与明细构造器里的 6 段反射拷贝 + 业务初始化搬到服务层；`setTradeType` 提升为 public 供装配器调用；3 个测试改用装配器；**95 → 89** |
| MapStruct 第 5 批：B 方案试点 | `Trade` 实体去掉构造器内三段反射拷贝，新增服务层 `TradeAssembler` 显式装配（地址→交易→价格，顺序与原实现一致）；**98 → 95** |
| MapStruct 第 4 批：VO 构造器 | 新增 `OrderConvertMapper`(4) + `PromotionConvertMapper`(4)，替换 8 个 VO 构造器里的反射拷贝；**106 → 98**；SpotBugs 221 → 218 |
| MapStruct 第 3 批：store | 新增 `StoreConvertMapper`（9 个方法，局部更新显式声明 `unmappedTargetPolicy=IGNORE`），替换 `StoreServiceImpl`(8) + `StoreDetailServiceImpl`(1) + `StoreManagementCategoryVO`(1)；**117 → 106** |
| MapStruct 第 2 批：appointment | 同一个 mapper 扩到 10 个方法，替换 6 个文件的 10 处 `copyProperties`；**127 → 117** |
| MapStruct 专项启动 | 接入 `mapstruct 1.6.3` + `lombok-mapstruct-binding`（父 pom 处理器链）；新增 `AppointmentConvertMapper` 并替换 `AppointmentGoodsMetadataSupport` 的 3 处 `BeanUtil.copyProperties`；**128 → 127**（试点） |
| hutool 收敛（第六批：A 类收尾） | 新建 `Htmls`（escape + 实体反转义，含数字实体与常见命名实体）与 `Maps`（sortByValue）；hutool `Base64` → `java.util.Base64`、`FileUtil` → `Files/File`；**74 → 63** |
| hutool 收敛（第五批：机械项） | `NumberUtil` → `Numbers`（补 isGreater/parseInt/isInteger/add/mul）、`ThreadFactoryBuilder` → 新 `Threads.namedFactory`、`ArrayUtil.join` → `CollUtils.join`；**83 → 74** |
| hutool 收敛（第四批：日期） | 项目 `DateUtil` 补齐 `parse/parse(pattern)/beginOfDay/endOfDay/endOfMonth/format/formatDate/formatDateTime/offsetDay/offsetHour/offsetMinute/compare/betweenHours/currentSeconds/yesterday/date/dayOfMonth`；`DateTime` 类型整体替换为 `java.util.Date`；`DatePattern` 常量并入 `DateUtil`；**154 → 83** |
| hutool 收敛（第三批：零散） | 新建 `Ids` / `Digests` / `IoUtils`，并重写 `SnowFlake`（项目内实现，不再依赖 Hutool `Snowflake`）；`ObjectUtil`→`Objects`、`Assert`→Spring Assert、`CharsetUtil`→`StandardCharsets`、`ListUtil`→`Arrays.asList` 等就地替换；**175 → 154** |
| hutool 收敛（第二批） | 新建 `CollUtils` / `Numbers` / `Randoms` 替代 `CollUtil` / `Convert` / `RandomUtil`；**241 → 175**；顺带修掉新代码引发的 `BX_UNBOXING_IMMEDIATELY_REBOXED` |
| hutool 收敛（第一批） | 新建 `cn.breeze.common.utils.Strings`（JDK 实现，覆盖项目用到的 20 余个方法）；`CharSequenceUtil` / `StrUtil` 全部替换，**499 → 241 个 hutool import**；`StringUtils` 不再 `extends StrUtil`，改为委托 `Strings` |
| **S1 完成** | 主代码 `@Autowired` **1521 → 1**：唯一保留的是 `LotteryServiceImpl` 双构造器上的注解（Spring 需要它指定生产用哪个构造器）。字段注入的 ArchUnit 冻结基线已归零（store 0 KB），这条规则从此是**硬规则**：任何新增字段注入都会直接失败 |

### S1 进度：goods 域

| 项 | 结果 |
|---|---|
| 字段注入 | goods 域 **20 个文件 / 107 个字段**全部改构造器注入（`@RequiredArgsConstructor` + `private final`） |
| 全仓库 `@Autowired` | 1521 → **1433**（本切片 -88；剩余按域推进） |
| 特殊处理 | 3 个 support 类已有显式全参构造器（去掉冲突的 Lombok 注解）；`GoodsSearchParamServiceImpl` 手写构造器（`REQUIRES_NEW` 事务模板）；`@Qualifier` 通过 `backend/lombok.config` 的 `copyableAnnotations` 复制到构造器参数 |
| 删掉的懒回退 | `GoodsSkuServiceImpl` 里 3 个「字段为 null 就 new 一个」的 getter，构造器注入后依赖必然存在 |
| 测试 | 16 个测试类改成显式构造器（传 null 后仍用 `ReflectionTestUtils` 注入 mock，验证过 final 字段可反射赋值） |
| 架构基线 | 字段注入 store **490.5 KB → 205.4 KB**，goods 域条目归零（重新冻结） |
| 验证 | framework 1030 全绿；全量 1030 / 101 / 59 / 25 / 架构 5；`pnpm regression` 14/14，三服务启动无循环依赖 |
| 质量预算 | PMD 113，SpotBugs **340**，覆盖率 **25.41%**（均通过） |

下一步：S1（构造器注入 / MapStruct / Hutool 收敛 / catch 归类），按域切片推进。

---

## 一、现状体检

### 1.1 规模

| 项 | 数值 |
|---|---|
| 后端主代码 | 2244 文件 / 166,047 行 |
| 后端测试 | 266 类 / 31,327 行 / 1030 用例 |
| Controller / 端点 | 264 / 1203（`@Operation` 1193，springdoc 已接） |
| Service 接口 / 实现 | 220 / 214 |
| Support 协作类 | 90 |
| 实体 / DTO-VO | 187 / 340 |
| Mapper | 211 |
| 前端（5 端） | 1484 文件 / 361,335 行（manager 141k、seller 86k、buyer 47k、uniapp 73k、im 15k） |
| 手写 API 文件 | 65 个（4 端各一套） |
| CI | 前端门禁 17 项；后端只有「编译 + 测试」，**零静态分析** |

### 1.2 关键坏味道（可数）

| 信号 | 数量 | 影响 |
|---|---|---|
| `@Autowired` 字段注入 | **1521**（构造器注入仅 40） | 不可变性差、单测必须反射注入、循环依赖被掩盖 |
| Controller 直接返回实体 | **211** 个方法 | 匿名店铺详情泄漏商户字段就是它导致的；API 与 DB 模型强耦合 |
| `new LambdaUpdateWrapper/QueryWrapper` | **610** | SQL 散落业务层，无仓储边界，难测难复用 |
| `BeanUtils.copyProperties` | **128** | 反射复制、字段改名静默失效（评价表 `orderItemSn` 即例子） |
| `catch (Exception)` | **379** | 吞异常/降级不可控（余额支付回滚漏 `RuntimeException` 即此类） |
| `cn.hutool` 引用 | **499** | JSON 已迁走，工具库另一半还在 |
| `@Transactional` | 410 | 边界不清（Controller/Support/私有方法都有） |
| TODO/FIXME | 26 | — |
| 静态分析 | checkstyle/spotless/pmd/spotbugs/errorprone = **0** | 质量全靠人眼 |
| 测试结构 | Mockito 单测 74 扩展，`@SpringBootTest` 仅 10，**Testcontainers 0** | 并发/CAS/SQL/序列化类问题单测全绿也发现不了 |

### 1.3 结构性问题（比数字更重要）

1. **没有领域边界**：`framework` 一个 jar 装 27 个业务域、1887 个文件，
   `modules.a.serviceimpl` 直接 import `modules.b.mapper`，跨域调用无约束。
2. **分层是形式主义**：220 个 `XxxService` 接口 + 214 个实现，接口几乎只有一个实现、只被本模块用；
   真正的逻辑散在 `ServiceImpl` + 90 个 `Support` 里，实体是纯 getter/setter（贫血模型）。
3. **契约缺失**：Controller 入参常是裸参数 + 实体，出参常是实体；`@Valid` 只有 137 处 / 1203 端点。
4. **数据访问无抽象**：wrapper 直接写在业务代码里，SQL 与流程耦合，无法脱离数据库测试。
5. **测试金字塔倒置**：mock 单测为主，无 DB/HTTP 集成测试；2026-12 这轮并发审计里 13 个
   「读-判断-无条件写」的 bug，单元测试全绿。
6. **前端重复**：manager 与 seller 的订单/商品/店铺页面各自实现；65 个手写 API 文件与
   后端 1203 个端点靠人肉对齐。

---

## 二、目标与原则

### 2.1 Definition of Good

1. **边界可验证**：域间依赖单向、可被 ArchUnit/Modulith 拦截。
2. **契约干净**：Controller 只出入 DTO，持久化实体不出持久层。
3. **装配显式**：构造器注入，`@Autowired` 字段 = 0。
4. **数据访问收口**：业务层不出现 Wrapper/SQL，全部走 Repository。
5. **错误可控**：错误码统一、异常只在边界兜底、禁止静默吞。
6. **测试分层**：单元 + Testcontainers 集成 + 契约/回归三层。
7. **门禁自动化**：格式、静态分析、覆盖率、架构规则、迁移守门全部进 CI。
8. **可观测**：结构化日志 + 指标 + 慢 SQL + 定时任务状态。

### 2.2 明确不做

- 不重写系统、不做大爆炸重构（按域切片，每片可回滚）
- 不换 ORM（保留 MyBatis-Plus，只加 Repository 封装）
- 不拆微服务（先模块化单体；拆分需独立论证）
- 不追求 100% 覆盖率（核心域达线即可）
- 不为「现代」引入响应式/WebFlux（现有同步模型足够，迁移收益低风险高）

---

## 三、目标架构（模块化单体）

```
api (manager/buyer/im)        只做 HTTP：参数校验、DTO 转换、错误映射
  ↓
application (per domain)      用例编排、事务边界（@Transactional 只在这里）
  ↓
domain (per domain)           领域服务/策略、纯逻辑、可单测（无 Spring 也能跑）
  ↑
infrastructure                Mapper/Repository、缓存、MQ、第三方
```

落地（渐进）：

- **先逻辑模块 + 规则拦截**：`modules/<domain>/api|application|domain|infrastructure` 包约定
  + ArchUnit 规则（1–2 周成本）。
- **再试点物理拆分**：把 `goods`、`order` 抽成 Maven 子模块，验证构建/CI/Docker 成本后再决定是否扩大
  （不建议一次性拆 27 个域）。
- 跨域副作用（库存回滚、分销佣金、积分、消息）改为**领域事件**；已有 MQ 的最终一致保留，
  outbox 需单独评估。

---

## 四、分阶段路线图

> 假设 1 名后端 + 1 名前端，可与业务并行。

### S0 质量门禁与基线（1 周，最高优先）

- `spotless-maven-plugin`（Palantir Java Format，Java 25 兼容好）+ CI 校验。
- 静态分析：**SpotBugs + PMD**（对 JDK 25 比 Error Prone 稳；后者仅试点）。
- **JaCoCo**：先只报告，S4 起设门槛。
- **ArchUnit** 首批 5 条规则：禁止字段注入、Controller 不得返回实体、业务层不得直接 new Wrapper、
  禁止 import hutool、域间只能走 `*Api`。
- 门禁策略：**基线 allowlist 递减**（沿用前端 `ts-nocheck` 预算的做法），只拦新增违规。
- CI：新增 `backend-quality.yml`，`mvn -Pquality verify` 与 `backend.yml` 并行。

**验收**：本地与 CI 可跑 `mvn -Pquality verify`；基线计数入库；PR 新增违规必红。

### S1 机械性统一（2 周，低风险高收益）

按域切片，每 PR 一个域、可回滚。

| 项 | 做法 | 目标 |
|---|---|---|
| 构造器注入 | 删 `@Autowired`，类加 `@RequiredArgsConstructor` + `private final` | 1521 → 0 |
| 映射 | `BeanUtils.copyProperties` → MapStruct（先支付/订单/店铺/会员） | 128 → 0 |
| 工具库 | hutool：`CharSequenceUtil`→自研 `Strings`、`CollUtil`→`Collections`/`Stream`、`DateUtil`→`java.time` | 499 → 0 |
| 异常 | `catch (Exception)` 逐处归类：能抛就抛；确需兜底加日志+错误码 | 379 → 边界白名单 |
| 日志 | 统一 `@Slf4j` + 占位符，禁 `System.out` | 1 处 |

**验收**：1030 测试全绿；`pnpm regression` 通过；每域 PR ≤800 行。

### S2 契约层：DTO 边界与 OpenAPI（3 周）

- **211 个返回实体的方法分域 DTO 化**：公开/匿名接口（商品、店铺、装修、文章）→ 支付/订单/售后 → 其余。
- 入参对象化：散参数 → `XxxParams`；补 `@Validated` + 约束（1203 端点全覆盖）。
- 统一分页/排序（`PageVO`）与错误码规范。
- **导出 OpenAPI**：`mvn springdoc:generate` 产出 `openapi.json` 作构建工件；CI 用 `openapi-diff` 拦破坏性变更。
- 前端 65 个手写 API 文件开始由 SDK 替换（S5 完成）。

**验收**：Controller 返回实体 = 0；`openapi.json` 可 diff；DTO 校验失败统一 400。

### S3 领域边界与模块化（4–6 周）

- ArchUnit → **Spring Modulith** 校验（模块依赖图、事件流、`@ApplicationModule` 边界）。
- 试点抽 `goods`、`order` 为 Maven 模块；输出「是否继续抽」的决策报告（构建时间、循环依赖数）。
- 90 个 `Support` 收敛为无状态领域服务；`ServiceImpl` 只做编排。
- 事务边界统一：`@Transactional` 仅 application 层，查询标 `readOnly`；禁止 Controller 开事务。
- 跨域副作用改领域事件（库存、佣金、积分、消息）。

**验收**：ArchUnit/Modulith 违规 0；依赖图无环；试拆模块 CI 全绿、镜像构建时间增幅 < 20%。

#### S4 第 7 批：订单状态迁移第 2 批（9 处收进 Repository）

`OrderRepository` 新增 `transitionStatus` / `transitionStatusIfType` / `cancelWithReason`，
把「合法旧状态」作为参数显式传进来，状态机规则留在业务层。
迁移 9 处带守卫的迁移（取消 3、确认 2、预约 1、拼团 1、电子券 2）。行为完全等价。

4 个单测的桩从 `orderService.update(...)` 改到 `orderMapper.update(...)`——
它们现在经过 Repository，不在 Service 上。`OrderCancelCasTest` 补了 `@Mock OrderMapper` 与注入。

order 域业务层 `Order` 目标 Wrapper：33 → 24（另 7 处在 `OrderRepository` 内部，属正常）。

#### S4 第 8 批：订单状态迁移第 3 批（发货补状态守卫）

`OrderRepository` 新增 `markDelivered`（带 `allowedFrom` + 物流快照）与 `markPartsDelivered`（只允许 UNDELIVERED）。
发货收尾从「无守卫写 DELIVERED」改成「SQL 层守卫 + 影响行数为 0 则整笔回滚」，
等于把「依赖行锁」换成「行锁 + SQL 守卫」双保险。

新增 `OrderRepositoryTest` 4 个用例，断言的是**生成的 SQL 条件与参数值**而不是「调用方拿到 0 会抛错」——
后者用 mock mapper 也能满足，守卫删掉照样绿。已做负向验证：摘掉 `eq(order_status, UNDELIVERED)` 测试如期变红。

order 域业务层 `Order` 目标 Wrapper：24 → 22；framework 测试 1060 → 1065。

#### S4 第 9 批：`complete` 的调用方盘点（只读）

收紧 `complete` 之前先盘清 8 条调用路径（买家确认收货、每日自动收货、提货核销、扫码核销、
预约核销、预约结束服务、预约爽约自动完结，以及一个无调用方的重载）。
结论：所有**实际在跑**的路径调用时订单状态只可能是 `DELIVERED` / `TAKE` / `STAY_PICKED_UP`，
收紧到这三个是安全的；`PARTS_DELIVERED` 没有任何完成路径。

唯一隐患：`OrderVerificationSupport.take(verificationCode)` 是**无状态校验、且无调用方**的重载，
收紧后它会从「静默改成 COMPLETED」变成「静默 no-op」。所以第 4 批的顺序必须是：
先删/补这个重载，再收紧 `complete`。

顺带发现 `OrderServiceImpl.complete(Order, String)` 不在接口上、也无调用方（仅测试用）。

#### S4 第 10 批：订单状态迁移第 4 批（complete 收紧白名单）

两步按盘点结论的顺序做：

1. 先删 `OrderVerificationSupport.take(String verificationCode, OrderService)` 这个「无状态校验、无调用方」
   的重载，连带删 `OrderService.take(String)` 与实现——否则收紧后它会从「静默改成 COMPLETED」
   变成「静默 no-op」，核销界面提示成功但订单没完成；
2. 再把 `complete` 从 `notIn(CANCELLED, COMPLETED)` 收紧成
   `order_status IN (DELIVERED, TAKE, STAY_PICKED_UP)`，走新的 `OrderRepository.complete`。

影响行数为 0 时保持幂等（只 warn 不抛错），但日志文案改成能看出是守卫拒绝。

测试：`OrderRepositoryTest` 补 `completeGuardsAllowedStatuses`（断言 SQL 条件与参数值），
`OrderStatusConfirmCasTest` 补 `completeSkipsUnpaidOrder`；原有完成用例的订单状态从 `UNDELIVERED`
改成真实的 `DELIVERED`。负向验证：摘掉白名单条件，测试如期变红。

framework 测试 1065 → 1067。

#### S4 第 11 批：`order_status` / `deliver_status` 双来源评估（只读）

盘点结果：
- `deliver_status` 只有 **3 个 DB 写入路径**（插入初始化、markPartsDelivered、markDelivered），
  但有 18 处写 `order_status`；
- `deliver_status` **从未作为 SQL 查询条件**（`Order::getDeliverStatus` 只在两处 `.set` 里出现），
  也没有索引——它不承担查询职责，只是给按钮和文案看的缓存；
- 值的漂移普遍存在，但被「同时看两个状态」的写法挡住了。

**结论：不建议现在删列**。删列唯一的实质收益是虚拟单/自提单详情页误显示「未发货」，
而这个用一行判断就能修，不值得做表迁移。建议改为：
1. `OrderDetailVO.getDeliverStatusValue()` 对非实物单返回空串；
2. 补不变量测试：`order_status` 进入 PARTS_DELIVERED / DELIVERED 时 `deliver_status` 必须同值；
3. 给列加 `NOT NULL DEFAULT 'UNDELIVERED'` 并回填历史 NULL；
4. 删列推迟到真正需要「发货进度报表」时。

附了 3 条只读盘点 SQL（组合分布、不一致明细、NULL 占比），供线上确认后再决定。

#### S4 第 12 批：双来源建议 1–3 落地

1. `OrderDetailVO.getDeliverStatusValue()` 只对「NORMAL + LOGISTICS」返回文案，虚拟/自提/预约/卡券返回空串；
   新增 `OrderDetailVODeliverStatusTest` 5 个用例。
2. `OrderRepositoryTest` 增加双列不变量：`markDelivered` / `markPartsDelivered` 的 UPDATE 里
   `order_status` 与 `deliver_status` 必须同值（各断言出现 2 次），负向验证过会变红。
3. 新增 `V17__order_deliver_status_not_null.sql`：回填 NULL（物流单按 order_status，其余 UNDELIVERED）
   并改成 `NOT NULL DEFAULT 'UNDELIVERED'`。迁移检查 16 → 17 个。

framework 测试 1067 → 1074。

#### S4 第 13 批：预约履约的状态推进返回值

`OrderLifecycleSupport.transitionAppointmentToTake` 由 `void` 改 `boolean`，
`AppointmentVerificationSupport.transitionOrderToTake` 透传；
`AppointmentCheckoutSupport` 主分支推进失败时抛错回滚（幂等分支只记 warn）。

复核后确认：`fulfillAfterPayment` 已有 PAID 校验 + 行锁，与迁移条件一致，
所以正常情况下必然成功——这是防御性改动，不是在修的线上 bug。

新增 `OrderLifecycleTransitionTest` 3 个用例，负向验证过会变红。
framework 测试 1074 → 1077。

顺带记一个坑：MyBatis-Plus 的 `getParamNameValuePairs()` 部分参数是渲染时才写入的，
断言前要先调 `getSqlSegment()`。

#### S4 第 14 批：OrderItemRepository（order 域明细收口，14 处）

新增 `cn.breeze.modules.order.order.repository.OrderItemRepository`，按意图收口：

- 读：`listByOrderSn` / `listByOrderSns` / `findBySn` / `findByOrderSnAndSku`；
- 写：`updateCommentStatusBySn` / `transitionCommentStatus`（未评价→已评价 CAS）/
  `updateAfterSaleStatusBySn` / `updateRefundBySn` / `updateCommentStatusByOrderSn` /
  `closeItemsOnCancel` / `markDeliveredItems` / `updateComplainStatusByOrderSn` / `markDeletedByOrderSn`。

转换 14 处：`OrderItemServiceImpl` 8、`OrderStatusSupport` 5、`OrderDeliverySupport` 1。

order 域 `OrderItem` 目标 Wrapper：20 → 6（剩 `ECouponOrderLifecycleSupport` 4 处、
`AfterSaleOrderItemSyncSupport` 2 处）。

测试影响：`OrderItemServiceImpl` 新增构造依赖，7 个 `OrderServiceImpl` 测试与
`OrderStatusSupport` 两处构造补参；`OrderStatusConfirmCasTest` 的断言从
`orderItemService.update(...)` 改到 `orderItemMapper.update(...)`（现在经过 Repository）。

#### S4 第 15 批：order 域 Order/OrderItem 查询与更新收口（12 处）

`OrderRepository` 补 6 个方法：`markPaid`（支付记账 CAS）、`findOwnerBySn`（归属字段）、
`findActiveByVerificationCodeAndStore`、`findTakeByVerificationCodeAndStore`（核销码两态）、
`markCompleteTime`、`markDeletedBySn`。

转换 12 处：`OrderServiceImpl` 1、`ECouponOrderLifecycleSupport` 3、`OrderPackageServiceImpl` 1、
`OrderDeliverySupport` 1、`OrderPaymentSupport` 1（支付记账）、`OrderStatusSupport` 1（软删除）、
`OrderVerificationSupport` 3（核销码）、`ECouponFulfillmentService` 1。

order 域业务层 Wrapper：**22 → 14**，其中 12 处是有意保留的动态查询：
`OrderQuerySupport` 5（列表/统计的条件拼装，本就是 query-support 例外）、`OrderGroupBuySupport` 2、
`TradeServiceImpl` 1，其余 6 处是电子券/售后同步的明细更新。

规则 12 白名单新增 `OrderStatusSupport` / `OrderDeliverySupport` / `OrderPaymentSupport` /
`OrderVerificationSupport`（均已是零 Wrapper 依赖）。负向验证：临时加入仍有 Wrapper 的
`OrderGroupBuySupport`，规则如期变红。

#### S4 第 16 批：order 域 OrderItem 清零（最后 6 处）

`OrderItemRepository` 补 2 个方法：`markAllItemsRefunded`（整单标全额退款）、
`syncAfterSale`（退货数量 / 已退金额 / 售后状态 + 可选退款标记）。

转换 6 处：`ECouponOrderLifecycleSupport` 4（取消退款标记、完成评价状态、明细列表、投诉过期）、
`AfterSaleOrderItemSyncSupport` 2（按订单+SKU 查明细、售后回写）。

售后回写那段原先把「退款标记怎么算」和「Wrapper 怎么拼」混在一起，现在拆成
`resolveRefundStatus(orderItem, afterSale)`（纯函数，返回可空标记）+ 一条 `syncAfterSale`，
业务规则与数据访问分开。

order 域 `OrderItem` 目标 Wrapper：**0**。order 域整体只剩 8 处 `Order` 动态查询
（`OrderQuerySupport` 5、`OrderGroupBuySupport` 2、`TradeServiceImpl` 1），均属 query-support 例外。

规则 12 白名单再加 `ECouponOrderLifecycleSupport`、`AfterSaleOrderItemSyncSupport`。
负向验证：临时加入仍有 Wrapper 的 `TradeServiceImpl`，规则如期变红。

#### S4 第 17 批：appointment 清零 + 规则 12 改整包覆盖

`appointment` 最后 2 处跨域 Wrapper 收掉：

- `AppointmentAfterSaleSupport`：明细全额退款标记 → `OrderItemRepository.markAllItemsRefunded`；
- `AppointmentGoodsMetadataSupport`：按商品查有效 SKU → 新建 `cn.breeze.modules.goods.repository.GoodsSkuRepository`
  （goods 域的第一个 Repository，`listActiveByGoodsAndStore` / `listActiveByGoods`）。

**appointment 域业务层 Wrapper：59 → 0。**

规则 12 的写法也跟着改：appointment 六个类原来逐个列全限定名，现在该域整体为零，
改成**整包覆盖**（`appointment.support` + `appointment.serviceimpl`），与 file 域一致；
order 仍用具体类白名单（其余类还有动态查询）。

负向验证做了一轮真实的：往 `AppointmentConfigSupport` 里插一段 `LambdaQueryWrapper` 用法，
规则如期变红。**第一次负向验证是假绿的**——谓词编辑因 prettier 重排没生效，
测试自然通过；补上整包判断后才真正咬人。这条记在这里提醒：负向验证必须确认真红了才算数。

#### S4 第 18 批：goods 域开局（GoodsSkuRepository + SKU 服务收口 13 处）

`GoodsSkuRepository` 从 2 个方法扩到 12 个：按商品/多商品/主键+店铺查、店铺 SKU 计数、
商品上下架同步、批量上下架、销量、虚拟销量（单/批）、评分同步、运费模板。

`GoodsSkuServiceImpl` 13 处 Wrapper 全部收口（剩 1 处是支付成功页推荐商品的动态排序查询）。

goods 域 Wrapper：132 → 118。后续按文件推进：`GoodsServiceImpl`(16)、`CategoryServiceImpl`(9)、
`StudioServiceImpl`(8)、`GoodsMarketAuditManager`(8)。

#### S4 第 19 批：GoodsRepository + 商品服务 11 处

新增 `cn.breeze.modules.goods.repository.GoodsRepository`：按品牌/分类/店铺查询、店铺权限计数、
批量软删除（下架+删除标记+限店铺）、批量运费模板（可选限店铺）、清空定时上下架计划、销量、评价数。

`GoodsServiceImpl` 11 处 Wrapper 收口，顺带删掉两个只为拼条件而存在的私有方法
（`getUpdateWrapperByStoreAuthority` / `getQueryWrapperByStoreAuthority`）。
剩 1 处是商品列表检索（`GoodsSearchParams` 动态条件），属 query-support。

goods 域 Wrapper：118 → 103。

#### S4 第 20 批：CategoryRepository + 分类服务 9 处

新增 `cn.breeze.modules.goods.repository.CategoryRepository`：按父级查子级、按 ID 集合按层级排序、
只取指定列的行映射、查全部未删除分类、查一级分类、重复校验（可选条件查重）、按主键更新、
批量改删除标记（禁用/启用整棵子树）。

`CategoryServiceImpl` 9 处 Wrapper 全部收口，并清掉 5 个失效的 Wrapper import。

goods 域 Wrapper：103 → 94。

#### S4 第 21 批：GoodsMarketAuditManager 8 处收口

`GoodsRepository` 补 3 个方法：`updateMarketAble`（上下架 + 清对应方向的定时计划，可选限店铺）、
`scheduleMarket`（写定时上下架计划）、`cancelSchedule`（按读取时的计划时间做 CAS 清空）。

`GoodsMarketAuditManager` 4 处构造 + 2 个包装器工厂方法（`getUpdateWrapperByStoreAuthority` /
`getQueryWrapperByStoreAuthority`）全部清掉：店铺权限校验仍在业务层，条件拼装归 Repository。

goods 域 Wrapper：94 → 86。

#### S4 第 22 批：品牌 + 规格域收口（5 个 Repository，13 处）

按「主表 + 关联表」结构一次建齐：

- `BrandRepository`：分页、按名查重、排除自身查重、按 ID 查、未删除列表、按 ID 取指定列；
- `CategoryBrandRepository`：按分类查品牌关联、按品牌查关联；
- `SpecificationRepository`：按名称分页（创建时间倒序）；
- `SpecificationValueRepository`：按规格删值、按规格集合查值（排序号升序）；
- `CategorySpecificationRepository`：按规格删类目关联、按规格集合查关联。

`BrandServiceImpl` 6 处、`SpecificationServiceImpl` 6 处。规格编辑「整体重建」的语义保留：
先删后插仍由业务层决定，Repository 只提供「按规格删」。

goods 域 Wrapper：86 → 72。

#### S4 第 23 批：卡密域第二批——分配链路与展示链路（13 处）

`CardKeyPoolSupport` 2 处（未使用库存计数、SKU 删除软删）、`CardKeyAllocationSupport` 6 处
（释放预占、已绑定判断、按订单查明细/已分配、作废解绑、失败后同步库存）、
`CardKeyTradeSupport` 2 处（满赠子单查询、按明细查已分配卡密，改为经 `OrderRepository` /
`CardKeyRepository` 传参，不再让静态工具自己持有 mapper）。

**关键取舍**：`selectForAllocate`、`selectReservedByOrder`、逐张 `updateById` 这些
「FIFO 取卡 + 行锁 + 部分失败保留原异常语义」的动作**一律没有搬进 Repository**，
只把「按主键改状态并清绑定」这类幂等动作收进去。

`voidAndUnbind` 的字段集合按原文逐字对齐（状态 + 订单/明细/会员 + **分配时间**）：
第一版漏了 `allocatedTime`，是拿 `git show HEAD` 的原文逐行比对才发现的——这类「少清一个字段」
的偏差在测试里往往看不出来，因为测试断言的是「状态变成 VOIDED」。

goods 域 Wrapper：72 → 57；卡密相关只剩 4 处（导入/分页的**动态搜索条件**，属 query-support）。

#### S4 第 24 批：直播间（StudioRepository + StudioCommodityRepository，8 处）

新增两个 Repository：
- `StudioRepository`：按直播间号查、可选条件分页（推荐/状态/店铺）、改状态、设推荐；
- `StudioCommodityRepository`：判断（直播间, 商品）是否已关联、解除关联。

`StudioServiceImpl` 8 处全部收口；`GoodsRepository` 顺带补 `findByIdAndStore`（店铺端越权校验）。

**一处保守处理**：`goodsDeleteInRoom` 的 `goodsId` 是「微信直播间商品 ID」（`Integer`），
历史实现直接拿它比 `breeze_goods.id`（`varchar`），依赖 MySQL 隐式转换。改动时用
`String.valueOf(goodsId)` **显式保留同样的比较语义**，没有顺手"修"成正确语义——
因为那会改变行为，属于另一件事（已在文档里标记待确认）。

goods 域 Wrapper：57 → 49。

#### S4 第 25 批：店铺分类 / 分类参数 / 直播商品（3 个 Repository，11 处）

新增：
- `StoreGoodsLabelRepository`：按 ID 集合按层级排序、只取指定列、**按店铺+主键更新**（防越权）、
  按店铺查（排序号倒序）；
- `CategoryParameterRepository`：按分类/参数查关联、按分类/参数删关联；
- `CommodityRepository`：SKU 是否已加直播、按直播商品 ID + 店铺删除、改审核状态。

`StoreGoodsLabelServiceImpl` 4 处、`CategoryParameterServiceImpl` 4 处、`CommodityServiceImpl` 3 处
（第 4 处是 `commodityList` 的自定义联表查询，属 query-support）。

**又一处隐式转换**：微信返回的 `goods_id` / `audit_status` 是 `Integer`，库里是 `varchar`。
新增 `stringOrNull()` 显式转换并保留 null 语义（不把 null 变成 `"null"`）——与直播间那处同样的处理原则：
**复现语义，不顺手改语义**。

goods 域 Wrapper：49 → 37。

#### S4 第 26 批：goods 域结构性收尾（132 → 37）

goods 域主干全部收口，剩下的 37 处**不再继续扫**，原因分类如下：

**1. 搜索参数构造器（7 处，约定内例外）**

| 文件 | 处数 | 说明 |
|---|---|---|
| `GoodsSearchParams` | 3 | 关键词/价格区间/分类/排序，按入参组合条件 |
| `CategorySearchParams` | 2 | 分类树筛选 |
| `GoodsSkuSearchParams` | 2 | SKU 筛选 |

这类对象的**职责本身**就是「把入参翻译成查询条件」，抽进 Repository 只会变成十来个重载。
约定见 `docs/QUALITY-PLAN.md` 的「复杂动态查询可抽 `*QuerySupport`」。

**2. 零散单点（30 处，21 个文件各 1–2 处）**

`GoodsGalleryServiceImpl`(3)、`CategoryBrandServiceImpl`(3)、`GoodsSkuStatusSupport`(2)、
`GoodsStockAggregateSupport`(2)、`GoodsSearchParamServiceImpl`(2)、`GoodsGroupGoodsServiceImpl`(2)、
`ParametersServiceImpl`(2)、`CardKeyImportSupport`(2)、`CardKeyServiceImpl`(2，动态分页)、
其余各 1 处。

这批的性价比已经很低：每处都要新建/扩一个 Repository 方法，而测试装配（构造器位置参数）的改动量
往往超过生产代码本身。**记录在案，等有其它改动碰到这些文件时顺手收**，不为收口而收口。

### goods 域最终成果

| 阶段 | Wrapper 数 |
|---|---|
| 起始 | 132 |
| 现在 | 37 |
| 已收 | 95（72%） |

建了 12 个 Repository：`GoodsSku`、`Goods`、`Category`、`CategoryBrand`、`Brand`、
`Specification`、`SpecificationValue`、`CategorySpecification`、`CardKey`、`Studio`、
`StudioCommodity`、`StoreGoodsLabel`、`CategoryParameter`、`Commodity`（14 个，含后建的 3 个）。

**两个反复出现的隐患**已记录：goods 域有 3 处「Integer ↔ varchar 隐式转换」
（`StudioServiceImpl.goodsDeleteInRoom`、`CommodityServiceImpl` 的 `goods_id`/`audit_status`），
处理方式统一为「显式复现原语义 + 保留 null」，并标注待确认。

#### S4 第 27 批：member 域开局（MemberRepository + 两个 support，7 处）

新增 `cn.breeze.modules.member.repository.MemberRepository`：按手机号查、改密码（按主键/按手机号）、
改手机号、开店标记、批量重置密码、按主键批量查。

转换 `MemberSecuritySupport` 4 处（改密码 ×2、改手机号、凭手机号重置）+ `MemberAccountSupport` 3 处
（按手机号查、开店标记、批量重置密码）。

**刻意保留的行为**：`findByMobile` 仍是 `selectOne`，多条匹配时抛 `TooManyResultsException`。
没有改成 `selectList + first`——重复手机号该暴露而不是随机取一条，这在会员域是一种隐式唯一性告警。

member 域 Wrapper：155 → 150（第一批只动两个 support，主干 Service 还没碰）。


#### S4 第 28 批：会员等级（MemberGradeRepository + MemberBenefitRepository，11 处）

新增：
- `MemberGradeRepository`：按经验值取当前等级、升级页列表、取启用的默认等级、
  名称/经验门槛唯一性计数、清掉其他默认标记、是否存在其他默认等级；
- `MemberBenefitRepository`：按主键查权益、按类型排除后计数（绑定等级时的有效性校验）。

`MemberGradeServiceImpl` 11 处全部收口。`MemberRepository` 顺带补 `countByGradeId`（删等级前的占用校验）。

**两个「集中而非散落」的收益**：
1. 「唯一默认等级」这个不变量原来靠 `clearOtherDefault` + `hasOtherDefault` 两段手写 Wrapper 维持，
   现在两个方法名就把语义说清了；
2. 「权益 ID 有效性」的计数（排除会员折扣类型）在原文件里写了两遍，现在只有
   `countExcludingType(ids, "MEMBER_DISCOUNT")` 一处。

member 域 Wrapper：150 → 137。


#### S4 第 29 批：商品评价（MemberEvaluationRepository，11 处）

新增 `MemberEvaluationRepository`：改审核状态、设置/取消置顶、清同商品其他置顶、软删除、
商家回复（含可选回复图）、带图评价计数、今日评价计数、待回复计数、按时间区间聚合各级评价数、
店铺评分。

`MemberEvaluationServiceImpl` 11 处收口（剩 `getEvaluationCount` 一处，参数对象自带 queryWrapper，属 query-support）。
顺带把取订单那处换成 `OrderRepository.findBySn`。

**一个 Bean 命名细节**：`MemberEvaluation` 的 `replyStatus` 是**基本类型 boolean**，
Lombok 生成的是 `isReplyStatus()` 而不是 `getReplyStatus()`，方法引用写成
`MemberEvaluation::getReplyStatus` 会编译失败。这类"类型影响 getter 名"的坑在收口时容易碰到。

member 域 Wrapper：137 → 125。


#### S4 第 30 批：店员管理（3 个 Repository，5 处）

新增（都落在 **member 域**，实体与 mapper 的包名本身就在 `member`）：
- `ClerkRepository`：按会员查店员、按主键集合 + 店铺查店员（越权校验）；
- `StoreRoleRepository`：查店铺全部角色；
- `StoreClerkRoleRepository`：清空某店员的角色关联。

`ClerkServiceImpl` 5 处收口。**没有动**两处 `clerkForPage` 的 `QueryWrapper<ClerkVO>`：
它们带表别名（`breeze_clerk.store_id`、`m.mobile`）传给自定义联表 SQL `selectClerkPage`，
属于「参数对象 → 查询条件」的 query-support。

**一次包名踩坑**：`Clerk`/`StoreRole`/`StoreClerkRole` 的实体和 mapper 都在
`cn.breeze.modules.member` 下（不是 `store`），第一版按领域直觉建在 `store.repository`，
编译直接报"找不到符号"。Repository 包必须跟着**实体**走，不是跟着业务概念走。

member 域 Wrapper：125 → 120。


#### S4 第 31 批：收货地址 / 商品收藏 / 权益发放（3 个新 Repository，17 处）

新增：
- `MemberAddressRepository`：按会员分页、按主键查（管理端）、按主键+会员查（买家端防越权）、
  查默认地址、删除、清默认标记；
- `GoodsCollectionRepository`：按会员+SKU 查/判存/删除、按 SKU 批量删；
- `MemberBenefitDeliveryRepository`：按主键游标扫描待补发记录。

扩展：`MemberRepository.listAfterId`（全量扫描游标）、`MemberGradeRepository.countReferencingBenefit`
（`FIND_IN_SET` 引用校验）。

转换：`MemberAddressServiceImpl` 6、`GoodsCollectionServiceImpl` 5、`MemberBenefitServiceImpl` 3。

**两个保留的 query-support**：`goodsCollection` 的收藏列表（`gc.member_id` 表别名 + groupBy，自定义联表 SQL）、
`pageBenefitGrantRecords`（发放记录联表 + 可选手机号/等级过滤）。

**一次批量替换失效的教训**：多行替换全部"未匹配"，原因是文件是 CRLF 而匹配串里是 `\n`。
把内容先归一成 LF、替换后再写回原行尾，才全部命中。这类静默不匹配很危险——如果只检查"脚本跑完没报错"，
会误以为改完了。

member 域 Wrapper：120 → 106。


#### S4 第 32 批：会员分组 / 店铺角色（5 个 Repository，12 处）

新增：
- `MemberGroupUserRepository`：按会员集合查关联、按会员/会员集合删除、按分组计数、
  按分组分页、按分组+会员删除；
- `StoreDepartmentRoleRepository`：统计引用角色的部门关联数；
- `StoreMenuRoleRepository`：按角色批量删菜单关联。

扩展：`StoreRoleRepository`（查默认角色、按主键/店铺查）、`StoreClerkRoleRepository`（角色引用计数）。

转换：`MemberGroupUserServiceImpl` 6、`StoreRoleServiceImpl` 6。

**删除角色的三道校验现在都走 Repository**：部门引用、店员引用、菜单关联清理——
原来分别散在三个 `*Service.count/remove(new QueryWrapper<>(...in("role_id", ...)))` 上。

member 域 Wrapper：106 → 94。


#### S4 第 33 批：会员主表（MemberRepository 补 6 个方法，7 处）

`MemberRepository` 补：按用户名查、按手机号查（不抛多条）、按用户名或手机号查、
手机号/用户名组合查重计数、批量启用禁用、更新最后登录时间。

`MemberServiceImpl` 7 处收口：账号密码登录、手机号登录、注册查重、启用禁用、登录时间、两个私有 finder。

**两处"看起来一样、其实不同"的查询被显式区分**：
- `findByMobile` 用 `selectOne(wrapper)` → 多条匹配**抛异常**（数据异常要暴露）；
- `findByMobileWithoutThrow` 用 `selectOne(wrapper, false)` → 多条匹配**返回空**
  （登录入口要落到"未找到 → 注册"分支，不能把 500 抛给用户）。

原来这两种行为分别藏在 `baseMapper.selectOne(queryWrapper)` 和
`baseMapper.selectOne(queryWrapper, false)` 里，靠一个 boolean 参数区分，肉眼几乎看不出差别。

member 域 Wrapper：94 → 87。


#### S4 第 34 批：发票 / 店铺关注 / 足迹（3 个 Repository，11 处）

新增：
- `MemberReceiptRepository`：按会员+抬头查（新增/编辑两次重名校验）、按会员查全部；
- `StoreCollectionRepository`：按会员+店铺查关注、取消关注；
- `FootprintRepository`：按会员+商品查、清空会员足迹、按商品批量删、统计未删除足迹。

转换：`MemberReceiptServiceImpl` 3、`StoreCollectionServiceImpl` 3、`FootprintServiceImpl` 5。

### 发现的缺陷（**未修**，发票设为默认时必然踩到）

`MemberReceiptServiceImpl` 里还剩两处 Wrapper，是同一个问题：

```java
this.update(new UpdateWrapper<MemberReceipt>().eq("member_id", memberId));
```

**没有任何 `set(...)`**。`UpdateWrapper.getSqlSet()` 为 null，MyBatis-Plus 拼出的是
`UPDATE breeze_member_receipt SET  WHERE member_id = ?` —— MySQL 语法错误。

踩中路径：
1. `addMemberReceipt` 且 `isDefault == 1`（新增发票并设为默认）；
2. `editMemberReceipt` 且 `isDefault == 1`（编辑发票并设为默认）。

也就是说「把其他发票置为非默认」这一步从来没生效过——不是"没置成 0"，是直接抛异常。
发票默认标记目前只能在「该会员还没有任何发票」时正确设置（走另一分支）。

**为什么没在这一批顺手改**：改它要决定语义（是否只把同会员其他发票置 0、
是否同时校验 id 不等于当前），并且需要补测试；这属于行为变更，不该藏在收口提交里。
两处已标注为待修，等单独一个修复提交。

member 域 Wrapper：87 → 77（发票那两处仍在，属待修缺陷）。


#### S4 第 35 批（修复）：发票设默认时的空 SET 更新

`MemberReceiptServiceImpl` 两处 `this.update(new UpdateWrapper<MemberReceipt>().eq("member_id", memberId))`
**没有任何 `set(...)`**，MyBatis-Plus 拼出 `UPDATE breeze_member_receipt SET  WHERE member_id = ?`，
MySQL 语法错误。踩中路径：新增/编辑发票且 `isDefault == 1`。

修复：
- `MemberReceiptRepository.clearOtherDefault(memberId, keepId)`：按会员把其余发票 `is_default` 置 0，
  `keepId` 非空时排除（编辑场景下当前发票自己也在这批数据里，不排除会把刚设的默认标记清掉）；
- 新增场景传 `null`（还没有主键），编辑场景传当前 id。

补测试 `MemberReceiptDefaultTest`（4 例）：
1. 新增且设默认 → 先清其他、再插入 isDefault=1；
2. 新增第一张 → **不**清其他，直接默认；
3. 编辑且设默认 → 清理时**排除当前 id**；
4. 编辑但不设默认 → 不动其他发票的默认标记。

第 3 例是这个缺陷最容易"修一半"的地方：只写 `clearOtherDefault(memberId)` 会把当前发票
刚设的默认也清掉，用户看到的是"设了默认但没生效"。

顺带把两处 `x > 0 ? true : false` 化简为 `x > 0`。


#### S4 第 36 批：经验值发放（MemberExperienceLogRepository，4 处）

新增 `MemberExperienceLogRepository`（流水分页，走自定义联表 SQL `pageWithMember`，
条件用 `el.` 别名所以保留字符串列名）；`MemberRepository` 补 `findByIdForUpdate`（`FOR UPDATE`）
与 `addExperience`（`setSql` 原子累加）。

`MemberExperienceServiceImpl` 4 处收口。

**两个刻意保留原样的点**：
1. `addExperience` 仍是 **SQL 自增**而不是「读出来加完写回」——并发发放同一会员的经验值会丢更新；
2. `findByIdForUpdate` 的注释写明「调用方必须处于事务中」，否则 `FOR UPDATE` 的锁在语句结束时即释放，
   等于没加。这条锁只服务注册送经验这条路径（`ADD_ADDRESS`）。

另外「手机号查不到会员」时仍用 `__NOT_EXIST_MEMBER__` 占位，保证语义是「查无结果」而不是「不过滤」——
后者会把全表流水返回给一个查不到的手机号。

member 域 Wrapper：77 → 71。


#### S4 第 37 批：付费会员（PaidMemberOrderRepository，11 处）

新增 `PaidMemberOrderRepository`：查有效资格、查最近已付单、按请求号幂等查单、按单号查、
**加锁**按单号+会员查（取消）、**加锁**按单号查（支付回调）、购买记录分页、按游标扫有效订单。

`PaidMemberServiceImpl` 11 处全收口；顺带把两处会员行锁换成 `MemberRepository.findByIdForUpdate`，
服务里不再持有 `MemberService`（已无使用者）。

### 涉钱部分为什么这样切

Repository **只管「按什么条件找单」和「锁不锁」，不碰金额、不判状态、不算有效期**。
金额比对、续费起算点、幂等返回、状态前置条件全部留在业务层——它们是业务规则，不是查询条件。

两个加锁方法刻意分开，因为语义不同：

| 方法 | 场景 | 是否限定会员 |
|---|---|---|
| `lockBySnAndMember` | 买家取消 | **是**（顺带完成归属校验） |
| `lockBySn` | 支付回调 | **否**（渠道已扣款，不能因归属不符把到账挡掉） |

把这两个合成一个「加锁查单」会直接造成资损或掉单：取消接口少一层归属校验，
回调接口多一层归属校验就把真实到账拦在门外。

### 验证
- `PaidMemberServiceTest` 14 例全过（覆盖创建幂等、取消、到账、续费起算、过期展示）；
- 后端全量 1081 / 25 / 12 全过；覆盖率 24.78%。

member 域 Wrapper：71 → 60。


#### S4 第 38 批：统计域评估（只收 6 处纯计数，其余判为 query-support）

开工前先按构成拆了一遍，结果和「80 处可收」的预判不符：

| 类型 | 处数 | 说明 |
|---|---|---|
| `<Object>` / `<T>` 报表参数 | 37 | 传给自定义联表聚合 SQL，带表别名 |
| `<*VO>` 报表返回型 | 35 | 同上 |
| 实体型（Order/OrderItem/Goods…） | 21 | 其中多数仍是聚合 SQL 的参数 |

107 处里 **72 处（67%）是报表查询参数**：`getQueryWrapper(param)` 统一构造，
再交给 `selectGoodsStatistics` / `getOrderMap` 这类自定义 mapper。条件里带
`oi.create_time`、`o.payment_method` 这种**表别名**——搬进 Repository 就得让数据层
持有联表 SQL 的别名知识，反而更脆。

所以**只收了真正独立的纯计数查询 6 处**：

- `GoodsRepository.countForStatistics`（删除标记 + 上架/审核 + 店铺范围）
- `GoodsRepository.countMarketEnabledSince`（今日上新）
- `GoodsSkuRepository.countAlertQuantity`（库存预警，**列与列比较**）
- `OrderRepository.countForStatistics`（订单状态 + 店铺范围）
- `OrderRepository.countByPaymentMethodBetween`
- `OrderItemRepository.listNotAllRefundedBetween`

其中库存预警那处值得单说：条件不是常量阈值，而是 `quantity < alert_quantity` ——
**每行跟自己的预警线比**。这种「列比较」写进 Repository 后，方法名 `countAlertQuantity`
比原来的 `queryWrapper.apply("quantity < alert_quantity")` 更能防误改。

统计域结论：**结构性收口到此为止**，剩 101 处属报表 query-support，与 goods 的
`*SearchParams`、order 的 `OrderQuerySupport` 同类处理。


#### S4 第 39 批：促销商品（PromotionGoodsRepository，11 处）

新增 `PromotionGoodsRepository`：`listSkuValidPromotions`、`findValidBySkuAndTypes`、
`updateStockAndNum`、`listBySkuExcludingTypes`、`updateQuantityBySkuExcludingTypes`、
`deleteByPromotionId` / `deleteByPromotionIdAndSkuIds` / `deleteByPromotionIds` / `deleteByGoodsIds`。

`PromotionGoodsServiceImpl` 11 处全收口。

### 一个"分组不能被展平"的细节

`listSkuValidPromotions` 原来是这样拼的：

```java
queryWrapper.and(i -> i.or(j -> j.in("sku_id", skuIds))
        .or(n -> n.eq("scope_type", ALL))
        .or(n -> n.and(k -> k.eq("scope_type", PORTION_GOODS_CATEGORY))));
queryWrapper.and(i -> i.or(进行中).or(待开始));
```

搬进 Repository 时**必须保留这两层 `and(...)` 的括号语义**。展平成一组 `or` 会变成
「sku 命中 或 全场 或 分类活动」与状态的笛卡尔积，把无关活动也算进来——
表现为"某些商品突然显示了一个不属于它的促销价"。注释里写明了这一点。

### 一个依赖倒置的取舍

`PromotionTools.queryPromotionStatus` 返回 `Consumer<QueryWrapper<T>>`（只吃字符串列名），
所以「按活动状态过滤」的方法内部仍用 `QueryWrapper`。这不是没收到位，是工具类本身
绑定了字符串列名，Repository 沿用它可以避免把「进行中/待开始」的时间判断抄一遍。

促销域 Wrapper：152 → 141。


#### S4 第 40 批：秒杀申请（SeckillApplyRepository，5 处）+ 抽象基类判定

### 先纠正一次判断
「A：从 `AbstractPromotionsServiceImpl`(6) 入手」站不住：它是
`AbstractPromotionsServiceImpl<M extends BaseMapper<T>, T extends BasePromotions>`，
里面的 6 处 Wrapper 全是 **`QueryWrapper<T>`（泛型形参）**。Repository 必须绑定具体实体，
泛型基类里的查询无法表达成「意图命名的方法」——强行抽会得到一个 `QueryWrapper` 的搬运工。

判定：抽象活动基类的 6 处**结构性例外**，不收。同类：`PromotionTools`(9) 是工具类，
`BasePromotionsSearchParams` / `CouponSearchParams` 是报表参数。

### 实际做的：秒杀申请（同族、具体实体）
新增 `SeckillApplyRepository`：`listBySeckillId`、`deleteBySeckillIdAndSkuIds`、
`deleteBySeckillIdAndIds`、`deleteBySeckillIdExcludingSkuIds`。
`SeckillApplyServiceImpl` 5 处收口。

**方法签名一律把 `seckillId` 放前面**：这张表的删除几乎都按活动清理，
如果只按 `skuId` 删，会把其它活动里同一 SKU 的报名记录一起删掉——
秒杀活动之间共用 SKU 是常态。

促销域 Wrapper：141 → 136。


#### S4 第 41 批：分销客户关系（2 个 Repository，13 处）

新增：
- `DistributionCustomerRelationRepository`：`findByMemberId`、`listExpiredPending`、`listExpiredTemporary`；
- `DistributionCustomerRelationLogRepository`：`findLatestInvalidLog`。

转换：`DistributionCustomerRelationBindSupport` 8 处、`DistributionCustomerRelationServiceImpl` 5 处。

### 6 处同一个查询被收成一个方法
扫码绑定、支付转永久、读当前归属、后台换绑、后台解绑、自绑定记录——六个入口各自写了一遍
`service.getOne(new LambdaQueryWrapper<...>().eq(memberId))`。现在统一
`relationRepository.findByMemberId(memberId)`，注释写明「一个会员一条关系」是这张表的不变量，
所以用单数 `find` 而非 `list`。

### 失效原因取哪几条日志，写进了方法名
`findLatestInvalidLog` 只取 `EXPIRE` 与 `ADMIN_UNBIND`。原实现用
`in(changeType, "EXPIRE", "ADMIN_UNBIND")` 裸写，看不出为什么排除其它类型——
排除错了会给出**错误的失效时间**（比如把 REBIND 当成失效）。

### 静态工具的参数传递
`BindSupport` 是纯静态工具类（参数传 service/mapper），所以 Repository 作为参数透传，
7 个调用点全部在 ServiceImpl 内，改动可控。

分销域 Wrapper：106 → 97。


#### S4 第 42 批：分销订单落库（DistributionOrderRepository，9 处）

新增 `DistributionOrderRepository`：`findByItemSn`、`listItemSnsByOrderSn`、`listByOrderSn`、
`listByOrderSnAndStatus`、`existsByOrderSn`、`claimSettlement`。

`DistributionOrderPersistSupport` 7 处 + `DistributionRewardServiceImpl` 2 处收口。

### 删掉了三个「Wrapper 透传」方法
`DistributionOrderPersistSupport` 原来暴露：

```java
public List<DistributionOrder> listDistributionOrders(LambdaQueryWrapper<DistributionOrder> wrapper)
public long countDistributionOrders(LambdaQueryWrapper<DistributionOrder> wrapper)
public DistributionOrder getOneDistributionOrder(LambdaQueryWrapper<DistributionOrder> wrapper)
```

这三个方法**只做一件事：把 Wrapper 转手给 mapper**。它们让业务层以为自己在「用工具类」，
实际上查询条件仍然散在调用方——比直接用 mapper 更糟，因为多了一层假的封装。

现已删除，替换为 `listUncompletedByOrderSn` / `existsByOrderSn` 这类意图方法。
这类「参数是 Wrapper 的方法」本身就是收口要消灭的对象。

### 抢结算的语义保住了
`claimSettlement` 仍是**条件更新**（`eq(状态, 未完成)` 才 set 成已完成），返回 boolean 表示是否抢到。
订单完成消息会重复投递，没有这个条件更新就会重复结算、重复累计等级指标。

分销域 Wrapper：97 → 88。


#### S4 第 43 批：管理端分销员（3 个 Repository 扩展，6 处）

开工前按约定先扫了这 8 处的构成：

| 位置 | 性质 |
|---|---|
| `buildMemberQueryWrapper`（L86–149） | **Wrapper 工厂**：把 `DistributionSearchParams` 翻成条件并**返回 Wrapper 对象** |
| 手机号模糊查会员 ×2 | 可收 |
| 按会员集合查分销员 | 可收 |
| 按分销员统计客户数 | 可收 |
| 按手机号取邀请人会员 / 分销员 | 可收 |

所以 8 处里 **6 处可收，1 个方法的 2 处条件属于 query-support**。

新增/扩展：
- `MemberRepository.listIdsByMobileLike`、`findFirstByMobile`；
- `DistributionRepository`（新）：`findByMemberId`、`listByMemberIds`；
- `DistributionCustomerRelationRepository.countByDistributionId`。

**`findFirstByMobile` 与 `findByMobile` 并存**，注释写明分别用于「兜底解析邀请人」
和「校验手机号唯一」，避免以后有人用错导致重复号码不再暴露。

`buildMemberQueryWrapper` 保留：它返回的是 Wrapper 对象本身，被调用方拿去分页；
这是 query-support 的形态，抽进 Repository 就得把 `DistributionSearchParams` 整个搬进数据层。

分销域 Wrapper：88 → 82。


#### S4 第 44 批：招募申请 / 会员导入（4 个 Repository，11 处）

新增：
- `DistributionRecruitApplicationRepository`：`findLatestByMemberId`、`findPendingByMemberId`、`listPending`；
- `DistributionImportBatchRepository`：`pageBatches`；
- `DistributionImportItemRepository`：`pageByBatch`、`listFailByBatch`；
- `ConnectRepository`：`findByUnionIdAndType`、`findByUserIdAndType`。

`DistributionRecruitServiceImpl` 5 处、`DistributionMemberImportServiceImpl` 6 处收口。
顺带扩 `OrderRepository.listPaidByMember`；`OrderItemRepository.listByOrderSns` 已存在，复用。

### 两个"方向性"方法必须分开
`ConnectRepository` 的两个查询对应绑定关系的两个唯一性方向：

| 方法 | 回答的问题 |
|---|---|
| `findByUnionIdAndType` | **这个 openid 是否已被占用**（被别的会员绑了） |
| `findByUserIdAndType` | **这个会员是否已绑过**（绑的可能是别的 openid） |

导入时两个都要查：只查前者，同一会员换绑会重复插入；只查后者，会把别人已占用的 openid 抢过来。
原代码里两段条件几乎一样（都带 `union_type`），只差 `unionId` / `userId` —— 收口时把差别写进方法名。

### 「最新一条」写进方法名
招募申请允许重复提交，按会员查必须 `orderByDesc(createTime) limit 1`。
方法名 `findLatestByMemberId` / `findPendingByMemberId` 让"取最新"这件事在调用处就可见，
不会有人误以为拿到的是全部列表。

分销域 Wrapper：82 → 71。


#### S4 第 45 批：分销统计 V2（2 个新 Repository + 2 个扩展，11 处）

### 这次扫完是「可收」，和 statistics 域不同
同样带 `Statistics` 字样，但 `DistributionStatisticsV2ServiceImpl` 的条件全是**实体字段的计数**，
没有 `<Object>`/`<T>` 报表参数、没有表别名联表 SQL——所以可以收。

新增：
- `DistributionShareEventRepository`：`listByGoodsAndTimeRange`、`countByDistributionId`；
- `DistributionVisitEventRepository`：`countAll`、`countByDistributionId`、`countByGoodsId`。

扩展：
- `DistributionRepository`：`countByStatus`、`countWithParent`、`countByStatusBetween`、
  `countWithParentBetween`、`pageByStatus`；
- `DistributionOrderRepository`：`listNonRefundedBetween`。

### 佣金汇总只排除 REFUND，不排除未完成
`sumRewardAmount` 的条件是 `ne(状态, REFUND)`——**未完成结算的订单也计入已产生佣金**。
如果顺手"优化"成只统计 COMPLETE，累计佣金会在订单完成前显示为 0，运营会以为没数据。

金额计算（一级/二级佣金减售后退款）仍留在业务层，Repository 只负责「取哪些单」。

分销域 Wrapper：71 → 60。


#### S4 第 46 批：全局盘点（新增 `docs/repository-inventory.md`）

新增盘点文档，给出**权威口径**：已建 54 个 Repository；framework 剩余 722 处，
manager-api/buyer-api 27 处。按域列出总数 / query-support / 可收，并标注 9 个**从未开工**的域
（store 30、message 29、permission 25、live 24、search 22、im 20、wallet 18、payment 10、finance 6 等）。

**同时更正一次口径错误**：此前「order 103 → 8」扫的是 `modules/order/order` 一个子包，
不是整个 order 域；整域实际剩 56（含 `aftersale` 17 处从未开工）。文档里写明了这一点与教训：
**进度数字必须与扫描口径一起报**，否则「已收 95%」可能只是换了个分母。

#### S4 第 47 批：收尾（覆盖率起步 + 两份交付文档）

按「先固化成果、别再扩大未测面积」的思路收尾：

1. **覆盖率起步**：新增 `PaidMemberOrderRepositoryTest`（5 例）。它断言的是
   **生成的 SQL 条件与参数**，不是「方法被调用了」——后者在条件写错时照样绿。
   覆盖了有效资格的三条件、最近已付单不限窗口、两个加锁方法一个必须限会员一个必须不限、
   游标条件的有无。
2. **`docs/QUALITY-GATES.md`**：闸门清单、本地四条必跑命令、三个容易漏的点
   （`ci:precheck` 不含 OpenAPI 新鲜度、质量闸只拦增量、覆盖率必须跑 `-Pquality`）、
   覆盖率提升顺序与三个「假测试」反面教材。
3. **`docs/S4-SUMMARY.md`**：这一阶段改了什么、边界在哪、发现并修了哪些真实缺陷、
   三处「看起来一样其实不同」的查询为什么不能去重、遗留清单与方法论教训。

覆盖率从 24.78% → 24.79%（+5 例）。

#### S4 第 48 批：覆盖率——卡密与分销结算的条件断言（9 例）

`CardKeyRepositoryTest`（5 例）：
- `releaseReservation` / `voidAndUnbind` 必须清 **5 个字段**（状态 + 订单 + 明细 + 会员 + **分配时间**）；
- `softDeleteUnusedOrVoidedBySku` 只碰 UNUSED/VOIDED，**绝不**带 ALLOCATED（已售卡不能跟着删）；
- `updateAllocatedBatch` 空集合不发 SQL、且是**逐张** updateById（保留部分失败语义）。

`DistributionOrderRepositoryTest`（4 例）：
- `claimSettlement` 必须带旧状态守卫（消息重投会重复结算佣金）；
- 返回 0 时调用方不得去结算钱包；
- `listNonRefundedBetween` **只**排除 REFUND，参数里不得出现 COMPLETE（否则累计佣金提前为 0）；
- 时间为空时不生成时间条件。

### 手工变异验证（两次都做了）
1. 删 `releaseReservation` 的 `set(allocatedTime, null)` → 测试**红**；
2. 删 `claimSettlement` 的 `eq(状态, fromStatus)` → 测试**红**。

第一次变异时替换串没匹配上、代码没变，测试照常绿——差点得出「测试是假的」的错误结论。
这条已写进 `docs/QUALITY-GATES.md`：**变异本身也要验证「已应用」**。

覆盖率 24.79% → **24.81%**；framework 测试 1086 → **1095**。

#### S4 第 49 批：订单状态迁移守卫补测（6 例）

在 `OrderRepositoryTest` 上补 6 例，覆盖此前没测的写路径：

- `cancelWithReason`：允许取消的状态守卫 + 写入取消原因（少了守卫，已完成订单也能被取消）；
- `markPaid`：WHERE 里**同时**要求 `order_status=UNPAID` 与 `pay_status=UNPAID`
  （只有其一是重复支付回调的漏洞来源），SET 必须写 6 个字段含 `can_return`；
- `markPaid` 的 `canReturn=false`（提货卡/转账类不可退）；
- `transitionStatusIfType`：除状态外必须匹配订单类型（否则普通订单会被虚拟商品流程改状态）；
- `markCompleteTime`：**只写时间不改状态**（履约完成 ≠ 订单完成）；
- `markDeletedBySn`：只写 `delete_flag`，不物理删除（订单要留档对账）。

**覆盖率没有上升**（24.81% → 24.81%）：这些方法本来就被其它用例「经过」过，
新增用例的价值是**把守卫条件锁死**，不是提高行覆盖。测试数与覆盖率不是线性关系，这点值得记住。

**又踩到一次 MyBatis-Plus 参数懒填充**：只调 `getSqlSet()` 时 WHERE 参数还没进
`getParamNameValuePairs()`，必须先渲染 `getSqlSegment()`。两个用例因此先红后绿。

**变异验证**：去掉 `markPaid` 的 `pay_status` 条件 → 测试**红**。

#### S4 第 50 批：店铺域开局（2 个新 Repository + 3 处扩展，16 处 + 6 例测试）

按「收口和测试一起做」的方式开工 `store` 域。

新增：
- `StoreRepository`：按店名查、按会员查、查营业中/未删除营业中、改营业状态、回写商品数；
- `StoreDetailRepository`：按店铺查详情、设置结算日、更新发货地址、更新售后地址。

扩展：`ClerkRepository.listByStoreId` / `deleteShopkeepers`、`FootprintRepository.listByStoreAndMember`。

转换：`StoreServiceImpl` 12 处、`StoreDetailServiceImpl` 4 处。

### 两个「不能合并」的方法
`listOpen` 与 `listOpenNotDeleted` 看起来只差一个条件。合并后，重建店员那条路径
会把**已删除店铺**也重新建成店员——等于删掉的店铺「复活」。

### 地址更新不接受 DTO
发货/售后地址各是**固定 5 个字段**。Repository 签名把 5 个字段列出来，不接收 web 层的
`StoreDeliverGoodsAddressDTO`：数据层不该认识 controller 的入参类型；少写一个字段
（例如手机）会出现「地址改了、手机还是前任的」，快递员联系不上人。

### 测试（6 例，全部做过变异验证）
`StoreRepositoryTest` 覆盖：店名精确匹配、两个列表方法的条件差异、关店只改状态、
两组地址各 5 个字段、结算日只写一个字段。

**变异验证**：删掉 `updateSalesConsignor` 的 `set(salesConsignorMobile)` → 测试**红**。

### 两次踩坑
1. 又一次 MyBatis-Plus 参数懒填充：只调 `getSqlSet()` 读不到 WHERE 参数，必须先 `getSqlSegment()`；
2. 变异后用 `git checkout --` 还原**失败**——被变异的文件是新增未跟踪文件，git 不认识它。
   只能手工把删掉的行加回去。**对未提交的新文件做变异要格外小心**。

店铺域 Wrapper：30 → 13（剩 `BillSearchParams`/`StoreSearchParams` 8 处 query-support、
`FreightTemplateServiceImpl` 3 处、`StoreAddressServiceImpl` 1 处，以及 `BillQuerySupport` 1 处）。
覆盖率 24.81% → **24.85%**。


#### S4 第 51 批：店铺域收尾（运费模板 / 店铺地址，6 处 + 5 例测试）

新增：
- `FreightTemplateRepository`：按店铺查/分页、**按店铺+主键删除**；
- `FreightTemplateChildRepository`：按模板查子项、按模板整批删；
- `StoreAddressRepository`：按店铺分页。

转换：`FreightTemplateServiceImpl` 3 处、`FreightTemplateServiceChildImpl` 2 处、
`StoreAddressServiceImpl` 1 处。

### 越权保护写进了删除签名
`deleteByStoreIdAndId(storeId, id)` —— 模板属于店铺，只按主键删的话，店铺 A 能删掉店铺 B 的
运费模板：**运费规则被清空，下单直接算错钱**。参数顺序把 `storeId` 放前面，强迫调用方想到店铺维度。

### 子项没有独立生命周期
`FreightTemplateChildRepository.deleteByTemplateId` 整批删，不提供「按子项 id 删」——
子项随模板生死，留孤儿行会让模板读到失效的计费明细。

### 测试（5 例，做过变异验证）
列表/分页限定店铺、删除同时匹配店铺与主键、子项按模板查与整批删。

**变异**：删掉 `deleteByStoreIdAndId` 里的 `eq(storeId)` → 测试**红**（只剩 id 条件）。
还原时再次遇到「新文件 git 不认识」，改为手工加回——已写进 `QUALITY-GATES`。

### 店铺域结论
Wrapper：30 → **7**，剩余全部是 query-support（`BillSearchParams` 4、`StoreSearchParams` 2、
`BillQuerySupport` 1）。**store 域结构性完成，不再收。**

覆盖率 24.85% → **24.86%**；framework 测试 1107 → **1112**。


#### S4 第 52 批：站内信/短信模板（3 个 Repository，25 处 + 6 例测试）

新增：
- `NoticeMessageRepository`（13 个方法）；
- `WechatMessageRepository` / `WechatMPMessageRepository`（按场景码查模板）。

转换：`NoticeMessageServiceImpl` **25 处全部收口**（19 处模板 + 6 处微信模板）。

### 这批的核心风险：`or` 的分组语义
这个域有一批历史数据迁移，条件大量是「场景码命中 **或** 标题模糊命中」：

```java
.eq(sceneCode, "ORDER_EVALUATION").or().like(noticeNode, "订单评价")
.eq(type, "MEMBER").and(w -> w.in(sceneCode, ...).or().in(noticeNode, ...))
```

一旦被"整理"成连续 AND 条件，**删除范围会放大**——把本该保留的模板一起删掉，
结果是用户收不到通知、商家收不到订单提醒，而且**没有任何报错**。

所以：
1. 每条迁移规则一个**独立命名**的方法（`deleteBySceneCodeOrNodeLike`、
   `deleteByTypeAndSceneCodesOrNodes`……），不提供通用 `deleteByWrapper`；
2. 方法名里的 `Or...` 后缀就是在提醒调用方「这里有一个 or」；
3. 注释写明"分组不能拆：拆开后 type 条件会作用于组内每一行，删除范围被放大"。

### 测试（6 例，做过变异验证）
断言生成的 SQL 里有 `OR`、有分组括号、参数包含全部分支值；
模板解析带 `LIMIT 1`；平台关闭只写 `notice_status`；类型为空时不生成类型条件。

**变异**：删掉 `deleteBySceneCodeOrNodeLike` 的 `.or()` → 测试**红**（SQL 里没有 OR）。

### message 域结论
29 → **4**（`MessageVO` 2 处 query-support、`MemberMessageServiceImpl`/`StoreMessageServiceImpl`
各 1 处列表查询属 query-support）。**message 域结构性完成。**

覆盖率 24.86% → **24.91%**；framework 测试 1112 → **1118**。


#### S4 第 53 批：权限域（6 个 Repository，19 处 + 7 例测试）

新增：
- `RoleRepository`、`RoleMenuRepository`、`DepartmentRoleRepository`、`UserRoleRepository`
  （角色与三张关联表）；
- `AdminUserRepository`（按用户名查、按主键批量查、按部门计数）；
- `MenuRepository`（按角色查菜单）。

转换：`RoleServiceImpl` 3、`DepartmentRoleServiceImpl` 3、`RoleMenuServiceImpl` 3、
`UserRoleServiceImpl` 2、`AdminUserServiceImpl` 4、`MenuServiceImpl` 2、`DepartmentServiceImpl` 1 = 18 处。

### 删除角色的两道占用校验
`countByRoleIds` 分别落在 `department_role` 与 `user_role` 上，任一大于 0 就拒绝删除。
条件写错的后果：

| 漏掉 | 后果 |
|---|---|
| 部门占用 | 部门还在用这个角色，角色被删 → 部门失去权限且无提示 |
| 管理员占用 | 管理员还挂着角色，角色被删 → 登录后菜单一片空白 |

测试断言的是**关联列名与参数值**（`role_id` + IN），不是「方法被调用了」。

### 一处保留原语义的可疑查询
`MenuServiceImpl.findByRoleIds` 原来用字符串列 `"role_id"` 查 `breeze_menu`，但 `Menu` 实体上
**没有 roleId 字段**。Repository 里保留字符串列写法并在注释中标明：
该列是否真实存在需要单独确认，已记入遗留清单。**没有擅自改成关联表查询**——
那是行为变更，不是收口。

### 测试（7 例，做过变异验证）
默认角色过滤、两道占用校验的列与 IN 语义、菜单关联按 role_id 批量删、
菜单占用按 `menu_id`（而非 `role_id`）、部门占用按 `department_id`、空集合不发 SQL。

**变异**：把部门占用校验的 `role_id` 误改成 `department_id` → 测试**红**。

### 权限域结论
25 → **6**，剩余全是「把 Wrapper 当参数传进接口」的方法
（`adminUserPage`、`tree`、`searchList`、`queryLog`），属 query-support。**结构性完成。**

覆盖率 24.91% → **24.94%**；framework 测试 1118 → **1125**。


#### S4 第 54 批：直播域（3 个 Repository，18 处 + 4 例测试）

新增：
- `LiveGoodsRepository`：按直播间查（含倒序变体）、按 SKU 查、批量显示隐藏、
  清推荐、**SQL 自增**下单次数与购买数；
- `LiveRoomRepository`：`markLiving`（`<> LIVING` 守卫）、`markEnded`（`= LIVING` 守卫 + 四项统计同条落库）；
- `LiveRelationRepository`：封禁（按店铺/按用户+店铺解封）、优惠券（查/删/清推荐/按券查）、
  观看用户（取最早一条、计数）、聊天消息（按直播间+用户删）。

转换：`LiveGoodsServiceImpl` 6、`LiveBlockServiceImpl` 3、`LiveCouponServiceImpl` 3、
`LiveRoomServiceImpl` 2、`LiveUserServiceImpl` 2、`LiveMessageServiceImpl` 1、
`LiveCouponReadSupport` 1 = 18 处。

### 开播/关播的 CAS 守卫不对称，这是有意的

| 操作 | 守卫 | 原因 |
|---|---|---|
| 开播 | `status <> LIVING` | 已结束的直播间**允许重新开播**；写成 `= NEW` 会让「结束后再开一次」失败，主播侧表现为「点了没反应」 |
| 关播 | `status = LIVING` | 只有正在直播的才能结束 |

关播还把**结束时间与四项统计值**和状态写在同一条 SQL：分两步写会留下
「状态已结束但观看人数还是旧值」的窗口，前端立刻拉取就会看到 0。

### 两处「不能只按用户维度操作」
- 解封限定 `userId + storeId`：同一人可能在 A 店被封、仍是 B 店正常观众；
- 优惠券清推荐按**整个直播间**清，而不是只清「当前已推荐的」——后者并发下会漏。

### 测试（4 例，做过变异验证）
开播守卫 `<>`、关播守卫 `=` 且 5 个字段同条写入、两个方法抢不到时如实返回 false。

**变异**：开播守卫 `<>` 改成 `=` → 测试**红**。

### 直播域结论
24 → **6**，剩余全是 `*SearchDTO`（query-support）。**结构性完成。**

覆盖率 24.94% → 24.94%（本批收口的代码大多已被既有 `LiveRoomStatusCasTest` 间接覆盖，
新增 4 例锁的是条件语义，不涨行覆盖）；framework 测试 1125 → **1129**。

#### S4 第 55 批：客服会话（3 个 Repository，15 处 + 6 例测试）

新增：
- `ImMessageRepository`：标已读（会话/全部）、查未读、统计未读（用户/会话）、**双向历史消息**；
- `ImTalkRepository`：**双向查会话**、更新最后一条消息、按参与人查会话列表；
- `SeatRepository`：按租户查坐席、按用户名查、按租户查坐席设置。

转换：`ImMessageServiceImpl` 6、`ImTalkServiceImpl` 6、`SeatServiceImpl` 2、
`SeatSettingServiceImpl` 1 = 15 处。

### 这批的核心：`(A且B) 或 (B且A)` 必须成组
会话与历史消息都是「两人一条」，所以条件天然是双向的：

```
(to=me AND from=other) OR (to=other AND from=me)
```

展平或漏掉任一个方向，后果不是"查不到"，而是**串会话**——用户看到别人的聊天记录。
所以 `listHistoryBetween` / `findBetween` 的注释里都写明了「两个方向都要匹配」。

### 按昵称搜索要排除自己那一侧
`listByParticipant` 的昵称条件带 `ne(userId, me)`：不排除的话，搜自己的昵称会把
自己的会话全搜出来，看起来像"搜到了别人"。

### 测试（6 例，变异验证做过两次）
第一次断言写的是「参数里含 ME/OTHER 各两次」，变异后**没红**——因为断言太弱，
改成「SQL 里 `to_user`/`from_user` 各出现 **2 次**」后，变异（删掉反向的 `from_user` 条件）
如期变红（expected 2 but was 1）。

**这条值得记住：断言"值存在"不够，要断言"结构出现几次"。**

### 客服域结论
20 → **5**（3 个 `*QueryParams` + `ImImageService` 1 处），均为 query-support。**结构性完成。**

覆盖率 24.94% → **25.00%**；PMD 106 → **105**（本批消除了一个既有告警）；
framework 测试 1129 → **1135**。

#### S4 第 56 批：采购域（5 个 Repository，12 处 + 4 例测试）

新增：
- `InventoryCountRepository`：盘点单分页（按店铺）、盘点明细分页（可选商品名）、明细全量查；
- `DamageReportRepository`：报损单分页、**按状态分组统计**、明细查；
- `StockReasonRepository`：原因字典分页（两个条件均可空）；
- `ProcurementInboundRepository`：入库单分页（三个条件均可空）；
- `ProcurementOrderItemRepository`：采购单明细查。

转换：`InventoryCountServiceImpl` 2、`InventoryCountItemServiceImpl` 2、`DamageReportServiceImpl` 2、
`DamageReportItemServiceImpl` 1、`ProcurementInboundServiceImpl` 1、`StockReasonServiceImpl` 1、
`ProcurementOrderServiceImpl` 1 = 10 处；顺带把 `DamageReportServiceImpl` 的私有
`buildQueryWrapper` 一并收进 Repository（净减 1 个工厂方法）。

### 状态统计**不带状态条件**，这是有意的
`countGroupByStatus` 复用同一组筛选但传 `includeStatus=false`：
带上状态条件会让每种状态只统计到自己，结果永远只返回一个分组。
注释里写明了这一点，避免以后"统一参数"时把 `false` 改成 `true`。

### 平台端 vs 店铺端
`pageByStore` 的 `storeId` 为空表示平台端看全部。条件开关写错的两个方向后果相反：
- 传 null 却仍然拼 `store_id = null` → **查不到任何数据**；
- 传了值却没拼 → **越权看到别家数据**。

### 测试（4 例，做过变异验证）
店铺端拼 `store_id`、平台端不拼、原因字典两条件可空、入库单三条件可空。

**变异**：把 `pageByStore` 的条件开关去掉（无条件拼 `store_id`）→ 平台端用例**红**。

### 采购域结论
16 → **4**，剩余是 `buildQueryWrapper`（Wrapper 工厂，含按商品名反查明细 ID 的子查询），
属 query-support。覆盖率 25.00% → **25.03%**；framework 测试 1135 → **1139**。

#### S4 第 57 批：系统设置 + 库存出库（4 个 Repository，21 处 + 5 例测试）

新增：
- `StockOutboundRepository`：**5 个状态推进（全部 CAS）**、明细分页/删除、出库单分页；
- `StockFlowRepository`：库存流水分页（8 个可选条件）；
- `SystemSettingRepository`：APP 版本去重/分页、物流公司按编码查/启用列表、店铺物流设置、
  行政区划（清空、按名查、按父级查、按城市编码+区县查、按层级查）。

转换：`StockOutboundServiceImpl` 6、`StockOutboundItemServiceImpl` 2、`StockFlowServiceImpl` 2、
`AppVersionServiceImpl` 2、`LogisticsServiceImpl` 3、`RegionServiceImpl` 5、
`LogisticsGatewaySupport` 1 = 21 处。

**`system` 与 `stock` 两域均清零（0 处）。**

### 出库单是状态机，每一步都要 CAS 守卫
| 步骤 | 允许来源 | 守卫失效的后果 |
|---|---|---|
| 修改草稿 | DRAFT / REJECTED | 已审核单据被改内容 |
| 提交审核 | DRAFT / REJECTED | 已完成单据被拉回待审核 |
| 审核通过 | AUDITING | **重复扣库存** |
| 审核驳回 | AUDITING | 已完成单据被改成驳回 |
| 取消 | DRAFT / AUDITING / REJECTED（**不含 COMPLETED**） | **重复回滚库存** |

提交审核时还特意把上一次的 `audit_by/audit_time/audit_remark` 置空：
驳回后重新提交不能残留旧审核人，否则审计日志会指向错误的人。

### 测试（5 例，做过变异验证）
五个推进方法的守卫状态集合、审核通过写 5 个字段、驳回不写完成时间、
草稿修改不碰状态、取消不含 COMPLETED。

**变异**：去掉审核通过的 `eq(status, AUDITING)` → 测试**红**。

### 又一次「参数懒填充」
`markCancelled` 的用例只调了 `getSqlSet()` 就读参数，WHERE 参数还没填充，测试先红。
补 `getSqlSegment()` 后通过——这是本轮第四次踩同一个坑，已写进 `QUALITY-GATES`。

覆盖率 25.03% → **25.08%**；framework 测试 1139 → **1144**。

#### S4 第 58 批：搜索词库（SearchWordRepository，7 处 + 5 例测试）

先扫构成：**22 处里 11 处是 query-support**——
`GoodsSearchServiceImpl` 的 9 处是「搜索参数 → 多表 SQL」的构造器（`buildSharedWhere` 工厂 +
3 个 `applyXxx` 辅助），`HotWordsSearchParams` 2 处是 `<T> QueryWrapper<T>` 工厂，
外加 `HotWordsHistoryServiceImpl.statistics` 复用该工厂。

可收的只有自定义分词与热词历史的简单查询：

新增 `SearchWordRepository`：`listEnabled`、`findByName`、`deleteByName`、`deleteByNames`、
`pageByNameLike`、`existsByName`、`listByCreateTimeBetween`。

转换：`CustomWordsServiceImpl` 6、`HotWordsHistoryServiceImpl` 1 = 7 处。

### 一个「看着像 bug、但不能修」的约定
`custom_words.disabled` 的取值是反的：**1 表示启用**。

改成 0 会让线上已部署的分词词典立刻失效——部署接口返回空词典，搜索分词退化成单字切分。
测试 `listEnabledUsesInvertedFlag` 就是钉这个值，注释写明"不做修正"。

**变异**：把 `disabled` 从 1 改成 0 → 测试**红**。

### 搜索域结论
22 → **12**，剩余全部是 query-support（多表搜索构造器 + 参数工厂）。**结构性完成。**

覆盖率 25.08% → **25.11%**；framework 测试 1144 → **1149**。

#### S4 第 59 批：微信与视频号（WxChannelRepository + 3 处扩展，10 处）

新增 `WxChannelRepository`：类目分页、按时间区间查订单/退款（均排除已删除）。

扩展：`OrderRepository.listByReceivableNo`（同笔支付拆单）、
`ConnectRepository.deleteByUnionIdAndType`（取关解绑）。

转换：
- `wechat`：`WechatMPServiceImpl` 1、`WechatSceneMessageSender` 2、`WechatUtil` 1 = 4 处；
- `wxchannels`：`WxChannelCategoryServiceImpl` 1、`WxChannelOverviewServiceImpl` 2 = 3 处，
  并删掉两个已无调用方的 `rangeWrapper` / `rangeRefundWrapper` 工厂。

### 一处「同一个 Repository 服务两张表」的取舍
`WxChannelRepository` 同时持有类目、订单、退款三个 mapper。
理由：它们共享同一条「视频号同步」生命周期，拆成三个类只会多两个注入点、
而调用方（概览页）本来就要同时用到订单与退款。

### 未收的部分（明确记录）
| 位置 | 处数 | 原因 |
|---|---|---|
| `WechatOrderSyncJournal` | 7 | 微信订单同步流水：字段集依赖分支（`SUCCESS`/`SKIPPED`/`successTime`/`successHash`/`receiveStatus`），收进 Repository 要引入 Map 或大量重载，收益低于风险 |
| `WechatOrderSearchParams` | 2 | Wrapper 工厂，query-support |
| `WxChannel*SearchParams` | 6 | 同上 |

`WechatOrderSyncJournal` 的幂等语义（重试复用同一版本、摘要不含明文凭据、
收获通知不覆盖发货状态）靠这些分支维持，**保持原样**。

### 测试调整
`WechatSceneMessageSenderTest` 与 `WechatMPServiceImplOrderSwitchTest` 的三处改动值得记：
1. 依赖从 service 换成 repository 后，桩必须打在被包装的 mapper 上；
2. `selectOne(wrapper)` 与 `selectOne(wrapper, false)` 是**不同重载**，桩错重载会静默返回 null；
3. 构造顺序：repository 要用 mock，mock 必须在构造之前创建。

覆盖率 25.11% → 25.11%（本批收口的多是既有测试已覆盖的路径）；
framework 测试 1149 → 1149（测试改造而非新增）。

#### S4 第 60 批：钱包域（WalletRepository，13 处）

新增 `WalletRepository`：余额按会员查、提现审核/转账确认（**CAS**）、按商户单号+状态查提现、
提现分页、按充值单号查、充值分页、余额流水分页（管理端/会员端）。

转换：`MemberWalletServiceImpl` 6、`MemberWithdrawApplyServiceImpl` 3、`RechargeServiceImpl` 3、
`WalletLogServiceImpl` 1 = 13 处。

### 涉钱部分怎么切
**Repository 只做「按主键/业务单号查改」，不碰金额计算。**
加/减余额、冻结/解冻、金额一致性校验全部留在业务层——它们是资金规则，不是查询条件。

两个 CAS 守卫保持原语义：
- `markAudited`（APPLY → VIA_AUDITING/FAIL_AUDITING，同时写备注与审核时间）；
- `markTransferSuccess`（WAIT_USER_CONFIRM → SUCCESS）。

返回 false 意味着状态已被别人改过，调用方必须据此**不再发消息、不再打款**。

### 未收的 5 处（都是列表查询的动态条件）
`MemberWalletServiceImpl` 1（余额流水分页的旧分支）、`MemberWithdrawApplyServiceImpl` 1、
`RechargeServiceImpl` 2、`WalletLogServiceImpl` 1（管理端流水分页）——
这些是「多条件可选 + 时间区间」的列表查询，已在 Repository 里提供对应方法，
但**旧代码路径仍保留未删**（避免一次改动同时动查询与调用方）。下一批清掉。

### 测试改造踩的四个坑
1. `@lombok.RequiredArgsConstructor` 全限定注解 + 手工插字段 → **重复字段**，编译报"已定义"；
2. 构造参数个数：`MemberWithdrawApplyServiceImpl` 有 5 个 final 字段，测试写成了 7 个；
3. `spy(...)` 的桩打在 `service.getOne(...)` 上，依赖换成 Repository 后**永不被调用**；
4. 测试类缺 `when` 静态导入（原来只用 `doReturn`）。

覆盖率 25.11% → 25.11%（本批多为既有路径）；framework 测试 1149（改造为主）。

#### S4 第 61 批：支付域（RefundLogRepository，10 处）

新增 `RefundLogRepository`：`existsRefundedByAfterSaleNo`、`existsRefundedByOrderSnAndAfterSaleNo`、
`findByPaymentReceivableNo`、`findByAfterSaleNo`。

扩展 `OrderRepository`：`updatePayOrderNoBySn`、`updatePayOrderNoByTradeSn`、
`listRecentPaidByMember`。

转换：`RefundSupport` 1、`WalletPlugin` 1、`AliPayPlugin` 2、`WechatPlugin` 2、
`WechatRefundSupport` 1、`RefundLogServiceImpl` 1、`PaymentSuccessSupport` 2 = 10 处。
**payment 域清零。**

### 退款幂等的两个口径不能合并

| 方法 | 口径 | 用在哪 |
|---|---|---|
| `existsRefundedByAfterSaleNo` | 只按售后单号 | 售后退款（售后单号唯一） |
| `existsRefundedByOrderSnAndAfterSaleNo` | 订单号 + 售后单号 | 余额退款（**取消退款的售后单号固定为 `ORDER_CANCEL`**） |

合并成一个会误判：同一订单的多次取消退款只按售后单号判重，第二次会被当成"已退过"而跳过——
用户该拿的钱没到账。

### 支付单号回写分两个方法
`updatePayOrderNoBySn`（普通订单）与 `updatePayOrderNoByTradeSn`（合并支付按交易号）。
原实现用 `if ("ORDER") ... else if ("TRADE")` 分支写两段几乎相同的 Wrapper，
现在调用方一眼能看出走哪条路径。

### 测试改造
支付域有一批测试用匿名子类构造插件（`new WechatPlugin(...) { @Override ... }`），
字段数变化后参数要对齐。踩了一次**嵌套类字段**：`WechatPlugin` 内部还有个 static 类有 7 个
`private final` 字段，按全文计数会算成 16 个（实际外层 9 个）。

覆盖率 25.11% → 25.10%（-0.01pp，在 0.2pp 容差内；本批未新增测试）；
framework 测试 1149（改造为主）。

#### S4 第 62 批：财务导出 + 钱包遗留（11 处 + 4 例测试）

新增 `StoreFlowRepository`（`countExport` / `pageExport`，条件构造私有）。
`WalletRepository` 补 `countLogsForExport` / `pageLogsForExport`。

转换：`FinanceExportServiceImpl` 6（含删掉两个 `buildXxxWrapper` 工厂）、
`MemberWalletServiceImpl` 1、`MemberWithdrawApplyServiceImpl` 1、`RechargeServiceImpl` 1、
`WalletLogServiceImpl` 1 = **10 处**。

**`finance` 清零；`wallet` 由 5 降到 1**（剩下 1 处是把 Wrapper 传给自定义聚合的
`baseMapper.getRecharge(wrapper)`，属固定的结构性例外）。

### 导出与列表的边界：不让 Wrapper 穿出去
导出是「先 count 判上限，再 page 分批」。两次要用同一组条件，所以很容易写成
「Repository 返回 Wrapper」——那就是假封装（等于把 `listDistributionOrders(wrapper)` 那类
直通方法又写一遍）。这里改成：条件构造是 Repository 的**私有方法**，对外只暴露
`countExport(...)` 与 `pageExport(...)`。

### 两个导出的时间条件**故意不同**
| 导出 | 单边时间 | 理由 |
|---|---|---|
| 店铺流水 | **不生效** | 单边条件容易全表扫描，撞行数上限 |
| 钱包流水 | 用 `ge`/`le` | 历史行为，改了会让两边行数对不上 |

注释里写明了，避免以后「统一时间处理」时把两者合并。

### 变异存活 → 补测试
第一次做变异（`between` 改成 `ge`）**测试全绿**——说明这块根本没覆盖。
补 `StoreFlowRepositoryTest`（4 例）后再变异，测试**红**。

补测试时又踩一次参数懒填充（第 5 次）：`getParamNameValuePairs()` 必须先
调用 `getSqlSegment()`；另外 `ORDER BY create_time` 一定存在，断言「不含 create_time」
是错的，应断言「不含 BETWEEN」。

覆盖率 25.10% → **25.13%**；framework 测试 1149 → **1153**。

#### S4 第 63 批：优惠券核销（MemberCouponRepository + CouponRepository，17 处 + 6 例测试）

新增 `MemberCouponRepository`（13 个方法，含**核销 CAS**）与 `CouponRepository`（4 个方法）。
转换 `MemberCouponServiceImpl` 13 + `CouponServiceImpl` 4 = 17 处。

### 券域的核心风险：一张券只能核销一次
`markUsedCas` 的 WHERE 必须同时含 **券主键 + 会员 + 仍是 NEW**：

| 少了哪个条件 | 后果 |
|---|---|
| 会员 | 能拿别人的券 id 核销，对方的券被作废、自己拿到折扣 |
| 状态 | 同一张券被两个订单同时抵扣 |

Service 层的前置查询**挡不住**：查询与更新之间有窗口，并发必然穿透。
所以断言落在最终 SQL 上。

### 撤销核销必须清空使用时间
`recoverToNew` 把状态退回 `NEW` 时若不清 `consumption_time`，
券会呈现「未使用但有用时」的脏状态，对账和客服排查都会被误导。

### 变异验证（两发两中）
1. 去掉核销的状态守卫 → `markUsedCasGuardsMemberAndStatus` **红**；
2. 撤销核销不清空 `consumption_time` → `recoverToNewClearsConsumptionTime` **红**。

第一次只写了「update 被调用 2 次」这类断言，**变异存活**——说明检查调用次数没有意义，
要检查的是**条件本身**。

### 发现一处可疑代码（未改，待确认）
`getMemberCouponsPage` 里：

```java
queryWrapper.eq(Strings.isNotEmpty(param.getScopeType()), "mc.scope_type", param.getPromotionStatus());
```

条件判的是 `scopeType`，取值用的却是 `promotionStatus`。看着像复制粘贴错位。
没改：改了会改变管理端列表的筛选结果，需要产品确认预期行为。

覆盖率 25.13% → **25.16%**；framework 测试 1153 → **1159**。

#### S4 第 64 批：礼品卡活动（GiftCardCashRepository，6 处 + 4 例测试）

新增 `GiftCardCashRepository`：制卡批次计数、逻辑删除活动、卡密三类计数、
**活动行锁**、批量取卡密。

转换 `GiftCardCashServiceImpl` 6 处（7 处里的 1 处 `pageActivity` 保留，见下）。

### 制卡超发只靠一把行锁挡
制卡是三步：读已发数量 → 算可发数量 → 写入。没有行锁时，
两个线程同时读到「已发 998，总量 1000」，各自发 2 张，最终 1002 张。
`lockActivity` 的 `FOR UPDATE` 是**唯一防线**，测试直接断言 SQL 含 `FOR UPDATE`。

**变异**：去掉 `FOR UPDATE` → `lockActivityUsesForUpdate` **红**。

### `pageActivity` 故意留在业务层
它的 `activityStatus=NORMAL` 分支是三层嵌套 OR：

```
(validity=LONG_TERM OR validity=AFTER_ACTIVATE_MONTHS
 OR (validity=FIXED_UNTIL AND (valid_end_time IS NULL OR valid_end_time > now)))
```

搬进 Repository 只能把整个参数对象也搬进去，收益低于风险 → 归入 query-support。

### 三个 `GiftCardCash*Support` 未收：它们是静态工具类
`GiftCardCashCredentialSupport`(11)、`GiftCardCashBatchSupport`(6)、`GiftCardCashTradeSupport`(5)
都是 `public class` + `public static` 方法，**mapper 由参数传入**，没有可注入的依赖。

要在里面收口，前提是先把它们改成 Spring Bean —— 那是设计改动，会牵连所有静态调用方
（含测试），不属于 S4「把 Wrapper 搬进 Repository」的范围。**本批不动，已记录待决策。**

覆盖率 25.16% → **25.17%**；framework 测试 1159 → **1163**。

#### S4 第 65 批：券活动与提货卡（3 个 Repository，8 处）

新增：
- `CouponActivityRepository`：有效活动列表、子券查/删（按活动、按券）；
- `MemberCouponSignRepository`：**领取幂等判定**；
- `GiftCardCashRepository` 补提货卡两个方法（带锁查卡、兑换 CAS）。

转换：`CouponActivityServiceImpl` 3、`CouponActivityItemServiceImpl` 2、`PickupCardServiceImpl` 3 = **8 处**（顺带把 `PickupCardServiceImpl` 里「按交易号查订单」也换成 `OrderRepository.listByTradeSn`）。

### 领取幂等只看「未失效的签到」
`existsEffectiveSign` 带 `invalid_time > now`：过期记录不算已领。
去掉这个条件后，活动结束再重开时**所有人都领不了**（因为历史签到还在）。

### 提货卡两个方法合在一起才有意义
- `findPickupCard(id, lock)` —— 归属校验**必须早于幂等返回**。顺序反了，别人能通过猜卡 ID 拿到你的交易。
- `markPickupRedeemed(...)` —— CAS：`status=BOUND AND pickup_trade_sn IS NULL`。
  返回 false 表示已被别人兑换（双击/多标签页），调用方必须抛错而不是继续创建交易。

### 枚举取值踩了一次
`CouponActivitySendTypeEnum.ALL` 是**枚举常量本身**，不是 `getCode()`；
写错后编译报"找不到符号"。

覆盖率 25.17% → **25.18%**；framework 测试 1163（改造为主，补了 3 个测试文件的依赖注入）。

#### S5 第 1 批：覆盖率补强（结算价 + 采购入库，19 例测试）

S4 收口告一段落，转**覆盖率**（这是最大短板：75% 的代码没有测试保护，
前几批里三次遇到「变异存活」都在这片区域）。

先按 JaCoCo 报告找缺口，只挑**有业务语义**的 0% 类，跳过 DTO/接口：

| 类 | 未覆盖行 | 处理 |
|---|---|---|
| `ProcurementInboundServiceImpl` | 93 | **本批覆盖** |
| `StoreFlowAssembler` | 40 | **本批覆盖** |
| `MerchantTransferWithAuthorizationRequest` | 83 | 跳过：Lombok 构建的请求体 |
| `CartService` | 53 | 跳过：接口 |
| `WechatMediaUtil` / `WechatOrderQuerySupport` | 120 | 待做：外部 HTTP |

### `StoreFlowAssembler`：礼品卡补贴是「先减后加」
`PriceDetailDTO.setFlowPrice` 会触发 `recount()`，按 goodsPrice/freight/discount 重算——
直接设 flowPrice 会被覆盖成 0。

更重要的是语义：`recount()` 把礼品卡从**实付**里扣掉（100 → 85），组装流水时再加回
**结算基数**（85 + 15 + 5 = 105）。净效果是商家仍按 100 结算，多出的 15 由平台承担。
只减不加，商家会少结算一笔礼品卡的钱。

平台券比例也是**反向**的：`siteCouponPoint` 存「店铺承担比例」，
流水里要「站点承担 = 100 - 店铺承担」。混用会让平台券佣金多算或少算。

**变异**：比例不取反 → 2 个用例**红**。

### `ProcurementInboundServiceImpl`：三处账实不符
- 入库数量超过剩余待收 → 多入库；
- 部分入库却标成已完成 → 剩下的货再也没人催；
- 全部入库却停在部分入库 → 采购单永远结不掉。

10 个用例覆盖：无店铺上下文、采购单不存在/已完成、超量、明细不属于该单、
SKU 不存在、部分入库状态、全部入库状态、金额累加、库存流水上下文。

**变异**：① 部分入库也标完成 → **红**；② 去掉超量校验 → **红**。

覆盖率 **25.18% → 25.47%**；framework 测试 1163 → **1182**。

#### S5 第 2 批：采购单状态机 + 小程序模板契约（20 例测试）

### `ProcurementOrderServiceImpl`（46 行 0% → 13 例）
四个推进口各自要挡两件事：**跨店操作**、**状态跳跃**。

| 口 | 允许来源 | 拦住什么 |
|---|---|---|
| 提交 | DRAFT | 已提交单重复提交 |
| 审核 | SUBMITTED | 草稿直接审核通过 |
| 关闭 | 除 COMPLETED / CLOSED | 账已结清还挂关闭状态 |
| 详情 | — | 猜 ID 拉别家采购明细 |

另外钉住建单的税额口径：不含税单价 = 含税 / (1 + 税率)，
小计与合计按**含税价**累加（113 × 2 = 226）。

**变异**：去掉跨店归属校验 → **2 个用例红**。

### `WechatMPMessageServiceImpl`（83 行 0% → 7 例）
`init()` 主体是微信 HTTP 调用（`HttpUtil.get` / `doPostWithJson`），
单测价值低且容易写出「测 mock」的假测试。真正可测的是 `initData()` 的 **7 条预置模板契约**：

| 契约 | 破坏后的后果 |
|---|---|
| `sceneCode` ∈ `NoticeMessageNodeEnum` | 按场景码匹配不到模板 |
| `defaultKidTexts` 数量 == `keyWord` 数量 | 微信按位置填值，个数不符整条消息被拒 |
| tid / defaultCode / sceneCode 各自唯一 | 初始化后只有一条能命中 |
| 变量名形如 `thing1` / `character_string15` | 微信侧参数名不识别 |

**变异**：发货模板少一个变量名 → **红**。

`init()` 本身仍是 0%——**这是有意的**：它需要真实微信凭据。
已在盘点里标注为「外部依赖，不做单测」。

覆盖率 **25.47% → 25.78%**；framework 测试 1182 → **1202**。

#### S5 第 3 批：商品批量导入（9 例测试）

### `GoodsImportServiceImpl`（72 行 0% → 9 例）
导入是「运营把 Excel 丢进来」的入口，**没有表单校验挡在前面**，所以错误必须在这里拦住，
而且要指出是哪一列错了。

| 场景 | 之前的后果 | 现在 |
|---|---|---|
| 行不满 15 列 | 后面按下标取值越界 | 提示「表格内容填写完全」 |
| 有空白格 | 解析拿到空串 | 同上 |
| 分类不是「ID-名称」 | `StringIndexOutOfBounds` 内部异常 | 提示「请选择商品分类」 |
| 分类 ID 不存在 | 商品挂在空分类上 | 报出分类名供核对 |
| 物流模板格式错 / 不存在 | 同上两类问题 | 分别提示 |

正常路径也钉住了：分类路径拼成「祖父,父,自己」（`G1,P1,C1`）、
详情包 `<p>`、单位取「-」之后、多行逐条建商品。

**变异**：去掉「分类存在性校验」→ **红**。

### 又一次变异还原失败（第二次）
第一次还原把分类校验**挪到了模板校验之后**——语义没变（都是抛错），但**校验顺序变了**：
分类不存在的行会先报「配送模板不存在」，运营看到的是错误的列。

`git diff` 立刻暴露了这一点，我按原位置重放才恢复。教训：
**变异还原要看 diff，不能只看脚本说"已还原"。**

### `WechatRefundSupport`（42 行 0%）——**主动跳过**
`matchesRefundLog`（退款单号 + 金额匹配的纯逻辑）**已有测试**。
剩的 42 行是 `refundNotify` 的验签链路：`new NotificationParser(config)` 内联构造、
需要真实微信证书与签名，只能 mock 到「测自己的 mock」。
记为**外部依赖，不做单测**，与 `WechatMPMessageServiceImpl.init()` 同类。

覆盖率 **25.78% → 25.95%**；framework 测试 1202 → **1211**。

#### S5 第 4 批：采购单列表与状态统计（5 例）+ **覆盖率口径纠错**

### 先纠一个影响判断的错误
前三批我一直用一个自写的脚本读 `jacoco.xml` 排缺口，**读错了**：
`<class>` 里先有各 `<method>` 的计数器、最后才是类级计数器，我取了**第一个**（方法级）。

后果：已覆盖的类被显示成 0%。例如第一批测过的 `StoreFlowAssembler` 一直显示「0% / 40 行」，
实际上它已经是 100%。**如果没发现，后面会一直去"补"已经覆盖的代码。**

修正后的真实数据（330 个类，未覆盖 28056 行）：

| 类 | 真实覆盖 | 缺口 |
|---|---|---|
| `StoreFlowAssembler` | **100%** | 0 |
| `ProcurementInboundServiceImpl` | **87%** | 13 |
| `ProcurementOrderServiceImpl` | **60%**（本批后更高） | 55 |
| `GoodsImportServiceImpl` | 45% | 88 |
| `WechatMPMessageServiceImpl` | 29% | 84 |

### 真正的缺口长什么样
正确排序后，最大的几块是**另一种性质**：

| 类 | 缺口 | 性质 |
|---|---|---|
| `PromotionConvertMapperImpl` | 824 | MapStruct **生成代码**（机械字段拷贝） |
| `SalesReportServiceImpl` | 472 | 报表：条件构造后**委派 mapper 自定义 SQL** |
| `OrderConvertMapperImpl` / `GoodsConvertMapperImpl` / `MemberConvertMapperImpl` / `StoreConvertMapperImpl` | 1604 | 同上，生成代码 |
| `GiftCardCashTradeSupport` | 396 | 静态工具类，20+ 依赖 |
| `AppointmentCheckoutSupport` | 229 | 20 个依赖 |

**结论**：覆盖率从 26% 再往上，单位成本会陡增——剩下的要么是生成代码，
要么是「委派给 mapper SQL」的报表，要么是 20 个依赖的巨型协作类。
继续硬补会掉进「测 mock」的陷阱。

### 本批实际补的：`ProcurementOrderServiceImpl` 列表与统计
`page` / `statusCount` / `buildQueryWrapper` 共 5 例：

- 按商品名筛选是「先查明细拿订单 ID，再按 ID 查单」——这条子查询在 S4 **故意留在业务层**
  （属 query-support），比别处更需要测试保护；
- **商品名一个都匹配不上时必须拼一个必然为空的条件**（`id = 0`）。漏掉这个分支，
  「按商品名筛选」会退化成「不筛选」——运营以为筛过了，实际看到的是全部采购单；
- 列表按当前店铺隔离；
- **状态统计不带状态条件**（与报损单 `countGroupByStatus` 同一个坑）；
- 行结果转「状态 → 数量」，空值行跳过。

**变异**：商品名无匹配时不拼空条件 → **红**。

覆盖率 **25.95% → 26.02%**；framework 测试 1211 → **1216**。

#### S5 第 5 批：修复「领取记录按范围筛选」永不命中（真实缺陷，4 例）

### 缺陷
`MemberCouponServiceImpl.getMemberCouponsPage`：

```java
// 修前
queryWrapper.eq(Strings.isNotEmpty(param.getScopeType()), "mc.scope_type", param.getPromotionStatus());
//                            ↑ 判的是 scopeType                    ↑ 取的是 promotionStatus
```

### 三种传法都不报错，只有运营发现「筛出来是空列表」

| 前端传什么 | 实际行为 |
|---|---|
| 只传 `scopeType`（正常用法） | 值表达式为 null → 拼出 `mc.scope_type = null` → **永远查不到** |
| 只传 `promotionStatus` | 条件不成立 → 筛选**静默失效** |
| 两个都传 | 用活动状态值去比范围类型列 → 同样查不到 |

### 为什么判定是「错位」而不是「有意」
1. SQL 是 `SELECT mc.*, c.coupon_name FROM breeze_member_coupon mc LEFT JOIN breeze_coupon c`，
   `mc.scope_type` 是**真实列**，`promotion_status` 在另一张表 `c` 上；
2. 方法里其余 8 个条件**全部字段↔列一一对应**（`mc.member_id`/`c.store_id`/`mc.get_type`…），
   只有这一行对不上；
3. 同一个类的 `MemberCouponSearchParams.queryWrapper()` 对 `scopeType` 的正确写法是
   `PromotionsScopeTypeEnum.valueOf(scopeType).name()`，本次修复与之对齐。

### 修复
```java
// 修后：与全仓枚举写法一致
if (Strings.isNotEmpty(param.getScopeType())) {
    queryWrapper.eq("mc.scope_type", PromotionsScopeTypeEnum.valueOf(param.getScopeType()).name());
}
```

### 验证（4 例，回退验证两发两中）
只传范围类型时参数含枚举名且不含 null、不传时不拼条件、活动状态不串到范围类型列、
两者同传各取各值。

**回退验证**：把修复退回原写法 → `scopeTypeFilterUsesScopeTypeValue` 与
`bothFiltersUseTheirOwnValues` **红**。

覆盖率 26.02% → **26.05%**；framework 测试 1216 → **1220**。

#### S4 第 66 批：售后域（3 个 Repository，13 处 + 7 例测试）

S4 唯一漏掉的整块补上了：`AfterSaleRepository` / `AfterSaleReasonRepository` / `AfterSaleLogRepository`。

转换：`AfterSaleServiceImpl` 3、`AfterSaleValidationSupport` 2、`AfterSaleReasonServiceImpl` 3、
`AfterSaleLogServiceImpl` 1 = 9 处，另**删掉两个收口后变成死代码的私有方法**
（`buildActiveAfterSaleQuery` / `sumRefundedAmount`，PMD 直接把它们标成 unused）。

**`order/aftersale`：17 → 4**（余下全是 `AfterSaleSearchParams` 工厂 + `AfterSaleQuerySupport`）。

### 售后金额的两个口径错了都是资金问题

| 语义 | 错了的后果 |
|---|---|
| `lockBySn` 的 `FOR UPDATE` | 审核会真的发起退款，无锁时两个并发请求各自读到 APPLY，**双双退款** |
| 累计金额只算「有效状态」 | 把已取消/已拒绝也算进已占用额度，买家一次取消再申请就被判超退，**申请被打回** |

有效状态是 6 个：`APPLY` / `PASS` / `BUYER_RETURN` / `SELLER_CONFIRM` / `WAIT_REFUND` / `COMPLETE`。
少列一个，处于该状态的售后就不占额度，买家可以重复申请。

### 一处签名变更带来的连锁
`lockBySn` 原来返回 `LambdaQueryWrapper`，调用方写 `getOne(lockBySn(sn))`（5 处）。
改成返回实体后，5 处调用点全部要改成 `lockBySn(sn)`——这类"签名+调用方"的成对改动
是一次做对还是漏一处，只能靠编译暴露。

### 测试（7 例，两发两中）
`lockBySn` 带 `FOR UPDATE`、`findBySn` 不带、累计只算 6 个有效状态、排除自身、
不传排除时不加 `<>`、实际退款价优先且非正数跳过、空结果返回 0。

**变异**：① 去掉有效状态过滤 → **红**；② 去掉 `FOR UPDATE` → **红**。

> 注意：既有测试（`AfterSaleServiceImplRefundValidationTest`）对这两个变异**都是绿的**——
> 因为它们把 `selectList` 桩成固定列表，从不检查条件。这又一次说明：
> **服务层测试挡不住条件写错，必须有 Repository 层断言。**

### 变异还原第三次踩坑
恢复 `FOR UPDATE` 时用字符串替换，先匹配到了 `findBySn`——把「不该加锁的」加上了、
「该加锁的」去掉了。`AfterSaleRepositoryTest` 立刻两红。已按方法名精确定位修正。

覆盖率 26.05% → **26.06%**；framework 测试 1220 → **1227**；PMD 107 → **105**（删死代码后比基线更低）。

#### S5 第 6 批：分销招募门禁（12 例测试）

### `DistributionRecruitServiceImpl`（330 行，30%）
招募申请是「用户能主动把自己变成分销员」的唯一入口，六道门禁：

| 门禁 | 错了的后果 |
|---|---|
| 分销总开关 | 分销已停运却还在发资格 |
| 已清退不可再申请 | **清退失去意义**；必须独立错误码，不能被「已申请」掩盖 |
| 已有身份/待审申请 | 刷单式堆积 |
| 线上入口关闭需有效邀请 | 绕过关闭状态自助加入 |
| 有协议必须勾选 | 没有同意记录就建立推广关系 |
| 有条件必须达标 | 门槛形同虚设 |

12 例覆盖：分销关闭、方案未配置、已清退（且断言**不等于** `DISTRIBUTION_IS_APPLY`）、
已有身份、待审申请、入口关闭无邀请、入口关闭邀请无效、未勾协议、条件未达标、
正常提交（来源/绑定推广员/协议时间/清 token）、人工模式回填待审分销员、
自动通过模式先插入后审核（`InOrder` 断言顺序）。

**变异**：① 已清退复用「已申请」错误码 → **红**；② 入口关闭时放行无邀请 → **红**。

### 测试方法上的两点
1. `getConditionProgress` / `getPendingApplicationByMemberId` 是同类公有方法 → 用 `spy` 打桩，
   省掉 6 个下游 mock；
2. `auditApplication` 是 **void** 方法，桩要用 `doNothing()` 而不是 `doReturn(null)`
   （后者会报「stubbing final methods」这种误导性错误）；
3. `BaseMapper.insert` 有 `(T)` 与 `(Collection<T>)` 两个重载，`any()` 会歧义，
   必须 `any(实体.class)`。

覆盖率 26.06% → **26.09%**；framework 测试 1227 → **1239**。

#### S4 前置：订单状态迁移清单（2026-12-08）

在把「状态条件更新」收进 Repository 之前先做了一次全量盘点，输出 `docs/order-status-transitions.md`：
9 个 `OrderStatusEnum` 状态、15 条迁移、4 类附带写入，逐条标注**守卫条件 / 是否 CAS / 副作用 / 代码位置**，
并给出建议的 Repository CAS 接口（`markPaid` / `confirmAfterPaid` / `complete` / `cancel` /
`markDelivered` / `markPartsDelivered`，入参统一带 `allowedFrom`）。

盘点中查出 5 个风险，最严重的两条：

- ~~R1/R2~~（已修，且严重程度已修正）：`OrderDeliverySupport` 的 `updateById(order)` 整实体覆盖已改为字段级 `set(...)`；
  复核后确认原本有 `@Transactional` + `SELECT ... FOR UPDATE` 兜底，属脆弱写法而非在跑的竞态。

第 1 批已落地：R1/R2 改为字段级更新、R4 的两个无调用方 `updateStatus` 已删。
剩余 R3（`complete` 守卫过宽）与 R5（`cancel` 无状态白名单）需按清单第 3–4 批处理，且要有发货/取消的集成测试兜底。

### S4 数据访问与测试体系（3 周，可与 S2/S3 并行）

- **Repository 收口**：610 处 Wrapper → `XxxRepository`（MyBatis-Plus 封装）；业务层禁 Wrapper，
  复杂查询进 `*QuerySupport`。
- **Testcontainers**（MySQL 9.x + Redis）跑核心域集成测试：下单→支付→库存→取消→退款→结算、
  券核销、余额支付回滚、评价唯一键。
- 把这轮修的 22 个 bug 场景固化为集成回归（CAS/幂等/锁）。
- 覆盖率门槛：核心域 line ≥ 60%，新增代码 ≥ 80%；关键路径 HTTP 级 E2E 5 条。

**验收**：新增 ≥20 个集成测试；CI 跑通 Testcontainers（约 +4 min）；覆盖率门槛生效。


#### S4 第 6 批：order 域「按单号查」收口（5 处）+ 测试装配先行

按上一批的教训，本批**先改测试装配、再改生产代码**：

- `OrderServiceImpl` 7 个测试、`StoreFlowServiceImpl` 3 处、`OrderStatusConfirmCasTest` 1 处、
  `OrderServiceImplPayOrderTest` 内嵌的 `OrderStatusSupport` 1 处 —— 共 12 处构造点补参数/注入；
- 再改生产：`StoreFlowServiceImpl`(2)、`OrderLifecycleSupport`(2)、`OrderStatusSupport`(1) 的
  `selectOne(eq(sn))` 全部换成 `orderRepository.findBySn(...).orElse(null)`。

order 域 `Order` 目标的 Wrapper：38 → 33。剩下的基本都是**状态流转的条件更新**
（`LambdaUpdateWrapper` 里带 `eq(旧状态)` + `set(新状态)`，是状态机语义），不适合机械搬进 Repository，
需要设计成 `updateStatusIfCurrent(sn, expected, target)` 这类带语义的方法，留待专门一批。

`StoreFlowServiceImpl` 暂不进规则 12：它自己还有 6 处 `StoreFlow` 的 Wrapper。

#### S4 第 5 批：开 order 域的第一个 Repository（并收掉 appointment 的跨域 Order 查询）

新增 `cn.breeze.modules.order.order.repository.OrderRepository`，先只收「按单号查」这一组：
`findBySn`、`findBySnAndStore`、`findBySnAndMember`、`listBySns`。

appointment 里 6 处指向 `Order` 的跨域查询改为走它（AfterSale 1、SlotStock 1、Verification 4），
appointment 业务层 Wrapper：**2 处**（`OrderItem` 更新、`GoodsSku` 查询，都等各自域建 Repository）。

### 一次主动回退，值得记

第一版顺手把 order 域自己的 9 个 Service/Support 也改成了注入 `OrderRepository`（共 15 处查询），
编译通过，但 `mvn -pl framework test` 直接炸出 **16 处测试构造点**——这些类多是 Lombok
`@RequiredArgsConstructor`，加一个字段就改一个构造器签名，测试全部要跟着补参数。

判断：把「order 域自身收口」和「解开 appointment 跨域」混在一批，风险与收益不匹配。
已把 order 域的 9 个文件回退，只保留 `OrderRepository` 与 appointment 的 6 处调用；
测试只改了 `AppointmentVerificationCasTest` 一处（补 `orderRepository` 注入）。

order 域自身的 38 处 `Order` 查询留到下一批，届时**先批量更新测试装配**再动生产代码。

#### S4 第 4 批：appointment 同域收口清零（18 处）+ 修掉规则静默失效

本批把 appointment 里**指向本域实体**的 Wrapper 全部收进 Repository：

- `AppointmentGoodsConfigRepository`（新）：商品预约扩展、时段模板（按商品/按 SKU 启用）、时段库存（按日查询、存在性判断）；
- `AppointmentOrderExtRepository` 扩：按店铺+日期区间、按店铺+单日、全量未删除、按订单号（含/不含删除标记）、存在性；
- `AppointmentWorkOrderRepository` 扩：按状态集合、按订单号批量、按订单号改状态、存在性；
- `AppointmentVerificationCodeRepository` 扩：订单维度两个计数；
- `AppointmentConfigRepository` 扩：已在上一批，本批被 Checkout/AfterSale 复用。

appointment 业务层同域 Wrapper：**18 → 0**。只剩 8 处跨域（`Order` 6 处、`OrderItem` 1 处、`GoodsSku` 1 处），
这些要等 order / goods 域的 Repository 建好再收，不适合让 appointment 直接查别人的表。

### 顺带修掉一个「看起来在拦、其实没拦」的规则

上一批我把类名塞进了 `resideInAnyPackage(...)`：

```java
noClasses().that().resideInAnyPackage(
        "cn.breeze.modules.file.serviceimpl",
        "cn.breeze.modules.appointment.support.AppointmentVerificationSupport")  // ← 匹配不到
```

`resideInAnyPackage` 只匹配**包名**，传类名永远匹配不到，规则对 appointment 是静默失效的
（当时 `VerificationSupport` 还有 5 处 `Order` Wrapper，arch 测试却是绿的）。

现在改成全限定类名谓词 `wrapperFreeScope()`（`packageName` 或 `WRAPPER_FREE_CLASSES.contains(fullName)`），
并做了**负向验证**：临时把还有 2 处 Wrapper 的 `AppointmentAfterSaleSupport` 加进集合，
arch 测试如期变红（`Tests run: 12, Failures: 1`），确认规则真的会咬人，再撤回。

当前受规则保护：file 域整个 `serviceimpl` 包 + appointment 的工单/技师/配置/结算四个 Support。

#### S4 第 3 批：appointment 域（配置 / 核销码 / 订单扩展，16 处）

新增 3 个 Repository：`AppointmentConfigRepository`（店铺服务模式配置 + 系统表单）、
`AppointmentVerificationCodeRepository`（核销码：避重查询、条件核销、批量作废、订单维度列表）、
`AppointmentOrderExtRepository`（订单号 → 预约扩展）。

核销的**条件更新**（只有 UNUSED 才能改成 USED）搬进了 `markUsed`，返回值直接用于判断
「这次是不是我抢到的」——CAS 语义留在数据访问层，业务层只看返回行数。

appointment 业务层 Wrapper 从 59 降到 **37**（另有 7 处收在新建的 Repository 里，属正常）：
`AfterSaleSupport`(9)、`CheckoutSupport`(8)、`SlotStockSupport`(8)、`GoodsMetadataSupport`(5)、
`VerificationSupport`(5，全是指向 `Order` 的跨域查询)、`ServiceImpl`(2)。

`AppointmentVerificationCasTest` 同步更新构造与注入（Support 增加 3 个 Repository 依赖）。

#### S4 第 2 批：appointment 域（工单 / 技师，6 处）

新增 `cn.breeze.modules.appointment.repository`：

- `AppointmentWorkOrderRepository`：`page(params, managerScope)`（店铺/状态/单号/服务方式/会员/预约日期区间）、
  `listActiveByStore`、`findActiveByOrderSn`；
- `AppointmentStaffRepository`：`pageByStore`、`findByClerk`、`listEnabled`。

`AppointmentWorkOrderSupport` 保留 VO 装配与店铺名填充，只把查询条件搬进 Repository；
`AppointmentStaffSupport` 三个查询直接改成 Repository 调用。

ArchUnit 规则 12 的匹配范围从 file 域扩到这两个 Support 类。
`AppointmentRepositoryTest`（6 例）：店铺视角带 `store_id`、管理端不带、`OPEN` 展开成未完结集合、
预约日期区间生成 `>=`/`<=`、技师按店员查不到返回空、查到返回第一条。

appointment 域剩余 53 处（`VerificationSupport` 16、`AfterSaleSupport` 9、`CheckoutSupport` 8、
`SlotStockSupport` 8、`ConfigSupport` 5、`GoodsMetadataSupport` 5、`ServiceImpl` 2），其中一部分目标是
跨域实体（`Order`/`OrderItem`/`GoodsSku`），要等 order/goods 域的 Repository 建起来再收。

#### S4 试点：file 域 Repository 收口（2026-12-08）

### 为什么选 file 域
- 它只有 **7 处 Wrapper**（`FileServiceImpl` 6 处、`FileDirectoryServiceImpl` 1 处），改动面小；
- 但**覆盖了三种典型形态**：按主键批量查、按归属方做越权范围过滤、多条件动态分页 + 分类/时间筛选；
- 业务风险低（文件管理，不涉及钱和库存），适合先立规矩。

### 做法
新增 `cn.breeze.modules.file.repository`：

| 类 | 职责 |
|---|---|
| `FileRepository` | 按主键/目录查、越权范围查（`listOwnedByIds`）、平台分页（`pageForManager`）、归属方分页（`pageForOwner`）、按主键/目录/越权范围删 |
| `FileDirectoryRepository` | 按归属方 + 目录类型查 |

约定（写在新类的 javadoc 里，后续按此铺开）：

1. 方法名描述意图，**不暴露 Wrapper 参数**；
2. 动态多条件在 Repository 内部组装，复杂到一定程度再抽 `*QuerySupport`；
3. 读返回实体/分页，写返回 void 或影响行数，不返回 Mapper 或 Wrapper。

### 防回潮
`ArchitectureTest` 增加**规则 12**（硬规则，当前 0 违规，不冻结）：

```java
noClasses().that().resideInAPackage("cn.breeze.modules.file.serviceimpl")
    .should().dependOnClassesThat().resideInAnyPackage(
        "com.baomidou.mybatisplus.core.conditions..",
        "com.baomidou.mybatisplus.core.toolkit..")
```

后续每收口一个域，就把那个域的包名加进匹配范围——规则是「按域收紧」，不是一次性全量。

### 顺带修掉的一个隐患
`FileServiceImpl.batchDelete(ids, authUser)` 原来先 `list(queryWrapper)` 再 `remove(queryWrapper)`，
两处用**同一个** Wrapper 对象。收口时把「查」和「删」拆成两个 Repository 方法，
条件由同一段代码生成（`listOwnedByIds` / `deleteOwnedByIds`），避免再出现「查的条件和删的条件不同步」。

### 测试
`FileRepositoryTest`（4 例）：越权范围在传 ownerId 时生效、MANAGER 不限制 owner、空 id 不查库、
归属方分页固定带 `user_enums` 与分类筛选。

### 下一步（同一套路，按域推进）
按 Wrapper 数量排：`member`(134) → `promotion`(86) → `distribution`(84) → `goods`(82) →
`statistics`(80) → `order`(61) → `appointment`(55)。
每域一批：先收 `*ServiceImpl` 里的 CRUD 查询，再收 `*Support` 里的复杂查询，最后把该域加进规则 12。


### S5 前端现代化与契约联动（4 周）

- **由 `openapi.json` 生成 typed SDK**（推荐 `orval` 或 `@hey-api/openapi-ts`），
  65 个手写 API → ≤10（只留适配层）。
- 抽公共业务层：`packages/domain`（订单/商品/店铺模型与规则）、`packages/ui`（表格/表单/搜索骨架），
  manager 与 seller 复用。
- 统一请求/错误处理：错误码 → 提示映射、401/403 统一跳转（扩展 `packages/shared/http.ts`）。
- uniapp 补齐 typecheck 覆盖，共享 `sanitize/validators/money`。
- E2E：Playwright 覆盖 5 条主流程（登录、商品、下单支付、退款、结算单）。

**验收**：手写 API ≤10；manager/seller 重复组件下降 ≥50%；E2E 入 CI（夜间）。

### S6 可观测与运维（2 周）

- Micrometer + Prometheus：支付回调、库存扣减、定时任务、缓存命中率。
- 结构化日志 + traceId（MDC 贯穿 HTTP/MQ/定时任务）。
- 慢 SQL 日志与慢查询清单（Druid 已接，补阈值与上报）。
- `pnpm regression` 扩展为「预发冒烟 + 定时任务观察」。

**验收**：Grafana 面板 3 块、告警 5 条、慢 SQL TopN 可查。

---

## 五、度量（现状 → 目标）

| 指标 | 现状 | 目标 | 阶段 |
|---|---|---|---|
| `@Autowired` 字段注入 | 1521 | 0 | S1 |
| Controller 返回实体 | 211 | 0 | S2 |
| `catch (Exception)` | 379 | 仅边界白名单 | S1 |
| 裸 Wrapper | 610 | ≤50（仅 Repository 内） | S4 |
| `BeanUtils.copyProperties` | 128 | 0 | S1 |
| hutool import | **0**（2027-01-01 已清零，ArchUnit 硬规则） | 0 | S1 |
| 手写前端 API 文件 | 65 | ≤10 | S5 |
| Testcontainers 集成测试 | 0 | ≥20 场景 | S4 |
| 静态分析门禁 | 0 项 | 格式+SpotBugs+PMD+ArchUnit+JaCoCo | S0 |
| 核心域行覆盖率 | 未统计 | ≥60% | S4 |
| 最大单文件 | 726 行 | ≤400 行（新增/改动） | S0–S3 |
| 域间违规依赖 | 未约束 | 0 | S3 |

---

## 六、风险与保障

| 风险 | 保障 |
|---|---|
| 重构引入回归 | 按域切片 + 每 PR 跑 1030 测试 + `pnpm regression`；S4 后加 Testcontainers |
| 门禁一次全红无法推进 | 基线 allowlist 递减（前端已有先例），只拦增量 |
| JDK 25 工具链兼容 | SpotBugs/PMD 先验证；Error Prone 仅试点；不行就 ArchUnit + 自定义脚本 |
| 时间被业务打断 | 两档交付：**最小闭环 4 周**（S0+S1+部分 S2）/ **完整 14–18 周** |
| 「现代化」变成换框架 | 明确不做清单；所有改造必须能被 ArchUnit/测试验证 |

---

## 七、待拍板的三件事

1. **模块化深度**：A) 只加 ArchUnit 约束（+2 周，风险最低）；B) 再试点拆 2 个 Maven 模块（+3 周，推荐）；
   C) 全量拆 27 域（+8 周，不推荐）。
2. **前端 SDK 生成**：`orval`（自带 vue-query hooks）vs `@hey-api/openapi-ts`（纯 client，更轻）。
   推荐前者与现有请求层结合。
3. **节奏**：质量专项（业务停 2 周做 S0+S1）vs 与业务并行按域推进（推荐：先 1 周 S0，再并行）。

---

## 八、第一批可直接开工的 PR

| # | PR | 阶段 | 预估 |
|---|---|---|---|
| 1 | `build: 接入 spotless + CI 格式校验` | S0 | 1 天 |
| 2 | `build: 接入 SpotBugs/PMD/JaCoCo 报告 + 基线 allowlist` | S0 | 2 天 |
| 3 | `test: 引入 ArchUnit 五条规则（含基线白名单）` | S0 | 2 天 |
| 4 | `refactor(goods): 字段注入改构造器注入`（示范 PR） | S1 | 1 天 |
| 5 | `refactor(payment): catch(Exception) 归类 + 余额支付回滚补强` | S1 | 1 天 |
| 6 | `refactor(shared): 新增 Strings/Collections 工具，替换 goods 域 hutool` | S1 | 2 天 |
| 7 | `feat(api): springdoc 导出 openapi.json + CI diff` | S2 | 2 天 |
| 8 | `refactor(goods): Controller 返回 DTO（公开商品/店铺接口）` | S2 | 3 天 |
