# ServiceImpl 收口手册

> 目标：把「业务层继承 MyBatis-Plus `ServiceImpl`」逐步换成「业务层只依赖 Repository」。
> 全仓起点 163 个类，当前 **158**（2026-12-12）。本文记录**可复用的迁移模式**、**踩过的坑**、**后续批次顺序**。
> 清单与优先级见 [`BACKEND-OPTIMIZATION.md`](BACKEND-OPTIMIZATION.md) §6。

---

## 一、为什么要收口

`extends ServiceImpl<Mapper, Entity>` 会把一整套通用 CRUD（`list` / `getById` / `save` /
`updateById` / `removeById` / `removeByIds` / `page` / `getOne` / `saveBatch` / `baseMapper`）
直接暴露给业务层与调用方。后果不是「代码丑」，而是**约束消失**：

| 现象 | 例子 |
|---|---|
| 绕过店铺/会员隔离 | 任何调用方都能 `service.updateById(entity)`，不需要先确认归属 |
| 业务层直接拿 `baseMapper` 写 SQL | 数据访问逻辑散落在 `serviceimpl` 里，仓储层形同虚设 |
| 空实现类 | 12 行的 `XxxServiceImpl` 只是给调用方提供 `IService`，没有任何业务语义 |

Repository 的作用是把「数据访问」表达成**意图明确的方法**（`findById` / `listAll` /
`pageOrders` / `assertOwned`），业务层只能通过这些方法取数。

---

## 二、迁移模式（五步）

以 `MemberNoticeLogService` 为样板（注入点 1 处、方法面最窄）：

### 1. 先数注入点，先易后难

```bash
git grep -n "private final XxxService " -- backend
```

注入点越少，改动面越小。**不要从 `OrderServiceImpl` 这类核心类开始。**

### 2. 列出「调用方实际用到的方法」，而不是接口声明的全部方法

```bash
# 找到注入变量名后，统计被调用的方法
grep -o "\${varName}\.[a-zA-Z]*(" -r <caller files> | sort -u
```

这一步决定了 Repository 需要哪些方法。**接口里多余的方法不要带过去**。

### 3. 接口脱离 `IService`

```java
// 改前
public interface MemberNoticeLogService extends IService<MemberNoticeLog> {}

// 改后：只声明业务真正需要的
public interface MemberNoticeLogService {
    MemberNoticeLog getById(String id);
    List<MemberNoticeLog> list();
    IPage<MemberNoticeLog> page(IPage<MemberNoticeLog> page);
    boolean saveOrUpdate(MemberNoticeLog memberNoticeLog);
    boolean removeByIds(Collection<String> ids);
}
```

### 4. 新建 / 扩展 Repository，方法名用意图命名

```java
@Repository
@RequiredArgsConstructor
public class MemberNoticeLogRepository {

    private final MemberNoticeLogMapper memberNoticeLogMapper;

    public Optional<MemberNoticeLog> findById(String id) {
        return Optional.ofNullable(memberNoticeLogMapper.selectById(id));
    }

    public List<MemberNoticeLog> listAll() {
        return memberNoticeLogMapper.selectList(null);
    }

    public IPage<MemberNoticeLog> page(IPage<MemberNoticeLog> page) {
        return memberNoticeLogMapper.selectPage(page, null);
    }

    public boolean saveOrUpdate(MemberNoticeLog entity) {
        if (entity.getId() == null) {
            return memberNoticeLogMapper.insert(entity) > 0;
        }
        return memberNoticeLogMapper.updateById(entity) > 0;
    }

    public int deleteByIds(Collection<String> ids) {
        if (ids == null || ids.isEmpty()) {
            return 0;
        }
        return memberNoticeLogMapper.deleteByIds(ids);
    }
}
```

约定：
- **返回 `Optional`**，让「可能不存在」在类型上可见；
- **空集合提前 return**，不要把 `IN ()` 发给数据库；
- 时间区间/删除标记等**安全条件写在 Repository 内**（例如概览统计里的 `delete_flag = false`），
  不给业务层拼的机会；
- 一个模块一个 Repository（如 `WxChannelRepository` 覆盖类目/订单/退款），
  不要一个实体一个空壳。

### 5. 实现改委托

```java
@Service
@RequiredArgsConstructor
public class MemberNoticeLogServiceImpl implements MemberNoticeLogService {

    private final MemberNoticeLogRepository memberNoticeLogRepository;

    @Override
    public MemberNoticeLog getById(String id) {
        return memberNoticeLogRepository.findById(id).orElse(null);
    }
    // 其余同样是「转调 + 语义化」
}
```

**调用方零改动**：接口方法名与签名保持不变，控制器、任务、其他服务都不用动。

---

## 三、踩过的坑（每条都真实发生过）

### 1. `log` 是继承来的

`ServiceImpl` 自带 protected `logger`。去掉继承后 `log.error(...)` 直接编译失败。
→ 显式加 `@Slf4j`（`CustomWordsServiceImpl` 就是这样修的）。

### 2. `saveBatch` / `getOne` / `list(Wrapper)` 也是 `IService` 提供的

迁移时必须逐个确认调用方用了哪些 `IService` 方法。
例：`HotWordsHistoryService` 被每日任务调用 `saveBatch`，接口里必须显式声明，Repository 里实现。

