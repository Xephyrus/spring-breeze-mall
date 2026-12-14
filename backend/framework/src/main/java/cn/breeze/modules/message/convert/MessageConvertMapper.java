package cn.breeze.modules.message.convert;

import cn.breeze.modules.message.entity.dos.MemberMessage;
import cn.breeze.modules.message.entity.dos.Message;
import cn.breeze.modules.message.entity.dos.NoticeMessage;
import cn.breeze.modules.message.entity.dos.StoreMessage;
import cn.breeze.modules.message.entity.dto.NoticeMessageDetailDTO;
import cn.breeze.modules.message.entity.vo.MemberMessageVO;
import cn.breeze.modules.message.entity.vos.MessageItemVO;
import cn.breeze.modules.message.entity.vos.StoreMessageVO;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;
import org.mapstruct.ReportingPolicy;
import org.mapstruct.factory.Mappers;

/**
 * 消息域转换
 *
 * <p>替代原 {@code BeanUtil/BeanUtils.copyProperties} 反射拷贝；
 * 视图/DTO 由业务补充的字段不参与映射，故用 {@code unmappedTargetPolicy = IGNORE}。
 *
 * @author Bulishi
 */
@Mapper(unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface MessageConvertMapper {

    /** 静态实例 */
    MessageConvertMapper INSTANCE = Mappers.getMapper(MessageConvertMapper.class);

    /**
     * 消息模板 → 消息详情 DTO。
     *
     * @param message 消息模板
     * @param target  目标 DTO
     */
    void copyNoticeMessage(NoticeMessage message, @MappingTarget NoticeMessageDetailDTO target);
    /**
     * 会员站内消息 → 视图。
     *
     * @param message 消息
     * @return 消息视图
     */
    MemberMessageVO toMemberMessageVO(MemberMessage message);
    /**
     * 站内消息 → 视图。
     *
     * @param message 消息
     * @return 视图
     */
    MessageItemVO toMessageItemVO(Message message);

    /**
     * 商家消息 → 视图。
     *
     * @param message 商家消息
     * @return 视图
     */
    StoreMessageVO toStoreMessageVO(StoreMessage message);
}
