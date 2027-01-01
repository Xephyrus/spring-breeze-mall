package cn.breeze.architecture;

import static com.tngtech.archunit.core.domain.JavaClass.Predicates.belongToAnyOf;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.methods;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noFields;

import com.tngtech.archunit.base.DescribedPredicate;
import com.tngtech.archunit.core.domain.JavaClass;
import com.tngtech.archunit.core.domain.JavaMethod;
import com.tngtech.archunit.core.domain.JavaType;
import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchCondition;
import com.tngtech.archunit.lang.ArchRule;
import com.tngtech.archunit.lang.ConditionEvents;
import com.tngtech.archunit.lang.SimpleConditionEvent;
import com.tngtech.archunit.library.freeze.FreezingArchRule;
import java.net.HttpURLConnection;
import java.util.Set;
import javax.net.ssl.HttpsURLConnection;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * 架构守门：把「代码质量规划」里的原则变成会失败的测试。
 *
 * <p>全部用 {@link FreezingArchRule} 冻结存量违规：第一次运行会把现有违规写进
 * {@code src/test/resources/archunit_store} 并放行；之后只拦**新增**违规。
 * 修完存量后重新冻结（{@code -Darchunit.freeze.refreeze=true}）即可收窄基线。
 *
 * <p>规则与规划文档 {@code docs/QUALITY-PLAN.md} 的 S0/S1/S2 对应：
 * <ol>
 *   <li>字段注入 → 构造器注入（S1，1521 处存量）</li>
 *   <li>Controller 不得把持久化实体带出接口层（硬规则，S2 已清零）</li>
 *   <li>禁止新增 Hutool 依赖（S1，499 处存量）</li>
 *   <li>ServiceImpl 不得反向依赖 Controller（本就干净，防回潮）</li>
 * </ol>
 *
 * @author Bulishi
 */
@AnalyzeClasses(packages = "cn.breeze", importOptions = ImportOption.DoNotIncludeTests.class)
class ArchitectureTest {

    /** 规则 1：不允许字段注入（Spring 的 @Autowired 直接标在字段上） */
    @ArchTest
    static final ArchRule noFieldInjection = FreezingArchRule.freeze(noFields()
            .that()
            .areDeclaredInClassesThat()
            .resideInAPackage("cn.breeze..")
            .should()
            .beAnnotatedWith(Autowired.class)
            .because("字段注入不可变性与可测性都差，且会掩盖循环依赖；统一构造器注入"));

    /** 规则 2：Controller 出参不得是持久化实体（含泛型实参，如 ResultMessage<Store>）——硬规则，0 违规 */
    @ArchTest
    static final ArchRule controllersMustNotReturnPersistenceEntities = methods()
            .that()
            .areDeclaredInClassesThat()
            .resideInAPackage("cn.breeze.controller..")
            .and()
            .arePublic()
            .should(notReturnPersistenceEntities())
            .because("实体直出接口层会把 DB 字段（含敏感字段）和序列化细节暴露给调用方");

    /**
     * 规则 3：禁止依赖 Hutool（已清零）。
     *
     * <p>用 JDK / 自有 {@code Strings}/{@code Digests}/{@code Cryptos}/{@code excel} /
     * {@code QrCodeKit}（ZXing）等；不再保留冻结基线。
     */
    @ArchTest
    static final ArchRule noHutoolDependency = noClasses()
            .that()
            .resideInAPackage("cn.breeze..")
            .should()
            .dependOnClassesThat()
            .resideInAPackage("cn.hutool..")
            .because("Hutool 已清零，禁止重新引入");

    /**
     * 规则 3b：禁止业务直接依赖 commons-lang3（POI 等传递 jar 可保留在 classpath）。
     */
    @ArchTest
    static final ArchRule noCommonsLang3Dependency = noClasses()
            .that()
            .resideInAPackage("cn.breeze..")
            .should()
            .dependOnClassesThat()
            .resideInAPackage("org.apache.commons.lang3..")
            .because("commons-lang3 业务引用已清零，改用 JDK / 自研 Strings 等");

