package cn.breeze.modules.system.convert;

import cn.breeze.modules.message.entity.dos.NoticeMessage;
import cn.breeze.modules.store.entity.dos.StoreLogistics;
import cn.breeze.modules.system.entity.dos.AppVersion;
import cn.breeze.modules.system.entity.dos.Logistics;
import cn.breeze.modules.system.entity.dos.Region;
import cn.breeze.modules.system.entity.dos.SensitiveWords;
import cn.breeze.modules.system.entity.dos.ServiceNotice;
import cn.breeze.modules.system.entity.vo.AppVersionVO;
import cn.breeze.modules.system.entity.vo.LogisticsVO;
import cn.breeze.modules.system.entity.vo.NoticeMessageVO;
import cn.breeze.modules.system.entity.vo.RegionVO;
import cn.breeze.modules.system.entity.vo.SensitiveWordsVO;
import cn.breeze.modules.system.entity.vo.ServiceNoticeVO;
import cn.breeze.modules.system.entity.vo.StoreLogisticsDetailVO;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;
import org.mapstruct.ReportingPolicy;
import org.mapstruct.factory.Mappers;

/**
 * 系统域转换
 *
 * <p>替代原 {@code BeanUtil/BeanUtils.copyProperties} 反射拷贝。
 *
 * @author Bulishi
 */
@Mapper(unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface SystemConvertMapper {

    /** 静态实例 */
    SystemConvertMapper INSTANCE = Mappers.getMapper(SystemConvertMapper.class);

    /**
     * 地区 → 地区视图。
     *
     * @param region 地区
     * @param target 目标视图
     */
    void copyRegion(Region region, @MappingTarget RegionVO target);
    /**
     * 地区实体 → 地区视图。
     *
     * @param region 地区实体
     * @return 地区视图
     */
    RegionVO toRegionVO(Region region);
    /**
     * 物流公司实体 → 视图。
     *
     * @param logistics 物流公司
     * @return 物流公司视图
     */
    LogisticsVO toLogisticsVO(Logistics logistics);

    /**
     * 服务通知实体 → 视图。
     *
     * @param serviceNotice 服务通知
     * @return 服务通知视图
     */
    ServiceNoticeVO toServiceNoticeVO(ServiceNotice serviceNotice);

    /**
     * 敏感词实体 → 视图。
     *
     * @param sensitiveWords 敏感词
     * @return 敏感词视图
     */
    SensitiveWordsVO toSensitiveWordsVO(SensitiveWords sensitiveWords);
    /**
     * 通知模板 → 视图。
     *
     * @param noticeMessage 通知模板
     * @return 通知模板视图
     */
    NoticeMessageVO toNoticeMessageVO(NoticeMessage noticeMessage);
    /**
     * 店铺物流设置 → 详情视图（不含电子面单密码）。
     *
     * @param storeLogistics 店铺物流设置
     * @return 详情视图
     */
    StoreLogisticsDetailVO toStoreLogisticsDetailVO(StoreLogistics storeLogistics);
    /**
     * APP 版本 → 视图。
     *
     * @param entity 版本实体
     * @return 视图
     */
    AppVersionVO toAppVersionVO(AppVersion entity);
}
