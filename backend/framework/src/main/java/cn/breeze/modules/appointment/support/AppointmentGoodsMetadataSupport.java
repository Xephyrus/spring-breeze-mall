package cn.breeze.modules.appointment.support;

import cn.breeze.common.enums.ResultCode;
import cn.breeze.common.exception.ServiceException;
import cn.breeze.common.security.AuthUser;
import cn.breeze.common.security.context.UserContext;
import cn.breeze.common.utils.CollUtils;
import cn.breeze.common.utils.SnowFlake;
import cn.breeze.common.utils.Strings;
import cn.breeze.modules.appointment.convert.AppointmentConvertMapper;
import cn.breeze.modules.appointment.entity.dos.AppointmentGoodsExt;
import cn.breeze.modules.appointment.entity.dos.AppointmentSlotTemplate;
import cn.breeze.modules.appointment.entity.dos.AppointmentSystemForm;
import cn.breeze.modules.appointment.entity.dto.AppointmentGoodsExtSaveDTO;
import cn.breeze.modules.appointment.entity.dto.AppointmentSlotTemplateDTO;
import cn.breeze.modules.appointment.mapper.AppointmentGoodsExtMapper;
import cn.breeze.modules.appointment.mapper.AppointmentSlotTemplateMapper;
import cn.breeze.modules.appointment.mapper.AppointmentSystemFormMapper;
import cn.breeze.modules.appointment.repository.AppointmentGoodsConfigRepository;
import cn.breeze.modules.goods.entity.dos.Goods;
import cn.breeze.modules.goods.entity.dos.GoodsSku;
import cn.breeze.modules.goods.entity.dto.GoodsOperationDTO;
import cn.breeze.modules.goods.entity.enums.GoodsTypeEnum;
import cn.breeze.modules.goods.entity.vos.GoodsVO;
import cn.breeze.modules.goods.mapper.GoodsMapper;
import cn.breeze.modules.goods.mapper.GoodsSkuMapper;
import cn.breeze.modules.goods.repository.GoodsSkuRepository;
import java.util.List;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * 预约商品发品及编辑元数据能力，隔离预约订单、支付、履约依赖，统一扩展、时段与表单快照规则。
 * 商品发布和独立配置入口复用相同持久化逻辑，失败在调用方事务中回滚。
 *
 * @author Bulbasaur
 * @since 2026-11-13
 */
@Component
public class AppointmentGoodsMetadataSupport {
    private final AppointmentGoodsExtMapper extMapper;
    private final AppointmentSlotTemplateMapper slotTemplateMapper;

    private final AppointmentGoodsConfigRepository goodsConfigRepository;
    private final AppointmentSystemFormMapper systemFormMapper;
    private final GoodsMapper goodsMapper;
    private final GoodsSkuMapper skuMapper;

    private final GoodsSkuRepository goodsSkuRepository;

    /**
     * 注入预约商品元数据和商品基础存储，不依赖预约或商品业务服务。
     *
     * @param extMapper 预约扩展存储
     * @param goodsConfigRepository 预约商品配置/时段数据访问
     * @param slotTemplateMapper 时段模板存储
     * @param systemFormMapper 系统表单存储
     * @param goodsMapper 商品存储
     * @param skuMapper SKU存储
     */
    public AppointmentGoodsMetadataSupport(
            AppointmentGoodsConfigRepository goodsConfigRepository,
            AppointmentGoodsExtMapper extMapper,
            AppointmentSlotTemplateMapper slotTemplateMapper,
            AppointmentSystemFormMapper systemFormMapper,
            GoodsMapper goodsMapper,
            GoodsSkuMapper skuMapper,
            GoodsSkuRepository goodsSkuRepository) {
        this.extMapper = extMapper;
        this.goodsConfigRepository = goodsConfigRepository;
        this.slotTemplateMapper = slotTemplateMapper;
        this.systemFormMapper = systemFormMapper;
        this.goodsMapper = goodsMapper;
        this.skuMapper = skuMapper;
        this.goodsSkuRepository = goodsSkuRepository;
    }

    /**
     * 校验商家身份、预约商品类型与店铺归属后保存扩展和时段模板。
     *
     * @param dto 预约商品扩展参数
     */
    @Transactional(rollbackFor = Exception.class)
    public void saveGoodsExt(AppointmentGoodsExtSaveDTO dto) {
        AuthUser user = UserContext.getCurrentUser();
        if (user == null || Strings.isBlank(user.getStoreId())) {
            throw new ServiceException(ResultCode.STORE_NOT_LOGIN_ERROR);
        }
        Goods goods = goodsMapper.selectById(dto.getGoodsId());
        if (goods == null || !GoodsTypeEnum.APPOINTMENT_GOODS.name().equals(goods.getGoodsType())) {
            throw new ServiceException(ResultCode.APPOINTMENT_GOODS_TYPE_REQUIRED);
        }
        if (!user.getStoreId().equals(goods.getStoreId())) {
            throw new ServiceException(ResultCode.GOODS_NOT_EXIST_STORE);
        }
        persistGoodsExt(goods, dto);
    }