    /**
     * 规则 3c：禁止业务直接依赖 Guava（MinIO 等传递 jar 可保留在 classpath）。
     */
    @ArchTest
    static final ArchRule noGuavaDependency = noClasses()
            .that()
            .resideInAPackage("cn.breeze..")
            .should()
            .dependOnClassesThat()
            .resideInAPackage("com.google.common..")
            .because("Guava 业务引用已清零，改用 JDK List.of 等");

    /**
     * 规则 3d：禁止依赖 xkcoding simple-http（出站 HTTP 统一走 HttpClientUtils）。
     */
    @ArchTest
    static final ArchRule noXkcodingHttpDependency = noClasses()
            .that()
            .resideInAPackage("cn.breeze..")
            .should()
            .dependOnClassesThat()
            .resideInAPackage("com.xkcoding.http..")
            .because("simple-http 已移除，出站 HTTP 只用 HttpClientUtils");

    /**
     * 规则 3e：禁止业务直接依赖 Gson（腾讯云 SDK 等传递 jar 可保留）。
     *
     * <p>JSON 统一走 {@code JsonUtil}（Jackson）。
     */
    @ArchTest
    static final ArchRule noGsonDependency = noClasses()
            .that()
            .resideInAPackage("cn.breeze..")
            .should()
            .dependOnClassesThat()
            .resideInAPackage("com.google.gson..")
            .because("Gson 业务引用已清零，JSON 只用 JsonUtil");

    /**
     * 规则 3f：禁止业务直接依赖 commons-codec（HttpClient/POI 传递 jar 可保留）。
     */
    @ArchTest
    static final ArchRule noCommonsCodecDependency = noClasses()
            .that()
            .resideInAPackage("cn.breeze..")
            .should()
            .dependOnClassesThat()
            .resideInAPackage("org.apache.commons.codec..")
            .because("commons-codec 业务引用已清零，摘要用 Digests");

    /** 规则 3f-1：禁止业务直接依赖 org.json（JSON 统一走 JsonUtil）。 */
    @ArchTest
    static final ArchRule noOrgJsonDependency = noClasses()
            .that()
            .resideInAPackage("cn.breeze..")
            .should()
            .dependOnClassesThat()
            .resideInAPackage("org.json..")
            .because("org.json 业务引用已清零，JSON 只用 JsonUtil");

    /** 规则 3f-2：禁止业务直接依赖 Jodd 工具类（Base64 用 JDK）。 */
    @ArchTest
    static final ArchRule noJoddDependency = noClasses()
            .that()
            .resideInAPackage("cn.breeze..")
            .should()
            .dependOnClassesThat()
            .resideInAPackage("jodd..")
            .because("Jodd 业务引用已清零，Base64/工具用 JDK 或自研实现");

    /**
     * 规则 3g：业务不得直接依赖 Apache HttpClient；出站 HTTP 只允许 {@code HttpClientUtils}。
     */
    @ArchTest
    static final ArchRule onlyHttpClientUtilsMayUseApacheHttp = noClasses()
            .that()
            .resideInAPackage("cn.breeze..")
            .and()
            .doNotHaveFullyQualifiedName("cn.breeze.common.utils.HttpClientUtils")
            .and()
            .doNotHaveFullyQualifiedName("cn.breeze.common.utils.HttpClientUtils$MultipartFileEntity")
            .should()
            .dependOnClassesThat()
            .resideInAPackage("org.apache.http..")
            .because("出站 HTTP 统一走 HttpClientUtils，禁止业务手写 Apache HC");

    /**
     * 规则 3h：禁止业务直接依赖 BouncyCastle（支付/云 SDK 传递 jar 可保留）。
     * 微信 AES/CBC 走 {@code Cryptos.aesCbcDecrypt}（JDK PKCS5Padding）。
     */
    @ArchTest
    static final ArchRule noBouncyCastleDependency = noClasses()
            .that()
            .resideInAPackage("cn.breeze..")
            .should()
            .dependOnClassesThat()
            .resideInAPackage("org.bouncycastle..")
            .because("BouncyCastle 业务引用已清零，AES/CBC 用 Cryptos");