### 3. `page(...)` 的两种签名

`ServiceImpl.page(IPage, Wrapper)` 与业务方法 `page(SearchParams)` 同名。
迁移后 `this.page(...)` 不复存在，要改成 `repository.pageXxx(PageUtil.initPage(params), wrapper)`。
**排序条件（`orderByDesc("create_time")`）必须原样保留**，否则分页顺序会静默改变。

### 4. `baseMapper` 直接调用

`CustomWordsServiceImpl` 用了 `baseMapper.insertIgnoreBatchAllColumn`，
`HotWordsHistoryServiceImpl` 用了 `baseMapper.statistics`。
→ 两者都收进各自 Repository，业务层不再出现 `baseMapper`。

### 5. 空集合与 null

`deleteByIds` 这类方法要判空返回 0；`findById` 用 `Optional`。
迁移时顺手把「`list()` 返回 null 也当空处理」这类防御保留下来。

---

## 四、每批的验证动作

> **顺序要求**：先跑 `ci:precheck` 并读退出码，**全绿之后才写提交信息**。
> 本仓已三次出现「提交信息写 exit=0、实际 exit=1」——原因都是先写好信息再跑检查，
> 于是红的结果没有影响决策。迁移批次常改控制器（把 Wrapper 换成意图方法），
> 控制器在契约指纹范围内，**几乎每批都会触发 OpenAPI 快照过期**。

```bash
# 1. 编译（含 manager-api，控制器在那边）
cd backend && ./mvnw -B -q -pl manager-api -am test-compile -DskipTests

# 2. 全量质量门禁
./mvnw -B -Pquality test
cd .. && node scripts/check-java-quality.mjs

# 3. ServiceImpl 预算（迁移后下调基线）
node scripts/check-serviceimpl-budget.mjs --update
node scripts/check-serviceimpl-budget.mjs

# 4. 全量 precheck
corepack pnpm ci:precheck
```

**`--update` 是必须的**：基线不收窄，等于白迁移——以后新增继承也不会被发现。

---

## 五、闸门：只降不升

`scripts/check-serviceimpl-budget.mjs`（`pnpm java:serviceimpl:check`）已进 `ci:precheck`：
统计全仓 `extends ServiceImpl<` 数量，与 `scripts/serviceimpl-baseline.json` 比较，
**增加即失败**并列出违规文件与修法。

自检记录：临时给一个已迁移的类加回 `extends ServiceImpl<...>` → 闸门报「基线 N，当前 N+1」并失败。

---

## 六、已完成（截至 2026-12-12）

| 批次 | 类 | 注入点 | 关键点 |
|---|---|---|---|
| 1 | `MemberNoticeLogServiceImpl` | 1 | 样板：接口脱 IService + Repository 委托 |
| 2 | `WxChannelOrderServiceImpl`、`WxChannelRefundServiceImpl` | 各 2 | 复用同一 `WxChannelRepository`，补 `pageOrders`/`findOrderById` 等 |
| 3 | `HotWordsHistoryServiceImpl`、`CustomWordsServiceImpl` | 2 / 1 | `saveBatch` 显式声明；`@Slf4j` 补 logger；`baseMapper` 收进 Repository |

**第四批：file 目录/文件**（`FileDirectoryServiceImpl`、`FileServiceImpl`）

这一批验证了「包装 `IService` 通用方法」的走法：接口显式声明 `save` / `getById` / `updateById` /
`removeById`，Repository 对应补 `insert` / `findById` / `updateById` / `deleteById`。

- `FileServiceImpl` 有 **7 处注入点**（上传端与管理端控制器），迁移后**控制器仍然零改动**——
  说明「接口保留方法名与签名」的策略对高频依赖同样成立。
- 顺带修掉一个真实 NPE：`initChild` 里 `item.getParentId().equals(...)`，
  **根目录的 `parentId` 为 null**，只要列表里出现根目录就会炸；改为
  `Objects.equals(item.getParentId(), fileDirectoryDTO.getId())`，语义不变。

基数：163 → **156**。

---

## 七、后续批次（按注入点数量，先易后难）

| 模块 | 剩余类数 | 难度 | 备注 |
|---|---|---|---|
| `file` | 0 | ✅ 已完成 | 第四批已迁移，7 处注入点的控制器零改动 |
| `system` | 7 | 中 | 多为字典表，方法面窄 |
| `permission` | 7 | 中 | 角色/菜单/部门，注意缓存与树结构 |
| `procurement` | 9 | 中 | 入库单/明细，有事务边界 |
| `message` | 5 | 中 | 站内信/短链 |
| `member` | 25 | 高 | 核心域，注入点密集 |
| `goods` / `order` / `promotion` / `statistics` | 20 / 13 / 9 / 14 | 高 | 涉及金额与状态机，需配测试 |

**规则**：每批 3~5 个类，每批都跑全量门禁 + `--update`；**涉及金额/状态的类必须补测试再迁**。

---

## 八、不做的事

- 不做「一次性大迁移」：163 个类一次改完无法 review，也无法定位回归；
- 不为了减少继承而把 `IService` 换成一个自造的 `BaseService`——那只是把问题改名；
- 不给 Repository 加「万能 `list(Wrapper)`」：那就等于把 `IService` 搬了个家。