    /**
     * 发布商品时同步预约配置，未提交预约配置时保留原数据，写入参与商品发布事务。
     *
     * @param goodsId 商品主键
     * @param goodsOperationDTO 商品发布参数
     */
    @Transactional(rollbackFor = Exception.class)
    public void syncGoodsExtFromPublish(String goodsId, GoodsOperationDTO goodsOperationDTO) {
        if (goodsOperationDTO == null
                || !GoodsTypeEnum.APPOINTMENT_GOODS.name().equals(goodsOperationDTO.getGoodsType())) {
            return;
        }
        if (goodsOperationDTO.getAppointmentSettings() == null
                && goodsOperationDTO.getAppointmentSlotTemplate() == null) {
            return;
        }
        Goods goods = goodsMapper.selectById(goodsId);
        if (goods == null) {
            return;
        }
        List<GoodsSku> skus = goodsSkuRepository.listActiveByGoodsAndStore(goodsId, goods.getStoreId());
        AppointmentGoodsExtSaveDTO saveDTO = AppointmentGoodsPublishSupport.toSaveDto(
                goodsId,
                goodsOperationDTO.getAppointmentSettings(),
                goodsOperationDTO.getAppointmentSlotTemplate(),
                goodsOperationDTO.getSkuList(),
                skus);
        persistGoodsExt(goods, saveDTO);
    }

    /**
     * 组装商家预约商品编辑回显，复用发品规则转换扩展、模板及SKU容量。
     *
     * @param goodsVO 商品详情视图
     */
    public void enrichGoodsVoForSeller(GoodsVO goodsVO) {
        if (goodsVO == null || !GoodsTypeEnum.APPOINTMENT_GOODS.name().equals(goodsVO.getGoodsType())) {
            return;
        }
        AppointmentGoodsExt ext =
                goodsConfigRepository.findActiveExtByGoodsId(goodsVO.getId()).orElse(null);
        List<AppointmentSlotTemplate> templates = goodsConfigRepository.listActiveTemplatesByGoodsId(goodsVO.getId());
        goodsVO.setAppointmentSettings(AppointmentGoodsPublishSupport.toSettingsMap(ext));
        goodsVO.setAppointmentSlotTemplate(AppointmentGoodsPublishSupport.toSlotTemplateMap(ext, templates));
        AppointmentGoodsPublishSupport.attachSkuSlotCapacities(goodsVO, templates);
    }

    /**
     * 保存预约扩展及表单快照，非空时段模板覆盖旧模板，空模板保持原值。
     *
     * @param goods 商品实体
     * @param dto 预约配置
     */
    private void persistGoodsExt(Goods goods, AppointmentGoodsExtSaveDTO dto) {
        AppointmentGoodsExt ext =
                goodsConfigRepository.findActiveExtByGoodsId(dto.getGoodsId()).orElse(null);
        if (ext == null) {
            ext = AppointmentConvertMapper.INSTANCE.toExt(dto);
            ext.setId(SnowFlake.getIdStr());
            ext.setStoreId(goods.getStoreId());
            ext.setDeleteFlag(false);
            fillSystemFormSnapshot(ext, goods.getStoreId());
            extMapper.insert(ext);
        } else {
            AppointmentConvertMapper.INSTANCE.updateExt(dto, ext);
            fillSystemFormSnapshot(ext, goods.getStoreId());
            extMapper.updateById(ext);
        }
        if (CollUtils.isNotEmpty(dto.getSlotTemplates())) {
            goodsConfigRepository.deleteTemplatesByGoodsId(dto.getGoodsId());
            for (AppointmentSlotTemplateDTO templateDTO : dto.getSlotTemplates()) {
                AppointmentSlotTemplate template = AppointmentConvertMapper.INSTANCE.toTemplate(templateDTO);
                template.setId(SnowFlake.getIdStr());
                template.setGoodsId(dto.getGoodsId());
                template.setStoreId(goods.getStoreId());
                template.setDeleteFlag(false);
                if (template.getEnabled() == null) {
                    template.setEnabled(true);
                }
                if (template.getCapacity() == null) {
                    template.setCapacity(0);
                }
                slotTemplateMapper.insert(template);
            }
        }
    }

    /**
     * 校验系统表单归属后保存清理后的表单快照，无表单关联时清空历史快照。
     *
     * @param ext 预约扩展实体
     * @param storeId 所属店铺主键
     */
    private void fillSystemFormSnapshot(AppointmentGoodsExt ext, String storeId) {
        if (ext == null) {
            return;
        }
        if (Strings.isBlank(ext.getSystemFormId())) {
            ext.setSystemFormId(null);
            ext.setSystemFormSnapshot(null);
            return;
        }
        AppointmentSystemForm form = systemFormMapper.selectById(ext.getSystemFormId());
        if (form == null
                || Boolean.TRUE.equals(form.getDeleteFlag())
                || (Strings.isNotBlank(storeId) && !storeId.equals(form.getStoreId()))) {
            throw new ServiceException(ResultCode.APPOINTMENT_SYSTEM_FORM_NOT_FOUND);
        }
        ext.setSystemFormSnapshot(AppointmentFormAnswerSupport.snapshotSchema(form.getFormSchema()));
    }
}