    /**
     * 规则 3i：禁止业务手写 {@link HttpURLConnection}/{@link HttpsURLConnection}。
     */
    @ArchTest
    static final ArchRule noHttpUrlConnection = noClasses()
            .that()
            .resideInAPackage("cn.breeze..")
            .should()
            .dependOnClassesThat(belongToAnyOf(HttpURLConnection.class, HttpsURLConnection.class))
            .because("出站 HTTP 统一走 HttpClientUtils，禁止 HttpURLConnection");

    /**
     * 规则 3j：JDK HttpClient 仅支付 kit 的 {@code AbstractHttpDelegate} 可用（双向 TLS 等）。
     */
    @ArchTest
    static final ArchRule onlyPaymentHttpDelegateMayUseJdkHttpClient = noClasses()
            .that()
            .resideInAPackage("cn.breeze..")
            .and()
            .doNotHaveFullyQualifiedName("cn.breeze.modules.payment.kit.core.http.AbstractHttpDelegate")
            .should()
            .dependOnClassesThat()
            .resideInAPackage("java.net.http..")
            .because("除支付 AbstractHttpDelegate 外，出站 HTTP 走 HttpClientUtils");

    /**
     * 规则 3k：ZXing 仅允许 {@code QrCodeKit} 直接依赖。
     */
    @ArchTest
    static final ArchRule onlyQrCodeKitMayUseZxing = noClasses()
            .that()
            .resideInAPackage("cn.breeze..")
            .and()
            .doNotHaveFullyQualifiedName("cn.breeze.modules.payment.kit.core.kit.QrCodeKit")
            .should()
            .dependOnClassesThat()
            .resideInAPackage("com.google.zxing..")
            .because("二维码统一走 QrCodeKit，禁止业务直接依赖 ZXing");

    /** 规则 4：ServiceImpl 不得反向依赖 Controller（分层方向：api → application → domain） */
    @ArchTest
    static final ArchRule serviceImplMustNotDependOnControllers = FreezingArchRule.freeze(noClasses()
            .that()
            .resideInAPackage("..serviceimpl..")
            .should()
            .dependOnClassesThat()
            .resideInAPackage("cn.breeze.controller..")
            .because("业务层不应知道 HTTP 层，否则无法脱离 Web 容器测试"));

    /**
     * 规则 5：Controller 不得直接依赖 Mapper。
     *
     * <p>这条当前 0 违规（263 个 Controller 全部走 Service），所以**不用冻结**：
     * 直接写成硬规则，防止以后有人为了省事在 Controller 里注入 Mapper 绕过业务层。
     */
    @ArchTest
    static final ArchRule controllersMustNotDependOnMappers = noClasses()
            .that()
            .resideInAPackage("cn.breeze.controller..")
            .should()
            .dependOnClassesThat()
            .resideInAPackage("..mapper..")
            .because("Controller 绕过 Service 直接查库会让事务/校验/权限全部失效");

    /**
     * 持久化实体不得依赖转换层。
     *
     * <p>{@code convert} 包里的 MapStruct mapper 反过来依赖实体，实体再依赖它会形成包环；
     * 装配逻辑应放在 {@code support}/{@code serviceimpl} 层（见 TradeAssembler/OrderAssembler）。
     */
    @ArchTest
    static final ArchRule persistenceEntitiesMustNotDependOnConvert = noClasses()
            .that()
            .resideInAPackage("..entity.dos..")
            .should()
            .dependOnClassesThat()
            .resideInAPackage("..convert..")
            .because("持久化实体应保持纯数据，装配放到 support 层，避免 entity ↔ convert 包环");

