package cn.breeze.modules.store.convert;

import cn.breeze.modules.goods.entity.dos.Category;
import cn.breeze.modules.order.order.entity.dos.StoreFlow;
import cn.breeze.modules.store.entity.dos.Bill;
import cn.breeze.modules.store.entity.dos.FreightTemplate;
import cn.breeze.modules.store.entity.dos.FreightTemplateChild;
import cn.breeze.modules.store.entity.dos.Store;
import cn.breeze.modules.store.entity.dos.StoreAddress;
import cn.breeze.modules.store.entity.dos.StoreDetail;
import cn.breeze.modules.store.entity.dto.AdminStoreApplyDTO;
import cn.breeze.modules.store.entity.dto.FreightTemplateChildDTO;
import cn.breeze.modules.store.entity.dto.StoreAddressSaveDTO;
import cn.breeze.modules.store.entity.dto.StoreBankDTO;
import cn.breeze.modules.store.entity.dto.StoreCompanyDTO;
import cn.breeze.modules.store.entity.dto.StoreEditDTO;
import cn.breeze.modules.store.entity.dto.StoreOtherInfoDTO;
import cn.breeze.modules.store.entity.dto.StoreSettingDTO;
import cn.breeze.modules.store.entity.vos.BillVO;
import cn.breeze.modules.store.entity.vos.FreightTemplateVO;
import cn.breeze.modules.store.entity.vos.StoreAddressVO;
import cn.breeze.modules.store.entity.vos.StoreFlowVO;
import cn.breeze.modules.store.entity.vos.StoreManagementCategoryVO;
import cn.breeze.modules.store.entity.vos.StorePublicVO;
import cn.breeze.modules.store.entity.vos.StoreVO;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;
import org.mapstruct.ReportingPolicy;
import org.mapstruct.factory.Mappers;

/**
 * 店铺相关的 DTO → 实体转换。
 *
 * <p>这些转换都是**局部更新**：DTO 只携带某个页面能改的字段，其余字段必须保留数据库里的原值，
 * 所以这里显式声明 {@code unmappedTargetPolicy = IGNORE}。相比原来的
 * {@code BeanUtil.copyProperties}，收益是：DTO 字段改名/类型不匹配时会在编译期报错
 * （源属性找不到对应目标属性时 MapStruct 仍会报错），而不是运行期静默跳过。
 *
 * @author Bulishi
 */
@Mapper(unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface StoreConvertMapper {

    /** 静态实例：调用方不需要 Spring 注入 */
    StoreConvertMapper INSTANCE = Mappers.getMapper(StoreConvertMapper.class);

    /**
     * 基本信息 → 店铺。
     *
     * @param dto   基本信息
     * @param store 目标店铺
     */
    void applyStoreEdit(StoreEditDTO dto, @MappingTarget Store store);

    /**
     * 基本信息 → 店铺详情。
     *
     * @param dto    基本信息
     * @param detail 目标详情
     */
    void applyStoreEditDetail(StoreEditDTO dto, @MappingTarget StoreDetail detail);

    /**
     * 公司信息 → 店铺。
     *
     * @param dto   公司信息
     * @param store 目标店铺
     */
    void applyCompany(StoreCompanyDTO dto, @MappingTarget Store store);

    /**
     * 公司信息 → 店铺详情。
     *
     * @param dto    公司信息
     * @param detail 目标详情
     */
    void applyCompanyDetail(StoreCompanyDTO dto, @MappingTarget StoreDetail detail);

    /**
     * 银行信息 → 店铺详情。
     *
     * @param dto    银行信息
     * @param detail 目标详情
     */
    void applyBankDetail(StoreBankDTO dto, @MappingTarget StoreDetail detail);

    /**
     * 其它信息 → 店铺。
     *
     * @param dto   其它信息
     * @param store 目标店铺
     */
    void applyOtherInfo(StoreOtherInfoDTO dto, @MappingTarget Store store);

    /**
     * 其它信息 → 店铺详情。
     *
     * @param dto    其它信息
     * @param detail 目标详情
     */
    void applyOtherInfoDetail(StoreOtherInfoDTO dto, @MappingTarget StoreDetail detail);

    /**
     * 店铺设置 → 店铺。
     *
     * @param dto   设置
     * @param store 目标店铺
     */
    void applySetting(StoreSettingDTO dto, @MappingTarget Store store);

    /**
     * 分类 → 带选中状态的店铺分类视图。
     *
     * @param category 分类
     * @return 视图
     */
    StoreManagementCategoryVO toManagementCategoryVO(Category category);
    /**
     * 分类 → 目标视图（就地覆盖，供视图构造器使用）。
     *
     * @param category 分类
     * @param target   目标视图
     */
    void copyCategory(Category category, @MappingTarget StoreManagementCategoryVO target);
    /**
     * 入驻申请 → 店铺详情。
     *
     * @param dto    入驻申请
     * @param detail 目标详情
     */
    void applyAdminApply(AdminStoreApplyDTO dto, @MappingTarget StoreDetail detail);
    /**
     * 入驻申请 → 店铺。
     *
     * @param dto   入驻申请
     * @param store 目标店铺
     */
    void applyAdminApplyToStore(AdminStoreApplyDTO dto, @MappingTarget Store store);

    /**
     * 运费模板子项 → 子项 DTO。
     *
     * @param child  子项
     * @param target 目标 DTO
     */
    void copyFreightTemplateChild(FreightTemplateChild child, @MappingTarget FreightTemplateChildDTO target);

    /**
     * 运费模板 → 模板视图。
     *
     * @param template 模板
     * @param target   目标视图
     */
    void copyFreightTemplate(FreightTemplate template, @MappingTarget FreightTemplateVO target);

    /**
     * 运费模板视图 → 模板实体。
     *
     * @param vo     模板视图
     * @param target 目标实体
     */
    void applyFreightTemplate(FreightTemplateVO vo, @MappingTarget FreightTemplate target);
    /**
     * 店铺 → 公开信息视图（买家端/匿名可访问，剔除支付渠道标识与店主关联字段）。
     *
     * @param store 店铺
     * @return 公开信息视图
     */
    StorePublicVO toPublicVO(Store store);
    /**
     * 店铺视图 → 公开信息视图（列表接口用：列表 SQL 直接映射成 StoreVO）。
     *
     * @param store 店铺视图
     * @return 公开信息视图
     */
    StorePublicVO toPublicVOFromStoreVO(StoreVO store);
    /**
     * 自提点实体 → 自提点视图。
     *
     * @param address 自提点实体
     * @return 自提点视图
     */
    StoreAddressVO toStoreAddressVO(StoreAddress address);

    /**
     * 自提点保存参数 → 自提点实体（storeId 由调用方决定）。
     *
     * @param dto 保存参数
     * @return 自提点实体
     */
    StoreAddress toStoreAddressEntity(StoreAddressSaveDTO dto);
    /**
     * 店铺实体 → 店铺视图（管理端/商家端）。
     *
     * @param store 店铺实体
     * @return 店铺视图
     */
    StoreVO toStoreVO(Store store);
    /**
     * 商家流水 → 视图。
     *
     * @param flow 流水
     * @return 流水视图
     */
    StoreFlowVO toStoreFlowVO(StoreFlow flow);
    /**
     * 结算单 → 视图。
     *
     * @param bill 结算单实体
     * @return 视图
     */
    BillVO toBillVO(Bill bill);
}