    /**
     * 持久化实体不得用 Hutool {@code BeanUtil} 做反射字段拷贝。
     *
     * <p>反射拷贝在字段改名/类型变化时静默失效，实体装配应走显式装配器 + MapStruct。
     * 存量违规用冻结基线记录，只拦新增。
     */
    @ArchTest
    static final ArchRule persistenceEntitiesMustNotUseBeanUtil = noClasses()
            .that()
            .resideInAPackage("..entity.dos..")
            .should()
            .dependOnClassesThat()
            .haveFullyQualifiedName("cn.hutool.core.bean.BeanUtil")
            .because("实体装配应显式进行（MapStruct/装配器），反射拷贝会静默丢字段");
    /**
     * 规则 6：不得新增 Hutool {@code BeanUtil} 依赖（即 `BeanUtil.copyProperties` 反射拷贝）。
     *
     * <p>存量用冻结基线记录，只拦新增；修完存量后重新冻结即可收窄。
     */
    @ArchTest
    static final ArchRule noHutoolBeanUtil = FreezingArchRule.freeze(noClasses()
            .that()
            .resideInAPackage("cn.breeze..")
            .should()
            .dependOnClassesThat()
            .haveFullyQualifiedName("cn.hutool.core.bean.BeanUtil")
            .because("运行期反射拷贝在字段改名/类型变化时静默失效，改用 MapStruct 编译期生成"));

    /**
     * 规则 7：不得新增 Spring {@code BeanUtils} 依赖（同样是反射拷贝）。
     */
    @ArchTest
    static final ArchRule noSpringBeanUtils = FreezingArchRule.freeze(noClasses()
            .that()
            .resideInAPackage("cn.breeze..")
            .should()
            .dependOnClassesThat()
            .haveFullyQualifiedName("org.springframework.beans.BeanUtils")
            .because("Spring BeanUtils.copyProperties 也是反射拷贝，问题同上"));
    /**
     * 规则 10：安全包不得使用反射。
     *
     * <p>归属/权限判断曾经用反射按字段名取值（`BeanUtil.getFieldValueByName("memberId", obj)`）：
     * 字段名写错时返回 null，判定变成"不是你的"——拒绝看似正确，实际是 bug 被掩盖；
     * 实体改名后编译不报错，权限判断悄悄失效。
     * 现在统一用显式取值函数（`o -> o.getMemberId()`），类型错误编译期就暴露。
     */
    @ArchTest
    static final ArchRule securityMustNotUseReflection = noClasses()
            .that()
            .resideInAPackage("..common.security..")
            .should()
            .dependOnClassesThat()
            .resideInAPackage("java.lang.reflect..")
            .because("权限判断必须用显式取值函数，反射取值会在字段改名时静默失效");
    /**
     * 规则 12：已收口域的业务层不得自己拼 MyBatis-Plus Wrapper。
     *
     * <p>查询条件散在业务层会导致：改索引/加租户/加软删除时要翻遍 ServiceImpl；
     * 同一个「目录下有没有文件」被写成两三种条件，慢慢就漂移了。
     *
     * <p>**必须用「全限定类名」谓词，不能把类名塞进 `resideInAnyPackage`**：
     * 那个方法只匹配包名，类名放进去永远匹配不到，规则会静默失效（第一版就踩了这个坑）。
     *
     * <p>后续按域推进：每收口一个域的某个类，就把它的全名加进 {@link #WRAPPER_FREE_CLASSES}。
     */
    @ArchTest
    static final ArchRule wrapperFreeClassesMustNotBuildWrappers = noClasses()
            .that(wrapperFreeScope())
            .should()
            .dependOnClassesThat()
            .resideInAnyPackage("com.baomidou.mybatisplus.core.conditions..", "com.baomidou.mybatisplus.core.toolkit..")
            .because("查询条件应集中在 Repository，业务层只表达意图；见 cn.breeze.modules.file.repository");

    /** 已收口的 order 具体类；appointment 与 file 域按整包覆盖，不在此列出。 */
    private static final Set<String> WRAPPER_FREE_CLASSES = Set.of(
            "cn.breeze.modules.order.order.support.OrderStatusSupport",
            "cn.breeze.modules.order.order.support.OrderDeliverySupport",
            "cn.breeze.modules.order.order.support.OrderPaymentSupport",
            "cn.breeze.modules.order.order.support.OrderVerificationSupport",
            "cn.breeze.modules.order.order.support.ECouponOrderLifecycleSupport",
            "cn.breeze.modules.order.aftersale.support.AfterSaleOrderItemSyncSupport");

    /**
     * 规则 12 的匹配范围：file 与 appointment 两个域整包 + 已收口的 order 具体类。
     *
     * @return ArchUnit 谓词
     */
    private static DescribedPredicate<JavaClass> wrapperFreeScope() {
        return new DescribedPredicate<>("已收口域的业务类") {
            @Override
            public boolean test(JavaClass javaClass) {
                return "cn.breeze.modules.file.serviceimpl".equals(javaClass.getPackageName())
                        || "cn.breeze.modules.appointment.support".equals(javaClass.getPackageName())
                        || "cn.breeze.modules.appointment.serviceimpl".equals(javaClass.getPackageName())
                        || WRAPPER_FREE_CLASSES.contains(javaClass.getFullName());
            }
        };
    }

    /**
     * 规则 11：VO/DTO 不得继承持久化实体。
     *
     * <p>继承实体会把实体字段无条件带进接口响应：`StoreVO extends Store` 泄露了支付渠道标识、
     * `AdminUserVO extends AdminUser` 泄露了密码哈希、`GiftCardCashCredentialVO` 泄露了卡密。
     * 这类问题靠"记得 set null"是补不住的，必须从类型结构上禁止。
     *
     * <p>存量 40 个用冻结基线记录（都是无敏感字段的展示型 VO），只拦新增。
     */
    @ArchTest
    static final ArchRule voMustNotExtendPersistenceEntity = classes()
            .that()
            .resideInAnyPackage("..entity.vo..", "..entity.vos..", "..entity.dto..")
            .should(notExtendPersistenceEntity())
            .because("VO/DTO 继承实体会把实体字段（含后续新增的敏感字段）无条件带进接口响应；出参请显式列字段");
    /**
     * VO/DTO 的直接父类若位于 `entity.dos` 包，即视为违规。
     *
     * @return ArchUnit 条件
     */
    private static ArchCondition<JavaClass> notExtendPersistenceEntity() {
        return new ArchCondition<>("继承持久化实体") {
            @Override
            public void check(JavaClass javaClass, ConditionEvents events) {
                JavaClass parent = javaClass.getRawSuperclass().orElse(null);
                while (parent != null && !"java.lang.Object".equals(parent.getName())) {
                    String pkg = parent.getPackageName();
                    if (pkg.startsWith("cn.breeze.modules.") && pkg.endsWith(".entity.dos")) {
                        events.add(SimpleConditionEvent.violated(
                                javaClass, javaClass.getName() + " 继承持久化实体 " + parent.getName()));
                        return;
                    }
                    parent = parent.getRawSuperclass().orElse(null);
                }
            }
        };
    }
    /**
     * 判断方法返回值（含泛型实参）里是否出现 {@code cn.breeze.modules.*.entity.dos} 下的实体。
     *
     * @return ArchUnit 条件
     */
    private static ArchCondition<JavaMethod> notReturnPersistenceEntities() {
        return new ArchCondition<>("返回持久化实体（含泛型实参）") {
            @Override
            public void check(JavaMethod method, ConditionEvents events) {
                for (JavaType type : method.getReturnType().getAllInvolvedRawTypes()) {
                    JavaClass raw = type.toErasure();
                    if (raw.getPackageName().startsWith("cn.breeze.modules.")
                            && raw.getPackageName().endsWith(".entity.dos")) {
                        events.add(SimpleConditionEvent.violated(
                                method, method.getFullName() + " 直接返回持久化实体 " + raw.getName()));
                    }
                }
            }
        };
    }
}
